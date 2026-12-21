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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import br.com.amigosecreto.app.R
import br.com.amigosecreto.app.domain.model.ContactItem
import br.com.amigosecreto.app.domain.model.Participant
import br.com.amigosecreto.app.domain.util.LocalizedMessages
import br.com.amigosecreto.app.domain.util.PhoneKeyUtils
import br.com.amigosecreto.app.ui.components.EditParticipantNameDialog
import br.com.amigosecreto.app.ui.components.ManualParticipantDialog
import br.com.amigosecreto.app.ui.theme.EmeraldDeep
import br.com.amigosecreto.app.ui.theme.EmeraldLight
import br.com.amigosecreto.app.ui.theme.EmeraldTint
import br.com.amigosecreto.app.ui.theme.EmeraldTintBorder
import br.com.amigosecreto.app.ui.theme.EmeraldUnchecked
import br.com.amigosecreto.app.ui.viewmodel.DrawUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawSetupScreen(
    uiState: DrawUiState,
    onEventNameChange: (String) -> Unit,
    onSuggestedBudgetChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onToggleContact: (ContactItem) -> Unit,
    onAddManualParticipant: (String, String) -> Boolean,
    onRenameParticipant: (Participant, String) -> Boolean,
    onRemoveParticipant: (Participant) -> Unit,
    onProceedToExclusions: () -> Unit,
    onOpenHowItWorks: () -> Unit,
    onClearError: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.setup_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenHowItWorks) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = stringResource(R.string.setup_help_cd),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.secondary
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    val count = uiState.selectedParticipants.size
                    Button(
                        onClick = onProceedToExclusions,
                        enabled = uiState.canProceedToExclusions,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        val label = if (count < DrawUiState.MIN_PARTICIPANTS) {
                            stringResource(R.string.setup_cta_min, DrawUiState.MIN_PARTICIPANTS, count)
                        } else {
                            stringResource(R.string.setup_cta_continue, count)
                        }
                        Text(label, fontWeight = FontWeight.Bold)
                        if (count >= DrawUiState.MIN_PARTICIPANTS) {
                            Spacer(Modifier.width(10.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                cursorColor = MaterialTheme.colorScheme.secondary
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.eventName,
                        onValueChange = onEventNameChange,
                        label = { Text(stringResource(R.string.setup_event_name_label)) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.suggestedBudget,
                        onValueChange = onSuggestedBudgetChange,
                        label = { Text(stringResource(R.string.setup_budget_label)) },
                        prefix = { Text("${uiState.currencySymbol} ") },
                        placeholder = { Text(stringResource(R.string.setup_budget_placeholder)) },
                        singleLine = true,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            AnimatedVisibility(visible = !includeSelfDismissed) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = EmeraldTint),
                        border = BorderStroke(1.dp, EmeraldTintBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.setup_include_self_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep
                                )
                                Text(
                                    text = stringResource(R.string.setup_include_self_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = { showIncludeSelfDialog = true }) {
                                Text(
                                    text = stringResource(R.string.setup_include_self_btn),
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep
                                )
                            }
                            IconButton(
                                onClick = { includeSelfDismissed = true },
                                modifier = Modifier.size(28.dp)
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
                }
            }

            AnimatedVisibility(visible = uiState.selectedParticipants.isNotEmpty()) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.setup_selected_header, uiState.selectedParticipants.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.selectedParticipants) { participant ->
                            val removeLabel = stringResource(R.string.setup_remove_cd, participant.name)
                            InputChip(
                                selected = true,
                                onClick = { editingParticipant = participant },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                label = { Text(participant.name) },
                                trailingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable(
                                                role = Role.Button,
                                                onClickLabel = removeLabel
                                            ) { onRemoveParticipant(participant) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = removeLabel,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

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
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { showManualDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Icon(
                        Icons.Default.PersonAdd,
                        contentDescription = stringResource(R.string.setup_add_manual_cd)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (!uiState.hasContactsPermission) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                                fontWeight = FontWeight.SemiBold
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
            } else if (uiState.isLoadingContacts) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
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
                                    onToggleContact(contact)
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

    if (showManualDialog) {
        ManualParticipantDialog(
            onDismiss = { showManualDialog = false },
            onConfirm = onAddManualParticipant
        )
    }

    if (showIncludeSelfDialog) {
        ManualParticipantDialog(
            customTitle = stringResource(R.string.setup_dialog_self_title),
            onDismiss = { showIncludeSelfDialog = false },
            onConfirm = { name, phone ->
                val added = onAddManualParticipant(name, phone)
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
private fun ContactRow(
    contact: ContactItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val showNotice = contact.needsPhoneReview && !contact.phoneNotice.isNullOrBlank()
    val cardShape = RoundedCornerShape(14.dp)

    val containerColor by animateColorAsState(
        targetValue = if (selected) EmeraldDeep else EmeraldTint,
        label = "contact-card-bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> EmeraldDeep
            showNotice -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            else -> EmeraldTintBorder
        },
        label = "contact-card-border"
    )
    val avatarBg by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.18f) else Color.White,
        label = "contact-avatar-bg"
    )
    val avatarText by animateColorAsState(
        targetValue = if (selected) Color.White else EmeraldDeep,
        label = "contact-avatar-text"
    )
    val nameColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        label = "contact-name-color"
    )
    val subColor by animateColorAsState(
        targetValue = when {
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
                .heightIn(min = 64.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contact.name.firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.Bold,
                    color = avatarText
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = nameColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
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
                    checkedColor = EmeraldLight,
                    checkmarkColor = EmeraldDeep,
                    uncheckedColor = EmeraldUnchecked
                )
            )
        }
    }
}
