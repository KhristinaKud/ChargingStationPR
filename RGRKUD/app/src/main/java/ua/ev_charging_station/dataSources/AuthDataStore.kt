package ua.ev_charging_station.dataSources

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore для збереження токена між запусками застосунку
val Context.authDataStore by preferencesDataStore(name = "auth_prefs")

class AuthDataStore(private val context: Context) {

    private val dataStore = context.authDataStore
    private val tokenKey = stringPreferencesKey("token")

    // Flow з поточним токеном (null — користувач не увійшов)
    val tokenFlow: Flow<String?> = dataStore.data.map { prefs -> prefs[tokenKey] }

    suspend fun saveToken(token: String) {
        dataStore.edit { prefs -> prefs[tokenKey] = token }
    }

    suspend fun clearToken() {
        dataStore.edit { prefs -> prefs.remove(tokenKey) }
    }
}
