package com.korashigroup.deal.feature.notifications.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.ErrorState
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.AppNotification
import com.korashigroup.deal.core.model.NotificationType
import com.korashigroup.deal.core.model.NotificationsInbox
import com.korashigroup.deal.core.model.SellRequestStage
import com.korashigroup.deal.core.model.SellRequestUpdate
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.util.formatDayMonth

private val unreadDotSize = 8.dp
private val emptyIconSize = 44.dp

/**
 * Notifications, after the iOS sheet (IMG_1149 list, IMG_1151 signed out) and the website's bell panel: offer
 * notifications with an unread dot and "Mark all read", then the user's sell requests with their stage. iOS shows
 * it as a sheet with Close; here it is a full screen with the same bar, like Offers.
 */
@Composable
fun NotificationsScreen(
    onClose: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenOffers: (offerId: Int?) -> Unit,
    onOpenSellRequest: (String) -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onIntent(NotificationsIntent.Refresh)
    }
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            NotificationsEffect.OpenLogin -> onOpenLogin()
            is NotificationsEffect.OpenOffers -> onOpenOffers(effect.offerId)
            is NotificationsEffect.OpenSellRequest -> onOpenSellRequest(effect.code)
        }
    }
    NotificationsContent(state, onClose, viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsContent(
    state: NotificationsState,
    onClose: () -> Unit,
    onIntent: (NotificationsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val page = Modifier.padding(horizontal = DealSpacing.pageHorizontal)
    val inbox = state.inbox.takeIf { state.signedIn }
    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    stringResource(R.string.screen_notifications),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                TextButton(onClick = onClose) {
                    Text(
                        stringResource(R.string.action_close),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.brand
                    )
                }
            },
            actions = {
                if (inbox != null && inbox.unreadCount > 0) {
                    TextButton(onClick = { onIntent(NotificationsIntent.MarkAllReadClicked) }) {
                        Text(
                            stringResource(R.string.notifications_mark_all_read),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.brand
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = colors.paper,
                titleContentColor = colors.ink
            )
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            when {
                !state.sessionChecked -> Unit

                !state.signedIn -> item(key = "signed-out") {
                    SignedOutCard(onLogin = { onIntent(NotificationsIntent.LoginClicked) }, page)
                }

                inbox == null && state.error != null -> item(key = "error") {
                    ErrorState(
                        message = stringResource(state.error.messageRes()),
                        onRetry = { onIntent(NotificationsIntent.Retry) },
                        modifier = page
                    )
                }

                inbox == null -> item(key = "loading") {
                    LoadingIndicator(page.padding(vertical = DealSpacing.giant))
                }

                inbox.isEmpty -> item(key = "empty") { EmptyCard(page) }

                else -> {
                    items(inbox.notifications, key = { "n-${it.id}" }) { notification ->
                        NotificationCard(
                            notification,
                            onClick = {
                                onIntent(NotificationsIntent.NotificationClicked(notification))
                            },
                            modifier = page.animateItem()
                        )
                    }
                    items(inbox.requests, key = { "r-${it.code}" }) { request ->
                        RequestCard(
                            request,
                            onClick = {
                                onIntent(NotificationsIntent.RequestClicked(request.code))
                            },
                            modifier = page.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InboxCard(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = DealTheme.colors
    Box(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(colors.surface)
            .border(DealSize.border, colors.line, MaterialTheme.shapes.extraLarge)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) { content() }
}

/** Unread ones get the website's accent dot and a bold title. */
@Composable
private fun NotificationCard(
    notification: AppNotification,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    InboxCard(onClick, modifier) {
        Row(
            Modifier.padding(horizontal = DealSpacing.xl, vertical = DealSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            if (!notification.isRead) {
                Box(
                    Modifier
                        .padding(top = DealSpacing.sm)
                        .size(unreadDotSize)
                        .clip(CircleShape)
                        .background(colors.accent)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
                Text(
                    notification.headline(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold,
                    color = colors.ink
                )
                // The server's body is Arabic only, so the website shows it in Arabic alone.
                if (language == "ar" && notification.body.isNotBlank()) {
                    Text(
                        notification.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSoft
                    )
                }
                formatDayMonth(notification.createdAt, language)?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                }
            }
        }
    }
}

/** The website's rule: the server's Arabic title, or in English the type's label with the unit code. */
@Composable
private fun AppNotification.headline(language: String): String {
    if (language == "ar" && title.isNotBlank()) return title
    val label = stringResource(type.labelRes())
    return if (unitCode != null) {
        stringResource(R.string.notifications_with_code, label, unitCode)
    } else {
        label
    }
}

/** iOS IMG_1149: the stage, then "WHD-28510 · October 28". */
@Composable
private fun RequestCard(
    request: SellRequestUpdate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val date = formatDayMonth(request.updatedAt, appLanguage())
    InboxCard(onClick, modifier) {
        Column(
            Modifier.padding(horizontal = DealSpacing.xl, vertical = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            Text(
                stringResource(request.stage.labelRes()),
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            Text(
                if (date != null) {
                    stringResource(R.string.notifications_with_code, request.code, date)
                } else {
                    request.code
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }
    }
}

/** No screenshot for this one; the website's panel says "Nothing yet", set in the card the other states use. */
@Composable
private fun EmptyCard(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    InboxCard(onClick = null, modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.xxxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Icon(
                DealIcons.Bell,
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier.size(emptyIconSize)
            )
            Text(
                stringResource(R.string.notifications_empty),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** iOS IMG_1151. */
@Composable
private fun SignedOutCard(onLogin: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    InboxCard(onClick = null, modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(DealSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Text(
                stringResource(R.string.notifications_signed_out_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                textAlign = TextAlign.Center
            )
            DealButton(
                text = stringResource(R.string.notifications_sign_in),
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun NotificationType.labelRes(): Int = when (this) {
    NotificationType.OfferReceived -> R.string.notifications_type_offer_received
    NotificationType.OfferCountered -> R.string.notifications_type_offer_countered
    NotificationType.OfferRaised -> R.string.notifications_type_offer_raised
    NotificationType.OfferAccepted -> R.string.notifications_type_offer_accepted
    NotificationType.OfferRejected -> R.string.notifications_type_offer_rejected
    NotificationType.OfferExpired -> R.string.notifications_type_offer_expired
    NotificationType.OfferWithdrawn -> R.string.notifications_type_offer_withdrawn
    NotificationType.UnitReserved -> R.string.notifications_type_unit_reserved
    NotificationType.OfferClosed -> R.string.notifications_type_offer_closed
    NotificationType.OfferExtended -> R.string.notifications_type_offer_extended
    NotificationType.OfferReopened -> R.string.notifications_type_offer_reopened
    NotificationType.StaffCallParties -> R.string.notifications_type_staff_call_parties
    NotificationType.UNKNOWN -> R.string.notifications_type_update
}

// Closed never reaches the bell (it reads as received), but the enum is shared with My account.
private fun SellRequestStage.labelRes(): Int = when (this) {
    SellRequestStage.Received, SellRequestStage.Closed -> R.string.notifications_stage_received
    SellRequestStage.Reviewing -> R.string.notifications_stage_reviewing
    SellRequestStage.Listed -> R.string.notifications_stage_listed
    SellRequestStage.Matched -> R.string.notifications_stage_matched
    SellRequestStage.Transferred -> R.string.notifications_stage_transferred
}

private val previewInbox = NotificationsInbox(
    notifications = listOf(
        AppNotification(
            id = 1,
            type = NotificationType.OfferReceived,
            title = "عرض جديد على وحدتك",
            body = "مشتري قدّم عرض 4,250,000 جنيه",
            unitCode = "DL-1024",
            offerThreadId = 7,
            createdAt = "2026-10-28T10:00:00Z",
            isRead = false
        )
    ),
    unreadCount = 1,
    requests = listOf(
        SellRequestUpdate("WHD-28510", SellRequestStage.Received, "2026-10-28T09:00:00Z"),
        SellRequestUpdate("WHD-20802", SellRequestStage.Reviewing, "2026-10-27T09:00:00Z")
    )
)

@DealPreviews
@Composable
private fun NotificationsListPreview() {
    DealPreviewSurface {
        NotificationsContent(
            NotificationsState(
                sessionChecked = true,
                signedIn = true,
                loading = false,
                inbox = previewInbox
            ),
            onClose = {},
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun NotificationsEmptyPreview() {
    DealPreviewSurface {
        NotificationsContent(
            NotificationsState(
                sessionChecked = true,
                signedIn = true,
                loading = false,
                inbox = NotificationsInbox()
            ),
            onClose = {},
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun NotificationsSignedOutPreview() {
    DealPreviewSurface {
        NotificationsContent(
            NotificationsState(sessionChecked = true, loading = false),
            onClose = {},
            onIntent = {}
        )
    }
}
