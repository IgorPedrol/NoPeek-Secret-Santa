package br.com.amigosecreto.app.domain.util

import java.util.Locale

/**
 * Mensagens internas (validação, rede e etiquetas de telefone) localizadas automaticamente
 * em PT, ES, FR e EN (fallback global), sem depender de Context (compatível com testes JUnit puros).
 */
object LocalizedMessages {

    private fun lang(): String = Locale.getDefault().language.lowercase()

    fun contactsReadError(): String = when (lang()) {
        "pt" -> "Não foi possível ler os contatos da agenda."
        "es" -> "No se pudieron leer los contactos de la agenda."
        "fr" -> "Impossible de lire les contacts du téléphone."
        else -> "Could not read phone contacts."
    }

    fun emptyNameError(): String = when (lang()) {
        "pt" -> "O nome do participante não pode ficar vazio."
        "es" -> "El nombre del participante no puede estar vacío."
        "fr" -> "Le nom du participant ne peut pas être vide."
        else -> "Participant name cannot be empty."
    }

    fun enterNameError(): String = when (lang()) {
        "pt" -> "Informe o nome do participante."
        "es" -> "Ingresa el nombre del participante."
        "fr" -> "Saisis le nom du participant."
        else -> "Please enter the participant's name."
    }

    fun duplicatedNoPhoneError(name: String): String = when (lang()) {
        "pt" -> "Já existe um participante sem número com esse nome. Diferencie (ex: $name S.)."
        "es" -> "Ya existe un participante sin número con ese nombre. Diferéncialo (ej.: $name S.)."
        "fr" -> "Un participant sans numéro porte déjà ce nom. Ajoute une initiale (ex. : $name S.)."
        else -> "A participant without a phone number already has this name (e.g., try $name S.)."
    }

    fun invalidPhoneError(region: String): String = when (lang()) {
        "pt" -> "Telefone inválido para $region. Informe o DDD/código do país (ex: +55, +1) ou deixe vazio."
        "es" -> "Teléfono inválido para $region. Ingresa el código de área/país (ej.: +54, +1) o déjalo vacío."
        "fr" -> "Numéro invalide pour $region. Ajoute l'indicatif pays (ex. : +33, +1) ou laisse vide."
        else -> "Invalid phone for $region. Include the area/country code (e.g. +1, +44) or leave blank."
    }

    fun duplicatedPhoneError(): String = when (lang()) {
        "pt" -> "Este telefone já foi adicionado ao sorteio."
        "es" -> "Este teléfono ya fue agregado al sorteo."
        "fr" -> "Ce numéro est déjà dans le tirage."
        else -> "This phone number is already in the draw."
    }

    fun prepareDrawGenericError(): String = when (lang()) {
        "pt" -> "Erro ao preparar o sorteio."
        "es" -> "Error al preparar el sorteo."
        "fr" -> "Erreur lors de la préparation du tirage."
        else -> "Failed to prepare the draw."
    }

    fun prepareDrawHttpError(code: Int): String = when (lang()) {
        "pt" -> "Não foi possível preparar o sorteio (HTTP $code)."
        "es" -> "No se pudo preparar el sorteo (HTTP $code)."
        "fr" -> "Impossible de préparer le tirage (HTTP $code)."
        else -> "Could not prepare the draw (HTTP $code)."
    }

    fun networkConnectionError(): String = when (lang()) {
        "pt" -> "Não foi possível conectar ao servidor. Verifique sua internet e tente novamente."
        "es" -> "No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo."
        "fr" -> "Impossible de joindre le serveur. Vérifie ta connexion et réessaie."
        else -> "Could not reach the server. Check your internet connection and try again."
    }

    fun unexpectedDrawError(): String = when (lang()) {
        "pt" -> "Erro inesperado ao preparar o sorteio."
        "es" -> "Error inesperado al preparar el sorteo."
        "fr" -> "Erreur inattendue lors de la préparation du tirage."
        else -> "Unexpected error while preparing the draw."
    }

    fun missingAreaCode(): String = when (lang()) {
        "pt" -> "sem DDD"
        "es" -> "sin código de área"
        "fr" -> "sans indicatif"
        else -> "no area code"
    }

    fun differentCountryLabel(countryCode: Int, regionCode: String): String = when (lang()) {
        "pt" -> "outro país (+$countryCode $regionCode)"
        "es" -> "otro país (+$countryCode $regionCode)"
        "fr" -> "autre pays (+$countryCode $regionCode)"
        else -> "other country (+$countryCode $regionCode)"
    }

    fun outsideRegionFormatLabel(defaultRegion: String): String = when (lang()) {
        "pt" -> "fora do padrão $defaultRegion"
        "es" -> "fuera del formato $defaultRegion"
        "fr" -> "hors format $defaultRegion"
        else -> "non-$defaultRegion format"
    }
}
