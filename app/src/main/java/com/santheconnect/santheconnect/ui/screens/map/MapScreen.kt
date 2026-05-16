package com.santheconnect.santheconnect.ui.screens.map

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.santheconnect.santheconnect.data.model.Location
import com.santheconnect.santheconnect.data.model.LocationCategory
import com.santheconnect.santheconnect.data.model.SantheMarket
import com.santheconnect.santheconnect.viewmodel.MapViewModel

@Composable
fun MapScreen(
    navController: NavController,
    viewModel: MapViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showMarkets by remember { mutableStateOf(true) }
    var showLocations by remember { mutableStateOf(true) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(14.5204, 75.7224), 7f
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // ── Google Map ──────────────────────────────────────────
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false,
                mapToolbarEnabled = false
            ),
            properties = MapProperties(mapType = MapType.NORMAL)
        ) {
            // Location markers
            if (showLocations) {
                viewModel.getFilteredLocations().forEach { location ->
                    val hue = when (location.category) {
                        LocationCategory.FOOD       -> BitmapDescriptorFactory.HUE_ORANGE
                        LocationCategory.MARKET     -> BitmapDescriptorFactory.HUE_GREEN
                        LocationCategory.CRAFT      -> BitmapDescriptorFactory.HUE_VIOLET
                        LocationCategory.EXPERIENCE -> BitmapDescriptorFactory.HUE_CYAN
                    }
                    Marker(
                        state = MarkerState(
                            position = LatLng(location.latitude, location.longitude)
                        ),
                        title = location.name,
                        snippet = location.category.displayName,
                        icon = BitmapDescriptorFactory.defaultMarker(hue),
                        onClick = { viewModel.selectLocation(location); false }
                    )
                }
            }

            // Santhe market markers
            if (showMarkets) {
                uiState.santheMarkets.forEach { market ->
                    Marker(
                        state = MarkerState(
                            position = LatLng(market.latitude, market.longitude)
                        ),
                        title = market.name,
                        snippet = "${market.getDayName()} • ${market.timings}",
                        icon = BitmapDescriptorFactory.defaultMarker(
                            BitmapDescriptorFactory.HUE_RED
                        ),
                        onClick = { viewModel.selectMarket(market); false }
                    )
                }
            }
        }

        // ── Top filter bar ──────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp)
        ) {
            // Title card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Map, null,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Santhe Map",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${uiState.locations.size + uiState.santheMarkets.size} places",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Filter chips
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                MapFilterChip(
                    label = "🛒 Santhe",
                    selected = showMarkets,
                    selectedColor = Color(0xFFE53935),
                    onClick = { showMarkets = !showMarkets }
                )
                Spacer(Modifier.width(8.dp))
                MapFilterChip(
                    label = "📍 All",
                    selected = showLocations && uiState.selectedCategory == null,
                    selectedColor = MaterialTheme.colorScheme.primary,
                    onClick = {
                        showLocations = true
                        viewModel.filterByCategory(null)
                    }
                )
                Spacer(Modifier.width(8.dp))
                LocationCategory.entries.forEach { cat ->
                    MapFilterChip(
                        label = "${cat.emoji} ${cat.displayName}",
                        selected = uiState.selectedCategory == cat,
                        selectedColor = when (cat) {
                            LocationCategory.FOOD       -> Color(0xFFFF6F00)
                            LocationCategory.MARKET     -> Color(0xFF2E7D32)
                            LocationCategory.CRAFT      -> Color(0xFF6A1B9A)
                            LocationCategory.EXPERIENCE -> Color(0xFF00695C)
                        },
                        onClick = {
                            showLocations = true
                            viewModel.filterByCategory(
                                if (uiState.selectedCategory == cat) null else cat
                            )
                        }
                    )
                    Spacer(Modifier.width(8.dp))
                }
            }
        }

        // ── Legend ──────────────────────────────────────────────
        Card(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp, top = 140.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                LegendItem(Color(0xFFE53935), "Santhe")
                LegendItem(Color(0xFFFF6F00), "Food")
                LegendItem(Color(0xFF2E7D32), "Market")
                LegendItem(Color(0xFF6A1B9A), "Craft")
            }
        }

        // ── Zoom controls ───────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    cameraPositionState.move(
                        CameraUpdateFactory.zoomIn()
                    )
                },
                modifier = Modifier.size(44.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    Icons.Default.Add, "Zoom In",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(8.dp))
            FloatingActionButton(
                onClick = {
                    cameraPositionState.move(
                        CameraUpdateFactory.zoomOut()
                    )
                },
                modifier = Modifier.size(44.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    Icons.Default.Remove, "Zoom Out",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // ── Reset camera FAB ────────────────────────────────────
        FloatingActionButton(
            onClick = {
                cameraPositionState.move(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(14.5204, 75.7224), 7f
                    )
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(
                Icons.Default.MyLocation, "Reset Camera",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        // ── Bottom info card ────────────────────────────────────
        AnimatedVisibility(
            visible = uiState.selectedLocation != null
                    || uiState.selectedMarket != null,
            enter = slideInVertically { it } + fadeIn(),
            exit  = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            uiState.selectedLocation?.let { loc ->
                LocationInfoCard(
                    location = loc,
                    onDismiss = { viewModel.selectLocation(null) },
                    onFocus = {
                        cameraPositionState.move(
                            CameraUpdateFactory.newLatLngZoom(
                                LatLng(loc.latitude, loc.longitude), 14f
                            )
                        )
                    }
                )
            }
            uiState.selectedMarket?.let { mkt ->
                MarketInfoCard(
                    market = mkt,
                    onDismiss = { viewModel.selectMarket(null) },
                    onFocus = {
                        cameraPositionState.move(
                            CameraUpdateFactory.newLatLngZoom(
                                LatLng(mkt.latitude, mkt.longitude), 13f
                            )
                        )
                    }
                )
            }
        }
    }
}

// ── Reusable composables ────────────────────────────────────────

@Composable
fun MapFilterChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) selectedColor
        else MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White
            else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.SemiBold
            else FontWeight.Normal
        )
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun LocationInfoCard(
    location: Location,
    onDismiss: () -> Unit,
    onFocus: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        location.category.emoji,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            location.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            location.category.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Close")
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                location.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn, null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        location.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Button(
                    onClick = onFocus,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Navigation, null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Focus")
                }
            }
        }
    }
}

@Composable
fun MarketInfoCard(
    market: SantheMarket,
    onDismiss: () -> Unit,
    onFocus: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🛒", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            market.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${market.getDayName()} • ${market.timings}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Close")
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                market.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(8.dp))

            Text(
                "Special Items:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))

            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                market.specialItems.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Text(
                            item,
                            modifier = Modifier.padding(
                                horizontal = 8.dp, vertical = 4.dp
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn, null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${market.village}, ${market.district}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Button(
                    onClick = onFocus,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Navigation, null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Focus")
                }
            }
        }
    }
}