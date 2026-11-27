package com.ifixpedia.app.feature.map.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Build
import android.os.Looper
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import com.ifixpedia.app.R
import com.ifixpedia.app.domain.model.DeviceCategory
import com.ifixpedia.app.domain.model.Estimation
import com.ifixpedia.app.domain.model.Role
import com.ifixpedia.app.feature.client.technician_profile.domain.model.TechnicianProfile
import com.ifixpedia.app.feature.client.technician_profile.presentation.TechnicianInfoCard
import com.ifixpedia.app.feature.map.domain.MapTechnician
import com.ifixpedia.app.ui.theme.BackgroundLight
import com.ifixpedia.app.ui.theme.BorderColor
import com.ifixpedia.app.ui.theme.BrandNavy
import com.ifixpedia.app.ui.theme.InterFontFamily
import com.ifixpedia.app.ui.theme.PrimaryOrange
import com.ifixpedia.app.ui.theme.PrimaryOrangeDark
import com.ifixpedia.app.ui.theme.PrimaryOrangeLight
import com.ifixpedia.app.ui.theme.SurfaceWhite
import com.ifixpedia.app.ui.theme.TextDark
import com.ifixpedia.app.ui.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.coroutines.resume

private const val OPEN_FREE_MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty"

internal data class MapPoint(
    val latitude: Double,
    val longitude: Double
)

internal val MapPointSaver = listSaver<MapPoint, Double>(
    save = { listOf(it.latitude, it.longitude) },
    restore = { MapPoint(latitude = it[0], longitude = it[1]) }
)

internal data class MapTechnicianCard(
    val id: String,
    val name: String,
    val shopName: String,
    val specialization: String,
    val categories: Set<String>,
    val latitude: Double,
    val longitude: Double,
    val rating: Double?,
    val reviewCount: Int,
    val address: String,
    val bio: String,
    val photoPath: String?
) {
    fun point() = MapPoint(latitude, longitude)
}

private data class RoutePreview(
    val points: List<MapPoint>,
    val distanceKm: Double
)

internal data class CameraRequest(
    val id: Int,
    val target: MapPoint,
    val zoom: Double = 14.0
)

private val fallbackSearchLocation = MapPoint(-6.9132, 107.6082)

private fun MapTechnician.toCardModel(): MapTechnicianCard = MapTechnicianCard(
    id = id,
    name = name,
    shopName = shopName,
    specialization = specialization,
    categories = categories,
    latitude = latitude,
    longitude = longitude,
    rating = avgRating,
    reviewCount = reviewCount,
    address = "Lokasi bengkel · ${String.format(java.util.Locale.US, "%.5f, %.5f", latitude, longitude)}",
    bio = bio,
    photoPath = photoPath
)

@Composable
fun ClientTechnicianMapScreen(
    category: String,
    viewModel: TechnicianMapViewModel,
    onBack: () -> Unit,
    onNavigateHomeTab: (Int) -> Unit,
    onEditShopLocation: (technicianId: String, mode: String) -> Unit,
    onOpenTechnicianProfile: (technicianId: String, distanceKm: Double) -> Unit,
    currentEstimation: Estimation? = null,
    fallbackDescription: String? = null,
    onOpenRoomChat: (chatId: String) -> Unit = {},
    onServiceRequestCreated: (orderId: String) -> Unit = onOpenRoomChat,
    requestedBookingPreviewId: String? = null,
    onBookingPreviewHandled: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val mapState by viewModel.state.collectAsState()
    val allTechnicians = remember(mapState.technicians) {
        mapState.technicians.map(MapTechnician::toCardModel)
    }
    val normalizedCategory = remember(category) {
        if (category.equals(DeviceCategory.HP, ignoreCase = true)) DeviceCategory.HP
        else DeviceCategory.LAPTOP
    }
    var selectedCategory by rememberSaveable(category) { mutableStateOf(normalizedCategory) }
    var selectedTechnicianId by rememberSaveable { mutableStateOf("") }
    var radiusKm by rememberSaveable { mutableIntStateOf(1) }
    // Preserve the selected GPS/manual search point when returning from a technician profile.
    var clientLocation by rememberSaveable(stateSaver = MapPointSaver) {
        mutableStateOf(fallbackSearchLocation)
    }
    var clientLocationLabel by rememberSaveable { mutableStateOf("Memuat lokasi teknisi…") }
    var hasDeviceLocation by rememberSaveable { mutableStateOf(false) }
    var hasManualSearchLocation by rememberSaveable { mutableStateOf(false) }
    var hasInitializedSearchLocation by rememberSaveable { mutableStateOf(false) }
    var isSelectingSearchArea by rememberSaveable { mutableStateOf(false) }
    var pendingSearchLocation by rememberSaveable(stateSaver = MapPointSaver) {
        mutableStateOf(clientLocation)
    }
    var pendingRadiusKm by rememberSaveable { mutableIntStateOf(radiusKm) }
    var cameraRequestId by remember { mutableIntStateOf(0) }
    var pickerCameraRequestId by remember { mutableIntStateOf(0) }
    var routePreview by remember { mutableStateOf<RoutePreview?>(null) }
    var routeError by remember { mutableStateOf<String?>(null) }
    var isLoadingRoute by remember { mutableStateOf(false) }
    var showTechnicianConfirmation by remember { mutableStateOf(false) }
    var showRadiusMenu by remember { mutableStateOf(false) }

    val matchingTechnicians = remember(selectedCategory, radiusKm, clientLocation, allTechnicians) {
        allTechnicians.filter { technician ->
            (technician.categories.isEmpty() || selectedCategory in technician.categories) &&
                distanceKm(clientLocation, technician.point()) <= radiusKm
        }
    }
    val selectedTechnician = matchingTechnicians.firstOrNull { it.id == selectedTechnicianId }
        ?: matchingTechnicians.firstOrNull()
    val canEditSelectedTechnician = selectedTechnician != null && (
        mapState.currentUserRole.equals(Role.ADMIN, ignoreCase = true) ||
            (mapState.currentUserRole.equals(Role.TEKNISI, ignoreCase = true) &&
                mapState.currentUserId == selectedTechnician.id)
        )

    LaunchedEffect(selectedCategory, matchingTechnicians) {
        selectedTechnicianId = matchingTechnicians.firstOrNull()?.id.orEmpty()
        routePreview = null
        routeError = null
    }

    LaunchedEffect(requestedBookingPreviewId) {
        val technicianId = requestedBookingPreviewId ?: return@LaunchedEffect
        selectedTechnicianId = technicianId
        showTechnicianConfirmation = true
        onBookingPreviewHandled()
    }

    LaunchedEffect(mapState.isLoading, allTechnicians, hasDeviceLocation, hasManualSearchLocation) {
        if (!mapState.isLoading && !hasInitializedSearchLocation &&
            !hasDeviceLocation && !hasManualSearchLocation && allTechnicians.isNotEmpty()
        ) {
            clientLocation = allTechnicians.first().point()
            clientLocationLabel = "Pilih titik di peta"
            hasInitializedSearchLocation = true
            cameraRequestId++
        } else if (!mapState.isLoading && !hasInitializedSearchLocation && allTechnicians.isEmpty()) {
            clientLocationLabel = "Sukamaju, Bandung (area contoh)"
            hasInitializedSearchLocation = true
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        if (granted) {
            scope.launch {
                val location = requestDeviceLocation(context)
                if (location != null) {
                    val point = MapPoint(location.latitude, location.longitude)
                    if (isSelectingSearchArea) {
                        pendingSearchLocation = point
                        pickerCameraRequestId++
                    } else {
                        clientLocation = point
                        clientLocationLabel = "Lokasi saya"
                        hasDeviceLocation = true
                        hasManualSearchLocation = false
                        routePreview = null
                        cameraRequestId++
                    }
                } else {
                    snackbarHostState.showSnackbar("Lokasi perangkat belum tersedia. Geser peta untuk memilih area.")
                }
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Izin lokasi ditolak. Pilih area pencarian dengan menggeser peta.")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isSelectingSearchArea) {
            BackHandler {
                pendingSearchLocation = clientLocation
                pendingRadiusKm = radiusKm
                isSelectingSearchArea = false
            }
            ClientMapLocationPicker(
                initialCenter = clientLocation,
                selectedPoint = pendingSearchLocation,
                radiusKm = pendingRadiusKm,
                categoryLabel = selectedCategory,
                technicians = allTechnicians.filter { it.categories.isEmpty() || selectedCategory in it.categories },
                cameraRequestId = pickerCameraRequestId,
                onPointChanged = { pendingSearchLocation = it },
                onRadiusChanged = { pendingRadiusKm = it },
                onBack = {
                    pendingSearchLocation = clientLocation
                    pendingRadiusKm = radiusKm
                    isSelectingSearchArea = false
                },
                onLocateMe = {
                    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        scope.launch {
                            val location = requestDeviceLocation(context)
                            if (location != null) {
                                pendingSearchLocation = MapPoint(location.latitude, location.longitude)
                                pickerCameraRequestId++
                            } else {
                                snackbarHostState.showSnackbar("Lokasi perangkat belum tersedia.")
                            }
                        }
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                        )
                    }
                },
                onUsePoint = { point, label, selectedRadius ->
                    clientLocation = point
                    radiusKm = selectedRadius
                    clientLocationLabel = label
                    hasManualSearchLocation = true
                    hasDeviceLocation = false
                    isSelectingSearchArea = false
                    routePreview = null
                    routeError = null
                    scope.launch { snackbarHostState.showSnackbar("Titik pencarian diperbarui.") }
                }
            )
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .statusBarsPadding()
        ) {
            MapTopBar(title = "Temukan Teknisi Terdekat", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Lokasi pencarian",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceWhite, RoundedCornerShape(10.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                    .clickable {
                        pendingSearchLocation = clientLocation
                        pendingRadiusKm = radiusKm
                        pickerCameraRequestId = 0
                        isSelectingSearchArea = true
                    }
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = clientLocationLabel,
                    color = TextDark,
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Outlined.Place, contentDescription = "Lokasi pencarian", tint = TextMuted, modifier = Modifier.size(19.dp))
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = true,
                    onClick = { selectedCategory = if (selectedCategory == DeviceCategory.LAPTOP) DeviceCategory.HP else DeviceCategory.LAPTOP },
                    label = {
                        Text(
                            text = if (selectedCategory == DeviceCategory.LAPTOP) "Laptop" else "HP",
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryOrangeLight,
                        selectedLabelColor = PrimaryOrangeDark
                    ),
                    border = null
                )
                Surface(color = Color(0xFFF0FDF4), shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "Hanya mitra disetujui",
                        color = Color(0xFF15803D),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
                Box {
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.clickable { showRadiusMenu = true }
                    ) {
                        Text(
                            text = "${radiusKm} km",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    DropdownMenu(expanded = showRadiusMenu, onDismissRequest = { showRadiusMenu = false }) {
                        listOf(1, 2, 5, 10, 20).forEach { radius ->
                            DropdownMenuItem(
                                text = { Text("Radius ${radius} km") },
                                onClick = { radiusKm = radius; showRadiusMenu = false }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFEAF0EB))
            ) {
                MapLibreSurface(
                    modifier = Modifier.fillMaxSize(),
                    initialCenter = clientLocation,
                    technicians = matchingTechnicians,
                    selectedTechnicianId = selectedTechnician?.id,
                    clientLocation = clientLocation.takeIf { hasDeviceLocation || hasManualSearchLocation },
                    route = routePreview?.points.orEmpty(),
                    cameraRequest = if (cameraRequestId > 0) CameraRequest(cameraRequestId, clientLocation) else null,
                    showZoomControls = true,
                    prioritizeTouchGestures = true,
                    onTechnicianSelected = { id ->
                        selectedTechnicianId = id
                        routePreview = null
                        routeError = null
                    }
                )
                IconButton(
                    onClick = {
                        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (fineGranted || coarseGranted) {
                            scope.launch {
                                val location = requestDeviceLocation(context)
                                if (location != null) {
                                    clientLocation = MapPoint(location.latitude, location.longitude)
                                    clientLocationLabel = "Lokasi saya"
                                    hasDeviceLocation = true
                                    hasManualSearchLocation = false
                                    isSelectingSearchArea = false
                                    routePreview = null
                                    cameraRequestId++
                                } else {
                                    snackbarHostState.showSnackbar("Lokasi perangkat belum tersedia. Geser peta untuk memilih area.")
                                }
                            }
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceWhite)
                ) {
                    Icon(Icons.Outlined.MyLocation, contentDescription = "Gunakan lokasi saya", tint = BrandNavy)
                }
            }

            Spacer(Modifier.height(8.dp))
            when {
                mapState.isLoading && allTechnicians.isEmpty() -> MapStatusMessage(
                    message = "Memuat mitra aktif dari Supabase…"
                )
                mapState.error != null && allTechnicians.isEmpty() -> MapStatusMessage(
                    message = mapState.error,
                    actionLabel = "Coba lagi",
                    onAction = viewModel::refresh
                )
                mapState.error != null -> MapStatusMessage(
                    message = "Data terakhir ditampilkan. ${mapState.error}",
                    actionLabel = "Muat ulang",
                    onAction = viewModel::refresh
                )
                else -> Text(
                    text = "Menampilkan ${allTechnicians.size} teknisi. Rating hanya muncul jika datanya tersedia.",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    lineHeight = 15.sp
                )
            }

            Spacer(Modifier.height(14.dp))
            if (mapState.isLoading && allTechnicians.isEmpty()) {
                MapLoadingCard()
            } else if (mapState.error != null && allTechnicians.isEmpty()) {
                MapErrorCard(message = mapState.error, onRetry = viewModel::refresh)
            } else if (selectedTechnician == null) {
                EmptyTechnicianCard(
                    radiusKm = radiusKm,
                    onExpandRadius = {
                        radiusKm = when {
                            radiusKm < 2 -> 2
                            radiusKm < 5 -> 5
                            radiusKm < 10 -> 10
                            else -> 20
                        }
                    }
                )
            } else {
                TechnicianSummaryCard(
                    technician = selectedTechnician,
                    distance = distanceKm(clientLocation, selectedTechnician.point()),
                    isLoadingRoute = isLoadingRoute,
                    routeDistance = routePreview?.distanceKm,
                    routeError = routeError,
                    onProfile = {
                        onOpenTechnicianProfile(
                            selectedTechnician.id,
                            distanceKm(clientLocation, selectedTechnician.point())
                        )
                    },
                    onChoose = { showTechnicianConfirmation = true },
                    onRoute = {
                        val selected = selectedTechnician
                        scope.launch {
                            isLoadingRoute = true
                            routeError = null
                            routePreview = null
                            val result = runCatching {
                                withContext(Dispatchers.IO) {
                                    requestRoadRoute(clientLocation, selected.point())
                                }
                            }
                            isLoadingRoute = false
                            result.onSuccess { routePreview = it }
                                .onFailure { error ->
                                    routeError = error.message ?: "Jalur belum tersedia. Coba lagi nanti."
                                }
                        }
                    }
                )
            }

            Spacer(Modifier.height(8.dp))
            if (canEditSelectedTechnician) {
                TextButton(
                    onClick = {
                        val mode = if (mapState.currentUserRole.equals(Role.ADMIN, ignoreCase = true)) "admin" else "technician"
                        selectedTechnician?.let { onEditShopLocation(it.id, mode) }
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Atur titik bengkel", color = TextMuted, fontFamily = InterFontFamily, fontSize = 10.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
        }

            ClientMapBottomBar(onSelect = onNavigateHomeTab)
        }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
            snackbar = { data ->
                androidx.compose.material3.Snackbar(
                    snackbarData = data,
                    containerColor = BrandNavy,
                    contentColor = Color.White
                )
            }
        )
    }

    if (showTechnicianConfirmation && selectedTechnician != null) {
        AlertDialog(
            onDismissRequest = {
                if (!mapState.isCreatingServiceRequest) {
                    showTechnicianConfirmation = false
                }
            },
            containerColor = SurfaceWhite,
            title = { Text("Kirim booking ke ${selectedTechnician.shopName}?") },
            text = {
                Text("Permintaan servis akan dikirim ke ${selectedTechnician.shopName}. Ruang chat akan aktif setelah teknisi menerima booking.")
            },
            confirmButton = {
                TextButton(
                    enabled = !mapState.isCreatingServiceRequest,
                    onClick = {
                        if (mapState.isCreatingServiceRequest) return@TextButton
                        val chosen = selectedTechnician
                        scope.launch {
                            val result = viewModel.createServiceRequest(
                                technicianId = chosen.id,
                                category = selectedCategory,
                                description = fallbackDescription,
                                estimation = currentEstimation
                            )
                            result.onSuccess { requestId ->
                                showTechnicianConfirmation = false
                                onServiceRequestCreated(requestId)
                            }.onFailure { error ->
                                showTechnicianConfirmation = false
                                snackbarHostState.showSnackbar(
                                    error.message ?: "Gagal membuat permintaan servis."
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (mapState.isCreatingServiceRequest) "Memproses..." else "Kirim Booking",
                        color = PrimaryOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !mapState.isCreatingServiceRequest,
                    onClick = { showTechnicianConfirmation = false }
                ) { Text("Batal", color = TextMuted) }
            }
        )
    }
}

@Composable
private fun ClientMapLocationPicker(
    initialCenter: MapPoint,
    selectedPoint: MapPoint,
    radiusKm: Int,
    categoryLabel: String,
    technicians: List<MapTechnicianCard>,
    cameraRequestId: Int,
    onPointChanged: (MapPoint) -> Unit,
    onRadiusChanged: (Int) -> Unit,
    onBack: () -> Unit,
    onLocateMe: () -> Unit,
    onUsePoint: (MapPoint, String, Int) -> Unit
) {
    val context = LocalContext.current
    var isResolvingAddress by remember { mutableStateOf(false) }
    var resolvedAddress by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedPoint.latitude, selectedPoint.longitude) {
        resolvedAddress = null
        isResolvingAddress = true
        delay(700)
        resolvedAddress = reverseGeocodePoint(context, selectedPoint)
        isResolvingAddress = false
    }

    val techniciansInRadius = remember(selectedPoint, radiusKm, technicians) {
        technicians.count { distanceKm(selectedPoint, it.point()) <= radiusKm }
    }
    val cameraRequest = remember(cameraRequestId, selectedPoint) {
        if (cameraRequestId > 0) CameraRequest(cameraRequestId, selectedPoint) else null
    }
    val locationLabel = when {
        isResolvingAddress -> "Mencari alamat…"
        !resolvedAddress.isNullOrBlank() -> resolvedAddress!!
        else -> "Titik peta"
    }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        MapLibreSurface(
            modifier = Modifier.fillMaxSize(),
            initialCenter = initialCenter,
            technicians = technicians,
            selectedTechnicianId = null,
            clientLocation = null,
            route = emptyList(),
            cameraRequest = cameraRequest,
            showZoomControls = true,
            zoomControlsOnBottom = true,
            selectableCenter = true,
            prioritizeTouchGestures = true,
            onCenterSettled = onPointChanged
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceWhite,
                shadowElevation = 5.dp
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Kembali", tint = BrandNavy)
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(start = 14.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Place, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(22.dp))
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = "Titik pencarian",
                            color = TextMuted,
                            fontFamily = InterFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = locationLabel,
                            color = TextDark,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onLocateMe, modifier = Modifier.size(46.dp)) {
                        Icon(Icons.Outlined.MyLocation, contentDescription = "Pusatkan ke lokasi saya", tint = BrandNavy)
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = SurfaceWhite,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 12.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BorderColor)
                )
                Text(
                    text = "Pilih area teknisi",
                    color = TextDark,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$techniciansInRadius teknisi ${if (categoryLabel == DeviceCategory.HP) "HP" else "laptop"} dalam radius $radiusKm km",
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(1, 2, 5, 10, 20).forEach { radius ->
                        FilterChip(
                            selected = radiusKm == radius,
                            onClick = { onRadiusChanged(radius) },
                            label = { Text("${radius} km", fontFamily = InterFontFamily, fontSize = 12.sp) },
                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryOrangeLight,
                                selectedLabelColor = PrimaryOrangeDark
                            )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = { onUsePoint(selectedPoint, resolvedAddress ?: "Titik peta", radiusKm) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text("Gunakan titik ini", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TechnicianLocationPickerScreen(
    technicianId: String,
    initialMode: String,
    viewModel: TechnicianMapViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val mapState by viewModel.state.collectAsState()
    val technician = mapState.technicians.firstOrNull { it.id == technicianId }
    val isAdminModeInitial = initialMode.equals("admin", ignoreCase = true)
    var isAdminMode by rememberSaveable(initialMode) { mutableStateOf(isAdminModeInitial) }
    var selectedLocation by remember(technicianId, technician?.latitude, technician?.longitude) {
        mutableStateOf(technician?.let { MapPoint(it.latitude, it.longitude) } ?: fallbackSearchLocation)
    }
    var cameraRequestId by remember { mutableIntStateOf(0) }
    var zoomLevel by remember { mutableStateOf(15.0) }

    if (technician == null) {
        Column(
            modifier = Modifier.fillMaxSize().background(BackgroundLight).statusBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (mapState.isLoading) {
                CircularProgressIndicator(color = PrimaryOrange)
                Text("Memuat lokasi mitra…", modifier = Modifier.padding(top = 12.dp), color = TextMuted)
            } else {
                Text(
                    mapState.error ?: "Data mitra aktif tidak ditemukan. Muat ulang data peta lalu coba lagi.",
                    color = TextDark,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp
                )
                TextButton(onClick = viewModel::refresh) { Text("Muat ulang") }
            }
            TextButton(onClick = onBack) { Text("Kembali") }
        }
        return
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            scope.launch {
                val location = requestDeviceLocation(context)
                if (location != null) {
                    selectedLocation = MapPoint(location.latitude, location.longitude)
                    cameraRequestId++
                } else {
                    snackbarHostState.showSnackbar("Lokasi perangkat belum tersedia. Pin tetap bisa dipindahkan manual.")
                }
            }
        } else {
            scope.launch { snackbarHostState.showSnackbar("Izin lokasi ditolak. Pin tetap bisa dipindahkan manual.") }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .statusBarsPadding()
        ) {
            MapTopBar(
                title = if (isAdminMode) "Koreksi Lokasi Teknisi" else "Tentukan Lokasi Bengkel",
                onBack = onBack,
                actorLabel = if (isAdminMode) "ADMIN" else "TEKNISI"
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isAdminMode,
                    onClick = { isAdminMode = false },
                    label = { Text("Teknisi", fontFamily = InterFontFamily, fontSize = 12.sp) }
                )
                FilterChip(
                    selected = isAdminMode,
                    onClick = { isAdminMode = true },
                    label = { Text("Admin", fontFamily = InterFontFamily, fontSize = 12.sp) }
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Lokasi bengkel · ${technician.shopName}",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (isAdminMode) "Periksa atau koreksi titik bengkel" else "Tentukan lokasi bengkel",
                color = TextDark,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isAdminMode) "Admin dapat menggeser pin lokasi layanan." else "Geser peta sampai pin berada tepat di lokasi bengkel.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(11.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("${technician.name} · ${technician.specialization}", color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("Geser peta untuk menentukan koordinat. Alamat teks belum tersedia pada tabel teknisi.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (fineGranted || coarseGranted) {
                        scope.launch {
                            requestDeviceLocation(context)?.let { location ->
                                selectedLocation = MapPoint(location.latitude, location.longitude)
                                cameraRequestId++
                            } ?: snackbarHostState.showSnackbar("Lokasi perangkat belum tersedia. Pin tetap bisa dipindahkan manual.")
                        }
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                        )
                    }
                },
                shape = RoundedCornerShape(11.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(Icons.Outlined.MyLocation, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(17.dp))
                Text("  Gunakan Lokasi Saya", color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }

            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFEAF0EB))
            ) {
                MapLibreSurface(
                    modifier = Modifier.fillMaxSize(),
                    initialCenter = selectedLocation,
                    technicians = emptyList(),
                    selectedTechnicianId = null,
                    clientLocation = null,
                    route = emptyList(),
                    cameraRequest = if (cameraRequestId > 0) CameraRequest(cameraRequestId, selectedLocation, zoomLevel) else null,
                    selectableCenter = true,
                    onCenterSettled = { selectedLocation = it }
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(SurfaceWhite)
                ) {
                    Text(
                        "+",
                        color = TextDark,
                        fontSize = 20.sp,
                        modifier = Modifier.clickable {
                            zoomLevel += 1.0
                            cameraRequestId++
                        }.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    HorizontalDivider(color = BorderColor)
                    Text(
                        "−",
                        color = TextDark,
                        fontSize = 20.sp,
                        modifier = Modifier.clickable {
                            zoomLevel = (zoomLevel - 1.0).coerceAtLeast(3.0)
                            cameraRequestId++
                        }.padding(horizontal = 13.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Titik bengkel terpilih", color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(technician.shopName, color = TextDark, fontFamily = InterFontFamily, fontSize = 12.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Koordinat ${String.format(java.util.Locale.US, "%.5f, %.5f", selectedLocation.latitude, selectedLocation.longitude)}",
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Yang disimpan hanya titik bengkel tetap, bukan lokasi teknisi secara langsung.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                lineHeight = 15.sp
            )
            Spacer(Modifier.height(14.dp))
            Button(
                enabled = !mapState.isSavingLocation,
                onClick = {
                    scope.launch {
                        val result = viewModel.saveShopLocation(
                            technicianId = technicianId,
                            latitude = selectedLocation.latitude,
                            longitude = selectedLocation.longitude,
                            adminMode = isAdminMode
                        )
                        result.onSuccess {
                            snackbarHostState.showSnackbar("Lokasi bengkel tersimpan di Supabase.")
                            onBack()
                        }.onFailure { error ->
                            snackbarHostState.showSnackbar(error.message ?: "Lokasi gagal disimpan.")
                        }
                    }
                },
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (mapState.isSavingLocation) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    Text("  Menyimpan…", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                } else {
                    Text(if (isAdminMode) "Simpan Koreksi Lokasi" else "Simpan Lokasi", color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Batal", color = BrandNavy, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun MapTopBar(title: String, onBack: () -> Unit, actorLabel: String = "KLIEN") {
    Column(modifier = Modifier.fillMaxWidth().background(SurfaceWhite)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                Icon(painterResource(R.drawable.section00_arrow_back), contentDescription = "Kembali", tint = PrimaryOrange)
            }
            Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                Text(actorLabel, color = TextMuted, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Text(title, color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Outlined.NotificationsNone, contentDescription = "Notifikasi", tint = TextMuted)
            }
        }
        HorizontalDivider(color = BorderColor, thickness = 1.dp)
    }
}

@Composable
private fun TechnicianSummaryCard(
    technician: MapTechnicianCard,
    distance: Double,
    isLoadingRoute: Boolean,
    routeDistance: Double?,
    routeError: String?,
    onProfile: () -> Unit,
    onChoose: () -> Unit,
    onRoute: () -> Unit
) {
    val profile = TechnicianProfile(
        id = technician.id,
        shopName = technician.shopName,
        bio = technician.bio,
        specialization = technician.specialization,
        latitude = technician.latitude,
        longitude = technician.longitude,
        photoPath = technician.photoPath,
        avgRating = technician.rating ?: 0.0,
        reviewCount = technician.reviewCount
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TechnicianInfoCard(
            profile = profile,
            onViewProfileClick = onProfile,
            onSelectClick = onChoose,
            distanceKm = distance,
            personalName = technician.name,
            address = technician.address
        )
        Surface(color = SurfaceWhite, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, BorderColor)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
                if (routeDistance != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Route, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                        Text(" Jalur jalan sekitar ${formatDistance(routeDistance)}", color = PrimaryOrangeDark, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    }
                }
                if (routeError != null) {
                    Text(routeError, color = Color(0xFFB91C1C), fontFamily = InterFontFamily, fontSize = 11.sp)
                }
                TextButton(onClick = onRoute, enabled = !isLoadingRoute, modifier = Modifier.align(Alignment.End)) {
                    if (isLoadingRoute) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = PrimaryOrange)
                        Text("  Mencari jalur…", color = PrimaryOrangeDark, fontFamily = InterFontFamily, fontSize = 11.sp)
                    } else {
                        Icon(Icons.Outlined.Route, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(15.dp))
                        Text("  Lihat jalur", color = PrimaryOrangeDark, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MapStatusMessage(
    message: String?,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = message?.takeIf(String::isNotBlank) ?: "Status peta tidak tersedia.",
            color = TextMuted,
            fontFamily = InterFontFamily,
            fontSize = 10.sp,
            lineHeight = 15.sp,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = PrimaryOrangeDark, fontFamily = InterFontFamily, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun MapLoadingCard() {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = PrimaryOrange)
            Text("Memuat teknisi aktif…", color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp)
        }
    }
}

@Composable
private fun MapErrorCard(message: String?, onRetry: () -> Unit) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("Teknisi belum bisa dimuat", color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                message?.takeIf(String::isNotBlank) ?: "Periksa koneksi internet lalu coba lagi.",
                color = TextMuted,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
            OutlinedButton(onClick = onRetry, modifier = Modifier.padding(top = 10.dp)) {
                Text("Coba lagi", color = PrimaryOrangeDark)
            }
        }
    }
}

@Composable
private fun EmptyTechnicianCard(radiusKm: Int, onExpandRadius: () -> Unit) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("Belum ada teknisi di radius ${radiusKm} km", color = TextDark, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(5.dp))
            Text("Perluas area pencarian untuk melihat lebih banyak teknisi.", color = TextMuted, fontFamily = InterFontFamily, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onExpandRadius, border = BorderStroke(1.dp, BorderColor)) {
                Text("Perluas radius", color = PrimaryOrangeDark, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ClientMapBottomBar(onSelect: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(SurfaceWhite).navigationBarsPadding()) {
        HorizontalDivider(color = BorderColor, thickness = 1.dp)
        Row(modifier = Modifier.fillMaxWidth().height(62.dp), verticalAlignment = Alignment.CenterVertically) {
            BottomBarItem("Beranda", R.drawable.section02_nav_home, onClick = { onSelect(0) }, modifier = Modifier.weight(1f))
            BottomBarItem("Riwayat", R.drawable.section02_nav_history, onClick = { onSelect(1) }, modifier = Modifier.weight(1f))
            BottomBarItem("Profil", R.drawable.section02_nav_profile, onClick = { onSelect(2) }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun BottomBarItem(label: String, iconRes: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clickable(onClick = onClick).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(painterResource(iconRes), contentDescription = label, tint = TextMuted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = TextMuted, fontFamily = InterFontFamily, fontSize = 10.sp)
    }
}

@Composable
internal fun MapLibreSurface(
    modifier: Modifier,
    initialCenter: MapPoint,
    technicians: List<MapTechnicianCard>,
    selectedTechnicianId: String?,
    clientLocation: MapPoint?,
    route: List<MapPoint>,
    cameraRequest: CameraRequest?,
    showZoomControls: Boolean = false,
    zoomControlsOnBottom: Boolean = false,
    selectableCenter: Boolean = false,
    prioritizeTouchGestures: Boolean = false,
    onTechnicianSelected: (String) -> Unit = {},
    onCenterSettled: ((MapPoint) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnTechnicianSelected by rememberUpdatedState(onTechnicianSelected)
    val currentOnCenterSettled by rememberUpdatedState(onCenterSettled)
    val markerOwners = remember { mutableMapOf<Long, String>() }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleReady by remember { mutableStateOf(false) }
    var loadingTimedOut by remember { mutableStateOf(false) }

    val mapView = remember(context, prioritizeTouchGestures) {
        MapLibre.getInstance(context)
        MapView(context).apply {
            onCreate(Bundle())
            if (prioritizeTouchGestures) {
                setOnTouchListener { view, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN,
                        MotionEvent.ACTION_MOVE,
                        MotionEvent.ACTION_POINTER_DOWN -> {
                            view.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        MotionEvent.ACTION_UP,
                        MotionEvent.ACTION_CANCEL -> {
                            view.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                    }
                    false
                }
            }
        }
    }

    LaunchedEffect(styleReady) {
        if (!styleReady) {
            delay(12_000)
            if (!styleReady) loadingTimedOut = true
        }
    }

    DisposableEffect(mapView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            mapLibreMap = map
            map.uiSettings.isCompassEnabled = false
            map.uiSettings.isAttributionEnabled = true
            map.setStyle(Style.Builder().fromUri(OPEN_FREE_MAP_STYLE)) {
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(initialCenter.latitude, initialCenter.longitude))
                    .zoom(13.8)
                    .build()
                styleReady = true
                map.addOnCameraIdleListener {
                    val target = map.cameraPosition.target ?: return@addOnCameraIdleListener
                    currentOnCenterSettled?.invoke(MapPoint(target.latitude, target.longitude))
                }
                map.setOnMarkerClickListener { marker ->
                    markerOwners[marker.id]?.let(currentOnTechnicianSelected)
                    true
                }
            }
        }
    }

    LaunchedEffect(styleReady, cameraRequest) {
        val request = cameraRequest ?: return@LaunchedEffect
        val map = mapLibreMap ?: return@LaunchedEffect
        if (!styleReady) return@LaunchedEffect
        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(request.target.latitude, request.target.longitude), request.zoom),
            500
        )
    }

    LaunchedEffect(styleReady, technicians, selectedTechnicianId, clientLocation, route) {
        val map = mapLibreMap ?: return@LaunchedEffect
        if (!styleReady) return@LaunchedEffect
        markerOwners.clear()
        map.clear()

        if (route.size > 1) {
            val points = route.map { LatLng(it.latitude, it.longitude) }
            map.addPolyline(
                PolylineOptions().addAll(points).color(android.graphics.Color.WHITE).width(9f)
            )
            map.addPolyline(
                PolylineOptions().addAll(points).color(android.graphics.Color.rgb(249, 115, 22)).width(5f)
            )
        }

        val iconFactory = IconFactory.getInstance(context)
        val technicianIcon = vectorIcon(context, R.drawable.map_technician_pin)
            ?: iconFactory.defaultMarker()
        val selectedIcon = vectorIcon(context, R.drawable.map_technician_pin_selected)
            ?: technicianIcon
        val clientIcon = vectorIcon(context, R.drawable.map_client_location)
            ?: iconFactory.defaultMarker()
        technicians.forEach { technician ->
            val marker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(technician.latitude, technician.longitude))
                    .icon(if (technician.id == selectedTechnicianId) selectedIcon else technicianIcon)
            )
            markerOwners[marker.id] = technician.id
        }
        if (clientLocation != null) {
            map.addMarker(
                MarkerOptions()
                    .position(LatLng(clientLocation.latitude, clientLocation.longitude))
                    .icon(clientIcon)
            )
        }
    }

    Box(modifier = modifier) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        if (showZoomControls) {
            Column(
                modifier = Modifier
                    .align(if (zoomControlsOnBottom) Alignment.BottomEnd else Alignment.TopEnd)
                    .padding(10.dp)
                    .then(if (zoomControlsOnBottom) Modifier.padding(bottom = 285.dp) else Modifier)
                    .width(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceWhite)
                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = { mapLibreMap?.animateCamera(CameraUpdateFactory.zoomIn(), 250) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Text("+", color = TextDark, fontFamily = InterFontFamily, fontSize = 22.sp)
                }
                HorizontalDivider(color = BorderColor)
                IconButton(
                    onClick = { mapLibreMap?.animateCamera(CameraUpdateFactory.zoomOut(), 250) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Text("−", color = TextDark, fontFamily = InterFontFamily, fontSize = 22.sp)
                }
            }
        }
        if (!styleReady) {
            Surface(
                color = SurfaceWhite.copy(alpha = 0.9f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!loadingTimedOut) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = PrimaryOrange)
                    Text(
                        text = if (loadingTimedOut) "Peta belum termuat. Periksa koneksi internet." else "Memuat peta…",
                        color = TextDark,
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
        if (selectableCenter) {
            Icon(
                painter = painterResource(R.drawable.map_technician_pin),
                contentDescription = "Titik pencarian pilihan",
                tint = Color.Unspecified,
                modifier = Modifier.align(Alignment.Center).offset(y = (-12).dp).size(width = 38.dp, height = 50.dp)
            )
        }
    }
}

private fun vectorIcon(context: Context, resourceId: Int): org.maplibre.android.annotations.Icon? = runCatching {
    val drawable = ContextCompat.getDrawable(context, resourceId) ?: return@runCatching null
    val density = context.resources.displayMetrics.density
    val width = (36 * density).toInt().coerceAtLeast(1)
    val height = (48 * density).toInt().coerceAtLeast(1)
    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    drawable.setBounds(0, 0, width, height)
    drawable.draw(canvas)
    IconFactory.getInstance(context).fromBitmap(bitmap)
}.getOrNull()

private fun readLastKnownLocation(context: Context): Location? {
    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return null

    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = buildList {
        if (hasFine) add(LocationManager.GPS_PROVIDER)
        add(LocationManager.NETWORK_PROVIDER)
        add(LocationManager.PASSIVE_PROVIDER)
    }
    return providers.mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
        .maxByOrNull { it.time }
}

@Suppress("MissingPermission")
internal suspend fun requestDeviceLocation(context: Context): Location? {
    val lastKnownLocation = readLastKnownLocation(context)
    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return null

    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        ?: return lastKnownLocation
    val providers = buildList {
        if (hasFine) add(LocationManager.GPS_PROVIDER)
        add(LocationManager.NETWORK_PROVIDER)
        add(LocationManager.PASSIVE_PROVIDER)
    }.filter { provider -> runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false) }
    if (providers.isEmpty()) return lastKnownLocation

    val freshLocation = withTimeoutOrNull(8_000L) {
        suspendCancellableCoroutine { continuation ->
            val listeners = mutableListOf<LocationListener>()
            val delivered = AtomicBoolean(false)
            providers.forEach { provider ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (delivered.compareAndSet(false, true) && continuation.isActive) {
                            continuation.resume(location)
                        }
                    }

                    @Deprecated("Deprecated in Android")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                listeners += listener
                runCatching {
                    manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                }.onFailure {
                    manager.removeUpdates(listener)
                }
            }
            continuation.invokeOnCancellation {
                listeners.forEach { listener -> runCatching { manager.removeUpdates(listener) } }
            }
        }
    }
    return freshLocation ?: lastKnownLocation
}

private suspend fun requestRoadRoute(origin: MapPoint, destination: MapPoint): RoutePreview {
    val url = URL(
        "https://routing.openstreetmap.de/routed-car/route/v1/driving/" +
            "${origin.longitude},${origin.latitude};${destination.longitude},${destination.latitude}" +
            "?overview=full&geometries=geojson&steps=false"
    )
    val connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 12_000
        readTimeout = 15_000
        setRequestProperty("User-Agent", "iFixPedia-Map-Demo/1.0")
    }
    return try {
        val responseCode = connection.responseCode
        if (responseCode !in 200..299) throw IllegalStateException("Layanan jalur sedang tidak tersedia. Coba lagi nanti.")
        val response = connection.inputStream.bufferedReader().use { it.readText() }
        val root = JSONObject(response)
        if (root.optString("code") != "Ok") throw IllegalStateException("Jalur belum tersedia untuk lokasi ini.")
        val route = root.getJSONArray("routes").getJSONObject(0)
        val coordinates = route.getJSONObject("geometry").getJSONArray("coordinates")
        val points = (0 until coordinates.length()).map { index ->
            val coordinate = coordinates.getJSONArray(index)
            MapPoint(latitude = coordinate.getDouble(1), longitude = coordinate.getDouble(0))
        }
        if (points.size < 2) throw IllegalStateException("Jalur belum tersedia untuk lokasi ini.")
        RoutePreview(points, route.getDouble("distance") / 1000.0)
    } finally {
        connection.disconnect()
    }
}

private fun distanceKm(first: MapPoint, second: MapPoint): Double {
    val earthRadiusKm = 6371.0
    val latDistance = Math.toRadians(second.latitude - first.latitude)
    val lonDistance = Math.toRadians(second.longitude - first.longitude)
    val a = sin(latDistance / 2).let { it * it } +
        cos(Math.toRadians(first.latitude)) * cos(Math.toRadians(second.latitude)) *
        sin(lonDistance / 2).let { it * it }
    return earthRadiusKm * 2 * atan2(sqrt(a), sqrt(1 - a))
}

@Suppress("DEPRECATION")
internal suspend fun reverseGeocodePoint(context: Context, point: MapPoint): String? {
    if (!Geocoder.isPresent()) return null
    val geocoder = Geocoder(context, java.util.Locale("id", "ID"))
    return try {
        withTimeoutOrNull(4_500L) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { continuation ->
                    geocoder.getFromLocation(
                        point.latitude,
                        point.longitude,
                        1,
                        object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<android.location.Address>) {
                                if (continuation.isActive) {
                                    continuation.resume(addresses.firstOrNull()?.getAddressLine(0)?.takeIf(String::isNotBlank))
                                }
                            }

                            override fun onError(errorMessage: String?) {
                                if (continuation.isActive) continuation.resume(null)
                            }
                        }
                    )
                }
            } else {
                withContext(Dispatchers.IO) {
                    geocoder.getFromLocation(point.latitude, point.longitude, 1)
                        ?.firstOrNull()
                        ?.getAddressLine(0)
                        ?.takeIf(String::isNotBlank)
                }
            }
        }
    } catch (cancelled: kotlinx.coroutines.CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}

private fun formatDistance(distanceKm: Double): String = if (distanceKm < 1.0) {
    "${(distanceKm * 1000).toInt()} m"
} else {
    String.format(java.util.Locale.US, "%.1f km", distanceKm)
}
