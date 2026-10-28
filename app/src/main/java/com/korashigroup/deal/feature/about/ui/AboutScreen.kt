package com.korashigroup.deal.feature.about.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.CollectEffects
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.core.util.WebLinks

/**
 * "About us" (website "احنا مين"), after the iOS app (screenshots IMG_1029–1035): who we are, the problem, what we
 * do, what sets us apart, our promise and a contact card. iOS shows it as a sheet with Close; here it is a full
 * screen with the same bar, like "Your protection".
 */
@Composable
fun AboutScreen(
    onClose: () -> Unit,
    onOpenSell: () -> Unit,
    onOpenBuy: () -> Unit,
    onOpenSwap: () -> Unit,
    onOpenRules: () -> Unit,
    viewModel: AboutViewModel = hiltViewModel()
) {
    val uriHandler = LocalUriHandler.current
    val resources = LocalResources.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            AboutEffect.OpenSell -> onOpenSell()

            AboutEffect.OpenBuy -> onOpenBuy()

            AboutEffect.OpenSwap -> onOpenSwap()

            AboutEffect.OpenRules -> onOpenRules()

            AboutEffect.OpenWhatsApp ->
                uriHandler.openUri(
                    WebLinks.whatsApp(resources.getString(R.string.about_whatsapp_text))
                )

            AboutEffect.DialHotline -> uriHandler.openUri(SupportContacts.HOTLINE_DIAL_URI)
        }
    }
    AboutContent(onClose, viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutContent(
    onClose: () -> Unit,
    onIntent: (AboutIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    stringResource(R.string.menu_about),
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
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = colors.paper,
                titleContentColor = colors.ink
            )
        )
        // Sections paint their own full-width backgrounds, so the list has no padding of its own.
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = DealSpacing.xxl)
        ) {
            item(key = "intro") { IntroSection() }
            item(key = "problem") { ProblemSection() }
            item(key = "what") {
                WhatWeDoSection(
                    onSellers = { onIntent(AboutIntent.SellersClicked) },
                    onBuyers = { onIntent(AboutIntent.BuyersClicked) },
                    onSwappers = { onIntent(AboutIntent.SwappersClicked) }
                )
            }
            item(key = "apart") { ApartSection() }
            item(key = "promise") {
                PromiseSection(onFullRules = { onIntent(AboutIntent.FullRulesClicked) })
            }
            item(key = "contact") {
                ContactCard(
                    onWhatsApp = { onIntent(AboutIntent.WhatsAppClicked) },
                    onHotline = { onIntent(AboutIntent.HotlineClicked) }
                )
            }
        }
    }
}

@DealPreviews
@Composable
private fun AboutContentPreview() {
    DealPreviewSurface { AboutContent(onClose = {}, onIntent = {}) }
}
