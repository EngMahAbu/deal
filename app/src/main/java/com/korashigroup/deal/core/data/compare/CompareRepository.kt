package com.korashigroup.deal.core.data.compare

import kotlinx.coroutines.flow.StateFlow

/**
 * Tray of units selected for side-by-side comparison. Persisted in DataStore so choices survive app restart.
 */
interface CompareRepository {
    /** Set of unit ids currently selected for comparison (capped at [MAX_COMPARE_UNITS]). */
    val compareIds: StateFlow<Set<String>>

    /**
     * Toggles [unitId] in the comparison tray. If already present, removes it and returns true.
     * If not present, adds it if below [MAX_COMPARE_UNITS] and returns true; otherwise returns false (limit reached).
     */
    suspend fun toggleCompare(unitId: String): Boolean

    /**
     * Adds [unitId] to the comparison tray if not already added and below [MAX_COMPARE_UNITS].
     * Returns true if added or already present, false if [MAX_COMPARE_UNITS] limit was reached.
     */
    suspend fun add(unitId: String): Boolean

    /** Removes [unitId] from the comparison tray. */
    suspend fun remove(unitId: String)

    /** Clears all units from the comparison tray. */
    suspend fun clearCompare()

    /** Replaces all units in the comparison tray with [unitIds] (capped at [MAX_COMPARE_UNITS]). */
    suspend fun setCompare(unitIds: Collection<String>)

    companion object {
        const val MAX_COMPARE_UNITS = 4
    }
}
