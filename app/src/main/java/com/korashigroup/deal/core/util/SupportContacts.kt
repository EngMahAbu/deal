package com.korashigroup.deal.core.util

import java.net.URLEncoder

/**
 * Customer support numbers and contact information matching the website settings.
 */
object SupportContacts {
    const val HOTLINE = "17143"

    /** International format without "+", as wa.me expects. */
    const val WHATSAPP = "201019330286"

    const val WHATSAPP_URL = "https://wa.me/$WHATSAPP"
    const val HOTLINE_DIAL_URI = "tel:$HOTLINE"

    const val EMAIL = "deal202627@gmail.com"
    const val EMAIL_URI = "mailto:$EMAIL"

    const val ADDRESS_AR = "6 أكتوبر، الجيزة"
    const val ADDRESS_EN = "6th of October, Giza"

    const val HOURS_AR = "كل يوم من 10 الصبح لـ 10 بالليل"
    const val HOURS_EN = "Every day, 10am–10pm"

    fun whatsAppUrl(message: String? = null): String = if (message.isNullOrBlank()) {
        WHATSAPP_URL
    } else {
        "https://wa.me/$WHATSAPP?text=${URLEncoder.encode(message, "UTF-8")}"
    }
}
