package com.korashigroup.deal.core.util

/**
 * Customer support numbers, copied from the website's settings (2026-10-27). The WhatsApp number there looks like
 * a placeholder; replace both when the owner confirms the real ones.
 */
object SupportContacts {
    const val HOTLINE = "17143"

    /** International format without "+", as wa.me expects. */
    const val WHATSAPP = "201000000000"

    const val WHATSAPP_URL = "https://wa.me/$WHATSAPP"
    const val HOTLINE_DIAL_URI = "tel:$HOTLINE"
}
