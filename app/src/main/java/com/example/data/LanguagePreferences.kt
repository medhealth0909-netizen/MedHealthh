package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.medHealthDataStore by preferencesDataStore(name = "medhealth_prefs")

class LanguagePreferences(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("app_language")

    val languageFlow: Flow<AppLanguage> = context.applicationContext.medHealthDataStore.data
        .map { prefs -> AppLanguage.fromCode(prefs[keyLanguage]) }

    suspend fun setLanguage(language: AppLanguage) {
        context.applicationContext.medHealthDataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }
}
