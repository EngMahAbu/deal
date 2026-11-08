package com.korashigroup.deal.core.data.inquiries

import com.korashigroup.deal.core.model.ContactInquiry
import com.korashigroup.deal.core.model.InquiryCreated
import com.korashigroup.deal.core.model.SearchAlertInquiry
import com.korashigroup.deal.core.model.StatementInquiry
import com.korashigroup.deal.core.model.UserInquiry
import com.korashigroup.deal.core.model.ViewingInquiry
import com.korashigroup.deal.core.network.ApiResult

/**
 * Repository interface for inquiries (viewing bookings, contact, search alerts, statement audits, and user inquiries).
 */
interface InquiriesRepository {
    /**
     * Submit a viewing / booking inquiry for a unit (POST /api/inquiries, type 9).
     */
    suspend fun submitViewingInquiry(inquiry: ViewingInquiry): ApiResult<InquiryCreated>

    /**
     * Submit a contact form message (POST /api/inquiries/contact).
     */
    suspend fun submitContactInquiry(inquiry: ContactInquiry): ApiResult<InquiryCreated>

    /**
     * Submit a financial statement audit request (POST /api/inquiries/statement).
     */
    suspend fun submitStatementInquiry(inquiry: StatementInquiry): ApiResult<InquiryCreated>

    /**
     * Submit a WhatsApp search alert when search has no matching results (POST /api/inquiries/alert).
     */
    suspend fun submitSearchAlert(inquiry: SearchAlertInquiry): ApiResult<InquiryCreated>

    /**
     * Fetch past inquiries for the currently logged-in user (GET /api/me/inquiries).
     */
    suspend fun getMyInquiries(): ApiResult<List<UserInquiry>>
}
