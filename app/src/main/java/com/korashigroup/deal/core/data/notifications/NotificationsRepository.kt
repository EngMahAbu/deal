package com.korashigroup.deal.core.data.notifications

import com.korashigroup.deal.core.model.NotificationsInbox
import com.korashigroup.deal.core.network.ApiResult
import kotlinx.coroutines.flow.StateFlow

/**
 * The signed-in user's bell, shared by the header badge and the Notifications screen so marking one read updates
 * both at once.
 */
interface NotificationsRepository {
    /** The last inbox loaded; null before the first load and after [clear]. */
    val inbox: StateFlow<NotificationsInbox?>

    suspend fun refresh(): ApiResult<NotificationsInbox>

    /** Marks it read on screen at once; a failed call is ignored, as on the website. */
    suspend fun markRead(id: Long)

    suspend fun markAllRead()

    /** Forgets the inbox when the user signs out. */
    fun clear()
}
