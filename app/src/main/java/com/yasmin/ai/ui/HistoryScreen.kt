package com.yasmin.ai.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(vm: YasminViewModel, onOpened: () -> Unit, modifier: Modifier = Modifier) {
    var confirmClear by remember { mutableStateOf(false) }
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Conversation History", color = NeonCyan, fontSize = 20.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { vm.newChat(); onOpened() }) {
                Icon(Icons.Default.Add, null, tint = NeonCyan)
                Text(" New chat", color = NeonCyan)
            }
        }
        if (vm.conversations.isEmpty()) {
            Text("Abhi koi purani baat-cheet nahi hai.", color = YTextDim, modifier = Modifier.padding(top = 24.dp))
        } else {
            TextButton(onClick = { confirmClear = true }) { Text("Saari history delete karo", color = YWarn) }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(vm.conversations.toList(), key = { it.id }) { c ->
                    GlassCard(Modifier.fillMaxWidth(), onClick = { vm.openConversation(c.id); onOpened() }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.title, color = YText, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${c.messages.size} messages · ${fmt.format(Date(c.updated))}",
                                    color = YTextDim, fontSize = 12.sp
                                )
                            }
                            IconButton(onClick = { vm.deleteConversation(c.id) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = YWarn)
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = YSurfaceHi,
            title = { Text("History delete karu?") },
            text = { Text("Saari conversations hamesha ke liye hat jayengi.") },
            confirmButton = {
                TextButton(onClick = { vm.clearHistory(); confirmClear = false }) { Text("Haan, delete", color = YWarn) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Nahi") } }
        )
    }
}
