package com.example.madhu_siri.ui.screens
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.madhu_siri.ui.components.AnimatedScreenContent
import com.example.madhu_siri.ui.components.BeeHealthIllustration
import com.example.madhu_siri.ui.components.FeatureCard
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.HiveMapIllustration
import com.example.madhu_siri.ui.components.SprayAlertIllustration
import com.example.madhu_siri.ui.components.TipsIllustration
import com.example.madhu_siri.ui.navigation.Routes
import androidx.compose.foundation.layout.height
import okio.blackholeSink

@Composable
fun DashboardScreen(navController: NavController) {
    HoneyGardenBackground(modifier = Modifier.fillMaxSize()) {
        AnimatedScreenContent {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                Column(
                    modifier = Modifier.align(Alignment.TopCenter),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Madhu-Siri",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Your honey dashboard for safer spraying and healthier hives.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black.copy(alpha = 0.86f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    val cards = listOf(
                        DashboardCard(
                            title = "Spray Alert",
                            subtitle = "Check pesticides and notify nearby hives",
                            route = Routes.SprayAlert,
                            illustration = { SprayAlertIllustration() }
                        ),
                        DashboardCard(
                            title = "Hive Map",
                            subtitle = "See nearby hives and stay cautious",
                            route = Routes.HiveMap,
                            illustration = { HiveMapIllustration() }
                        ),
                        DashboardCard(
                            title = "Bee Health",
                            subtitle = "Log hive conditions and honey production",
                            route = Routes.BeeHealth,
                            illustration = { BeeHealthIllustration() }
                        ),
                        DashboardCard(
                            title = "Tips",
                            subtitle = "Bee-friendly practices that work",
                            route = Routes.Tips,
                            illustration = { TipsIllustration() }
                        )
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 170.dp),
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 10.dp)
                    ) {
                        items(cards.size) { index ->
                            val c = cards[index]
                            FeatureCard(
                                title = c.title,
                                subtitle = c.subtitle,
                                onClick = { navController.navigate(c.route) },
                                illustration = c.illustration
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class DashboardCard(
    val title: String,
    val subtitle: String,
    val route: String,
    val illustration: @Composable () -> Unit
)

