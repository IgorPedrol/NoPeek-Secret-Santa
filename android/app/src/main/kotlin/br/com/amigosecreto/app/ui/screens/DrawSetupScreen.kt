package br.com.amigosecreto.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import br.com.amigosecreto.app.R
import br.com.amigosecreto.app.domain.model.ContactItem
import br.com.amigosecreto.app.domain.model.Participant
import br.com.amigosecreto.app.domain.util.LocalizedMessages
import br.com.amigosecreto.app.domain.util.PhoneKeyUtils
import br.com.amigosecreto.app.ui.components.EditEventDialog
import br.com.amigosecreto.app.ui.components.EditParticipantNameDialog
import br.com.amigosecreto.app.ui.components.ManualParticipantDialog
import br.com.amigosecreto.app.ui.components.NoPeekHeroHeader
import br.com.amigosecreto.app.ui.theme.EmeraldDeep
import br.com.amigosecreto.app.ui.theme.EmeraldLight
import br.com.amigosecreto.app.ui.theme.EmeraldNight
import br.com.amigosecreto.app.ui.theme.EmeraldSelectedDark
import br.com.amigosecreto.app.ui.theme.LocalNoPeekColors
import br.com.amigosecreto.app.ui.viewmodel.DrawStep
import br.com.amigosecreto.app.ui.viewmodel.DrawUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrawSetupScreen(
    uiState: DrawUiState,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onEventNameChange: (String) -> Unit,
    onSuggestedBudgetChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onToggleContact: (ContactItem) -> Unit,
    onAddManualParticipant: (String, String) -> Boolean,
    onQuickIncludeSelf: () -> Boolean,
    onIncludeSelfManually: (String, String) -> Boolean,
    onRenameParticipant: (Participant, String) -> Boolean,
    onRemoveParticipant: (Participant) -> Unit,
    onProceedToExclusions: () -> Unit,
    onOpenHowItWorks: () -> Unit,
    onClearError: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalNoPeekColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Contatos, 1 = Selecionados
    var showEditEventDialog by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }
    var showIncludeSelfDialog by remember { mutableStateOf(false) }
    var includeSelfDismissed by remember { mutableStateOf(false) }
    var contactsDeniedOnce by remember { mutableStateOf(false) }
    var editingParticipant by remember { mutableStateOf<Participant?>(null) }
    var contactToReview by remember { mutableStateOf<ContactItem?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (!granted) contactsDeniedOnce = true
            onPermissionResult(granted)
        }
    )

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onPermissionResult(true)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onClearError()
        }
    }

    Scaffold(
        containerColor = EmeraldNight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!isImeVisible) {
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
                            val count = uiState.selectedParticipants.size
                            Button(
                                onClick = onProceedToExclusions,
                                enabled = uiState.canProceedToExclusions,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                val label = if (count < DrawUiState.MIN_PARTICIPANTS) {
                                    stringResource(R.string.setup_cta_min, DrawUiState.MIN_PARTICIPANTS, count)
                                } else {
                                    stringResource(R.string.setup_cta_continue, count)
                                }
                                Text(label, fontWeight = FontWeight.Bold)
                                if (count >= DrawUiState.MIN_PARTICIPANTS) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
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
                .then(
                    if (isImeVisible) Modifier.imePadding()
                    else Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                )
        ) {
            // Cabeçalho Emerald Profundo: recolhe trilha e chips quando o teclado abre para maximizar a lista
            NoPeekHeroHeader(
                currentStep = DrawStep.SETUP,
                isDark = isDark,
                onToggleTheme = onToggleTheme,
                compact = isImeVisible,
                onOpenHelp = onOpenHowItWorks,
                extraContent = {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HeroEventChip(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            text = uiState.eventName.ifBlank { stringResource(R.string.setup_event_name_label) },
                            textColor = Color.White,
                            onClick = { showEditEventDialog = true }
                        )

                        val budgetText = uiState.suggestedBudget.trim().takeIf { it.isNotBlank() }
                            ?.let { "${uiState.currencySymbol} $it" }
                            ?: stringResource(R.string.setup_budget_chip_empty)

                        HeroEventChip(
                            leadingIcon = null,
                            text = budgetText,
                            textColor = Color(0xFFA7F3D0),
                            onClick = { showEditEventDialog = true }
                        )
                    }
                }
            )

            // Folha inferior elevada dedicada aos contatos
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
                    Spacer(Modifier.height(10.dp))

                    // Filtro Segmentado do Design 4: oculta durante digitação para mostrar mais contatos
                    AnimatedVisibility(visible = !isImeVisible) {
                        Column {
                            SegmentedContactsTabs(
                                activeTab = activeTab,
                                contactsCount = uiState.contacts.size,
                                selectedCount = uiState.selectedParticipants.size,
                                onSelectTab = { activeTab = it }
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }

                    // Visual tracejado do Design 4 com texto do Design 2 ("Você participa do sorteio?")
                    AnimatedVisibility(
                        visible = !includeSelfDismissed &&
                            !uiState.isSelfAlreadySelected &&
                            activeTab == 0 &&
                            !isImeVisible
                    ) {
                        Column {
                            val quickProfile = if (uiState.canQuickIncludeSelf) {
                                uiState.effectiveOrganizerProfile
                            } else {
                                null
                            }
                            DashedSelfIncludeCard(
                                quickProfileSummary = quickProfile?.let { profile ->
                                    if (!profile.phone.isNullOrBlank()) {
                                        "${profile.name} • ${profile.phone}"
                                    } else {
                                        profile.name
                                    }
                                },
                                onIncludeSelf = {
                                    if (onQuickIncludeSelf()) {
                                        includeSelfDismissed = true
                                    } else {
                                        showIncludeSelfDialog = true
                                    }
                                },
                                onDismiss = { includeSelfDismissed = true }
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }

                    // Barra "Buscar nos contatos" + Botão Limpar (✕) + Botão Adicionar Manual
                    if (activeTab == 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = { Text(stringResource(R.string.setup_search_placeholder)) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { onSearchQueryChange("") }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = stringResource(R.string.common_cancel),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                } else null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    cursorColor = MaterialTheme.colorScheme.secondary
                                ),
                                singleLine = true,
                                shape = RoundedCornerShape(13.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { showManualDialog = true },
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 15.dp)
                            ) {
                                Icon(
                                    Icons.Default.PersonAdd,
                                    contentDescription = stringResource(R.string.setup_add_manual_cd)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    if (activeTab == 1) {
                        // Aba "Selecionados (N)" — revisão, edição de nome e remoção
                        if (uiState.selectedParticipants.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.setup_empty_selected_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(top = 2.dp, bottom = 16.dp)
                            ) {
                                items(uiState.selectedParticipants, key = { it.stableId }) { participant ->
                                    SelectedParticipantRow(
                                        participant = participant,
                                        onEditName = { editingParticipant = participant },
                                        onRemove = { onRemoveParticipant(participant) }
                                    )
                                }
                            }
                        }
                    } else if (!uiState.hasContactsPermission) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Contacts,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.setup_contacts_card_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.setup_contacts_card_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(stringResource(R.string.setup_contacts_allow_btn))
                                    }
                                    if (contactsDeniedOnce) {
                                        TextButton(
                                            onClick = {
                                                val intent = Intent(
                                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                    Uri.fromParts("package", context.packageName, null)
                                                )
                                                runCatching { context.startActivity(intent) }
                                            }
                                        ) {
                                            Text(stringResource(R.string.setup_contacts_settings_btn))
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                    } else if (uiState.isLoadingContacts) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ext.contactSelectedBg)
                        }
                    } else {
                        val selectedKeys = remember(uiState.selectedParticipants) {
                            uiState.selectedParticipants
                                .mapNotNull { PhoneKeyUtils.comparisonKey(it.phone) }
                                .toSet()
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(top = 2.dp, bottom = 16.dp)
                        ) {
                            items(uiState.filteredContacts, key = { it.id }) { contact ->
                                val contactKey = PhoneKeyUtils.comparisonKey(contact.normalizedDigits)
                                val isSelected = contactKey != null && selectedKeys.contains(contactKey)
                                ContactRow(
                                    contact = contact,
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected || !contact.needsPhoneReview) {
                                            val wasFiltering = !isSelected && uiState.searchQuery.isNotEmpty()
                                            onToggleContact(contact)
                                            if (wasFiltering) {
                                                onSearchQueryChange("")
                                            }
                                        } else {
                                            contactToReview = contact
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditEventDialog) {
        EditEventDialog(
            currentEventName = uiState.eventName,
            currentBudget = uiState.suggestedBudget,
            currencySymbol = uiState.currencySymbol,
            onEventNameChange = onEventNameChange,
            onBudgetChange = onSuggestedBudgetChange,
            onDismiss = { showEditEventDialog = false }
        )
    }

    if (showManualDialog) {
        ManualParticipantDialog(
            onDismiss = { showManualDialog = false },
            onConfirm = onAddManualParticipant
        )
    }

    if (showIncludeSelfDialog) {
        val suggestedSelf = uiState.effectiveOrganizerProfile
        ManualParticipantDialog(
            initialName = suggestedSelf?.name.orEmpty(),
            initialPhone = suggestedSelf?.phone.orEmpty(),
            customTitle = stringResource(R.string.setup_dialog_self_title),
            onDismiss = { showIncludeSelfDialog = false },
            onConfirm = { name, phone ->
                val added = onIncludeSelfManually(name, phone)
                if (added) includeSelfDismissed = true
                added
            }
        )
    }

    contactToReview?.let { contact ->
        val isMissingDdd = contact.phoneNotice == LocalizedMessages.missingAreaCode()
        val dddSugerido = if (isMissingDdd) uiState.mostCommonDdd else null
        val prefilledPhone = if (dddSugerido != null) {
            "($dddSugerido) ${contact.phoneDisplay}"
        } else {
            contact.phoneDisplay
        }
        ManualParticipantDialog(
            initialName = contact.name,
            initialPhone = prefilledPhone,
            phoneReviewNotice = contact.phoneNotice ?: "conferir número",
            suggestedDdd = dddSugerido,
            onDismiss = { contactToReview = null },
            onConfirm = onAddManualParticipant
        )
    }

    editingParticipant?.let { target ->
        EditParticipantNameDialog(
            currentName = target.name,
            phone = target.phone,
            onDismiss = { editingParticipant = null },
            onConfirm = { newName -> onRenameParticipant(target, newName) }
        )
    }
}

@Composable
private fun HeroEventChip(
    leadingIcon: (@Composable () -> Unit)?,
    text: String,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(11.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        leadingIcon?.invoke()
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.72f),
            modifier = Modifier.size(13.dp)
        )
    }
}

@Composable
private fun SegmentedContactsTabs(
    activeTab: Int,
    contactsCount: Int,
    selectedCount: Int,
    onSelectTab: (Int) -> Unit
) {
    val ext = LocalNoPeekColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(13.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val tabs = listOf(
            stringResource(R.string.setup_tab_contacts, contactsCount),
            stringResource(R.string.setup_tab_selected, selectedCount)
        )
        tabs.forEachIndexed { idx, title ->
            val isSelected = activeTab == idx
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) ext.tabSelectedBg else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelectTab(idx) }
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashedSelfIncludeCard(
    quickProfileSummary: String? = null,
    onIncludeSelf: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalNoPeekColors.current
    val dashColor = ext.promptDashBorder

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(ext.promptBg)
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )
            }
            .padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.setup_include_self_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!quickProfileSummary.isNullOrBlank()) {
                Text(
                    text = quickProfileSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Button(
            onClick = onIncludeSelf,
            shape = RoundedCornerShape(9.dp),
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (ext.isDark) EmeraldSelectedDark else EmeraldDeep,
                contentColor = Color.White
            ),
            modifier = Modifier.height(32.dp)
        ) {
            Text(
                text = stringResource(R.string.setup_include_self_btn),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.setup_include_self_dismiss_cd),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun ContactRow(
    contact: ContactItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalNoPeekColors.current
    val showNotice = contact.needsPhoneReview && !contact.phoneNotice.isNullOrBlank()
    val cardShape = RoundedCornerShape(15.dp)

    val containerColor by animateColorAsState(
        targetValue = if (selected) ext.contactSelectedBg else ext.contactCardBg,
        label = "contact-card-bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> ext.contactSelectedBorder
            showNotice -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            else -> ext.contactCardBorder
        },
        label = "contact-card-border"
    )
    val avatarBg by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.18f) else ext.contactAvatarBg,
        label = "contact-avatar-bg"
    )
    val avatarText by animateColorAsState(
        targetValue = if (selected) Color.White else ext.contactAvatarFg,
        label = "contact-avatar-text"
    )
    val nameColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        label = "contact-name-color"
    )
    val subColor by animateColorAsState(
        targetValue = when {
            selected && showNotice -> Color(0xFFFDE047)
            selected -> Color.White.copy(alpha = 0.86f)
            showNotice -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "contact-sub-color"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 0.dp),
        shape = cardShape,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(role = Role.Checkbox, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contact.name.firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.ExtraBold,
                    color = avatarText
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = nameColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = if (showNotice) "${contact.phoneDisplay} • ${contact.phoneNotice}" else contact.phoneDisplay,
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Checkbox(
                checked = selected,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = ext.contactCheckBg,
                    checkmarkColor = ext.contactCheckFg,
                    uncheckedColor = ext.contactUncheckedBorder
                )
            )
        }
    }
}

@Composable
private fun SelectedParticipantRow(
    participant: Participant,
    onEditName: () -> Unit,
    onRemove: () -> Unit
) {
    val ext = LocalNoPeekColors.current
    val cardShape = RoundedCornerShape(15.dp)

    Card(
        colors = CardDefaults.cardColors(containerColor = ext.contactSelectedBg),
        shape = cardShape,
        border = BorderStroke(1.5.dp, ext.contactSelectedBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(role = Role.Button, onClick = onEditName)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = participant.name.firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = participant.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = participant.phone ?: stringResource(R.string.setup_manual_no_phone_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEditName) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = EmeraldLight,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.setup_remove_cd, participant.name),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
