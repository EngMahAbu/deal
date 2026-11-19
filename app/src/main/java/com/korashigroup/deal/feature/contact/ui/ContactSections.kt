package com.korashigroup.deal.feature.contact.ui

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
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
import com.korashigroup.deal.core.model.ContactTopic
import com.korashigroup.deal.core.util.SupportContacts

/**
 * Top value-proposition hero section matching web component D5.
 */
@Composable
internal fun ContactHeroSection(modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)
    ) {
        Text(
            text = stringResource(R.string.contact_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.ink
        )
        Text(
            text = stringResource(R.string.contact_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.inkSoft
        )
    }
}

/**
 * Interactive cards for direct contact channels: Hotline, WhatsApp, and Email.
 */
@Composable
internal fun ContactChannelsSection(
    onHotlineClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onEmailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        ContactChannelCard(
            icon = DealIcons.Phone,
            title = stringResource(R.string.contact_hotline_title),
            value = SupportContacts.HOTLINE,
            isLtrValue = true,
            onClick = onHotlineClick
        )
        ContactChannelCard(
            icon = DealIcons.MessageCircle,
            title = stringResource(R.string.contact_whatsapp_title),
            value = stringResource(R.string.contact_whatsapp_subtitle),
            isLtrValue = false,
            onClick = onWhatsAppClick
        )
        ContactChannelCard(
            icon = DealIcons.Mail,
            title = stringResource(R.string.contact_email_title),
            value = SupportContacts.EMAIL,
            isLtrValue = true,
            onClick = onEmailClick
        )
    }
}

@Composable
private fun ContactChannelCard(
    icon: ImageVector,
    title: String,
    value: String,
    isLtrValue: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xl)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(DealRadius.lg))
                .background(colors.brand),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(DealSize.iconMedium)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            if (isLtrValue) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                }
            } else {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
            }
        }
    }
}

/**
 * Company Headquarters, operating hours, and platform overview card matching web component D5.
 */
@Composable
internal fun CompanyInfoCard(onAboutClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        // Headquarters Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                DealIcons.MapPin,
                contentDescription = null,
                tint = colors.ink,
                modifier = Modifier
                    .size(DealSize.iconMedium)
                    .padding(top = 2.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
                Text(
                    text = stringResource(R.string.contact_hq_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                Text(
                    text = stringResource(R.string.contact_hq_value),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.ink
                )
            }
        }

        // Working hours Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                DealIcons.Clock,
                contentDescription = null,
                tint = colors.ink,
                modifier = Modifier
                    .size(DealSize.iconMedium)
                    .padding(top = 2.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
                Text(
                    text = stringResource(R.string.contact_hours_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                Text(
                    text = stringResource(R.string.contact_hours_value),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.ink
                )
            }
        }

        HorizontalDivider(color = colors.line)

        // Who we are section
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
            Text(
                text = stringResource(R.string.contact_who_we_are_label),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            val inlineContentId = "deal_logo"
            val whoWeAreText = buildAnnotatedString {
                appendInlineContent(inlineContentId, "DEAL")
                append(" ")
                append(stringResource(R.string.contact_who_we_are_desc))
            }
            val inlineContent = mapOf(
                inlineContentId to InlineTextContent(
                    Placeholder(
                        width = 54.sp,
                        height = 19.sp,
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
                text = whoWeAreText,
                inlineContent = inlineContent,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft,
                lineHeight = 22.sp
            )
            Row(
                modifier = Modifier
                    .padding(top = DealSpacing.xs)
                    .clip(RoundedCornerShape(DealRadius.sm))
                    .clickable(role = Role.Button, onClick = onAboutClick)
                    .padding(vertical = DealSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Text(
                    text = stringResource(R.string.contact_more_about_us),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                Icon(
                    DealIcons.ArrowForward,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            }
        }
    }
}

/**
 * Contact message submission form matching web component D5.
 */
@Composable
internal fun ContactFormSection(
    state: ContactState,
    onIntent: (ContactIntent) -> Unit,
    onOpenPrivacy: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)) {
            Text(
                text = stringResource(R.string.contact_form_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                text = stringResource(R.string.contact_form_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSoft
            )
        }

        // Topic dropdown selector matching web select
        val topicOptions = listOf(
            SelectOption(ContactTopic.SELL, stringResource(R.string.contact_topic_sell)),
            SelectOption(ContactTopic.BUY, stringResource(R.string.contact_topic_buy)),
            SelectOption(ContactTopic.SWAP, stringResource(R.string.contact_topic_swap)),
            SelectOption(ContactTopic.OTHER, stringResource(R.string.contact_topic_other))
        )
        val selectedTopicLabel = when (state.selectedTopic) {
            ContactTopic.SELL -> stringResource(R.string.contact_topic_sell)
            ContactTopic.BUY -> stringResource(R.string.contact_topic_buy)
            ContactTopic.SWAP -> stringResource(R.string.contact_topic_swap)
            ContactTopic.OTHER -> stringResource(R.string.contact_topic_other)
        }
        DealSelectField(
            selectedLabel = selectedTopicLabel,
            options = topicOptions,
            onSelect = { onIntent(ContactIntent.TopicSelected(it)) },
            label = stringResource(R.string.contact_topic_label),
            modifier = Modifier.fillMaxWidth()
        )

        // Name input
        val isNameError = R.string.contact_error_name in state.validationErrors
        DealTextField(
            value = state.name,
            onValueChange = { onIntent(ContactIntent.NameChanged(it)) },
            label = stringResource(R.string.contact_name_label),
            placeholder = stringResource(R.string.contact_name_placeholder),
            isError = isNameError,
            errorMessage = if (isNameError) stringResource(R.string.contact_error_name) else null,
            modifier = Modifier.fillMaxWidth()
        )

        // Mobile input
        val isPhoneError = R.string.contact_error_phone in state.validationErrors
        DealTextField(
            value = state.phone,
            onValueChange = { onIntent(ContactIntent.PhoneChanged(it)) },
            label = stringResource(R.string.contact_phone_label),
            placeholder = stringResource(R.string.contact_phone_placeholder),
            keyboardType = KeyboardType.Phone,
            isError = isPhoneError,
            errorMessage = if (isPhoneError) stringResource(R.string.contact_error_phone) else null,
            modifier = Modifier.fillMaxWidth()
        )

        // Message input
        val isMessageError = R.string.contact_error_message in state.validationErrors
        DealTextField(
            value = state.message,
            onValueChange = { onIntent(ContactIntent.MessageChanged(it)) },
            label = stringResource(R.string.contact_message_label),
            placeholder = stringResource(R.string.contact_message_placeholder),
            singleLine = false,
            isError = isMessageError,
            errorMessage = if (isMessageError) {
                stringResource(
                    R.string.contact_error_message
                )
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
        )

        // Validation Summary Banner if errors exist
        if (state.validationErrors.isNotEmpty()) {
            ContactValidationBanner(errors = state.validationErrors)
        }

        // Submit Button
        DealButton(
            text = if (state.isSubmitting) {
                stringResource(R.string.contact_submitting)
            } else {
                stringResource(R.string.contact_submit_button)
            },
            onClick = { onIntent(ContactIntent.SubmitClicked) },
            enabled = !state.isSubmitting,
            leadingIcon = DealIcons.Send,
            modifier = Modifier.fillMaxWidth()
        )

        // Privacy Policy agreement disclaimer matching website
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = DealSpacing.xs),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.contact_privacy_prefix),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            Text(
                text = stringResource(R.string.contact_privacy_link),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
                color = colors.ink,
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.sm))
                    .clickable(role = Role.Button, onClick = onOpenPrivacy)
                    .padding(horizontal = DealSpacing.xxs, vertical = DealSpacing.xxs)
            )
        }
    }
}

@Composable
private fun ContactValidationBanner(errors: List<Int>, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.lg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.warning.copy(alpha = 0.08f))
            .border(BorderStroke(DealSize.border, colors.warning.copy(alpha = 0.3f)), shape)
            .padding(DealSpacing.md),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Icon(
                DealIcons.AlertTriangle,
                contentDescription = null,
                tint = colors.warning,
                modifier = Modifier.size(DealSize.iconSmall)
            )
            Text(
                text = stringResource(R.string.contact_validation_header),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }
        errors.forEach { errorRes ->
            Text(
                text = "• ${stringResource(errorRes)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSoft
            )
        }
    }
}

/**
 * Successful submission view matching the website's thanks/contact state.
 */
@Composable
internal fun ContactSuccessSection(
    onOpenHome: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)
    ) {
        // Success Icon
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(colors.brand),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                DealIcons.Check,
                contentDescription = null,
                tint = colors.onBrand,
                modifier = Modifier.size(32.dp)
            )
        }

        // Title and Subtitle
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)) {
            Text(
                text = stringResource(R.string.contact_success_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.ink
            )
            Text(
                text = stringResource(R.string.contact_success_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkSoft
            )
        }

        // Action buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            DealButton(
                text = stringResource(R.string.contact_success_home),
                onClick = onOpenHome,
                leadingIcon = DealIcons.Home,
                modifier = Modifier.fillMaxWidth()
            )

            DealButton(
                text = stringResource(R.string.contact_success_whatsapp),
                onClick = onWhatsAppClick,
                variant = DealButtonVariant.Ghost,
                leadingIcon = DealIcons.MessageCircle,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
