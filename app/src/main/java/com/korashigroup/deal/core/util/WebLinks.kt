package com.korashigroup.deal.core.util

import android.net.Uri

/** Links into the DEAL website and WhatsApp that the app shares or opens. */
object WebLinks {
    const val WEBSITE = "https://aqarnew-1.ai.studio/"

    /** The website's unit page (its hash route `#unit/{id}`), as the website's own Share button builds it. */
    fun unit(id: String): String = "$WEBSITE#unit/$id"

    /** A support WhatsApp chat with [text] already typed in. */
    fun whatsApp(text: String): String = "${SupportContacts.WHATSAPP_URL}?text=${Uri.encode(text)}"
}
