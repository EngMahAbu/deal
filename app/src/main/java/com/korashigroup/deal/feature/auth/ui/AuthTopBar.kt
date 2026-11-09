package com.korashigroup.deal.feature.auth.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

/**
 * The bar of the iOS auth sheets: a large title at the start and a close X at the end, plus a back arrow before the
 * title on steps that have one (Forgot password). Closing leaves the whole sign-in flow.
 */
@Composable
fun AuthTopBar(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    val colors = DealTheme.colors
    // md on each side plus the IconButton's own 12dp inset puts the back arrow, title and close X on the same
    // 24dp (xxl) edge as the form fields below.
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = DealSpacing.md, end = DealSpacing.md, top = DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    DealIcons.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = colors.ink,
                    modifier = Modifier.size(DealSize.iconLarge)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            modifier = Modifier
                .weight(1f)
                .padding(start = if (onBack == null) DealSpacing.md else DealSpacing.xxs)
        )
        IconButton(onClick = onClose) {
            Icon(
                DealIcons.Close,
                contentDescription = stringResource(R.string.action_close),
                tint = colors.ink,
                modifier = Modifier.size(DealSize.iconLarge)
            )
        }
    }
}
