package com.korashigroup.deal.feature.legal.domain

/**
 * Domain representation of a numbered legal section within a terms or privacy document.
 */
data class LegalSection(val id: String, val title: String, val paragraphs: List<String>)

/**
 * Domain model representing a full legal document matching website component O0.
 */
data class LegalDocument(
    val title: String,
    val lastUpdated: String,
    val summaryTitle: String,
    val summaryPoints: List<String>,
    val sections: List<LegalSection>
)
