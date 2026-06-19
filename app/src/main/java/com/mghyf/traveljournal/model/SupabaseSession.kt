package com.mghyf.traveljournal.model

data class SupabaseSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String
)
