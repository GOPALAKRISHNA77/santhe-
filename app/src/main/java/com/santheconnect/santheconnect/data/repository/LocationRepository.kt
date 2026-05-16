package com.santheconnect.santheconnect.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.santheconnect.santheconnect.data.model.Location
import com.santheconnect.santheconnect.data.model.LocationCategory
import com.santheconnect.santheconnect.data.model.Review
import com.santheconnect.santheconnect.data.model.SantheMarket
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class LocationRepository {

    private val db = FirebaseFirestore.getInstance()

    // ── Locations ──────────────────────────────────────────────

    fun getLocations(): Flow<List<Location>> = callbackFlow {
        val ref = db.collection("locations")
        val listener = ref.addSnapshotListener {
                snapshot: QuerySnapshot?,
                error: com.google.firebase.firestore.FirebaseFirestoreException? ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents
                ?.mapNotNull { doc -> parseLocation(doc) }
                ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    private fun parseLocation(doc: DocumentSnapshot): Location? {
        return try {
            Location(
                id = doc.id,
                name = doc.getString("name") ?: "",
                category = try {
                    LocationCategory.valueOf(
                        doc.getString("category") ?: "FOOD"
                    )
                } catch (e: Exception) {
                    LocationCategory.FOOD
                },
                description = doc.getString("description") ?: "",
                latitude = doc.getDouble("latitude") ?: 0.0,
                longitude = doc.getDouble("longitude") ?: 0.0,
                imageUrl = doc.getString("imageUrl") ?: "",
                rating = (doc.getDouble("rating") ?: 0.0).toFloat(),
                reviewCount = (doc.getLong("reviewCount") ?: 0L).toInt(),
                address = doc.getString("address") ?: "",
                tags = @Suppress("UNCHECKED_CAST")
                (doc.get("tags") as? List<String>) ?: emptyList(),
                createdAt = doc.getLong("createdAt")
                    ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun addLocation(location: Location): Result<String> {
        return try {
            val data = hashMapOf(
                "name" to location.name,
                "category" to location.category.name,
                "description" to location.description,
                "latitude" to location.latitude,
                "longitude" to location.longitude,
                "imageUrl" to location.imageUrl,
                "rating" to location.rating.toDouble(),
                "reviewCount" to location.reviewCount.toLong(),
                "address" to location.address,
                "tags" to location.tags,
                "createdAt" to System.currentTimeMillis()
            )
            val ref = db.collection("locations").add(data).await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Santhe Markets ─────────────────────────────────────────

    fun getSantheMarkets(): Flow<List<SantheMarket>> = callbackFlow {
        val ref = db.collection("santhe_markets")
        val listener = ref.addSnapshotListener {
                snapshot: QuerySnapshot?,
                error: com.google.firebase.firestore.FirebaseFirestoreException? ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents
                ?.mapNotNull { doc -> parseSantheMarket(doc) }
                ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    private fun parseSantheMarket(doc: DocumentSnapshot): SantheMarket? {
        return try {
            SantheMarket(
                id = doc.id,
                name = doc.getString("name") ?: "",
                village = doc.getString("village") ?: "",
                district = doc.getString("district") ?: "",
                dayOfWeek = (doc.getLong("dayOfWeek") ?: 1L).toInt(),
                latitude = doc.getDouble("latitude") ?: 0.0,
                longitude = doc.getDouble("longitude") ?: 0.0,
                description = doc.getString("description") ?: "",
                specialItems = @Suppress("UNCHECKED_CAST")
                (doc.get("specialItems") as? List<String>) ?: emptyList(),
                timings = doc.getString("timings") ?: "",
                imageUrl = doc.getString("imageUrl") ?: ""
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun addSantheMarket(market: SantheMarket): Result<String> {
        return try {
            val data = hashMapOf(
                "name" to market.name,
                "village" to market.village,
                "district" to market.district,
                "dayOfWeek" to market.dayOfWeek.toLong(),
                "latitude" to market.latitude,
                "longitude" to market.longitude,
                "description" to market.description,
                "specialItems" to market.specialItems,
                "timings" to market.timings,
                "imageUrl" to market.imageUrl
            )
            val ref = db.collection("santhe_markets").add(data).await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Reviews ────────────────────────────────────────────────

    fun getReviews(locationId: String): Flow<List<Review>> = callbackFlow {
        val ref = db.collection("reviews")
            .whereEqualTo("locationId", locationId)
        val listener = ref.addSnapshotListener {
                snapshot: QuerySnapshot?,
                error: com.google.firebase.firestore.FirebaseFirestoreException? ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents
                ?.mapNotNull { doc -> parseReview(doc) }
                ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    private fun parseReview(doc: DocumentSnapshot): Review? {
        return try {
            Review(
                id = doc.id,
                locationId = doc.getString("locationId") ?: "",
                userName = doc.getString("userName") ?: "Anonymous",
                rating = (doc.getDouble("rating") ?: 0.0).toFloat(),
                comment = doc.getString("comment") ?: "",
                imageUrls = @Suppress("UNCHECKED_CAST")
                (doc.get("imageUrls") as? List<String>) ?: emptyList(),
                createdAt = doc.getLong("createdAt")
                    ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun addReview(review: Review): Result<String> {
        return try {
            val data = hashMapOf(
                "locationId" to review.locationId,
                "userName" to review.userName,
                "rating" to review.rating.toDouble(),
                "comment" to review.comment,
                "imageUrls" to review.imageUrls,
                "createdAt" to System.currentTimeMillis()
            )
            val ref = db.collection("reviews").add(data).await()
            updateLocationRating(review.locationId)
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun updateLocationRating(locationId: String) {
        try {
            val reviews = db.collection("reviews")
                .whereEqualTo("locationId", locationId)
                .get().await()
            val ratings = reviews.documents
                .mapNotNull { it.getDouble("rating") }
            if (ratings.isNotEmpty()) {
                val avg = ratings.average()
                db.collection("locations")
                    .document(locationId)
                    .update(
                        "rating", avg,
                        "reviewCount", ratings.size.toLong()
                    ).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ── Seed Data ──────────────────────────────────────────────

    suspend fun seedInitialData() {
        try {
            val existing = db.collection("locations").get().await()
            if (existing.isEmpty) {
                getSeedLocations().forEach {
                    db.collection("locations").add(it).await()
                }
            }
            val existingMarkets = db.collection("santhe_markets")
                .get().await()
            if (existingMarkets.isEmpty) {
                getSeedMarkets().forEach {
                    db.collection("santhe_markets").add(it).await()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getSeedLocations(): List<HashMap<String, Any>> = listOf(
        hashMapOf(
            "name" to "Thatte Idli Corner",
            "category" to "FOOD",
            "description" to "Famous for soft fluffy Thatte Idli",
            "latitude" to 13.0827, "longitude" to 77.5877,
            "imageUrl" to "", "rating" to 4.5,
            "reviewCount" to 128L,
            "address" to "Tumkur Road, Bangalore",
            "tags" to listOf("idli", "breakfast"),
            "createdAt" to System.currentTimeMillis()
        ),
        hashMapOf(
            "name" to "Channapatna Toys Workshop",
            "category" to "CRAFT",
            "description" to "Authentic Channapatna lacquerware toys",
            "latitude" to 12.6516, "longitude" to 77.2080,
            "imageUrl" to "", "rating" to 4.8,
            "reviewCount" to 95L,
            "address" to "Channapatna, Ramanagara",
            "tags" to listOf("craft", "toys"),
            "createdAt" to System.currentTimeMillis()
        ),
        hashMapOf(
            "name" to "Jolada Rotti Dhaba",
            "category" to "FOOD",
            "description" to "Authentic North Karnataka cuisine",
            "latitude" to 15.3647, "longitude" to 75.1240,
            "imageUrl" to "", "rating" to 4.6,
            "reviewCount" to 87L,
            "address" to "Hubli, Karnataka",
            "tags" to listOf("food", "rotti"),
            "createdAt" to System.currentTimeMillis()
        ),
        hashMapOf(
            "name" to "Mysore Silk Weavers",
            "category" to "CRAFT",
            "description" to "Traditional Mysore silk saree weaving",
            "latitude" to 12.2958, "longitude" to 76.6394,
            "imageUrl" to "", "rating" to 4.7,
            "reviewCount" to 210L,
            "address" to "Mysore, Karnataka",
            "tags" to listOf("silk", "craft"),
            "createdAt" to System.currentTimeMillis()
        ),
        hashMapOf(
            "name" to "Udupi Krishna Bhavan",
            "category" to "FOOD",
            "description" to "Authentic Udupi cuisine - Dosas and Idlis",
            "latitude" to 13.3409, "longitude" to 74.7421,
            "imageUrl" to "", "rating" to 4.9,
            "reviewCount" to 175L,
            "address" to "Udupi, Karnataka",
            "tags" to listOf("udupi", "dosa"),
            "createdAt" to System.currentTimeMillis()
        )
    )

    private fun getSeedMarkets(): List<HashMap<String, Any>> = listOf(
        hashMapOf(
            "name" to "Devanahalli Monday Market",
            "village" to "Devanahalli",
            "district" to "Bangalore Rural",
            "dayOfWeek" to 1L,
            "latitude" to 13.2453, "longitude" to 77.7170,
            "description" to "Largest weekly market in Bangalore Rural",
            "specialItems" to listOf("Vegetables", "Spices", "Flowers"),
            "timings" to "6:00 AM - 1:00 PM", "imageUrl" to ""
        ),
        hashMapOf(
            "name" to "Doddaballapur Tuesday Santhe",
            "village" to "Doddaballapur",
            "district" to "Bangalore Rural",
            "dayOfWeek" to 2L,
            "latitude" to 13.2958, "longitude" to 77.5371,
            "description" to "Famous for silk yarn and local produce",
            "specialItems" to listOf("Silk Yarn", "Cotton", "Grains"),
            "timings" to "7:00 AM - 2:00 PM", "imageUrl" to ""
        ),
        hashMapOf(
            "name" to "Channapatna Wednesday Market",
            "village" to "Channapatna",
            "district" to "Ramanagara",
            "dayOfWeek" to 3L,
            "latitude" to 12.6516, "longitude" to 77.2080,
            "description" to "Famous for wooden toys and handicrafts",
            "specialItems" to listOf("Wooden Toys", "Crafts", "Jaggery"),
            "timings" to "6:30 AM - 1:30 PM", "imageUrl" to ""
        ),
        hashMapOf(
            "name" to "Mysore Thursday Santhe",
            "village" to "Mysore", "district" to "Mysore",
            "dayOfWeek" to 4L,
            "latitude" to 12.3051, "longitude" to 76.6551,
            "description" to "Weekly market near Devaraja Market",
            "specialItems" to listOf("Sandalwood", "Silk", "Spices"),
            "timings" to "6:00 AM - 12:00 PM", "imageUrl" to ""
        ),
        hashMapOf(
            "name" to "Tumkur Friday Market",
            "village" to "Tumkur", "district" to "Tumkur",
            "dayOfWeek" to 5L,
            "latitude" to 13.3409, "longitude" to 77.1010,
            "description" to "Large agricultural market",
            "specialItems" to listOf("Coconut", "Areca Nut", "Vegetables"),
            "timings" to "5:30 AM - 1:00 PM", "imageUrl" to ""
        ),
        hashMapOf(
            "name" to "Mandya Saturday Santhe",
            "village" to "Mandya", "district" to "Mandya",
            "dayOfWeek" to 6L,
            "latitude" to 12.5218, "longitude" to 76.8951,
            "description" to "Sugar cane district weekly market",
            "specialItems" to listOf("Sugar Cane", "Jaggery", "Paddy"),
            "timings" to "6:00 AM - 1:00 PM", "imageUrl" to ""
        ),
        hashMapOf(
            "name" to "Hassan Sunday Market",
            "village" to "Hassan", "district" to "Hassan",
            "dayOfWeek" to 7L,
            "latitude" to 13.0033, "longitude" to 76.0998,
            "description" to "Famous Sunday market near Belur",
            "specialItems" to listOf("Coffee", "Cardamom", "Handicrafts"),
            "timings" to "7:00 AM - 2:00 PM", "imageUrl" to ""
        )
    )
}