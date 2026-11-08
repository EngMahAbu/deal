package com.korashigroup.deal.core.model

/**
 * Result of creating an inquiry. The server returns an ID and optional creation timestamp.
 */
data class InquiryCreated(val id: Int, val createdAt: String? = null)

/**
 * Viewing / booking inquiry for a specific unit (POST /api/inquiries, inquiryType 9).
 */
data class ViewingInquiry(
    val unitId: String,
    val name: String,
    val phone: String,
    val message: String? = null,
    val preferredDate: String? = null
)

/**
 * Contact categories supported by the Contact Us screen.
 */
enum class ContactTopic(val key: String) {
    SELL("sell"),
    BUY("buy"),
    SWAP("swap"),
    OTHER("other");

    companion object {
        fun fromKey(key: String): ContactTopic =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OTHER
    }
}

/**
 * General contact inquiry (POST /api/inquiries/contact).
 */
data class ContactInquiry(
    val name: String,
    val phone: String,
    val topic: ContactTopic = ContactTopic.OTHER,
    val message: String
)

/**
 * File attachment for free statement inquiry requests.
 */
data class StatementAttachment(val fileName: String, val mimeType: String, val bytes: ByteArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as StatementAttachment
        return fileName == other.fileName && mimeType == other.mimeType &&
            bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

/**
 * Financial statement review request (POST /api/inquiries/statement).
 */
data class StatementInquiry(
    val name: String,
    val phone: String,
    val developer: String,
    val compound: String? = null,
    val contractPrice: Double,
    val paidAmount: Double,
    val hasLatePenalties: Boolean = false,
    val latePenaltiesAmount: Double? = null,
    val attachment: StatementAttachment? = null
)

/**
 * Search alert inquiry submitted when search produces no results (POST /api/inquiries/alert).
 */
data class SearchAlertInquiry(
    val phone: String,
    val name: String? = null,
    val summary: String? = null,
    val filtersJson: String? = null
)

/**
 * Representation of user's past inquiries (GET /api/me/inquiries).
 */
data class UserInquiry(
    val id: Int,
    val unitId: String?,
    val unitTitle: String?,
    val type: InquiryType,
    val status: InquiryStatus,
    val message: String?,
    val createdAt: String?
)

/**
 * Backend InquiryType codes.
 */
enum class InquiryType(override val code: Int) : IntEnum {
    UNKNOWN(0),
    GENERAL(1),
    PRICE_OFFER(3),
    CONTACT(4),
    SWAP(5),
    STATEMENT(7),
    ALERT(8),
    BOOKING(9)
}

/**
 * Backend InquiryStatus codes.
 */
enum class InquiryStatus(override val code: Int) : IntEnum {
    UNKNOWN(0),
    PENDING(1),
    IN_REVIEW(2),
    CONTACTED(3),
    RESOLVED(4),
    CLOSED(5),
    REJECTED(6)
}
