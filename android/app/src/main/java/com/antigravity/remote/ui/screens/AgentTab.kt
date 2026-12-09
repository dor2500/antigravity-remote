package com.antigravity.remote.ui.screens

import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.antigravity.remote.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.remote.data.AgentModel
import com.antigravity.remote.data.AgentState
import com.antigravity.remote.data.PermissionRequest
import com.antigravity.remote.ui.RemoteUiState
import com.antigravity.remote.ui.components.AgentLogLine
import com.antigravity.remote.ui.components.LogList
import com.antigravity.remote.ui.components.Ltr
import com.antigravity.remote.ui.theme.AccentBlue
import com.antigravity.remote.ui.theme.BgPrimary
import com.antigravity.remote.ui.theme.BgSecondary
import com.antigravity.remote.ui.theme.BgTertiary
import com.antigravity.remote.ui.theme.BorderSubtle
import com.antigravity.remote.ui.theme.StatusAmber
import com.antigravity.remote.ui.theme.StatusGreen
import com.antigravity.remote.ui.theme.StatusRed
import com.antigravity.remote.ui.theme.TextPrimary
import com.antigravity.remote.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentTab(
    uiState: RemoteUiState,
    onSendPrompt: (String) -> Unit,
    onAction: (String) -> Unit,
    onCopy: (String, Int) -> Unit,
    onShowIdeConversations: () -> Unit,
    onLeaveIdeConversation: () -> Unit,
    onLoadModels: () -> Unit,
    onSelectModel: (String) -> Unit
) {
    var prompt by rememberSaveable { mutableStateOf("") }
    var showModelSheet by remember { mutableStateOf(false) }
    val agent = uiState.bridgeStatus.agent
    val inIde = agent.mode == "ide"
    val busy = agent.state == AgentState.WORKING || agent.state == AgentState.AWAITING_PERMISSION || agent.state == AgentState.STARTING
    val currentModelName = remember(agent.currentModelId, agent.models) {
        agent.models.firstOrNull { it.id == agent.currentModelId }?.name ?: agent.currentModelId
    }

    if (showModelSheet) {
        ModelSelectorSheet(
            models = agent.models,
            currentModelId = agent.currentModelId,
            loading = uiState.modelsLoading,
            onDismiss = { showModelSheet = false },
            onSelect = { modelId ->
                onSelectModel(modelId)
                showModelSheet = false
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (inIde) {
                        Text(
                            text = stringResource(R.string.ide_badge),
                            color = AccentBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .background(AccentBlue.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = agent.title ?: stringResource(R.string.agent_default_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val sub = when {
                    inIde -> stringResource(R.string.agent_sub_ide)
                    !agent.available -> stringResource(R.string.agent_sub_no_cli)
                    agent.queued > 0 -> pluralStringResource(R.plurals.agent_queued, agent.queued, agent.queued)
                    else -> stringResource(R.string.agent_sub_hint)
                }
                Text(sub, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            IconButton(onClick = { onCopy(uiState.agentLogs.copyText(), R.string.label_output) }) {
                Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.copy_output), tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
            SessionMenu(
                inIde = inIde,
                ideAvailable = uiState.bridgeStatus.ideConversations,
                onAction = onAction,
                onShowIdeConversations = onShowIdeConversations,
                onLeaveIdeConversation = onLeaveIdeConversation
            )
        }

        if (!inIde && agent.available) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModelSelectorChip(
                    label = currentModelName ?: stringResource(R.string.model_default),
                    loading = uiState.modelsLoading && agent.models.isEmpty(),
                    onClick = {
                        if (agent.models.isEmpty()) onLoadModels()
                        showModelSheet = true
                    }
                )
            }
        }

        LogList(
            entries = uiState.agentLogs,
            emptyText = stringResource(R.string.agent_empty),
            onLongPress = { onCopy(it.message, R.string.label_message) },
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { AgentLogLine(it) }

        uiState.permission?.let { PermissionCard(it, onApprove = { onAction("approve") }, onReject = { onAction("reject") }) }

        QuickActions(
            hasPermission = uiState.permission != null,
            busy = busy,
            onAction = onAction
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgSecondary)
                .padding(start = 12.dp, end = 8.dp, top = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = { Text(if (busy) stringResource(R.string.prompt_hint_busy) else stringResource(R.string.prompt_hint)) },
                minLines = 1,
                maxLines = 6,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = BgPrimary,
                    unfocusedContainerColor = BgPrimary
                )
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (prompt.isNotBlank()) {
                        onSendPrompt(prompt.trim())
                        prompt = ""
                    }
                },
                enabled = prompt.isNotBlank(),
                modifier = Modifier.padding(bottom = 4.dp).size(48.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = AccentBlue,
                    contentColor = BgPrimary,
                    disabledContainerColor = BgTertiary,
                    disabledContentColor = TextSecondary
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.send_prompt))
            }
        }
    }
}

@Composable
private fun SessionMenu(
    inIde: Boolean,
    ideAvailable: Boolean,
    onAction: (String) -> Unit,
    onShowIdeConversations: () -> Unit,
    onLeaveIdeConversation: () -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.session_options), tint = TextSecondary)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = BgTertiary) {
            DropdownMenuItem(
                text = { Text(if (ideAvailable) stringResource(R.string.menu_ide_conversations) else stringResource(R.string.menu_ide_conversations_off)) },
                enabled = ideAvailable,
                onClick = { open = false; onShowIdeConversations() }
            )
            if (inIde) {
                DropdownMenuItem(text = { Text(stringResource(R.string.menu_leave_ide)) }, onClick = { open = false; onLeaveIdeConversation() })
            } else {
                DropdownMenuItem(text = { Text(stringResource(R.string.menu_new_session)) }, onClick = { open = false; onAction("restart") })
                DropdownMenuItem(text = { Text(stringResource(R.string.menu_retry)) }, onClick = { open = false; onAction("retry") })
            }
        }
    }
}

@Composable
private fun PermissionCard(request: PermissionRequest, onApprove: () -> Unit, onReject: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(StatusAmber.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
            .border(1.dp, StatusAmber.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.permission_title, stringResource(verb(request.kind))), color = StatusAmber, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
        Ltr { Text(
            text = request.detail.ifEmpty { request.title },
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = TextPrimary,
            maxLines = 8,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(top = 10.dp)
                .fillMaxWidth()
                .heightIn(min = 20.dp)
                .background(BgPrimary, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) }
        Row(modifier = Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text(stringResource(R.string.reject), color = StatusRed)
            }
            Button(
                onClick = onApprove,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StatusGreen, contentColor = BgPrimary)
            ) {
                Text(stringResource(R.string.approve), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun verb(kind: String): Int = when (kind) {
    "execute" -> R.string.verb_execute
    "edit" -> R.string.verb_edit
    "delete" -> R.string.verb_delete
    "fetch" -> R.string.verb_fetch
    "read" -> R.string.verb_read
    else -> R.string.verb_other
}

@Composable
private fun QuickActions(hasPermission: Boolean, busy: Boolean, onAction: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgSecondary)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActionButton(stringResource(R.string.approve), Icons.Default.Check, StatusGreen, hasPermission, Modifier.weight(1f)) { onAction("approve") }
        ActionButton(stringResource(R.string.reject), Icons.Default.Close, StatusRed, hasPermission, Modifier.weight(1f)) { onAction("reject") }
        ActionButton(stringResource(R.string.stop), Icons.Default.Stop, StatusAmber, busy, Modifier.weight(1f)) { onAction("stop") }
        ActionButton(stringResource(R.string.clear), Icons.Default.DeleteSweep, TextSecondary, true, Modifier.weight(1f)) { onAction("clear") }
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = color.copy(alpha = 0.16f),
            contentColor = color,
            disabledContainerColor = BgTertiary.copy(alpha = 0.6f),
            disabledContentColor = TextSecondary.copy(alpha = 0.45f)
        )
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
private fun ModelSelectorChip(
    label: String,
    loading: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = BgTertiary,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(13.dp), strokeWidth = 2.dp, color = AccentBlue)
            } else {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(6.dp))
            Ltr {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = stringResource(R.string.model_select), tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModelSelectorSheet(
    models: List<AgentModel>,
    currentModelId: String?,
    loading: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = BgSecondary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.model_sheet_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
            HorizontalDivider(color = BorderSubtle)
            when {
                loading && models.isEmpty() -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AccentBlue)
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.model_loading), color = TextSecondary, fontSize = 14.sp)
                    }
                }
                models.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.model_none),
                        color = TextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(20.dp)
                    )
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                        items(models, key = { it.id }) { model ->
                            val selected = model.id == currentModelId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(model.id) }
                                    .background(if (selected) AccentBlue.copy(alpha = 0.12f) else Color.Transparent)
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    Ltr {
                                        Text(
                                            text = model.name,
                                            color = if (selected) AccentBlue else TextPrimary,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (selected) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.Default.Check, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
