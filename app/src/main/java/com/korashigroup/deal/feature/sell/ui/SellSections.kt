package com.korashigroup.deal.feature.sell.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.component.DealPhoneField
import com.korashigroup.deal.core.designsystem.component.DealTextField
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.PhoneCountry
import com.korashigroup.deal.feature.sell.domain.SellPayout

/** Orange "One minute · free · no fee for you" pill, big title and the reassuring subtitle. */
@Composable
internal fun SellIntro() {
    val colors = DealTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
        Row(
            Modifier
                .clip(RoundedCornerShape(DealRadius.pill))
                .background(colors.accentSoft)
                .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(
                DealIcons.Clock,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(DealSize.iconSmall)
            )
            Text(
                stringResource(R.string.sell_badge),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.accent
            )
        }
        Text(
            stringResource(R.string.sell_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink
        )
        Text(
            stringResource(R.string.sell_subtitle),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Normal,
            color = colors.inkSoft
        )
    }
}

/** What you paid · Sells faster · Private: three white cards with an icon tile. */
@Composable
internal fun SellPoints() {
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        PointCard(DealIcons.Coins, R.string.sell_point_paid_title, R.string.sell_point_paid_text)
        PointCard(
            DealIcons.TrendingDown,
            R.string.sell_point_faster_title,
            R.string.sell_point_faster_text
        )
        PointCard(
            DealIcons.EyeOff,
            R.string.sell_point_private_title,
            R.string.sell_point_private_text
        )
    }
}

@Composable
private fun PointCard(icon: ImageVector, title: Int, text: Int) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.xl))
                .background(colors.brandSoft)
                .padding(DealSpacing.md)
        )
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(text),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSoft
            )
        }
    }
}

/** The light-blue "Behind on installments or have fines?" note. */
@Composable
internal fun ArrearsNote() {
    InfoNote(
        title = stringResource(R.string.sell_arrears_title),
        text = stringResource(R.string.sell_arrears_text)
    )
}

/** The light-blue "What happens next?" note under the form. */
@Composable
internal fun NextStepsNote() {
    InfoNote(
        title = stringResource(R.string.sell_next_steps_title),
        text = stringResource(R.string.sell_next_steps_text)
    )
}

@Composable
private fun InfoNote(title: String, text: String) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.brandSoft)
            .padding(DealSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Icon(DealIcons.ShieldCheck, contentDescription = null, tint = colors.brand)
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(text, style = MaterialTheme.typography.bodyLarge, color = colors.brandInk)
        }
    }
}

/** The white form card: "Missing:" box, step strip, the current step, Back/Next and the WhatsApp way out. */
@Composable
internal fun SellFormCard(state: SellState, onIntent: (SellIntent) -> Unit) {
    WhiteCard {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxl)) {
            if (state.missing.isNotEmpty()) MissingBox(state.missing)
            StepStrip(state.step, onStepClick = { onIntent(SellIntent.StepClicked(it)) })
            when (state.step) {
                SellStep.Details -> DetailsStep(state, onIntent)
                SellStep.Unit -> UnitStep(state, onIntent)
                SellStep.Money -> MoneyStep(state, onIntent)
                SellStep.Photos -> PapersStep(state, onIntent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                if (state.step != SellStep.Details) {
                    DealButton(
                        text = stringResource(R.string.action_back),
                        onClick = { onIntent(SellIntent.BackClicked) },
                        variant = DealButtonVariant.Accent,
                        contentPadding = PaddingValues(horizontal = DealSpacing.xl)
                    )
                }
                if (state.step != SellStep.Photos) {
                    DealButton(
                        text = stringResource(R.string.sell_next),
                        onClick = { onIntent(SellIntent.NextClicked) },
                        trailingIcon = DealIcons.ArrowForward,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    DealButton(
                        text = stringResource(
                            if (state.sending) R.string.sell_sending else R.string.sell_send
                        ),
                        onClick = { onIntent(SellIntent.SendClicked) },
                        leadingIcon = DealIcons.Send,
                        enabled = !state.sending,
                        contentPadding = PaddingValues(horizontal = DealSpacing.md),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            state.sendError?.let { SendError(stringResource(it), state.sendErrorDetails) }
            if (state.step == SellStep.Photos) {
                TermsLine(onTerms = { onIntent(SellIntent.TermsClicked) })
            }
            WhatsAppButton(onClick = { onIntent(SellIntent.WhatsAppClicked) })
        }
    }
}

/** Why the request did not go, in the website's red box under the buttons, with the server's reasons as bullets. */
@Composable
private fun SendError(text: String, details: List<String>) {
    val colors = DealTheme.colors
    val body = if (details.isEmpty()) text else text + details.joinToString("") { "\n• $it" }
    Text(
        body,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.danger,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.dangerSoft)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md)
    )
}

/**
 * "By sending you agree to the Terms and Privacy policy". The app has no privacy page yet, so both links open the
 * terms placeholder for now.
 */
@Composable
private fun TermsLine(onTerms: () -> Unit) {
    val colors = DealTheme.colors
    val terms = stringResource(R.string.sell_terms_link)
    val privacy = stringResource(R.string.sell_privacy_link)
    val line = stringResource(R.string.sell_terms_line, terms, privacy)
    val linkStyle =
        TextLinkStyles(SpanStyle(color = colors.brand, fontWeight = FontWeight.SemiBold))
    Text(
        buildAnnotatedString {
            append(line)
            listOf(terms, privacy).forEach { word ->
                val start = line.indexOf(word)
                if (start >= 0) {
                    addLink(
                        LinkAnnotation.Clickable(word, linkStyle) { onTerms() },
                        start,
                        start + word.length
                    )
                }
            }
        },
        style = MaterialTheme.typography.bodyMedium,
        color = colors.muted
    )
}

@Composable
private fun MissingBox(missing: List<SellMissing>) {
    val colors = DealTheme.colors
    val names = missing.map { stringResource(it.label) }
        .joinToString(stringResource(R.string.sell_missing_separator))
    val full = stringResource(R.string.sell_missing, names)
    val prefixEnd = full.indexOf(names)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.dangerSoft)
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            DealIcons.AlertTriangle,
            contentDescription = null,
            tint = colors.danger,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = colors.danger, fontWeight = FontWeight.SemiBold)) {
                    append(full.substring(0, prefixEnd))
                }
                append(names)
                append(full.substring(prefixEnd + names.length))
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft,
            modifier = Modifier.weight(1f)
        )
    }
}

/** Numbered pills joined by short lines; it scrolls sideways when the labels do not fit, as on iOS. */
@Composable
private fun StepStrip(current: SellStep, onStepClick: (SellStep) -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        SellStep.entries.forEach { step ->
            if (step.ordinal > 0) {
                Box(
                    Modifier
                        .width(DealSpacing.lg)
                        .height(DealSize.border)
                        .background(colors.line)
                )
            }
            StepPill(step, current, onClick = { onStepClick(step) })
        }
    }
}

@Composable
private fun StepPill(step: SellStep, current: SellStep, onClick: () -> Unit) {
    val colors = DealTheme.colors
    val isCurrent = step == current
    val isDone = step < current
    Row(
        Modifier
            .clip(RoundedCornerShape(DealRadius.pill))
            .background(if (isCurrent) colors.brand else colors.surface)
            .selectable(
                selected = isCurrent,
                enabled = isDone,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(
                start = DealSpacing.xs,
                end = DealSpacing.md,
                top = DealSpacing.xs,
                bottom = DealSpacing.xs
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Box(
            Modifier
                .size(DealSize.badgeHeight + DealSpacing.xs)
                .clip(CircleShape)
                .background(
                    when {
                        isCurrent -> colors.surface
                        isDone -> colors.brand
                        else -> colors.line
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Icon(
                    DealIcons.Check,
                    contentDescription = null,
                    tint = colors.onBrand,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            } else {
                Text(
                    step.number.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrent) colors.brand else colors.muted
                )
            }
        }
        Text(
            stringResource(step.label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            color = when {
                isCurrent -> colors.onBrand
                isDone -> colors.brand
                else -> colors.muted
            }
        )
    }
}

/**
 * Step 1, as on the website: the owner's name as in the contract, their WhatsApp number, an optional number to
 * call (any country) and their nationality.
 */
@Composable
private fun DetailsStep(state: SellState, onIntent: (SellIntent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        Column {
            RequiredLabel(stringResource(R.string.sell_owner_name))
            DealTextField(
                value = state.ownerName,
                onValueChange = { onIntent(SellIntent.NameChanged(it)) },
                isError = SellMissing.Name in state.missing,
                imeAction = ImeAction.Next
            )
        }
        Column {
            RequiredLabel(stringResource(R.string.sell_owner_mobile))
            DealPhoneField(
                value = state.ownerMobile.number,
                onValueChange = { onIntent(SellIntent.MobileChanged(it)) },
                country = state.ownerMobile.country,
                onCountryChange = { onIntent(SellIntent.MobileCountryChanged(it)) },
                isError = SellMissing.Mobile in state.missing,
                imeAction = ImeAction.Next
            )
        }
        Column {
            Text(
                stringResource(R.string.sell_owner_alt_phone),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DealTheme.colors.ink,
                modifier = Modifier.padding(bottom = DealSpacing.sm)
            )
            DealPhoneField(
                value = state.ownerAltPhone.number,
                onValueChange = { onIntent(SellIntent.AltPhoneChanged(it)) },
                country = state.ownerAltPhone.country,
                onCountryChange = { onIntent(SellIntent.AltPhoneCountryChanged(it)) },
                isError = SellMissing.AltPhone in state.missing,
                imeAction = ImeAction.Done
            )
        }
        MenuPicker(
            label = stringResource(R.string.sell_owner_nationality),
            value = stringResource(state.ownerNationality.nationality),
            placeholder = "",
            items = PhoneCountry.entries.map { it to stringResource(it.nationality) },
            itemLabel = { it.second },
            onSelect = { onIntent(SellIntent.NationalitySelected(it.first)) }
        )
    }
}

/** The website's nationality words for each country it lists (its `Vc` list). */
private val PhoneCountry.nationality: Int
    @StringRes get() = when (this) {
        PhoneCountry.EG -> R.string.nationality_eg
        PhoneCountry.SA -> R.string.nationality_sa
        PhoneCountry.AE -> R.string.nationality_ae
        PhoneCountry.KW -> R.string.nationality_kw
        PhoneCountry.QA -> R.string.nationality_qa
        PhoneCountry.BH -> R.string.nationality_bh
        PhoneCountry.OM -> R.string.nationality_om
        PhoneCountry.JO -> R.string.nationality_jo
        PhoneCountry.LB -> R.string.nationality_lb
        PhoneCountry.PS -> R.string.nationality_ps
        PhoneCountry.SY -> R.string.nationality_sy
        PhoneCountry.IQ -> R.string.nationality_iq
        PhoneCountry.YE -> R.string.nationality_ye
        PhoneCountry.SD -> R.string.nationality_sd
        PhoneCountry.LY -> R.string.nationality_ly
        PhoneCountry.TN -> R.string.nationality_tn
        PhoneCountry.DZ -> R.string.nationality_dz
        PhoneCountry.MA -> R.string.nationality_ma
        PhoneCountry.US -> R.string.nationality_us
        PhoneCountry.GB -> R.string.nationality_gb
        PhoneCountry.DE -> R.string.nationality_de
        PhoneCountry.FR -> R.string.nationality_fr
        PhoneCountry.IT -> R.string.nationality_it
    }

/** A bold field label with the red required star, as on iOS (the shared field's label has no star). */
@Composable
internal fun RequiredLabel(text: String) {
    val colors = DealTheme.colors
    Text(
        buildAnnotatedString {
            append(text)
            withStyle(SpanStyle(color = colors.danger)) { append(" *") }
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.ink,
        modifier = Modifier.padding(bottom = DealSpacing.sm)
    )
}

@Composable
private fun WhatsAppButton(onClick: () -> Unit) {
    val colors = DealTheme.colors
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(DealRadius.xl),
        border = BorderStroke(DealSize.border, colors.line),
        contentPadding = PaddingValues(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                DealIcons.MessageCircle,
                contentDescription = null,
                tint = colors.inkSoft,
                modifier = Modifier.size(DealSize.iconSmall)
            )
            Text(
                stringResource(R.string.sell_whatsapp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.inkSoft
            )
        }
    }
}

/** "What you'll get back" under the form: the payout once the money step has a contract price and amount paid. */
@Composable
internal fun GetBackCard(payout: SellPayout?) {
    WhiteCard { GetBackContent(payout) }
}

/** "Sign in first to list your unit": shown in place of the sell form card when signed out. */
@Composable
internal fun SignedOutSellCard(onLogin: () -> Unit) {
    val colors = DealTheme.colors
    WhiteCard {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = DealSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Icon(
                DealIcons.Lock,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier
                    .size(DealSize.headerButton + DealSpacing.lg)
                    .clip(CircleShape)
                    .background(colors.brandSoft)
                    .padding(DealSpacing.md)
            )
            Text(
                stringResource(R.string.sell_signed_out_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                textAlign = TextAlign.Center
            )
            Text(
                stringResource(R.string.sell_signed_out_text),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSoft,
                textAlign = TextAlign.Center
            )
            DealButton(
                text = stringResource(R.string.sell_signed_out_login),
                onClick = onLogin,
                leadingIcon = DealIcons.CircleUser,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun WhiteCard(content: @Composable () -> Unit) {
    val colors = DealTheme.colors
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl)
    ) { content() }
}

@DealPreviews
@Composable
private fun SellFormCardPreview() {
    DealPreviewSurface {
        SellFormCard(SellState(step = SellStep.Money), onIntent = {})
    }
}
