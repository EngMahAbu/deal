package com.korashigroup.deal.feature.sell.ui.request

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.component.DealButtonVariant
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.SellRequestFigures
import com.korashigroup.deal.core.model.SellRequestPart
import com.korashigroup.deal.core.model.SellRequestStage
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.compactAmount
import com.korashigroup.deal.core.util.formatDate
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.sell.domain.SellRequestDetail
import com.korashigroup.deal.feature.sell.domain.SellRequestFile

private const val PHOTO_ASPECT_RATIO = 4f / 3f
private const val PHOTO_COLUMNS = 3
private const val MAX_PHOTOS = 12
private const val DASH_LENGTH = 16f
private const val BYTES_PER_KB = 1024L
private const val KB_PER_MB = 1024L
private val TrackerIcon = DealSize.headerButton
private val TrackerLineMin = DealSpacing.xxl

private fun Modifier.dashedBorder(color: Color, radius: Dp): Modifier = drawBehind {
    val stroke = DealSize.border.toPx() * 1.5f
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH_LENGTH, DASH_LENGTH))
        )
    )
}

/** The white rounded card the request page is made of. */
@Composable
private fun RequestCard(title: String? = null, content: @Composable () -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxxl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xxxl))
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        if (title != null) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink
            )
        }
        content()
    }
}

/** "The review team needs:" and what the team wrote. */
@Composable
internal fun NeedsInfoBox(reason: String) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.dangerSoft)
            .padding(DealSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(DealIcons.AlertTriangle, contentDescription = null, tint = colors.danger)
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.request_needs_info),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.danger
            )
            Text(reason, style = MaterialTheme.typography.bodyMedium, color = colors.inkSoft)
        }
    }
}

/**
 * "Complete your details to start review" with the percentage and the five parts. Opening a part to fill it in
 * comes with its screens; until then the rows only show what is done.
 */
@Composable
internal fun DetailsProgressCard(
    figures: SellRequestFigures,
    onOpenStep: (Int) -> Unit,
    onContinue: () -> Unit
) {
    val colors = DealTheme.colors
    val percent = figures.detailsPercent
    RequestCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.request_progress_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.request_percent, percent.toString()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
        }
        LinearProgressIndicator(
            progress = { percent / SellRequestFigures.DETAILS_COMPLETE.toFloat() },
            color = colors.brand,
            trackColor = colors.line,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(DealSpacing.sm)
        )
        SellRequestPart.entries.forEachIndexed { index, part ->
            PartRow(
                part = part,
                done = part != SellRequestPart.Faster && figures.isDone(part),
                onClick = { onOpenStep(index) }
            )
        }
        DealButton(
            text = stringResource(R.string.request_continue_now),
            onClick = onContinue,
            variant = DealButtonVariant.Primary,
            modifier = Modifier
                .fillMaxWidth()
                .height(DealSize.fieldHeight)
        )
        Text(
            stringResource(R.string.request_by_phone),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PartRow(part: SellRequestPart, done: Boolean, onClick: () -> Unit) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxl)
    val (icon, label) = when (part) {
        SellRequestPart.Specs -> DealIcons.Ruler to R.string.request_part_specs
        SellRequestPart.Installments -> DealIcons.Calendar to R.string.request_part_installments
        SellRequestPart.Dues -> DealIcons.AlertTriangle to R.string.request_part_dues
        SellRequestPart.Faster -> DealIcons.Zap to R.string.request_part_faster
        SellRequestPart.Docs -> DealIcons.FileUp to R.string.request_part_docs
    }
    val actionText = when {
        done -> stringResource(R.string.request_action_edit)
        part == SellRequestPart.Faster -> stringResource(R.string.request_action_open)
        else -> stringResource(R.string.request_part_add)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (done) colors.paper else colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .clickable { onClick() }
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Icon(
            if (done) DealIcons.Check else icon,
            contentDescription = null,
            tint = if (done) colors.onBrand else colors.ink,
            modifier = Modifier
                .size(DealSize.headerButton)
                .clip(CircleShape)
                .background(if (done) colors.brand else colors.brandSoft)
                .padding(DealSpacing.md)
        )
        Text(
            stringResource(label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Normal,
            color = if (done) colors.muted else colors.ink,
            modifier = Modifier.weight(1f)
        )
        Text(
            actionText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (done || part == SellRequestPart.Faster) colors.muted else colors.ink,
            textDecoration = if (!done &&
                part != SellRequestPart.Faster
            ) {
                TextDecoration.Underline
            } else {
                null
            }
        )
    }
}

/** The request's photos card, matching website component j5. */
@Composable
internal fun PhotosCard(
    photos: List<String>,
    canEdit: Boolean,
    onAddPhoto: () -> Unit = {},
    onRemovePhoto: (Int) -> Unit = {}
) {
    val colors = DealTheme.colors
    RequestCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.sell_photos_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(R.string.sell_photos_ratio_count, photos.size, MAX_PHOTOS),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }
        Text(
            stringResource(
                if (canEdit) {
                    R.string.sell_photos_subtitle_editable
                } else {
                    R.string.sell_photos_subtitle_locked
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )

        val showAdd = canEdit && photos.size < MAX_PHOTOS
        if (photos.isNotEmpty() || showAdd) {
            val tiles: List<Int?> = photos.indices.map<Int, Int?> { it } +
                if (showAdd) listOf(null) else emptyList()
            Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
                tiles.chunked(PHOTO_COLUMNS).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
                    ) {
                        row.forEach { index ->
                            val tileModifier = Modifier
                                .weight(1f)
                                .aspectRatio(PHOTO_ASPECT_RATIO)
                            if (index == null) {
                                Box(
                                    modifier = tileModifier
                                        .clip(RoundedCornerShape(DealRadius.lg))
                                        .background(colors.surface)
                                        .dashedBorder(colors.lineStrong, DealRadius.lg)
                                        .clickable(role = Role.Button, onClick = onAddPhoto),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
                                    ) {
                                        Icon(
                                            DealIcons.ImagePlus,
                                            contentDescription = null,
                                            tint = colors.brand,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            stringResource(R.string.sell_photos_add),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.brand
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = tileModifier
                                        .clip(RoundedCornerShape(DealRadius.lg))
                                        .background(colors.line)
                                ) {
                                    AsyncImage(
                                        model = photos[index],
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (index == 0) {
                                        Text(
                                            stringResource(R.string.sell_photos_cover),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(DealSpacing.xs)
                                                .clip(RoundedCornerShape(DealRadius.md))
                                                .background(colors.accent)
                                                .padding(
                                                    horizontal = DealSpacing.sm,
                                                    vertical = 2.dp
                                                )
                                        )
                                    }
                                    if (canEdit) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(DealSpacing.xs)
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(colors.ink.copy(alpha = 0.7f))
                                                .clickable(role = Role.Button, onClick = {
                                                    onRemovePhoto(index)
                                                }),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                DealIcons.Close,
                                                contentDescription = stringResource(
                                                    R.string.sell_photos_remove
                                                ),
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        repeat(PHOTO_COLUMNS - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (canEdit) {
            Text(
                stringResource(R.string.sell_photos_limit_caption),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
    }
}

/** The uploaded documents: name, kind and size. */
@Composable
internal fun DocumentsCard(documents: List<SellRequestFile>) {
    val colors = DealTheme.colors
    RequestCard(stringResource(R.string.request_documents)) {
        documents.forEach { file ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
            ) {
                Icon(
                    DealIcons.Image,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier
                        .size(DealSize.headerButton + DealSpacing.sm)
                        .clip(RoundedCornerShape(DealRadius.xl))
                        .background(colors.brandSoft)
                        .padding(DealSpacing.md)
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        file.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        stringResource(
                            R.string.request_document_meta,
                            stringResource(documentLabel(file.docType)),
                            fileSize(file.sizeBytes)
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted
                    )
                }
            }
        }
    }
}

// The website's DocumentType numbers (doc 05).
private fun documentLabel(docType: Int): Int = when (docType) {
    1 -> R.string.request_doc_contract
    2 -> R.string.request_doc_receipts
    3 -> R.string.request_doc_national_id
    5 -> R.string.request_doc_statement
    6 -> R.string.request_doc_schedule
    7 -> R.string.request_doc_plan
    8 -> R.string.request_doc_location
    else -> R.string.request_doc_other
}

@Composable
private fun fileSize(bytes: Long): String {
    val kb = (bytes + BYTES_PER_KB - 1) / BYTES_PER_KB
    return if (kb < KB_PER_MB) {
        stringResource(R.string.request_size_kb, formatNumber(kb))
    } else {
        stringResource(R.string.request_size_mb, formatNumber(kb / KB_PER_MB))
    }
}

private data class TrackerStep(val icon: ImageVector, val title: Int, val text: String)

/** "Where is my request?": five steps, done ones checked, the current one ringed, the rest grey. */
@Composable
internal fun TrackerCard(request: SellRequestDetail) {
    val colors = DealTheme.colors
    val steps = listOf(
        TrackerStep(
            DealIcons.Inbox,
            R.string.request_step_received,
            formatDate(request.createdAt, appLanguage()).orEmpty()
        ),
        TrackerStep(
            DealIcons.Search,
            R.string.request_step_statement,
            stringResource(
                if (request.figures.detailsPercent < SellRequestFigures.DETAILS_COMPLETE) {
                    R.string.request_step_statement_waiting
                } else {
                    R.string.request_step_statement_soon
                }
            )
        ),
        TrackerStep(
            DealIcons.Megaphone,
            R.string.request_step_listed,
            stringResource(R.string.request_step_listed_text)
        ),
        TrackerStep(
            DealIcons.Users,
            R.string.request_step_viewing,
            stringResource(R.string.request_step_viewing_text)
        ),
        TrackerStep(
            DealIcons.Handshake,
            R.string.request_step_payout,
            stringResource(R.string.request_step_payout_text)
        )
    )
    val current = maxOf(request.stage.trackerIndex, 1)
    val allDone = request.stage == SellRequestStage.Transferred
    RequestCard(stringResource(R.string.request_tracker_title)) {
        Column {
            steps.forEachIndexed { index, step ->
                TrackerRow(
                    step,
                    done = if (allDone) true else index < current,
                    isCurrent = !allDone && index == current,
                    isLast = index == steps.lastIndex
                )
            }
        }
    }
}

private val SellRequestStage.trackerIndex: Int
    get() = when (this) {
        SellRequestStage.Received, SellRequestStage.Closed -> 0
        SellRequestStage.Reviewing -> 1
        SellRequestStage.Listed -> 2
        SellRequestStage.Matched -> 3
        SellRequestStage.Transferred -> 4
    }

@Composable
private fun TrackerRow(step: TrackerStep, done: Boolean, isCurrent: Boolean, isLast: Boolean) {
    val colors = DealTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                if (done) DealIcons.Check else step.icon,
                contentDescription = null,
                tint = when {
                    done -> colors.onBrand
                    isCurrent -> colors.brand
                    else -> colors.muted
                },
                modifier = Modifier
                    .size(TrackerIcon)
                    .clip(CircleShape)
                    .background(
                        when {
                            done -> colors.brand
                            isCurrent -> colors.brandSoft
                            else -> colors.paper
                        }
                    )
                    .border(
                        BorderStroke(
                            if (isCurrent) DealSize.border * 2 else DealSize.border,
                            if (done || isCurrent) colors.brand else colors.line
                        ),
                        CircleShape
                    )
                    .padding(DealSpacing.md)
            )
            if (!isLast) {
                Box(
                    Modifier
                        .padding(vertical = DealSpacing.xxs)
                        .width(DealSize.border * 2)
                        .heightIn(min = TrackerLineMin)
                        .background(if (done) colors.brand else colors.line)
                )
            }
        }
        Column(Modifier.weight(1f).padding(top = DealSpacing.sm, bottom = DealSpacing.lg)) {
            Text(
                stringResource(step.title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (done || isCurrent) colors.ink else colors.muted
            )
            Text(
                step.text,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** "You'll receive": the payout, then contract, paid, deductions, Zero fee and the listing tags. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReceiveCard(request: SellRequestDetail) {
    val colors = DealTheme.colors
    val figures = request.figures
    val egp = stringResource(R.string.sell_egp)
    RequestCard(stringResource(R.string.request_receive_title)) {
        Column {
            Text(
                compactAmount(figures.payout),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = colors.ink
            )
            Text(
                stringResource(R.string.request_receive_by_cheque, egp),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
            FigureRow(
                stringResource(R.string.request_contract),
                stringResource(R.string.request_amount, formatNumber(figures.contractPrice), egp)
            )
            FigureRow(
                stringResource(R.string.request_paid),
                stringResource(R.string.request_amount, formatNumber(figures.paid), egp)
            )
            if (figures.finesTaken > 0) {
                FigureRow(
                    stringResource(R.string.request_dues_deducted),
                    stringResource(
                        R.string.request_minus_amount,
                        formatNumber(figures.finesTaken),
                        egp
                    ),
                    colors.danger
                )
            }
            if (figures.discountTaken > 0) {
                FigureRow(
                    stringResource(R.string.request_your_discount),
                    stringResource(
                        R.string.request_minus_amount,
                        formatNumber(figures.discountTaken),
                        egp
                    ),
                    colors.accent
                )
            }
            FigureRow(
                stringResource(R.string.request_our_fee),
                stringResource(R.string.request_zero)
            )
        }
        val tags = buildList {
            if (request.negotiable) add(R.string.request_tag_negotiable)
            if (request.swap) add(R.string.request_tag_swap)
            if (request.privateListing) add(R.string.request_tag_private)
        }
        if (tags.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
                tags.forEach { tag ->
                    Text(
                        stringResource(tag),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.ink,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.brandSoft)
                            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
                    )
                }
            }
        }
        Text(
            stringResource(R.string.request_receive_tax_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            modifier = Modifier.padding(top = DealSpacing.sm)
        )
    }
}

@Composable
private fun FigureRow(label: String, value: String, color: Color = DealTheme.colors.ink) {
    val colors = DealTheme.colors
    Row {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (color == colors.ink) colors.muted else color,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

/** Room for the floating support buttons under the last card. */
@Composable
internal fun BottomSpace() {
    Spacer(Modifier.height(DealSize.floatingButton))
}

internal fun previewRequest() = SellRequestDetail(
    code = "WHD-28510",
    createdAt = "2026-10-28T09:00:00Z",
    compound = "كمبوند بالم هيلز نيو كايرو",
    developer = "بالم هيلز للتعمير (Palm Hills)",
    needsInfoReason = null,
    canEdit = true,
    stage = SellRequestStage.Received,
    figures = SellRequestFigures(
        contractPrice = 2_500_000,
        paid = 1_500_000,
        hasFines = false,
        fines = 0,
        deductFines = true,
        discountOn = false,
        discount = 0,
        areaM2 = 0.0,
        finishing = null,
        deliveryStatus = "استلام فوري",
        installmentValue = 0,
        installmentFrequency = null,
        duesConfirmed = false,
        hasContractDocument = true
    ),
    negotiable = true,
    swap = false,
    privateListing = false,
    photos = emptyList(),
    documents = listOf(SellRequestFile("IMG-20261022-WA0001.jpg", docType = 7, sizeBytes = 113_000))
)
