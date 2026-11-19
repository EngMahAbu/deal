package com.korashigroup.deal.feature.sell.ui

import androidx.annotation.StringRes
import com.korashigroup.deal.R
import com.korashigroup.deal.core.model.Category
import com.korashigroup.deal.core.model.District
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.model.PhoneCountry
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.ui.PhoneInput
import com.korashigroup.deal.feature.sell.domain.InstallmentFrequency
import com.korashigroup.deal.feature.sell.domain.SellDeveloper
import com.korashigroup.deal.feature.sell.domain.SellPayout
import java.time.YearMonth

/** The four steps of the sell form, in order, as on the website and iOS. */
enum class SellStep(@StringRes val label: Int) {
    Details(R.string.sell_step_details),
    Unit(R.string.sell_step_unit),
    Money(R.string.sell_step_money),
    Photos(R.string.sell_step_photos);

    val number: Int get() = ordinal + 1
}

/** A required answer the current step is missing, named in the "Missing:" box. */
enum class SellMissing(@StringRes val label: Int) {
    Name(R.string.sell_missing_name),
    Mobile(R.string.sell_missing_mobile),
    AltPhone(R.string.sell_missing_alt_phone),
    Area(R.string.sell_missing_area),
    Location(R.string.sell_missing_location),
    Developer(R.string.sell_missing_developer),
    Compound(R.string.sell_missing_compound),
    Activity(R.string.sell_missing_activity),
    UnitType(R.string.sell_missing_unit_type),
    Delivery(R.string.sell_missing_delivery),
    ContractPrice(R.string.sell_missing_contract_price),
    Paid(R.string.sell_missing_paid),
    PaidOverContract(R.string.sell_missing_paid_over_contract),
    InstallmentType(R.string.sell_missing_installment_type),
    InstallmentAmount(R.string.sell_missing_installment_amount),
    DiscountAmount(R.string.sell_missing_discount),
    DiscountOverPaid(R.string.sell_missing_discount_over_paid),
    ContractPages(R.string.sell_missing_contract_pages),
    PaymentSchedule(R.string.sell_missing_payment_schedule),
    UnitPlan(R.string.sell_missing_unit_plan),
    UnitLocation(R.string.sell_missing_unit_location),
    Rules(R.string.sell_missing_rules)
}

/** A file the seller picked on the phone: its content URI and the name shown in the card. */
data class PickedFile(val uri: String, val name: String)

/**
 * The papers the review needs, as the website asks for them. [docType] is the
 * backend's DocumentType the upload will send; [max] is how many files the card takes.
 */
enum class SellDocument(
    @StringRes val title: Int,
    @StringRes val text: Int,
    val max: Int,
    val docType: Int
) {
    ContractPages(
        R.string.sell_doc_contract,
        R.string.sell_doc_contract_text,
        max = 4,
        docType = 1
    ),
    PaymentSchedule(R.string.sell_doc_schedule, R.string.sell_doc_annex_text, max = 1, docType = 6),
    UnitPlan(R.string.sell_doc_plan, R.string.sell_doc_annex_text, max = 1, docType = 7),
    UnitLocation(
        R.string.sell_doc_location,
        R.string.sell_doc_annex_text,
        max = 1,
        docType = 8
    )
}

/** The three rules the seller ticks before sending. */
enum class SellRule(@StringRes val title: Int, @StringRes val text: Int) {
    Owner(R.string.sell_rule_owner, R.string.sell_rule_owner_text),
    NoOverprice(R.string.sell_rule_overprice, R.string.sell_rule_overprice_text),
    DeclareDues(R.string.sell_rule_dues, R.string.sell_rule_dues_text)
}

/** Step 4's answers. */
data class SellPapers(
    /** Up to [MAX_PHOTOS]; the first is the cover. */
    val photos: List<PickedFile> = emptyList(),
    val documents: Map<SellDocument, List<PickedFile>> = emptyMap(),
    val agreed: Set<SellRule> = emptySet()
) {
    fun files(document: SellDocument): List<PickedFile> = documents[document].orEmpty()

    companion object {
        const val MAX_PHOTOS = 10
    }
}

/** A yes/no card of the money step; on, it may open more fields inside it. */
enum class SellToggle { Fines, Discount, Negotiable, Swap }

/** An amount field of the money step, in EGP. */
enum class SellAmount { ContractPrice, Paid, Installment, Fines, MarketPrice, Discount }

/** The money step's answers. Amounts are null while empty. */
data class SellMoneyAnswers(
    val contractPrice: Long? = null,
    val paid: Long? = null,
    // Asked only while part of the price is still owed to the developer.
    val installmentFrequency: InstallmentFrequency? = null,
    val installmentValue: Long? = null,
    val hasFines: Boolean = false,
    val fines: Long? = null,
    /** The developer's price for the same unit today (optional). */
    val marketPrice: Long? = null,
    val discount: Boolean = false,
    val discountAmount: Long? = null,
    val negotiable: Boolean = false,
    val swap: Boolean = false,
    val swapTarget: String = ""
) {
    /** What is still owed to the developer, or null when nothing is (or the amounts are not in yet). */
    val remaining: Long?
        get() {
            val contract = contractPrice ?: return null
            val paid = paid ?: return null
            return (contract - paid).takeIf { paid > 0 && it > 0 }
        }

    /** The website's count: what is left over one installment, rounded; null until both are in. */
    val installmentsLeft: Int?
        get() {
            val left = remaining ?: return null
            val value = installmentValue?.takeIf { it > 0 } ?: return null
            return Math.round(left.toDouble() / value).toInt()
        }

    /** "What you'll get back"; arrears always come off, as the website's default deducts them from the price. */
    val payout: SellPayout?
        get() = SellPayout.of(
            contract = contractPrice,
            paid = paid,
            discount = discountAmount.takeIf { discount },
            fines = fines.takeIf { hasFines }
        )

    fun amount(field: SellAmount): Long? = when (field) {
        SellAmount.ContractPrice -> contractPrice
        SellAmount.Paid -> paid
        SellAmount.Installment -> installmentValue
        SellAmount.Fines -> fines
        SellAmount.MarketPrice -> marketPrice
        SellAmount.Discount -> discountAmount
    }

    fun isOn(toggle: SellToggle): Boolean = when (toggle) {
        SellToggle.Fines -> hasFines
        SellToggle.Discount -> discount
        SellToggle.Negotiable -> negotiable
        SellToggle.Swap -> swap
    }
}

/** The full-height pickers of the unit step; the short lists (area, location, activity, type) are drop-down menus. */
enum class SellSheet { Neighbourhood, Developer, Compound, DeliveryDate }

/** What the unit step's pickers offer. Areas and activities come from lookups, locations follow the area. */
data class SellOptions(
    val regions: List<Region> = emptyList(),
    val categories: List<Category> = emptyList(),
    val subAreas: List<SubArea> = emptyList(),
    val districts: List<District> = emptyList(),
    val developers: List<SellDeveloper> = emptyList(),
    val compounds: List<LocalizedText> = emptyList(),
    /** Lookups could not be loaded; opening the Area menu tries again. */
    val lookupsFailed: Boolean = false
)

data class SellDeliveryOption(val ar: String, val en: String, val alreadyDelivered: Boolean) {
    fun label(language: String): String = if (language == "ar") {
        if (alreadyDelivered) "اتسلمت خلاص" else ar
    } else {
        if (alreadyDelivered) "Already handed over" else "Delivery $en"
    }
}

val sellDeliveryOptions: List<SellDeliveryOption> = buildList {
    add(SellDeliveryOption(ar = "استلام فوري", en = "Ready", alreadyDelivered = true))
    for (year in 2026..2035) {
        add(SellDeliveryOption(ar = "استلام $year", en = "$year", alreadyDelivered = false))
    }
    add(SellDeliveryOption(ar = "استلام 2036+", en = "2036+", alreadyDelivered = false))
}

/** The unit step's answers. Names are kept in both languages: the Arabic one is what the form will send. */
data class SellUnitAnswers(
    val region: Region? = null,
    val subArea: SubArea? = null,
    val district: District? = null,
    val developer: SellDeveloper? = null,
    /** "مش موجود؟ اكتب الاسم" was picked: [developer] holds whatever the seller types. */
    val developerTyped: Boolean = false,
    val compound: LocalizedText? = null,
    /** "مش موجود؟ اكتب الاسم" was picked: [compound] is whatever the seller types. */
    val compoundTyped: Boolean = false,
    val category: Category? = null,
    val type: LocalizedText? = null,
    /** Whether already delivered. */
    val delivered: Boolean? = null,
    /** Expected handover when not delivered yet. */
    val deliveryDate: YearMonth? = null,
    /** Delivery status string: "استلام فوري", "استلام 2026", etc. */
    val deliveryStatus: String? = null
)

data class SellState(
    val user: User? = null,
    val draftCode: String? = null,
    val draftToken: String? = null,
    val step: SellStep = SellStep.Details,
    val ownerName: String = "",
    val ownerMobile: PhoneInput = PhoneInput(),
    /** "The number you'd like us to call": optional, any country. */
    val ownerAltPhone: PhoneInput = PhoneInput(),
    val ownerNationality: PhoneCountry = PhoneCountry.Default,
    val unit: SellUnitAnswers = SellUnitAnswers(),
    val money: SellMoneyAnswers = SellMoneyAnswers(),
    val papers: SellPapers = SellPapers(),
    val options: SellOptions = SellOptions(),
    val sheet: SellSheet? = null,
    /** Filled when Next finds gaps; cleared on any step change. */
    val missing: List<SellMissing> = emptyList(),
    /** "Sending..." on the button while the request and its files go up. */
    val sending: Boolean = false,
    /** Why the last send failed, shown under the buttons. */
    @StringRes val sendError: Int? = null,
    /** The server's own reasons (such as which papers are missing), shown under [sendError]. Always Arabic. */
    val sendErrorDetails: List<String> = emptyList(),
    /** Content URIs already on the draft, so a retry after a failed send does not upload them twice. */
    val uploadedFiles: Set<String> = emptySet()
)

sealed interface SellIntent {
    data class NameChanged(val value: String) : SellIntent

    data class MobileChanged(val value: String) : SellIntent

    data class MobileCountryChanged(val country: PhoneCountry) : SellIntent

    data class AltPhoneChanged(val value: String) : SellIntent

    data class AltPhoneCountryChanged(val country: PhoneCountry) : SellIntent

    data class NationalitySelected(val country: PhoneCountry) : SellIntent

    data object AreaMenuOpened : SellIntent

    data class AreaSelected(val region: Region) : SellIntent

    data class LocationSelected(val subArea: SubArea) : SellIntent

    /** null is "Not specified". */
    data class NeighbourhoodSelected(val district: District?) : SellIntent

    data class DeveloperSelected(val developer: SellDeveloper) : SellIntent

    data class CompoundSelected(val compound: LocalizedText) : SellIntent

    data object CompoundTypingChosen : SellIntent

    /** The X beside a typed compound: back to the list. */
    data object CompoundListChosen : SellIntent

    data object DeveloperTypingChosen : SellIntent

    data class DeveloperTyped(val value: String) : SellIntent

    /** The X beside a typed developer: back to the list. */
    data object DeveloperListChosen : SellIntent

    data class CompoundTyped(val value: String) : SellIntent

    data class ActivitySelected(val category: Category) : SellIntent

    data class UnitTypeSelected(val type: LocalizedText) : SellIntent

    data class DeliverySelected(val option: SellDeliveryOption) : SellIntent

    data class DeliveredSelected(val delivered: Boolean) : SellIntent

    data class DeliveryDateConfirmed(val date: YearMonth) : SellIntent

    data class SheetOpened(val sheet: SellSheet) : SellIntent

    data object SheetDismissed : SellIntent

    data object NextClicked : SellIntent

    data object BackClicked : SellIntent

    /** A step in the strip; only steps already passed can be opened again. */
    data class StepClicked(val step: SellStep) : SellIntent

    data object WhatsAppClicked : SellIntent

    /** [value] is what was typed; anything but digits is dropped. */
    data class AmountChanged(val field: SellAmount, val value: String) : SellIntent

    data class InstallmentFrequencySelected(val frequency: InstallmentFrequency) : SellIntent

    data class Toggled(val toggle: SellToggle, val on: Boolean) : SellIntent

    data class SwapTargetChanged(val value: String) : SellIntent

    data class PhotosPicked(val files: List<PickedFile>) : SellIntent

    data class PhotoRemoved(val index: Int) : SellIntent

    data class DocumentPicked(val document: SellDocument, val files: List<PickedFile>) : SellIntent

    data class DocumentFileRemoved(val document: SellDocument, val index: Int) : SellIntent

    data class RuleToggled(val rule: SellRule) : SellIntent

    /** "All rules": the seller side of Your protection. */
    data object RulesClicked : SellIntent

    data object TermsClicked : SellIntent

    data object SendClicked : SellIntent

    data object LoginClicked : SellIntent
}

sealed interface SellEffect {
    data object OpenLogin : SellEffect

    /** Bring the form card back into view, so the new step or the "Missing:" box shows. */
    data object ScrollToForm : SellEffect

    data object OpenWhatsApp : SellEffect

    data object OpenRules : SellEffect

    data object OpenTerms : SellEffect

    /** The request is in: open the shared confirmation, as the website's `#thanks/sell/<code>`. */
    data class OpenThanks(val code: String) : SellEffect
}
