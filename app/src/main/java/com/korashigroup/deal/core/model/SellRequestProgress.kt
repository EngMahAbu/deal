package com.korashigroup.deal.core.model

/**
 * Where a sell request is, as the website names its stages (`received` … `transferred`). [Closed] is the server's
 * own `closed`; anything else unknown reads as [Received], as on the website.
 */
enum class SellRequestStage { Received, Reviewing, Listed, Matched, Transferred, Closed }

/** The parts of a request's details the website counts (its `ia`); [Faster] is optional and never counted. */
enum class SellRequestPart { Specs, Installments, Dues, Faster, Docs }

/**
 * The figures of a sent request that the account list and the request page show, with the website's rules for
 * "You'll get" (`Km`), "Details %" (`Jm`) and the stage (`l0`). Shared by My account and the request page.
 */
data class SellRequestFigures(
    val contractPrice: Long,
    val paid: Long,
    val hasFines: Boolean,
    val fines: Long,
    val deductFines: Boolean,
    val discountOn: Boolean,
    val discount: Long,
    val areaM2: Double,
    val finishing: String?,
    val deliveryStatus: String?,
    val installmentValue: Long,
    val installmentFrequency: String?,
    val duesConfirmed: Boolean,
    val hasContractDocument: Boolean
) {
    /** Arrears taken off the payout. */
    val finesTaken: Long get() = if (hasFines && deductFines) fines else 0

    val discountTaken: Long get() = if (discountOn) discount else 0

    val payout: Long get() = (paid - finesTaken - discountTaken).coerceAtLeast(0)

    fun isDone(part: SellRequestPart): Boolean = when (part) {
        SellRequestPart.Specs -> areaM2 > 0 && !finishing.isNullOrBlank() &&
            !deliveryStatus.isNullOrBlank()

        SellRequestPart.Installments ->
            (installmentValue > 0 && !installmentFrequency.isNullOrBlank()) || paid >= contractPrice

        SellRequestPart.Dues -> duesConfirmed

        SellRequestPart.Faster -> true

        SellRequestPart.Docs -> hasContractDocument
    }

    /** 20% to start, plus 20% for each counted part that is done. */
    val detailsPercent: Int
        get() = DETAILS_BASE +
            SellRequestPart.entries.count { it != SellRequestPart.Faster && isDone(it) } *
            DETAILS_PART

    /** The server's stage, except that a request with every detail in counts as being reviewed. */
    fun stage(raw: String?): SellRequestStage {
        val normalized = raw?.trim()?.lowercase()
        val stage = when (normalized) {
            "closed" -> return SellRequestStage.Closed
            "reviewing", "in_review", "inreview" -> SellRequestStage.Reviewing
            "listed" -> SellRequestStage.Listed
            "matched", "buyer_found", "buyerfound" -> SellRequestStage.Matched
            "transferred", "paid_out", "paidout" -> SellRequestStage.Transferred
            else -> SellRequestStage.Received
        }
        val complete = detailsPercent == DETAILS_COMPLETE
        return if (stage == SellRequestStage.Received && complete) {
            SellRequestStage.Reviewing
        } else {
            stage
        }
    }

    companion object {
        const val DETAILS_COMPLETE = 100
        private const val DETAILS_BASE = 20
        private const val DETAILS_PART = 20

        /** The website's DocumentType for contract pages; one counts as the "docs" part. */
        const val CONTRACT_DOC_TYPE = 1
    }
}
