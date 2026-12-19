package com.yasmin.ai.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasmin.ai.data.Message
import com.yasmin.ai.voice.VoiceState

@Composable
fun HomeScreen(vm: YasminViewModel, onNavigate: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val voiceState by vm.voice.state.collectAsState()
    val level by vm.voice.level.collectAsState()
    val partial by vm.voice.partial.collectAsState()
    val state = if (vm.isThinking) VoiceState.Thinking else voiceState
    val empty = vm.messages.isEmpty()
    val avatarSize by animateDpAsState(if (empty) 190.dp else 104.dp, label = "avatarSize")
    var input by rememberSaveable { mutableStateOf("") }

    val status = when (state) {
        VoiceState.Idle -> "Mic dabao aur mujhse baat karo"
        VoiceState.Listening -> partial.ifBlank { "Main sun rahi hoon…" }
        VoiceState.Thinking -> "Soch rahi hoon…"
        VoiceState.Speaking -> "Bol rahi hoon… (mic dabao to rukungi)"
    }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            YasminAvatar(state, level, Modifier.size(avatarSize))
            Text(
                "YASMIN AI",
                color = NeonCyan,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )
            Text(
                status,
                color = YTextDim,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.padding(top = 2.dp)
            )
            VoiceWaveform(
                state, level,
                Modifier.fillMaxWidth().height(if (empty) 46.dp else 28.dp).padding(vertical = 4.dp)
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (empty) Dashboard(vm, onNavigate) { vm.sendMessage(it) } else ChatList(vm)
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp, end = 82.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Yasmin se kuch bhi poochho…") },
                maxLines = 3,
                shape = RoundedCornerShape(26.dp),
                colors = yasminFieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    vm.sendMessage(input); input = ""
                }),
                trailingIcon = {
                    IconButton(onClick = { vm.sendMessage(input); input = "" }) {
                        Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = NeonCyan)
                    }
                }
            )
        }
    }
}

// ---------------------------------------------------------------- dashboard

@Composable
private fun Dashboard(vm: YasminViewModel, onNavigate: (Tab) -> Unit, onSuggest: (String) -> Unit) {
    val suggestions = listOf(
        "Namaste Yasmin, apne baare me batao",
        "YouTube par Arijit Singh ke romantic gaane chalao",
        "WhatsApp kholo",
        "Kotlin me list ko sort kaise karte hain?",
        "Explain how black holes form in simple words",
        "Mujhe aaj ke liye ek motivational line bolo"
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(
            "Namaste! 👋 Main Yasmin hoon — aapki AI assistant. Hindi, Hinglish aur English, jis me chaho baat karo.",
            color = YText, fontSize = 15.sp, modifier = Modifier.padding(vertical = 6.dp)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusCard(
                "Gemini", if (vm.hasKey) "Key set" else "Key chahiye", vm.hasKey,
                Icons.Default.AutoAwesome, Modifier.weight(1f)
            ) { onNavigate(Tab.Settings) }
            StatusCard(
                "Microphone", if (vm.micGranted) "Allowed" else "Not allowed", vm.micGranted,
                Icons.Default.Mic, Modifier.weight(1f)
            ) { onNavigate(Tab.Permissions) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusCard(
                "Screen actions", if (vm.a11yEnabled && vm.a11yAuthorized) "Ready" else "Off",
                vm.a11yEnabled && vm.a11yAuthorized,
                Icons.Default.AccessibilityNew, Modifier.weight(1f)
            ) { onNavigate(Tab.Permissions) }
            StatusCard(
                "Voice", if (vm.prefs.language == "hi-IN") "Hindi" else "English/Hinglish", true,
                Icons.Default.RecordVoiceOver, Modifier.weight(1f)
            ) { onNavigate(Tab.Settings) }
        }
        Text(
            "TRY KARO", color = NeonCyan, fontSize = 12.sp, letterSpacing = 3.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
        )
        suggestions.forEach { s ->
            Surface(
                color = YSurfaceHi.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, YLine),
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(14.dp))
                    .clickable { onSuggest(s) }
            ) {
                Text(s, color = YText, fontSize = 14.sp, modifier = Modifier.padding(12.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StatusCard(
    title: String, value: String, ok: Boolean, icon: ImageVector,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    GlassCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (ok) NeonCyan else YWarn, modifier = Modifier.size(22.dp))
            Spacer(Modifier.size(8.dp))
            Column {
                Text(title, color = YTextDim, fontSize = 12.sp)
                Text(value, color = if (ok) YOk else YWarn, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ---------------------------------------------------------------- chat

@Composable
private fun ChatList(vm: YasminViewModel) {
    val listState = rememberLazyListState()
    val count = vm.messages.size + if (vm.isThinking) 1 else 0
    LaunchedEffect(count) {
        if (count > 0) listState.animateScrollToItem(count - 1)
    }
    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(vm.messages) { m -> Bubble(m) }
        if (vm.isThinking) {
            item {
                Text("Yasmin soch rahi hai…", color = YTextDim, fontSize = 13.sp, modifier = Modifier.padding(6.dp))
            }
        }
    }
}

@Composable
private fun Bubble(m: Message) {
    val isUser = m.role == "user"
    val isErr = m.role == "error"
    val bg = when {
        isUser -> NeonCyan.copy(alpha = 0.16f)
        isErr -> Color(0x33FF4D4D)
        else -> YSurfaceHi
    }
    val line = when {
        isUser -> NeonCyan.copy(alpha = 0.5f)
        isErr -> Color(0x88FF6B6B)
        else -> NeonViolet.copy(alpha = 0.45f)
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = bg,
            shape = RoundedCornerShape(
                topStart = 18.dp, topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            border = BorderStroke(1.dp, line),
            modifier = Modifier.widthIn(max = 330.dp)
        ) {
            SelectionContainer {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    splitBlocks(m.text).forEach { (isCode, body) ->
                        if (isCode) CodeBlock(body)
                        else Text(inlineFormat(body.trim()), color = YText, fontSize = 15.sp, lineHeight = 21.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeBlock(raw: String) {
    val nl = raw.indexOf('\n')
    val hasLang = nl >= 0 && raw.substring(0, nl).trim().matches(Regex("[A-Za-z0-9+#._-]*"))
    val lang = if (hasLang) raw.substring(0, nl).trim() else ""
    val code = (if (hasLang) raw.substring(nl + 1) else raw).trimEnd()
    val clip = LocalClipboardManager.current
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF070B16))
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(lang.ifBlank { "code" }, color = NeonCyan, fontSize = 12.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { clip.setText(AnnotatedString(code)) }) { Text("Copy", color = NeonCyan) }
        }
        Text(
            code,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = YText,
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
        )
    }
}

private fun splitBlocks(text: String): List<Pair<Boolean, String>> =
    text.split("```")
        .mapIndexed { i, p -> (i % 2 == 1) to p }
        .filter { it.second.isNotBlank() }

private fun inlineFormat(src: String): AnnotatedString {
    val text = src
        .replace(Regex("(?m)^#{1,6}\\s+"), "")
        .replace(Regex("(?m)^\\s*[*-]\\s+"), "• ")
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end > 0) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(text.substring(i + 2, end)) }
                        i = end + 2
                    } else {
                        append(text[i]); i++
                    }
                }
                text[i] == '`' -> {
                    val end = text.indexOf('`', i + 1)
                    if (end > 0) {
                        withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color(0x3300E5FF))) {
                            append(text.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append(text[i]); i++
                    }
                }
                else -> {
                    append(text[i]); i++
                }
            }
        }
    }
}
