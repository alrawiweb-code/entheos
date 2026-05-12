package com.alrawi.entheos.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alrawi.entheos.ui.theme.AccentGold
import com.alrawi.entheos.ui.theme.Divider
import com.alrawi.entheos.ui.theme.EntheosCurve
import com.alrawi.entheos.ui.theme.GoldSoft
import com.alrawi.entheos.ui.theme.TIMER_BREATH_PERIOD
import com.alrawi.entheos.ui.theme.TIMER_ORBIT_PERIOD
import kotlin.math.cos
import kotlin.math.sin

/**
 * The Breathing Astrolabe — a sacred geometry meditation timer.
 * Features 3 concentric rings and a pulsing core.
 *
 * @param progress 0f..1f representing elapsed fraction
 * @param isRunning whether the timer is currently actively counting down
 * @param isPaused whether the timer is paused
 * @param ringAlpha opacity of the active gold arc (increases on session begin)
 */
@Composable
fun TimerRing(
    progress: Float,
    isRunning: Boolean,
    isPaused: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 256.dp,
    ringAlpha: Float = 0.4f,
) {
    // Smooth the progress value for continuous sweep
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 1000,
            easing = LinearEasing,
        ),
        label = "timerProgress"
    )

    // Orbit Rotation State (pausable)
    var orbitAngle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isRunning, isPaused) {
        if (isRunning && !isPaused) {
            var lastTime = withFrameNanos { it }
            while (true) {
                val currentTime = withFrameNanos { it }
                val deltaMs = (currentTime - lastTime) / 1_000_000f
                lastTime = currentTime
                
                orbitAngle = (orbitAngle + (deltaMs / TIMER_ORBIT_PERIOD) * 360f) % 360f
            }
        }
    }

    // Breathing Pulse (continuous)
    val infiniteTransition = rememberInfiniteTransition(label = "timerBreath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(TIMER_BREATH_PERIOD / 2, easing = EntheosCurve),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathScale"
    )

    // Resolve composable colors before entering DrawScope
    val colorAccentGold = AccentGold
    val colorGoldSoft = GoldSoft
    val colorDivider = Divider

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        
        // Radii calculations
        val outerRadius = this.size.width / 2f
        val sessionProgressRadius = outerRadius - 10.dp.toPx()
        val minuteOrbitRadius = sessionProgressRadius - 18.dp.toPx()
        val dashedOrbitRadius = minuteOrbitRadius - 18.dp.toPx()
        
        // 1. Breathing Mandala (Expanding Concentric Rings)
        val baseCoreRadius = 12.dp.toPx()
        val numRings = 4
        val normalizedBreath = (breathScale - 0.5f) * 2f // 0.0 (exhale) to 1.0 (inhale)
        
        // Central grounded dot has been removed per user request to leave only expanding rings
        
        for (i in 1..numRings) {
            // i=1 is the innermost ring, i=numRings is the outermost
            val maxRadiusForThisRing = baseCoreRadius + (dashedOrbitRadius - baseCoreRadius - 10.dp.toPx()) * (i.toFloat() / numRings)
            
            // Inhale expands the ring from baseCoreRadius towards its maxRadius
            val ringRadius = baseCoreRadius + (maxRadiusForThisRing - baseCoreRadius) * normalizedBreath
            
            // Fade out the outer rings more than inner rings, and fade overall upon inhale
            val baseAlpha = if (isRunning && !isPaused) 0.5f else 0.15f
            val alpha = baseAlpha * (1f - (i.toFloat() / numRings) * 0.4f) * (1.2f - normalizedBreath * 0.4f)
            
            drawCircle(
                color = colorAccentGold.copy(alpha = alpha.coerceIn(0f, 1f)),
                radius = ringRadius.coerceAtLeast(1f),
                center = center,
                style = Stroke(width = 0.5.dp.toPx())
            )
        }

        // 2. Outer Track (fixed faint face)
        drawCircle(
            color = colorDivider,
            radius = outerRadius,
            center = center,
            style = Stroke(width = 0.3.dp.toPx())
        )

        // 3. Inner Orbit (rotating dashed ring)
        val orbitStroke = Stroke(
            width = 0.3.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        )
        val orbitColor = colorGoldSoft.copy(alpha = if (isRunning) 0.3f else 0.15f)
        
        rotate(degrees = orbitAngle, pivot = center) {
            drawCircle(
                color = orbitColor,
                radius = dashedOrbitRadius,
                center = center,
                style = orbitStroke
            )
        }

        // 4. Minute Progress (Orbiting Celestial Body)
        // Draw the minute orbit track (very faint)
        drawCircle(
            color = colorDivider.copy(alpha = 0.15f),
            radius = minuteOrbitRadius,
            center = center,
            style = Stroke(width = 0.3.dp.toPx())
        )
        
        // The orbiting celestial body's position with comet tail
        // orbitAngle is exactly a 60-second sweep (360 degrees / 60 seconds)
        if (isRunning || animatedProgress > 0f) {
            // Draw the comet tail
            val tailDegrees = 30f
            val segments = 25
            
            for (i in segments downTo 1) {
                // How far back is this segment (0f to 1f)
                val tailFraction = i.toFloat() / segments
                val segmentAngle = orbitAngle - (tailDegrees * tailFraction)
                
                val segmentAngleRad = -Math.PI / 2 + (segmentAngle * Math.PI / 180f)
                val segX = center.x + minuteOrbitRadius * cos(segmentAngleRad).toFloat()
                val segY = center.y + minuteOrbitRadius * sin(segmentAngleRad).toFloat()
                
                // Taper the size and fade the alpha
                val maxRadius = 1.5.dp.toPx()
                val minRadius = 0.2.dp.toPx()
                val segRadius = minRadius + (maxRadius - minRadius) * (1f - tailFraction)
                val segAlpha = (ringAlpha * (1f - tailFraction) * 0.8f).coerceIn(0f, 1f)
                
                drawCircle(
                    color = colorGoldSoft.copy(alpha = segAlpha),
                    radius = segRadius,
                    center = Offset(segX, segY)
                )
            }
            
            // Draw the comet head
            val orbAngleRad = -Math.PI / 2 + (orbitAngle * Math.PI / 180f)
            val orbX = center.x + minuteOrbitRadius * cos(orbAngleRad).toFloat()
            val orbY = center.y + minuteOrbitRadius * sin(orbAngleRad).toFloat()
            val orbCenter = Offset(orbX, orbY)
            
            // Glow for the minute orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colorGoldSoft.copy(alpha = 0.6f * ringAlpha),
                        colorGoldSoft.copy(alpha = 0.1f * ringAlpha),
                        Color.Transparent
                    ),
                    center = orbCenter,
                    radius = 8.dp.toPx().coerceAtLeast(1f)
                ),
                radius = 8.dp.toPx().coerceAtLeast(1f),
                center = orbCenter
            )
            
            // Solid core for the minute orb
            drawCircle(
                color = colorGoldSoft.copy(alpha = ringAlpha.coerceIn(0f, 1f)),
                radius = 1.5.dp.toPx(),
                center = orbCenter
            )
        }

        // 5. Session Progress Band (filled area between outer and second circle)
        val fillGap = outerRadius - sessionProgressRadius
        val fillMidRadius = sessionProgressRadius + (fillGap / 2f)
        val fillStroke = Stroke(width = fillGap, cap = StrokeCap.Butt)
        
        val arcTopLeft = Offset(center.x - fillMidRadius, center.y - fillMidRadius)
        val arcSize = Size(fillMidRadius * 2, fillMidRadius * 2)
        
        // Background track for the session progress
        drawArc(
            color = colorDivider.copy(alpha = 0.1f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = fillStroke
        )

        // The actual session progress solid fill
        drawArc(
            color = colorAccentGold.copy(alpha = ringAlpha * 0.5f),
            startAngle = -90f,
            sweepAngle = animatedProgress * 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = fillStroke
        )

        // 6. Glow Tip (traveling dot at the leading edge of session progress)
        if (animatedProgress > 0f && animatedProgress < 1f) {
            val tipAngle = -Math.PI / 2 + (animatedProgress * 2 * Math.PI)
            val tipX = center.x + fillMidRadius * cos(tipAngle).toFloat()
            val tipY = center.y + fillMidRadius * sin(tipAngle).toFloat()
            val tipCenter = Offset(tipX, tipY)
            
            // Halo glow
            val glowRadius = 15.dp.toPx() // Increased from 8.dp
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colorAccentGold.copy(alpha = ringAlpha * 0.6f), // Slightly brighter center
                        colorAccentGold.copy(alpha = ringAlpha * 0.1f),
                        Color.Transparent
                    ),
                    center = tipCenter,
                    radius = glowRadius.coerceAtLeast(1f)
                ),
                radius = glowRadius.coerceAtLeast(1f),
                center = tipCenter
            )
            
            // Bright core dot
            drawCircle(
                color = colorGoldSoft.copy(alpha = (ringAlpha * 1.5f).coerceIn(0f, 1f)),
                radius = 2.5.dp.toPx(), // Increased from 1.dp
                center = tipCenter
            )
        }
    }
}
