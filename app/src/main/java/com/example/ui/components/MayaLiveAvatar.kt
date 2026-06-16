package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import com.example.ui.viewmodel.MayaState
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MayaLiveAvatar(
    mayaState: MayaState,
    emotion: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_anim")

    // Slow and steady breathing scale animation (4-second cycle)
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    // Holographic grid rotation
    val hudRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hud_rotation"
    )

    // Pulsate multiplier for glow states (reactive to speaker output)
    val speakVolumePulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(180, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speak_volume"
    )

    // Glowing circle size reacting to state
    val outerGlowSize by animateFloatAsState(
        targetValue = when (mayaState) {
            MayaState.LISTENING -> 220f
            MayaState.THINKING -> 205f
            MayaState.SPEAKING -> 230f * speakVolumePulse
            MayaState.IDLE -> 190f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "outer_glow"
    )

    // Eyes tracking blinking toggle (automatically flashes eyelids shut every few seconds)
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(key1 = Unit) {
        while (true) {
            delay((2000..6000).random().toLong())
            isBlinking = true
            delay(120)
            isBlinking = false
        }
    }

    Box(
        modifier = modifier
            .size(310.dp)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {

        // 1. NEON HOLOGRAPHIC BACKGROUND GRID & ORBITS
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension / 2.3f

            // Holographic matrix rotation
            rotate(hudRotation, pivot = center) {
                // Drawing outer boundary tech HUD rings
                drawCircle(
                    color = CyberPurple.copy(alpha = 0.25f),
                    radius = baseRadius + 15f,
                    style = Stroke(width = 1f, pathEffect = null)
                )

                drawCircle(
                    color = CyberCyan.copy(alpha = 0.35f),
                    radius = baseRadius - 5f,
                    style = Stroke(width = 2f, pathEffect = null)
                )

                // Holographic Tech tick lines
                for (angle in 0 until 360 step 30) {
                    val angleRad = Math.toRadians(angle.toDouble())
                    val startX = center.x + (baseRadius - 15f) * cos(angleRad).toFloat()
                    val startY = center.y + (baseRadius - 15f) * sin(angleRad).toFloat()
                    val endX = center.x + (baseRadius - 5f) * cos(angleRad).toFloat()
                    val endY = center.y + (baseRadius - 5f) * sin(angleRad).toFloat()
                    drawLine(
                        color = when (mayaState) {
                            MayaState.LISTENING -> CyberCyan.copy(alpha = 0.8f)
                            MayaState.THINKING -> NeonPink.copy(alpha = 0.8f)
                            MayaState.SPEAKING -> BrightPurple.copy(alpha = 0.9f)
                            MayaState.IDLE -> BorderPurple.copy(alpha = 0.5f)
                        },
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = 3f
                    )
                }
            }

            // Draw fluctuating concentric rings or particles depending on state
            if (mayaState == MayaState.THINKING) {
                // Floating particle rings around head
                for (p in 0..5) {
                    val pAngleRad = Math.toRadians((hudRotation * 2.5f + (p * 60)).toDouble())
                    val pX = center.x + (baseRadius + 22f) * cos(pAngleRad).toFloat()
                    val pY = center.y + (baseRadius + 22f) * sin(pAngleRad).toFloat()
                    drawCircle(
                        color = BrightPurple,
                        radius = 8f,
                        center = Offset(pX, pY)
                    )
                }
            }
        }

        // 2. GLOWING RADIAL GRADIENT BACKDROP UNDER AVATAR
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            when (mayaState) {
                                MayaState.LISTENING -> CyberCyan.copy(alpha = 0.45f)
                                MayaState.THINKING -> NeonPink.copy(alpha = 0.45f)
                                MayaState.SPEAKING -> BrightPurple.copy(alpha = 0.55f)
                                MayaState.IDLE -> SpaceDark
                            },
                            Color.Transparent
                        )
                    )
                )
        )

        // 3. MAIN ILLUSTRATED CHAR AVATAR WITH BREATHING SCALE
        Box(
            modifier = Modifier
                .size(220.dp)
                .scale(breathingScale)
                .clip(CircleShape)
                .border(
                    width = 4.dp,
                    brush = Brush.linearGradient(
                        colors = when (mayaState) {
                            MayaState.LISTENING -> listOf(CyberCyan, CyberPurple)
                            MayaState.THINKING -> listOf(NeonPink, CyberPurple)
                            MayaState.SPEAKING -> listOf(BrightPurple, NeonPink)
                            MayaState.IDLE -> listOf(TerminalBlack, BorderPurple)
                        }
                    ),
                    shape = CircleShape
                )
                .background(TerminalBlack),
            contentAlignment = Alignment.Center
        ) {
            // Load beautiful pre-generated avatar asset
            Image(
                painter = rememberAsyncImagePainter(
                    model = R.drawable.maya_avatar
                ),
                contentDescription = "Maya Animated Face Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // 4. ANIMATED CANVAS OVERLAYS FOR REACTIVE EXPRESSIONS, EYES, AND LIP-SYNC MOUTH
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                // Approximate coordinate positions in the avatar relative to center (for overlays)
                val w = size.width
                val h = size.height
                val center = Offset(w / 2f, h / 2f)

                // Eye locations relative to layout coordinate box
                // Let's draw glowing futuristic particle ocular matrices directly!
                val leftEye = Offset(w * 0.41f, h * 0.48f)
                val rightEye = Offset(w * 0.59f, h * 0.48f)
                val mouth = Offset(w * 0.50f, h * 0.61f)

                // Glowing Eye Matrix Lines
                if (emotion == "excited" || emotion == "proud" || mayaState == MayaState.SPEAKING) {
                    drawCircle(
                        color = BrightPurple.copy(alpha = 0.4f),
                        radius = 18f,
                        center = leftEye
                    )
                    drawCircle(
                        color = BrightPurple.copy(alpha = 0.4f),
                        radius = 18f,
                        center = rightEye
                    )
                }

                // Eyes Ocular Tech details
                drawCircle(
                    color = when (mayaState) {
                        MayaState.THINKING -> NeonPink
                        MayaState.LISTENING -> CyberCyan
                        else -> BrightPurple
                    },
                    radius = 4f,
                    center = leftEye
                )
                drawCircle(
                    color = when (mayaState) {
                        MayaState.THINKING -> NeonPink
                        MayaState.LISTENING -> CyberCyan
                        else -> BrightPurple
                    },
                    radius = 4f,
                    center = rightEye
                )

                // Eyelids blinking layer
                if (isBlinking) {
                    // Draw horizontal rectangles matching eyes to simulate shutting eyelids
                    drawRect(
                        color = Color(0xFF130922),
                        topLeft = Offset(leftEye.x - 12f, leftEye.y - 6f),
                        size = androidx.compose.ui.geometry.Size(24f, 12f)
                    )
                    drawRect(
                        color = Color(0xFF130922),
                        topLeft = Offset(rightEye.x - 12f, rightEye.y - 6f),
                        size = androidx.compose.ui.geometry.Size(24f, 12f)
                    )
                    // Draw clean dark violet slit lines
                    drawLine(
                        color = GlowViolet,
                        start = Offset(leftEye.x - 12f, leftEye.y),
                        end = Offset(leftEye.x + 12f, leftEye.y),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = GlowViolet,
                        start = Offset(rightEye.x - 12f, rightEye.y),
                        end = Offset(rightEye.x + 12f, rightEye.y),
                        strokeWidth = 3f
                    )
                }

                // Lip Sync Mouth pulsing
                if (mayaState == MayaState.SPEAKING) {
                    // Fluctuating mouth height
                    val mouthPulse = 5f + ((speakVolumePulse - 1f) * 35f)
                    drawOval(
                        color = NeonPink.copy(alpha = 0.95f),
                        topLeft = Offset(mouth.x - 10f, mouth.y - (mouthPulse / 2f)),
                        size = androidx.compose.ui.geometry.Size(20f, mouthPulse)
                    )
                    // Inner neon slit outline
                    drawOval(
                        color = Color.White,
                        topLeft = Offset(mouth.x - 6f, mouth.y - (mouthPulse / 3f)),
                        size = androidx.compose.ui.geometry.Size(12f, mouthPulse / 1.5f),
                        style = Stroke(width = 2f)
                    )
                } else {
                    // Default smiling lip curves based on emotion
                    when (emotion) {
                        "happy", "excited" -> {
                            // Upward curve
                            drawArc(
                                color = NeonPink,
                                startAngle = 10f,
                                sweepAngle = 160f,
                                useCenter = false,
                                topLeft = Offset(mouth.x - 8f, mouth.y - 4f),
                                size = androidx.compose.ui.geometry.Size(16f, 12f),
                                style = Stroke(width = 3.5f)
                            )
                        }
                        "concerned" -> {
                            // Downward sad arc
                            drawArc(
                                color = CyberCyan,
                                startAngle = 190f,
                                sweepAngle = 160f,
                                useCenter = false,
                                topLeft = Offset(mouth.x - 8f, mouth.y + 2f),
                                size = androidx.compose.ui.geometry.Size(16f, 10f),
                                style = Stroke(width = 3.5f)
                            )
                        }
                        else -> {
                            // Small soft horizontal smile
                            drawLine(
                                color = NeonPink,
                                start = Offset(mouth.x - 6f, mouth.y),
                                end = Offset(mouth.x + 6f, mouth.y),
                                strokeWidth = 3.5f
                            )
                        }
                    }
                }
            }
        }

        // 5. INNER FLOATING SPEECH BUBBLE OR EMOTION CHIP (reactive)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(
                    color = when (mayaState) {
                        MayaState.LISTENING -> CyberCyan
                        MayaState.THINKING -> NeonPink
                        MayaState.SPEAKING -> BrightPurple
                        MayaState.IDLE -> BorderPurple
                    },
                    shape = CircleShape
                )
                .border(1.2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Text(
                text = when (mayaState) {
                    MayaState.LISTENING -> "LISTENING..."
                    MayaState.THINKING -> "THINKING..."
                    MayaState.SPEAKING -> "MAYA SPEAKING"
                    MayaState.IDLE -> emotion.uppercase()
                },
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
