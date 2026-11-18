package com.korashigroup.deal.feature.legal.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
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
import com.korashigroup.deal.core.util.SupportContacts
import com.korashigroup.deal.feature.legal.domain.LegalSection

/**
 * Top header showing document title and last updated date with calendar icon.
 */
@Composable
internal fun LegalDocHeader(title: String, lastUpdated: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Icon(
                DealIcons.Calendar,
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = lastUpdated,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
    }
}

/**
 * "In short" / "الخلاصة" summary card with checkmark bullet items matching website component O0.
 */
@Composable
internal fun LegalSummaryCard(
    summaryTitle: String,
    points: List<String>,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.brandSoft)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            text = summaryTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.brandInk
        )
        points.forEach { point ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    DealIcons.CircleCheck,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(top = 2.dp)
                )
                Text(
                    text = point,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

/**
 * Expandable Table of Contents card matching website component O0.
 */
@Composable
internal fun LegalContentsCard(
    contentsTitle: String,
    sections: List<LegalSection>,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSectionClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.md)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(horizontal = DealSpacing.sm, vertical = DealSpacing.xs),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = contentsTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.muted
            )
            Icon(
                DealIcons.ChevronDown,
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier
                    .size(16.dp)
                    .rotate(if (isExpanded) 180f else 0f)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = DealSpacing.xs)
            ) {
                HorizontalDivider(color = colors.line)
                sections.forEachIndexed { index, section ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(DealRadius.sm))
                            .clickable(role = Role.Button) { onSectionClick(index) }
                            .padding(vertical = DealSpacing.sm, horizontal = DealSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
                    ) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = colors.muted
                        )
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSoft
                        )
                    }
                }
            }
        }
    }
}

/**
 * Single unified document card containing all legal sections and the support questions footer,
 * exactly matching website component O0.
 */
@Composable
internal fun LegalDocumentCard(
    sections: List<LegalSection>,
    supportQuestion: String,
    onWhatsApp: () -> Unit,
    onHotline: () -> Unit,
    modifier: Modifier = Modifier,
    requesters: List<BringIntoViewRequester>? = null,
    footer: @Composable (() -> Unit)? = null
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(36.dp)
    ) {
        sections.forEachIndexed { index, section ->
            val requester = requesters?.getOrNull(index)
            LegalSectionItem(
                index = index,
                section = section,
                modifier = if (requester != null) {
                    Modifier.bringIntoViewRequester(requester)
                } else {
                    Modifier
                }
            )
        }

        if (footer != null) {
            footer()
        }

        LegalSupportFooter(
            questionText = supportQuestion,
            onWhatsApp = onWhatsApp,
            onHotline = onHotline
        )
    }
}

/**
 * Banner linking to the plain rules version ("عاوز الكلام ده ببساطة؟" / "Want the plain version?").
 */
@Composable
internal fun RulesBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(DealSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            DealIcons.ScrollText,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(24.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            Text(
                text = stringResource(R.string.terms_plain_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink
            )
            Text(
                text = stringResource(R.string.terms_plain_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
    }
}

/**
 * Individual legal section item within the document card.
 */
@Composable
internal fun LegalSectionItem(index: Int, section: LegalSection, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Text(
                text = "${index + 1}.",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.brand
            )
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            section.paragraphs.forEach { paragraph ->
                if (paragraph.startsWith("• ")) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 9.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(colors.brand)
                        )
                        ParagraphText(
                            text = paragraph.removePrefix("• "),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (paragraph.endsWith(":") || paragraph.endsWith(": ")) {
                    Text(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink,
                        modifier = Modifier.padding(top = DealSpacing.xs)
                    )
                } else {
                    ParagraphText(
                        text = paragraph,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Renders paragraph text with inline DEAL logo badge support when "DEAL" appears in text.
 */
@Composable
private fun ParagraphText(text: String, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val dealTarget = if (text.contains("\"DEAL\"")) {
        "\"DEAL\""
    } else if (text.contains("DEAL")) {
        "DEAL"
    } else {
        null
    }

    if (dealTarget != null) {
        val inlineContentId = "deal_logo"
        val parts = text.split(dealTarget)
        val annotated = buildAnnotatedString {
            parts.forEachIndexed { i, part ->
                append(part)
                if (i < parts.size - 1) {
                    appendInlineContent(inlineContentId, "[DEAL]")
                }
            }
        }
        val inlineContent = mapOf(
            inlineContentId to InlineTextContent(
                Placeholder(
                    width = 46.sp,
                    height = 16.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_deal),
                    contentDescription = "DEAL",
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
        Text(
            text = annotated,
            inlineContent = inlineContent,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft,
            lineHeight = 24.sp,
            modifier = modifier
        )
    } else {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSoft,
            lineHeight = 24.sp,
            modifier = modifier
        )
    }
}

/**
 * Support questions footer card matching website component O0.
 */
@Composable
internal fun LegalSupportFooter(
    questionText: String,
    onWhatsApp: () -> Unit,
    onHotline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.paper)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Text(
            text = questionText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.ink
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DealButton(
                text = SupportContacts.HOTLINE,
                onClick = onHotline,
                leadingIcon = DealIcons.Phone,
                variant = DealButtonVariant.Accent,
                modifier = Modifier.weight(1f)
            )
            DealButton(
                text = stringResource(R.string.home_whatsapp),
                onClick = onWhatsApp,
                leadingIcon = DealIcons.MessageCircle,
                variant = DealButtonVariant.Primary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
