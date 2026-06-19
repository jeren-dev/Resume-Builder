package com.example.resumebuilder

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class SplashScreenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF00E5FF),      // Vibrant Cyan
                    secondary = Color(0xFF00E676),    // Bright Glassy Green
                    background = Color(0xFF070B19)    // Midnight Base Canvas
                )
            ) {
                SplashScreenUI()
            }
        }
    }

    @Composable
    fun SplashScreenUI() {
        val scale = remember { Animatable(0f) }

        val CyberGradient = Brush.linearGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF00E676)))
        val BackgroundGradient = Brush.verticalGradient(colors = listOf(Color(0xFF070B19), Color(0xFF0F2027)))

        LaunchedEffect(Unit) {
            // Animate scale factor smoothly on app mount
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(1200) // Slightly smoother cinematic curve
            )

            // Hold display window state for user engagement
            delay(2500)

            val db = DBHelper(this@SplashScreenActivity)

            if (db.checkLogin()) {
                startActivity(Intent(this@SplashScreenActivity, HomeActivity::class.java))
            } else {
                startActivity(Intent(this@SplashScreenActivity, LoginActivity::class.java))
            }

            finish()
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
            // Immersive Master Background Frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundGradient),
                contentAlignment = Alignment.Center
            ) {
                // Strategic Ambient Glass Blur Nodes for Premium Deep Dimension Lighting
                Box(modifier = Modifier.size(280.dp).offset((-40).dp, (-60).dp).blur(120.dp).background(Color(0xFF00E5FF).copy(alpha = 0.15f), CircleShape))
                Box(modifier = Modifier.size(280.dp).offset(60.dp, 80.dp).blur(120.dp).background(Color(0xFF00E676).copy(alpha = 0.12f), CircleShape))

                // Core Brand Typography Container Panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            alpha = scale.value
                        },
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "RESUME BUILDER",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 4.sp,
                            brush = CyberGradient,
                            fontSize = 32.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Create Professional Resume",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.5.sp,
                            fontSize = 14.sp
                        )
                    )
                }
            }
        }
    }
}