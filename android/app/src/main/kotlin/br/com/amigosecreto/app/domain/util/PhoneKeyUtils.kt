package br.com.amigosecreto.app.domain.util

import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.Phonenumber
import java.util.Locale

sealed class PhoneCheckResult {
    data class ValidLocal(val e164: String) : PhoneCheckResult()
    data class DifferentCountry(val regionCode: String, val countryCode: Int, val e164: String) : PhoneCheckResult()
    data object NeedsReview : PhoneCheckResult()
}

/**
 * Utilitário internacional de telefones baseado no Google libphonenumber.
 * Suporta qualquer país/DDI e identifica contatos que precisam de conferência visual.
 */
object PhoneKeyUtils {

    private val NON_DIGITS = Regex("\\D")
    private val phoneUtil: PhoneNumberUtil by lazy { PhoneNumberUtil.getInstance() }

    fun defaultRegionCode(): String {
        val country = Locale.getDefault().country.uppercase()
        return if (country.length == 2 && phoneUtil.supportedRegions.contains(country)) {
            country
        } else {
            "BR"
        }
    }

    fun digitsOnly(rawPhone: String): String = rawPhone.replace(NON_DIGITS, "")

    fun comparisonKey(rawPhone: String?): String? {
        if (rawPhone.isNullOrBlank()) return null
        val digits = digitsOnly(rawPhone)
        if (digits.isEmpty()) return null
        return digits.takeLast(minOf(digits.length, 10))
    }

    fun analyzePhone(rawPhone: String, defaultRegion: String = defaultRegionCode()): PhoneCheckResult {
        val trimmed = rawPhone.trim()
        if (trimmed.isBlank()) return PhoneCheckResult.NeedsReview

        val parsed = parseValidOrBrazilWhatsAppLegacy(trimmed, defaultRegion)
            ?: return PhoneCheckResult.NeedsReview

        val e164 = phoneUtil.format(parsed, PhoneNumberUtil.PhoneNumberFormat.E164)
        val detectedRegion = phoneUtil.getRegionCodeForNumber(parsed) ?: defaultRegion

        return if (!detectedRegion.equals(defaultRegion, ignoreCase = true)) {
            PhoneCheckResult.DifferentCountry(
                regionCode = detectedRegion,
                countryCode = parsed.countryCode,
                e164 = e164
            )
        } else {
            PhoneCheckResult.ValidLocal(e164 = e164)
        }
    }

    /**
     * Valida o número via libphonenumber e trata automaticamente celulares brasileiros
     * salvos pelo WhatsApp no formato legado sem o 9º dígito (ex.: +55 15 98267030 -> +5515998267030).
     */
    private fun parseValidOrBrazilWhatsAppLegacy(
        trimmed: String,
        defaultRegion: String
    ): Phonenumber.PhoneNumber? {
        parseIfValid(trimmed, defaultRegion)?.let { return it }

        val digits = digitsOnly(trimmed)
        val hasPlus = trimmed.startsWith("+")
        val brCandidate = when {
            digits.length == 12 && digits.startsWith("55") && digits[4] in '6'..'9' ->
                "+55${digits.substring(2, 4)}9${digits.substring(4)}"
            defaultRegion == "BR" && !hasPlus && digits.length == 10 && digits[2] in '6'..'9' ->
                "+55${digits.substring(0, 2)}9${digits.substring(2)}"
            defaultRegion == "BR" && !hasPlus && digits.length == 11 && digits.startsWith("0") && digits[3] in '6'..'9' ->
                "+55${digits.substring(1, 3)}9${digits.substring(3)}"
            else -> null
        }

        if (brCandidate != null) {
            parseIfValid(brCandidate, "BR")?.let { return it }
        }
        return null
    }

    private fun parseIfValid(input: String, region: String): Phonenumber.PhoneNumber? {
        return try {
            val parsed = phoneUtil.parse(input, region)
            if (phoneUtil.isPossibleNumber(parsed) && phoneUtil.isValidNumber(parsed)) parsed else null
        } catch (_: Exception) {
            null
        }
    }
}
