package com.korashigroup.deal.feature.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.LoadingIndicator
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.feature.profile.domain.AccountSummary
import com.korashigroup.deal.feature.profile.domain.SellRequestSummary
import kotlinx.coroutines.launch

/**
 * The Account tab, "My account", after the iOS app (screenshots IMG_0993–0995): the user card with Log out, three
 * count tiles, Offers & negotiation, and the sell requests section. Signed out, it asks the user to log in.
 */
@Composable
fun AccountScreen(
    onOpenLogin: () -> Unit,
    onOpenSellRequests: () -> Unit,
    onOpenFavourites: () -> Unit,
    onOpenComparisons: () -> Unit,
    onOpenOffers: () -> Unit,
    onOpenSell: () -> Unit,
    onOpenSellRequest: (String) -> Unit,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(AccountIntent.Refresh) }
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            AccountEffect.OpenLogin -> onOpenLogin()

            AccountEffect.ScrollToSellRequests -> {
                coroutineScope.launch {
                    listState.animateScrollToItem(4)
                }
            }

            AccountEffect.OpenSellRequests -> onOpenSellRequests()

            AccountEffect.OpenFavourites -> onOpenFavourites()

            AccountEffect.OpenComparisons -> onOpenComparisons()

            AccountEffect.OpenOffers -> onOpenOffers()

            AccountEffect.OpenSell -> onOpenSell()

            is AccountEffect.OpenSellRequest -> onOpenSellRequest(effect.code)
        }
    }
    AccountContent(state, viewModel::onIntent, listState = listState)
}

@Composable
fun AccountContent(
    state: AccountState,
    onIntent: (AccountIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    val page = Modifier.fillMaxSize().background(DealTheme.colors.paper)
    if (!state.sessionChecked) {
        LoadingIndicator(modifier.then(page))
        return
    }
    val user = state.user
    LazyColumn(
        state = listState,
        modifier = modifier.then(page),
        contentPadding = PaddingValues(
            horizontal = DealSpacing.pageHorizontal,
            vertical = DealSpacing.xl
        ),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        item { AccountTitle() }
        item {
            if (user == null) {
                SignedOutCard(onLogin = { onIntent(AccountIntent.LoginClicked) })
            } else {
                UserCard(user, onLogout = { onIntent(AccountIntent.LogoutClicked) })
            }
        }
        item { CountTiles(state, onIntent) }
        item { OffersCard(onClick = { onIntent(AccountIntent.OffersClicked) }) }
        item { SellRequestsHeader(state, onIntent) }
        // Signed out there are no requests to list, so the empty card shows.
        val requests = if (user == null) emptyList() else state.summary?.sellRequests
        when {
            requests == null -> Unit

            requests.isEmpty() -> item {
                NoSellRequestsCard(onList = { onIntent(AccountIntent.ListUnitClicked) })
            }

            else -> {
                items(requests, key = { it.code }) { request ->
                    SellRequestRow(request, onClick = {
                        onIntent(AccountIntent.SellRequestClicked(request.code))
                    })
                }
                item { SellRequestsNote(isSignedIn = user != null) }
            }
        }
    }
}

@Composable
private fun AccountTitle() {
    Text(
        text = stringResource(R.string.account_title),
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        color = DealTheme.colors.ink
    )
}

internal val previewUser = User(
    id = "1",
    fullName = "Houda Test",
    phone = "01000000000",
    email = null,
    roleCode = 1,
    isPhoneVerified = true,
    avatarUrl = null,
    createdAt = "2026-10-26T09:00:00Z"
)

@DealPreviews
@Composable
private fun AccountSignedInPreview() {
    DealPreviewSurface {
        Column {
            AccountContent(
                AccountState(
                    sessionChecked = true,
                    user = previewUser,
                    summary = AccountSummary(emptyList(), savedCount = 0)
                ),
                onIntent = {}
            )
        }
    }
}

@DealPreviews
@Composable
private fun AccountWithRequestsPreview() {
    DealPreviewSurface {
        AccountContent(
            AccountState(
                sessionChecked = true,
                user = previewUser,
                summary = AccountSummary(
                    listOf(SellRequestSummary("WHD-10001", "2026-10-26T09:00:00Z")),
                    savedCount = 3
                )
            ),
            onIntent = {}
        )
    }
}

@DealPreviews
@Composable
private fun AccountSignedOutPreview() {
    DealPreviewSurface { AccountContent(AccountState(sessionChecked = true), onIntent = {}) }
}
