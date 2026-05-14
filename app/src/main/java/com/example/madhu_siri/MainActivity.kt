package com.example.madhu_siri
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import androidx.compose.ui.viewinterop.AndroidView
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.madhu_siri.ui.theme.MadhusiriTheme
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.google.firebase.messaging.FirebaseMessaging
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.location.LocationServices
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Toast.makeText(this, "TEST LOG WORKING", Toast.LENGTH_LONG).show()
        Log.d("AiHelper", "TEST LOG WORKING")
        AiHelper.testModels(BuildConfig.GEMINI_API_KEY)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }
        FirebaseMessaging.getInstance().token.addOnCompleteListener {
            if (it.isSuccessful) {
                val token = it.result
                println("FCM Token: $token")
            }
        }
        enableEdgeToEdge()

        setContent {
            MadhusiriTheme {
                com.example.madhu_siri.ui.navigation.AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(navController)
        }
        composable("home") {
            HomeScreen(navController)
        }
        composable("map") {
            HiveMapScreen(navController)
        }

        composable("spray") {
            SprayScreen(navController)
        }

        composable("health") {
            HealthScreen()
        }

        composable("tips") {
            TipsScreen(navController)
        }
        composable("viewHealth") {
            ViewHealthScreen(navController)
        }

    }
}

@Composable
fun HomeScreen(navController: NavController) {

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Madhu-Siri 🌼", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { navController.navigate("spray") }) {
            Text("Spray Alert")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(onClick = { navController.navigate("health") }) {
            Text("Bee Health")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(onClick = { navController.navigate("tips") }) {
            Text("Tips")
        }
        Button(
            onClick = { navController.navigate("viewHealth") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Health Data")
        }
        Button(
            onClick = { navController.navigate("map") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hive Map")
        }
    }
}

@Composable
fun SprayScreen(navController: NavController) {

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    var alertSent by remember { mutableStateOf(false) }

    var pesticide by remember { mutableStateOf("") }
    var aiResult by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Spray Alert")

        Spacer(modifier = Modifier.height(20.dp))
        TextField(
            value = pesticide,
            onValueChange = { pesticide = it },
            label = { Text("Enter Pesticide Name") }
        )

        Button(onClick = {
            val alert = hashMapOf(
                "message" to "Spraying Today",
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("alerts").add(alert)
                .addOnSuccessListener {
                    Toast.makeText(context, "Alert Sent!", Toast.LENGTH_SHORT).show()
                    alertSent = true

                    showNotification(context, "Spraying Today! Close hives 🐝")
                }

        }) {
            Text("Spraying Today")
        }
        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {

            if (pesticide.isNotEmpty()) {

                loading = true
                aiResult = ""

                AiHelper.checkPesticideSafety(pesticide) { result ->
                    aiResult = result
                    loading = false
                }
            }

        }) {
            Text("Check AI Safety")
        }

        if (loading) {
            Text("⏳ Checking AI...")
        }
        if (aiResult.isNotEmpty()) {
            Text("AI Result:\n$aiResult")
        }

        if (alertSent) {
            Text("✅ Alert Sent!")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { navController.navigate("home") }) {
            Text("Back")
        }
    }
}

@Composable
fun HealthScreen() {

    var hive by remember { mutableStateOf("") }
    var honey by remember { mutableStateOf("") }

    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {

        Text("Bee Health Log")

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = hive,
            onValueChange = { hive = it },
            label = { Text("Hive Condition") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = honey,
            onValueChange = { honey = it },
            label = { Text("Honey Production") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            val data = hashMapOf(
                "hive" to hive,
                "honey" to honey,
                "time" to System.currentTimeMillis()
            )

            db.collection("health").add(data)
                .addOnSuccessListener {
                    Toast.makeText(context, "Saved!", Toast.LENGTH_SHORT).show()
                }
        }) {
            Text("Save")
        }
    }
}

@Composable
fun TipsScreen(navController: NavController) {

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("Beekeeping Tips")

        Spacer(modifier = Modifier.height(10.dp))

        Text("• Avoid spraying in morning")
        Text("• Keep water near hives")
        Text("• Check hive regularly")

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { navController.navigate("home") }) {
            Text("Back")
        }
    }
}
@Composable
fun LoginScreen(navController: NavController) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Login", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Enter all fields", Toast.LENGTH_SHORT).show()
                return@Button
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                        navController.navigate("home")
                    } else {
                        Toast.makeText(context, "Login Failed", Toast.LENGTH_SHORT).show()
                    }
                }

        }) {
            Text("Login")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(onClick = {
            // create account
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(context, "Account Created", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Signup Failed", Toast.LENGTH_SHORT).show()
                    }
                }
        }) {
            Text("Create Account")
        }
    }
}
@Composable
fun ViewHealthScreen(navController: NavController) {

    val db = FirebaseFirestore.getInstance()
    var healthList by remember { mutableStateOf(listOf<Map<String, Any>>()) }

    LaunchedEffect(Unit) {
        db.collection("health")
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { it.data }
                healthList = list
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Health Records", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn {
            items(healthList) { item ->
                Text("Hive: ${item["hive"]}")
                Text("Honey: ${item["honey"]}")
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { navController.navigate("home") }) {
            Text("Back")
        }
    }
}

@Composable
fun HiveMapScreen(navController: NavController) {

    Column(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            modifier = Modifier.weight(1f),
            factory = { ctx ->

                MapView(ctx).apply {
                    onCreate(null)
                    onResume()

                    getMapAsync { googleMap ->

                        val db = FirebaseFirestore.getInstance()

                        val fusedLocationClient =
                            LocationServices.getFusedLocationProviderClient(ctx)

                        val permission = androidx.core.content.ContextCompat.checkSelfPermission(
                            ctx,
                            android.Manifest.permission.ACCESS_FINE_LOCATION
                        )

                        if (permission == android.content.pm.PackageManager.PERMISSION_GRANTED) {

                            fusedLocationClient.lastLocation.addOnSuccessListener { location ->

                                if (location != null) {

                                    val userLat = location.latitude
                                    val userLng = location.longitude

                                    db.collection("hives")
                                        .get()
                                        .addOnSuccessListener { result ->

                                            for (doc in result) {

                                                val lat = doc.getDouble("lat") ?: continue
                                                val lng = doc.getDouble("lng") ?: continue
                                                val name = doc.getString("name") ?: "Hive"

                                                val position = LatLng(lat, lng)

                                                // Add marker
                                                googleMap.addMarker(
                                                    MarkerOptions()
                                                        .position(position)
                                                        .title(name)
                                                )

                                                // Distance check
                                                val distance = FloatArray(1)
                                                android.location.Location.distanceBetween(
                                                    userLat, userLng,
                                                    lat, lng,
                                                    distance
                                                )

                                                if (distance[0] < 2000) {
                                                    showNotification(
                                                        ctx,
                                                        "⚠️ Hive nearby! Be careful with spraying"
                                                    )
                                                }
                                            }

                                            // Move camera to user
                                            googleMap.moveCamera(
                                                CameraUpdateFactory.newLatLngZoom(
                                                    LatLng(userLat, userLng),
                                                    14f
                                                )
                                            )
                                        }
                                }
                            }

                        } else {
                            showNotification(ctx, "Location permission not granted")
                        }
                    }
                }
            }
        )

        Button(
            onClick = { navController.navigate("home") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}
fun showNotification(context: android.content.Context, message: String) {

    val channelId = "alert_channel"

    val manager = context.getSystemService(android.app.NotificationManager::class.java)

    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        val channel = android.app.NotificationChannel(
            channelId,
            "Alerts",
            android.app.NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)
    }

    val notification = androidx.core.app.NotificationCompat.Builder(context, channelId)
        .setContentTitle("🚨 Spray Alert")
        .setContentText(message)
        .setSmallIcon(android.R.drawable.ic_dialog_alert)
        .build()

    manager.notify(1, notification)
}

fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val results = FloatArray(1)
    android.location.Location.distanceBetween(lat1, lon1, lat2, lon2, results)
    return (results[0] / 1000).toDouble()
}