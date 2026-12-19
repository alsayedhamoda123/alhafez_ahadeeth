package com.example.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.engine.IdListCodec
import com.example.domain.model.AppSettings
import com.example.domain.model.HadithFontWeight
import com.example.domain.model.HadithLineSpacing
import com.example.domain.model.HadithTextSize
import com.example.domain.model.ReminderSettings
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "alhafez_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val FONT_WEIGHT = stringPreferencesKey("font_weight")
        val LINE_SPACING = stringPreferencesKey("line_spacing")
        val SHOW_DIACRITICS = booleanPreferencesKey("show_diacritics")
        val DAILY_TARGET = intPreferencesKey("daily_target")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LAST_APP_OPEN_AT = longPreferencesKey("last_app_open_at")
        val LAST_MEMORIZED_AT = longPreferencesKey("last_memorized_at")

        val WARD_DAILY_ENABLED = booleanPreferencesKey("ward_daily_enabled")
        val WARD_HOUR = intPreferencesKey("ward_hour")
        val WARD_MINUTE = intPreferencesKey("ward_minute")
        val WARD_WEEKDAYS = stringPreferencesKey("ward_weekdays")
        val REVIEW_DUE_ENABLED = booleanPreferencesKey("review_due_enabled")
        val INACTIVITY_ENABLED = booleanPreferencesKey("inactivity_enabled")
        val INACTIVITY_DAYS = intPreferencesKey("inactivity_days")
        val DAILY_HADITH_ENABLED = booleanPreferencesKey("daily_hadith_enabled")
        val DAILY_HADITH_HOUR = intPreferencesKey("daily_hadith_hour")
        val DAILY_HADITH_MINUTE = intPreferencesKey("daily_hadith_minute")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name)
            }.getOrDefault(ThemeMode.LIGHT),
            textSize = runCatching {
                HadithTextSize.valueOf(prefs[Keys.TEXT_SIZE] ?: HadithTextSize.MEDIUM.name)
            }.getOrDefault(HadithTextSize.MEDIUM),
            fontWeight = runCatching {
                HadithFontWeight.valueOf(prefs[Keys.FONT_WEIGHT] ?: HadithFontWeight.REGULAR.name)
            }.getOrDefault(HadithFontWeight.REGULAR),
            lineSpacing = runCatching {
                HadithLineSpacing.valueOf(prefs[Keys.LINE_SPACING] ?: HadithLineSpacing.COMFORTABLE.name)
            }.getOrDefault(HadithLineSpacing.COMFORTABLE),
            showDiacritics = prefs[Keys.SHOW_DIACRITICS] ?: true,
            dailyTarget = (prefs[Keys.DAILY_TARGET] ?: 3).coerceIn(1, 20),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            lastAppOpenAt = prefs[Keys.LAST_APP_OPEN_AT] ?: 0L,
            lastMemorizedAt = prefs[Keys.LAST_MEMORIZED_AT] ?: 0L,
            reminders = ReminderSettings(
                wardDailyEnabled = prefs[Keys.WARD_DAILY_ENABLED] ?: true,
                wardHour = prefs[Keys.WARD_HOUR] ?: 7,
                wardMinute = prefs[Keys.WARD_MINUTE] ?: 30,
                wardWeekdays = IdListCodec.decodeInts(prefs[Keys.WARD_WEEKDAYS] ?: ""),
                reviewDueEnabled = prefs[Keys.REVIEW_DUE_ENABLED] ?: true,
                inactivityEnabled = prefs[Keys.INACTIVITY_ENABLED] ?: true,
                inactivityDaysThreshold = (prefs[Keys.INACTIVITY_DAYS] ?: 2).coerceIn(1, 14),
                dailyHadithEnabled = prefs[Keys.DAILY_HADITH_ENABLED] ?: false,
                dailyHadithHour = prefs[Keys.DAILY_HADITH_HOUR] ?: 12,
                dailyHadithMinute = prefs[Keys.DAILY_HADITH_MINUTE] ?: 0
            )
        )
    }

    suspend fun getSettings(): AppSettings = settingsFlow.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setTextSize(size: HadithTextSize) {
        context.settingsDataStore.edit { it[Keys.TEXT_SIZE] = size.name }
    }

    suspend fun setFontWeight(weight: HadithFontWeight) {
        context.settingsDataStore.edit { it[Keys.FONT_WEIGHT] = weight.name }
    }

    suspend fun setLineSpacing(spacing: HadithLineSpacing) {
        context.settingsDataStore.edit { it[Keys.LINE_SPACING] = spacing.name }
    }

    suspend fun setShowDiacritics(show: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_DIACRITICS] = show }
    }

    suspend fun setDailyTarget(target: Int) {
        context.settingsDataStore.edit { it[Keys.DAILY_TARGET] = target.coerceIn(1, 20) }
    }

    suspend fun markAppOpened(nowMillis: Long = System.currentTimeMillis()) {
        context.settingsDataStore.edit { it[Keys.LAST_APP_OPEN_AT] = nowMillis }
    }

    suspend fun markMemorized(nowMillis: Long = System.currentTimeMillis()) {
        context.settingsDataStore.edit { it[Keys.LAST_MEMORIZED_AT] = nowMillis }
    }

    suspend fun updateReminders(reminders: ReminderSettings) {
        context.settingsDataStore.edit {
            it[Keys.WARD_DAILY_ENABLED] = reminders.wardDailyEnabled
            it[Keys.WARD_HOUR] = reminders.wardHour.coerceIn(0, 23)
            it[Keys.WARD_MINUTE] = reminders.wardMinute.coerceIn(0, 59)
            it[Keys.WARD_WEEKDAYS] = IdListCodec.encodeInts(reminders.wardWeekdays)
            it[Keys.REVIEW_DUE_ENABLED] = reminders.reviewDueEnabled
            it[Keys.INACTIVITY_ENABLED] = reminders.inactivityEnabled
            it[Keys.INACTIVITY_DAYS] = reminders.inactivityDaysThreshold.coerceIn(1, 14)
            it[Keys.DAILY_HADITH_ENABLED] = reminders.dailyHadithEnabled
            it[Keys.DAILY_HADITH_HOUR] = reminders.dailyHadithHour.coerceIn(0, 23)
            it[Keys.DAILY_HADITH_MINUTE] = reminders.dailyHadithMinute.coerceIn(0, 59)
        }
    }
}
