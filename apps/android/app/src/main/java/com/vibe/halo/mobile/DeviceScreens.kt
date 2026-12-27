package com.vibe.halo.mobile

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibe.halo.mobile.data.*
import com.vibe.halo.mobile.notifications.NotificationBootReceiver
import kotlinx.coroutines.launch

@Composable internal fun NotificationBootCard() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(NotificationBootReceiver.isEnabled(context)) }
    HaloCard {
        Row(
            Modifier.fillMaxWidth().toggleable(enabled, role = Role.Switch, onValueChange = {
                NotificationBootReceiver.setEnabled(context, it)
                enabled = it
            }),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(tr("开机自启动"), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Switch(checked = enabled, onCheckedChange = null)
        }
    }
}

@Composable private fun DeviceNameCard(state: CompanionState, repo: CompanionRepository) {
    val scope = rememberCoroutineScope(); var edit by remember { mutableStateOf(false) }; var name by remember { mutableStateOf("") }; var error by remember { mutableStateOf(false) }
    HaloCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Glyph.Phone.image, null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(tr("这台手机"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(state.deviceName, style = MaterialTheme.typography.titleMedium)
                if (state.namePending) Text(tr("名称待同步"), fontSize = 12.sp)
            }
            ActionIcon(Glyph.Edit, "修改名称") { name = state.deviceName; error = false; edit = true }
        }
    }
    if (edit) AlertDialog(onDismissRequest = { edit = false }, title = { Text(tr("修改名称")) }, text = {
        Column {
            OutlinedTextField(name, { name = it; error = false }, singleLine = true, isError = error)
            if (error) Text(tr("名称须为 1–48 个字符，不能包含控制字符。"))
            TextButton(onClick = { edit = false; scope.launch { repo.renameDevice(null) } }) { Text(tr("恢复系统名称")) }
        }
    }, confirmButton = { TextButton(onClick = { if (runCatching { DeviceNames.checked(name) }.isSuccess) { edit = false; scope.launch { repo.renameDevice(name) } } else error = true }) { Text(tr("保存")) } }, dismissButton = { TextButton(onClick = { edit = false }) { Text(tr("取消")) } })
}

@Composable internal fun SettingsScreen(state: CompanionState, repo: CompanionRepository, onBack: () -> Unit, onSetup: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val languages = mapOf("system" to "跟随系统", "zh-CN" to "中文", "en-US" to "English")
    var showLanguages by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        PageTitle("设置", onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            DeviceNameCard(state, repo)
            HaloCard {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { showLanguages = true }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Glyph.Globe.image, null, tint = MaterialTheme.colorScheme.primary)
                    Text(tr("语言"), Modifier.padding(start = 12.dp).weight(1f), style = MaterialTheme.typography.titleMedium)
                    Box {
                        Text(tr(languages[UiLanguage.mode] ?: "跟随系统"), Modifier.widthIn(max = 125.dp), style = MaterialTheme.typography.bodyMedium)
                        DropdownMenu(expanded = showLanguages, onDismissRequest = { showLanguages = false }) {
                            languages.forEach { (mode, label) ->
                                DropdownMenuItem(text = { Text(tr(label)) }, onClick = {
                                    showLanguages = false
                                    UiLanguage.mode = mode
                                    context.getSharedPreferences("ui-preferences", Context.MODE_PRIVATE).edit().putString("language", mode).apply()
                                    com.vibe.halo.mobile.notifications.CompanionNotifications.channels(context)
                                    scope.launch { repo.refresh() }
                                })
                            }
                        }
                    }
                    Icon(Glyph.Down.image, null)
                }
                HorizontalDivider(Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = onSetup), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Glyph.Bell.image, null, tint = MaterialTheme.colorScheme.primary)
                    Text(tr("通知与后台设置"), Modifier.padding(start = 12.dp).weight(1f), style = MaterialTheme.typography.titleMedium)
                    Icon(Glyph.Next.image, null)
                }
                if (BuildConfig.FIREBASE_APP_ID.isEmpty()) Text(tr("仅前台同步，未配置推送"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            NotificationBootCard()
            NotificationRetentionCard()
            AppUpdateCard()
        }
    }
}

@Composable internal fun ComputerList(computers: List<Computer>, busy: Boolean, repo: CompanionRepository) {
    val scope = rememberCoroutineScope()
    if (computers.isEmpty()) EmptyListHint(Glyph.Computer, "暂无已配对电脑")
    computers.forEach { pc ->
        key(pc.key) {
            ComputerCard(pc, busy, onMute = { muted -> scope.launch { repo.notificationPreferences(pc.key, !muted) } },
                onRevoke = { scope.launch { repo.revoke(pc.key) } })
        }
    }
}

@Composable internal fun ComputerCard(pc: Computer, busy: Boolean, onMute: (Boolean) -> Unit, onRevoke: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("notification-preferences", Context.MODE_PRIVATE) }
    val preference = "${pc.pcId}:muted"
    var muted by remember(preference) { mutableStateOf(preferences.getBoolean(preference, false)) }
    DisposableEffect(preferences, preference) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            if (key == preference) muted = prefs.getBoolean(preference, false)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    var details by rememberSaveable { mutableStateOf(false) }
    var revoke by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(18.dp), color = colors.surface) {
        Column {
            Row(Modifier.fillMaxWidth().semantics { stateDescription = tr(if (details) "已展开" else "已收起") }.clickable(onClickLabel = tr("连接详情")) { details = !details }
                .padding(start = 14.dp, end = 10.dp, top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(if (pc.online) colors.primaryContainer else colors.surfaceVariant, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(Glyph.Computer.image, null, tint = if (pc.online) colors.onPrimaryContainer else colors.onSurfaceVariant)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
                    Text(pc.name, fontWeight = FontWeight.SemiBold, maxLines = if (details) Int.MAX_VALUE else 1, overflow = TextOverflow.Ellipsis)
                    Text(tr(if (!pc.online) "离线" else if (pc.transport == "lan") "局域网" else "云端"),
                        color = if (pc.online) colors.primary else colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                ActionIcon(if (muted) Glyph.Muted else Glyph.Bell, if (muted) "恢复提醒" else "静音", !busy) { onMute(!muted) }
                Icon(if (details) Glyph.Up.image else Glyph.Down.image, null, Modifier.size(20.dp), tint = colors.onSurfaceVariant)
            }
            if (details) Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                HorizontalDivider(color = colors.outlineVariant)
                Text(pc.origin, Modifier.padding(vertical = 10.dp), style = MaterialTheme.typography.bodySmall)
                val scopes = pc.grant.getJSONArray("scopes")
                Text((0 until scopes.length()).joinToString(" · ") {
                    tr(when (scopes.getString(it)) {
                        "events.read" -> "查看事件"
                        "history.read" -> "读取历史"
                        "approvals.decide" -> "提交审批"
                        "questions.answer" -> "精确回答"
                        "reminders.dismiss" -> "关闭提醒"
                        else -> "长期授权"
                    })
                }, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                TextButton(enabled = !busy, onClick = { revoke = true }, modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.error)) { Text(tr("撤销连接")) }
            }
        }
    }
    if (revoke) AlertDialog(onDismissRequest = { revoke = false }, title = { Text(tr("撤销连接？")) }, text = {
        Text(pc.name + "\n\n" + tr("清除手机上的相关缓存。离线电脑收到撤销后，局域网权限才会关闭。"))
    }, confirmButton = {
        TextButton(enabled = !busy, onClick = { revoke = false; onRevoke() },
            colors = ButtonDefaults.textButtonColors(contentColor = colors.error)) { Text(tr("撤销")) }
    }, dismissButton = { TextButton(onClick = { revoke = false }) { Text(tr("取消")) } })
}
