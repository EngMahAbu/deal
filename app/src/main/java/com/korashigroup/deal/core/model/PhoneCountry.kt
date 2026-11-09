package com.korashigroup.deal.core.model

/** The country codes the website offers next to a phone number (its `Vc` list), in the same order. */
enum class PhoneCountry(val dial: String) {
    EG("20"),
    SA("966"),
    AE("971"),
    KW("965"),
    QA("974"),
    BH("973"),
    OM("968"),
    JO("962"),
    LB("961"),
    PS("970"),
    SY("963"),
    IQ("964"),
    YE("967"),
    SD("249"),
    LY("218"),
    TN("216"),
    DZ("213"),
    MA("212"),
    US("1"),
    GB("44"),
    DE("49"),
    FR("33"),
    IT("39");

    companion object {
        val Default = EG
    }
}
