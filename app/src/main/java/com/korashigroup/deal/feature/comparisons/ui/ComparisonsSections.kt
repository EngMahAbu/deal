package com.korashigroup.deal.feature.comparisons.ui

import androidx.annotation.StringRes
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.component.DealButton
import com.korashigroup.deal.core.designsystem.icon.DealIcons
import com.korashigroup.deal.core.designsystem.preview.DealPreviewSurface
import com.korashigroup.deal.core.designsystem.preview.DealPreviews
import com.korashigroup.deal.core.designsystem.theme.DealRadius
import com.korashigroup.deal.core.designsystem.theme.DealSize
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.ui.appLanguage
import com.korashigroup.deal.core.ui.unit.previewUnit
import com.korashigroup.deal.core.ui.unit.previewUnitPlain
import com.korashigroup.deal.feature.comparisons.domain.MarketComparison
import com.korashigroup.deal.feature.comparisons.domain.bestIndex

// iOS shows a bit more than one and a half unit cards across, so the next one peeks in.
private val UnitCardWidth = 220.dp
private val NumberSize = 28.dp
private const val IMAGE_ASPECT_RATIO = 1.8f

/** Texts of one ready-made comparison: chip and heading, the small tag above it, and the line below. */
internal class ComparisonTexts(
    val icon: ImageVector,
    @StringRes val title: Int,
    @StringRes val tag: Int,
    @StringRes val subtitle: Int
)

internal val MarketComparison.texts: ComparisonTexts
    @Composable get() = when (this) {
        MarketComparison.TopSavings -> ComparisonTexts(
            DealIcons.Flame,
            R.string.comparisons_top_savings,
            R.string.comparisons_top_savings_tag,
            R.string.comparisons_top_savings_subtitle
        )

        MarketComparison.NewCairo -> ComparisonTexts(
            DealIcons.MapPin,
            R.string.comparisons_new_cairo,
            R.string.comparisons_new_cairo_tag,
            R.string.comparisons_new_cairo_subtitle
        )

        MarketComparison.WestCairo -> ComparisonTexts(
            DealIcons.Building,
            R.string.comparisons_west_cairo,
            R.string.comparisons_west_cairo_tag,
            R.string.comparisons_west_cairo_subtitle
        )

        MarketComparison.ReadySoon -> ComparisonTexts(
            DealIcons.Zap,
            R.string.comparisons_ready_soon,
            R.string.comparisons_ready_soon_tag,
            R.string.comparisons_ready_soon_subtitle
        )

        MarketComparison.LowCash -> ComparisonTexts(
            DealIcons.Banknote,
            R.string.comparisons_low_cash,
            R.string.comparisons_low_cash_tag,
            R.string.comparisons_low_cash_subtitle
        )

        MarketComparison.Spacious -> ComparisonTexts(
            DealIcons.Home,
            R.string.comparisons_spacious,
            R.string.comparisons_spacious_tag,
            R.string.comparisons_spacious_subtitle
        )
    }

/** The selected comparison's tag, heading and explanation. */
@Composable
internal fun ComparisonHeading(comparison: MarketComparison, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val texts = comparison.texts
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealSpacing.sm)) {
        Text(
            stringResource(texts.tag),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.accentInk,
            modifier = Modifier
                .clip(RoundedCornerShape(DealRadius.pill))
                .background(colors.accentSoft)
                .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
        )
        Text(
            stringResource(texts.title),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.ink
        )
        Text(
            stringResource(texts.subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted
        )
    }
}

/** A compared unit: photo with its number, compound, developer and "View unit details". */
@Composable
internal fun ComparedUnitCard(
    number: Int,
    unit: UnitListing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val language = appLanguage()
    val shape = RoundedCornerShape(DealRadius.xxxl)
    Column(
        modifier
            .width(UnitCardWidth)
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Box {
            AsyncImage(
                model = unit.images.firstOrNull(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(IMAGE_ASPECT_RATIO)
                    .background(colors.brandSoft)
            )
            NumberCircle(number, Modifier.padding(DealSpacing.md))
        }
        Column(
            Modifier.padding(DealSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(DealSpacing.xxs)
        ) {
            Text(
                unit.compound.get(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.ink,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                unit.developer.get(language),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(DealSpacing.sm))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DealSpacing.xs)
            ) {
                Text(
                    stringResource(R.string.comparisons_view_unit),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.brand
                )
                Icon(
                    DealIcons.ArrowForward,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(DealSize.iconMedium)
                )
            }
        }
    }
}

/** One fact for every compared unit, numbered like the cards, with "Best" on the unit that wins it. */
@Composable
internal fun ComparisonRowCard(
    row: ComparisonRow,
    units: List<UnitListing>,
    modifier: Modifier = Modifier
) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxxl)
    val best = row.score?.let { score -> bestIndex(units.map(score), row.higherIsBetter) }
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(horizontal = DealSpacing.xxl, vertical = DealSpacing.lg)
    ) {
        Row(
            Modifier.padding(vertical = DealSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DealSpacing.sm)
        ) {
            Icon(
                row.icon,
                contentDescription = null,
                tint = colors.inkSoft,
                modifier = Modifier.size(DealSize.iconMedium)
            )
            Text(
                stringResource(row.label),
                style = MaterialTheme.typography.titleSmall,
                color = colors.inkSoft
            )
        }
        units.forEachIndexed { index, unit ->
            if (index > 0) HorizontalDivider(color = colors.line)
            ValueLine(number = index + 1, value = row.value(unit), isBest = index == best)
        }
    }
}

@Composable
private fun ValueLine(number: Int, value: String, isBest: Boolean) {
    val colors = DealTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = DealSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DealSpacing.md)
    ) {
        NumberCircle(number)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isBest) colors.success else colors.ink,
            modifier = Modifier.weight(1f)
        )
        if (isBest) {
            Text(
                stringResource(R.string.comparisons_best),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = colors.success,
                modifier = Modifier
                    .clip(RoundedCornerShape(DealRadius.pill))
                    .background(colors.successSoft)
                    .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
            )
        }
    }
}

@Composable
private fun NumberCircle(number: Int, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    Box(
        modifier
            .size(NumberSize)
            .clip(CircleShape)
            .background(colors.brand),
        contentAlignment = Alignment.Center
    ) {
        Text(
            number.toString(),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBrand
        )
    }
}

/** "Want to compare specific units of your own choice?" with the button that opens Buy. */
@Composable
internal fun BrowseCard(onBrowse: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val shape = RoundedCornerShape(DealRadius.xxxl)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(DealSize.border, colors.line), shape)
            .padding(DealSpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DealSpacing.lg)
    ) {
        Text(
            stringResource(R.string.comparisons_browse_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.ink,
            textAlign = TextAlign.Center
        )
        DealButton(
            text = stringResource(R.string.comparisons_browse_action),
            onClick = onBrowse,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@DealPreviews
@Composable
private fun ComparisonsSectionsPreview() {
    val units = listOf(previewUnit, previewUnitPlain)
    DealPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(DealSpacing.md)) {
            ComparisonHeading(MarketComparison.TopSavings)
            ComparedUnitCard(1, previewUnit, onClick = {})
            ComparisonRowCard(comparisonRows().first(), units)
            BrowseCard(onBrowse = {})
        }
    }
}
