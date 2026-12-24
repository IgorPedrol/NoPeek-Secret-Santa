package br.com.amigosecreto.api.service

import br.com.amigosecreto.api.config.AmigoSecretoProperties
import br.com.amigosecreto.api.model.ConvitePreparado
import br.com.amigosecreto.api.model.EstiloMeia
import br.com.amigosecreto.api.model.Participante
import br.com.amigosecreto.api.model.PayloadRevelacao
import br.com.amigosecreto.api.model.SorteioPreparado
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.security.SecureRandom
import java.time.Clock
import java.time.temporal.ChronoUnit

/**
 * Orquestra o fluxo completo de sorteio 100% stateless:
 * gera os convites criptografados Base62 v3 em RAM e descarta todos os dados
 * imediatamente após devolver a Fila Relâmpago ao app Android.
 */
@Service
class NotificacaoService(
    private val sorteioService: SorteioService,
    private val criptografiaService: CriptografiaService,
    private val telefoneNormalizador: TelefoneNormalizador,
    private val properties: AmigoSecretoProperties,
    private val clock: Clock,
    private val secureRandom: SecureRandom,
    private val shortLinkClient: ShortLinkClient = ShortLinkClient { _, _ -> null }
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun prepararSorteio(
        nomeEvento: String,
        valorSugerido: String?,
        participantesEntrada: List<Pair<String, String?>>,
        codigoPais: String? = null,
        exclusoesMutuas: List<Pair<Int, Int>> = emptyList(),
        idioma: String? = null
    ): SorteioPreparado {
        val convites = gerarConvites(nomeEvento, valorSugerido, participantesEntrada, codigoPais, exclusoesMutuas, idioma)
        logger.info("Sorteio preparado em memória para {} participante(s).", convites.size)
        return SorteioPreparado(
            nomeEvento = nomeEvento.trim(),
            convites = convites
        )
    }

    private fun gerarConvites(
        nomeEvento: String,
        valorSugerido: String?,
        participantesEntrada: List<Pair<String, String?>>,
        codigoPais: String?,
        exclusoesMutuas: List<Pair<Int, Int>>,
        idioma: String?
    ): List<ConvitePreparado> {
        val participantes = participantesEntrada.map { (nome, telefoneBruto) ->
            val telefoneNormalizado = telefoneBruto
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.let { telefoneNormalizador.normalizar(it, codigoPais) }

            Participante(
                nome = nome.trim(),
                telefoneE164 = telefoneNormalizado
            )
        }

        val pares = sorteioService.sortear(participantes, exclusoesMutuas)
        val expiraEm = clock.instant()
            .plus(properties.reveal.expirationDays, ChronoUnit.DAYS)
            .epochSecond

        val baseUrl = normalizarBaseUrl(properties.reveal.baseUrl)
        val eventoLimpo = nomeEvento.trim()
        val valorLimpo = valorSugerido?.trim()?.takeIf { it.isNotBlank() }
        val estilos = EstiloMeia.entries
        val ttlSegundos = properties.reveal.expirationDays * 86_400L

        val tokensGerados = pares.map { par ->
            val payload = PayloadRevelacao(
                participante = par.doador.nome,
                amigoSecreto = par.sorteado.nome,
                nomeEvento = eventoLimpo,
                valorSugerido = valorLimpo,
                expiraEmEpochSeconds = expiraEm
            )
            val estiloMeia = estilos[secureRandom.nextInt(estilos.size)]
            criptografiaService.criptografar(payload, estiloMeia)
        }

        val linksCurtos = shortLinkClient.encurtarLote(tokensGerados, ttlSegundos)

        return pares.mapIndexed { index, par ->
            val token = tokensGerados[index]
            val linkRevelacao = linksCurtos?.getOrNull(index) ?: "$baseUrl/$token"
            val mensagem = montarMensagem(
                nomeParticipante = par.doador.nome,
                nomeEvento = eventoLimpo,
                valorSugerido = valorLimpo,
                linkRevelacao = linkRevelacao,
                idioma = idioma
            )

            ConvitePreparado(
                nomeParticipante = par.doador.nome,
                telefoneE164 = par.doador.telefoneE164,
                telefoneMascarado = par.doador.telefoneE164?.let { telefoneNormalizador.mascarar(it) },
                linkRevelacao = linkRevelacao,
                mensagemWhatsApp = mensagem
            )
        }
    }

    private fun montarMensagem(
        nomeParticipante: String,
        nomeEvento: String,
        valorSugerido: String?,
        linkRevelacao: String,
        idioma: String?
    ): String {
        val lang = idioma?.trim()?.lowercase()?.substringBefore('-')?.substringBefore('_') ?: "pt"
        return when (lang) {
            "es" -> buildString {
                appendLine("🎄 ¡Hola, $nomeParticipante!")
                appendLine()
                appendLine("¡Se realizó el sorteo de *$nomeEvento* en *NoPeek - Secret Santa*! 🎁")
                if (!valorSugerido.isNullOrBlank()) {
                    appendLine("💰 Presupuesto sugerido: $valorSugerido")
                }
                appendLine()
                appendLine("Toca el enlace de abajo para descubrir quién te tocó (mira alrededor antes de abrir 👀):")
                appendLine()
                append(linkRevelacao)
            }

            "fr" -> buildString {
                appendLine("🎄 Salut, $nomeParticipante !")
                appendLine()
                appendLine("Le tirage de *$nomeEvento* est prêt sur *NoPeek - Secret Santa* ! 🎁")
                if (!valorSugerido.isNullOrBlank()) {
                    appendLine("💰 Budget suggéré : $valorSugerido")
                }
                appendLine()
                appendLine("Appuie sur le lien ci-dessous pour découvrir qui tu as tiré (vérifie que personne ne regarde 👀) :")
                appendLine()
                append(linkRevelacao)
            }

            "en" -> buildString {
                appendLine("🎄 Hi, $nomeParticipante!")
                appendLine()
                appendLine("The *$nomeEvento* draw is ready on *NoPeek - Secret Santa*! 🎁")
                if (!valorSugerido.isNullOrBlank()) {
                    appendLine("💰 Suggested budget: $valorSugerido")
                }
                appendLine()
                appendLine("Tap the link below to reveal your Secret Santa match (make sure no one is peeking 👀):")
                appendLine()
                append(linkRevelacao)
            }

            else -> buildString {
                appendLine("🎄 Olá, $nomeParticipante!")
                appendLine()
                appendLine("O sorteio do *$nomeEvento* foi realizado no *NoPeek - Secret Santa*! 🎁")
                if (!valorSugerido.isNullOrBlank()) {
                    appendLine("💰 Valor sugerido: $valorSugerido")
                }
                appendLine()
                appendLine("Toque no link abaixo para descobrir quem você tirou (olhe ao redor antes de abrir 👀):")
                appendLine()
                append(linkRevelacao)
            }
        }
    }

    private fun normalizarBaseUrl(urlBruta: String): String {
        val limpa = urlBruta.trim().trimEnd('/')
        if (limpa.startsWith("https://", ignoreCase = true) || limpa.startsWith("http://", ignoreCase = true)) {
            return limpa
        }
        val ehLocal = limpa.startsWith("localhost", ignoreCase = true) ||
            limpa.startsWith("127.0.0.1") ||
            limpa.startsWith("192.168.") ||
            limpa.startsWith("10.")
        val protocolo = if (ehLocal) "http://" else "https://"
        return protocolo + limpa
    }
}
