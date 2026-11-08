package com.korashigroup.deal.feature.inquiries.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.korashigroup.deal.core.util.SupportContacts

private val StepIconSize = DealSize.headerButton + DealSpacing.sm

enum class ThanksKind(val id: String) {
    VIEWING("viewing"),
    STATEMENT("statement"),
    SWAP("swap"),
    SELL("sell"),
    CONTACT("contact");

    companion object {
        fun fromId(id: String?): ThanksKind =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: VIEWING
    }
}

internal data class ThanksStepItem(val icon: ImageVector, val titleRes: Int, val descRes: Int)

@Composable
fun ThanksScreen(
    kind: ThanksKind,
    inquiryId: Int?,
    referenceCode: String?,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val titleRes = when (kind) {
        ThanksKind.VIEWING -> R.string.thanks_title_viewing
        ThanksKind.STATEMENT -> R.string.thanks_title_statement
        ThanksKind.SWAP -> R.string.thanks_title_swap
        ThanksKind.SELL -> R.string.thanks_title_sell
        ThanksKind.CONTACT -> R.string.thanks_title_contact
    }

    val subtitleRes = when (kind) {
        ThanksKind.VIEWING -> R.string.thanks_subtitle_viewing
        ThanksKind.STATEMENT -> R.string.thanks_subtitle_statement
        ThanksKind.SWAP -> R.string.thanks_subtitle_swap
        ThanksKind.SELL -> R.string.thanks_subtitle_sell
        ThanksKind.CONTACT -> R.string.thanks_subtitle_contact
    }

    val steps = when (kind) {
        ThanksKind.VIEWING -> listOf(
            ThanksStepItem(
                DealIcons.Phone,
                R.string.thanks_step_viewing_1_title,
                R.string.thanks_step_viewing_1_desc
            ),
            ThanksStepItem(
                DealIcons.CalendarPlus,
                R.string.thanks_step_viewing_2_title,
                R.string.thanks_step_viewing_2_desc
            ),
            ThanksStepItem(
                DealIcons.BadgeCheck,
                R.string.thanks_step_viewing_3_title,
                R.string.thanks_step_viewing_3_desc
            )
        )

        ThanksKind.STATEMENT -> listOf(
            ThanksStepItem(
                DealIcons.Phone,
                R.string.thanks_step_statement_1_title,
                R.string.thanks_step_statement_1_desc
            ),
            ThanksStepItem(
                DealIcons.FileSearch,
                R.string.thanks_step_statement_2_title,
                R.string.thanks_step_statement_2_desc
            ),
            ThanksStepItem(
                DealIcons.BadgeCheck,
                R.string.thanks_step_statement_3_title,
                R.string.thanks_step_statement_3_desc
            )
        )

        ThanksKind.SWAP -> listOf(
            ThanksStepItem(
                DealIcons.Phone,
                R.string.thanks_step_swap_1_title,
                R.string.thanks_step_swap_1_desc
            ),
            ThanksStepItem(
                DealIcons.ArrowLeftRight,
                R.string.thanks_step_swap_2_title,
                R.string.thanks_step_swap_2_desc
            ),
            ThanksStepItem(
                DealIcons.BadgeCheck,
                R.string.thanks_step_swap_3_title,
                R.string.thanks_step_swap_3_desc
            )
        )

        ThanksKind.SELL -> listOf(
            ThanksStepItem(
                DealIcons.Phone,
                R.string.thanks_step_sell_1_title,
                R.string.thanks_step_sell_1_desc
            ),
            ThanksStepItem(
                DealIcons.FileSearch,
                R.string.thanks_step_sell_2_title,
                R.string.thanks_step_sell_2_desc
            ),
            ThanksStepItem(
                DealIcons.Users,
                R.string.thanks_step_sell_3_title,
                R.string.thanks_step_sell_3_desc
            )
        )

        ThanksKind.CONTACT -> listOf(
            ThanksStepItem(
                DealIcons.FileSearch,
                R.string.thanks_step_contact_1_title,
                R.string.thanks_step_contact_1_desc
            ),
            ThanksStepItem(
                DealIcons.Phone,
                R.string.thanks_step_contact_2_title,
                R.string.thanks_step_contact_2_desc
            ),
            ThanksStepItem(
                DealIcons.MessageCircle,
                R.string.thanks_step_contact_3_title,
                R.string.thanks_step_contact_3_desc
            )
        )
    }

    val whatsAppMessage = when {
        kind == ThanksKind.VIEWING && !referenceCode.isNullOrBlank() && inquiryId != null ->
            stringResource(
                R.string.thanks_whatsapp_msg_viewing,
                referenceCode,
                inquiryId.toString()
            )

        inquiryId != null ->
            stringResource(R.string.thanks_whatsapp_msg_generic, inquiryId.toString())

        else ->
            stringResource(R.string.contact_whatsapp_prefill)
    }

    ThanksContent(
        titleRes = titleRes,
        subtitleRes = subtitleRes,
        inquiryId = inquiryId,
        referenceCode = referenceCode,
        steps = steps,
        onCopyReference = { textToCopy ->
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText(textToCopy, textToCopy))
            Toast.makeText(context, R.string.thanks_reference_copied, Toast.LENGTH_SHORT).show()
        },
        onWhatsAppClick = {
            uriHandler.openUri(SupportContacts.whatsAppUrl(whatsAppMessage))
        },
        onDone = onDone,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
internal fun ThanksContent(
    titleRes: Int,
    subtitleRes: Int,
    inquiryId: Int?,
    referenceCode: String?,
    steps: List<ThanksStepItem>,
    onCopyReference: (String) -> Unit,
    onWhatsAppClick: () -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        DealTopBar(
            title = "",
            onBack = onBack
        )

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DealSpacing.pageHorizontal, vertical = DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
        ) {
            // Checkmark icon badge
            Box(
                Modifier
                    .size(DealSize.iconLarge + DealSpacing.xxl)
                    .clip(CircleShape)
                    .background(colors.brand)
                    .padding(DealSpacing.lg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    DealIcons.Check,
                    contentDescription = null,
                    tint = colors.onBrand,
                    modifier = Modifier.size(DealSize.iconLarge)
                )
            }

            // Title
            Text(
                stringResource(titleRes),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink
            )

            // Subtitle
            Text(
                stringResource(subtitleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Normal,
                color = colors.inkSoft
            )

            // Reference code card (if available)
            if (inquiryId != null || !referenceCode.isNullOrBlank()) {
                ReferenceCard(
                    inquiryId = inquiryId,
                    referenceCode = referenceCode,
                    onCopy = onCopyReference
                )
            }

            // Next steps header
            Text(
                stringResource(R.string.thanks_next_steps),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                modifier = Modifier.padding(top = DealSpacing.xs)
            )

            // Next steps timeline
            steps.forEachIndexed { index, step ->
                ThanksStepRow(
                    step = step,
                    stepNumber = index + 1,
                    highlighted = index == 0
                )
            }

            Spacer(Modifier.height(DealSpacing.xs))

            // WhatsApp direct CTA
            DealButton(
                text = stringResource(R.string.thanks_whatsapp_button),
                onClick = onWhatsAppClick,
                leadingIcon = DealIcons.MessageCircle,
                modifier = Modifier.fillMaxWidth()
            )

            // Done / Back to Home CTA
            DealButton(
                text = stringResource(R.string.thanks_button_home),
                onClick = onDone,
                variant = DealButtonVariant.Ghost,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(DealSpacing.xl))
        }
    }
}

@Composable
private fun ReferenceCard(inquiryId: Int?, referenceCode: String?, onCopy: (String) -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)

    val displayText = buildString {
        if (inquiryId != null) {
            append("#$inquiryId")
        }
        if (!referenceCode.isNullOrBlank()) {
            if (isNotEmpty()) append(" • ")
            append(referenceCode)
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border * 2, colors.brand.copy(alpha = 0.5f)), shape)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        if (inquiryId != null) {
            Text(
                stringResource(R.string.thanks_request_number, inquiryId.toString()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }
        if (!referenceCode.isNullOrBlank()) {
            Text(
                stringResource(R.string.thanks_unit_code, referenceCode),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft
            )
        }
        DealButton(
            text = stringResource(R.string.thanks_copy_reference),
            onClick = { onCopy(displayText) },
            variant = DealButtonVariant.Ghost,
            leadingIcon = DealIcons.Copy,
            modifier = Modifier.padding(top = DealSpacing.xs)
        )
    }
}

@Composable
private fun ThanksStepRow(step: ThanksStepItem, stepNumber: Int, highlighted: Boolean) {
    val colors = DealTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Box(
            modifier = Modifier
                .size(StepIconSize)
                .clip(CircleShape)
                .background(if (highlighted) colors.brand else colors.surface)
                .border(
                    BorderStroke(DealSize.border, if (highlighted) colors.brand else colors.line),
                    CircleShape
                )
                .padding(DealSpacing.md),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                step.icon,
                contentDescription = null,
                tint = if (highlighted) colors.onBrand else colors.ink,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(step.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink
            )
            Text(
                stringResource(step.descRes),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@DealPreviews
@Composable
private fun ThanksScreenViewingPreview() {
    DealPreviewSurface {
        ThanksContent(
            titleRes = R.string.thanks_title_viewing,
            subtitleRes = R.string.thanks_subtitle_viewing,
            inquiryId = 9482,
            referenceCode = "WHD-PH-0284",
            steps = listOf(
                ThanksStepItem(
                    DealIcons.Phone,
                    R.string.thanks_step_viewing_1_title,
                    R.string.thanks_step_viewing_1_desc
                ),
                ThanksStepItem(
                    DealIcons.CalendarPlus,
                    R.string.thanks_step_viewing_2_title,
                    R.string.thanks_step_viewing_2_desc
                ),
                ThanksStepItem(
                    DealIcons.BadgeCheck,
                    R.string.thanks_step_viewing_3_title,
                    R.string.thanks_step_viewing_3_desc
                )
            ),
            onCopyReference = {},
            onWhatsAppClick = {},
            onDone = {},
            onBack = {}
        )
    }
}
