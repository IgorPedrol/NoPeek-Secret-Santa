package br.com.amigosecreto.api.service

import br.com.amigosecreto.api.exception.ValidacaoException
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import org.springframework.stereotype.Component

/**
 * Normaliza números de telefone de qualquer país para o padrão internacional E.164
 * (somente dígitos, ex: 5511999999999, 14155552671, 351912345678) usando Google libphonenumber.
 */
@Component
class TelefoneNormalizador {

    private val phoneUtil: PhoneNumberUtil = PhoneNumberUtil.getInstance()

    companion object {
        const val REGIAO_PADRAO = "BR"
    }

    fun normalizar(telefoneBruto: String, codigoPais: String? = null): String {
        val regiao = resolverRegiao(codigoPais)
        val entrada = telefoneBruto.trim()

        val parsed = tentarParseValido(entrada, regiao)
            ?: throw ValidacaoException(
                "Número de telefone inválido para a região $regiao. Inclua o código do país (ex: +55, +1, +351) se for internacional."
            )

        return phoneUtil.format(parsed, PhoneNumberUtil.PhoneNumberFormat.E164)
            .removePrefix("+")
    }

    /**
     * Tenta validar o número diretamente e, para celulares brasileiros no formato legado
     * de 8 dígitos usado pelo WhatsApp (ex.: +55 15 98267030 ou 15 9826-7030),
     * insere automaticamente o 9º dígito após o DDD antes de revalidar.
     */
    private fun tentarParseValido(entrada: String, regiao: String): com.google.i18n.phonenumbers.Phonenumber.PhoneNumber? {
        parseSeValido(entrada, regiao)?.let { return it }

        val digitos = entrada.filter { it.isDigit() }
        val candidatoBr = tentarInserirNonoDigitoBr(digitos, regiao, entrada.startsWith("+"))
        if (candidatoBr != null) {
            parseSeValido(candidatoBr, "BR")?.let { return it }
        }
        return null
    }

    private fun parseSeValido(texto: String, regiao: String): com.google.i18n.phonenumbers.Phonenumber.PhoneNumber? {
        return try {
            val parsed = phoneUtil.parse(texto, regiao)
            if (phoneUtil.isPossibleNumber(parsed) && phoneUtil.isValidNumber(parsed)) parsed else null
        } catch (_: NumberParseException) {
            null
        }
    }

    private fun tentarInserirNonoDigitoBr(digitos: String, regiao: String, temMais: Boolean): String? {
        // Caso 1: +55 DDD + 8 dígitos de celular (ex: +55 15 98267030 -> +5515998267030)
        if (digitos.length == 12 && digitos.startsWith("55") && digitos[4] in '6'..'9') {
            return "+55${digitos.substring(2, 4)}9${digitos.substring(4)}"
        }
        // Caso 2: DDD + 8 dígitos de celular local no BR (ex: 15 98267030 -> +5515998267030)
        if (regiao == "BR" && !temMais && digitos.length == 10 && digitos[2] in '6'..'9') {
            return "+55${digitos.substring(0, 2)}9${digitos.substring(2)}"
        }
        // Caso 3: 0 + DDD + 8 dígitos (prefixo 0 de longa distância na agenda)
        if (regiao == "BR" && !temMais && digitos.length == 11 && digitos.startsWith("0") && digitos[3] in '6'..'9') {
            return "+55${digitos.substring(1, 3)}9${digitos.substring(3)}"
        }
        return null
    }

    fun mascarar(telefoneE164: String): String {
        if (telefoneE164.length <= 4) return "****"
        return "****${telefoneE164.takeLast(4)}"
    }

    private fun resolverRegiao(codigoPais: String?): String {
        val limpo = codigoPais?.trim()?.uppercase()
        return if (!limpo.isNullOrBlank() && limpo.length == 2 && phoneUtil.supportedRegions.contains(limpo)) {
            limpo
        } else {
            REGIAO_PADRAO
        }
    }
}
