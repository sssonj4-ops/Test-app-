package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LedAmber
import com.example.ui.theme.LedCyan
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun SplashScreen(onSkip: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val brandAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        brandAlpha.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(2100, easing = FastOutSlowInEasing))
    }

    val infinite = rememberInfiniteTransition(label = "splashOptical")
    val cyanGlow by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(720), RepeatMode.Reverse),
        label = "cyanGlow"
    )
    val amberGlow by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(720), RepeatMode.Reverse),
        label = "amberGlow"
    )
    val beamSweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart),
        label = "beamSweep"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF070B12), Color(0xFF030508))
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSkip
            )
            .testTag("splash_screen")
    ) {
        // Automotive Optical Light Sweep Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h * 0.47f

            // Ambient Left Cyan & Right Amber showroom glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LedCyan.copy(alpha = 0.24f * cyanGlow), Color.Transparent),
                    center = Offset(w * 0.12f, cy),
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = Offset(w * 0.12f, cy)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LedAmber.copy(alpha = 0.24f * amberGlow), Color.Transparent),
                    center = Offset(w * 0.88f, cy),
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = Offset(w * 0.88f, cy)
            )

            // Signature Automotive Horizon Light Bar (taillight laser sweep)
            val barY = cy + 68.dp.toPx()
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        LedCyan.copy(alpha = 0.55f * cyanGlow),
                        Color.White.copy(alpha = 0.65f),
                        LedAmber.copy(alpha = 0.55f * amberGlow),
                        Color.Transparent
                    )
                ),
                start = Offset(w * 0.10f, barY),
                end = Offset(w * 0.90f, barY),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )

            // Moving specular glint along the light bar
            val sweepX = w * (0.14f + 0.72f * beamSweep)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.9f), LedCyan.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(sweepX, barY),
                    radius = 28.dp.toPx()
                ),
                radius = 28.dp.toPx(),
                center = Offset(sweepX, barY)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(brandAlpha.value)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle Motorsport Edition Pill
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(99.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "SMART LED CONTROLLER · ESP-07",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(LedCyan.copy(alpha = cyanGlow))
                )
                Text(
                    text = "MAHZ",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 56.sp,
                    letterSpacing = 8.sp,
                    color = Color(0xFFF8FAFC)
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(LedAmber.copy(alpha = amberGlow))
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "برای خاص بودن",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFCBD5E1),
                letterSpacing = 0.6.sp
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(164.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xFF161E2E))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value)
                        .height(4.dp)
                        .background(Brush.horizontalGradient(listOf(LedCyan, LedAmber)))
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "برای ورود سریع لمس کنید",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
            )
        }
    }
}
