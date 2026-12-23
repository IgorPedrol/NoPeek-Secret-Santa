package br.com.amigosecreto.app.domain.repository

import br.com.amigosecreto.app.domain.model.ContactItem
import br.com.amigosecreto.app.domain.model.OrganizerProfile

interface ContactsRepository {
    suspend fun loadPhoneContacts(): List<ContactItem>
    suspend fun loadOwnerProfile(): OrganizerProfile? = null
}
