package com.korashigroup.deal.core.data.notifications

import com.korashigroup.deal.core.model.AppNotification
import com.korashigroup.deal.core.model.NotificationType
import com.korashigroup.deal.core.model.NotificationsInbox
import com.korashigroup.deal.core.model.SellRequestStage
import com.korashigroup.deal.core.model.SellRequestUpdate
import com.korashigroup.deal.core.model.intEnumOf
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.onSuccess
import com.korashigroup.deal.core.network.safeApiCall
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import retrofit2.Retrofit

@Singleton
class NotificationsRepositoryImpl @Inject constructor(
    private val api: NotificationsApi,
    private val json: Json
) : NotificationsRepository {
    private val _inbox = MutableStateFlow<NotificationsInbox?>(null)
    override val inbox: StateFlow<NotificationsInbox?> = _inbox.asStateFlow()

    // Both lists load in parallel; a failure keeps the last inbox so the badge never drops to zero on a bad network.
    override suspend fun refresh(): ApiResult<NotificationsInbox> = safeApiCall(json) {
        coroutineScope {
            val notifications = async { api.notifications() }
            val requests = async { api.mySellRequests() }
            notifications.await().toDomain(requests.await())
        }
    }.onSuccess { _inbox.value = it }

    override suspend fun markRead(id: Long) {
        _inbox.update { inbox ->
            val target = inbox?.notifications?.firstOrNull { it.id == id }
            if (inbox == null || target == null || target.isRead) return@update inbox
            inbox.copy(
                notifications = inbox.notifications.map {
                    if (it.id == id) it.copy(isRead = true) else it
                },
                unreadCount = (inbox.unreadCount - 1).coerceAtLeast(0)
            )
        }
        safeApiCall(json) { api.markRead(id) }
    }

    override suspend fun markAllRead() {
        _inbox.update { inbox ->
            inbox?.copy(
                notifications = inbox.notifications.map { it.copy(isRead = true) },
                unreadCount = 0
            )
        }
        safeApiCall(json) { api.markAllRead() }
    }

    override fun clear() {
        _inbox.value = null
    }
}

internal fun NotificationListDto.toDomain(requests: List<SellRequestStageDto>) = NotificationsInbox(
    notifications = items.orEmpty().map { it.toDomain() },
    unreadCount = unreadCount,
    // Newest change first, as the website lists them.
    requests = requests.map { it.toDomain() }.sortedByDescending { it.updatedAt.orEmpty() }
)

internal fun NotificationDto.toDomain() = AppNotification(
    id = id,
    type = intEnumOf(type, NotificationType.UNKNOWN),
    title = title.orEmpty(),
    body = body.orEmpty(),
    unitCode = unitCode?.takeIf { it.isNotBlank() },
    offerThreadId = offerThreadId,
    createdAt = createdAt,
    isRead = isRead
)

// The bell reads the server's stage as is; `closed` and anything unknown read as received, as on the website.
internal fun SellRequestStageDto.toDomain() = SellRequestUpdate(
    code = code,
    stage = when (stage) {
        "reviewing" -> SellRequestStage.Reviewing
        "listed" -> SellRequestStage.Listed
        "matched" -> SellRequestStage.Matched
        "transferred" -> SellRequestStage.Transferred
        else -> SellRequestStage.Received
    },
    updatedAt = updatedAt ?: createdAt
)

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationsModule {
    @Binds
    abstract fun bindNotificationsRepository(
        impl: NotificationsRepositoryImpl
    ): NotificationsRepository

    companion object {
        @Provides
        @Singleton
        fun provideNotificationsApi(retrofit: Retrofit): NotificationsApi =
            retrofit.create(NotificationsApi::class.java)
    }
}
