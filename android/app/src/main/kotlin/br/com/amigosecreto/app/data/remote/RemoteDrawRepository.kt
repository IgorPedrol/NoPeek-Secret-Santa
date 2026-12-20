package br.com.amigosecreto.app.data.remote

import br.com.amigosecreto.app.domain.model.Participant
import br.com.amigosecreto.app.domain.model.PreparedDraw
import br.com.amigosecreto.app.domain.model.PreparedInvite
import br.com.amigosecreto.app.domain.repository.DrawRepository
import br.com.amigosecreto.app.domain.util.LocalizedMessages
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale

class RemoteDrawRepository(
    private val api: SecretSantaApi,
    private val gson: Gson
) : DrawRepository {

    override suspend fun prepareDraw(
        apiBaseUrl: String,
        eventName: String,
        suggestedBudget: String?,
        countryCode: String,
        participants: List<Participant>,
        exclusions: List<Pair<Int, Int>>
    ): Result<PreparedDraw> = withContext(Dispatchers.IO) {
        val cleanBase = apiBaseUrl.trim().trimEnd('/')
        val endpoint = "$cleanBase/api/v1/sorteios/preparar"

        val request = SorteioRequestDto(
            nomeEvento = eventName.trim(),
            valorSugerido = suggestedBudget?.trim()?.takeIf { it.isNotBlank() },
            codigoPais = countryCode.trim().uppercase().takeIf { it.length == 2 },
            idioma = Locale.getDefault().language.takeIf { it.isNotBlank() },
            participantes = participants.map {
                ParticipanteRequestDto(
                    nome = it.name.trim(),
                    telefone = it.phone?.trim()?.takeIf { tel -> tel.isNotBlank() }
                )
            },
            exclusoes = exclusions.map { (a, b) ->
                ExclusaoRequestDto(participanteA = a, participanteB = b)
            }
        )

        try {
            val response = api.prepareDraw(endpoint, request)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(
                    PreparedDraw(
                        eventName = body.nomeEvento,
                        invites = body.convites.mapIndexed { index, item ->
                            PreparedInvite(
                                id = item.telefoneE164 ?: "manual-$index-${item.nomeParticipante}",
                                participantName = item.nomeParticipante,
                                phoneE164 = item.telefoneE164,
                                maskedPhone = item.telefoneMascarado,
                                revealLink = item.linkRevelacao,
                                whatsAppMessage = item.mensagemWhatsApp
                            )
                        }
                    )
                )
            } else {
                val message = parseErrorMessage(response.errorBody()?.string())
                    ?: LocalizedMessages.prepareDrawHttpError(response.code())
                Result.failure(IllegalStateException(message))
            }
        } catch (_: IOException) {
            Result.failure(
                IllegalStateException(LocalizedMessages.networkConnectionError())
            )
        } catch (ex: Exception) {
            Result.failure(
                IllegalStateException(ex.message ?: LocalizedMessages.unexpectedDrawError())
            )
        }
    }

    override suspend fun warmUpServer(apiBaseUrl: String) = withContext(Dispatchers.IO) {
        val cleanBase = apiBaseUrl.trim().trimEnd('/')
        if (cleanBase.isBlank()) return@withContext
        runCatching {
            api.healthCheck("$cleanBase/api/v1/health")
        }
        Unit
    }

    private fun parseErrorMessage(rawJson: String?): String? {
        if (rawJson.isNullOrBlank()) return null
        return try {
            val problem = gson.fromJson(rawJson, ProblemDetailDto::class.java)
            problem.erros?.firstOrNull() ?: problem.detail ?: problem.title
        } catch (_: Exception) {
            null
        }
    }
}
