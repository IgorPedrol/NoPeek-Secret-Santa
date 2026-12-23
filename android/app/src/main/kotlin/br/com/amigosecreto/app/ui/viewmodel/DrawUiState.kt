package br.com.amigosecreto.app.ui.viewmodel

import br.com.amigosecreto.app.BuildConfig
import br.com.amigosecreto.app.domain.model.ContactItem
import br.com.amigosecreto.app.domain.model.MutualExclusion
import br.com.amigosecreto.app.domain.model.OrganizerProfile
import br.com.amigosecreto.app.domain.model.Participant
import br.com.amigosecreto.app.domain.model.PreparedDraw
import br.com.amigosecreto.app.domain.util.PhoneKeyUtils
import java.util.Currency
import java.util.Locale

enum class DrawStep {
    SETUP,
    EXCLUSIONS,
    DELIVERY_QUEUE
}

data class DrawUiState(
    val currentStep: DrawStep = DrawStep.SETUP,
    val apiBaseUrl: String = BuildConfig.DEFAULT_API_BASE_URL.trimEnd('/'),
    val deviceCountryCode: String = PhoneKeyUtils.defaultRegionCode(),
    val currencySymbol: String = defaultCurrencySymbol(),
    val eventName: String = defaultEventName(),
    val suggestedBudget: String = "",
    val searchQuery: String = "",
    val hasContactsPermission: Boolean = false,
    val isLoadingContacts: Boolean = false,
    val contacts: List<ContactItem> = emptyList(),
    val savedOrganizerProfile: OrganizerProfile? = null,
    val deviceOwnerProfile: OrganizerProfile? = null,
    val selectedParticipants: List<Participant> = emptyList(),
    val exclusions: List<MutualExclusion> = emptyList(),
    val isDispatching: Boolean = false,
    val errorMessage: String? = null,
    val preparedDraw: PreparedDraw? = null,
    val pendingAutoMarkInviteId: String? = null
) {
    val effectiveOrganizerProfile: OrganizerProfile?
        get() = savedOrganizerProfile ?: deviceOwnerProfile

    val canQuickIncludeSelf: Boolean
        get() = savedOrganizerProfile != null || (
            deviceOwnerProfile != null &&
                deviceOwnerProfile.name.isNotBlank() &&
                !deviceOwnerProfile.phone.isNullOrBlank() &&
                deviceOwnerProfile.isPhoneValid
            )

    val isSelfAlreadySelected: Boolean
        get() {
            val profile = effectiveOrganizerProfile ?: return false
            val profileKey = PhoneKeyUtils.comparisonKey(profile.phone)
            return selectedParticipants.any { participant ->
                if (profileKey != null) {
                    PhoneKeyUtils.comparisonKey(participant.phone) == profileKey
                } else {
                    participant.phone == null && participant.name.equals(profile.name, ignoreCase = true)
                }
            }
        }

    val filteredContacts: List<ContactItem>
        get() {
            val query = searchQuery.trim().lowercase()
            if (query.isEmpty()) return contacts
            return contacts.filter {
                it.name.lowercase().contains(query) ||
                    it.phoneDisplay.contains(query) ||
                    it.normalizedDigits.contains(query)
            }
        }

    val canProceedToExclusions: Boolean
        get() = eventName.isNotBlank() &&
            selectedParticipants.size >= MIN_PARTICIPANTS &&
            !isDispatching

    val canDispatch: Boolean
        get() = canProceedToExclusions

    /**
     * Infere em memória o DDD brasileiro mais frequente da agenda para pré-preencher
     * contatos salvos sem DDD (quando a região do aparelho for BR).
     */
    val mostCommonDdd: String?
        get() {
            if (deviceCountryCode != "BR") return null
            return contacts
                .mapNotNull { extractBrazilianDdd(it.normalizedDigits) }
                .groupingBy { it }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key
        }

    private fun extractBrazilianDdd(digits: String): String? {
        val candidate = when {
            digits.length in 10..11 -> digits.take(2)
            digits.length in 12..13 && digits.startsWith("55") -> digits.substring(2, 4)
            else -> return null
        }
        return candidate.takeIf { it.length == 2 && it[0] in '1'..'9' && it[1] in '1'..'9' }
    }

    companion object {
        const val MIN_PARTICIPANTS = 3

        fun defaultCurrencySymbol(locale: Locale = Locale.getDefault()): String {
            return runCatching { Currency.getInstance(locale).getSymbol(locale) }
                .getOrNull()
                ?.takeIf { it.isNotBlank() && it.length <= 4 }
                ?: "$"
        }

        fun defaultEventName(locale: Locale = Locale.getDefault()): String {
            return when (locale.language.lowercase()) {
                "pt" -> "Natal da Família"
                "es" -> "Amigo Invisible"
                "fr" -> "Père Noël Secret"
                else -> "Secret Santa"
            }
        }
    }
}
