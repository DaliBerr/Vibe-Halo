package com.vibe.halo.mobile

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibe.halo.mobile.data.*
import com.vibe.halo.mobile.security.Wire.Companion.values
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@Composable fun PairingScreen(state: CompanionState, repo: CompanionRepository, modifier: Modifier, embedded: Boolean = false, back: () -> Unit) {
    val scope = rememberCoroutineScope(); var origin by rememberSaveable { mutableStateOf(BuildConfig.DEFAULT_RELAY_ORIGIN) }; var code by remember { mutableStateOf("") }
    var customRelay by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.pairing?.pairingId) { while (repo.state.value.pairing != null) { delay(3000); repo.pollPairing() } }
    Column(modifier.fillMaxSize().imePadding().padding(if (embedded) 0.dp else 24.dp)) {
        if (!embedded) PageTitle("连接电脑", back)
        val pair = state.pairing
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        if (pair == null) {
            Text(tr("在电脑托盘打开手机伴侣，生成配对码。"), Modifier.padding(vertical = 14.dp), style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(code, { code = it.take(100) }, label = { Text(tr("一次性配对码")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = { customRelay = !customRelay }) {
                Text(tr("使用自建服务"))
                Icon(if (customRelay) Glyph.Up.image else Glyph.Down.image, null, Modifier.size(18.dp))
            }
            if (customRelay) OutlinedTextField(origin, { origin = it.take(240) }, label = { Text(tr("中继服务地址")) }, placeholder = { Text("https://relay.example.com") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        } else {
            HaloCard {
                Text(pair.name, fontSize = 21.sp); Text(tr("两端指纹"), Modifier.padding(top = 22.dp), fontSize = 12.sp)
                SelectionContainer { Text(pair.fingerprint, Modifier.padding(vertical = 15.dp), fontFamily = FontFamily.Monospace, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary) }
                Text(tr(if (pair.confirmedOnPc) "电脑已确认。指纹一致后，完成绑定。" else "请在电脑上核对同样的指纹并确认。"), fontSize = 13.sp)
            }
        }
        }
        if (pair == null) Button(enabled = !state.busy && origin.isNotBlank() && code.isNotBlank(), onClick = { scope.launch { repo.beginPairing(origin, code); code = "" } }, modifier = Modifier.fillMaxWidth()) { Text(tr("核对设备")) }
        else Button(enabled = pair.confirmedOnPc && !state.busy, onClick = { scope.launch { repo.finishPairing(); if (repo.state.value.pairing == null) { repo.refresh(); back() } } }, modifier = Modifier.fillMaxWidth()) { Text(tr(if (pair.confirmedOnPc) "指纹一致，完成绑定" else "等待电脑确认…")) }
    }
}
@Composable fun EventScreen(event: RemoteEvent, state: CompanionState, repo: CompanionRepository, modifier: Modifier, back: () -> Unit) {
    if (event.summary.optString("kind") in listOf("completion", "plan")) {
        HistoryDetailScreen(state, "event:${event.key}", repo, back)
        return
    }
    val scope = rememberCoroutineScope(); val answers = remember(event.key, event.summary.optLong("eventRevision")) { mutableStateMapOf<String, List<String>>() }
    var tick by remember { mutableLongStateOf(0) }; LaunchedEffect(event.key) { while (true) { delay(1000); tick++ } }
    val active = tick.let { repo.actionable(event) } && !state.busy
    var persistentOption by remember { mutableStateOf<String?>(null) }
    var scopeChecked by remember { mutableStateOf(false) }
    val execute: (String, Boolean) -> Unit = { id, persistent ->
        val payload = if (id == "submit") JSONObject().apply {
            for (question in event.detail.getJSONArray("questions").values().map { it as JSONObject }) {
                val values = answers[question.getString("id")].orEmpty()
                put(question.getString("id"), if (question.optString("answerFormat") == "dsh" && values.isEmpty() && question.getBoolean("allowText")) "skip:" else if (question.getBoolean("multiSelect")) JSONArray(values) else values.firstOrNull().orEmpty())
            }
        } else null
        scope.launch { repo.decide(event.key, id, payload, persistent); repo.checkReceipts(); repo.refresh() }
    }
    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) { ActionIcon(Glyph.Back, "返回", onClick = back); Spacer(Modifier.weight(1f)); ActionIcon(Glyph.Refresh, "刷新状态", !state.busy) { scope.launch { repo.refresh(); repo.checkReceipts() } } }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Text(event.summary.optString("agentId").uppercase(), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            Text(tr(kindName(event.summary.optString("kind"))), Modifier.padding(top = 14.dp, bottom = 20.dp), fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
            state.computers.find { it.key == event.computerKey }?.let { pc ->
                Text(pc.name + " · " + tr(if (pc.online) "已连接" else "离线 · 仅供查看"), fontSize = 12.sp)
            }
            if (event.summary.optString("state") == "pending") {
                val seconds = tick.let { repo.remainingSeconds(event) }
                Text(tr(if (event.summary.optBoolean("actionable")) "当前请求" else "排队或等待原生处理") + " · " + event.summary.optInt("pendingCount") + " " + tr("项待处理") + (seconds?.let { " · ${tr("剩余")} ${it}s" } ?: ""), Modifier.padding(vertical = 10.dp), fontSize = 12.sp)
            } else {
                Text(tr(if (event.summary.optString("state") == "expired") "事件已过期 · 仅供查看" else "事件已结束 · 仅供查看"), Modifier.padding(vertical = 10.dp), fontSize = 12.sp)
            }
            val tool = event.detail.optString("toolName")
            val description = event.detail.optString("description")
            val input = event.detail.optString("toolInputText")
            if (tool.isNotBlank() || description.isNotBlank() || input.isNotBlank()) HaloCard {
                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (tool.isNotBlank()) Text(tool, fontWeight = FontWeight.SemiBold)
                        if (description.isNotBlank()) Text(description, style = MaterialTheme.typography.bodyMedium)
                        if (input.isNotBlank()) Text(input, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
            if (event.summary.optString("state") == "pending" && (event.detail.optBoolean("truncated") || event.detail.optBoolean("redacted"))) Text(tr("详情有省略或脱敏，当前不能从这里授权。"), fontSize = 12.sp)
            for (question in event.detail.getJSONArray("questions").values().map { it as JSONObject }) {
                val id = question.getString("id"); val selected = answers[id].orEmpty(); val multi = question.getBoolean("multiSelect")
                val dsh = question.optString("answerFormat") == "dsh"
                var text by remember(event.key, id) { mutableStateOf("") }
                Text(question.getString("question"), Modifier.padding(top = 22.dp, bottom = 10.dp), fontSize = 17.sp, fontWeight = FontWeight.Medium)
                if (question.optString("detail").isNotBlank()) SelectionContainer { Text(question.getString("detail"), Modifier.padding(bottom = 10.dp), fontSize = 13.sp) }
                for (option in question.getJSONArray("options").values().map { it as JSONObject }) {
                    val value = option.getString("id")
                    Row(Modifier.fillMaxWidth().clickable(enabled = active) { if (dsh && !multi) text = ""; answers[id] = if (!multi) listOf(value) else if (value in selected) selected - value else selected + value }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (multi) Checkbox(value in selected, onCheckedChange = null) else RadioButton(value in selected, onClick = null)
                        Column(Modifier.padding(start = 12.dp)) { Text(option.getString("label"), fontSize = 14.sp); if (option.getString("description").isNotBlank()) Text(option.getString("description"), fontSize = 12.sp) }
                    }
                }
                if (question.getBoolean("allowText")) {
                    OutlinedTextField(text, {
                        text = it.take(if (dsh) 1995 else 2000)
                        val custom = if (text.isBlank()) emptyList() else listOf(if (dsh) "text:$text" else text)
                        answers[id] = if (dsh && multi) selected.filterNot { it.startsWith("text:") } + custom else custom
                    }, enabled = active, label = { Text(tr("补充回答")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                }
            }
            if (event.summary.optString("kind") == "input") {
                Text(tr("这类输入需要回到原客户端回答。"), Modifier.padding(vertical = 20.dp))
                if (event.summary.optString("state") == "pending" && state.computers.any { it.key == event.computerKey && it.online && it.permits("reminders.dismiss") }) TextButton(enabled = !state.busy, onClick = { scope.launch { repo.dismissReminder(event.key); repo.refresh() } }) { Text(tr("关闭这条提醒")) }
            }
            if (!active && event.summary.optString("state") == "pending" && event.summary.optString("kind") in listOf("approval", "question")) Text(tr("当前只读：请刷新状态，或回到电脑处理。"), Modifier.padding(vertical = 20.dp), fontSize = 12.sp)
            Spacer(Modifier.height(20.dp))
        }
        Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.background) { Column(Modifier.fillMaxWidth().heightIn(max = 230.dp).verticalScroll(rememberScrollState()).padding(16.dp)) {
            for (option in event.detail.getJSONArray("options").values().map { it as JSONObject }) {
                val id = option.getString("id")
                val ready = id != "submit" || event.detail.getJSONArray("questions").values().all { val q = it as JSONObject; (q.optString("answerFormat") == "dsh" && q.getBoolean("allowText")) || answers[q.getString("id")]?.isNotEmpty() == true }
                val label = option.optString("label").ifBlank { when { id in listOf("allow", "once") -> "允许这一次"; id in listOf("deny", "reject") -> "拒绝"; id == "submit" -> "提交回答"; id == "always" || id.startsWith("suggestion:") -> "查看长期授权范围…"; else -> "回到客户端处理" } }
                Button(enabled = active && ready, onClick = {
                    if (id == "always" || id.startsWith("suggestion:")) { scopeChecked = false; persistentOption = id } else execute(id, false)
                }, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), colors = if (id in listOf("deny", "reject")) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer) else ButtonDefaults.buttonColors()) { Text(tr(label)) }
            }
            if (repo.hasPendingDecision(event.key)) TextButton(enabled = !state.busy, onClick = { scope.launch { repo.retryDecision(event.key); repo.checkReceipts() } }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(tr("查询 / 重试上次提交"), fontSize = 11.sp) }
        } }
    }
    persistentOption?.let { id ->
        AlertDialog(onDismissRequest = { persistentOption = null }, title = { Text(tr("确认长期授权范围")) }, text = {
            Column {
                Text(tr("这项规则可能影响后续请求。请核对完整范围。"), fontSize = 13.sp)
                SelectionContainer { Text(event.detail.optJSONObject("persistentPreviews")?.optString(id).orEmpty(), Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState()).padding(vertical = 16.dp), fontFamily = FontFamily.Monospace, fontSize = 12.sp) }
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(scopeChecked, { scopeChecked = it }); Text(tr("我已核对完整范围"), fontSize = 13.sp) }
            }
        }, confirmButton = { TextButton(enabled = active && scopeChecked, onClick = { persistentOption = null; execute(id, true) }) { Text(tr("确认授权")) } }, dismissButton = { TextButton(onClick = { persistentOption = null }) { Text(tr("取消")) } })
    }
}
