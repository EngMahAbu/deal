package com.korashigroup.deal.feature.contact.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealTopBar
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.model.ContactTopic
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.ui.CollectEffects
import kotlinx.coroutines.launch

/**
 * Stateful entry point for the Contact Us screen.
 */
@Composable
fun ContactScreen(
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenPrivacy: () -> Unit = {},
    viewModel: ContactViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is ContactEffect.OpenWhatsApp -> {
                runCatching { uriHandler.openUri(effect.url) }
            }

            is ContactEffect.DialHotline -> {
                runCatching { uriHandler.openUri(effect.uri) }
            }

            is ContactEffect.OpenEmail -> {
                runCatching { uriHandler.openUri(effect.uri) }
            }

            ContactEffect.OpenAbout -> onOpenAbout()

            ContactEffect.ShowSuccess -> {
                coroutineScope.launch { scrollState.animateScrollTo(0) }
            }

            is ContactEffect.ShowToast -> {
                Toast.makeText(context, effect.messageRes, Toast.LENGTH_SHORT).show()
            }

            ContactEffect.ScrollToTop -> {
                coroutineScope.launch { scrollState.animateScrollTo(0) }
            }
        }
    }

    ContactContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onOpenAbout = onOpenAbout,
        onOpenHome = onOpenHome,
        onOpenPrivacy = onOpenPrivacy,
        scrollState = scrollState
    )
}

/**
 * Stateless content for the Contact Us screen.
 */
@Composable
internal fun ContactContent(
    state: ContactState,
    onIntent: (ContactIntent) -> Unit,
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenPrivacy: () -> Unit = {},
    modifier: Modifier = Modifier,
    scrollState: androidx.compose.foundation.ScrollState = rememberScrollState()
) {
    Scaffold(
        topBar = {
            DealTopBar(
                title = stringResource(R.string.screen_contact),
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
            if (state.sent) {
                ContactSuccessSection(
                    onOpenHome = onOpenHome,
                    onWhatsAppClick = { onIntent(ContactIntent.WhatsAppClicked) }
                )
            } else {
                ContactHeroSection()

                ContactChannelsSection(
                    onHotlineClick = { onIntent(ContactIntent.HotlineClicked) },
                    onWhatsAppClick = { onIntent(ContactIntent.WhatsAppClicked) },
                    onEmailClick = { onIntent(ContactIntent.EmailClicked) }
                )

                CompanyInfoCard(
                    onAboutClick = onOpenAbout
                )

                ContactFormSection(
                    state = state,
                    onIntent = onIntent,
                    onOpenPrivacy = onOpenPrivacy
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun ContactContentPreview() {
    DealPreviewSurface {
        ContactContent(
            state = ContactState(
                user = User(
                    id = "1",
                    fullName = "أحمد محمود",
                    phone = "01012345678",
                    email = null,
                    roleCode = 1,
                    isPhoneVerified = true,
                    avatarUrl = null
                ),
                name = "أحمد محمود",
                phone = "01012345678",
                selectedTopic = ContactTopic.SELL,
                message = "عندي شقة في التجمع وعايز أبيعها"
            ),
            onIntent = {},
            onBack = {},
            onOpenAbout = {},
            onOpenHome = {}
        )
    }
}

@DealPreviews
@Composable
private fun ContactValidationErrorsPreview() {
    DealPreviewSurface {
        ContactContent(
            state = ContactState(
                validationErrors = listOf(
                    R.string.contact_error_name,
                    R.string.contact_error_phone,
                    R.string.contact_error_message
                )
            ),
            onIntent = {},
            onBack = {},
            onOpenAbout = {},
            onOpenHome = {}
        )
    }
}

@DealPreviews
@Composable
private fun ContactSuccessPreview() {
    DealPreviewSurface {
        ContactContent(
            state = ContactState(sent = true),
            onIntent = {},
            onBack = {},
            onOpenAbout = {},
            onOpenHome = {}
        )
    }
}
