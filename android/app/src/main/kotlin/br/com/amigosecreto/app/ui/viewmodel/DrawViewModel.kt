package br.com.amigosecreto.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.amigosecreto.app.domain.model.ContactItem
import br.com.amigosecreto.app.domain.model.MutualExclusion
import br.com.amigosecreto.app.domain.model.OrganizerProfile
import br.com.amigosecreto.app.domain.model.Participant
import br.com.amigosecreto.app.domain.repository.ContactsRepository
import br.com.amigosecreto.app.domain.repository.DrawRepository
import br.com.amigosecreto.app.domain.repository.OrganizerProfileStore
import br.com.amigosecreto.app.domain.util.LocalizedMessages
import br.com.amigosecreto.app.domain.util.PhoneCheckResult
import br.com.amigosecreto.app.domain.util.PhoneKeyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DrawViewModel(
    private val contactsRepository: ContactsRepository,
    private val drawRepository: DrawRepository,
    private val organizerProfileStore: OrganizerProfileStore? = null,
    initialCountryCode: String = PhoneKeyUtils.defaultRegionCode()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DrawUiState(
            deviceCountryCode = initialCountryCode,
            savedOrganizerProfile = organizerProfileStore?.getSavedProfile()
        )
    )
    val uiState: StateFlow<DrawUiState> = _uiState.asStateFlow()

    companion object {
        fun provideFactory(
            contactsRepository: ContactsRepository,
            drawRepository: DrawRepository,
            organizerProfileStore: OrganizerProfileStore? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DrawViewModel(contactsRepository, drawRepository, organizerProfileStore) as T
            }
        }
    }

    fun onEventNameChange(value: String) {
        _uiState.update { it.copy(eventName = value, errorMessage = null) }
    }

    fun onSuggestedBudgetChange(value: String) {
        val sanitized = sanitizeCurrencyInput(value)
        _uiState.update { it.copy(suggestedBudget = sanitized) }
    }

    private fun sanitizeCurrencyInput(raw: String): String {
        val filtered = buildString {
            var hasDecimalSeparator = false
            var decimalDigits = 0
            for (ch in raw) {
                when {
                    ch.isDigit() -> {
                        if (hasDecimalSeparator) {
                            if (decimalDigits < 2) {
                                append(ch)
                                decimalDigits++
                            }
                        } else {
                            append(ch)
                        }
                    }
                    (ch == ',' || ch == '.') && !hasDecimalSeparator && isNotEmpty() -> {
                        append(',')
                        hasDecimalSeparator = true
                    }
                }
            }
        }
        return filtered.take(10)
    }

    fun onSearchQueryChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun onContactsPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasContactsPermission = granted) }
        if (granted) {
            loadContacts()
        }
    }

    fun loadContacts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingContacts = true, errorMessage = null) }
            val ownerProfile = runCatching { contactsRepository.loadOwnerProfile() }.getOrNull()
            runCatching { contactsRepository.loadPhoneContacts() }
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            contacts = list,
                            deviceOwnerProfile = ownerProfile ?: it.deviceOwnerProfile,
                            isLoadingContacts = false,
                            hasContactsPermission = true
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            deviceOwnerProfile = ownerProfile ?: it.deviceOwnerProfile,
                            isLoadingContacts = false,
                            errorMessage = LocalizedMessages.contactsReadError()
                        )
                    }
                }
        }
    }

    fun toggleContact(contact: ContactItem) {
        _uiState.update { current ->
            val key = PhoneKeyUtils.comparisonKey(contact.normalizedDigits)
            val exists = key != null && current.selectedParticipants.any {
                PhoneKeyUtils.comparisonKey(it.phone) == key
            }

            val updated = if (exists) {
                current.selectedParticipants.filterNot {
                    PhoneKeyUtils.comparisonKey(it.phone) == key
                }
            } else {
                current.selectedParticipants + Participant(
                    name = contact.name,
                    phone = if (contact.normalizedDigits.isNotBlank()) "+${contact.normalizedDigits}" else contact.phoneDisplay
                )
            }

            current.copy(
                selectedParticipants = updated,
                exclusions = pruneExclusions(current.exclusions, updated),
                errorMessage = null
            )
        }
    }

    fun renameParticipant(participant: Participant, newName: String): Boolean {
        val trimmed = newName.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(errorMessage = LocalizedMessages.emptyNameError()) }
            return false
        }

        val oldId = participant.stableId
        val targetKey = PhoneKeyUtils.comparisonKey(participant.phone)

        _uiState.update { current ->
            val updatedParticipants = current.selectedParticipants.map { item ->
                val matches = if (targetKey != null) {
                    PhoneKeyUtils.comparisonKey(item.phone) == targetKey
                } else {
                    item.phone == null && item.name == participant.name
                }
                if (matches) item.copy(name = trimmed) else item
            }

            val newId = participant.copy(name = trimmed).stableId
            val updatedExclusions = if (oldId != newId) {
                current.exclusions.map { ex ->
                    val a = if (ex.firstId == oldId) newId else ex.firstId
                    val b = if (ex.secondId == oldId) newId else ex.secondId
                    MutualExclusion.of(a, b)
                }
            } else {
                current.exclusions
            }

            current.copy(
                selectedParticipants = updatedParticipants,
                exclusions = updatedExclusions,
                errorMessage = null
            )
        }
        return true
    }

    fun addManualParticipant(name: String, phone: String): Boolean {
        val trimmedName = name.trim()
        val trimmedPhone = phone.trim()

        if (trimmedName.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = LocalizedMessages.enterNameError())
            }
            return false
        }

        if (trimmedPhone.isBlank()) {
            val duplicatedName = _uiState.value.selectedParticipants.any {
                it.phone == null && it.name.equals(trimmedName, ignoreCase = true)
            }
            if (duplicatedName) {
                _uiState.update {
                    it.copy(errorMessage = LocalizedMessages.duplicatedNoPhoneError(trimmedName))
                }
                return false
            }

            _uiState.update { current ->
                current.copy(
                    selectedParticipants = current.selectedParticipants + Participant(
                        name = trimmedName,
                        phone = null
                    ),
                    errorMessage = null
                )
            }
            return true
        }

        val region = _uiState.value.deviceCountryCode
        val check = PhoneKeyUtils.analyzePhone(trimmedPhone, region)
        if (check is PhoneCheckResult.NeedsReview) {
            _uiState.update {
                it.copy(errorMessage = LocalizedMessages.invalidPhoneError(region))
            }
            return false
        }

        val normalizedE164 = when (check) {
            is PhoneCheckResult.ValidLocal -> check.e164
            is PhoneCheckResult.DifferentCountry -> check.e164
            PhoneCheckResult.NeedsReview -> trimmedPhone
        }

        val key = PhoneKeyUtils.comparisonKey(normalizedE164)
        val duplicated = key != null && _uiState.value.selectedParticipants.any {
            PhoneKeyUtils.comparisonKey(it.phone) == key
        }
        if (duplicated) {
            _uiState.update {
                it.copy(errorMessage = LocalizedMessages.duplicatedPhoneError())
            }
            return false
        }

        _uiState.update { current ->
            current.copy(
                selectedParticipants = current.selectedParticipants + Participant(
                    name = trimmedName,
                    phone = normalizedE164
                ),
                errorMessage = null
            )
        }
        return true
    }

    /**
     * Inclui o próprio organizador em 1 toque quando já existe um perfil salvo localmente
     * ou um perfil completo e válido em `ContactsContract.Profile.CONTENT_URI`.
     * Retorna `false` quando é necessário abrir o diálogo (pré-preenchido) para completar os dados.
     */
    fun includeSelfQuick(): Boolean {
        val current = _uiState.value
        val profile = current.effectiveOrganizerProfile ?: return false
        if (!current.canQuickIncludeSelf) return false

        if (current.isSelfAlreadySelected) {
            persistOrganizerProfile(profile)
            return true
        }

        val added = addManualParticipant(profile.name, profile.phone.orEmpty())
        if (added) {
            val inserted = _uiState.value.selectedParticipants.lastOrNull()
            if (inserted != null) {
                persistOrganizerProfile(
                    OrganizerProfile(
                        name = inserted.name,
                        phone = inserted.phone,
                        isPhoneValid = true
                    )
                )
            }
        }
        return added
    }

    /**
     * Inclui o organizador via diálogo e grava nome/telefone apenas localmente no aparelho
     * para que os próximos sorteios tenham inclusão instantânea em 1 toque.
     */
    fun includeSelfManually(name: String, phone: String): Boolean {
        val added = addManualParticipant(name, phone)
        if (added) {
            val inserted = _uiState.value.selectedParticipants.lastOrNull()
            if (inserted != null) {
                persistOrganizerProfile(
                    OrganizerProfile(
                        name = inserted.name,
                        phone = inserted.phone,
                        isPhoneValid = true
                    )
                )
            }
        }
        return added
    }

    private fun persistOrganizerProfile(profile: OrganizerProfile) {
        val normalized = profile.copy(
            name = profile.name.trim(),
            phone = profile.phone?.trim()?.takeIf { it.isNotBlank() },
            isPhoneValid = true
        )
        organizerProfileStore?.saveProfile(normalized)
        _uiState.update { it.copy(savedOrganizerProfile = normalized) }
    }

    fun removeParticipant(participant: Participant) {
        _uiState.update { current ->
            val updated = current.selectedParticipants - participant
            current.copy(
                selectedParticipants = updated,
                exclusions = pruneExclusions(current.exclusions, updated),
                errorMessage = null
            )
        }
    }

    fun goToExclusionsStep() {
        if (!_uiState.value.canProceedToExclusions) return
        _uiState.update { it.copy(currentStep = DrawStep.EXCLUSIONS, errorMessage = null) }
    }

    fun backToSetupStep() {
        _uiState.update { it.copy(currentStep = DrawStep.SETUP, errorMessage = null) }
    }

    fun addMutualExclusion(firstId: String, secondId: String) {
        if (firstId == secondId) return
        val pair = MutualExclusion.of(firstId, secondId)
        _uiState.update { current ->
            if (current.exclusions.contains(pair)) {
                current
            } else {
                current.copy(exclusions = current.exclusions + pair, errorMessage = null)
            }
        }
    }

    fun removeMutualExclusion(pair: MutualExclusion) {
        _uiState.update { current ->
            current.copy(exclusions = current.exclusions - pair, errorMessage = null)
        }
    }

    fun dispatchDraw() {
        val current = _uiState.value
        if (!current.canDispatch) return

        val indexById = current.selectedParticipants
            .mapIndexed { index, participant -> participant.stableId to index }
            .toMap()

        val exclusionIndices = current.exclusions.mapNotNull { pair ->
            val a = indexById[pair.firstId]
            val b = indexById[pair.secondId]
            if (a != null && b != null && a != b) a to b else null
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDispatching = true, errorMessage = null) }

            val formattedBudget = current.suggestedBudget
                .trim()
                .trimEnd(',')
                .takeIf { it.isNotBlank() }
                ?.let { "${current.currencySymbol} $it" }

            val result = drawRepository.prepareDraw(
                apiBaseUrl = current.apiBaseUrl,
                eventName = current.eventName,
                suggestedBudget = formattedBudget,
                countryCode = current.deviceCountryCode,
                participants = current.selectedParticipants,
                exclusions = exclusionIndices
            )

            result
                .onSuccess { prepared ->
                    _uiState.update {
                        it.copy(
                            currentStep = DrawStep.DELIVERY_QUEUE,
                            isDispatching = false,
                            preparedDraw = prepared,
                            selectedParticipants = emptyList(),
                            exclusions = emptyList(),
                            pendingAutoMarkInviteId = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDispatching = false,
                            errorMessage = error.message ?: LocalizedMessages.prepareDrawGenericError()
                        )
                    }
                }
        }
    }

    fun onOpenWhatsAppForInvite(inviteId: String) {
        _uiState.update { it.copy(pendingAutoMarkInviteId = inviteId) }
    }

    fun onResumeFromWhatsApp() {
        val pendingId = _uiState.value.pendingAutoMarkInviteId ?: return
        _uiState.update { current ->
            val draw = current.preparedDraw ?: return@update current.copy(pendingAutoMarkInviteId = null)
            current.copy(
                preparedDraw = draw.copy(
                    invites = draw.invites.map { invite ->
                        if (invite.id == pendingId) invite.copy(isSent = true) else invite
                    }
                ),
                pendingAutoMarkInviteId = null
            )
        }
    }

    fun toggleInviteSent(inviteId: String) {
        _uiState.update { current ->
            val draw = current.preparedDraw ?: return@update current
            current.copy(
                preparedDraw = draw.copy(
                    invites = draw.invites.map { invite ->
                        if (invite.id == inviteId) invite.copy(isSent = !invite.isSent) else invite
                    }
                )
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun startNewDraw() {
        _uiState.update { current ->
            current.copy(
                currentStep = DrawStep.SETUP,
                preparedDraw = null,
                pendingAutoMarkInviteId = null,
                selectedParticipants = emptyList(),
                exclusions = emptyList(),
                searchQuery = "",
                errorMessage = null
            )
        }
    }

    private fun pruneExclusions(
        exclusions: List<MutualExclusion>,
        participants: List<Participant>
    ): List<MutualExclusion> {
        val validIds = participants.map { it.stableId }.toSet()
        return exclusions.filter { it.firstId in validIds && it.secondId in validIds }
    }
}
