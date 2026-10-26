package com.korashigroup.deal.core.util

import java.text.NumberFormat
import java.util.Locale

// Numbers look the same as on the website in both languages: Latin digits with comma grouping, like JavaScript's
// toLocaleString("en-US") there (owner decision 2026-10-26). Never format user-facing numbers with String.format
// or the app locale, which would give Arabic-Indic digits in Arabic.

/** 1200000 → "1,200,000". */
fun formatNumber(value: Long): String = NumberFormat.getIntegerInstance(Locale.US).format(value)

fun formatNumber(value: Int): String = formatNumber(value.toLong())
