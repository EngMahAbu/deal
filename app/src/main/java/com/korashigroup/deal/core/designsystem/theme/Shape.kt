package com.korashigroup.deal.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Corner radii from doc 01 section 4. */
object DealRadius {
    val sm = 4.dp
    val md = 6.dp
    val lg = 8.dp
    val xl = 12.dp
    val xxl = 16.dp
    val xxxl = 24.dp
    val card = 16.dp
    val pill = 999.dp
}

internal val DealShapes = Shapes(
    extraSmall = RoundedCornerShape(DealRadius.sm),
    small = RoundedCornerShape(DealRadius.md),
    medium = RoundedCornerShape(DealRadius.xl),
    large = RoundedCornerShape(DealRadius.card),
    extraLarge = RoundedCornerShape(DealRadius.xxxl)
)
