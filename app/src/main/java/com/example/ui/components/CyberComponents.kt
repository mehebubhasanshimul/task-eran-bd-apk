package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanDim
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFontFamily
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CyberBackgroundCanvas(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val appColors = LocalAppColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "cyber_bg")
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scanline",
    )
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particles",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(appColors.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle ambient radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.12f),
                    radius = w * 0.7f,
                ),
                radius = w * 0.7f,
                center = Offset(w * 0.85f, h * 0.12f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricBlue.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(w * 0.15f, h * 0.85f),
                    radius = w * 0.65f,
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.15f, h * 0.85f),
            )

            // Futuristic grid lines
            val step = 64.dp.toPx()
            var x = 0f
            while (x < w) {
                drawLine(
                    color = NeonCyan.copy(alpha = 0.035f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f,
                )
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(
                    color = NeonCyan.copy(alpha = 0.03f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f,
                )
                y += step
            }

            // Moving cyber scan beam
            val scanY = scanProgress * h
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        NeonCyan.copy(alpha = 0.18f),
                        ElectricBlue.copy(alpha = 0.12f),
                        Color.Transparent,
                    )
                ),
                start = Offset(0f, scanY),
                end = Offset(w, scanY),
                strokeWidth = 2.dp.toPx(),
            )

            // Floating cyber particles
            for (i in 0..14) {
                val px = ((i * 0.17f + 0.08f) % 1f) * w + sin(particlePhase + i) * 14f
                val py = ((i * 0.23f + 0.11f) % 1f) * h + cos(particlePhase * 0.8f + i) * 18f
                val alpha = 0.14f + 0.12f * sin(particlePhase + i * 0.7f)
                drawCircle(
                    color = if (i % 3 == 0) CyberEmerald.copy(alpha = alpha) else NeonCyan.copy(alpha = alpha),
                    radius = (1.8f + (i % 3)).dp.toPx(),
                    center = Offset(px, py),
                )
            }
        }
        content()
    }
}

@Composable
fun CyberGlassCard(
    modifier: Modifier = Modifier,
    glowAccent: Color = NeonCyan,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val appColors = LocalAppColors.current
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            glowAccent.copy(alpha = 0.55f),
            ElectricBlue.copy(alpha = 0.25f),
            glowAccent.copy(alpha = 0.2f),
        )
    )
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            appColors.cardTop.copy(alpha = 0.86f),
            appColors.cardBottom.copy(alpha = 0.92f),
        )
    )

    Surface(
        modifier = modifier
            .clip(shape)
            .background(bgBrush, shape)
            .border(BorderStroke(1.dp, borderBrush), shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        color = Color.Transparent,
        shape = shape,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun PulseStatusChip(
    label: String,
    color: Color = CyberEmerald,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "pulse_chip")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = pulseAlpha))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = color,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ShimmeringCyberTitle(
    text: String,
    modifier: Modifier = Modifier,
    fontSizeSp: Int = 20,
) {
    val appColors = LocalAppColors.current
    val infinite = rememberInfiniteTransition(label = "title_shimmer")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_shift",
    )

    // White shimmer is invisible on a white (light) background, so the light
    // gradient uses deep cyans/blues instead.
    val gradientColors = if (appColors.isLight) {
        listOf(CyanDim, ElectricBlue, NeonCyan, ElectricBlue)
    } else {
        listOf(NeonCyan, Color.White, ElectricBlue, NeonCyan)
    }
    val brush = Brush.linearGradient(
        colors = gradientColors,
        start = Offset(shift - 200f, 0f),
        end = Offset(shift + 200f, 80f),
    )

    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp.sp,
            brush = brush,
            letterSpacing = 1.4.sp,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun TypewriterCyberText(
    fullText: String,
    modifier: Modifier = Modifier,
    color: Color = NeonCyan,
    charDelayMs: Long = 28L,
) {
    var visibleCount by remember(fullText) { mutableIntStateOf(0) }
    LaunchedEffect(fullText) {
        visibleCount = 0
        for (i in 1..fullText.length) {
            delay(charDelayMs)
            visibleCount = i
        }
    }
    Text(
        text = fullText.take(visibleCount),
        modifier = modifier,
        color = color,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.8.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun CyberActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    accentColor: Color = NeonCyan,
    testTag: String = "cyber_action_button",
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .height(50.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = ObsidianVoid,
            disabledContainerColor = LocalAppColors.current.cardBottom,
            disabledContentColor = Color.Gray,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.5.dp,
                color = ObsidianVoid,
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = text,
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TaskProgressRing(
    progress: Float,
    secondsRemaining: Int,
    modifier: Modifier = Modifier,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            drawArc(
                color = NeonCyan.copy(alpha = 0.16f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke),
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(NeonCyan, CyberEmerald, ElectricBlue, NeonCyan)),
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (secondsRemaining > 0) "${secondsRemaining}s" else "OK",
                color = if (secondsRemaining > 0) NeonCyan else CyberEmerald,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        }
    }
}

/**
 * Animated coloring text: a cyan → emerald → blue gradient brush slides
 * across the text forever (one shared infiniteTransition, cheap on battery).
 * Used for the "TASK EARNING BD" title and the balance amount.
 * The gradient stays visible in both themes (deep cyans on light mode).
 */
@Composable
fun AnimatedGradientText(
    text: String,
    modifier: Modifier = Modifier,
    fontSizeSp: Int = 20,
    fontFamily: FontFamily = OrbitronFontFamily,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacingSp: Float = 1.2f,
    maxLines: Int = 1,
) {
    val appColors = LocalAppColors.current
    val infinite = rememberInfiniteTransition(label = "animated_gradient_text")
    val shift by infinite.animateFloat(
        initialValue = -200f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "gradient_shift",
    )
    val gradientColors = if (appColors.isLight) {
        listOf(CyanDim, ElectricBlue, NeonCyan, ElectricBlue)
    } else {
        listOf(NeonCyan, CyberEmerald, ElectricBlue, NeonCyan)
    }
    val brush = Brush.linearGradient(
        colors = gradientColors,
        start = Offset(shift - 300f, 0f),
        end = Offset(shift, 60f),
    )
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontSize = fontSizeSp.sp,
            brush = brush,
            letterSpacing = letterSpacingSp.sp,
        ),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
