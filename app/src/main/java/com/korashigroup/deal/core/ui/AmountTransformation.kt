package com.korashigroup.deal.core.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private const val GROUP = 3

/**
 * Shows a field of bare digits as `2,000,000` while it holds `2000000`, so amounts read like the website's
 * (`toLocaleString("en-US")`) and the cursor still lands where the user typed.
 */
object AmountTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val grouped = buildString {
            digits.forEachIndexed { index, c ->
                if (index > 0 && (digits.length - index) % GROUP == 0) append(',')
                append(c)
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offset + commasBefore(digits.length, offset)

            override fun transformedToOriginal(offset: Int): Int {
                var original = 0
                while (original < digits.length &&
                    originalToTransformed(original + 1) <= offset
                ) {
                    original++
                }
                return original
            }
        }
        return TransformedText(AnnotatedString(grouped), mapping)
    }

    // Commas that sit in front of the first [offset] digits of a [length]-digit number.
    private fun commasBefore(length: Int, offset: Int): Int =
        (1 until offset).count { (length - it) % GROUP == 0 }
}
