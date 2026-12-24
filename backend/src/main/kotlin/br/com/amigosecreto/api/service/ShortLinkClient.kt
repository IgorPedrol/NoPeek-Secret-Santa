package br.com.amigosecreto.api.service

import br.com.amigosecreto.api.config.AmigoSecretoProperties
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

fun interface ShortLinkClient {
    /**
     * Encurta em lote tokens já criptografados (AES-256-GCM) no Cloudflare KV com TTL automático.
     * Retorna a lista de URLs curtas na mesma ordem dos tokens, ou `null` quando desativado
     * ou indisponível (permitindo fallback transparente para o link stateless completo `/r/<token>`).
     */
    fun encurtarLote(tokens: List<String>, ttlSegundos: Long): List<String>?
}

@Component
class HttpShortLinkClient(
    private val properties: AmigoSecretoProperties,
    private val objectMapper: ObjectMapper
) : ShortLinkClient {

    private val logger = LoggerFactory.getLogger(javaClass)
    private val httpClient: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(4))
        .build()

    private data class ShortenBatchRequest(
        val tokens: List<String>,
        val ttlSeconds: Long
    )

    private data class ShortenBatchResponse(
        val codes: List<String> = emptyList()
    )

    override fun encurtarLote(tokens: List<String>, ttlSegundos: Long): List<String>? {
        val apiUrl = properties.shortener.apiUrl.trim()
        val apiKey = properties.shortener.apiKey.trim()
        if (apiUrl.isBlank() || apiKey.isBlank() || tokens.isEmpty()) {
            return null
        }

        val publicBaseUrl = resolverPublicBaseUrl()
        return try {
            val payloadJson = objectMapper.writeValueAsString(
                ShortenBatchRequest(tokens = tokens, ttlSeconds = ttlSegundos)
            )
            val request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("X-Shortener-Key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(payloadJson))
                .build()

            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() !in 200..299) {
                logger.warn("Encurtador KV retornou HTTP {}; usando link stateless completo.", response.statusCode())
                return null
            }

            val parsed = objectMapper.readValue(response.body(), ShortenBatchResponse::class.java)
            if (parsed.codes.size != tokens.size || parsed.codes.any { it.isBlank() }) {
                logger.warn("Resposta inesperada do encurtador KV; usando link stateless completo.")
                return null
            }

            parsed.codes.map { code -> "$publicBaseUrl/${code.trim()}" }
        } catch (ex: Exception) {
            logger.warn("Falha ao contatar encurtador KV ({}); usando link stateless completo.", ex.javaClass.simpleName)
            null
        }
    }

    private fun resolverPublicBaseUrl(): String {
        val explicit = properties.shortener.publicBaseUrl.trim().trimEnd('/')
        if (explicit.isNotBlank()) return explicit
        val revealBase = properties.reveal.baseUrl.trim().trimEnd('/')
        return revealBase.removeSuffix("/r")
    }
}
