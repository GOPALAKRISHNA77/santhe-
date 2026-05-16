package com.santheconnect.santheconnect.data.model

data class SantheMarket(
    val id: String = "",
    val name: String = "",
    val village: String = "",
    val district: String = "",
    val dayOfWeek: Int = 1,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val description: String = "",
    val specialItems: List<String> = emptyList(),
    val timings: String = "6:00 AM - 1:00 PM",
    val imageUrl: String = ""
) {
    fun getDayName(): String = when (dayOfWeek) {
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        7 -> "Sunday"
        else -> "Unknown"
    }
}