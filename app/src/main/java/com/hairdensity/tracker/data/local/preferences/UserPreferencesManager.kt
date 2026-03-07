package com.hairdensity.tracker.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val IS_ONBOARDING_COMPLETE = booleanPreferencesKey("is_onboarding_complete")
        val NOTIFICATION_INTERVAL_DAYS = intPreferencesKey("notification_interval_days")
        val CLOUD_ANALYSIS_ENABLED = booleanPreferencesKey("cloud_analysis_enabled")
        val CLAUDE_API_KEY = stringPreferencesKey("claude_api_key")
        val ACTIVE_PROFILE_ID = longPreferencesKey("active_profile_id")
    }

    val isOnboardingComplete: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.IS_ONBOARDING_COMPLETE] ?: false }

    val notificationIntervalDays: Flow<Int> = context.dataStore.data
        .map { it[Keys.NOTIFICATION_INTERVAL_DAYS] ?: 7 }

    val cloudAnalysisEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.CLOUD_ANALYSIS_ENABLED] ?: false }

    val claudeApiKey: Flow<String> = context.dataStore.data
        .map { it[Keys.CLAUDE_API_KEY] ?: "" }

    val activeProfileId: Flow<Long> = context.dataStore.data
        .map { it[Keys.ACTIVE_PROFILE_ID] ?: 0L }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { it[Keys.IS_ONBOARDING_COMPLETE] = complete }
    }

    suspend fun setNotificationIntervalDays(days: Int) {
        context.dataStore.edit { it[Keys.NOTIFICATION_INTERVAL_DAYS] = days }
    }

    suspend fun setCloudAnalysisEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLOUD_ANALYSIS_ENABLED] = enabled }
    }

    suspend fun setClaudeApiKey(key: String) {
        context.dataStore.edit { it[Keys.CLAUDE_API_KEY] = key }
    }

    suspend fun setActiveProfileId(id: Long) {
        context.dataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = id }
    }
}
