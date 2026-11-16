package com.korashigroup.deal.feature.sell.ui.request

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.DealSelectField
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.component.SelectOption
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.sell.domain.SellRequestFormData
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.roundToLong

private const val WIZARD_STEPS_COUNT = 5

/** Multi-step details wizard ("Complete your unit details" / "كمّل بيانات وحدتك"). */
@Composable
internal fun SellRequestWizard(
    state: SellRequestState,
    onIntent: (SellRequestIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val activeStep = state.activeWizardStep ?: 0
    val form = state.editingForm ?: SellRequestFormData()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(
                BorderStroke(DealSize.border, colors.line),
                RoundedCornerShape(DealRadius.xxxl)
            )
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
    ) {
        // Header: Title + Later button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.wizard_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(R.string.wizard_later),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.muted,
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.lg))
                    .clickable { onIntent(SellRequestIntent.CloseWizard) }
                    .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xs)
            )
        }

        // 5 Step Indicator Tabs
        WizardStepsBar(
            activeStep = activeStep,
            onStepClick = { onIntent(SellRequestIntent.WizardStepClicked(it)) }
        )

        // Validation error alert box if any
        if (state.validationErrors.isNotEmpty()) {
            WizardValidationBox(missingLabels = state.validationErrors)
        }

        // Step Content
        when (activeStep) {
            0 -> WizardSpecsStep(form = form, onFormChange = {
                onIntent(SellRequestIntent.UpdateForm(it))
            })

            1 -> WizardInstallmentsStep(form = form, onFormChange = {
                onIntent(SellRequestIntent.UpdateForm(it))
            })

            2 -> WizardDuesStep(form = form, onFormChange = {
                onIntent(SellRequestIntent.UpdateForm(it))
            })

            3 -> WizardFasterStep(form = form, onFormChange = {
                onIntent(SellRequestIntent.UpdateForm(it))
            })

            4 -> WizardDocsStep(form = form, onFormChange = {
                onIntent(SellRequestIntent.UpdateForm(it))
            })
        }

        // Bottom Navigation Buttons
        WizardBottomBar(
            activeStep = activeStep,
            onBack = {
                if (activeStep > 0) {
                    onIntent(SellRequestIntent.WizardStepClicked(activeStep - 1))
                }
            },
            onNext = {
                val nextStep = if (activeStep < WIZARD_STEPS_COUNT - 1) activeStep + 1 else null
                onIntent(SellRequestIntent.SaveStep(nextStep))
            }
        )
    }
}

@Composable
private fun WizardStepsBar(activeStep: Int, onStepClick: (Int) -> Unit) {
    val colors = DealTheme.colors
    val stepLabels = listOf(
        R.string.wizard_step_specs,
        R.string.wizard_step_installments,
        R.string.wizard_step_dues,
        R.string.wizard_step_faster,
        R.string.wizard_step_docs
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        stepLabels.forEachIndexed { index, labelRes ->
            val isCurrent = index == activeStep
            val isCompleted = index < activeStep
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onStepClick(index) },
                verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                // Bar indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            when {
                                isCurrent -> colors.brand
                                isCompleted -> colors.brand.copy(alpha = 0.35f)
                                else -> colors.line
                            }
                        )
                )
                // Step title + check icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            DealIcons.Check,
                            contentDescription = null,
                            tint = colors.brand,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        stringResource(labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = when {
                            isCurrent -> colors.ink
                            isCompleted -> colors.inkSoft
                            else -> colors.muted
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardValidationBox(missingLabels: List<Int>) {
    val colors = DealTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.dangerSoft)
            .border(
                BorderStroke(DealSize.border, colors.danger.copy(alpha = 0.25f)),
                RoundedCornerShape(DealRadius.xl)
            )
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            DealIcons.AlertTriangle,
            contentDescription = null,
            tint = colors.danger,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
            Text(
                stringResource(R.string.wizard_missing),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.danger
            )
            missingLabels.forEach { labelRes ->
                Text(
                    "• ${stringResource(labelRes)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSoft
                )
            }
        }
    }
}

@Composable
private fun WizardBottomBar(activeStep: Int, onBack: () -> Unit, onNext: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (activeStep > 0) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(DealSize.fieldHeight)
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(colors.accent)
            ) {
                Icon(
                    DealIcons.ArrowBack,
                    contentDescription = stringResource(R.string.wizard_back),
                    tint = colors.onBrand
                )
            }
        }

        val buttonText = when {
            activeStep == 3 -> stringResource(R.string.wizard_save_next_skip)
            activeStep < WIZARD_STEPS_COUNT - 1 -> stringResource(R.string.wizard_save_next)
            else -> stringResource(R.string.wizard_save)
        }

        DealButton(
            text = buttonText,
            onClick = onNext,
            variant = DealButtonVariant.Primary,
            trailingIcon = if (activeStep <
                WIZARD_STEPS_COUNT - 1
            ) {
                DealIcons.ArrowForward
            } else {
                DealIcons.Check
            },
            modifier = Modifier
                .weight(1f)
                .height(DealSize.fieldHeight)
        )
    }
}

// =========================================================================
// Step 0: Specs (المواصفات)
// =========================================================================

@Composable
private fun WizardSpecsStep(
    form: SellRequestFormData,
    onFormChange: ((SellRequestFormData) -> SellRequestFormData) -> Unit
) {
    val isAr = appLanguage() == "ar"
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        // Section: Size & rooms
        WizardSectionTitle(stringResource(R.string.wizard_section_size_rooms))

        DealTextField(
            value = if (form.areaM2 > 0) form.areaM2.toInt().toString() else "",
            onValueChange = { str ->
                val v = str.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
                onFormChange { it.copy(areaM2 = v) }
            },
            label = "${stringResource(R.string.wizard_size)} *",
            placeholder = stringResource(R.string.wizard_size_placeholder),
            suffix = stringResource(R.string.wizard_m2),
            keyboardType = KeyboardType.Number
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            WizardStepper(
                label = stringResource(R.string.wizard_bedrooms),
                value = form.bedrooms,
                onValueChange = { v -> onFormChange { it.copy(bedrooms = v) } },
                modifier = Modifier.weight(1f)
            )
            WizardStepper(
                label = stringResource(R.string.wizard_bathrooms),
                value = form.bathrooms,
                onValueChange = { v -> onFormChange { it.copy(bathrooms = v) } },
                modifier = Modifier.weight(1f)
            )
        }

        DealTextField(
            value = form.floor,
            onValueChange = { str -> onFormChange { it.copy(floor = str) } },
            label = stringResource(R.string.wizard_floor),
            placeholder = stringResource(R.string.wizard_floor_hint)
        )

        DealTextField(
            value = form.phaseName,
            onValueChange = { str -> onFormChange { it.copy(phaseName = str) } },
            label = stringResource(R.string.wizard_phase),
            placeholder = stringResource(R.string.wizard_phase_hint)
        )

        DealTextField(
            value = form.unitNumber,
            onValueChange = { str -> onFormChange { it.copy(unitNumber = str) } },
            label = stringResource(R.string.wizard_unit_no),
            placeholder = stringResource(R.string.wizard_unit_no_hint)
        )
        Text(
            stringResource(R.string.wizard_unit_no_note),
            style = MaterialTheme.typography.bodySmall,
            color = DealTheme.colors.muted,
            modifier = Modifier.padding(top = DealSpacing.xxs)
        )

        DealTextField(
            value = if (form.gardenAreaM2 > 0) form.gardenAreaM2.toInt().toString() else "",
            onValueChange = { str ->
                val v = str.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
                onFormChange { it.copy(gardenAreaM2 = v) }
            },
            label = stringResource(R.string.wizard_garden),
            placeholder = stringResource(R.string.wizard_if_any),
            suffix = stringResource(R.string.wizard_m2),
            keyboardType = KeyboardType.Number
        )

        DealTextField(
            value = if (form.roofAreaM2 > 0) form.roofAreaM2.toInt().toString() else "",
            onValueChange = { str ->
                val v = str.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
                onFormChange { it.copy(roofAreaM2 = v) }
            },
            label = stringResource(R.string.wizard_roof),
            placeholder = stringResource(R.string.wizard_if_any),
            suffix = stringResource(R.string.wizard_m2),
            keyboardType = KeyboardType.Number
        )

        // Section: Condition
        WizardSectionTitle(stringResource(R.string.wizard_section_condition))

        val finishingOptions = listOf(
            SelectOption(
                "بدون تشطيب (على المحارة)",
                if (isAr) "بدون تشطيب (على المحارة)" else "Core & Shell"
            ),
            SelectOption("نصف تشطيب", if (isAr) "نصف تشطيب" else "Semi-finished"),
            SelectOption("تشطيب كامل", if (isAr) "تشطيب كامل" else "Finished"),
            SelectOption("ألترا سوبر لوكس", if (isAr) "ألترا سوبر لوكس" else "Ultra-super-lux"),
            SelectOption("مفروش بالكامل", if (isAr) "مفروش بالكامل" else "Furnished")
        )
        val selectedFinishing = finishingOptions.firstOrNull { it.value == form.finishing }?.label
            ?: form.finishing.ifBlank { stringResource(R.string.wizard_finishing_choose) }

        DealSelectField(
            selectedLabel = selectedFinishing,
            options = finishingOptions,
            onSelect = { v -> onFormChange { it.copy(finishing = v) } },
            label = "${stringResource(R.string.wizard_finishing)} *"
        )

        val deliveryOptions = listOf(
            SelectOption("استلام فوري", if (isAr) "استلام فوري" else "Ready"),
            SelectOption("2024", "2024"),
            SelectOption("2025", "2025"),
            SelectOption("2026", "2026"),
            SelectOption("2027", "2027"),
            SelectOption("2028", "2028"),
            SelectOption("2029", "2029"),
            SelectOption("2030", "2030")
        )
        val selectedDelivery =
            deliveryOptions.firstOrNull { it.value == form.deliveryStatus }?.label
                ?: form.deliveryStatus.ifBlank { stringResource(R.string.wizard_delivery_choose) }

        DealSelectField(
            selectedLabel = selectedDelivery,
            options = deliveryOptions,
            onSelect = { v -> onFormChange { it.copy(deliveryStatus = v) } },
            label = "${stringResource(R.string.wizard_delivery)} *"
        )

        val facingOptions = listOf(
            SelectOption("بحري صريح", if (isAr) "بحري صريح" else "North"),
            SelectOption("بحري شرقي", if (isAr) "بحري شرقي" else "North-east"),
            SelectOption("قبلي", if (isAr) "قبلي" else "South"),
            SelectOption("شرقي", if (isAr) "شرقي" else "East"),
            SelectOption("غربي", if (isAr) "غربي" else "West")
        )
        val selectedFacing = facingOptions.firstOrNull { it.value == form.viewOrientation }?.label
            ?: form.viewOrientation.ifBlank { stringResource(R.string.wizard_facing_choose) }

        DealSelectField(
            selectedLabel = selectedFacing,
            options = facingOptions,
            onSelect = { v -> onFormChange { it.copy(viewOrientation = v) } },
            label = stringResource(R.string.wizard_facing)
        )

        // Section: Included
        WizardSectionTitle(stringResource(R.string.wizard_section_included))

        WizardSwitchRow(
            title = stringResource(R.string.wizard_parking),
            checked = form.parkingIncluded,
            onCheckedChange = { v -> onFormChange { it.copy(parkingIncluded = v) } }
        )
        WizardSwitchRow(
            title = stringResource(R.string.wizard_club),
            checked = form.clubhouseIncluded,
            onCheckedChange = { v -> onFormChange { it.copy(clubhouseIncluded = v) } }
        )
        WizardSwitchRow(
            title = stringResource(R.string.wizard_storage),
            checked = form.hasStorageRoom,
            onCheckedChange = { v -> onFormChange { it.copy(hasStorageRoom = v) } }
        )
    }
}

// =========================================================================
// Step 1: Installments (الأقساط)
// =========================================================================

@Composable
private fun WizardInstallmentsStep(
    form: SellRequestFormData,
    onFormChange: ((SellRequestFormData) -> SellRequestFormData) -> Unit
) {
    val colors = DealTheme.colors
    val isAr = appLanguage() == "ar"
    val balance = (form.contractPrice - form.paidAmount).coerceAtLeast(0)
    val total = form.installmentValue * form.installmentsRemainingCount
    val isMismatch = total > 0 && balance > 0 && abs(total - balance).toDouble() / balance > 0.1
    val egp = stringResource(R.string.sell_egp)

    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        // Balance left pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.pill))
                .background(colors.brandSoft)
                .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.sm)
        ) {
            Text(
                stringResource(R.string.wizard_balance_left, formatNumber(balance)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.brand
            )
        }

        // Section: Remaining installments
        WizardSectionTitle(stringResource(R.string.wizard_section_remaining_installments))

        DealTextField(
            value = if (form.installmentValue > 0) formatNumber(form.installmentValue) else "",
            onValueChange = { str ->
                val v = str.filter { it.isDigit() }.toLongOrNull() ?: 0L
                onFormChange { it.copy(installmentValue = v) }
            },
            label = "${stringResource(R.string.wizard_installment_amount)} *",
            placeholder = "125,000",
            suffix = egp,
            keyboardType = KeyboardType.Number
        )

        // Next installment (Month & Year)
        val nextParts = form.nextInstallmentDate.split("-")
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val selectedMonth = nextParts.getOrNull(1).orEmpty()
        val selectedYear = nextParts.getOrNull(0).orEmpty()

        val monthOptions = (1..12).map {
            val num = it.toString().padStart(2, '0')
            SelectOption(num, num)
        }
        val yearOptions = ((currentYear - 1)..(currentYear + 10)).map {
            val y = it.toString()
            SelectOption(y, y)
        }

        Column {
            Text(
                stringResource(R.string.wizard_next_installment),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft,
                modifier = Modifier.padding(bottom = DealSpacing.xs)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                DealSelectField(
                    selectedLabel = selectedMonth.ifBlank { stringResource(R.string.wizard_month) },
                    options = monthOptions,
                    onSelect = { m ->
                        val y = selectedYear.ifBlank { currentYear.toString() }
                        onFormChange { it.copy(nextInstallmentDate = "$y-$m") }
                    },
                    modifier = Modifier.weight(1f)
                )
                DealSelectField(
                    selectedLabel = selectedYear.ifBlank { stringResource(R.string.wizard_year) },
                    options = yearOptions,
                    onSelect = { y ->
                        val m = selectedMonth.ifBlank { "01" }
                        onFormChange { it.copy(nextInstallmentDate = "$y-$m") }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val freqOptions = listOf(
            SelectOption("شهري", if (isAr) "شهري" else "Monthly"),
            SelectOption("ربع سنوي", if (isAr) "ربع سنوي" else "Quarterly"),
            SelectOption("نصف سنوي", if (isAr) "نصف سنوي" else "Semi-annual"),
            SelectOption("سنوي", if (isAr) "سنوي" else "Annual")
        )
        val selectedFreq = freqOptions.firstOrNull { it.value == form.installmentFrequency }?.label
            ?: form.installmentFrequency.ifBlank { stringResource(R.string.wizard_choose) }

        DealSelectField(
            selectedLabel = selectedFreq,
            options = freqOptions,
            onSelect = { v -> onFormChange { it.copy(installmentFrequency = v) } },
            label = "${stringResource(R.string.wizard_paid_every)} *"
        )

        val approxCount = if (form.installmentValue > 0) {
            (balance.toDouble() / form.installmentValue).roundToLong().toInt()
        } else {
            0
        }

        DealTextField(
            value = if (form.installmentsRemainingCount >
                0
            ) {
                form.installmentsRemainingCount.toString()
            } else {
                ""
            },
            onValueChange = { str ->
                val v = str.filter { it.isDigit() }.toIntOrNull() ?: 0
                onFormChange { it.copy(installmentsRemainingCount = v) }
            },
            label = stringResource(R.string.wizard_installments_left),
            placeholder = if (approxCount > 0) approxCount.toString() else "20",
            keyboardType = KeyboardType.Number
        )
        if (approxCount > 0 && form.installmentsRemainingCount == 0) {
            Text(
                stringResource(R.string.wizard_installments_left_hint, approxCount.toString()),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                modifier = Modifier.padding(top = DealSpacing.xxs)
            )
        }

        // Calculation comparison banner
        if (total > 0) {
            val bg = if (isMismatch) colors.dangerSoft else colors.paper
            val iconTint = if (isMismatch) colors.danger else colors.ink
            val msg = if (isMismatch) {
                stringResource(
                    R.string.wizard_installment_calc_mismatch,
                    "${formatNumber(total)} $egp",
                    "${formatNumber(balance)} $egp"
                )
            } else {
                stringResource(
                    R.string.wizard_installment_calc_ok,
                    "${formatNumber(total)} $egp",
                    "${formatNumber(balance)} $egp"
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(bg)
                    .padding(DealSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                Icon(
                    if (isMismatch) DealIcons.AlertTriangle else DealIcons.Check,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(msg, style = MaterialTheme.typography.bodyMedium, color = colors.inkSoft)
            }
        }

        // Section: Extra figures
        WizardSectionTitle(stringResource(R.string.wizard_section_extra_figures))

        DealTextField(
            value = if (form.downPaymentOriginal >
                0
            ) {
                formatNumber(form.downPaymentOriginal)
            } else {
                ""
            },
            onValueChange = { str ->
                val v = str.filter { it.isDigit() }.toLongOrNull() ?: 0L
                onFormChange { it.copy(downPaymentOriginal = v) }
            },
            label = stringResource(R.string.wizard_down_payment),
            placeholder = "500,000",
            suffix = egp,
            keyboardType = KeyboardType.Number
        )

        DealTextField(
            value = if (form.currentMarketPrice > 0) formatNumber(form.currentMarketPrice) else "",
            onValueChange = { str ->
                val v = str.filter { it.isDigit() }.toLongOrNull() ?: 0L
                onFormChange { it.copy(currentMarketPrice = v) }
            },
            label = stringResource(R.string.wizard_market_price),
            placeholder = "9,000,000",
            suffix = egp,
            keyboardType = KeyboardType.Number
        )
        Text(
            stringResource(R.string.wizard_market_price_hint),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            modifier = Modifier.padding(top = DealSpacing.xxs)
        )
    }
}

// =========================================================================
// Step 2: Dues & fees (المديونية والرسوم)
// =========================================================================

@Composable
private fun WizardDuesStep(
    form: SellRequestFormData,
    onFormChange: ((SellRequestFormData) -> SellRequestFormData) -> Unit
) {
    val colors = DealTheme.colors
    val isAr = appLanguage() == "ar"
    val egp = stringResource(R.string.sell_egp)

    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        // Section: Dues
        WizardSectionTitle(stringResource(R.string.wizard_section_dues))

        WizardSwitchCard(
            title = stringResource(R.string.wizard_overdue_fines),
            hint = stringResource(R.string.wizard_overdue_fines_hint),
            checked = form.hasLatePenalties,
            onCheckedChange = { v -> onFormChange { it.copy(hasLatePenalties = v) } },
            activeTrackColor = colors.danger
        ) {
            Column(
                modifier = Modifier.padding(top = DealSpacing.md),
                verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
            ) {
                DealTextField(
                    value = if (form.latePenaltiesAmount >
                        0
                    ) {
                        formatNumber(form.latePenaltiesAmount)
                    } else {
                        ""
                    },
                    onValueChange = { str ->
                        val v = str.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        onFormChange { it.copy(latePenaltiesAmount = v) }
                    },
                    label = "${stringResource(R.string.wizard_overdue_amount)} *",
                    placeholder = "80,000",
                    suffix = egp,
                    keyboardType = KeyboardType.Number
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = form.deductPenaltiesFromPrice,
                        onCheckedChange = { v ->
                            onFormChange { it.copy(deductPenaltiesFromPrice = v) }
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.brand,
                            checkmarkColor = colors.onBrand
                        )
                    )
                    Text(
                        stringResource(R.string.wizard_deduct_penalties),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSoft
                    )
                }
            }
        }

        WizardSwitchCard(
            title = stringResource(R.string.wizard_maintenance_deposit),
            checked = form.maintenanceDepositPaid,
            onCheckedChange = { v -> onFormChange { it.copy(maintenanceDepositPaid = v) } }
        )

        // Section: Fees & Tax
        WizardSectionTitle(stringResource(R.string.wizard_section_fees_tax))

        Text(
            stringResource(R.string.wizard_fees_tax_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.paper)
                .padding(DealSpacing.lg)
        ) {
            Text(
                stringResource(R.string.wizard_transfer_fee_note),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft
            )
        }

        val taxCatOptions = listOf(
            SelectOption("", if (isAr) "مش عارف" else "Don't know"),
            SelectOption("residential_exempt", if (isAr) "سكني (معفي)" else "Residential (exempt)"),
            SelectOption("commercial_vat", if (isAr) "تجاري / إداري" else "Commercial (VAT)"),
            SelectOption("business_tax", if (isAr) "مملوكة لشركة" else "Company-owned")
        )
        val selectedTaxCat = taxCatOptions.firstOrNull { it.value == form.taxCategory }?.label
            ?: stringResource(R.string.wizard_choose)

        DealSelectField(
            selectedLabel = selectedTaxCat,
            options = taxCatOptions,
            onSelect = { v -> onFormChange { it.copy(taxCategory = v) } },
            label = stringResource(R.string.wizard_tax_category)
        )

        val taxBearerOptions = listOf(
            SelectOption("حسب القانون", if (isAr) "حسب القانون" else "By law"),
            SelectOption("بائع", if (isAr) "أنا" else "Me"),
            SelectOption("مشتري", if (isAr) "المشتري" else "Buyer"),
            SelectOption("معفى", if (isAr) "معفاة" else "Exempt")
        )
        val selectedTaxBearer = taxBearerOptions.firstOrNull { it.value == form.taxBearer }?.label
            ?: stringResource(R.string.wizard_choose)

        DealSelectField(
            selectedLabel = selectedTaxBearer,
            options = taxBearerOptions,
            onSelect = { v -> onFormChange { it.copy(taxBearer = v) } },
            label = stringResource(R.string.wizard_tax_bearer)
        )
    }
}

// =========================================================================
// Step 3: Sell faster? (تبيع أسرع؟)
// =========================================================================

@Composable
private fun WizardFasterStep(
    form: SellRequestFormData,
    onFormChange: ((SellRequestFormData) -> SellRequestFormData) -> Unit
) {
    val colors = DealTheme.colors
    val egp = stringResource(R.string.sell_egp)

    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        WizardSectionTitle(stringResource(R.string.wizard_section_faster))

        WizardSwitchCard(
            title = stringResource(R.string.wizard_discount_label),
            hint = stringResource(R.string.wizard_discount_hint),
            checked = form.willingToDiscount,
            onCheckedChange = { v -> onFormChange { it.copy(willingToDiscount = v) } },
            activeTrackColor = colors.accent
        ) {
            Column(modifier = Modifier.padding(top = DealSpacing.md)) {
                DealTextField(
                    value = if (form.discountAmount > 0) formatNumber(form.discountAmount) else "",
                    onValueChange = { str ->
                        val v = str.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        onFormChange { it.copy(discountAmount = v) }
                    },
                    label = "${stringResource(R.string.wizard_discount_amount)} *",
                    placeholder = "100,000",
                    suffix = egp,
                    keyboardType = KeyboardType.Number
                )
            }
        }

        WizardSwitchCard(
            title = stringResource(R.string.wizard_negotiable),
            hint = stringResource(R.string.wizard_negotiable_hint),
            checked = form.negotiable,
            onCheckedChange = { v -> onFormChange { it.copy(negotiable = v) } }
        )

        WizardSwitchCard(
            title = stringResource(R.string.wizard_cash_two),
            hint = stringResource(R.string.wizard_cash_two_hint),
            checked = form.acceptsCashInstallments,
            onCheckedChange = { v -> onFormChange { it.copy(acceptsCashInstallments = v) } }
        ) {
            Column(modifier = Modifier.padding(top = DealSpacing.md)) {
                DealTextField(
                    value = form.cashInstallmentNotes,
                    onValueChange = { str -> onFormChange { it.copy(cashInstallmentNotes = str) } },
                    placeholder = stringResource(R.string.wizard_cash_two_notes_placeholder),
                    singleLine = false
                )
            }
        }

        WizardSwitchCard(
            title = stringResource(R.string.wizard_swap),
            hint = stringResource(R.string.wizard_swap_hint),
            checked = form.eligibleForSwap,
            onCheckedChange = { v -> onFormChange { it.copy(eligibleForSwap = v) } }
        ) {
            Column(modifier = Modifier.padding(top = DealSpacing.md)) {
                DealTextField(
                    value = form.swapTargetType,
                    onValueChange = { str -> onFormChange { it.copy(swapTargetType = str) } },
                    placeholder = stringResource(R.string.wizard_swap_placeholder)
                )
            }
        }
    }
}

// =========================================================================
// Step 4: Documents (المستندات)
// =========================================================================

@Composable
private fun WizardDocsStep(
    form: SellRequestFormData,
    onFormChange: ((SellRequestFormData) -> SellRequestFormData) -> Unit
) {
    val colors = DealTheme.colors
    var mockContractUploaded by remember { mutableStateOf(false) }
    var mockReceiptUploaded by remember { mutableStateOf(false) }
    var mockIdUploaded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        WizardSectionTitle(stringResource(R.string.wizard_section_docs))

        // Privacy alert box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.paper)
                .padding(DealSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            Icon(
                DealIcons.ShieldCheck,
                contentDescription = null,
                tint = colors.ink,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                stringResource(R.string.wizard_docs_privacy),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft
            )
        }

        // 3 Document items
        WizardDocItem(
            title = stringResource(R.string.wizard_doc_contract),
            hint = stringResource(R.string.wizard_doc_contract_hint),
            uploaded = mockContractUploaded,
            onUploadClick = { mockContractUploaded = !mockContractUploaded }
        )

        WizardDocItem(
            title = stringResource(R.string.wizard_doc_receipts),
            hint = stringResource(R.string.wizard_doc_receipts_hint),
            uploaded = mockReceiptUploaded,
            onUploadClick = { mockReceiptUploaded = !mockReceiptUploaded }
        )

        WizardDocItem(
            title = stringResource(R.string.wizard_doc_id),
            hint = stringResource(R.string.wizard_doc_id_hint),
            uploaded = mockIdUploaded,
            onUploadClick = { mockIdUploaded = !mockIdUploaded }
        )
    }
}

@Composable
private fun WizardDocItem(
    title: String,
    hint: String,
    uploaded: Boolean,
    onUploadClick: () -> Unit
) {
    val colors = DealTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxl))
            .padding(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Icon(
            if (uploaded) DealIcons.Check else DealIcons.FileUp,
            contentDescription = null,
            tint = if (uploaded) colors.onBrand else colors.brand,
            modifier = Modifier
                .size(DealSize.headerButton)
                .clip(CircleShape)
                .background(if (uploaded) colors.brand else colors.brandSoft)
                .padding(DealSpacing.md)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink
            )
            Text(
                hint,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
        Text(
            if (uploaded) {
                stringResource(
                    R.string.wizard_doc_uploaded
                )
            } else {
                stringResource(R.string.wizard_doc_upload_button)
            },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (uploaded) colors.brand else colors.accent,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.md))
                .clickable { onUploadClick() }
                .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xs)
        )
    }
}

// =========================================================================
// Helpers
// =========================================================================

@Composable
private fun WizardSectionTitle(title: String) {
    Text(
        title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = DealTheme.colors.muted,
        modifier = Modifier.padding(bottom = DealSpacing.xs)
    )
}

@Composable
private fun WizardStepper(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 8
) {
    val colors = DealTheme.colors
    Column(modifier) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft,
            modifier = Modifier.padding(bottom = DealSpacing.xs)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = DealSize.fieldHeight)
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.field)
                .border(
                    BorderStroke(DealSize.border, colors.fieldBorder),
                    RoundedCornerShape(DealRadius.xl)
                )
                .padding(horizontal = DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { if (value > min) onValueChange(value - 1) },
                enabled = value > min
            ) {
                Text(
                    "−",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (value > min) colors.ink else colors.muted
                )
            }
            Text(
                value.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            IconButton(
                onClick = { if (value < max) onValueChange(value + 1) },
                enabled = value < max
            ) {
                Text(
                    "+",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (value < max) colors.ink else colors.muted
                )
            }
        }
    }
}

@Composable
private fun WizardSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xl))
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onBrand,
                checkedTrackColor = colors.brand,
                uncheckedThumbColor = colors.muted,
                uncheckedTrackColor = colors.line
            )
        )
    }
}

@Composable
private fun WizardSwitchCard(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    activeTrackColor: Color? = null,
    content: (@Composable () -> Unit)? = null
) {
    val colors = DealTheme.colors
    val isDanger = checked && activeTrackColor == colors.danger
    val bg = if (isDanger) colors.dangerSoft else colors.surface
    val border = if (isDanger) colors.danger.copy(alpha = 0.25f) else colors.line
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(bg)
            .border(BorderStroke(DealSize.border, border), RoundedCornerShape(DealRadius.xl))
            .padding(DealSpacing.lg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = DealSpacing.md)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.ink
                )
                if (hint != null) {
                    Text(
                        hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onBrand,
                    checkedTrackColor = activeTrackColor ?: colors.brand,
                    uncheckedThumbColor = colors.muted,
                    uncheckedTrackColor = colors.line
                )
            )
        }
        if (checked && content != null) {
            content()
        }
    }
}
