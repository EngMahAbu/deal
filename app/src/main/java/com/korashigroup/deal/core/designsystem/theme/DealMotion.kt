package com.korashigroup.deal.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing

/** Motion tokens from doc 01 section 7. */
object DealMotion {
    const val DEFAULT_DURATION_MS = 150
    val DefaultEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    val ExitEasing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
    const val BUTTON_PRESS_SCALE = 0.98f
    const val DISABLED_ALPHA = 0.5f
}
