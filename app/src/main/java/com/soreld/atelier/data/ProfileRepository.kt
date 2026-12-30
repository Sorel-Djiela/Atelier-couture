package com.soreld.atelier.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.soreld.atelier.domain.DEFAULT_MEASURES
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "workshop")

data class WorkshopProfile(
    val workshopName: String = "",
    val ownerName: String = "",
    val dialCode: String = "237",
    val phone: String = "",
    val logoPath: String? = null,
    val defaultMeasures: List<String> = DEFAULT_MEASURES,
    val onboarded: Boolean = false,
)

/** Valeurs uniques de l'atelier : DataStore suffit, pas besoin d'une table. */
@Singleton
class ProfileRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object Keys {
        val workshop = stringPreferencesKey("workshop_name")
        val owner = stringPreferencesKey("owner_name")
        val dialCode = stringPreferencesKey("dial_code")
        val phone = stringPreferencesKey("phone")
        val logo = stringPreferencesKey("logo_path")
        val measures = stringPreferencesKey("default_measures")
        val onboarded = booleanPreferencesKey("onboarded")
    }

    val profile = context.dataStore.data.map { prefs ->
        WorkshopProfile(
            workshopName = prefs[Keys.workshop].orEmpty(),
            ownerName = prefs[Keys.owner].orEmpty(),
            dialCode = prefs[Keys.dialCode] ?: "237",
            phone = prefs[Keys.phone].orEmpty(),
            logoPath = prefs[Keys.logo],
            defaultMeasures = prefs[Keys.measures]?.split('\n')?.filter { it.isNotBlank() }
                ?: DEFAULT_MEASURES,
            onboarded = prefs[Keys.onboarded] ?: false,
        )
    }

    suspend fun save(profile: WorkshopProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.workshop] = profile.workshopName.trim()
            prefs[Keys.owner] = profile.ownerName.trim()
            prefs[Keys.dialCode] = profile.dialCode
            prefs[Keys.phone] = profile.phone.trim()
            profile.logoPath?.let { prefs[Keys.logo] = it }
            prefs[Keys.measures] = profile.defaultMeasures.joinToString("\n")
            prefs[Keys.onboarded] = profile.onboarded
        }
    }
}
