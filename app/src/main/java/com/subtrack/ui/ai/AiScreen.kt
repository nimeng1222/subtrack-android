package com.subtrack.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.R
import com.subtrack.SubTrackApp
import com.subtrack.ai.AiConversation
import com.subtrack.ai.ChatTurn
import com.subtrack.domain.model.AppSettings
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.components.AppleCircleActionButton
import com.subtrack.ui.components.ChevronIcon
import com.subtrack.ui.components.HairlineDivider
import com.subtrack.ui.components.InsetDivider
import com.subtrack.ui.components.TitaniumCard
import com.subtrack.ui.home.FloatingTabBar
import com.subtrack.ui.settings.ActionStyle
import com.subtrack.ui.settings.SettingsButton
import com.subtrack.ui.settings.SettingsTextAction
import com.subtrack.ui.settings.Tone
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Danger
import com.subtrack.ui.theme.GlassStroke
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.InkTertiary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction
import com.subtrack.ui.theme.SegmentBg
import com.subtrack.ui.theme.Separator
import com.subtrack.ui.theme.SurfaceSecondary
import com.subtrack.ui.theme.Type
import kotlinx.coroutines.launch

/**
 * AI 助手页（Apple Titanium Editorial）：
 * 紧凑大标题顶栏 + 钛金引导卡 + 无框发丝示例提问 + 高对比黑白对话气泡 + 胶囊上箭头发送栏。
 */
@Composable
fun AiScreen(
    settings: AppSettings,
    onOpenSettings: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onSelectModel: (String) -> Unit = {},
    onAdd: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val container = remember { (context.applicationContext as SubTrackApp).container }
    val chatStore = container.aiChats
    val runner = container.aiRunner
    val runState by runner.state.collectAsState()
    val chatState by chatStore.state.collectAsState()
    val conversations = chatState.conversations
    val currentConversation = conversations.firstOrNull { it.id == chatState.currentId }
    val turns = currentConversation?.turns.orEmpty()

    LaunchedEffect(Unit) { chatStore.ensureLoaded() }

    var input by remember { mutableStateOf("") }
    var showChats by remember { mutableStateOf(false) }
    val running = runState.running
    val progress = runState.progress
    val error = runState.error

    LaunchedEffect(settings.network.aiBaseUrl, settings.network.connectionRevision, settings.network.aiEnabled) {
        runner.onSourceChanged()
    }

    val configured = settings.network.aiEnabled && settings.network.aiBaseUrl.isNotBlank()
    val listState = rememberLazyListState()
    LaunchedEffect(turns.size, progress) {
        if (turns.isNotEmpty()) {
            val target = if (progress != null) turns.size else (turns.size - 1).coerceAtLeast(0)
            listState.animateScrollToItem(target)
        }
    }

    fun startNewConversation() {
        if (running) return
        runner.stop()
        runner.clearError()
        input = ""
        showChats = false
        scope.launch { chatStore.startDraft() }
    }

    fun send() {
        val question = input.trim()
        if (question.isEmpty() || running) return
        if (!configured) { onOpenSettings(); return }
        input = ""
        runner.clearError()
        runner.send(question)
    }

    if (showChats) {
        ConversationManagerDialog(
            conversations = conversations,
            currentId = chatState.currentId,
            onClose = { showChats = false },
            onSelect = { id ->
                showChats = false
                scope.launch { chatStore.select(id) }
            },
            onNew = { startNewConversation() },
            onDelete = { conversation ->
                runner.stopIf(conversation.id)
                scope.launch { chatStore.delete(conversation.id) }
            },
        )
    }

    AmbientBackground {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.statusBarsPadding().padding(start = 20.dp, end = 16.dp, top = 8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("AI 助手", style = Type.largeTitle, color = Ink, modifier = Modifier.weight(1f))
                    SettingsTextAction(
                        "对话",
                        onClick = { showChats = true },
                        enabled = !running,
                        tone = Tone.Neutral,
                        tag = "ai-chat-open",
                    )
                    Spacer(Modifier.width(2.dp))
                    AppleCircleActionButton(
                        iconRes = R.drawable.ic_compose,
                        contentDescription = "新建对话",
                        onClick = { if (!running) startNewConversation() },
                        tag = "ai-chat-new-top",
                    )
                }
                if (configured && settings.network.aiModels.size > 1) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        settings.network.aiModels.forEach { model ->
                            val selected = model == settings.network.aiModel
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) PrimaryAction else SegmentBg)
                                    .clickable { onSelectModel(model) }
                                    .testTag("ai-model-$model")
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    model.take(20),
                                    style = Type.caption.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    color = if (selected) OnPrimaryAction else InkSecondary,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }

            if (!configured) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    TitaniumCard(corner = 24.dp, padding = PaddingValues(20.dp)) {
                        Text("连接你自己的模型", style = Type.title3.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "支持任意兼容 OpenAI 的服务地址。配置完成后，可直接查询台账统计、联网核对官网最新订阅价格并生成对比建议。",
                            style = Type.footnote.copy(lineHeight = 20.sp),
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        Spacer(Modifier.height(18.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 46.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                                .clickable(onClick = onOpenSettings)
                                .testTag("ai-open-settings"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "去设置里配置",
                                style = Type.subhead.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0A0A0C),
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("ai-messages"),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (turns.isEmpty()) {
                        item("ai-empty") { AiIntro(onPick = { input = it }) }
                    }
                    items(turns) { turn ->
                        Box(Modifier.padding(horizontal = 20.dp)) { ChatBubble(turn) }
                    }
                    progress?.let { text ->
                        item("ai-progress") {
                            Box(Modifier.padding(horizontal = 20.dp)) {
                                Row(
                                    Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(SurfaceSecondary)
                                        .border(0.75.dp, GlassStroke, RoundedCornerShape(999.dp))
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(Accent))
                                    Spacer(Modifier.width(8.dp))
                                    Text(text, style = Type.caption, color = InkSecondary, modifier = Modifier.testTag("ai-progress-text"))
                                }
                            }
                        }
                    }
                }
                error?.let { message ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Danger.copy(alpha = 0.12f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("ai-error"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(message, style = Type.caption, color = Danger, modifier = Modifier.weight(1f))
                        if (message.contains("HTTP 40")) {
                            SettingsTextAction("设置", onClick = onOpenSettings, tone = Tone.Accent)
                        }
                        SettingsTextAction(
                            "重试",
                            onClick = {
                                input = turns.lastOrNull { it.role == "user" }?.text.orEmpty()
                                runner.clearError()
                            },
                            tone = Tone.Danger,
                        )
                    }
                }
            }

            Composer(
                value = input,
                onValueChange = { input = it },
                running = running,
                enabled = configured,
                onSend = { send() },
                onStop = { runner.stop() },
            )
            FloatingTabBar(
                selected = 2,
                onSelect = onSelectTab,
                onAdd = onAdd,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp, top = 4.dp),
            )
        }
    }
}

@Composable
private fun ConversationManagerDialog(
    conversations: List<AiConversation>,
    currentId: String?,
    onClose: () -> Unit,
    onSelect: (String) -> Unit,
    onNew: () -> Unit,
    onDelete: (AiConversation) -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<AiConversation?>(null) }
    val target = pendingDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("删除这段对话？", style = Type.headline, color = Ink) },
            text = {
                Text(
                    "「${target.title.ifBlank { "未命名对话" }}」及其中 ${target.turns.size} 条消息会从本机删除，无法恢复。",
                    style = Type.footnote.copy(lineHeight = 20.sp),
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { pendingDelete = null; onDelete(target) },
                    modifier = Modifier.testTag("ai-chat-delete-confirm"),
                ) { Text("删除", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("取消") } },
        )
        return
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("对话记录", style = Type.headline, color = Ink) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                if (conversations.isEmpty()) {
                    Text(
                        "还没有对话记录。发送第一条消息后会自动保存在本机；切到别的页面再回来也不会丢。",
                        style = Type.footnote.copy(lineHeight = 20.sp),
                        color = InkSecondary,
                        modifier = Modifier.testTag("ai-chat-empty"),
                    )
                } else {
                    LazyColumn(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(conversations, key = { it.id }) { conversation ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (conversation.id == currentId) SegmentBg else Color.Transparent)
                                    .clickable { onSelect(conversation.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("ai-chat-row"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        conversation.title.ifBlank { "未命名对话" },
                                        style = Type.footnote.copy(fontWeight = FontWeight.SemiBold),
                                        color = Ink,
                                        maxLines = 1,
                                    )
                                    Text(
                                        "${conversation.turns.size} 条消息 · ${formatChatTime(conversation.updatedAtMillis)}" +
                                            if (conversation.id == currentId) " · 当前" else "",
                                        style = Type.caption2,
                                        color = InkSecondary,
                                    )
                                }
                                SettingsTextAction(
                                    "删除",
                                    onClick = { pendingDelete = conversation },
                                    tone = Tone.Danger,
                                    tag = "ai-chat-delete",
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                SettingsButton("新建对话", onClick = onNew, tag = "ai-chat-new", style = ActionStyle.Secondary)
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("关闭") } },
    )
}

private fun hostOf(url: String): String = runCatching { java.net.URI(url).host ?: url }.getOrDefault(url)

private fun formatChatTime(millis: Long): String {
    if (millis <= 0) return "时间未知"
    return runCatching {
        java.time.Instant.ofEpochMilli(millis)
            .atZone(java.time.ZoneId.systemDefault())
            .format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm"))
    }.getOrDefault("")
}

@Composable
private fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    running: Boolean,
    enabled: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit,
) {
    val canSend = enabled && value.isNotBlank()
    Row(
        Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceSecondary)
                .border(0.75.dp, GlassStroke, RoundedCornerShape(24.dp))
                .padding(start = 16.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled && !running,
                textStyle = Type.callout.copy(color = Ink),
                cursorBrush = SolidColor(Accent),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.weight(1f).padding(vertical = 6.dp).testTag("ai-input"),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(
                            if (running) "正在处理…" else "问点什么，比如：Kimi 会员现在多少钱？",
                            style = Type.callout,
                            color = InkTertiary,
                            maxLines = 1,
                        )
                    }
                    inner()
                },
            )
            Spacer(Modifier.width(8.dp))
            if (running) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Danger.copy(alpha = 0.14f))
                        .clickable(onClick = onStop)
                        .testTag("ai-stop"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(Danger))
                }
            } else {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (canSend) PrimaryAction else SegmentBg)
                        .clickable(enabled = canSend, onClick = onSend)
                        .testTag("ai-send"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_up),
                        contentDescription = "发送",
                        tint = if (canSend) OnPrimaryAction else InkTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AiIntro(onPick: (String) -> Unit) {
    val samples = listOf(
        "Kimi 会员连续包月多少钱？和我记的比一下",
        "我今年订阅一共花了多少？",
        "哪条最近要涨价，或者下周就要扣费？",
    )
    Column(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
            Text("可以直接问，也可以让我去查", style = Type.title3.copy(fontWeight = FontWeight.Bold), color = Ink)
            Spacer(Modifier.height(4.dp))
            Text(
                "读取本机台账回答统计问题，或联网打开官网核对订阅最新价格。",
                style = Type.footnote.copy(lineHeight = 19.sp),
                color = InkSecondary,
            )
        }
        Spacer(Modifier.height(6.dp))
        HairlineDivider()
        samples.forEachIndexed { index, sample ->
            if (index > 0) InsetDivider(20)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onPick(sample) }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(sample, style = Type.subhead.copy(fontWeight = FontWeight.Medium), color = Ink, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                ChevronIcon()
            }
        }
        HairlineDivider()
        Spacer(Modifier.height(10.dp))
        Text(
            "涉及本机台账时仅发送台账摘要（不含备注与密钥），联网核价在读取台账前完成，对话仅存本机。",
            style = Type.caption.copy(lineHeight = 17.sp),
            color = InkSecondary,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
    }
}

@Composable
private fun ChatBubble(turn: ChatTurn) {
    val isUser = turn.role == "user"
    val context = LocalContext.current
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier
                .fillMaxWidth(if (isUser) 0.82f else 0.94f)
                .clip(shape)
                .background(if (isUser) PrimaryAction else SurfaceSecondary)
                .then(if (!isUser) Modifier.border(0.75.dp, GlassStroke, shape) else Modifier)
                .padding(horizontal = 14.dp, vertical = 11.dp)
                .testTag(if (isUser) "ai-user-bubble" else "ai-assistant-bubble"),
        ) {
            Text(
                turn.text,
                style = Type.callout.copy(lineHeight = 22.sp),
                color = if (isUser) OnPrimaryAction else Ink,
            )
            if (turn.citations.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(0.5.dp).background(Separator))
                Spacer(Modifier.height(8.dp))
                Text("查过的页面", style = Type.caption2.copy(fontWeight = FontWeight.SemiBold), color = InkSecondary)
                Spacer(Modifier.height(6.dp))
                turn.citations.take(6).forEach { url ->
                    val safeExternal = com.subtrack.network.NetworkUrls.external(url)
                    Box(
                        Modifier
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Accent.copy(alpha = 0.12f))
                            .then(
                                if (safeExternal) {
                                    Modifier.clickable {
                                        runCatching {
                                            context.startActivity(
                                                android.content.Intent(
                                                    android.content.Intent.ACTION_VIEW,
                                                    android.net.Uri.parse(url),
                                                ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                                            )
                                        }
                                    }
                                } else Modifier,
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("ai-citation"),
                    ) {
                        Text(
                            "${hostOf(url)} ↗",
                            style = Type.caption.copy(fontWeight = FontWeight.Medium),
                            color = Accent,
                        )
                    }
                }
            }
        }
    }
}
