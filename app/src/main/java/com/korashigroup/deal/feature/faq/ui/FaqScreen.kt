package com.korashigroup.deal.feature.faq.ui

import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

private class Question(@StringRes val question: Int, @StringRes val answer: Int)

// The seven questions of the iOS FAQ (IMG_1022–1028), in its order. The website has two more (fee, backing out)
// that iOS leaves out.
private val questions = listOf(
    Question(R.string.faq_old_price_q, R.string.faq_old_price_a),
    Question(R.string.faq_arrears_q, R.string.faq_arrears_a),
    Question(R.string.faq_money_back_q, R.string.faq_money_back_a),
    Question(R.string.faq_keep_q, R.string.faq_keep_a),
    Question(R.string.faq_privacy_q, R.string.faq_privacy_a),
    Question(R.string.faq_swap_q, R.string.faq_swap_a),
    Question(R.string.faq_protected_q, R.string.faq_protected_a)
)

/** FAQ from the app drawer. iOS shows it as a sheet with Close; here it is a full screen with the same bar. */
@Composable
fun FaqScreen(onClose: () -> Unit, viewModel: FaqViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FaqContent(state, onClose, viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaqContent(
    state: FaqState,
    onClose: () -> Unit,
    onIntent: (FaqIntent) -> Unit,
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
                    stringResource(R.string.menu_faq),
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = DealSpacing.pageHorizontal,
                vertical = DealSpacing.lg
            ),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            item(key = "title") {
                Text(
                    stringResource(R.string.faq_title),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    modifier = Modifier.padding(bottom = DealSpacing.xs)
                )
            }
            itemsIndexed(questions, key = { index, _ -> index }) { index, question ->
                QuestionCard(
                    question = question.question,
                    answer = question.answer,
                    expanded = state.expanded == index,
                    onClick = { onIntent(FaqIntent.QuestionClicked(index)) }
                )
            }
        }
    }
}

/** A white rounded card: the question with a chevron, and the answer under it while open. */
@Composable
internal fun QuestionCard(
    @StringRes question: Int,
    @StringRes answer: Int,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxxl)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .animateContentSize()
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Text(
                stringResource(question),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
            Icon(
                if (expanded) DealIcons.ChevronUp else DealIcons.ChevronDown,
                contentDescription = null,
                tint = colors.muted
            )
        }
        if (expanded) {
            Text(
                stringResource(answer),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
        }
    }
}

@DealPreviews
@Composable
private fun FaqContentPreview() {
    DealPreviewSurface {
        FaqContent(FaqState(expanded = 0), onClose = {}, onIntent = {})
    }
}
