package com.korashigroup.deal.feature.profile.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.SellRequestStage
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.util.formatDate
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.profile.domain.SellRequestSummary

private const val AVATAR_RING_ALPHA = 0.15f
private const val SOFT_TEXT_ALPHA = 0.7f
private val avatarSize = 56.dp

/** A white rounded card with the thin border used across the iOS account screen. */
@Composable
private fun AccountCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = DealTheme.colors
    Box(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(colors.surface)
            .border(DealSize.border, colors.line, MaterialTheme.shapes.large)
    ) { content() }
}

@Composable
internal fun UserCard(user: User, onLogout: () -> Unit) {
    val colors = DealTheme.colors
    AccountCard {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(colors.brand)
                    .padding(DealSpacing.xl),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
            ) {
                UserAvatar(user, Modifier.size(avatarSize))
                Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBrand
                    )
                    Text(
                        text = user.phone,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onBrand.copy(alpha = SOFT_TEXT_ALPHA)
                    )
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DealSpacing.xl, vertical = DealSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val since = formatDate(user.createdAt, appLanguage())
                Text(
                    text = since?.let {
                        stringResource(R.string.account_member_since, it)
                    }.orEmpty(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.muted,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.account_logout),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.danger,
                    modifier = Modifier
                        .clickable(role = Role.Button, onClick = onLogout)
                        .padding(DealSpacing.xs)
                )
            }
        }
    }
}

/** The first letter of the name in a translucent ring, as on the iOS user card. */
@Composable
private fun UserAvatar(user: User, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Box(
        modifier
            .clip(CircleShape)
            .background(colors.onBrand.copy(alpha = AVATAR_RING_ALPHA))
            .border(
                DealSize.border * 2,
                colors.onBrand.copy(alpha = SOFT_TEXT_ALPHA / 2),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = userInitial(user),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
    }
}

/** First letter of the user's name, or of "?" when the name is empty. Shared with the header avatar. */
fun userInitial(user: User): String = user.fullName.trim().firstOrNull()?.uppercase() ?: "?"

@Composable
internal fun CountTiles(state: AccountState, onIntent: (AccountIntent) -> Unit) {
    val summary = state.summary
    // Signed out there is nothing to count yet (saved units on the device come with favourites, M4).
    val signedOut = state.user == null
    if (state.summaryError != null && summary == null) {
        AccountCard {
            Row(
                Modifier.padding(DealSpacing.lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(state.summaryError.messageRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DealTheme.colors.danger,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.action_retry),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = DealTheme.colors.brand,
                    modifier = Modifier
                        .clickable(role = Role.Button) { onIntent(AccountIntent.Refresh) }
                        .padding(DealSpacing.xs)
                )
            }
        }
        return
    }
    Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        val tile = Modifier.weight(1f)
        CountTile(
            icon = DealIcons.Tag,
            count = if (signedOut) 0 else summary?.sellRequests?.size,
            label = stringResource(R.string.account_tile_sell_requests),
            onClick = { onIntent(AccountIntent.SellRequestsClicked) },
            modifier = tile
        )
        CountTile(
            icon = DealIcons.Heart,
            count = if (signedOut) 0 else summary?.savedCount,
            label = stringResource(R.string.account_tile_saved),
            onClick = { onIntent(AccountIntent.SavedClicked) },
            modifier = tile
        )
        CountTile(
            icon = DealIcons.Scale,
            count = state.compareCount,
            label = stringResource(R.string.account_tile_comparing),
            onClick = { onIntent(AccountIntent.ComparisonsClicked) },
            modifier = tile
        )
    }
}

@Composable
private fun CountTile(
    icon: ImageVector,
    count: Int?,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    soft: Boolean = false
) {
    val colors = DealTheme.colors
    val content = if (soft) colors.muted else colors.ink
    Column(
        modifier
            .clip(MaterialTheme.shapes.large)
            .background(if (soft) colors.field else colors.surface)
            .border(DealSize.border, colors.line, MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = DealSpacing.lg, horizontal = DealSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Icon(icon, contentDescription = null, tint = if (soft) colors.muted else colors.brand)
        Text(
            // A dash while loading, so the tiles keep their size.
            text = count?.let(::formatNumber) ?: "–",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = content
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (soft) colors.muted else colors.muted,
            textAlign = TextAlign.Center,
            minLines = 2
        )
    }
}

@Composable
internal fun OffersCard(onClick: () -> Unit) {
    val colors = DealTheme.colors
    AccountCard(Modifier.clickable(role = Role.Button, onClick = onClick)) {
        Row(
            Modifier.padding(DealSpacing.xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Icon(
                DealIcons.Handshake,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconLarge)
            )
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
            ) {
                Text(
                    text = stringResource(R.string.account_offers_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                Text(
                    text = stringResource(R.string.account_offers_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            }
        }
    }
}

@Composable
internal fun SellRequestsHeader(state: AccountState, onIntent: (AccountIntent) -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier.padding(top = DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            text = stringResource(R.string.account_sell_requests_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Text(
                text = stringResource(R.string.account_sell_requests_text),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted,
                modifier = Modifier.weight(1f)
            )
            DealButton(
                text = stringResource(R.string.account_list_a_unit),
                onClick = { onIntent(AccountIntent.ListUnitClicked) },
                variant = DealButtonVariant.Accent,
                leadingIcon = DealIcons.Tag
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            DealTextField(
                value = state.requestCode,
                onValueChange = { onIntent(AccountIntent.RequestCodeChanged(it)) },
                placeholder = stringResource(R.string.account_request_code_placeholder),
                imeAction = ImeAction.Search,
                onImeAction = { onIntent(AccountIntent.RequestCodeSearch) },
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { onIntent(AccountIntent.RequestCodeSearch) },
                enabled = !state.searchLoading,
                modifier = Modifier
                    .size(DealSize.fieldHeight)
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.accent)
            ) {
                if (state.searchLoading) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(DealSize.iconSmall),
                        color = colors.onBrand,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        DealIcons.Search,
                        contentDescription = stringResource(R.string.account_request_code_search),
                        tint = colors.onBrand
                    )
                }
            }
        }
        if (state.searchError != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.dangerSoft)
                    .border(2.dp, colors.danger, MaterialTheme.shapes.medium)
                    .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                Icon(
                    DealIcons.AlertTriangle,
                    contentDescription = null,
                    tint = colors.danger,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    text = if (state.searchError == "NOT_FOUND") {
                        stringResource(R.string.account_request_not_found)
                    } else {
                        stringResource(R.string.account_request_server_error)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.danger
                )
            }
        }
        val tracked = state.trackedRequest
        if (tracked != null) {
            AccountCard {
                Column(
                    Modifier.padding(DealSpacing.xl),
                    verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                    ) {
                        Text(
                            text = tracked.code,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.muted
                        )
                        StageBadge(
                            stringResource(tracked.stage.label),
                            colors.brandSoft,
                            colors.brandInk
                        )
                    }
                    if (tracked.compound.isNotBlank()) {
                        Text(
                            text = tracked.compound,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.ink
                        )
                    }
                    val meta = buildString {
                        if (tracked.developer.isNotBlank()) {
                            append(tracked.developer)
                            append(" · ")
                        }
                        append(stringResource(R.string.account_request_updated))
                        append(" ")
                        append(formatDate(tracked.updatedAt, appLanguage()).orEmpty())
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted
                    )
                    Text(
                        text = stringResource(R.string.account_tracked_device_only),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                        modifier = Modifier.padding(top = DealSpacing.xs)
                    )
                }
            }
        }
    }
}

/**
 * No sell requests yet, as the website's empty card (`card p-10 text-center`): its box drawing, title, hint and
 * "List your unit for sale" with the tag icon.
 */
@Composable
internal fun NoSellRequestsCard(onList: () -> Unit) {
    val colors = DealTheme.colors
    AccountCard {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(DealSpacing.xxxl + DealSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.ill_empty_box),
                contentDescription = null,
                modifier = Modifier.size(EmptyBoxSize)
            )
            Text(
                text = stringResource(R.string.account_no_requests_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = DealSpacing.lg)
            )
            Text(
                text = stringResource(R.string.account_no_requests_text),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = DealSpacing.xxs)
            )
            DealButton(
                text = stringResource(R.string.account_list_your_unit),
                onClick = onList,
                leadingIcon = DealIcons.Tag,
                modifier = Modifier.padding(top = DealSpacing.xxl)
            )
        }
    }
}

/** The website's 80px empty-state drawing (`w-20 h-20`). */
private val EmptyBoxSize = 80.dp

/**
 * One of the user's sell requests (iOS IMG_1126): code and stage, the compound, the date and "You'll get", and
 * a "Details %" bar until every detail is in.
 */
@Composable
internal fun SellRequestRow(request: SellRequestSummary, onClick: () -> Unit) {
    val colors = DealTheme.colors
    AccountCard(Modifier.clickable(role = Role.Button, onClick = onClick)) {
        Row(
            Modifier.padding(DealSpacing.xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                ) {
                    Text(
                        text = request.code,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.muted
                    )
                    StageBadge(
                        stringResource(request.stage.label),
                        colors.brandSoft,
                        colors.brandInk
                    )
                    if (request.needsInfo) {
                        StageBadge(
                            stringResource(R.string.account_action_needed),
                            colors.dangerSoft,
                            colors.danger
                        )
                    }
                }
                if (request.compound.isNotBlank()) {
                    Text(
                        text = request.compound,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RequestMeta(request)
                if (request.detailsPercent <
                    SellRequestSummary.DETAILS_COMPLETE
                ) {
                    DetailsBar(request.detailsPercent)
                }
            }
            Icon(DealIcons.ChevronRight, contentDescription = null, tint = colors.muted)
        }
    }
}

private val SellRequestStage.label: Int
    get() = when (this) {
        SellRequestStage.Received -> R.string.account_stage_received
        SellRequestStage.Reviewing -> R.string.account_stage_reviewing
        SellRequestStage.Listed -> R.string.account_stage_listed
        SellRequestStage.Matched -> R.string.account_stage_matched
        SellRequestStage.Transferred -> R.string.account_stage_transferred
        SellRequestStage.Closed -> R.string.account_stage_closed
    }

@Composable
private fun StageBadge(text: String, background: Color, content: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = content,
        modifier = Modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
    )
}

/** "Oct 28, 2026 · You'll get **1.5M**". */
@Composable
private fun RequestMeta(request: SellRequestSummary) {
    val colors = DealTheme.colors
    val date = formatDate(request.createdAt, appLanguage()).orEmpty()
    val amount = compactAmount(request.payout)
    val line = stringResource(R.string.account_request_meta, date, amount)
    val start = line.lastIndexOf(amount)
    Text(
        text = buildAnnotatedString {
            append(line)
            if (start >= 0) {
                addStyle(
                    SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink),
                    start,
                    start + amount.length
                )
            }
        },
        style = MaterialTheme.typography.bodyLarge,
        color = colors.muted
    )
}

@Composable
private fun DetailsBar(percent: Int) {
    val colors = DealTheme.colors
    Row(
        Modifier.padding(top = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        LinearProgressIndicator(
            progress = { percent / SellRequestSummary.DETAILS_COMPLETE.toFloat() },
            color = colors.brand,
            trackColor = colors.line,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier
                .weight(1f)
                .height(DealSpacing.sm)
        )
        Text(
            text = stringResource(R.string.account_request_details, percent.toString()),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.inkSoft
        )
    }
}

/** Under the list, as on the website. */
@Composable
internal fun SellRequestsNote(isSignedIn: Boolean = true) {
    Text(
        text = stringResource(
            if (isSignedIn) {
                R.string.account_requests_device_note
            } else {
                R.string.account_requests_signed_out_note
            }
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = DealTheme.colors.muted,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

/** Signed out, iOS (IMG_1081) puts this card where the user card goes; the rest of the page stays. */
@Composable
internal fun SignedOutCard(onLogin: () -> Unit) {
    val colors = DealTheme.colors
    AccountCard {
        Column(
            Modifier.padding(DealSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Text(
                text = stringResource(R.string.account_signed_out_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                text = stringResource(R.string.account_signed_out_text),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
            DealButton(
                text = stringResource(R.string.account_sign_in),
                onClick = onLogin,
                leadingIcon = DealIcons.CircleUser,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
