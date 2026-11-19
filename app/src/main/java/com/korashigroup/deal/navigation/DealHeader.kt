package com.korashigroup.deal.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/**
 * App header shown above every tab, after the iOS app: logo at the start, then bell, account avatar and menu at
 * the end. It draws the status bar inset itself.
 */
@Composable
fun DealHeader(
    /** The signed-in user's initial for the avatar; null (signed out) shows the sign-in button. */
    userInitial: String?,
    /** The bell's count; 0 hides the badge. */
    badgeCount: Int,
    onNotificationsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSignInClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .background(colors.paper)
            .statusBarsPadding()
            .padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        DealLogo()
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onNotificationsClick) {
            BadgedBox(
                badge = {
                    // iOS IMG_1150: the website's count (unread notifications plus sell requests) on the bell.
                    if (badgeCount > 0) {
                        Badge(containerColor = colors.accent, contentColor = colors.onBrand) {
                            Text(badgeCount.toString())
                        }
                    }
                }
            ) {
                Icon(
                    DealIcons.Bell,
                    contentDescription = stringResource(R.string.header_notifications),
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconLarge)
                )
            }
        }
        if (userInitial == null) {
            // Signed out, iOS shows a plain sign-in icon here instead of the avatar.
            IconButton(onClick = onSignInClick) {
                Icon(
                    DealIcons.LogIn,
                    contentDescription = stringResource(R.string.header_sign_in),
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconLarge)
                )
            }
        } else {
            val accountLabel = stringResource(R.string.header_account)
            IconButton(
                onClick = onAccountClick,
                modifier = Modifier
                    .size(DealSize.headerButton)
                    .clip(CircleShape)
                    .background(colors.brand)
                    .semantics { contentDescription = accountLabel }
            ) {
                Text(
                    text = userInitial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand
                )
            }
        }
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier
                .size(DealSize.headerButton)
                .clip(MaterialTheme.shapes.large)
                .background(colors.surface)
                .border(DealSize.border, colors.line, MaterialTheme.shapes.large)
        ) {
            Icon(
                DealIcons.Menu,
                contentDescription = stringResource(R.string.header_menu),
                tint = colors.ink,
                modifier = Modifier.size(DealSize.iconLarge)
            )
        }
    }
}

/** The owner's DEAL MISR logo badge (res/drawable/logo_deal_misr.xml); brand art, so it is not mirrored in RTL. */
@Composable
private fun DealLogo() {
    Image(
        painter = painterResource(R.drawable.logo_deal_misr),
        contentDescription = stringResource(R.string.header_logo),
        modifier = Modifier.height(DealSize.headerLogoHeight)
    )
}

@DealPreviews
@Composable
private fun DealHeaderPreview() {
    DealPreviewSurface {
        DealHeader(userInitial = "H", badgeCount = 2, onNotificationsClick = {
        }, onAccountClick = {}, onSignInClick = {}, onMenuClick = {})
    }
}
