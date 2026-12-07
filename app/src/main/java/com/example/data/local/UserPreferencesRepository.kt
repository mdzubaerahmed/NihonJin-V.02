package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nihonjin_prefs")

data class UserPrefs(
    val userName: String = "",
    val language: AppLanguage = AppLanguage.EN,
    val isDarkTheme: Boolean = true,
    val startDate: String = todayIsoDate()
)

fun todayIsoDate(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val LANGUAGE = stringPreferencesKey("language")
        val IS_DARK = booleanPreferencesKey("is_dark_theme")
        val START_DATE = stringPreferencesKey("start_date")
    }

    val userPrefs: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        UserPrefs(
            userName = prefs[Keys.USER_NAME] ?: "",
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            isDarkTheme = prefs[Keys.IS_DARK] ?: true,
            startDate = prefs[Keys.START_DATE] ?: todayIsoDate()
        )
    }

    suspend fun ensureStartDate() {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.START_DATE] == null) {
                prefs[Keys.START_DATE] = todayIsoDate()
            }
        }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim()
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_DARK] = isDark
        }
    }
}
