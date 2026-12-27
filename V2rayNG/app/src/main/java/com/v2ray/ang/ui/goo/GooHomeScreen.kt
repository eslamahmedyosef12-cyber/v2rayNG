package com.v2ray.ang.ui.goo

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R

/** What the circle is doing right now. Derived by the adapter from MainUiState. */
enum class GooConnState { Idle, Connecting, Connected, Failed }

data class GooConfigRow(
    val guid: String,
    val name: String,
    val subtitle: String,
    val ping: String?,
    val pingGood: Boolean = false,
    val active: Boolean = false
)

data class GooHomeModel(
    val state: GooConnState = GooConnState.Idle,
    val statusLine: String = "",
    val failureReason: String? = null,
    val configs: List<GooConfigRow> = emptyList(),
    val activeGuid: String? = null,
    val showSearch: Boolean = false,
    val query: String = ""
)

/**
 * The one screen. Everything else in the app is reachable from here but never in the way:
 * one circle that is the only obvious target, one list, two quiet links at the bottom.
 */
@Composable
fun GooHomeScreen(
    model: GooHomeModel,
    onToggle: () -> Unit,
    onRetry: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMenu: () -> Unit,
    onAdd: () -> Unit,
    onPickFastest: () -> Unit,
    onSearch: (String) -> Unit,
    onLongPress: (GooConfigRow) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GooColors.Background)
    ) {
        GooTopBar(onOpenMenu = onOpenMenu, onOpenSettings = onOpenSettings)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            GooConnectCircle(state = model.state, onClick = onToggle)
        }
        Spacer(Modifier.height(20.dp))
        GooStateBlock(model = model, onRetry = onRetry, onOpenLog = onOpenLog)
        Spacer(Modifier.height(16.dp))
        if (model.configs.isEmpty()) {
            GooEmptyState(onAdd = onAdd, modifier = Modifier.weight(1f))
        } else {
            GooConfigSection(
                model = model,
                onAdd = onAdd,
                onPickFastest = onPickFastest,
                onSearch = onSearch,
                onLongPress = onLongPress,
                modifier = Modifier.weight(1f)
            )
        }
        GooFooterLinks(onOpenLog = onOpenLog, onOpenSettings = onOpenSettings)
    }
}

@Composable
private fun GooTopBar(onOpenMenu: () -> Unit, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsDot(onClick = onOpenSettings)
        Spacer(Modifier.weight(1f))
        Text(
            text = "GOO VPN",
            style = MaterialTheme.typography.titleLarge,
            color = GooColors.TextPrimary
        )
        Spacer(Modifier.size(14.dp))
        MenuGlyph(onClick = onOpenMenu)
    }
}

@Composable
private fun MenuGlyph(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(3) {
            Box(
                Modifier
                    .padding(vertical = 3.dp)
                    .size(width = 22.dp, height = 2.dp)
                    .background(GooColors.TextSecondary, RoundedCornerShape(1.dp))
            )
        }
    }
}

@Composable
private fun SettingsDot(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(22.dp)) {
            drawCircle(
                color = GooColors.TextSecondary,
                radius = size.minDimension / 2 - 2f,
                style = Stroke(width = 2.5f)
            )
            drawCircle(color = GooColors.TextSecondary, radius = size.minDimension / 6)
        }
    }
}

@Composable
private fun GooConnectCircle(state: GooConnState, onClick: () -> Unit) {
    val ringColor by animateColorAsState(
        targetValue = when (state) {
            GooConnState.Connected -> GooColors.Green
            GooConnState.Failed -> GooColors.Red
            GooConnState.Connecting -> GooColors.Gold
            GooConnState.Idle -> GooColors.GoldDim
        },
        animationSpec = tween(350),
        label = "ring"
    )
    val fillColor by animateColorAsState(
        targetValue = when (state) {
            GooConnState.Connected -> GooColors.GreenDeep
            GooConnState.Failed -> GooColors.RedDeep
            else -> GooColors.Surface
        },
        animationSpec = tween(350),
        label = "fill"
    )
    val glyphColor by animateColorAsState(
        targetValue = when (state) {
            GooConnState.Connected -> GooColors.Green
            GooConnState.Failed -> GooColors.Red
            GooConnState.Connecting -> GooColors.GoldDim
            GooConnState.Idle -> GooColors.GoldDim
        },
        animationSpec = tween(350),
        label = "glyph"
    )
    val spin = rememberInfiniteTransition(label = "spin")
    val sweep by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Box(
        modifier = Modifier
            .size(190.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawCircle(color = fillColor, radius = size.minDimension / 2 - inset)
            drawCircle(
                color = ringColor,
                radius = size.minDimension / 2 - inset,
                style = Stroke(width = stroke)
            )
            if (state == GooConnState.Connecting) {
                drawArc(
                    color = GooColors.Gold,
                    startAngle = sweep,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            // power glyph
            val cx = size.width / 2
            val cy = size.height / 2
            val r = size.minDimension * 0.16f
            drawArc(
                color = glyphColor,
                startAngle = -60f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )
            drawLine(
                color = glyphColor,
                start = Offset(cx, cy - r * 1.35f),
                end = Offset(cx, cy - r * 0.1f),
                strokeWidth = 7.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun GooStateBlock(model: GooHomeModel, onRetry: () -> Unit, onOpenLog: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(targetState = model.state, label = "state") { state ->
            val (label, color) = when (state) {
                GooConnState.Connected -> stringResource(R.string.goo_state_connected) to GooColors.Green
                GooConnState.Connecting -> stringResource(R.string.goo_state_connecting) to GooColors.TextPrimary
                GooConnState.Failed -> stringResource(R.string.goo_state_failed) to GooColors.Red
                GooConnState.Idle -> stringResource(R.string.goo_state_idle) to GooColors.TextPrimary
            }
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall,
                color = color,
                textAlign = TextAlign.Center
            )
        }
        val sub = when (model.state) {
            GooConnState.Failed -> model.failureReason ?: ""
            else -> model.statusLine
        }
        if (sub.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            // Each value gets its own Text so it is laid out as its own run, and the row follows
            // the layout direction: in Arabic the first value (the timer) sits on the right and
            // the line reads time, data, speed. One Text for the whole line lets bidi reshuffle
            // the pieces and strands the speed on the wrong side.
            Row(
                modifier = Modifier.padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                sub.split(" · ").filter { it.isNotBlank() }.forEachIndexed { index, part ->
                    if (index > 0) {
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GooColors.TextDim,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                    Text(
                        text = part,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GooColors.TextSecondary
                    )
                }
            }
        }
        if (model.state == GooConnState.Failed) {
            Row(
                modifier = Modifier.padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onRetry) {
                    Text(stringResource(R.string.goo_retry), color = GooColors.Gold)
                }
                TextButton(onClick = onOpenLog) {
                    Text(stringResource(R.string.goo_open_log), color = GooColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun GooEmptyState(onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = GooColors.Surface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GooColors.Outline, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .border(2.dp, GooColors.Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", style = MaterialTheme.typography.headlineSmall, color = GooColors.Gold)
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.goo_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = GooColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.goo_empty_sub),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GooColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Surface(
            color = GooColors.Gold,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onAdd)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.goo_add),
                    style = MaterialTheme.typography.labelLarge,
                    color = GooColors.OnGold
                )
            }
        }
    }
}

@Composable
private fun GooConfigSection(
    model: GooHomeModel,
    onAdd: () -> Unit,
    onPickFastest: () -> Unit,
    onSearch: (String) -> Unit,
    onLongPress: (GooConfigRow) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = GooColors.SurfaceHigh,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onAdd)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", style = MaterialTheme.typography.titleLarge, color = GooColors.Gold)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.goo_your_codes),
                style = MaterialTheme.typography.titleMedium,
                color = GooColors.TextPrimary
            )
        }
        if (model.configs.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onPickFastest) {
                    Text(
                        text = stringResource(R.string.goo_pick_fastest),
                        color = GooColors.Gold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        if (model.showSearch) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = model.query,
                onValueChange = onSearch,
                singleLine = true,
                placeholder = {
                    Text(stringResource(R.string.goo_search_hint), color = GooColors.TextDim)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(model.configs, key = { it.guid }) { row ->
                GooConfigCard(row = row, onLongPress = onLongPress)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GooConfigCard(row: GooConfigRow, onLongPress: (GooConfigRow) -> Unit) {
    Surface(
        color = if (row.active) GooColors.SurfaceHigh else GooColors.Surface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (row.active) 1.5.dp else 1.dp,
                color = if (row.active) GooColors.Gold else GooColors.Outline,
                shape = RoundedCornerShape(20.dp)
            )
            .combinedClickable(
                onClick = { },
                onLongClick = { onLongPress(row) }
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PingPill(ping = row.ping, good = row.pingGood)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = row.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = GooColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = row.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = GooColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (row.active) {
                Spacer(Modifier.size(10.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(GooColors.Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", style = MaterialTheme.typography.bodySmall, color = GooColors.OnGold)
                }
            }
        }
    }
}

@Composable
private fun PingPill(ping: String?, good: Boolean) {
    val color = when {
        ping == null -> GooColors.TextDim
        good -> GooColors.Green
        else -> GooColors.Gold
    }
    Surface(color = GooColors.SurfaceHigh, shape = RoundedCornerShape(12.dp)) {
        Text(
            text = ping ?: "—",
            style = MaterialTheme.typography.bodySmall,
            color = color,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun GooFooterLinks(onOpenLog: () -> Unit, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onOpenLog) {
            Text(stringResource(R.string.goo_log), color = GooColors.TextSecondary)
        }
        Text("·", color = GooColors.TextDim)
        TextButton(onClick = onOpenSettings) {
            Text(stringResource(R.string.goo_settings), color = GooColors.TextSecondary)
        }
    }
}

/** Long-press menu for one config. Drawn as a plain sheet so it needs no experimental API. */
@Composable
fun GooConfigMenu(
    row: GooConfigRow,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onSetActive: () -> Unit,
    onCopyLink: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = GooColors.Surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = row.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = GooColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                MenuEntry(stringResource(R.string.goo_menu_edit), GooColors.TextPrimary, onEdit)
                MenuEntry(stringResource(R.string.goo_menu_set_active), GooColors.TextPrimary, onSetActive)
                MenuEntry(stringResource(R.string.goo_menu_copy), GooColors.TextPrimary, onCopyLink)
                MenuEntry(stringResource(R.string.goo_menu_share), GooColors.TextPrimary, onShare)
                MenuEntry(stringResource(R.string.goo_menu_delete), GooColors.Red, onDelete)
            }
        }
    }
}

@Composable
private fun MenuEntry(label: String, color: Color, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    )
}
