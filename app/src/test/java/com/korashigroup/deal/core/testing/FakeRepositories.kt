package com.korashigroup.deal.core.testing

import com.korashigroup.deal.core.data.inquiries.InquiriesRepository
import com.korashigroup.deal.core.data.lookups.LookupsRepository
import com.korashigroup.deal.core.data.units.UnitsRepository
import com.korashigroup.deal.core.data.verify.VerifyRepository
import com.korashigroup.deal.core.model.Compound
import com.korashigroup.deal.core.model.ContactInquiry
import com.korashigroup.deal.core.model.Developer
import com.korashigroup.deal.core.model.District
import com.korashigroup.deal.core.model.InquiryCreated
import com.korashigroup.deal.core.model.Lookups
import com.korashigroup.deal.core.model.Paged
import com.korashigroup.deal.core.model.Region
import com.korashigroup.deal.core.model.SearchAlertInquiry
import com.korashigroup.deal.core.model.StatementInquiry
import com.korashigroup.deal.core.model.SubArea
import com.korashigroup.deal.core.model.UnitListing
import com.korashigroup.deal.core.model.UnitVerificationResult
import com.korashigroup.deal.core.model.UnitsQuery
import com.korashigroup.deal.core.model.UserInquiry
import com.korashigroup.deal.core.model.ViewingInquiry
import com.korashigroup.deal.core.network.ApiResult
import com.korashigroup.deal.core.network.DataError

/** Serves [Fixtures] instead of the API; set [failure] to make every call fail with it. */
class FakeUnitsRepository(
    private val units: List<UnitListing> = Fixtures.units,
    var failure: DataError? = null
) : UnitsRepository {
    var allUnitsCalls = 0
        private set

    private fun <T> result(data: () -> T): ApiResult<T> =
        failure?.let { ApiResult.Failure(it) } ?: ApiResult.Success(data())

    override suspend fun getUnits(
        query: UnitsQuery,
        page: Int,
        pageSize: Int
    ): ApiResult<Paged<UnitListing>> = result {
        val pages = units.chunked(pageSize)
        Paged(
            pages.getOrElse(page - 1) { emptyList() },
            page,
            pageSize,
            units.size,
            pages.size,
            page < pages.size
        )
    }

    override suspend fun getAllUnits(forceRefresh: Boolean): ApiResult<List<UnitListing>> {
        allUnitsCalls++
        return result { units }
    }

    override suspend fun getUnit(idOrCode: String): ApiResult<UnitListing> =
        units.firstOrNull { it.id == idOrCode || it.publicCode == idOrCode }
            ?.let { result { it } } ?: ApiResult.Failure(DataError.NotFound())

    override suspend fun getSimilarUnits(id: String, take: Int): ApiResult<List<UnitListing>> =
        result { units.filter { it.id != id }.take(take) }
}

class FakeLookupsRepository(
    private val lookups: Lookups = Fixtures.lookups,
    private val subAreas: Map<Int, List<SubArea>> = emptyMap(),
    var failure: DataError? = null
) : LookupsRepository {
    private fun <T> result(data: () -> T): ApiResult<T> =
        failure?.let { ApiResult.Failure(it) } ?: ApiResult.Success(data())

    override suspend fun getLookups(forceRefresh: Boolean): ApiResult<Lookups> = result { lookups }

    override suspend fun getRegions(): ApiResult<List<Region>> = result { lookups.regions }

    override suspend fun getSubAreas(regionId: Int): ApiResult<List<SubArea>> = result {
        subAreas[regionId].orEmpty()
    }

    override suspend fun getDistricts(subAreaId: Int): ApiResult<List<District>> = result {
        emptyList()
    }

    override suspend fun getDevelopers(query: String?): ApiResult<List<Developer>> = result {
        emptyList()
    }

    override suspend fun getDeveloperCompounds(developerId: Int): ApiResult<List<Compound>> =
        result {
            emptyList()
        }
}

class FakeVerifyRepository(
    var result: UnitVerificationResult? = null,
    var failure: DataError? = null
) : VerifyRepository {
    override suspend fun verifyUnit(code: String): ApiResult<UnitVerificationResult> =
        failure?.let { ApiResult.Failure(it) }
            ?: result?.let { ApiResult.Success(it) }
            ?: ApiResult.Success(
                UnitVerificationResult(found = false, verified = false, code = code)
            )
}

class FakeInquiriesRepository(
    var createdId: Int = 101,
    var myInquiriesList: List<UserInquiry> = emptyList(),
    var failure: DataError? = null
) : InquiriesRepository {
    override suspend fun submitViewingInquiry(inquiry: ViewingInquiry): ApiResult<InquiryCreated> =
        failure?.let { ApiResult.Failure(it) } ?: ApiResult.Success(InquiryCreated(createdId))

    override suspend fun submitContactInquiry(inquiry: ContactInquiry): ApiResult<InquiryCreated> =
        failure?.let { ApiResult.Failure(it) } ?: ApiResult.Success(InquiryCreated(createdId))

    override suspend fun submitStatementInquiry(
        inquiry: StatementInquiry
    ): ApiResult<InquiryCreated> =
        failure?.let { ApiResult.Failure(it) } ?: ApiResult.Success(InquiryCreated(createdId))

    override suspend fun submitSearchAlert(inquiry: SearchAlertInquiry): ApiResult<InquiryCreated> =
        failure?.let { ApiResult.Failure(it) } ?: ApiResult.Success(InquiryCreated(createdId))

    override suspend fun getMyInquiries(): ApiResult<List<UserInquiry>> =
        failure?.let { ApiResult.Failure(it) } ?: ApiResult.Success(myInquiriesList)
}
