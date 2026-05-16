package com.santheconnect.santheconnect.viewmodel

import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng
import com.santheconnect.santheconnect.data.model.Location
import com.santheconnect.santheconnect.data.model.LocationCategory
import com.santheconnect.santheconnect.data.model.SantheMarket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MapUiState(
    val locations: List<Location> = emptyList(),
    val santheMarkets: List<SantheMarket> = emptyList(),
    val selectedLocation: Location? = null,
    val selectedMarket: SantheMarket? = null,
    val selectedCategory: LocationCategory? = null,
    val isLoading: Boolean = false,
    val cameraPosition: LatLng = LatLng(14.5204, 75.7224)
)

class MapViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadSampleData()
    }

    private fun loadSampleData() {
        val locations = listOf(
            Location(
                id = "1", name = "Thatte Idli Corner",
                category = LocationCategory.FOOD,
                description = "Famous for soft fluffy Thatte Idli with spicy chutney",
                latitude = 13.0827, longitude = 77.5877,
                rating = 4.5f, address = "Tumkur Road, Bangalore"
            ),
            Location(
                id = "2", name = "Devanahalli Santhe",
                category = LocationCategory.MARKET,
                description = "Weekly market with fresh produce and local crafts",
                latitude = 13.2453, longitude = 77.7170,
                rating = 4.2f, address = "Devanahalli, Bangalore Rural"
            ),
            Location(
                id = "3", name = "Channapatna Toys Workshop",
                category = LocationCategory.CRAFT,
                description = "Authentic Channapatna lacquerware toys",
                latitude = 12.6516, longitude = 77.2080,
                rating = 4.8f, address = "Channapatna, Ramanagara"
            ),
            Location(
                id = "4", name = "Jolada Rotti Dhaba",
                category = LocationCategory.FOOD,
                description = "Authentic North Karnataka cuisine",
                latitude = 15.3647, longitude = 75.1240,
                rating = 4.6f, address = "Hubli, Karnataka"
            ),
            Location(
                id = "5", name = "Mysore Silk Weavers",
                category = LocationCategory.CRAFT,
                description = "Traditional Mysore silk saree weaving",
                latitude = 12.2958, longitude = 76.6394,
                rating = 4.7f, address = "Mysore, Karnataka"
            ),
            Location(
                id = "6", name = "Udupi Krishna Bhavan",
                category = LocationCategory.FOOD,
                description = "Authentic Udupi cuisine - Dosas and Idlis",
                latitude = 13.3409, longitude = 74.7421,
                rating = 4.9f, address = "Udupi, Karnataka"
            )
        )

        val markets = listOf(
            SantheMarket(
                id = "m1", name = "Devanahalli Monday Market",
                village = "Devanahalli", district = "Bangalore Rural",
                dayOfWeek = 1, latitude = 13.2453, longitude = 77.7170,
                description = "Largest weekly market in Bangalore Rural",
                specialItems = listOf("Vegetables", "Spices", "Flowers"),
                timings = "6:00 AM - 1:00 PM"
            ),
            SantheMarket(
                id = "m2", name = "Doddaballapur Tuesday Santhe",
                village = "Doddaballapur", district = "Bangalore Rural",
                dayOfWeek = 2, latitude = 13.2958, longitude = 77.5371,
                description = "Famous for silk yarn and local produce",
                specialItems = listOf("Silk Yarn", "Cotton", "Grains"),
                timings = "7:00 AM - 2:00 PM"
            ),
            SantheMarket(
                id = "m3", name = "Channapatna Wednesday Market",
                village = "Channapatna", district = "Ramanagara",
                dayOfWeek = 3, latitude = 12.6516, longitude = 77.2080,
                description = "Famous for wooden toys and local handicrafts",
                specialItems = listOf("Wooden Toys", "Crafts", "Jaggery"),
                timings = "6:30 AM - 1:30 PM"
            ),
            SantheMarket(
                id = "m4", name = "Mysore Thursday Santhe",
                village = "Mysore", district = "Mysore",
                dayOfWeek = 4, latitude = 12.3051, longitude = 76.6551,
                description = "Weekly market near Devaraja Market",
                specialItems = listOf("Sandalwood", "Silk", "Spices"),
                timings = "6:00 AM - 12:00 PM"
            ),
            SantheMarket(
                id = "m5", name = "Tumkur Friday Market",
                village = "Tumkur", district = "Tumkur",
                dayOfWeek = 5, latitude = 13.3409, longitude = 77.1010,
                description = "Large agricultural market",
                specialItems = listOf("Coconut", "Areca Nut", "Vegetables"),
                timings = "5:30 AM - 1:00 PM"
            ),
            SantheMarket(
                id = "m6", name = "Mandya Saturday Santhe",
                village = "Mandya", district = "Mandya",
                dayOfWeek = 6, latitude = 12.5218, longitude = 76.8951,
                description = "Sugar cane district weekly market",
                specialItems = listOf("Sugar Cane", "Jaggery", "Paddy"),
                timings = "6:00 AM - 1:00 PM"
            ),
            SantheMarket(
                id = "m7", name = "Hassan Sunday Market",
                village = "Hassan", district = "Hassan",
                dayOfWeek = 7, latitude = 13.0033, longitude = 76.0998,
                description = "Famous Sunday market near Belur",
                specialItems = listOf("Coffee", "Cardamom", "Handicrafts"),
                timings = "7:00 AM - 2:00 PM"
            )
        )

        _uiState.value = _uiState.value.copy(
            locations = locations,
            santheMarkets = markets
        )
    }

    fun selectLocation(location: Location?) {
        _uiState.value = _uiState.value.copy(
            selectedLocation = location,
            selectedMarket = null
        )
    }

    fun selectMarket(market: SantheMarket?) {
        _uiState.value = _uiState.value.copy(
            selectedMarket = market,
            selectedLocation = null
        )
    }

    fun filterByCategory(category: LocationCategory?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun getFilteredLocations(): List<Location> {
        val state = _uiState.value
        return if (state.selectedCategory == null) {
            state.locations
        } else {
            state.locations.filter { it.category == state.selectedCategory }
        }
    }
}