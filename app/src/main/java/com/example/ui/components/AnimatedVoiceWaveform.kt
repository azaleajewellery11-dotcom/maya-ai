package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.BrightPurple
import com.example.ui.viewmodel.MayaState
import kotlin.math.sin

@Composable
fun AnimatedVoiceWaveform(
    mayaState: MayaState,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform_infinite")
    
    // Constant time phase offset shift to flow the waves horizontally
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    // Wave amplitude scale depending on Maya state
    val targetAmplitude by animateFloatAsState(
        targetValue = when (mayaState) {
            MayaState.LISTENING -> 45f
            MayaState.SPEAKING -> 60f
            MayaState.THINKING -> 15f
            MayaState.IDLE -> 3f
        },
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow),
        label = "wave_amplitude"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
    ) {
        val width = size.width
        val height = size.height
        val centerY = height / 2f
        
        // Render 3 overlapping layered sine waves with phase differences for an awesome premium fluid look
        val colors = listOf(
            listOf(CyberCyan, BrightPurple),
            listOf(NeonPink, BrightPurple),
            listOf(BrightPurple, CyberCyan)
        )
        
        val phaseShifts = listOf(0f, 1.2f, 2.5f)
        val frequencies = listOf(0.015f, 0.022f, 0.01f)
        
        for (i in 0..2) {
            val path = Path()
            path.moveTo(0f, centerY)
            
            val currentPhase = phase + phaseShifts[i]
            val currentFreq = frequencies[i]
            
            // Generate points along the width of canvas
            for (x in 0..width.toInt() step 5) {
                // Envelope function to pinch/taper the sine wave near the screen edges
                val envelope = sin((x.toFloat() / width) * Math.PI).toFloat()
                
                val y = centerY + (targetAmplitude * envelope * sin(x * currentFreq + currentPhase))
                path.lineTo(x.toFloat(), y)
            }
            
            // Draw path line
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(colors[i]),
                style = Stroke(width = if (i == 0) 4.5f else 2.5f),
                alpha = if (i == 0) 0.9f else 0.5f
            )
        }
    }
}
