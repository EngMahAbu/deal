package com.korashigroup.deal.core.data.compare

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Singleton
class CompareRepositoryImpl @Inject constructor(@ApplicationContext private val context: Context) :
    CompareRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile(DATASTORE_FILE)
    }

    private val _compareIds = MutableStateFlow<Set<String>>(emptySet())
    override val compareIds: StateFlow<Set<String>> = _compareIds.asStateFlow()

    init {
        scope.launch {
            dataStore.data
                .map { prefs -> prefs[COMPARE_IDS_KEY] ?: emptySet() }
                .collect { ids ->
                    _compareIds.value = ids
                }
        }
    }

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

        val updated = current + unitId
        _compareIds.value = updated
        dataStore.edit { prefs ->
            prefs[COMPARE_IDS_KEY] = updated
        }
        return true
    }

    override suspend fun remove(unitId: String) {
        val current = _compareIds.value
        if (unitId !in current) return
        val updated = current - unitId
        _compareIds.value = updated
        dataStore.edit { prefs ->
            prefs[COMPARE_IDS_KEY] = updated
        }
    }

    override suspend fun clearCompare() {
        _compareIds.value = emptySet()
        dataStore.edit { prefs ->
            prefs.remove(COMPARE_IDS_KEY)
        }
    }

    override suspend fun setCompare(unitIds: Collection<String>) {
        val updated = unitIds.take(CompareRepository.MAX_COMPARE_UNITS).toSet()
        _compareIds.value = updated
        dataStore.edit { prefs ->
            prefs[COMPARE_IDS_KEY] = updated
        }
    }

    private companion object {
        const val DATASTORE_FILE = "deal_compare_prefs"
        val COMPARE_IDS_KEY = stringSetPreferencesKey("compare_unit_ids")
    }
}
