package br.com.amigosecreto.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Botão circular minimalista para alternar entre Modo Claro e Modo Escuro com animação
 * spring de rotação e escala:
 * - Modo Claro: Lua crescente minimalista em preto (#111111) sobre fundo claro.
 * - Modo Escuro: Sol minimalista em branco (#FFFFFF) sobre fundo translúcido/escuro.
 */
@Composable
fun ThemeToggleButton(
    isDark: Boolean,
    onToggle: () -> Unit,
    contentDesc: String,
    onHeroBackground: Boolean = true,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = if (isDark) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "theme-morph-progress"
    )

    val containerBg by animateColorAsState(
        targetValue = when {
            isDark && onHeroBackground -> Color.White.copy(alpha = 0.16f)
            isDark -> Color(0xFF172C23)
            onHeroBackground -> Color.White
            else -> Color(0xFFF0F4F1)
        },
        animationSpec = tween(240),
        label = "theme-btn-bg"
    )

    val p = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(containerBg)
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        // Lua Preta (#111111) — visível no modo claro (progress = 0)
        if (p < 0.99f) {
            Canvas(
                modifier = Modifier
                    .size(17.dp)
                    .graphicsLayer {
                        val moonScale = (1f - p).coerceIn(0f, 1f)
                        scaleX = moonScale
                        scaleY = moonScale
                        rotationZ = progress * 140f
                        alpha = moonScale
                    }
            ) {
                val r = size.minDimension * 0.44f
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val full = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            center.x - r,
                            center.y - r,
                            center.x + r,
                            center.y + r
                        )
                    )
                }
                val cutoutCenter = Offset(center.x + r * 0.52f, center.y - r * 0.36f)
                val cutout = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            cutoutCenter.x - r * 0.86f,
                            cutoutCenter.y - r * 0.86f,
                            cutoutCenter.x + r * 0.86f,
                            cutoutCenter.y + r * 0.86f
                        )
                    )
                }
                val crescent = Path.combine(PathOperation.Difference, full, cutout)
                drawPath(path = crescent, color = Color(0xFF111111))
            }
        }

        // Sol Branco (#FFFFFF) — visível no modo escuro (progress = 1)
        if (p > 0.01f) {
            Canvas(
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        scaleX = p
                        scaleY = p
                        rotationZ = (progress - 1f) * 140f
                        alpha = p
                    }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val coreRadius = size.minDimension * 0.21f
                drawCircle(color = Color.White, radius = coreRadius, center = center)

                val innerRay = size.minDimension * 0.33f
                val outerRay = size.minDimension * 0.46f
                val stroke = size.minDimension * 0.10f
                for (i in 0 until 8) {
                    val angle = Math.toRadians((i * 45).toDouble())
                    val cosA = cos(angle).toFloat()
                    val sinA = sin(angle).toFloat()
                    drawLine(
                        color = Color.White,
                        start = Offset(center.x + cosA * innerRay, center.y + sinA * innerRay),
                        end = Offset(center.x + cosA * outerRay, center.y + sinA * outerRay),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
