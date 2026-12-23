package br.com.amigosecreto.app.domain.repository

import br.com.amigosecreto.app.domain.model.OrganizerProfile

/**
 * Armazena apenas localmente no aparelho (SharedPreferences com allowBackup="false")
 * o nome e telefone opcional do próprio organizador para inclusão em 1 toque
 * nos próximos sorteios.
 */
interface OrganizerProfileStore {
    fun getSavedProfile(): OrganizerProfile?
    fun saveProfile(profile: OrganizerProfile)
    fun clearProfile()
}
