package com.korashigroup.deal.feature.sell.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.util.MobileNumber
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val MAX_AMOUNT_DIGITS = 12

/**
 * The Sell tab's form. The fields start empty even when signed in, as on iOS (the website prefills them). Steps
 * move locally for now: the website saves a server draft on every Next (`POST /api/sell-requests?draft=true`),
 * which joins with the money and photos steps.
 */
@HiltViewModel
class SellViewModel @Inject constructor(private val lookupsRepository: LookupsRepository) :
    MviViewModel<SellState, SellIntent, SellEffect>(SellState()) {
    private var lookupsJob: Job? = null
    private var subAreasJob: Job? = null
    private var districtsJob: Job? = null

    init {
        loadLookups()
    }

    override fun onIntent(intent: SellIntent) {
        when (intent) {
            is SellIntent.NameChanged -> setState { copy(ownerName = intent.value) }

            is SellIntent.MobileChanged ->
                setState { copy(ownerMobile = MobileNumber.normalize(intent.value)) }

            SellIntent.AreaMenuOpened -> if (currentState.options.lookupsFailed) loadLookups()

            is SellIntent.AreaSelected -> selectArea(intent)

            is SellIntent.LocationSelected -> selectLocation(intent)

            is SellIntent.NeighbourhoodSelected ->
                setState { copy(unit = unit.copy(district = intent.district), sheet = null) }

            is SellIntent.DeveloperSelected -> setState {
                val sameDeveloper = intent.developer == unit.developer
                copy(
                    unit = unit.copy(
                        developer = intent.developer,
                        compound = unit.compound.takeIf { sameDeveloper },
                        compoundTyped = unit.compoundTyped && sameDeveloper
                    ),
                    sheet = null
                )
            }

            is SellIntent.CompoundSelected -> setState {
                copy(
                    unit = unit.copy(compound = intent.compound, compoundTyped = false),
                    sheet = null
                )
            }

            SellIntent.CompoundTypingChosen -> setState {
                copy(unit = unit.copy(compound = null, compoundTyped = true), sheet = null)
            }

            is SellIntent.CompoundTyped -> setState {
                // A typed name has no translation, so it stands for both languages.
                val name = intent.value.takeIf { it.isNotEmpty() }?.let { LocalizedText(it, it) }
                copy(unit = unit.copy(compound = name))
            }

            is SellIntent.ActivitySelected -> setState {
                val same = intent.category == unit.category
                copy(
                    unit = unit.copy(
                        category = intent.category,
                        type = unit.type.takeIf { same }
                    )
                )
            }

            is SellIntent.UnitTypeSelected -> setState {
                copy(unit = unit.copy(type = intent.type))
            }

            is SellIntent.DeliveredSelected -> {
                setState {
                    copy(
                        unit = unit.copy(
                            delivered = intent.delivered,
                            deliveryDate = unit.deliveryDate.takeUnless { intent.delivered }
                        )
                    )
                }
                // "No" goes straight to the date, as on iOS.
                if (!intent.delivered && currentState.unit.deliveryDate == null) {
                    setState { copy(sheet = SellSheet.DeliveryDate) }
                }
            }

            is SellIntent.DeliveryDateConfirmed ->
                setState { copy(unit = unit.copy(deliveryDate = intent.date), sheet = null) }

            is SellIntent.SheetOpened -> setState { copy(sheet = intent.sheet) }

            SellIntent.SheetDismissed -> setState { copy(sheet = null) }

            SellIntent.NextClicked -> next()

            SellIntent.BackClicked -> SellStep.entries.getOrNull(
                currentState.step.ordinal - 1
            )?.let(::goTo)

            is SellIntent.StepClicked -> if (intent.step < currentState.step) goTo(intent.step)

            SellIntent.WhatsAppClicked -> sendEffect(SellEffect.OpenWhatsApp)

            is SellIntent.AmountChanged -> setState {
                copy(money = money.withAmount(intent.field, parseAmount(intent.value)))
            }

            is SellIntent.Toggled -> setState {
                copy(money = money.withToggle(intent.toggle, intent.on))
            }

            is SellIntent.SwapTargetChanged -> setState {
                copy(money = money.copy(swapTarget = intent.value))
            }
        }
    }

    // Digits only, with Arabic-Indic and Persian digits turned Latin; at most 12, well past any unit price.
    private fun parseAmount(value: String): Long? = value
        .map { c ->
            when (c) {
                in '٠'..'٩' -> '0' + (c - '٠')
                in '۰'..'۹' -> '0' + (c - '۰')
                else -> c
            }
        }
        .filter { it in '0'..'9' }
        .joinToString("")
        .take(MAX_AMOUNT_DIGITS)
        .toLongOrNull()

    private fun SellMoneyAnswers.withAmount(field: SellAmount, amount: Long?) = when (field) {
        SellAmount.ContractPrice -> copy(contractPrice = amount)
        SellAmount.Paid -> copy(paid = amount)
        SellAmount.Fines -> copy(fines = amount)
        SellAmount.MarketPrice -> copy(marketPrice = amount)
        SellAmount.Discount -> copy(discountAmount = amount)
    }

    private fun SellMoneyAnswers.withToggle(toggle: SellToggle, on: Boolean) = when (toggle) {
        SellToggle.Fines -> copy(hasFines = on)
        SellToggle.Discount -> copy(discount = on)
        SellToggle.Negotiable -> copy(negotiable = on)
        SellToggle.Swap -> copy(swap = on)
    }

    private fun loadLookups() {
        if (lookupsJob?.isActive == true) return
        setState { copy(options = options.copy(lookupsFailed = false)) }
        lookupsJob = viewModelScope.launch {
            when (val result = lookupsRepository.getLookups()) {
                is ApiResult.Success -> setState {
                    copy(
                        options = options.copy(
                            regions = result.data.regions,
                            categories = result.data.categories
                        )
                    )
                }

                is ApiResult.Failure -> setState {
                    copy(options = options.copy(lookupsFailed = true))
                }
            }
        }
    }

    private fun selectArea(intent: SellIntent.AreaSelected) {
        if (intent.region == currentState.unit.region) return
        setState {
            copy(
                unit = unit.copy(region = intent.region, subArea = null, district = null),
                options = options.copy(subAreas = emptyList(), districts = emptyList())
            )
        }
        subAreasJob?.cancel()
        districtsJob?.cancel()
        subAreasJob = viewModelScope.launch {
            val result = lookupsRepository.getSubAreas(intent.region.id)
            if (result is ApiResult.Success) {
                setState { copy(options = options.copy(subAreas = result.data)) }
            }
        }
    }

    private fun selectLocation(intent: SellIntent.LocationSelected) {
        if (intent.subArea == currentState.unit.subArea) return
        setState {
            copy(
                unit = unit.copy(subArea = intent.subArea, district = null),
                options = options.copy(districts = emptyList())
            )
        }
        districtsJob?.cancel()
        // Only places with neighbourhoods get the optional Neighbourhood field.
        if (intent.subArea.districtsCount == 0) return
        districtsJob = viewModelScope.launch {
            val result = lookupsRepository.getDistricts(intent.subArea.id)
            if (result is ApiResult.Success) {
                setState { copy(options = options.copy(districts = result.data)) }
            }
        }
    }

    private fun next() {
        val missing = missingIn(currentState)
        if (missing.isNotEmpty()) {
            setState { copy(missing = missing) }
            sendEffect(SellEffect.ScrollToForm)
        } else {
            SellStep.entries.getOrNull(currentState.step.ordinal + 1)?.let(::goTo)
        }
    }

    private fun goTo(step: SellStep) {
        setState { copy(step = step, missing = emptyList()) }
        sendEffect(SellEffect.ScrollToForm)
    }

    // The website's checks for each step, in its order.
    private fun missingIn(state: SellState): List<SellMissing> = when (state.step) {
        SellStep.Details -> buildList {
            if (state.ownerName.isBlank()) add(SellMissing.Name)
            if (!MobileNumber.isValid(state.ownerMobile)) add(SellMissing.Mobile)
        }

        SellStep.Unit -> buildList {
            val unit = state.unit
            if (unit.region == null) add(SellMissing.Area)
            if (unit.region != null && unit.subArea == null) add(SellMissing.Location)
            if (unit.developer == null) add(SellMissing.Developer)
            if (unit.compound?.ar.isNullOrBlank()) add(SellMissing.Compound)
            if (unit.category == null) add(SellMissing.Activity)
            if (unit.category != null && unit.type == null) add(SellMissing.UnitType)
            if (unit.delivered == null || (!unit.delivered && unit.deliveryDate == null)) {
                add(SellMissing.Delivery)
            }
        }

        SellStep.Money -> buildList {
            val money = state.money
            val contract = money.contractPrice ?: 0
            val paid = money.paid ?: 0
            if (contract == 0L) add(SellMissing.ContractPrice)
            if (paid == 0L) add(SellMissing.Paid)
            if (contract > 0 && paid > contract) add(SellMissing.PaidOverContract)
            if (money.discount) {
                val discount = money.discountAmount ?: 0
                if (discount == 0L) add(SellMissing.DiscountAmount)
                if (paid > 0 && discount >= paid) add(SellMissing.DiscountOverPaid)
            }
        }

        else -> emptyList()
    }
}
