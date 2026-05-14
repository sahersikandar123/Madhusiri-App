package com.example.madhu_siri.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.madhu_siri.AiHelper
import com.example.madhu_siri.showNotification
import com.example.madhu_siri.ui.components.AnimatedScreenContent
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.HoneyGradientButton
import com.example.madhu_siri.ui.components.HoneyTextField
import com.example.madhu_siri.ui.components.LoadingOverlay
import com.example.madhu_siri.ui.components.SprayAlertIllustration
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

@Composable
fun SprayAlertScreen(navController: NavController) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var pesticide by remember { mutableStateOf("") }
    var aiResult by remember { mutableStateOf("") }
    var aiLoading by remember { mutableStateOf(false) }
    var alertLoading by remember { mutableStateOf(false) }
    var alertsLoading by remember { mutableStateOf(true) }
    var alertSent by remember { mutableStateOf(false) }
    var recentAlerts by remember { mutableStateOf(listOf<SprayAlertItem>()) }

    fun refreshAlerts() {
        alertsLoading = true
        db.collection(ALERTS_COLLECTION)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(20)
            .get()
            .addOnSuccessListener { result ->
                recentAlerts = result.documents.mapNotNull { doc ->
                    val msg = doc.getString("message") ?: return@mapNotNull null
                    val pesticideName = doc.getString("pesticide").orEmpty()
                    val ts = doc.getLong("timestamp") ?: 0L
                    SprayAlertItem(
                        id = doc.id,
                        message = msg,
                        pesticide = pesticideName,
                        timestamp = ts
                    )
                }
                Log.d(TAG_SPRAY_ALERT, "Loaded recent alerts count=${recentAlerts.size}")
                alertsLoading = false
            }
            .addOnFailureListener { e ->
                Log.e(TAG_SPRAY_ALERT, "Failed to load alerts: ${e.message}", e)
                alertsLoading = false
            }
    }

    LaunchedEffect(Unit) {
        refreshAlerts()
    }

    HoneyGardenBackground(modifier = Modifier.fillMaxSize()) {
        LoadingOverlay(
            loading = aiLoading || alertLoading || alertsLoading,
            message = when {
                aiLoading -> "Checking pesticide safety..."
                alertLoading -> "Sending spray alert..."
                else -> "Loading recent alerts..."
            }
        )

        AnimatedScreenContent {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Column(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SprayAlertIllustration(modifier = Modifier.padding(top = 4.dp))
                    Text(
                        text = "Spray Alert",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Check pesticide safety for bees and notify nearby hives.",
                        color = Color.White.copy(alpha = 0.86f),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        shadowElevation = 10.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HoneyTextField(
                                value = pesticide,
                                onValueChange = { pesticide = it },
                                label = "Pesticide name",
                                placeholder = "Example: Neem oil",
                                leadingEmoji = "🧴",
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                HoneyGradientButton(
                                    text = "Spraying Today",
                                    modifier = Modifier.weight(1f),
                                    loading = alertLoading,
                                    onClick = {
                                        val trimmed = pesticide.trim()
                                        alertLoading = true
                                        val alert = hashMapOf(
                                            "message" to "Spraying Today${if (trimmed.isNotBlank()) ": $trimmed" else ""}",
                                            "pesticide" to trimmed,
                                            "severity" to "high",
                                            "source" to "manual",
                                            "timestamp" to System.currentTimeMillis()
                                        )
                                        Log.d(TAG_SPRAY_ALERT, "Creating alert payload=$alert")
                                        db.collection("alerts").add(alert)
                                            .addOnSuccessListener {
                                                alertSent = true
                                                alertLoading = false
                                                Toast.makeText(context, "Alert sent!", Toast.LENGTH_SHORT).show()
                                                showNotification(context, "Spraying Today! Close hives 🐝")
                                                refreshAlerts()
                                            }
                                            .addOnFailureListener { e ->
                                                alertLoading = false
                                                Log.e(TAG_SPRAY_ALERT, "Failed sending alert: ${e.message}", e)
                                                Toast.makeText(context, "Failed to send alert", Toast.LENGTH_SHORT).show()
                                            }
                                    }
                                )
                            }

                            HoneyGradientButton(
                                text = "Check Bee Safety",
                                modifier = Modifier.fillMaxWidth(),
                                loading = aiLoading,
                                onClick = aiClick@{
                                    val trimmed = pesticide.trim()
                                    if (trimmed.isEmpty()) {
                                        Toast.makeText(context, "Enter a pesticide name first", Toast.LENGTH_SHORT).show()
                                        return@aiClick
                                    }

                                    aiLoading = true
                                    aiResult = ""

                                    AiHelper.checkPesticideSafety(trimmed) { result ->
                                        aiResult = result
                                        aiLoading = false
                                    }
                                }
                            )

                            if (aiResult.isNotBlank()) {
                                Text(
                                    text = "AI Result:\n$aiResult",
                                    color = Color.Black,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (alertSent) {
                                Text(
                                    text = "✅ Alert Sent!",
                                    color = Color(0xFFB9F6CA),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Text(
                        text = "Recent Alerts",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(recentAlerts) { alert ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                shadowElevation = 6.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = alert.message,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.Black
                                    )
                                    if (alert.pesticide.isNotBlank()) {
                                        Text(
                                            text = "Pesticide: ${alert.pesticide}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private data class SprayAlertItem(
    val id: String,
    val message: String,
    val pesticide: String,
    val timestamp: Long
)

private const val TAG_SPRAY_ALERT = "SprayAlertScreen"
private const val ALERTS_COLLECTION = "alerts"

