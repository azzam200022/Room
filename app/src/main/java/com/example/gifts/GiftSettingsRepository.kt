package com.example.gifts

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.giftSettingsDataStore by preferencesDataStore(name = "sawtna_gift_settings")

data class GiftUserSettings(
    val muteSfx: Boolean = false,
    val reduceEffects: Boolean = false
)

class GiftSettingsRepository(private val context: Context) {

    private object Keys {
        val MUTE_SFX = booleanPreferencesKey("mute_gift_sfx")
        val REDUCE_EFFECTS = booleanPreferencesKey("reduce_gift_effects")
    }

    val settingsFlow: Flow<GiftUserSettings> = context.giftSettingsDataStore.data.map { prefs ->
        GiftUserSettings(
            muteSfx = prefs[Keys.MUTE_SFX] ?: false,
            reduceEffects = prefs[Keys.REDUCE_EFFECTS] ?: false
        )
    }

    suspend fun setMuteSfx(muted: Boolean) {
        context.giftSettingsDataStore.edit { prefs ->
            prefs[Keys.MUTE_SFX] = muted
        }
    }

    suspend fun setReduceEffects(reduced: Boolean) {
        context.giftSettingsDataStore.edit { prefs ->
            prefs[Keys.REDUCE_EFFECTS] = reduced
        }
    }
}
