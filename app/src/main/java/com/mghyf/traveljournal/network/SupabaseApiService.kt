package com.mghyf.traveljournal.network

import com.squareup.moshi.Json
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

data class IdTokenRequest(
    val provider: String = "google",
    @Json(name = "id_token") val idToken: String
)

data class SupabaseAuthUser(val id: String)

data class SupabaseAuthResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "refresh_token") val refreshToken: String,
    val user: SupabaseAuthUser
)

data class RemoteJournal(
    val id: String? = null,
    @Json(name = "user_id") val userId: String,
    val title: String,
    val note: String,
    val destination: String,
    @Json(name = "image_url") val imageUrl: String? = null
)

interface SupabaseApiService {
    @POST("auth/v1/token?grant_type=id_token")
    suspend fun signInWithGoogle(
        @Header("apikey") apiKey: String,
        @Body request: IdTokenRequest
    ): Response<SupabaseAuthResponse>

    @GET("rest/v1/journals")
    suspend fun getJournals(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "updated_at.desc"
    ): Response<List<RemoteJournal>>

    @POST("rest/v1/journals")
    suspend fun insertJournal(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body journal: RemoteJournal
    ): Response<List<RemoteJournal>>

    @PATCH("rest/v1/journals")
    suspend fun updateJournal(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") id: String,
        @Body journal: Map<String, String?>
    ): Response<Unit>

    @DELETE("rest/v1/journals")
    suspend fun deleteJournal(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") id: String
    ): Response<Unit>
}
