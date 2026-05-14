package com.example.madhu_siri.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.madhu_siri.showNotification
import com.example.madhu_siri.ui.components.AnimatedScreenContent
import com.example.madhu_siri.ui.components.HiveMapIllustration
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.HoneyGradientButton
import com.example.madhu_siri.ui.components.HoneyTextField
import com.example.madhu_siri.ui.components.LoadingOverlay
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot

@Composable
fun HiveMapScreen(navController: NavController) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var mapReady by remember { mutableStateOf(false) }
    var mapLoading by remember { mutableStateOf(true) }
    var operationLoading by remember { mutableStateOf(false) }

    var googleMapRef by remember { mutableStateOf<GoogleMap?>(null) }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var hives by remember { mutableStateOf(listOf<HiveMapItem>()) }
    val markerDocIdMap = remember { mutableMapOf<String, String>() }
    val notifiedHiveIds = remember { mutableSetOf<String>() }

    var addDialogLocation by remember { mutableStateOf<LatLng?>(null) }
    var editDialogHive by remember { mutableStateOf<HiveMapItem?>(null) }
    var addingHive by remember { mutableStateOf(false) }
    var editingHive by remember { mutableStateOf(false) }
    var deletingHive by remember { mutableStateOf(false) }

    val mapView = remember {
        MapView(context).apply { onCreate(null) }
    }

    DisposableEffect(mapView) {
        mapView.onStart()
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        Log.d(TAG_HIVE_MAP, "Location permission result: granted=$granted")
        if (granted) {
            fetchUserLocation(context) { location ->
                userLocation = location
                googleMapRef?.let { map ->
                    renderMapData(
                        googleMap = map,
                        hives = hives,
                        userLocation = userLocation,
                        markerDocIdMap = markerDocIdMap,
                        notifiedHiveIds = notifiedHiveIds,
                        context = context
                    )
                }
            }
        }
    }

    fun refreshHives(shouldAnimateCamera: Boolean = true) {
        mapLoading = true
        Log.d(TAG_HIVE_MAP, "Refreshing hives from Firestore...")
        db.collection(HIVES_COLLECTION)
            .get()
            .addOnSuccessListener { result ->
                hives = result.documents.mapNotNull { doc ->
                    parseHiveDoc(doc.id, doc)
                }
                Log.d(TAG_HIVE_MAP, "Hive refresh success, count=${hives.size}")
                mapLoading = false

                googleMapRef?.let { map ->
                    renderMapData(
                        googleMap = map,
                        hives = hives,
                        userLocation = userLocation,
                        markerDocIdMap = markerDocIdMap,
                        notifiedHiveIds = notifiedHiveIds,
                        context = context,
                        animateCamera = shouldAnimateCamera
                    )
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG_HIVE_MAP, "Failed to refresh hives: ${e.message}", e)
                mapLoading = false
                Toast.makeText(context, "Failed to load hives", Toast.LENGTH_SHORT).show()
            }
    }

    HoneyGardenBackground(modifier = Modifier.fillMaxSize()) {
        LoadingOverlay(
            loading = mapLoading || operationLoading,
            message = when {
                operationLoading -> "Syncing hive..."
                else -> "Loading hive map..."
            }
        )

        AnimatedScreenContent {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    RowHeader()

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(600.dp)
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { mapView },
                            update = { view ->
                                if (!mapReady) {
                                    view.getMapAsync { googleMap ->
                                        googleMapRef = googleMap
                                        setupMapUi(googleMap)

                                        googleMap.setOnMapLongClickListener { latLng ->
                                            Log.d(TAG_HIVE_MAP, "Map long press at ${latLng.latitude}, ${latLng.longitude}")
                                            addDialogLocation = latLng
                                        }

                                        googleMap.setOnMarkerClickListener { marker ->
                                            val docId = markerDocIdMap[marker.id] ?: return@setOnMarkerClickListener false
                                            val hive = hives.firstOrNull { it.id == docId } ?: return@setOnMarkerClickListener false
                                            editDialogHive = hive
                                            true
                                        }

                                        mapReady = true
                                        refreshHives()

                                        val permissionGranted =
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.ACCESS_FINE_LOCATION
                                            ) == PackageManager.PERMISSION_GRANTED

                                        if (permissionGranted) {
                                            fetchUserLocation(context) { loc ->
                                                userLocation = loc
                                                renderMapData(
                                                    googleMap = googleMap,
                                                    hives = hives,
                                                    userLocation = userLocation,
                                                    markerDocIdMap = markerDocIdMap,
                                                    notifiedHiveIds = notifiedHiveIds,
                                                    context = context
                                                )
                                            }
                                        } else {
                                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                        }
                                    }
                                }
                            }
                        )
                    }

                    HoneyGradientButton(
                        text = "Refresh Hives",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { refreshHives() }
                    )

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.10f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Map actions",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Long press to add hive. Tap a hive marker to edit or delete. 2km circle appears around your location.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black.copy(alpha = 0.86f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (addDialogLocation != null) {
        HiveEditorDialog(
            title = "Add Hive",
            initialName = "Hive ${hives.size + 1}",
            initialLat = addDialogLocation!!.latitude.toString(),
            initialLng = addDialogLocation!!.longitude.toString(),
            confirmLabel = "Save",
            loading = addingHive,
            onDismiss = {
                if (!addingHive) addDialogLocation = null
            },
            onConfirm = { name, lat, lng ->
                addingHive = true
                operationLoading = true
                val payload = hashMapOf(
                    "name" to name,
                    "lat" to lat,
                    "lng" to lng,
                    "updatedAt" to System.currentTimeMillis()
                )
                db.collection(HIVES_COLLECTION)
                    .add(payload)
                    .addOnSuccessListener { ref ->
                        Log.d(TAG_HIVE_MAP, "Hive added: id=${ref.id}, data=$payload")
                        addingHive = false
                        operationLoading = false
                        addDialogLocation = null
                        refreshHives()
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG_HIVE_MAP, "Failed to add hive: ${e.message}", e)
                        addingHive = false
                        operationLoading = false
                        Toast.makeText(context, "Failed to add hive", Toast.LENGTH_SHORT).show()
                    }
            }
        )
    }

    if (editDialogHive != null) {
        HiveEditDeleteDialog(
            hive = editDialogHive!!,
            loading = editingHive || deletingHive,
            onDismiss = {
                if (!editingHive && !deletingHive) editDialogHive = null
            },
            onUpdate = { hiveId, name, lat, lng ->
                editingHive = true
                operationLoading = true
                val payload = hashMapOf(
                    "name" to name,
                    "lat" to lat,
                    "lng" to lng,
                    "updatedAt" to System.currentTimeMillis()
                )
                db.collection(HIVES_COLLECTION)
                    .document(hiveId)
                    .set(payload)
                    .addOnSuccessListener {
                        Log.d(TAG_HIVE_MAP, "Hive updated: id=$hiveId, data=$payload")
                        editingHive = false
                        operationLoading = false
                        editDialogHive = null
                        refreshHives()
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG_HIVE_MAP, "Failed updating hive $hiveId: ${e.message}", e)
                        editingHive = false
                        operationLoading = false
                        Toast.makeText(context, "Failed to update hive", Toast.LENGTH_SHORT).show()
                    }
            },
            onDelete = { hiveId ->
                deletingHive = true
                operationLoading = true
                db.collection(HIVES_COLLECTION)
                    .document(hiveId)
                    .delete()
                    .addOnSuccessListener {
                        Log.d(TAG_HIVE_MAP, "Hive deleted: id=$hiveId")
                        deletingHive = false
                        operationLoading = false
                        editDialogHive = null
                        refreshHives()
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG_HIVE_MAP, "Failed deleting hive $hiveId: ${e.message}", e)
                        deletingHive = false
                        operationLoading = false
                        Toast.makeText(context, "Failed to delete hive", Toast.LENGTH_SHORT).show()
                    }
            }
        )
    }
}

@Composable
private fun RowHeader() {
    Column(horizontalAlignment = Alignment.Start) {
        HiveMapIllustration(modifier = Modifier.size(56.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Hive Map",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )
        Text(
            text = "Manage hives with long-press add, marker edit/delete, and nearby safety warnings.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.86f)
        )
    }
}

@Composable
private fun HiveEditorDialog(
    title: String,
    initialName: String,
    initialLat: String,
    initialLng: String,
    confirmLabel: String,
    loading: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String, lat: Double, lng: Double) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var latText by remember(initialLat) { mutableStateOf(initialLat) }
    var lngText by remember(initialLng) { mutableStateOf(initialLng) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HoneyTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Hive name",
                    placeholder = "Hive A1",
                    leadingEmoji = "🐝"
                )
                HoneyTextField(
                    value = latText,
                    onValueChange = { latText = it },
                    label = "Latitude",
                    placeholder = "13.1234"
                )
                HoneyTextField(
                    value = lngText,
                    onValueChange = { lngText = it },
                    label = "Longitude",
                    placeholder = "75.1234"
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !loading,
                onClick = {
                    val lat = latText.toDoubleOrNull()
                    val lng = lngText.toDoubleOrNull()
                    if (name.isBlank() || lat == null || lng == null) return@TextButton
                    onConfirm(name.trim(), lat, lng)
                }
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(enabled = !loading, onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun HiveEditDeleteDialog(
    hive: HiveMapItem,
    loading: Boolean,
    onDismiss: () -> Unit,
    onUpdate: (hiveId: String, name: String, lat: Double, lng: Double) -> Unit,
    onDelete: (hiveId: String) -> Unit
) {
    var name by remember(hive.id) { mutableStateOf(hive.name) }
    var latText by remember(hive.id) { mutableStateOf(hive.lat.toString()) }
    var lngText by remember(hive.id) { mutableStateOf(hive.lng.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Hive") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HoneyTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Hive name"
                )
                HoneyTextField(
                    value = latText,
                    onValueChange = { latText = it },
                    label = "Latitude"
                )
                HoneyTextField(
                    value = lngText,
                    onValueChange = { lngText = it },
                    label = "Longitude"
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !loading,
                onClick = {
                    val lat = latText.toDoubleOrNull()
                    val lng = lngText.toDoubleOrNull()
                    if (name.isBlank() || lat == null || lng == null) return@TextButton
                    onUpdate(hive.id, name.trim(), lat, lng)
                }
            ) { Text("Update") }
        },
        dismissButton = {
            TextButton(
                enabled = !loading,
                onClick = { onDelete(hive.id) }
            ) { Text("Delete") }
        }
    )
}

private fun setupMapUi(googleMap: GoogleMap) {
    googleMap.uiSettings.isZoomControlsEnabled = true
    googleMap.uiSettings.isCompassEnabled = true
    googleMap.uiSettings.isMapToolbarEnabled = true
}

private fun fetchUserLocation(context: Context, onResult: (LatLng?) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fusedLocationClient.lastLocation
        .addOnSuccessListener { location ->
            if (location == null) {
                Log.w(TAG_HIVE_MAP, "User location is null.")
                onResult(null)
            } else {
                val latLng = LatLng(location.latitude, location.longitude)
                Log.d(TAG_HIVE_MAP, "User location fetched: $latLng")
                onResult(latLng)
            }
        }
        .addOnFailureListener { e ->
            Log.e(TAG_HIVE_MAP, "Failed to fetch location: ${e.message}", e)
            onResult(null)
        }
}

private fun renderMapData(
    googleMap: GoogleMap,
    hives: List<HiveMapItem>,
    userLocation: LatLng?,
    markerDocIdMap: MutableMap<String, String>,
    notifiedHiveIds: MutableSet<String>,
    context: Context,
    animateCamera: Boolean = true
) {
    googleMap.clear()
    markerDocIdMap.clear()

    hives.forEach { hive ->
        val marker = googleMap.addMarker(
            MarkerOptions()
                .position(LatLng(hive.lat, hive.lng))
                .title(hive.name)
        )
        if (marker != null) {
            markerDocIdMap[marker.id] = hive.id
        }
    }

    if (userLocation != null) {
        googleMap.addMarker(
            MarkerOptions()
                .position(userLocation)
                .title("You are here")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        )

        googleMap.addCircle(
            CircleOptions()
                .center(userLocation)
                .radius(NEARBY_RADIUS_METERS)
                .strokeWidth(4f)
                .strokeColor(0xFF2E7D32.toInt())
                .fillColor(0x332E7D32)
        )

        hives.forEach { hive ->
            if (hive.id in notifiedHiveIds) return@forEach
            val distance = FloatArray(1)
            Location.distanceBetween(
                userLocation.latitude,
                userLocation.longitude,
                hive.lat,
                hive.lng,
                distance
            )
            if (distance[0] <= NEARBY_RADIUS_METERS) {
                notifiedHiveIds += hive.id
                val msg = "Nearby hive (${hive.name}) within 2km. Spray carefully."
                Log.w(TAG_HIVE_MAP, msg)
                showNotification(context, msg)
            }
        }
    }

    if (!animateCamera) return

    when {
        hives.isNotEmpty() -> {
            val boundsBuilder = LatLngBounds.Builder()
            hives.forEach { boundsBuilder.include(LatLng(it.lat, it.lng)) }
            userLocation?.let { boundsBuilder.include(it) }
            val bounds = boundsBuilder.build()
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 120))
        }
        userLocation != null -> {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 13f))
        }
        else -> {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_FALLBACK_CENTER, DEFAULT_FALLBACK_ZOOM))
        }
    }

    Log.d(TAG_HIVE_MAP, "Rendered markers=${hives.size}, userLocation=$userLocation")
}

private fun parseHiveDoc(docId: String, doc: DocumentSnapshot): HiveMapItem? {
    val lat = doc.get("lat").toDoubleOrNullSafe() ?: return null
    val lng = doc.get("lng").toDoubleOrNullSafe() ?: return null
    if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null

    val name = doc.getString("name")?.takeIf { it.isNotBlank() } ?: "Hive"
    return HiveMapItem(id = docId, name = name, lat = lat, lng = lng)
}

private fun Any?.toDoubleOrNullSafe(): Double? {
    return when (this) {
        is Double -> this
        is Long -> this.toDouble()
        is Int -> this.toDouble()
        is Number -> this.toDouble()
        is String -> this.toDoubleOrNull()
        else -> null
    }
}

private data class HiveMapItem(
    val id: String,
    val name: String,
    val lat: Double,
    val lng: Double
)

private const val TAG_HIVE_MAP = "HiveMapScreen"
private const val HIVES_COLLECTION = "hives"
private const val NEARBY_RADIUS_METERS = 2000.0
private val DEFAULT_FALLBACK_CENTER = LatLng(13.35, 75.58)
private const val DEFAULT_FALLBACK_ZOOM = 12f

