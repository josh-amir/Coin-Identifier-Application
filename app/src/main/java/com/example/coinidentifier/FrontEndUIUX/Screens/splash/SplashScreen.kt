package com.example.coinidentifier.FrontEndUIUX.Screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinDarkOlive
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onAnimationFinished: () -> Unit) {
    // Animation Variables
    val rotationAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }

    // Trigger Animation
    LaunchedEffect(Unit) {
        // 1. Fade in and Scale Up
        alphaAnim.animateTo(1f, animationSpec = tween(1000))
        scaleAnim.animateTo(1f, animationSpec = tween(1000, easing = FastOutSlowInEasing))

        // 2. Flip/Spin the Coin (3 full rotations)
        rotationAnim.animateTo(
            targetValue = 1080f, // 360 * 3
            animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing)
        )

        // 3. Pause briefly to show the name, then navigate
        delay(800)
        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CoinDarkOlive),
        contentAlignment = Alignment.Center
    ) {
        // We use a Column to put the Coin ABOVE the Text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                alpha = alphaAnim.value // Fade in everything (Coin + Text) together
            }
        ) {
            // --- THE COIN ---
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer {
                        rotationY = rotationAnim.value
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        cameraDistance = 12f * density
                    }
                    .shadow(30.dp, CircleShape, spotColor = CoinGold)
                    .clip(CircleShape)
                    .background(CoinGold),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .border(4.dp, Color(0xFFB8860B), CircleShape)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "₱",
                        fontSize = 100.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF705000)
                    )
                }
            }

            // --- THE APP NAME ---
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Sinsilyo",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = CoinGold,
                letterSpacing = 2.sp
            )

            Text(
                text = "Coin Detector App",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}