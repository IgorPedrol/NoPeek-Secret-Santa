package br.com.amigosecreto.api.service

import br.com.amigosecreto.api.config.AmigoSecretoProperties
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper
import java.security.SecureRandom
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificacaoServiceTest {

    private val properties = AmigoSecretoProperties(
        reveal = AmigoSecretoProperties.RevealProperties(
            secretKey = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
            baseUrl = "https://nopeeksanta.app/r",
            expirationDays = 30
        )
    )
    private val clock = Clock.fixed(Instant.parse("2026-12-16T12:00:00Z"), ZoneOffset.UTC)
    private val objectMapper = JsonMapper.builder().findAndAddModules().build()
    private val criptografiaService = CriptografiaService(properties, objectMapper, clock, SecureRandom())
    private val sorteioService = SorteioService(properties, SecureRandom())
    private val telefoneNormalizador = TelefoneNormalizador()

    @Test
    fun `deve preparar convites criptografados Base62 v3 sem spoilers e suportando participante sem numero`() {
        val service = NotificacaoService(
            sorteioService = sorteioService,
            criptografiaService = criptografiaService,
            telefoneNormalizador = telefoneNormalizador,
            properties = properties,
            clock = clock,
            secureRandom = SecureRandom()
        )

        val preparado = service.prepararSorteio(
            nomeEvento = "Natal da Família",
            valorSugerido = "R$ 80",
            participantesEntrada = listOf(
                "Ana" to "(11) 99999-0001",
                "Bruno" to null,
                "Carla" to "(11) 99999-0003"
            )
        )

        assertEquals("Natal da Família", preparado.nomeEvento)
        assertEquals(3, preparado.convites.size)
        assertEquals(null, preparado.convites.first { it.nomeParticipante == "Bruno" }.telefoneE164)
        assertTrue(preparado.convites.all { it.linkRevelacao.startsWith("https://nopeeksanta.app/r/") })

        val sorteados = preparado.convites.map { convite ->
            val token = convite.linkRevelacao.substringAfterLast("/")
            assertTrue(token.matches(Regex("^3[0-5][0-9A-Za-z]+$")))
            val revelado = criptografiaService.descriptografar(token)
            assertEquals(convite.nomeParticipante, revelado.participante)
            assertFalse(convite.mensagemWhatsApp.contains(revelado.amigoSecreto))
            revelado.amigoSecreto
        }

        assertEquals(setOf("Ana", "Bruno", "Carla"), sorteados.toSet())
    }

    @Test
    fun `deve montar mensagem localizada nos 4 idiomas suportados`() {
        val service = NotificacaoService(
            sorteioService = sorteioService,
            criptografiaService = criptografiaService,
            telefoneNormalizador = telefoneNormalizador,
            properties = properties,
            clock = clock,
            secureRandom = SecureRandom()
        )

        val participantes = listOf("Ana" to null, "Bruno" to null, "Carla" to null)

        val en = service.prepararSorteio("Secret Santa", "$ 20", participantes, idioma = "en")
        assertTrue(en.convites.first().mensagemWhatsApp.contains("Suggested budget: $ 20"))

        val es = service.prepararSorteio("Amigo Invisible", "€ 20", participantes, idioma = "es")
        assertTrue(es.convites.first().mensagemWhatsApp.contains("Presupuesto sugerido: € 20"))

        val fr = service.prepararSorteio("Père Noël Secret", "20 €", participantes, idioma = "fr")
        assertTrue(fr.convites.first().mensagemWhatsApp.contains("Budget suggéré : 20 €"))
    }
}
