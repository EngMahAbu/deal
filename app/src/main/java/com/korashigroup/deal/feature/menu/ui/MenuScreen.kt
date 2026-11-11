package com.korashigroup.deal.feature.menu.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.ui.AppLocale
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.ui.SupportCallDialog
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.feature.profile.ui.userInitial

/**
 * The full-screen app drawer synced with the live website:
 * Logo, language switcher and close button on top.
 * User card (with name, phone and Sign out text+icon) or Sign in button.
 * 11 navigation menu items in exact website order with brand icons.
 * Bottom "WhatsApp us" button with leading WhatsApp bubble icon.
 */
@Composable
fun MenuScreen(
    current: MenuItem?,
    onClose: () -> Unit,
    onOpen: (MenuItem) -> Unit,
    onOpenLogin: () -> Unit,
    viewModel: MenuViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val activity = LocalActivity.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is MenuEffect.Open -> onOpen(effect.item)

            MenuEffect.Close -> onClose()

            MenuEffect.OpenLogin -> onOpenLogin()

            MenuEffect.OpenWhatsApp -> uriHandler.openUri(SupportContacts.WHATSAPP_URL)

            MenuEffect.DialHotline -> uriHandler.openUri(SupportContacts.HOTLINE_DIAL_URI)

            is MenuEffect.SwitchLanguage -> activity?.let {
                AppLocale.switchTo(it, effect.language)
            }
        }
    }
    MenuContent(state, current, viewModel::onIntent)
}

@Composable
fun MenuContent(
    state: MenuState,
    current: MenuItem?,
    onIntent: (MenuIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
    ) {
        val language = appLanguage()
        TopRow(
            onLanguage = { onIntent(MenuIntent.LanguageClicked(language)) },
            onClose = { onIntent(MenuIntent.CloseClicked) }
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                horizontal = DealSpacing.pageHorizontal,
                vertical = DealSpacing.md
            ),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            item(key = "account") {
                val user = state.user
                Column {
                    if (user == null) {
                        SignInCard(onClick = { onIntent(MenuIntent.SignInClicked) })
                    } else {
                        UserCard(user, onLogout = { onIntent(MenuIntent.LogoutClicked) })
                    }
                    Spacer(Modifier.height(DealSpacing.sm))
                }
            }
            items(MenuItem.entries, key = { it.name }) { item ->
                MenuRow(
                    item = item,
                    selected = item == current,
                    onClick = { onIntent(MenuIntent.ItemClicked(item)) }
                )
            }
        }
        DealButton(
            text = stringResource(R.string.menu_whatsapp),
            onClick = { onIntent(MenuIntent.WhatsAppClicked) },
            leadingIcon = DealIcons.MessageCircle,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.md)
        )
    }

    if (state.showContactDialog) {
        SupportCallDialog(
            onCall = { onIntent(MenuIntent.CallClicked) },
            onDismiss = { onIntent(MenuIntent.ContactDialogDismissed) }
        )
    }
}

/** Logo at the start, then the language pill and a round close button at the end. */
@Composable
private fun TopRow(onLanguage: () -> Unit, onClose: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Image(
            painter = painterResource(R.drawable.logo_deal),
            contentDescription = stringResource(R.string.header_logo),
            modifier = Modifier.height(DealSize.headerLogoHeight)
        )
        Spacer(Modifier.weight(1f))
        LanguagePill(onLanguage)
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .size(DealSize.drawerCloseButton)
                .clip(CircleShape)
                .background(colors.sandSoft)
        ) {
            Icon(
                DealIcons.Close,
                contentDescription = stringResource(R.string.action_close),
                tint = colors.ink,
                modifier = Modifier.size(DealSize.iconLarge)
            )
        }
    }
}

/** The other language's name in that language (عربي in English, English in Arabic) with a globe, matching website. */
@Composable
private fun LanguagePill(onClick: () -> Unit) {
    val colors = DealTheme.colors
    val description = stringResource(R.string.menu_language_switch_description)
    Row(
        Modifier
            .height(DealSize.headerButton)
            .clip(CircleShape)
            .background(colors.sandSoft)
            .border(DealSize.border, colors.sand, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(horizontal = DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(
            stringResource(R.string.menu_language_switch),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.brand
        )
        Icon(
            DealIcons.Globe,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(DealSize.iconLarge)
        )
    }
}

/** User info with avatar, name, phone, and text+icon "Sign out" button matching website. */
@Composable
private fun UserCard(user: User, onLogout: () -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .padding(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.brand),
            contentAlignment = Alignment.Center
        ) {
            Text(
                userInitial(user),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                user.fullName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    user.phone,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.lg))
                .clickable(role = Role.Button, onClick = onLogout)
                .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            Icon(
                DealIcons.LogOut,
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.menu_sign_out),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.muted
            )
        }
    }
}

/** Signed out, the account card is one centred "Sign in with your mobile" button. */
@Composable
private fun SignInCard(onClick: () -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md, Alignment.CenterHorizontally)
    ) {
        Icon(
            DealIcons.User,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(20.dp)
        )
        Text(
            stringResource(R.string.menu_sign_in),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.brand
        )
    }
}

@Composable
private fun MenuRow(item: MenuItem, selected: Boolean, onClick: () -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) colors.brandSoft else colors.paper)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = DealSpacing.lg, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            item.icon,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(20.dp)
        )
        Text(
            stringResource(item.label),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 15.sp,
            color = if (selected) colors.brand else colors.ink
        )
    }
}

private val MenuItem.label: Int
    get() = when (this) {
        MenuItem.Home -> R.string.menu_home
        MenuItem.ListUnit -> R.string.menu_list_unit
        MenuItem.Swap -> R.string.menu_swap
        MenuItem.Buy -> R.string.menu_buy
        MenuItem.Protection -> R.string.protection_title
        MenuItem.Contact -> R.string.menu_contact
        MenuItem.Comparisons -> R.string.menu_market_comparisons
        MenuItem.Saved -> R.string.menu_saved
        MenuItem.MyAccount -> R.string.menu_my_account
        MenuItem.Offers -> R.string.menu_offers
        MenuItem.About -> R.string.menu_about
    }

private val MenuItem.icon: ImageVector
    @Composable get() = when (this) {
        MenuItem.Home -> DealIcons.Home
        MenuItem.ListUnit -> DealIcons.Tag
        MenuItem.Swap -> DealIcons.Repeat
        MenuItem.Buy -> DealIcons.Search
        MenuItem.Protection -> DealIcons.ShieldCheck
        MenuItem.Contact -> DealIcons.Phone
        MenuItem.Comparisons -> DealIcons.Sparkles
        MenuItem.Saved -> DealIcons.Heart
        MenuItem.MyAccount -> DealIcons.ClipboardList
        MenuItem.Offers -> DealIcons.HandCoins
        MenuItem.About -> DealIcons.Info
    }

private val previewUser = User(
    id = "1",
    fullName = "Houda Test",
    phone = "01153593194",
    email = null,
    roleCode = 1,
    isPhoneVerified = true,
    avatarUrl = null
)

@DealPreviews
@Composable
private fun MenuSignedInPreview() {
    DealPreviewSurface { MenuContent(MenuState(user = previewUser), MenuItem.Home, onIntent = {}) }
}

@DealPreviews
@Composable
private fun MenuSignedOutPreview() {
    DealPreviewSurface { MenuContent(MenuState(), current = null, onIntent = {}) }
}
