package com.v2ray.ang.ui.goo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v2ray.ang.R
import com.v2ray.ang.ui.main.MainAction
import com.v2ray.ang.ui.main.MainDestination
import com.v2ray.ang.ui.main.MainStatus
import com.v2ray.ang.ui.main.MainViewModel
import com.v2ray.ang.ui.main.ServerRowUiModel

/**
 * Adapter between v2rayNG's existing MainViewModel and the GOO screen.
 *
 * Nothing below touches the engine: connect/disconnect, import, edit, delete, share, search
 * and the ping tests all go through the MainAction values the app already had, so the redesign
 * changes what he sees, not what the app can do.
 */
@Composable
fun GooMainScreen(
    mainViewModel: MainViewModel,
    onAction: (MainAction) -> Unit,
    onNavigate: (MainDestination) -> Unit
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val groupState by mainViewModel
        .serverGroupState(uiState.selectedGroupId)
        .collectAsStateWithLifecycle()

    var menuRow by remember { mutableStateOf<GooConfigRow?>(null) }
    var query by remember { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current

    val rows: List<ServerRowUiModel> = groupState.rows
    val byGuid = remember(rows) { rows.associateBy { it.guid } }

    val failed = (uiState.status as? MainStatus.ConnectionTest)?.result?.let {
        it.delayMillis <= 0L || it.errorMessage.isNotBlank()
    } ?: false

    val state = when {
        uiState.isRunning && uiState.status is MainStatus.Connected -> GooConnState.Connected
        uiState.isRunning -> GooConnState.Connecting
        failed -> GooConnState.Failed
        else -> GooConnState.Idle
    }

    // A short tick on connect and disconnect only; state updates stay silent.
    var lastStable by remember { mutableStateOf(state) }
    LaunchedEffect(state) {
        if (state != lastStable) {
            if (state == GooConnState.Connected || state == GooConnState.Idle) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            if (state == GooConnState.Connected || state == GooConnState.Idle ||
                state == GooConnState.Failed
            ) {
                lastStable = state
            }
        }
    }

    val model = GooHomeModel(
        state = state,
        statusLine = mainViewModel.formatStatus(uiState.status),
        failureReason = (uiState.status as? MainStatus.ConnectionTest)?.result?.errorMessage
            ?.takeIf { it.isNotBlank() },
        configs = rows.map { row ->
            GooConfigRow(
                guid = row.guid,
                name = row.remarks.ifBlank { row.statistics },
                subtitle = row.statistics,
                ping = if (row.testDelayMillis > 0L) "${row.testDelayMillis} ms" else null,
                pingGood = row.testDelayMillis in 1L..300L,
                active = row.guid == uiState.selectedGuid
            )
        },
        activeGuid = uiState.selectedGuid,
        showSearch = rows.size > 6,
        query = query
    )

    GooTheme {
        Box(Modifier.fillMaxSize()) {
            GooHomeScreen(
                model = model,
                onToggle = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAction(MainAction.ToggleService)
                },
                onRetry = {
                    if (uiState.isRunning) onAction(MainAction.RestartService)
                    else onAction(MainAction.ToggleService)
                },
                onOpenLog = { onNavigate(MainDestination.Logcat) },
                onOpenSettings = { onNavigate(MainDestination.Settings) },
                onOpenMenu = { onNavigate(MainDestination.Settings) },
                onAdd = { onAction(MainAction.ImportClipboard) },
                onPickFastest = { onAction(MainAction.AutoSelectFastest) },
                onSearch = { q ->
                    query = q
                    onAction(MainAction.Search(q))
                },
                onLongPress = { menuRow = it }
            )

            menuRow?.let { row ->
                val source = byGuid[row.guid]
                GooConfigMenu(
                    row = row,
                    onDismiss = { menuRow = null },
                    onEdit = {
                        source?.let { onAction(MainAction.EditServer(it.guid, it.profile)) }
                        menuRow = null
                    },
                    onSetActive = {
                        onAction(MainAction.SelectServer(row.guid))
                        menuRow = null
                    },
                    onCopyLink = {
                        onAction(MainAction.ShareClipboard(row.guid))
                        menuRow = null
                    },
                    onShare = {
                        onAction(MainAction.ShareQRCode(row.guid))
                        menuRow = null
                    },
                    onDelete = {
                        onAction(MainAction.RemoveServer(row.guid))
                        menuRow = null
                    }
                )
            }
        }
    }
}
