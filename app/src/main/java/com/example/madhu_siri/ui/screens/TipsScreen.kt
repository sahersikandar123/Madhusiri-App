package com.example.madhu_siri.ui.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.madhu_siri.ui.components.AnimatedScreenContent
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.TipsIllustration
import com.example.madhu_siri.ui.components.HoneyTextField
import com.example.madhu_siri.ui.components.FeatureCard
import com.example.madhu_siri.ui.components.HoneyGradientButton
import com.example.madhu_siri.ui.theme.HoneyYellow

@Composable
fun TipsScreen(navController: NavController) {
    val tips = listOf(
        "Avoid spraying near hive entrances—use AI safety check when unsure.",
        "Keep fresh water close to the hives to reduce foraging stress.",
        "Inspect hives regularly for early signs of pests or weakness.",
        "Spray during calmer hours when bees are less active.",
        "Use bee-friendly practices and document changes in Bee Health."
    )
    val tipIcons = listOf("🌿", "💧", "🧰", "🌤️", "📒")

    HoneyGardenBackground(modifier = Modifier.fillMaxSize()) {
        AnimatedScreenContent {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Column(
                    modifier = Modifier.align(Alignment.TopStart).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TipsIllustration()
                    Text(
                        text = "Bee-Friendly Tips",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Simple habits that help bees thrive while you manage your farm.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.86f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(tips.size) { index ->
                            Surface(
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                shadowElevation = 8.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${tipIcons.getOrNull(index) ?: "🌼"} Tip ${index + 1}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = tips[index],
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF5D4037)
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

