package com.korashigroup.deal.core.designsystem.theme

import androidx.compose.ui.unit.dp

/** Component dimensions from doc 02, kept here so components hold no raw dp values. */
object DealSize {
    val buttonHeight = 56.dp
    val buttonIconGap = 10.dp
    val fieldHeight = 52.dp
    val chipHeight = 44.dp
    val chipHorizontalPadding = 14.dp
    val badgeHeight = 24.dp
    val iconSmall = 16.dp
    val iconMedium = 20.dp
    val iconLarge = 24.dp
    val stateIcon = 64.dp
    val spinner = 20.dp
    val spinnerStroke = 2.dp
    val border = 1.dp

    /** Round and square buttons in the app header (avatar, menu), after the iOS app. */
    val headerButton = 44.dp
    val headerLogoHeight = 44.dp

    /** Floating WhatsApp and support buttons above the bottom bar. */
    val floatingButton = 52.dp
    val floatingElevation = 6.dp

    /** App drawer (iOS menu): the round close button, the user's avatar and the height of each menu row. */
    val drawerCloseButton = 52.dp
    val drawerAvatar = 48.dp
    val drawerRowHeight = 60.dp
}
