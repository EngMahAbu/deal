package com.korashigroup.deal.feature.protection.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

private const val BUYER_FEE_PERCENT = 1.25
private const val DEPOSIT_PERCENT = 2.5

// The website's leading-relaxed at 15px, the 24px step numbers, their 10px gap and the badge's 10px padding.
private val RelaxedLineHeight = 24.4.sp
private val StepNumberSize = 24.dp
private val StepGap = 10.dp
private val BadgeVerticalPadding = 10.dp

data class PromiseClause(
    val title: String,
    val description: String,
    val isWide: Boolean = false,
    val isStage: Boolean = false,
    val steps: List<String> = emptyList()
)

data class PromiseSection(val title: String, val clauses: List<PromiseClause>)

@Composable
internal fun promiseSubtitle(tab: ProtectionTab): String = stringResource(
    when (tab) {
        ProtectionTab.Buy, ProtectionTab.Sell -> R.string.promise_subtitle_buy_sell
        ProtectionTab.Swap -> R.string.promise_subtitle_swap
    }
)

@Composable
internal fun promiseSections(tab: ProtectionTab): List<PromiseSection> = when (tab) {
    ProtectionTab.Buy -> buyerPromiseSections()
    ProtectionTab.Sell -> sellerPromiseSections()
    ProtectionTab.Swap -> swapPromiseSections()
}

@Composable
private fun buyerPromiseSections(): List<PromiseSection> = listOf(
    PromiseSection(
        title = stringResource(R.string.promise_sec_contract_details),
        clauses = listOf(
            clause(R.string.promise_parties_title, R.string.promise_parties_desc),
            clause(R.string.promise_unit_details_title, R.string.promise_unit_details_desc),
            clause(R.string.promise_price_title, R.string.promise_price_desc),
            PromiseClause(
                title = stringResource(R.string.promise_deposit_title),
                description = stringResource(
                    R.string.promise_deposit_desc,
                    DEPOSIT_PERCENT.toString()
                )
            ),
            clause(
                R.string.promise_buyer_installments_title,
                R.string.promise_buyer_installments_desc
            ),
            clause(R.string.promise_term_title, R.string.promise_term_desc)
        )
    ),
    PromiseSection(
        title = stringResource(R.string.promise_sec_commitments),
        clauses = listOf(
            clause(
                R.string.promise_first_stage_title,
                R.string.promise_first_stage_desc_buyer_seller,
                isWide = true,
                isStage = true
            ),
            clause(R.string.promise_inspection_title, R.string.promise_inspection_desc),
            clause(R.string.promise_cheque_copies_title, R.string.promise_cheque_copies_desc_buyer),
            clause(R.string.promise_new_chequebook_title, R.string.promise_new_chequebook_desc),
            clause(R.string.promise_costs_detail_title, R.string.promise_costs_detail_desc),
            PromiseClause(
                title = stringResource(R.string.promise_second_stage_title),
                description = stringResource(R.string.promise_second_stage_desc_buyer_seller),
                isWide = true,
                isStage = true,
                steps = listOf(
                    stringResource(R.string.promise_transfer_step1_buyer_seller),
                    stringResource(R.string.promise_transfer_step2_buyer_seller),
                    stringResource(R.string.promise_transfer_step3_buyer_seller),
                    stringResource(R.string.promise_transfer_step4_buyer_seller),
                    stringResource(R.string.promise_transfer_step5_buyer_seller),
                    stringResource(R.string.promise_transfer_step6_buyer_seller),
                    stringResource(
                        R.string.promise_transfer_step7_buyer_seller,
                        BUYER_FEE_PERCENT.toString()
                    )
                )
            )
        )
    ),
    PromiseSection(
        title = stringResource(R.string.promise_sec_cancellation),
        clauses = listOf(
            clause(R.string.promise_cancel_before_title, R.string.promise_cancel_before_desc),
            clause(R.string.promise_cancel_mind_title, R.string.promise_cancel_buyer_mind_desc),
            clause(
                R.string.promise_cancel_other_title_buyer,
                R.string.promise_cancel_other_desc_buyer
            ),
            clause(
                R.string.promise_cancel_dev_title_buyer_seller,
                R.string.promise_cancel_dev_desc_buyer
            )
        )
    ),
    commonRulesSection(isSwap = false)
)

@Composable
private fun sellerPromiseSections(): List<PromiseSection> = listOf(
    PromiseSection(
        title = stringResource(R.string.promise_sec_contract_details),
        clauses = listOf(
            clause(R.string.promise_parties_title, R.string.promise_parties_desc),
            clause(R.string.promise_unit_details_title, R.string.promise_unit_details_desc),
            clause(R.string.promise_price_title, R.string.promise_price_desc_seller),
            PromiseClause(
                title = stringResource(R.string.promise_deposit_title),
                description = stringResource(
                    R.string.promise_deposit_desc_seller,
                    DEPOSIT_PERCENT.toString()
                )
            ),
            clause(R.string.promise_seller_overdues_title, R.string.promise_seller_overdues_desc),
            clause(R.string.promise_term_title, R.string.promise_term_desc)
        )
    ),
    PromiseSection(
        title = stringResource(R.string.promise_sec_commitments),
        clauses = listOf(
            clause(
                R.string.promise_first_stage_title,
                R.string.promise_first_stage_desc_buyer_seller,
                isWide = true,
                isStage = true
            ),
            clause(R.string.promise_booking_title, R.string.promise_booking_desc),
            clause(R.string.promise_seller_tax_title, R.string.promise_seller_tax_desc),
            clause(R.string.promise_unit_clear_title, R.string.promise_unit_clear_desc),
            clause(R.string.promise_seller_fines_title, R.string.promise_seller_fines_desc),
            clause(R.string.promise_no_resell_title, R.string.promise_no_resell_desc),
            clause(R.string.promise_originals_title, R.string.promise_originals_desc_seller),
            clause(
                R.string.promise_costs_detail_title,
                R.string.promise_costs_detail_desc,
                isWide = true
            ),
            PromiseClause(
                title = stringResource(R.string.promise_second_stage_title),
                description = stringResource(R.string.promise_second_stage_desc_buyer_seller),
                isWide = true,
                isStage = true,
                steps = listOf(
                    stringResource(R.string.promise_transfer_step1_buyer_seller),
                    stringResource(R.string.promise_transfer_step2_buyer_seller),
                    stringResource(R.string.promise_transfer_step3_buyer_seller),
                    stringResource(R.string.promise_transfer_step4_buyer_seller),
                    stringResource(R.string.promise_transfer_step5_buyer_seller),
                    stringResource(R.string.promise_transfer_step6_buyer_seller),
                    stringResource(
                        R.string.promise_transfer_step7_buyer_seller,
                        BUYER_FEE_PERCENT.toString()
                    )
                )
            )
        )
    ),
    PromiseSection(
        title = stringResource(R.string.promise_sec_cancellation),
        clauses = listOf(
            clause(R.string.promise_cancel_before_title, R.string.promise_cancel_before_desc),
            clause(R.string.promise_cancel_mind_title, R.string.promise_cancel_seller_mind_desc),
            clause(
                R.string.promise_cancel_other_title_seller,
                R.string.promise_cancel_other_desc_seller
            ),
            clause(
                R.string.promise_cancel_dev_title_buyer_seller,
                R.string.promise_cancel_dev_desc_seller
            )
        )
    ),
    commonRulesSection(isSwap = false)
)

@Composable
private fun swapPromiseSections(): List<PromiseSection> = listOf(
    PromiseSection(
        title = stringResource(R.string.promise_sec_contract_details),
        clauses = listOf(
            clause(R.string.promise_parties_title, R.string.promise_parties_desc_swap),
            clause(R.string.promise_swap_units_title, R.string.promise_swap_units_desc),
            clause(R.string.promise_swap_difference_title, R.string.promise_swap_difference_desc),
            clause(R.string.promise_swap_tax_fees_title, R.string.promise_swap_tax_fees_desc),
            clause(R.string.promise_swap_dues_title, R.string.promise_swap_dues_desc),
            clause(R.string.promise_swap_clear_title, R.string.promise_swap_clear_desc),
            clause(R.string.promise_term_title, R.string.promise_term_desc_swap)
        )
    ),
    PromiseSection(
        title = stringResource(R.string.promise_sec_commitments),
        clauses = listOf(
            clause(
                R.string.promise_first_stage_title,
                R.string.promise_first_stage_desc_swap,
                isWide = true,
                isStage = true
            ),
            clause(R.string.promise_cheque_copies_title, R.string.promise_cheque_copies_desc_swap),
            clause(R.string.promise_costs_detail_title, R.string.promise_costs_detail_desc),
            clause(R.string.promise_originals_title, R.string.promise_originals_desc_swap),
            clause(R.string.promise_no_resell_title, R.string.promise_no_resell_desc),
            clause(
                R.string.promise_swap_fines_title,
                R.string.promise_swap_fines_desc,
                isWide = true
            ),
            PromiseClause(
                title = stringResource(R.string.promise_second_stage_title),
                description = stringResource(R.string.promise_second_stage_desc_swap),
                isWide = true,
                isStage = true,
                steps = listOf(
                    stringResource(R.string.promise_transfer_step1_swap),
                    stringResource(R.string.promise_transfer_step2_swap),
                    stringResource(R.string.promise_transfer_step3_swap),
                    stringResource(R.string.promise_transfer_step4_swap),
                    stringResource(
                        R.string.promise_transfer_step5_swap,
                        BUYER_FEE_PERCENT.toString()
                    )
                )
            )
        )
    ),
    PromiseSection(
        title = stringResource(R.string.promise_sec_cancellation),
        clauses = listOf(
            clause(R.string.promise_cancel_before_title, R.string.promise_cancel_before_desc),
            clause(R.string.promise_cancel_mind_title, R.string.promise_cancel_swap_mind_desc),
            clause(
                R.string.promise_cancel_other_title_swap,
                R.string.promise_cancel_other_desc_swap
            ),
            clause(R.string.promise_cancel_dev_title_swap, R.string.promise_cancel_dev_desc_swap)
        )
    ),
    commonRulesSection(isSwap = true)
)

@Composable
private fun commonRulesSection(isSwap: Boolean): PromiseSection = PromiseSection(
    title = stringResource(R.string.promise_sec_rules),
    clauses = listOf(
        clause(R.string.promise_rule_written_title, R.string.promise_rule_written_desc),
        clause(R.string.promise_rule_addresses_title, R.string.promise_rule_addresses_desc),
        PromiseClause(
            title = stringResource(R.string.promise_rule_fee_title),
            description = stringResource(
                if (isSwap) {
                    R.string.promise_rule_fee_desc_swap
                } else {
                    R.string.promise_rule_fee_desc_buyer_seller
                },
                BUYER_FEE_PERCENT.toString()
            )
        ),
        clause(R.string.promise_rule_copies_title, R.string.promise_rule_copies_desc)
    )
)

@Composable
private fun clause(titleRes: Int, descRes: Int, isWide: Boolean = false, isStage: Boolean = false) =
    PromiseClause(
        title = stringResource(titleRes),
        description = stringResource(descRes),
        isWide = isWide,
        isStage = isStage
    )

@Composable
internal fun PromiseSectionBadge(title: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Box(
        modifier = modifier
            .shadow(elevation = 1.dp, shape = RoundedCornerShape(DealRadius.xl))
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.accent)
            .padding(horizontal = DealSpacing.xl, vertical = BadgeVerticalPadding)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
    }
}

/** The website's clause card (`card p-5`): 16dp corners, a hairline border and the faint `shadow-xs`. */
@Composable
internal fun PromiseClauseCard(clause: PromiseClause, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 1.dp, shape = shape)
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.xl)
    ) {
        val titleStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
        if (clause.isStage && clause.title.contains(":")) {
            val colonIdx = clause.title.indexOf(":")
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        MaterialTheme.typography.titleLarge.toSpanStyle()
                            .copy(color = colors.accent, fontWeight = FontWeight.Bold)
                    ) {
                        append(clause.title.substring(0, colonIdx + 1))
                    }
                    append(clause.title.substring(colonIdx + 1))
                },
                style = titleStyle,
                color = colors.ink
            )
        } else {
            Text(text = clause.title, style = titleStyle, color = colors.ink)
        }

        Text(
            text = clause.description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft,
            lineHeight = RelaxedLineHeight,
            modifier = Modifier.padding(top = DealSpacing.xxs)
        )

        if (clause.steps.isNotEmpty()) {
            Column(
                Modifier.padding(top = DealSpacing.md),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
            ) {
                clause.steps.forEachIndexed { index, stepText ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StepGap),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(StepNumberSize)
                                .clip(CircleShape)
                                .background(colors.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.onBrand
                            )
                        }
                        Text(
                            text = stepText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSoft,
                            lineHeight = RelaxedLineHeight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PromiseBottomActions(
    onOpenRules: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        DealButton(
            text = stringResource(R.string.promise_rules_btn),
            onClick = onOpenRules,
            leadingIcon = DealIcons.ScrollText,
            variant = DealButtonVariant.Accent,
            modifier = Modifier.fillMaxWidth()
        )

        DealButton(
            text = stringResource(R.string.home_whatsapp),
            onClick = onWhatsApp,
            leadingIcon = DealIcons.MessageCircle,
            variant = DealButtonVariant.Accent,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
