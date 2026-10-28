package com.korashigroup.deal.feature.sell.domain

import com.korashigroup.deal.core.model.LocalizedText

/** A developer the sell form offers, with its known compounds. The Arabic names are what the form sends. */
data class SellDeveloper(val name: LocalizedText, val compounds: List<LocalizedText>)

/**
 * The website's developer and compound list for the sell form (its `Lm` table, 2026-10-27). The API has no
 * developer/compound endpoint, so the list is kept here until it does; anything missing is typed in by hand.
 */
val sellDevelopers: List<SellDeveloper> = listOf(
    SellDeveloper(
        name = LocalizedText(ar = "بالم هيلز للتعمير (Palm Hills)", en = "Palm Hills Developments"),
        compounds = listOf(
            LocalizedText(ar = "كمبوند بالم هيلز نيو كايرو", en = "Palm Hills New Cairo"),
            LocalizedText(ar = "كمبوند بادية (Badya)", en = "Badya Palm Hills"),
            LocalizedText(ar = "بالم هيلز أكتوبر", en = "Palm Hills October"),
            LocalizedText(ar = "بالم باركس (Palm Parks)", en = "Palm Parks"),
            LocalizedText(ar = "ذا كراون (The Crown)", en = "The Crown"),
            LocalizedText(ar = "هاسيندا باي / وايت / ويست", en = "Hacienda Bay / White / West"),
            LocalizedText(ar = "بامبو بالم هيلز", en = "Bamboo Palm Hills")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "سوديك (SODIC)", en = "SODIC Developments"),
        compounds = listOf(
            LocalizedText(ar = "كمبوند فيليت سوديك (Villette)", en = "Villette SODIC"),
            LocalizedText(ar = "سوديك إيست (SODIC East)", en = "SODIC East"),
            LocalizedText(ar = "ألجريا (Allegria)", en = "Allegria"),
            LocalizedText(ar = "بيفرلي هيلز (Beverly Hills)", en = "Beverly Hills"),
            LocalizedText(ar = "أكتوبر بلازا (October Plaza)", en = "October Plaza"),
            LocalizedText(ar = "كارميل سوديك (Karmell)", en = "Karmell New Zayed"),
            LocalizedText(ar = "فاي سوديك (VYE SODIC)", en = "VYE SODIC"),
            LocalizedText(ar = "جون سوديك الساحل (June)", en = "June SODIC")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "إعمار مصر (Emaar Misr)", en = "Emaar Misr"),
        compounds = listOf(
            LocalizedText(ar = "كمبوند ميفيدا التجمع (Mivida)", en = "Mivida New Cairo"),
            LocalizedText(ar = "أب تاون كايرو (Uptown Cairo)", en = "Uptown Cairo"),
            LocalizedText(ar = "مراسي الساحل الشمالي (Marassi)", en = "Marassi North Coast"),
            LocalizedText(ar = "كايرو جيت الشيخ زايد (Cairo Gate)", en = "Cairo Gate"),
            LocalizedText(ar = "سول الساحل الشمالي (SOUL)", en = "SOUL North Coast"),
            LocalizedText(ar = "بيل في الشيخ زايد (Belle Vie)", en = "Belle Vie Sheikh Zayed")
        )
    ),
    SellDeveloper(
        name = LocalizedText(
            ar = "ماونتن فيو (Mountain View - DMG)",
            en = "Mountain View Developments"
        ),
        compounds = listOf(
            LocalizedText(
                ar = "ماونتن فيو آي سيتي التجمع (iCity)",
                en = "Mountain View iCity New Cairo"
            ),
            LocalizedText(
                ar = "ماونتن فيو آي سيتي أكتوبر (iCity)",
                en = "Mountain View iCity October"
            ),
            LocalizedText(ar = "ماونتن فيو تشيل آوت بارك (Chillout Park)", en = "Chillout Park"),
            LocalizedText(ar = "ماونتن فيو هايد بارك (MV Hyde Park)", en = "MV Hyde Park"),
            LocalizedText(
                ar = "ماونتن فيو رأس الحكمة (Ras El Hekma)",
                en = "Mountain View Ras El Hekma"
            ),
            LocalizedText(
                ar = "ماونتن فيو بلاج سيدي عبد الرحمن (Plage)",
                en = "Plage Sidi Abdel Rahman"
            ),
            LocalizedText(ar = "ماونتن فيو 1 / 2 التجمع", en = "Mountain View 1 & 2"),
            LocalizedText(ar = "ماونتن فيو جيزة بلاتوه", en = "Mountain View Giza Plateau")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "مجموعة طلعت مصطفى (TMG)", en = "Talaat Moustafa Group (TMG)"),
        compounds = listOf(
            LocalizedText(ar = "مدينتي (Madinaty)", en = "Madinaty"),
            LocalizedText(ar = "الرحاب (Rehab City)", en = "Rehab City"),
            LocalizedText(ar = "سيليا العاصمة الإدارية (Celia)", en = "Celia New Capital"),
            LocalizedText(ar = "مدينة نور (Noor City)", en = "Noor City"),
            LocalizedText(ar = "ساوث ميد الساحل (SouthMED)", en = "SouthMED North Coast"),
            LocalizedText(ar = "الربوة الشيخ زايد", en = "Al Rabwa Sheikh Zayed")
        )
    ),
    SellDeveloper(
        name = LocalizedText(
            ar = "أورا للتطوير (ORA Developers - ساويرس)",
            en = "ORA Developers (Naguib Sawiris)"
        ),
        compounds = listOf(
            LocalizedText(ar = "زد إيست التجمع الخامس (ZED East)", en = "ZED East New Cairo"),
            LocalizedText(ar = "زد الشيخ زايد (ZED Towers)", en = "ZED Zayed"),
            LocalizedText(
                ar = "سيلفر ساندس الساحل الشمالي (Silversands)",
                en = "Silversands North Coast"
            ),
            LocalizedText(ar = "سولانا الشيخ زايد (Solana)", en = "Solana New Zayed"),
            LocalizedText(ar = "بيراميدز هيلز (Pyramids Hills)", en = "Pyramids Hills")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "مصر إيطاليا (Misr Italia)", en = "Misr Italia Properties"),
        compounds = listOf(
            LocalizedText(ar = "كمبوند البوسكو العاصمة (IL Bosco)", en = "IL Bosco New Capital"),
            LocalizedText(
                ar = "البوسكو سيتي المستقبل (IL Bosco City)",
                en = "IL Bosco City Mostakbal"
            ),
            LocalizedText(ar = "فينشي العاصمة الإدارية (Vinci)", en = "Vinci New Capital"),
            LocalizedText(ar = "كاي السخنة (Kai Sokhna)", en = "Kai Sokhna"),
            LocalizedText(ar = "سولاري الساحل الشمالي (Solare)", en = "Solare North Coast"),
            LocalizedText(ar = "سيلا القاهرة الجديدة (Sila)", en = "Sila New Cairo")
        )
    ),
    SellDeveloper(
        name = LocalizedText(
            ar = "الأهلي صبور (Al Ahly Sabbour)",
            en = "Al Ahly Sabbour Developments"
        ),
        compounds = listOf(
            LocalizedText(ar = "أمواج الساحل الشمالي (Amwaj)", en = "Amwaj North Coast"),
            LocalizedText(ar = "سمر رأس الحكمة (Summer)", en = "Summer Ras El Hekma"),
            LocalizedText(ar = "لافينير المستقبل سيتي (L'Avenir)", en = "L'Avenir Mostakbal City"),
            LocalizedText(ar = "كيفا 6 أكتوبر (Keeva)", en = "Keeva 6th October"),
            LocalizedText(ar = "جرين سكوير المستقبل", en = "Green Square Mostakbal"),
            LocalizedText(ar = "ذا سيتي أوف أوديسيا (Odyssia)", en = "The City of Odyssia"),
            LocalizedText(ar = "أتيكا العاصمة الإدارية", en = "Atika New Capital"),
            LocalizedText(ar = "جايا الساحل الشمالي (Gaia)", en = "Gaia North Coast")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "هايد بارك للتطوير (Hyde Park)", en = "Hyde Park Developments"),
        compounds = listOf(
            LocalizedText(ar = "هايد بارك التجمع الخامس", en = "Hyde Park New Cairo"),
            LocalizedText(ar = "تاوني 6 أكتوبر (Tawny)", en = "Tawny 6th October"),
            LocalizedText(
                ar = "هايد بارك الساحل الشمالي (Ras El Hekma)",
                en = "Hyde Park North Coast"
            ),
            LocalizedText(ar = "جاردن ليكس أكتوبر (Garden Lakes)", en = "Garden Lakes"),
            LocalizedText(ar = "سيشور الساحل الشمالي (Seashore)", en = "Seashore North Coast")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "مدينة مصر للإسكان (Madinet Masr)", en = "Madinet Masr (MNHD)"),
        compounds = listOf(
            LocalizedText(ar = "كمبوند تاج سيتي (Taj City)", en = "Taj City"),
            LocalizedText(ar = "كمبوند سراي (Sarai)", en = "Sarai"),
            LocalizedText(ar = "تاج سلطان (Taj Sultan)", en = "Taj Sultan"),
            LocalizedText(ar = "زهو أسيوط (Zaho)", en = "Zaho Asyut")
        )
    ),
    SellDeveloper(
        name = LocalizedText(
            ar = "حسن علام العقارية (Hassan Allam)",
            en = "Hassan Allam Properties"
        ),
        compounds = listOf(
            LocalizedText(ar = "سوان ليك التجمع (Swan Lake)", en = "Swan Lake Residences"),
            LocalizedText(ar = "سوان ليك الجونة", en = "Swan Lake El Gouna"),
            LocalizedText(ar = "سوان ليك الساحل الشمالي", en = "Swan Lake North Coast"),
            LocalizedText(ar = "هاب تاون المستقبل (HAPTown)", en = "HAPTown Mostakbal City"),
            LocalizedText(ar = "سبرينجز الشروق (The Springs)", en = "The Springs"),
            LocalizedText(ar = "بارك فيو التجمع (Park View)", en = "Park View")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "تطوير مصر (Tatweer Misr)", en = "Tatweer Misr"),
        compounds = listOf(
            LocalizedText(
                ar = "المونت جلالة العين السخنة (IL Monte Galala)",
                en = "IL Monte Galala"
            ),
            LocalizedText(ar = "فوكا باي الساحل (Fouka Bay)", en = "Fouka Bay"),
            LocalizedText(ar = "دي باي الساحل (D-Bay)", en = "D-Bay North Coast"),
            LocalizedText(
                ar = "بلوم فيلدز المستقبل (Bloomfields)",
                en = "Bloomfields Mostakbal City"
            ),
            LocalizedText(ar = "سولت الساحل (Salt)", en = "Salt North Coast"),
            LocalizedText(ar = "ريفرز الشيخ زايد (Rivers)", en = "Rivers Sheikh Zayed")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "سيتي إيدج للتطوير (City Edge)", en = "City Edge Developments"),
        compounds = listOf(
            LocalizedText(ar = "أبراج العلمين الجديدة (North Edge)", en = "North Edge Towers"),
            LocalizedText(ar = "المقصد العاصمة الإدارية (Al Maqsad)", en = "Al Maqsad New Capital"),
            LocalizedText(ar = "إيتابا الشيخ زايد (Etapa)", en = "Etapa Sheikh Zayed"),
            LocalizedText(ar = "زاهية المنصورة الجديدة (Zahya)", en = "Zahya New Mansoura"),
            LocalizedText(ar = "ماسبيرو بيزنس تاور (Maspero)", en = "Maspero Business Tower")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "لافيستا للتطوير (La Vista)", en = "La Vista Developments"),
        compounds = listOf(
            LocalizedText(ar = "لافيستا سيتي العاصمة (La Vista City)", en = "La Vista City"),
            LocalizedText(
                ar = "لافيستا رأس الحكمة / باي / كاسكادا",
                en = "La Vista Ras El Hekma / Bay"
            ),
            LocalizedText(ar = "الباتيوس الشيخ زايد / الشروق / التجمع", en = "El Patio"),
            LocalizedText(ar = "لافيستا العين السخنة (Ray / Topaz)", en = "La Vista Sokhna")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "نيو جيزة (New Giza)", en = "New Giza Developments"),
        compounds = listOf(
            LocalizedText(ar = "كمبوند نيو جيزة (New Giza 6th October)", en = "New Giza"),
            LocalizedText(ar = "سيتي فيو (City View)", en = "City View"),
            LocalizedText(ar = "سي شيل الساحل الشمالي (Seashell)", en = "Seashell"),
            LocalizedText(ar = "بلايا الساحل الشمالي (Playa)", en = "Playa Seashell")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "مراكز (Marakez - الحكير)", en = "Marakez Developments"),
        compounds = listOf(
            LocalizedText(ar = "ديستريكت فايف التجمع (District 5)", en = "District 5 New Cairo"),
            LocalizedText(ar = "أيون الشيخ زايد (Aeon Towers)", en = "Aeon Sheikh Zayed"),
            LocalizedText(ar = "رامتان (Ramatan)", en = "Ramatan")
        )
    ),
    SellDeveloper(
        name = LocalizedText(ar = "مجموعة درة (Dorra Group)", en = "Dorra Group"),
        compounds = listOf(
            LocalizedText(ar = "ذا أدرس إيست التجمع (The Address East)", en = "The Address East"),
            LocalizedText(ar = "فيليج ويست زايد (Village West)", en = "Village West Zayed")
        )
    ),
    SellDeveloper(
        name = LocalizedText(
            ar = "مطور عقاري آخر / شركة استثمار عقاري",
            en = "Other Developer / Real Estate Company"
        ),
        compounds = emptyList()
    )
)
