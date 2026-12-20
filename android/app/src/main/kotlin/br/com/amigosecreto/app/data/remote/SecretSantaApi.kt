package br.com.amigosecreto.app.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url

interface SecretSantaApi {

    @POST
    suspend fun prepareDraw(
        @Url fullUrl: String,
        @Body request: SorteioRequestDto
    ): Response<SorteioPreparadoResponseDto>

    @GET
    suspend fun healthCheck(
        @Url fullUrl: String
    ): Response<ResponseBody>
}
