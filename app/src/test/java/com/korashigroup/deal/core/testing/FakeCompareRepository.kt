package com.korashigroup.deal.core.testing

import com.korashigroup.deal.core.data.compare.CompareRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeCompareRepository(initialIds: Set<String> = emptySet()) : CompareRepository {
    private val _compareIds = MutableStateFlow(initialIds)
    override val compareIds: StateFlow<Set<String>> = _compareIds.asStateFlow()

    override suspend fun toggleCompare(unitId: String): Boolean {
        val current = _compareIds.value
        return if (unitId in current) {
            remove(unitId)
            true
        } else {
            add(unitId)
        }
    }

    override suspend fun add(unitId: String): Boolean {
        val current = _compareIds.value
        if (unitId in current) return true
        if (current.size >= CompareRepository.MAX_COMPARE_UNITS) return false
        _compareIds.value = current + unitId
        return true
    }

    override suspend fun remove(unitId: String) {
        _compareIds.value = _compareIds.value - unitId
    }

    override suspend fun clearCompare() {
        _compareIds.value = emptySet()
    }

    override suspend fun setCompare(unitIds: Collection<String>) {
        _compareIds.value = unitIds.take(CompareRepository.MAX_COMPARE_UNITS).toSet()
    }
}
