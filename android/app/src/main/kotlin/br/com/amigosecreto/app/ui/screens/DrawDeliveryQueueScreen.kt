package br.com.amigosecreto.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import br.com.amigosecreto.app.R
import br.com.amigosecreto.app.domain.model.PreparedDraw
import br.com.amigosecreto.app.domain.model.PreparedInvite
import br.com.amigosecreto.app.ui.components.NoPeekHeroHeader
import br.com.amigosecreto.app.ui.theme.EmeraldNight
import br.com.amigosecreto.app.ui.viewmodel.DrawStep
import kotlinx.coroutines.launch

/**
 * Fila Relâmpago de envio via WhatsApp do próprio organizador (custo R$ 0, 100% stateless).
 * Ao voltar do WhatsApp (ON_RESUME), marca o contato atual como enviado e avança automaticamente
 * para o próximo participante.
 */
@Composable
fun DrawDeliveryQueueScreen(
    preparedDraw: PreparedDraw,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenWhatsApp: (String) -> Unit,
    onResumeFromWhatsApp: () -> Unit,
    onToggleSent: (String) -> Unit,
    onStartNewDraw: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showLeaveDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = !preparedDraw.allSent) {
        showLeaveDialog = true
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onResumeFromWhatsApp()
    }

    val animatedProgress by animateFloatAsState(
        targetValue = preparedDraw.progress,
        label = "queue-progress"
    )

    Scaffold(
        containerColor = EmeraldNight,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(
                tonalElevation = 0.dp,
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    OutlinedButton(
                        onClick = onStartNewDraw,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.queue_new_draw_btn), fontWeight = FontWeight.Bold)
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
                currentStep = DrawStep.DELIVERY_QUEUE,
                isDark = isDark,
                onToggleTheme = onToggleTheme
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
                    // Progresso geral
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.queue_progress_count, preparedDraw.sentCount, preparedDraw.totalCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${(preparedDraw.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
            )

            Spacer(Modifier.height(16.dp))

            // Cartão de foco: próximo participante ou conclusão
            AnimatedContent(
                targetState = preparedDraw.nextUnsent,
                label = "next-invite-card"
            ) { nextInvite ->
                if (nextInvite != null) {
                    val stepNumber = preparedDraw.sentCount + 1
                    NextInviteFocusCard(
                        invite = nextInvite,
                        stepLabel = stringResource(R.string.queue_next_step, stepNumber, preparedDraw.totalCount),
                        onSendClick = {
                            onOpenWhatsApp(nextInvite.id)
                            openWhatsAppChat(context, nextInvite)
                        },
                        onShareOtherAppsClick = {
                            onOpenWhatsApp(nextInvite.id)
                            openSystemShareSheet(context, nextInvite)
                        },
                        onCopyClick = {
                            copyInviteToClipboard(context, nextInvite)
                            val msg = context.getString(R.string.queue_copied_snackbar, nextInvite.participantName)
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                } else {
                    AllSentCard(totalCount = preparedDraw.totalCount)
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.queue_all_participants_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                itemsIndexed(preparedDraw.invites, key = { _, item -> item.id }) { _, invite ->
                    InviteQueueRow(
                        invite = invite,
                        onResend = {
                            onOpenWhatsApp(invite.id)
                            openWhatsAppChat(context, invite)
                        },
                        onCopy = {
                            copyInviteToClipboard(context, invite)
                            val msg = context.getString(R.string.queue_copied_snackbar, invite.participantName)
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        onToggleSent = { onToggleSent(invite.id) }
                    )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }

    if (showLeaveDialog) {
        val restantes = preparedDraw.totalCount - preparedDraw.sentCount
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text(stringResource(R.string.queue_leave_title)) },
            text = {
                Text(stringResource(R.string.queue_leave_message, restantes))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLeaveDialog = false
                        onStartNewDraw()
                    }
                ) {
                    Text(stringResource(R.string.queue_leave_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text(stringResource(R.string.queue_leave_cancel))
                }
            }
        )
    }
}

@Composable
private fun NextInviteFocusCard(
    invite: PreparedInvite,
    stepLabel: String,
    onSendClick: () -> Unit,
    onShareOtherAppsClick: () -> Unit,
    onCopyClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = invite.participantName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = invite.maskedPhone ?: stringResource(R.string.queue_no_phone_saved),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))

            val helperText = if (invite.phoneE164 != null) {
                stringResource(R.string.queue_helper_with_phone)
            } else {
                stringResource(R.string.queue_helper_no_phone, invite.participantName)
            }
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = onSendClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                val ctaLabel = if (invite.phoneE164 != null) {
                    stringResource(R.string.queue_cta_send_to, invite.participantName)
                } else {
                    stringResource(R.string.queue_cta_share_for, invite.participantName)
                }
                Text(
                    text = ctaLabel,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (invite.phoneE164 != null) {
                    OutlinedButton(
                        onClick = onShareOtherAppsClick,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.secondary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.queue_other_apps_btn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = onCopyClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (invite.phoneE164 != null) R.string.queue_copy_short_btn
                            else R.string.queue_copy_invite_btn
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AllSentCard(totalCount: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.queue_all_sent_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.queue_all_sent_desc, totalCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun InviteQueueRow(
    invite: PreparedInvite,
    onResend: () -> Unit,
    onCopy: () -> Unit,
    onToggleSent: () -> Unit
) {
    val sendLabel = stringResource(R.string.queue_cta_send_to, invite.participantName)
    val statusSent = stringResource(R.string.queue_status_sent)
    val statusPending = stringResource(R.string.queue_status_pending)
    val phoneLabel = invite.maskedPhone ?: stringResource(R.string.queue_no_phone_short)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClickLabel = sendLabel, onClick = onResend)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleSent) {
            Icon(
                imageVector = if (invite.isSent) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (invite.isSent) statusSent else statusPending,
                tint = if (invite.isSent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = invite.participantName,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (invite.isSent) "$phoneLabel • $statusSent" else "$phoneLabel • $statusPending",
                style = MaterialTheme.typography.bodySmall,
                color = if (invite.isSent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onCopy) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = stringResource(R.string.queue_copy_invite_cd, invite.participantName),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = stringResource(R.string.queue_open_whatsapp_cd, invite.participantName),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun copyInviteToClipboard(context: Context, invite: PreparedInvite) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("NoPeek Invite", invite.whatsAppMessage))
}

private fun openWhatsAppChat(context: Context, invite: PreparedInvite) {
    if (!invite.phoneE164.isNullOrBlank()) {
        val encodedMessage = Uri.encode(invite.whatsAppMessage)
        val whatsAppUri = Uri.parse("https://api.whatsapp.com/send?phone=${invite.phoneE164}&text=$encodedMessage")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, whatsAppUri))
            return
        } catch (_: Exception) {
            // Fallback para o Share Sheet nativo abaixo
        }
    }

    // Sem número salvo (ou sem WhatsApp instalado): abre direto o Share Sheet nativo
    // permitindo Instagram, Telegram, WhatsApp, SMS, E-mail ou Copiar.
    openSystemShareSheet(context, invite)
}

private fun openSystemShareSheet(context: Context, invite: PreparedInvite) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, invite.whatsAppMessage)
    }
    context.startActivity(
        Intent.createChooser(shareIntent, context.getString(R.string.queue_share_chooser, invite.participantName))
    )
}
