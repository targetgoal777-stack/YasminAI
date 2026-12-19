package com.yasmin.ai.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(vm: YasminViewModel, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val prefs = vm.prefs

    var keyInput by remember { mutableStateOf(prefs.apiKey) }
    var modelInput by remember { mutableStateOf(prefs.model) }
    var showKey by remember { mutableStateOf(false) }
    var showModels by remember { mutableStateOf(false) }

    var lang by remember { mutableStateOf(prefs.language) }
    var autoSpeak by remember { mutableStateOf(prefs.autoSpeak) }
    var rate by remember { mutableFloatStateOf(prefs.speechRate) }
    var pitch by remember { mutableFloatStateOf(prefs.pitch) }
    var voiceName by remember { mutableStateOf(prefs.voiceName) }
    var showVoices by remember { mutableStateOf(false) }

    fun launchIntent(intent: Intent) {
        try { ctx.startActivity(intent) } catch (_: Exception) { vm.notify("Ye screen open nahi hui.") }
    }

    Column(
        modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Settings", color = NeonCyan, fontSize = 20.sp, modifier = Modifier.padding(top = 8.dp))

        // ---------------- Gemini ----------------
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Gemini API", color = YText, fontSize = 16.sp)
            Text(
                "Free key lene ke liye aistudio.google.com/apikey par jao, \"Create API key\" dabao aur yahan paste karo.",
                color = YTextDim, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp)
            )
            OutlinedTextField(
                value = keyInput, onValueChange = { keyInput = it },
                label = { Text("API key") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = YTextDim)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = yasminFieldColors()
            )
            OutlinedTextField(
                value = modelInput, onValueChange = { modelInput = it },
                label = { Text("Model") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(14.dp),
                colors = yasminFieldColors()
            )
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { vm.saveApiSettings(keyInput, modelInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
                ) { Text("Save") }
                OutlinedButton(
                    onClick = { vm.testApiKey(keyInput, modelInput) },
                    enabled = !vm.testing
                ) { Text("Test", color = NeonCyan) }
                OutlinedButton(onClick = { vm.loadModels(keyInput); showModels = true }) {
                    Text("Models", color = NeonCyan)
                }
            }
            vm.apiTestStatus?.let {
                Text(it, color = YText, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            }
            Row {
                TextButton(onClick = { launchIntent(Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/apikey"))) }) {
                    Text("Get API key", color = NeonCyan)
                }
                TextButton(onClick = { vm.removeApiKey(); keyInput = "" }) { Text("Key hatao", color = YWarn) }
            }
        }

        // ---------------- Voice ----------------
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Voice", color = YText, fontSize = 16.sp)
            Text("Bolne ki bhasha (mic input)", color = YTextDim, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = lang == "en-IN",
                    onClick = { lang = "en-IN"; prefs.language = "en-IN" },
                    label = { Text("English / Hinglish") },
                    colors = chipColors()
                )
                FilterChip(
                    selected = lang == "hi-IN",
                    onClick = { lang = "hi-IN"; prefs.language = "hi-IN" },
                    label = { Text("हिन्दी") },
                    colors = chipColors()
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Jawab bolkar sunao", color = YText, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Switch(
                    checked = autoSpeak,
                    onCheckedChange = { autoSpeak = it; prefs.autoSpeak = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = NeonCyan, checkedThumbColor = Color.Black)
                )
            }
            Text("Speed: ${"%.2f".format(rate)}x", color = YTextDim, fontSize = 12.sp)
            Slider(
                value = rate, onValueChange = { rate = it },
                onValueChangeFinished = { prefs.speechRate = rate },
                valueRange = 0.5f..1.5f, colors = sliderColors()
            )
            Text("Pitch: ${"%.2f".format(pitch)}  (zyada = patli/feminine awaaz)", color = YTextDim, fontSize = 12.sp)
            Slider(
                value = pitch, onValueChange = { pitch = it },
                onValueChangeFinished = { prefs.pitch = pitch },
                valueRange = 0.8f..1.6f, colors = sliderColors()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showVoices = true }) { Text("Voice chuno", color = NeonCyan) }
                OutlinedButton(onClick = { vm.testVoice() }) { Text("Test voice", color = NeonCyan) }
            }
            TextButton(onClick = { launchIntent(Intent("com.android.settings.TTS_SETTINGS")) }) {
                Text("Phone ke TTS settings (nayi voices download)", color = YTextDim, fontSize = 12.sp)
            }
            Text(
                "Selected: ${if (voiceName.isBlank()) "Auto (female preferred)" else voiceName}",
                color = YTextDim, fontSize = 12.sp
            )
        }

        // ---------------- About ----------------
        GlassCard(Modifier.fillMaxWidth()) {
            Text("About", color = YText, fontSize = 16.sp)
            Text(
                "Yasmin AI v1.0 — Main ek AI assistant hoon, insaan nahi. Powered by Google Gemini.",
                color = YTextDim, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp)
            )
        }
        Spacer(Modifier.height(96.dp))
    }

    if (showModels) {
        AlertDialog(
            onDismissRequest = { showModels = false },
            containerColor = YSurfaceHi,
            title = { Text("Available models") },
            text = {
                if (vm.availableModels.isEmpty()) {
                    Text("Load ho raha hai… (valid API key chahiye)", color = YTextDim)
                } else {
                    LazyColumn {
                        items(vm.availableModels) { m ->
                            Text(
                                m, color = if (m == modelInput) NeonCyan else YText,
                                modifier = Modifier.fillMaxWidth()
                                    .clickable { modelInput = m; showModels = false }
                                    .padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showModels = false }) { Text("Close") } }
        )
    }

    if (showVoices) {
        val list = remember { vm.voice.availableVoices() }
        AlertDialog(
            onDismissRequest = { showVoices = false },
            containerColor = YSurfaceHi,
            title = { Text("Voice chuno") },
            text = {
                LazyColumn {
                    item {
                        Text(
                            "Auto (female preferred)",
                            color = if (voiceName.isBlank()) NeonCyan else YText,
                            modifier = Modifier.fillMaxWidth()
                                .clickable { voiceName = ""; prefs.voiceName = ""; showVoices = false }
                                .padding(vertical = 10.dp)
                        )
                    }
                    if (list.isEmpty()) {
                        item { Text("Voices abhi load nahi hui. Thodi der baad try karo.", color = YTextDim) }
                    }
                    items(list) { v ->
                        Text(
                            "${v.locale.displayName} · ${v.name}",
                            color = if (v.name == voiceName) NeonCyan else YText,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                                .clickable { voiceName = v.name; prefs.voiceName = v.name; showVoices = false; vm.testVoice() }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showVoices = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
    selectedLabelColor = NeonCyan,
    labelColor = YText
)

@Composable
private fun sliderColors() = SliderDefaults.colors(
    thumbColor = NeonCyan, activeTrackColor = NeonCyan, inactiveTrackColor = YLine
)
