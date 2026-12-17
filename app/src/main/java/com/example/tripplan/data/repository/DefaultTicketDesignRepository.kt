package com.example.tripplan.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.tripplan.domain.repository.TicketDesign
import com.example.tripplan.domain.repository.TicketDesignRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DefaultTicketDesignRepository @Inject constructor(private val store: DataStore<Preferences>) : TicketDesignRepository {
    override fun observe() = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs -> TicketDesign.entries.firstOrNull { it.name == prefs[KEY] } ?: TicketDesign.CLASSIC }
    override suspend fun set(design: TicketDesign) { store.edit { it[KEY] = design.name } }
    private companion object { val KEY = stringPreferencesKey("ticket_design") }
}
