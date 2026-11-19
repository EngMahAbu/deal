package com.korashigroup.deal.feature.statement.ui

import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.ui.CollectEffects
import kotlinx.coroutines.launch

/**
 * Stateful entry point for the Free Statement Request screen.
 */
@Composable
fun StatementRequestScreen(
    onBack: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenThanks: (inquiryId: Int) -> Unit,
    viewModel: StatementRequestViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            runCatching {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri) ?: "application/octet-stream"
                val name =
                    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                        ?: uri.lastPathSegment.orEmpty()
                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    viewModel.onIntent(
                        StatementRequestIntent.FilePicked(
                            fileName = name,
                            mimeType = mimeType,
                            bytes = bytes
                        )
                    )
                }
            }
        }
    }

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            StatementRequestEffect.OpenLogin -> onOpenLogin()

            is StatementRequestEffect.OpenThanks -> onOpenThanks(effect.inquiryId)

            is StatementRequestEffect.OpenWhatsApp -> {
                runCatching { uriHandler.openUri(effect.url) }
            }

            StatementRequestEffect.ScrollToTop -> {
                coroutineScope.launch { scrollState.animateScrollTo(0) }
            }

            is StatementRequestEffect.ShowToast -> {
                Toast.makeText(context, effect.messageRes, Toast.LENGTH_SHORT).show()
            }
        }
    }

    StatementRequestContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onPickFile = { filePickerLauncher.launch("*/*") },
        scrollState = scrollState
    )
}

/**
 * Stateless content for the Free Statement Request screen.
 */
@Composable
internal fun StatementRequestContent(
    state: StatementRequestState,
    onIntent: (StatementRequestIntent) -> Unit,
    onBack: () -> Unit,
    onPickFile: () -> Unit,
    modifier: Modifier = Modifier,
    scrollState: androidx.compose.foundation.ScrollState = rememberScrollState()
) {
    Scaffold(
        topBar = {
            DealTopBar(
                title = stringResource(R.string.screen_statement_request),
                onBack = onBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(
                    horizontal = DealSpacing.pageHorizontal,
                    vertical = DealSpacing.lg
                ),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
        ) {
            // Top Hero Value Proposition
            StatementHeaderSection()

            // Live decision helper / penalty estimator
            StatementEstimatorCard(state = state)

            // What's in the statement?
            StatementWhatIsInReportCard()

            WhatsAppLink(onClick = { onIntent(StatementRequestIntent.WhatsAppClicked) })

            // Auth Gating card or 4-Step Form
            if (state.user == null) {
                StatementAuthGuardCard(
                    onLoginClick = { onIntent(StatementRequestIntent.LoginClicked) }
                )
            } else {
                StatementFormSection(
                    state = state,
                    onIntent = onIntent,
                    onPickFile = onPickFile
                )
            }
        }
    }
}

/**
 * "Or request the statement on WhatsApp", in the website's own style (not a `btn-*` class): white, a light border,
 * small bold ink text and a green WhatsApp icon.
 */
@Composable
private fun WhatsAppLink(onClick: () -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = DealSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            DealIcons.MessageCircle,
            contentDescription = null,
            tint = colors.success,
            modifier = Modifier.size(DealSize.iconSmall)
        )
        Text(
            stringResource(R.string.statement_whatsapp_button),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
    }
}

@DealPreviews
@Composable
private fun StatementRequestContentPreview() {
    DealPreviewSurface {
        StatementRequestContent(
            state = StatementRequestState(
                user = User(
                    id = "1",
                    fullName = "أحمد محمود",
                    phone = "01000000000",
                    email = null,
                    roleCode = 1,
                    isPhoneVerified = true,
                    avatarUrl = null
                ),
                contractPrice = 5_000_000L,
                paidAmount = 1_500_000L,
                developer = "بالم هيلز",
                compound = "بادية"
            ),
            onIntent = {},
            onBack = {},
            onPickFile = {}
        )
    }
}

@DealPreviews
@Composable
private fun StatementRequestSignedOutPreview() {
    DealPreviewSurface {
        StatementRequestContent(
            state = StatementRequestState(user = null),
            onIntent = {},
            onBack = {},
            onPickFile = {}
        )
    }
}
