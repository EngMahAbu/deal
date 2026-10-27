package com.korashigroup.deal.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.korashigroup.deal.R
import com.korashigroup.deal.core.util.CompactUnit
import com.korashigroup.deal.core.util.compactNumber

/** "2.13M" / "2.13 مليون", as the website shortens amounts. */
@Composable
fun compactAmount(value: Long): String {
    val compact = compactNumber(value)
    return when (compact.unit) {
        CompactUnit.Million -> stringResource(R.string.compact_million, compact.number)
        CompactUnit.Thousand -> stringResource(R.string.compact_thousand, compact.number)
        CompactUnit.None -> compact.number
    }
}
