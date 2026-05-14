package com.example.madhu_siri.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.madhu_siri.ui.components.AnimatedScreenContent
import com.example.madhu_siri.ui.components.BeeHealthIllustration
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.HoneyGradientButton
import com.example.madhu_siri.ui.components.HoneyTextField
import com.example.madhu_siri.ui.components.LoadingOverlay
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

data class BeeHealthLog(
    val hive: String = "",
    val honey: String = "",
    val time: Long = 0L
)

@Composable
fun BeeHealthScreen(navController: NavController) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var hive by remember { mutableStateOf("") }
    var honey by remember { mutableStateOf("") }

    var saving by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var logs by remember { mutableStateOf(listOf<BeeHealthLog>()) }

    fun refreshLogs() {
        loading = true
        Log.d(TAG_BEE_HEALTH, "Refreshing health logs...")
        db.collection("health")
            .orderBy("time", Query.Direction.DESCENDING)
            .limit(30)
            .get()
            .addOnSuccessListener { result ->
                logs = result.documents.mapNotNull { doc ->
                    val hiveValue = doc.getString("hive") ?: return@mapNotNull null
                    val honeyValue = doc.getString("honey") ?: ""
                    val timeValue = doc.getLong("time") ?: 0L
                    BeeHealthLog(hive = hiveValue, honey = honeyValue, time = timeValue)
                }
                loading = false
                Log.d(TAG_BEE_HEALTH, "Health logs loaded count=${logs.size}")
            }
            .addOnFailureListener { e ->
                Log.e(TAG_BEE_HEALTH, "Failed loading health logs: ${e.message}", e)
                loading = false
                Toast.makeText(context, "Couldn't load health logs", Toast.LENGTH_SHORT).show()
            }
    }

    LaunchedEffect(Unit) { refreshLogs() }

    HoneyGardenBackground(modifier = Modifier.fillMaxSize()) {
        LoadingOverlay(loading || saving, message = if (saving) "Saving health log..." else "Loading health logs...")

        AnimatedScreenContent {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Column(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BeeHealthIllustration(modifier = Modifier.padding(top = 4.dp))
                    Text(
                        text = "Bee Health",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Log hive condition and honey production to track patterns over time.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.86f)
                    )

                    Surface(
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        shadowElevation = 10.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HoneyTextField(
                                value = hive,
                                onValueChange = { hive = it },
                                label = "Hive condition",
                                placeholder = "Healthy / Weak / Needs attention…",
                                leadingEmoji = "🏚️"
                            )

                            HoneyTextField(
                                value = honey,
                                onValueChange = { honey = it },
                                label = "Honey production",
                                placeholder = "e.g. 2.5 liters",
                                leadingEmoji = "🍯"
                            )

                            HoneyGradientButton(
                                text = "Save log",
                                modifier = Modifier.fillMaxWidth(),
                                loading = saving,
                                onClick = saveClick@{
                                    val hiveTrimmed = hive.trim()
                                    val honeyTrimmed = honey.trim()
                                    if (hiveTrimmed.isBlank() || honeyTrimmed.isBlank()) {
                                        Toast.makeText(context, "Please fill both fields", Toast.LENGTH_SHORT).show()
                                        return@saveClick
                                    }

                                    saving = true
                                    val data = hashMapOf(
                                        "hive" to hiveTrimmed,
                                        "honey" to honeyTrimmed,
                                        "time" to System.currentTimeMillis()
                                    )
                                    Log.d(TAG_BEE_HEALTH, "Saving health log payload=$data")

                                    db.collection("health").add(data)
                                        .addOnSuccessListener {
                                            saving = false
                                            Toast.makeText(context, "Saved!", Toast.LENGTH_SHORT).show()
                                            hive = ""
                                            honey = ""
                                            refreshLogs()
                                        }
                                        .addOnFailureListener { e ->
                                            Log.e(TAG_BEE_HEALTH, "Failed saving health log: ${e.message}", e)
                                            saving = false
                                            Toast.makeText(context, "Failed to save", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            )
                        }
                    }

                    Text(
                        text = "Recent logs",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(logs) { log ->
                            Surface(
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                shadowElevation = 6.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Hive: ${log.hive}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Honey: ${log.honey}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.86f)
                                    )
                                    Text(
                                        text = "Time: ${log.time}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val TAG_BEE_HEALTH = "BeeHealthScreen"

