package com.korashigroup.deal.feature.offers.domain

/** Swagger's `UnitOfferStateDto`: whether the user can make an offer on a unit, and within which range. */
data class UnitOffer(
    val negotiable: Boolean,
    /** The user owns the unit: they see how many offers are open instead of a form. */
    val isOwner: Boolean,
    val canOffer: Boolean,
    /** Why the user can't offer, in Arabic from the server. */
    val reason: String?,
    val askingPrice: Long,
    val floorPrice: Long,
    val maxOffer: Long,
    val step: Long,
    val buyerFeePercent: Double,
    val openThreadsOnUnit: Int,
    /** The user's own negotiation on this unit, if any. */
    val thread: OfferThread?
) {
    /** The amounts the make-offer slider offers: every server step from the floor to the highest offer. */
    val offerAmounts: List<Long>
        get() = if (maxOffer < floorPrice ||
            step <= 0
        ) {
            emptyList()
        } else {
            (floorPrice..maxOffer step step).toList()
        }
}
