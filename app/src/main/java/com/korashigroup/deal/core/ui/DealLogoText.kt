package com.korashigroup.deal.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.em
import com.korashigroup.deal.R

private const val LOGO_ID = "deal_logo"
private const val BRAND = "DEAL"

/** The website draws the badge 1.15em tall; the artwork is 688 × 237. */
private const val LOGO_HEIGHT_EM = 1.15f
private const val LOGO_ASPECT = 688f / 237f

/**
 * [text] with every "DEAL" drawn as the brand badge, as the website's `yl()` does in running text
 * (for example the Verify "not found" warning).
 */
@Composable
fun DealLogoText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    if (!text.contains(BRAND)) {
        Text(text, style = style, color = color, modifier = modifier)
        return
    }
    val annotated = buildAnnotatedString {
        text.split(BRAND).forEachIndexed { index, part ->
            if (index > 0) appendInlineContent(LOGO_ID, BRAND)
            append(part)
        }
    }
    val inline = mapOf(
        LOGO_ID to InlineTextContent(
            Placeholder(
                width = (LOGO_HEIGHT_EM * LOGO_ASPECT).em,
                height = LOGO_HEIGHT_EM.em,
                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
            )
        ) {
            Image(
                painter = painterResource(R.drawable.logo_deal),
                contentDescription = BRAND,
                modifier = Modifier.fillMaxSize()
            )
        }
    )
    Text(annotated, inlineContent = inline, style = style, color = color, modifier = modifier)
}
