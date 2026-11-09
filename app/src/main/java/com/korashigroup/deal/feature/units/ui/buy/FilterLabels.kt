package com.korashigroup.deal.feature.units.ui.buy

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.korashigroup.deal.R
import com.korashigroup.deal.core.model.DELIVERY_READY_NOW
import com.korashigroup.deal.core.model.UnitView

@Composable
internal fun viewLabel(view: UnitView): String = stringResource(
    when (view) {
        UnitView.OPEN -> R.string.filters_view_open
        UnitView.WATER -> R.string.filters_view_water
        UnitView.LANDSCAPE -> R.string.filters_view_landscape
        UnitView.STREET -> R.string.filters_view_street
        UnitView.SEA -> R.string.filters_view_sea
        UnitView.CLUBHOUSE -> R.string.filters_view_clubhouse
    }
)

/** The website's short delivery labels: "Ready", the year alone, and "2036+". */
@Composable
internal fun deliveryChoiceLabel(status: String): String = when {
    status == DELIVERY_READY_NOW -> stringResource(R.string.filters_delivery_ready)
    status.endsWith("+") -> stringResource(R.string.filters_delivery_later)
    else -> status.filter(Char::isDigit)
}

/** The backend sends frequencies in Arabic only; unknown values are shown as sent. */
@Composable
internal fun frequencyChoiceLabel(frequency: String): String = when (frequency) {
    "شهري" -> stringResource(R.string.filters_freq_monthly)
    "ربع سنوي" -> stringResource(R.string.unit_detail_freq_quarterly)
    "نصف سنوي" -> stringResource(R.string.unit_detail_freq_semiannual)
    "سنوي" -> stringResource(R.string.unit_detail_freq_annual)
    else -> frequency
}
