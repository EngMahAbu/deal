package com.korashigroup.deal.feature.sell.domain

/**
 * How often the seller pays the developer, as the website's sell form offers it (its `Er` list). [ar] is the word
 * the form sends as `installmentFrequency`; [months] is the gap between two installments (its `o0` map).
 */
enum class InstallmentFrequency(val ar: String, val months: Int) {
    Monthly("شهري", 1),
    Quarterly("ربع سنوي", 3),
    SemiAnnual("نصف سنوي", 6),
    Annual("سنوي", 12)
}
