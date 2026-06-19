package com.mghyf.traveljournal.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TravelApiService {
    @GET("posts")
    suspend fun getPosts(@Query("userId") userId: Int): List<PostResponse>

    @POST("posts")
    suspend fun createPost(@Body body: Map<String, String>): Response<PostResponse>

    @DELETE("posts/{id}")
    suspend fun deletePost(@Path("id") id: Int): Response<Unit>
}
