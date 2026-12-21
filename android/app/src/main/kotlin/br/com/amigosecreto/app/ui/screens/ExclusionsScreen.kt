package br.com.amigosecreto.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.amigosecreto.app.R
import br.com.amigosecreto.app.domain.model.MutualExclusion
import br.com.amigosecreto.app.domain.model.Participant
import br.com.amigosecreto.app.ui.components.NoPeekHeroHeader
import br.com.amigosecreto.app.ui.theme.EmeraldNight
import br.com.amigosecreto.app.ui.viewmodel.DrawStep
import br.com.amigosecreto.app.ui.viewmodel.DrawUiState
import kotlinx.coroutines.delay

/**
 * Etapa 2 de 3: Definição opcional de exclusões mútuas (A ⇄ B).
 * Integrada ao Cabeçalho Emerald + Trilha limpa + Folha inferior elevada.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExclusionsScreen(
    uiState: DrawUiState,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onBack: () -> Unit,
    onAddExclusion: (String, String) -> Unit,
    onRemoveExclusion: (MutualExclusion) -> Unit,
    onDispatchDraw: () -> Unit,
    onOpenHowItWorks: () -> Unit,
    onClearError: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var firstSelected by remember { mutableStateOf<Participant?>(null) }
    var isWakingServer by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isDispatching) {
        if (uiState.isDispatching) {
            isWakingServer = false
            delay(4000)
            isWakingServer = true
        } else {
            isWakingServer = false
        }
    }

    BackHandler(onBack = onBack)

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onClearError()
        }
    }

    val nameById = remember(uiState.selectedParticipants) {
        uiState.selectedParticipants.associate { it.stableId to it.name }
    }

    Scaffold(
        containerColor = EmeraldNight,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Button(
                            onClick = onDispatchDraw,
                            enabled = uiState.canDispatch,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            if (uiState.isDispatching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    stringResource(
                                        if (isWakingServer) R.string.exclusions_waking_server
                                        else R.string.exclusions_preparing
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(Icons.Default.CardGiftcard, contentDescription = null)
                                Spacer(Modifier.width(10.dp))
                                val label = if (uiState.exclusions.isEmpty()) {
                                    stringResource(R.string.exclusions_cta_none)
                                } else {
                                    stringResource(R.string.exclusions_cta_with, uiState.exclusions.size)
                                }
                                Text(label, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NoPeekHeroHeader(
                currentStep = DrawStep.EXCLUSIONS,
                isDark = isDark,
                onToggleTheme = onToggleTheme,
                onBack = onBack,
                onOpenHelp = onOpenHowItWorks
            )

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(MaterialTheme.colorScheme.outline)
                            .align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(12.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.exclusions_info_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.exclusions_info_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    val pickerPrompt = if (firstSelected == null) {
                        stringResource(R.string.exclusions_pick_first)
                    } else {
                        stringResource(R.string.exclusions_pick_second, firstSelected!!.name)
                    }

                    Text(
                        text = pickerPrompt,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        uiState.selectedParticipants.forEach { participant ->
                            val isFirst = firstSelected?.stableId == participant.stableId
                            FilterChip(
                                selected = isFirst,
                                onClick = {
                                    val currentFirst = firstSelected
                                    when {
                                        currentFirst == null -> firstSelected = participant
                                        currentFirst.stableId == participant.stableId -> firstSelected = null
                                        else -> {
                                            onAddExclusion(currentFirst.stableId, participant.stableId)
                                            firstSelected = null
                                        }
                                    }
                                },
                                label = { Text(participant.name, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = if (uiState.exclusions.isEmpty()) {
                            stringResource(R.string.exclusions_empty)
                        } else {
                            stringResource(R.string.exclusions_active, uiState.exclusions.size)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.exclusions, key = { "${it.firstId}|${it.secondId}" }) { pair ->
                            val nameA = nameById[pair.firstId] ?: "?"
                            val nameB = nameById[pair.secondId] ?: "?"
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Block,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "$nameA  ⇄  $nameB",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onRemoveExclusion(pair) }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = stringResource(R.string.exclusions_remove_cd, nameA, nameB),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
