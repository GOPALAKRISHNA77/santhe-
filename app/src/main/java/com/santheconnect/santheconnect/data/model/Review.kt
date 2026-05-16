package com.santheconnect.santheconnect.data.model

data class Review(
    val id: String = "",
    val locationId: String = "",
    val userName: String = "Anonymous",
    val rating: Float = 0f,
    val comment: String = "",
    val imageUrls: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)