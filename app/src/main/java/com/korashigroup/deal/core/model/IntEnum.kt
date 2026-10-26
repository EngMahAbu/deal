package com.korashigroup.deal.core.model

/**
 * Backend enums are bare integers (doc 05, open item 1). Kotlin enums implement this with their server code and
 * keep an UNKNOWN entry, so a new value on the server never crashes the app.
 */
interface IntEnum {
    val code: Int
}

inline fun <reified E> intEnumOf(code: Int?, unknown: E): E where E : Enum<E>, E : IntEnum =
    enumValues<E>().firstOrNull { it.code == code } ?: unknown
