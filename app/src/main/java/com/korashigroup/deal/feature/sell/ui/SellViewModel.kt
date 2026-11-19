package com.korashigroup.deal.feature.sell.ui

import androidx.lifecycle.viewModelScope
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.model.LocalizedText
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError
import com.korashigroup.deal.core.ui.MviViewModel
import com.korashigroup.deal.core.ui.PhoneInput
import com.korashigroup.deal.core.ui.messageRes
import com.korashigroup.deal.core.util.MobileNumber
import com.korashigroup.deal.feature.sell.data.SellFormDto
import com.korashigroup.deal.feature.sell.domain.SellDeveloper
import com.korashigroup.deal.feature.sell.domain.SellInstallments
import com.korashigroup.deal.feature.sell.domain.SellRepository
import com.korashigroup.deal.feature.sell.domain.SellSubmission
import com.korashigroup.deal.feature.sell.domain.sellDevelopers
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val MAX_AMOUNT_DIGITS = 12
private const val LAST_DELIVERY_YEAR = 2029
private const val MONTHS_PER_YEAR = 12.0

/**
 * The Sell tab's form. Pre-fills user details when signed in; unauthenticated users are gated. Steps
 * persist a server draft on Next when signed in (`POST /api/sell-requests?draft=true` / `PUT ...`).
 */
@HiltViewModel
class SellViewModel @Inject constructor(
    private val lookupsRepository: LookupsRepository,
    private val sessionRepository: SessionRepository,
    private val sellRepository: SellRepository
) : MviViewModel<SellState, SellIntent, SellEffect>(SellState()) {
    private var lookupsJob: Job? = null
    private var subAreasJob: Job? = null
    private var districtsJob: Job? = null

    init {
        loadLookups()
        observeUser()
    }

    private fun observeUser() {
        viewModelScope.launch {
            sessionRepository.currentUser.collect { user ->
                setState {
                    copy(
                        user = user,
                        ownerName = if (ownerName.isBlank() &&
                            user != null
                        ) {
                            user.fullName
                        } else {
                            ownerName
                        },
                        ownerMobile = if (ownerMobile.number.isBlank() &&
                            user != null
                        ) {
                            val (country, local) = MobileNumber.split(user.phone)
                            PhoneInput(country, local)
                        } else {
                            ownerMobile
                        }
                    )
                }
            }
        }
    }

    override fun onIntent(intent: SellIntent) {
        when (intent) {
            is SellIntent.NameChanged -> setState { copy(ownerName = intent.value) }

            is SellIntent.MobileChanged ->
                setState { copy(ownerMobile = ownerMobile.typed(intent.value)) }

            is SellIntent.MobileCountryChanged ->
                setState { copy(ownerMobile = ownerMobile.withCountry(intent.country)) }

            is SellIntent.AltPhoneChanged ->
                setState { copy(ownerAltPhone = ownerAltPhone.typed(intent.value)) }

            is SellIntent.AltPhoneCountryChanged ->
                setState { copy(ownerAltPhone = ownerAltPhone.withCountry(intent.country)) }

            is SellIntent.NationalitySelected ->
                setState { copy(ownerNationality = intent.country) }

            is SellIntent.InstallmentFrequencySelected ->
                setState { copy(money = money.copy(installmentFrequency = intent.frequency)) }

            SellIntent.AreaMenuOpened -> if (currentState.options.lookupsFailed) loadLookups()

            is SellIntent.AreaSelected -> selectArea(intent)

            is SellIntent.LocationSelected -> selectLocation(intent)

            is SellIntent.NeighbourhoodSelected ->
                setState { copy(unit = unit.copy(district = intent.district), sheet = null) }

            is SellIntent.DeveloperSelected -> {
                val sameDeveloper =
                    intent.developer.name.ar == currentState.unit.developer?.name?.ar
                setState {
                    copy(
                        unit = unit.copy(
                            developer = intent.developer,
                            developerTyped = false,
                            compound = unit.compound.takeIf { sameDeveloper },
                            compoundTyped = unit.compoundTyped && sameDeveloper
                        ),
                        options = options.copy(compounds = intent.developer.compounds),
                        sheet = null
                    )
                }
                if (intent.developer.id != 0) {
                    viewModelScope.launch {
                        val result = lookupsRepository.getDeveloperCompounds(intent.developer.id)
                        if (result is ApiResult.Success) {
                            val apiCompounds = result.data.map { it.name }
                            setState {
                                copy(
                                    options = options.copy(
                                        compounds = apiCompounds.ifEmpty {
                                            intent.developer.compounds
                                        }
                                    )
                                )
                            }
                        }
                    }
                }
            }

            is SellIntent.DeliverySelected -> setState {
                copy(
                    unit = unit.copy(
                        delivered = intent.option.alreadyDelivered,
                        deliveryStatus = intent.option.ar,
                        deliveryDate = null
                    )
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

            SellIntent.CompoundListChosen -> setState {
                copy(unit = unit.copy(compound = null, compoundTyped = false))
            }

            // As on the website, a typed developer has no compound list, so its compound starts empty.
            SellIntent.DeveloperTypingChosen -> setState {
                copy(
                    unit = unit.copy(
                        developer = null,
                        developerTyped = true,
                        compound = null,
                        compoundTyped = false
                    ),
                    options = options.copy(compounds = emptyList()),
                    sheet = null
                )
            }

            is SellIntent.DeveloperTyped -> setState {
                // A typed name has no translation, so it stands for both languages.
                val name = intent.value.takeIf { it.isNotBlank() }
                copy(
                    unit = unit.copy(
                        developer = name?.let { SellDeveloper(name = LocalizedText(it, it)) }
                    )
                )
            }

            SellIntent.DeveloperListChosen -> setState {
                copy(
                    unit = unit.copy(
                        developer = null,
                        developerTyped = false,
                        compound = null,
                        compoundTyped = false
                    ),
                    options = options.copy(compounds = emptyList())
                )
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

            is SellIntent.PhotosPicked -> setState {
                copy(
                    papers = papers.copy(
                        photos = (papers.photos + intent.files).take(SellPapers.MAX_PHOTOS)
                    )
                )
            }

            is SellIntent.PhotoRemoved -> setState {
                copy(
                    papers = papers.copy(
                        photos = papers.photos.filterIndexed { i, _ ->
                            i !=
                                intent.index
                        }
                    )
                )
            }

            is SellIntent.DocumentPicked -> setState {
                val files = (papers.files(intent.document) + intent.files).take(intent.document.max)
                copy(
                    papers = papers.copy(documents = papers.documents + (intent.document to files))
                )
            }

            is SellIntent.DocumentFileRemoved -> setState {
                val files = papers.files(intent.document).filterIndexed { i, _ ->
                    i != intent.index
                }
                copy(
                    papers = papers.copy(documents = papers.documents + (intent.document to files))
                )
            }

            is SellIntent.RuleToggled -> setState {
                val agreed = papers.agreed
                copy(
                    papers = papers.copy(
                        agreed = if (intent.rule in
                            agreed
                        ) {
                            agreed - intent.rule
                        } else {
                            agreed + intent.rule
                        }
                    )
                )
            }

            SellIntent.RulesClicked -> sendEffect(SellEffect.OpenRules)

            SellIntent.TermsClicked -> sendEffect(SellEffect.OpenTerms)

            SellIntent.SendClicked -> send()

            SellIntent.LoginClicked -> sendEffect(SellEffect.OpenLogin)
        }
    }

    /**
     * The website checks every step again before sending and opens the first one with gaps; with none, the
     * draft is saved, its papers uploaded, and only then submitted.
     */
    private fun send() {
        if (currentState.sending) return
        val allRulesAgreed = currentState.papers.agreed.size >= SellRule.entries.size
        if (!allRulesAgreed) {
            setState { copy(step = SellStep.Photos, missing = listOf(SellMissing.Rules)) }
            sendEffect(SellEffect.ScrollToForm)
            return
        }
        val firstGap = SellStep.entries.firstNotNullOfOrNull { step ->
            missingIn(currentState.copy(step = step)).takeIf { it.isNotEmpty() }?.let { step to it }
        }
        if (firstGap != null) {
            val (step, missing) = firstGap
            setState { copy(step = step, missing = missing) }
            sendEffect(SellEffect.ScrollToForm)
            return
        }
        val submission = currentState.toSubmission() ?: return
        setState {
            copy(
                sending = true,
                sendError = null,
                sendErrorDetails = emptyList(),
                missing = emptyList()
            )
        }
        viewModelScope.launch {
            // The server checks the papers when the request is submitted, so: draft first, then files, then submit.
            val draft = sellRepository.saveDraft(
                currentState.toDraftDto(),
                currentState.draftCode,
                currentState.draftToken
            )
            if (draft is ApiResult.Failure) {
                sendFailed(draft.error)
                return@launch
            }
            val code = (draft as ApiResult.Success).data.code
            val token = draft.data.accessToken ?: currentState.draftToken
            setState { copy(draftCode = code, draftToken = token) }

            val done = currentState.uploadedFiles
            val uploads = sellRepository.uploadFiles(
                code,
                token,
                documents = submission.documents.filterNot { it.second in done },
                photos = submission.photos.filterNot { it in done }
            )
            setState { copy(uploadedFiles = uploadedFiles + uploads.uploaded) }

            when (val result = sellRepository.submit(code, token, submission)) {
                is ApiResult.Success -> {
                    // A fresh form for the next unit (the loaded areas and activities stay), then the website's
                    // `#thanks/sell/<code>` confirmation.
                    setState {
                        SellState(
                            user = user,
                            options = options.copy(subAreas = emptyList(), districts = emptyList()),
                            ownerName = user?.fullName.orEmpty(),
                            ownerMobile = user?.phone?.let {
                                val (country, local) = MobileNumber.split(it)
                                PhoneInput(country, local)
                            } ?: PhoneInput()
                        )
                    }
                    sendEffect(SellEffect.OpenThanks(code))
                }

                is ApiResult.Failure -> sendFailed(result.error)
            }
        }
    }

    private fun sendFailed(error: DataError) {
        val details = (error as? DataError.Validation)?.fieldErrors?.values?.flatten().orEmpty()
        setState {
            copy(sending = false, sendError = error.messageRes(), sendErrorDetails = details)
        }
    }

    /** The form as the website sends it: Arabic names, delivery as the website's status words. */
    private fun SellState.toSubmission(): SellSubmission? {
        val developer = unit.developer ?: return null
        val compound = unit.compound ?: return null
        val category = unit.category ?: return null
        val type = unit.type ?: return null
        val delivered = unit.delivered ?: return null
        val date = unit.deliveryDate
        val installments = installmentPlan()
        return SellSubmission(
            ownerName = ownerName.trim(),
            ownerPhone = ownerMobile.full,
            ownerAltPhone = ownerAltPhone.full.ifBlank { null },
            ownerNationality = ownerNationality.name,
            regionId = unit.region?.id,
            region = unit.region?.name?.ar,
            subAreaId = unit.subArea?.id,
            subArea = unit.subArea?.name?.ar,
            districtId = unit.district?.id,
            district = unit.district?.name?.ar,
            developer = developer.name.ar.trim(),
            compound = compound.ar.trim(),
            category = category.name.ar,
            type = type.ar,
            alreadyDelivered = delivered,
            deliveryStatus = unit.deliveryStatus ?: deliveryStatus(delivered, date?.year),
            deliveryDate = date?.takeUnless { delivered }?.toString(),
            contractPrice = money.contractPrice ?: 0,
            paid = money.paid ?: 0,
            installments = installments,
            hasFines = money.hasFines,
            fines = money.fines.takeIf { money.hasFines } ?: 0,
            marketPrice = money.marketPrice ?: 0,
            discount = money.discount,
            discountAmount = money.discountAmount.takeIf { money.discount } ?: 0,
            negotiable = money.negotiable,
            swap = money.swap,
            swapTarget = money.swapTarget.takeIf { money.swap }.orEmpty(),
            documents = papers.documents.flatMap { (document, files) ->
                files.map {
                    document.docType to
                        it.uri
                }
            },
            photos = papers.photos.map { it.uri }
        )
    }

    /**
     * The installment answers while part of the price is still owed, with the count and the years left worked out
     * as the website does: years = ceil(count × months between installments / 12).
     */
    private fun SellState.installmentPlan(): SellInstallments? {
        if (money.remaining == null) return null
        val frequency = money.installmentFrequency ?: return null
        val value = money.installmentValue?.takeIf { it > 0 } ?: return null
        val count = money.installmentsLeft ?: 0
        val years = Math.ceil(count * frequency.months / MONTHS_PER_YEAR).toInt()
        return SellInstallments(frequency.ar, value, count, years)
    }

    // The website's delivery words (its `kc` list): ready, a year up to 2028, then "2029+".
    private fun deliveryStatus(delivered: Boolean, year: Int?): String = when {
        delivered || year == null -> "استلام فوري"
        year >= LAST_DELIVERY_YEAR -> "استلام $LAST_DELIVERY_YEAR+"
        else -> "استلام $year"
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
        SellAmount.Installment -> copy(installmentValue = amount)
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
            val lookupsResult = lookupsRepository.getLookups()
            val developersResult = lookupsRepository.getDevelopers()
            val developers = (developersResult as? ApiResult.Success)?.data.orEmpty()
            when (lookupsResult) {
                is ApiResult.Success -> setState {
                    copy(
                        options = options.copy(
                            regions = lookupsResult.data.regions,
                            categories = lookupsResult.data.categories,
                            developers = developers.ifEmpty { sellDevelopers },
                            lookupsFailed = false
                        )
                    )
                }

                is ApiResult.Failure -> setState {
                    copy(
                        options = options.copy(
                            developers = developers.ifEmpty { sellDevelopers },
                            lookupsFailed = true
                        )
                    )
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
            persistDraftIfNeeded()
            SellStep.entries.getOrNull(currentState.step.ordinal + 1)?.let(::goTo)
        }
    }

    private fun persistDraftIfNeeded() {
        if (currentState.user == null) return
        val draftDto = currentState.toDraftDto()
        val draftCode = currentState.draftCode
        val draftToken = currentState.draftToken
        viewModelScope.launch {
            val result = sellRepository.saveDraft(draftDto, draftCode, draftToken)
            if (result is ApiResult.Success) {
                setState {
                    copy(
                        draftCode = result.data.code,
                        draftToken = result.data.accessToken ?: draftToken
                    )
                }
            }
        }
    }

    private fun SellState.toDraftDto(): SellFormDto {
        val date = unit.deliveryDate
        val delivered = unit.delivered
        val installments = installmentPlan()
        return SellFormDto(
            ownerName = ownerName.trim().ifBlank { null },
            ownerPhone = ownerMobile.full.ifBlank { null },
            ownerAltPhone = ownerAltPhone.full.ifBlank { null },
            ownerNationality = ownerNationality.name,
            installmentFrequency = installments?.frequency,
            installmentValue = (installments?.value ?: 0L).toDouble(),
            installmentsRemainingCount = installments?.count ?: 0,
            installmentPeriodYears = (installments?.years ?: 0).toDouble(),
            regionId = unit.region?.id,
            region = unit.region?.name?.ar,
            subAreaId = unit.subArea?.id,
            subArea = unit.subArea?.name?.ar,
            districtId = unit.district?.id,
            district = unit.district?.name?.ar,
            developer = unit.developer?.name?.ar?.trim(),
            compound = unit.compound?.ar?.trim(),
            propertyCategory = unit.category?.name?.ar,
            propertyType = unit.type?.ar,
            alreadyDelivered = delivered,
            deliveryStatus = delivered?.let {
                unit.deliveryStatus ?: deliveryStatus(it, date?.year)
            },
            deliveryDate = date?.takeUnless { delivered == true }?.toString(),
            contractPrice = (money.contractPrice ?: 0L).toDouble(),
            paidAmount = (money.paid ?: 0L).toDouble(),
            hasLatePenalties = money.hasFines,
            latePenaltiesAmount = (money.fines ?: 0L).toDouble(),
            deductPenaltiesFromPrice = true,
            currentMarketPrice = (money.marketPrice ?: 0L).toDouble(),
            willingToDiscount = money.discount,
            discountAmount = (money.discountAmount ?: 0L).toDouble(),
            negotiable = money.negotiable,
            eligibleForSwap = money.swap,
            swapTargetType = money.swapTarget.takeIf { money.swap }?.ifBlank { null },
            ackOwner = SellRule.Owner in papers.agreed,
            ackNoOverprice = SellRule.NoOverprice in papers.agreed,
            ackDeclareDues = SellRule.DeclareDues in papers.agreed
        )
    }

    private fun goTo(step: SellStep) {
        setState { copy(step = step, missing = emptyList()) }
        sendEffect(SellEffect.ScrollToForm)
    }

    // The website's checks for each step, in its order.
    private fun missingIn(state: SellState): List<SellMissing> = when (state.step) {
        SellStep.Details -> buildList {
            if (state.ownerName.isBlank()) add(SellMissing.Name)
            if (state.ownerMobile.number.isBlank() ||
                state.ownerMobile.error != null
            ) {
                add(SellMissing.Mobile)
            }
            // Optional, but checked once something is typed.
            val altPhone = state.ownerAltPhone
            if (altPhone.number.isNotEmpty() && altPhone.error != null) add(SellMissing.AltPhone)
        }

        SellStep.Unit -> buildList {
            val unit = state.unit
            if (unit.region == null) add(SellMissing.Area)
            if (unit.region != null && unit.subArea == null) add(SellMissing.Location)
            if (unit.developer == null) add(SellMissing.Developer)
            if (unit.compound?.ar.isNullOrBlank()) add(SellMissing.Compound)
            if (unit.category == null) add(SellMissing.Activity)
            if (unit.category != null && unit.type == null) add(SellMissing.UnitType)
            if (unit.delivered == null || unit.deliveryStatus.isNullOrBlank()) {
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
            if (money.remaining != null) {
                if (money.installmentFrequency == null) add(SellMissing.InstallmentType)
                if ((money.installmentValue ?: 0) == 0L) add(SellMissing.InstallmentAmount)
            }
            if (money.discount) {
                val discount = money.discountAmount ?: 0
                if (discount == 0L) add(SellMissing.DiscountAmount)
                if (paid > 0 && discount >= paid) add(SellMissing.DiscountOverPaid)
            }
        }

        SellStep.Photos -> buildList {
            val papers = state.papers
            if (papers.files(SellDocument.ContractPages).isEmpty()) add(SellMissing.ContractPages)
            if (papers.files(
                    SellDocument.PaymentSchedule
                ).isEmpty()
            ) {
                add(SellMissing.PaymentSchedule)
            }
            if (papers.files(SellDocument.UnitPlan).isEmpty()) add(SellMissing.UnitPlan)
            if (papers.files(SellDocument.UnitLocation).isEmpty()) add(SellMissing.UnitLocation)
            if (papers.agreed.size < SellRule.entries.size) add(SellMissing.Rules)
        }
    }
}
