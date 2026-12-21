package br.com.amigosecreto.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.amigosecreto.app.R
import br.com.amigosecreto.app.ui.theme.EmeraldDeep
import br.com.amigosecreto.app.ui.theme.EmeraldLight
import br.com.amigosecreto.app.ui.theme.EmeraldNight
import br.com.amigosecreto.app.ui.viewmodel.DrawStep

/**
 * Cabeçalho Emerald Profundo da nova identidade visual do NoPeek:
 * - Título "NoPeek" sempre em branco puro (#FFFFFF)
 * - Botão animado de alternância de tema (Lua preta / Sol branco) e botão ?
 * - Trilha das 3 etapas direto sobre o mesmo fundo (sem caixa/diferença de tom)
 * - Conteúdo extra opcional (ex.: chips clicáveis do evento na Etapa 1)
 */
@Composable
fun NoPeekHeroHeader(
    currentStep: DrawStep,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    compact: Boolean = false,
    onBack: (() -> Unit)? = null,
    onOpenHelp: (() -> Unit)? = null,
    extraContent: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(EmeraldDeep, EmeraldNight)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(role = Role.Button, onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeToggleButton(
                    isDark = isDark,
                    onToggle = onToggleTheme,
                    contentDesc = stringResource(R.string.common_toggle_theme_cd),
                    onHeroBackground = true
                )
                if (onOpenHelp != null) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable(role = Role.Button, onClick = onOpenHelp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "?",
                            color = EmeraldLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = !compact) {
            Column {
                Spacer(Modifier.height(12.dp))

                // Trilha de etapas limpa — mesma cor do fundo (sem cápsula ou diferença de tom)
                StepTimelineRow(currentStep = currentStep)

                if (extraContent != null) {
                    Spacer(Modifier.height(12.dp))
                    extraContent()
                } else {
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun StepTimelineRow(currentStep: DrawStep) {
    val stepIndex = when (currentStep) {
        DrawStep.SETUP -> 0
        DrawStep.EXCLUSIONS -> 1
        DrawStep.DELIVERY_QUEUE -> 2
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepNode(
            number = "1",
            label = stringResource(R.string.step_track_group),
            isActive = stepIndex == 0,
            isDone = stepIndex > 0
        )
        StepConnector(isDone = stepIndex > 0, modifier = Modifier.weight(1f))
        StepNode(
            number = "2",
            label = stringResource(R.string.step_track_exclusions),
            isActive = stepIndex == 1,
            isDone = stepIndex > 1
        )
        StepConnector(isDone = stepIndex > 1, modifier = Modifier.weight(1f))
        StepNode(
            number = "3",
            label = stringResource(R.string.step_track_delivery),
            isActive = stepIndex == 2,
            isDone = false
        )
    }
}

@Composable
private fun StepNode(
    number: String,
    label: String,
    isActive: Boolean,
    isDone: Boolean
) {
    val circleBg = when {
        isActive -> EmeraldLight
        isDone -> EmeraldLight.copy(alpha = 0.25f)
        else -> Color.White.copy(alpha = 0.16f)
    }
    val circleFg = when {
        isActive -> EmeraldNight
        isDone -> EmeraldLight
        else -> Color.White.copy(alpha = 0.78f)
    }
    val labelColor = when {
        isActive -> Color.White
        isDone -> EmeraldLight
        else -> Color.White.copy(alpha = 0.62f)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(circleBg),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = circleFg,
                    modifier = Modifier.size(12.dp)
                )
            } else {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = circleFg
                )
            }
        }
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
            color = labelColor
        )
    }
}

@Composable
private fun StepConnector(isDone: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .height(1.5.dp)
            .background(
                if (isDone) EmeraldLight.copy(alpha = 0.55f)
                else Color.White.copy(alpha = 0.18f)
            )
    )
}
