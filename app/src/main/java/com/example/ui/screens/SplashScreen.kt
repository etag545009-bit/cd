package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CropCardBorder
import com.example.ui.theme.CropGreenAccent
import com.example.ui.theme.CropGreenDark
import com.example.ui.theme.CropGreenLight
import com.example.ui.theme.CropGreenPrimary
import com.example.ui.theme.CropSurface
import com.example.ui.theme.CropTextMuted
import com.example.ui.theme.CropTextPrimary
import com.example.ui.theme.CropTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.55f) }
    val contentAlpha = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }
    var currentStep by remember { mutableIntStateOf(0) }

    val bootSteps = remember {
        listOf(
            "Booting Crop Doctor engine...",
            "Loading offline SQLite crop library...",
            "Initializing Firebase Sync & Gemini AI..."
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "SplashPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        launch {
            contentAlpha.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 550)
            )
        }
        launch {
            progressAnim.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 2900, easing = FastOutSlowInEasing)
            )
        }

        // Exact 3-second staged booting initialization
        currentStep = 0
        delay(950L)
        currentStep = 1
        delay(1000L)
        currentStep = 2
        delay(1050L)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEAF6EE),
                        Color(0xFFF6FAF8),
                        Color(0xFFFFFFFF)
                    )
                )
            )
    ) {
        // Subtle scenic top backdrop
        Image(
            painter = painterResource(id = R.drawable.img_farm_hero_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .alpha(0.22f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Center Animated Logo & Brand
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(contentAlpha.value)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(144.dp)
                ) {
                    // Outer pulsing halo
                    Box(
                        modifier = Modifier
                            .size(134.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(CropGreenAccent.copy(alpha = 0.16f))
                    )
                    // Inner crisp card circle
                    Surface(
                        shape = CircleShape,
                        color = CropSurface,
                        shadowElevation = 6.dp,
                        border = BorderStroke(2.dp, CropGreenLight),
                        modifier = Modifier
                            .size(108.dp)
                            .scale(logoScale.value)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.crop_doctor_official_logo),
                                contentDescription = "Crop Doctor Logo",
                                modifier = Modifier
                                    .size(76.dp)
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Crop Doctor",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CropGreenDark,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Grow Better, Harvest More",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = CropTextSecondary
                )
            }

            // Bottom Step-by-Step Booting / Initialization Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CropSurface,
                border = BorderStroke(1.dp, CropCardBorder),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(contentAlpha.value)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedContent(
                            targetState = bootSteps[currentStep],
                            label = "BootStepText"
                        ) { stepText ->
                            Text(
                                text = stepText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CropTextPrimary
                            )
                        }
                        Text(
                            text = "${(progressAnim.value * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CropGreenPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { progressAnim.value },
                        color = CropGreenPrimary,
                        trackColor = CropGreenLight,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val labels = listOf(
                            "Local Database & Knowledge Cache",
                            "Cloud Sync & App Check Security",
                            "Gemini AI Plant Pathologist"
                        )
                        labels.forEachIndexed { index, label ->
                            val isDone = currentStep > index || progressAnim.value >= 0.98f
                            val isActive = currentStep == index && !isDone
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = when {
                                        isDone -> CropGreenPrimary
                                        isActive -> CropGreenAccent
                                        else -> CropTextMuted
                                    },
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isActive || isDone) FontWeight.Medium else FontWeight.Normal,
                                    color = if (isActive || isDone) CropTextPrimary else CropTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
