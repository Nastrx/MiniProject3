package com.mghyf.traveljournal.network

data class PostResponse(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
