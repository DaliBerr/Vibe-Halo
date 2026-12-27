package com.vibe.halo.mobile

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibe.halo.mobile.data.*
import kotlinx.coroutines.launch

@Composable fun CompanionApp(repo: CompanionRepository, target: Triple<String, String, String>?, consumed: () -> Unit) {
    val state by repo.state.collectAsState()
    CompanionContent(repo, state, target, consumed)
}

internal val CompanionState.pairedComputers get() = computers.filter { it.state == "active" }

@Composable internal fun CompanionContent(repo: CompanionRepository, state: CompanionState, target: Triple<String, String, String>?, consumed: () -> Unit) {
    val scope = rememberCoroutineScope(); val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("onboarding", Context.MODE_PRIVATE) }
    var introComplete by remember { mutableStateOf(prefs.getBoolean("complete", false)) }
    var setup by rememberSaveable { mutableStateOf(false) }; var pairing by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableIntStateOf(0) }; var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var historySelection by rememberSaveable { mutableStateOf<String?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    val computers = state.pairedComputers
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(state.loaded) {
        if (state.loaded && !prefs.getBoolean("initialized", false)) {
            introComplete = SetupProgress(context).initialize(computers.isNotEmpty())
        }
    }
    LaunchedEffect(state.message) { if (state.message.isNotEmpty()) snack.showSnackbar(tr(state.message)) }
    LaunchedEffect(target, state.events, introComplete) {
        if (introComplete) target?.let { t -> state.events.find { it.summary.optString("pcId") == t.first && it.summary.optString("eventId") == t.second && it.summary.optString("pcSessionEpoch") == t.third }?.let { selected = it.key; historySelection = null; consumed() } }
    }
    val onlineHistory = computers.filter { it.online && it.permits("history.read") }.map { it.key }
    LaunchedEffect(tab, onlineHistory, introComplete) {
        if (introComplete && tab == 1) onlineHistory.forEach { repo.loadHistory(it) }
    }
    val event = state.events.find { it.key == selected }
    LaunchedEffect(state.loaded, event?.key, selected) {
        if (state.loaded && event == null && selected != null) selected = null
    }
    val home = state.loaded && introComplete && !pairing && !setup && !settings && event == null && historySelection == null
    BackHandler(!home && introComplete) {
        when {
            pairing -> pairing = false
            setup -> setup = false
            historySelection != null -> historySelection = null
            event != null -> selected = null
            else -> settings = false
        }
    }
    val tabs = listOf("待处理" to Glyph.Inbox, "历史记录" to Glyph.History, "设备" to Glyph.Computer)
    val pending = state.events.filter { it.summary.optString("state") == "pending" }.sortedByDescending { it.summary.optString("createdAt") }
    Scaffold(snackbarHost = { SnackbarHost(snack) }, bottomBar = {
        if (home) NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
            tabs.forEachIndexed { i, item ->
                NavigationBarItem(selected = tab == i, onClick = { tab = i },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer),
                    icon = {
                        BadgedBox(badge = { if (i == 0 && pending.isNotEmpty()) Badge { Text(pending.size.toString()) } }) {
                            Icon(item.second.image, tr(item.first))
                        }
                    })
            }
        }
    }) { padding -> Box(Modifier.padding(padding).fillMaxSize()) {
        when {
            !state.loaded && state.loadError -> Column(Modifier.align(Alignment.Center).padding(24.dp)) {
                Text(tr("无法读取已保存的设备。数据已保留，请重试。"))
                Button(enabled = !state.busy, onClick = { scope.launch { repo.load() } }) { Text(tr("重试")) }
            }
            !state.loaded -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            pairing -> PairingScreen(state, repo, Modifier) { pairing = false }
            !introComplete || setup -> SetupScreen(!introComplete, computers.isNotEmpty(), { pairing = true }, onDone = {
                introComplete = true; setup = false; prefs.edit().putBoolean("complete", true).apply()
            }, pairingContent = { PairingScreen(state, repo, Modifier, embedded = true) {} })
            historySelection != null -> HistoryDetailScreen(state, historySelection!!, repo) { historySelection = null }
            event != null -> EventScreen(event, state, repo, Modifier) { selected = null }
            settings -> SettingsScreen(state, repo, onBack = { settings = false }, onSetup = {
                SetupProgress(context).step = 0
                setup = true
            })
            else -> Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                PageTitle(tabs[tab].first) {
                    if (tab == 2) {
                        ActionIcon(Glyph.Settings, "设置") { settings = true }
                        FilledIconButton(onClick = { pairing = true }) { Icon(Glyph.Add.image, tr("连接电脑")) }
                    } else if (state.busy) {
                        CircularProgressIndicator(Modifier.padding(14.dp).size(20.dp), strokeWidth = 2.dp)
                    } else ActionIcon(Glyph.Refresh, "刷新") {
                        scope.launch {
                            repo.refresh()
                            if (tab == 1) repo.state.value.pairedComputers.filter { it.online && it.permits("history.read") }
                                .forEach { repo.loadHistory(it.key) }
                        }
                    }
                }
                key(tab) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        when (tab) {
                            0 -> {
                                if (computers.isEmpty()) EmptyListHint(Glyph.Computer, "先连接你的电脑") { pairing = true }
                                else {
                                    val online = computers.count { it.online }
                                    Text(UiLanguage.onlineCount(online), Modifier.padding(bottom = 14.dp), style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (pending.isEmpty()) EmptyListHint(Glyph.Check, "暂无待处理请求")
                                    pending.forEach { item -> EventCard(item, state) { selected = item.key } }
                                }
                            }
                            1 -> HistoryList(state, onEvent = { historySelection = "event:$it" }, onHistory = { item ->
                                val id = item.record.getString("id")
                                historySelection = "${item.computerKey}/$id"
                                scope.launch { repo.loadHistoryDetail(item.computerKey, id) }
                            })
                            else -> ComputerList(computers, state.busy, repo)
                        }
                    }
                }
            }
        }
    } }
}

@Composable fun HaloCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) { Column(Modifier.padding(16.dp), content = content) }
}

fun kindName(kind: String) = when (kind) { "approval" -> "等待审批"; "question" -> "等待回答"; "input" -> "需要回到电脑处理"; "plan" -> "计划已准备好"; else -> "任务已完成" }

@Composable fun EventCard(item: RemoteEvent, state: CompanionState, onClick: () -> Unit) {
    HaloCard(Modifier.clickable(onClick = onClick)) {
        val kind = tr(kindName(item.summary.optString("kind")))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(kind, Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            Text(eventTime(item.summary.optString("createdAt")), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val preview = HistoryPresentation.preview(item.detail)
        if (preview.isNotBlank()) Text(preview, Modifier.padding(top = 8.dp), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
        val pc = state.computers.find { it.key == item.computerKey }
        Text(listOf(item.summary.optString("agentId"), pc?.name.orEmpty()).filter { it.isNotBlank() }.joinToString(" · "),
            Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
