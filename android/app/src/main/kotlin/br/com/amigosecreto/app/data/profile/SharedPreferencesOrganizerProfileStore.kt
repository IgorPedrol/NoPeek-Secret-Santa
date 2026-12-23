package br.com.amigosecreto.app.data.profile

import android.content.Context
import br.com.amigosecreto.app.domain.model.OrganizerProfile
import br.com.amigosecreto.app.domain.repository.OrganizerProfileStore

class SharedPreferencesOrganizerProfileStore(
    context: Context
) : OrganizerProfileStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getSavedProfile(): OrganizerProfile? {
        val name = prefs.getString(KEY_SELF_NAME, null)?.trim().orEmpty()
        if (name.isBlank()) return null
        val phone = prefs.getString(KEY_SELF_PHONE, null)?.trim()?.takeIf { it.isNotBlank() }
        return OrganizerProfile(
            name = name,
            phone = phone,
            isPhoneValid = true
        )
    }

    override fun saveProfile(profile: OrganizerProfile) {
        val cleanName = profile.name.trim()
        if (cleanName.isBlank()) return
        val cleanPhone = profile.phone?.trim()?.takeIf { it.isNotBlank() }
        prefs.edit()
            .putString(KEY_SELF_NAME, cleanName)
            .apply {
                if (cleanPhone != null) putString(KEY_SELF_PHONE, cleanPhone)
                else remove(KEY_SELF_PHONE)
            }
            .apply()
    }

    override fun clearProfile() {
        prefs.edit()
            .remove(KEY_SELF_NAME)
            .remove(KEY_SELF_PHONE)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "nopeek_prefs"
        const val KEY_SELF_NAME = "self_organizer_name"
        const val KEY_SELF_PHONE = "self_organizer_phone"
    }
}
