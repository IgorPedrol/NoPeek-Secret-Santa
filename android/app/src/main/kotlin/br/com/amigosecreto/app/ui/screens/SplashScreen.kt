package br.com.amigosecreto.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.amigosecreto.app.R
import br.com.amigosecreto.app.ui.theme.EmeraldDeep
import br.com.amigosecreto.app.ui.theme.EmeraldLight
import br.com.amigosecreto.app.ui.theme.WarmCream
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val EmeraldNight = Color(0xFF043F2E)

private data class SnowFlakeSpec(
    val xFraction: Float,
    val radiusDp: Float,
    val speedMultiplier: Float,
    val phaseOffset: Float,
    val alpha: Float
)

private val SNOW_FLAKES = listOf(
    SnowFlakeSpec(0.08f, 2.5f, 1.0f, 0.05f, 0.55f),
    SnowFlakeSpec(0.16f, 1.8f, 0.75f, 0.32f, 0.40f),
    SnowFlakeSpec(0.24f, 3.0f, 1.25f, 0.68f, 0.65f),
    SnowFlakeSpec(0.33f, 2.0f, 0.90f, 0.19f, 0.45f),
    SnowFlakeSpec(0.42f, 2.6f, 1.10f, 0.51f, 0.50f),
    SnowFlakeSpec(0.51f, 1.9f, 0.80f, 0.84f, 0.40f),
    SnowFlakeSpec(0.60f, 3.2f, 1.30f, 0.12f, 0.60f),
    SnowFlakeSpec(0.69f, 2.1f, 0.95f, 0.44f, 0.45f),
    SnowFlakeSpec(0.77f, 2.7f, 1.15f, 0.76f, 0.55f),
    SnowFlakeSpec(0.85f, 1.8f, 0.85f, 0.27f, 0.40f),
    SnowFlakeSpec(0.92f, 2.8f, 1.05f, 0.61f, 0.55f),
    SnowFlakeSpec(0.12f, 2.2f, 0.70f, 0.90f, 0.35f),
    SnowFlakeSpec(0.47f, 2.4f, 1.20f, 0.38f, 0.50f),
    SnowFlakeSpec(0.73f, 2.0f, 0.88f, 0.02f, 0.42f)
)

/**
 * Tela de abertura (Splash) animada do NoPeek - Secret Santa:
 * fundo Emerald Profundo com neve caindo, Meia D ("Presente Espiando") com spring bounce
 * e balanço suave, título em WarmCream e barra de progresso estilizada.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val iconScale = remember { Animatable(0.55f) }
    val iconAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }

    LaunchedEffect(Unit) {
        launch {
            iconAlpha.animateTo(1f, tween(380))
        }
        launch {
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(260)
            launch { textAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing)) }
            launch { textOffsetY.animateTo(0f, tween(480, easing = FastOutSlowInEasing)) }
        }
        delay(1450)
        onFinished()
    }

    val infinite = rememberInfiniteTransition(label = "splash-infinite")

    val snowProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow-fall"
    )

    val sockSwing by infinite.animateFloat(
        initialValue = -4.5f,
        targetValue = 5.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sock-swing"
    )

    val ringScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring-pulse"
    )

    val loaderSlide by infinite.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loader-slide"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EmeraldDeep, EmeraldNight)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Neve caindo suavemente no fundo
        Canvas(modifier = Modifier.fillMaxSize()) {
            SNOW_FLAKES.forEach { flake ->
                val yNorm = (flake.phaseOffset + snowProgress * flake.speedMultiplier) % 1f
                val xDrift = kotlin.math.sin((yNorm * 6.283f).toDouble()).toFloat() * 14f
                val cx = size.width * flake.xFraction + xDrift
                val cy = size.height * yNorm
                drawCircle(
                    color = Color.White.copy(alpha = flake.alpha),
                    radius = flake.radiusDp.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(iconScale.value)
                    .alpha(iconAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .border(2.dp, EmeraldLight.copy(alpha = 0.42f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(WarmCream.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier
                            .size(106.dp)
                            .graphicsLayer {
                                rotationZ = sockSwing
                                transformOrigin = TransformOrigin(0.65f, 0.18f)
                            }
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .graphicsLayer { translationY = textOffsetY.value }
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmCream
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.app_subtitle_brand),
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldLight,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(34.dp))

                // Barra de carregamento moderna e suave
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .width(54.dp)
                            .height(4.dp)
                            .graphicsLayer { translationX = loaderSlide * 116.dp.toPx() }
                            .clip(RoundedCornerShape(999.dp))
                            .background(EmeraldLight)
                    )
                }
            }
        }
    }
}
