package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppPreferences
import com.example.model.ColorMode
import com.example.model.CurrencyId
import com.example.model.FontSizeId
import com.example.model.FontWeightId
import com.example.model.LanguageId
import com.example.model.ThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.moneyTrackDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "moneytrack_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val COLOR_MODE = stringPreferencesKey("color_mode")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val FONT_WEIGHT = stringPreferencesKey("font_weight")
        val CURRENCY_ID = stringPreferencesKey("currency_id")
        val LANGUAGE_ID = stringPreferencesKey("language_id")
        val LOCAL_PERSONAL_AVATAR = stringPreferencesKey("local_personal_avatar")
        val LOCAL_FAMILY_AVATAR = stringPreferencesKey("local_family_avatar")
    }

    val preferencesFlow: Flow<AppPreferences> = context.moneyTrackDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            AppPreferences(
                themeId = ThemeId.fromValue(prefs[Keys.THEME_ID]),
                colorMode = ColorMode.fromValue(prefs[Keys.COLOR_MODE]),
                fontSize = FontSizeId.fromValue(prefs[Keys.FONT_SIZE]),
                fontWeight = FontWeightId.fromValue(prefs[Keys.FONT_WEIGHT]),
                currencyId = CurrencyId.fromValue(prefs[Keys.CURRENCY_ID]),
                languageId = LanguageId.fromValue(prefs[Keys.LANGUAGE_ID]),
                localPersonalAvatar = prefs[Keys.LOCAL_PERSONAL_AVATAR] ?: "preset:p-emerald",
                localFamilyAvatar = prefs[Keys.LOCAL_FAMILY_AVATAR] ?: "preset:f-home"
            )
        }

    suspend fun setThemeId(themeId: ThemeId) {
        context.moneyTrackDataStore.edit { it[Keys.THEME_ID] = themeId.value }
    }

    suspend fun setColorMode(colorMode: ColorMode) {
        context.moneyTrackDataStore.edit { it[Keys.COLOR_MODE] = colorMode.value }
    }

    suspend fun setFontSize(fontSizeId: FontSizeId) {
        context.moneyTrackDataStore.edit { it[Keys.FONT_SIZE] = fontSizeId.value }
    }

    suspend fun setFontWeight(fontWeightId: FontWeightId) {
        context.moneyTrackDataStore.edit { it[Keys.FONT_WEIGHT] = fontWeightId.value }
    }

    suspend fun setCurrencyId(currencyId: CurrencyId) {
        context.moneyTrackDataStore.edit { it[Keys.CURRENCY_ID] = currencyId.value }
    }

    suspend fun setLanguageId(languageId: LanguageId) {
        context.moneyTrackDataStore.edit { it[Keys.LANGUAGE_ID] = languageId.value }
    }

    suspend fun setLocalPersonalAvatar(avatar: String) {
        context.moneyTrackDataStore.edit { it[Keys.LOCAL_PERSONAL_AVATAR] = avatar }
    }

    suspend fun setLocalFamilyAvatar(avatar: String) {
        context.moneyTrackDataStore.edit { it[Keys.LOCAL_FAMILY_AVATAR] = avatar }
    }

    suspend fun resetAppearanceDefaults() {
        context.moneyTrackDataStore.edit { prefs ->
            prefs[Keys.THEME_ID] = ThemeId.EMERALD.value
            prefs[Keys.COLOR_MODE] = ColorMode.DARK.value
            prefs[Keys.FONT_SIZE] = FontSizeId.MEDIUM.value
            prefs[Keys.FONT_WEIGHT] = FontWeightId.REGULAR.value
        }
    }
}
