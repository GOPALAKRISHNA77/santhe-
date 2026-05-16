package com.santheconnect.santheconnect.data.model

data class Location(
    val id: String = "",
    val name: String = "",
    val category: LocationCategory = LocationCategory.FOOD,
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUrl: String = "",
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val address: String = "",
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

enum class LocationCategory(val displayName: String, val emoji: String) {
    FOOD("Food", "🍽️"),
    MARKET("Market", "🛒"),
    CRAFT("Craft", "🎨"),
    EXPERIENCE("Experience", "🌟")
}