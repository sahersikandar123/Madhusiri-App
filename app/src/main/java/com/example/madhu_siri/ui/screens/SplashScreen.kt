package com.example.madhu_siri.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import com.example.madhu_siri.ui.components.BeeHealthIllustration
import com.example.madhu_siri.ui.components.HoneyGardenBackground
import com.example.madhu_siri.ui.components.HoneyGradientButton
import com.example.madhu_siri.ui.navigation.Routes
import com.example.madhu_siri.ui.theme.HoneyYellow
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(Unit) {
        delay(1600)
        navController.navigate(Routes.Auth) {
            popUpTo(Routes.Splash) { inclusive = true }
            launchSingleTop = true
        }
    }

    val transition = rememberInfiniteTransition(label = "splashPulse")
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    HoneyGardenBackground(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(Modifier.fillMaxSize().padding(20.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BeeHealthIllustration(modifier = Modifier.size(74.dp))

                Spacer(modifier = Modifier.padding(4.dp))

                Text(
                    text = "Madhu-Siri",
                    style = androidx.compose.material3.MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "Bee-friendly agriculture insights",
                    color = Color.White.copy(alpha = 0.86f),
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.padding(16.dp))

                CircularProgressIndicator(
                    color = HoneyYellow,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
    }
}

