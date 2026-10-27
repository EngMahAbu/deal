package com.korashigroup.deal.core.ui

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import com.korashigroup.deal.R
import com.korashigroup.deal.core.util.CompactUnit
import com.korashigroup.deal.core.util.compactNumber

/** "2.13M" / "2.13 مليون", as the website shortens amounts. */
@Composable
fun compactAmount(value: Long): String = compactAmount(LocalResources.current, value)

/** The same outside composition, e.g. for text the app shares. */
fun compactAmount(resources: Resources, value: Long): String {
    val compact = compactNumber(value)
    return when (compact.unit) {
        CompactUnit.Million -> resources.getString(R.string.compact_million, compact.number)
        CompactUnit.Thousand -> resources.getString(R.string.compact_thousand, compact.number)
        CompactUnit.None -> compact.number
    }
}
