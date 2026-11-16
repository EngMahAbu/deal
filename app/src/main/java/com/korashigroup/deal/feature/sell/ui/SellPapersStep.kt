package com.korashigroup.deal.feature.sell.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme

private const val PHOTO_COLUMNS = 2
private const val PHOTO_RATIO = 1.1f
private const val DASH = 10f
private const val SCRIM_ALPHA = 0.6f

// Contract pages and annexes come as photos or scans, so the picker offers images and PDFs.
private val DOCUMENT_TYPES = arrayOf("image/*", "application/pdf")

/**
 * Step 4, "Photos & papers" (iOS IMG_1111–1120): unit photos with the cover first, the privacy note, the three
 * documents and the three rules. Files stay on the phone until the request is sent.
 */
@Composable
internal fun PapersStep(state: SellState, onIntent: (SellIntent) -> Unit) {
    val papers = state.papers
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.xl)) {
        PhotosSection(papers.photos, onIntent)
        PrivacyNote()
        SellDocument.entries.forEach { document ->
            DocumentCard(
                document = document,
                files = papers.files(document),
                isMissing = document.missing in state.missing,
                onIntent = onIntent
            )
        }
        RulesBox(papers.agreed, SellMissing.Rules in state.missing, onIntent)
    }
}

private val SellDocument.missing: SellMissing
    get() = when (this) {
        SellDocument.ContractPages -> SellMissing.ContractPages
        SellDocument.PaymentSchedule -> SellMissing.PaymentSchedule
        SellDocument.UnitPlan -> SellMissing.UnitPlan
        SellDocument.UnitLocation -> SellMissing.UnitLocation
    }

@Composable
private fun PhotosSection(photos: List<PickedFile>, onIntent: (SellIntent) -> Unit) {
    val colors = DealTheme.colors
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(SellPapers.MAX_PHOTOS)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onIntent(
                SellIntent.PhotosPicked(
                    uris.map {
                        pickedFile(context, it)
                    }
                )
            )
        }
    }
    val canAdd = photos.size < SellPapers.MAX_PHOTOS
    Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
        Text(
            stringResource(R.string.sell_photos_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.ink
        )
        val frameModifier = if (photos.isNotEmpty()) {
            Modifier
                .clip(RoundedCornerShape(DealRadius.xxl))
                .background(colors.brandSoft.copy(alpha = 0.5f))
                .dashedBorder(colors.brand, DealRadius.xxl)
        } else {
            Modifier
                .clip(RoundedCornerShape(DealRadius.xxl))
                .dashedBorder(colors.lineStrong, DealRadius.xxl)
        }
        Column(
            Modifier
                .fillMaxWidth()
                .then(frameModifier)
                .padding(DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.md)
        ) {
            val tiles =
                photos.indices.map<Int, Int?> { it } + if (canAdd) listOf(null) else emptyList()
            tiles.chunked(PHOTO_COLUMNS).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
                    row.forEach { index ->
                        val tile = Modifier
                            .weight(1f)
                            .aspectRatio(PHOTO_RATIO)
                        if (index == null) {
                            AddPhotoTile(
                                onClick = {
                                    picker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                                modifier = tile
                            )
                        } else {
                            PhotoTile(
                                photo = photos[index],
                                isCover = index == 0,
                                onRemove = { onIntent(SellIntent.PhotoRemoved(index)) },
                                modifier = tile
                            )
                        }
                    }
                    if (row.size < PHOTO_COLUMNS) Spacer(Modifier.weight(1f))
                }
            }
            Text(
                stringResource(
                    R.string.sell_photos_count,
                    photos.size.toString(),
                    SellPapers.MAX_PHOTOS.toString()
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }
    }
}

@Composable
private fun AddPhotoTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Box(
        modifier
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), RoundedCornerShape(DealRadius.xl))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xs)
        ) {
            Icon(
                DealIcons.ImagePlus,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(DealSize.iconLarge)
            )
            Text(
                stringResource(R.string.sell_photos_add),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.brand
            )
        }
    }
}

@Composable
private fun PhotoTile(
    photo: PickedFile,
    isCover: Boolean,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    Box(
        modifier
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.line)
    ) {
        AsyncImage(
            model = photo.uri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(DealSpacing.xs)
                .size(DealSize.headerButton)
        ) {
            Icon(
                DealIcons.Close,
                contentDescription = stringResource(R.string.sell_photos_remove),
                tint = colors.onBrand,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.ink.copy(alpha = SCRIM_ALPHA))
                    .padding(DealSpacing.xs)
            )
        }
        if (isCover) {
            Text(
                stringResource(R.string.sell_photos_cover),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBrand,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(DealSpacing.sm)
                    .clip(RoundedCornerShape(DealRadius.lg))
                    .background(colors.accent)
                    .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
            )
        }
    }
}

/** The light-blue privacy note: "We need these to review your unit. They are never shown to buyers or published." */
@Composable
private fun PrivacyNote() {
    val colors = DealTheme.colors
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.brandSoft)
            .padding(horizontal = DealSpacing.lg, vertical = DealSpacing.md)
    ) {
        Text(
            stringResource(R.string.sell_docs_private),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.brand
        )
    }
}

/** A document to upload: dashed while empty, navy-bordered with a check once it has files, each removable. */
@Composable
private fun DocumentCard(
    document: SellDocument,
    files: List<PickedFile>,
    isMissing: Boolean,
    onIntent: (SellIntent) -> Unit
) {
    val colors = DealTheme.colors
    val context = LocalContext.current
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isNotEmpty()) {
                onIntent(SellIntent.DocumentPicked(document, uris.map { pickedFile(context, it) }))
            }
        }
    val filled = files.isNotEmpty()
    val canAdd = files.size < document.max
    val shape = RoundedCornerShape(DealRadius.xxl)
    val frame = when {
        filled ->
            Modifier
                .clip(shape)
                .background(colors.brandSoft.copy(alpha = FILLED_ALPHA))
                .border(BorderStroke(DealSize.border * 2, colors.brand), shape)

        else -> Modifier.dashedBorder(
            if (isMissing) colors.danger else colors.lineStrong,
            DealRadius.xxl
        )
    }
    Column(
        Modifier
            .fillMaxWidth()
            .then(frame)
            .clip(shape)
            .clickable(enabled = canAdd, role = Role.Button) { picker.launch(DOCUMENT_TYPES) }
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.lg)
        ) {
            Icon(
                if (filled) DealIcons.Check else DealIcons.Upload,
                contentDescription = null,
                tint = if (filled) colors.onBrand else colors.brand,
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.xl))
                    .background(if (filled) colors.brand else colors.brandSoft)
                    .padding(DealSpacing.lg)
            )
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
                ) {
                    // A long title would otherwise take the whole row and squeeze the required star out.
                    Text(
                        stringResource(document.title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        " *",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.danger
                    )
                    if (document == SellDocument.ContractPages) {
                        Text(
                            " (${files.size}/${document.max})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Normal,
                            color = colors.muted
                        )
                    }
                }
                Text(
                    if (filled && document != SellDocument.ContractPages) {
                        files.first().name
                    } else {
                        stringResource(document.text)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        files.forEachIndexed { index, file ->
            FileRow(file, onRemove = { onIntent(SellIntent.DocumentFileRemoved(document, index)) })
        }
    }
}

private const val FILLED_ALPHA = 0.5f

@Composable
private fun FileRow(file: PickedFile, onRemove: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xl))
            .background(colors.paper)
            .padding(start = DealSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        Icon(
            DealIcons.Image,
            contentDescription = null,
            tint = colors.inkSoft,
            modifier = Modifier.size(DealSize.iconMedium)
        )
        Text(
            file.name,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onRemove) {
            Icon(
                DealIcons.Close,
                contentDescription = stringResource(R.string.sell_doc_remove),
                tint = colors.surface,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.muted)
                    .padding(DealSpacing.xxs)
                    .size(DealSize.iconSmall)
            )
        }
    }
}

/** "3 rules to agree to" with "All rules", and a checkbox per rule: bold name — what it means. */
@Composable
private fun RulesBox(agreed: Set<SellRule>, isMissing: Boolean, onIntent: (SellIntent) -> Unit) {
    val colors = DealTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DealRadius.xxl))
            .background(colors.paper)
            .then(
                if (isMissing) {
                    Modifier.border(
                        BorderStroke(DealSize.border, colors.danger),
                        RoundedCornerShape(DealRadius.xxl)
                    )
                } else {
                    Modifier
                }
            )
            .padding(DealSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.sell_rules_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
            Row(
                Modifier.clickable(role = Role.Button) { onIntent(SellIntent.RulesClicked) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Icon(
                    DealIcons.ScrollText,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
                Text(
                    stringResource(R.string.sell_rules_all),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.brand
                )
            }
        }
        SellRule.entries.forEach { rule ->
            RuleRow(rule, checked = rule in agreed, onToggle = {
                onIntent(SellIntent.RuleToggled(rule))
            })
        }
    }
}

@Composable
private fun RuleRow(rule: SellRule, checked: Boolean, onToggle: () -> Unit) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() }),
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .padding(top = DealSpacing.xxs)
                .size(DealSize.iconLarge)
                .clip(RoundedCornerShape(DealRadius.md))
                .background(if (checked) colors.brand else colors.surface)
                .border(
                    BorderStroke(
                        DealSize.border * 2,
                        if (checked) colors.brand else colors.lineStrong
                    ),
                    RoundedCornerShape(DealRadius.md)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    DealIcons.Check,
                    contentDescription = null,
                    tint = colors.onBrand,
                    modifier = Modifier.size(DealSize.iconSmall)
                )
            }
        }
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(stringResource(rule.title))
                }
                append(" — ")
                append(stringResource(rule.text))
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
    }
}

/** A dashed outline, as the iOS upload boxes have; Compose borders are solid only. */
private fun Modifier.dashedBorder(color: Color, radius: Dp): Modifier = drawBehind {
    val stroke = DealSize.border.toPx() * 2
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH, DASH))
        )
    )
}

/** The picked file with its display name, or the last path segment when the provider has none. */
private fun pickedFile(context: Context, uri: Uri): PickedFile {
    val name = context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )
        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    return PickedFile(uri.toString(), name ?: uri.lastPathSegment.orEmpty())
}

@DealPreviews
@Composable
private fun PapersStepPreview() {
    DealPreviewSurface {
        PapersStep(
            SellState(
                step = SellStep.Photos,
                papers = SellPapers(
                    documents = mapOf(
                        SellDocument.ContractPages to listOf(PickedFile("", "photo-1.jpg"))
                    ),
                    agreed = setOf(SellRule.Owner)
                ),
                missing = listOf(SellMissing.PaymentSchedule)
            ),
            onIntent = {}
        )
    }
}
