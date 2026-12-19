package com.yasmin.ai.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yasmin.ai.actions.describe
import com.yasmin.ai.voice.VoiceState

enum class Tab(val label: String, val icon: ImageVector) {
    Home("Yasmin", Icons.Default.Home),
    Apps("Apps", Icons.Default.Apps),
    History("History", Icons.Default.History),
    Permissions("Access", Icons.Default.Security),
    Settings("Settings", Icons.Default.Settings)
}

@Composable
fun YasminRoot(vm: YasminViewModel = viewModel()) {
    val ctx = LocalContext.current
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    val snack = remember { SnackbarHostState() }
    val voiceState by vm.voice.state.collectAsState()

    LaunchedEffect(Unit) { vm.events.collect { snack.showSnackbar(it) } }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        vm.refreshStatus()
        vm.refreshApps()
    }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.refreshStatus()
        if (granted) vm.startListening() else vm.notify("Voice ke liye Microphone permission zaroori hai.")
    }

    fun onMicClick() {
        if (voiceState == VoiceState.Listening) {
            vm.stopListening()
        } else if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            vm.refreshStatus()
            vm.startListening()
            if (tab != Tab.Home) tab = Tab.Home
        } else {
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1030), YBg, YBg)))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snack) },
            bottomBar = {
                NavigationBar(containerColor = YSurface) {
                    Tab.values().forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = { Icon(t.icon, t.label) },
                            label = { Text(t.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = NeonCyan.copy(alpha = 0.15f),
                                unselectedIconColor = YTextDim,
                                unselectedTextColor = YTextDim
                            )
                        )
                    }
                }
            },
            floatingActionButton = { MicFab(listening = voiceState == VoiceState.Listening, onClick = { onMicClick() }) },
            floatingActionButtonPosition = FabPosition.End
        ) { inner ->
            Box(Modifier.padding(inner).fillMaxSize()) {
                when (tab) {
                    Tab.Home -> HomeScreen(vm, onNavigate = { tab = it })
                    Tab.Apps -> AppsScreen(vm)
                    Tab.History -> HistoryScreen(vm, onOpened = { tab = Tab.Home })
                    Tab.Permissions -> PermissionsScreen(vm)
                    Tab.Settings -> SettingsScreen(vm)
                }
            }
        }
    }

    val pending = vm.pendingActions.firstOrNull()
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { vm.denyAction() },
            containerColor = YSurfaceHi,
            title = { Text("Yasmin aapse permission maang rahi hai") },
            text = { Text(pending.describe()) },
            confirmButton = { TextButton(onClick = { vm.confirmAction() }) { Text("Haan, karo", color = NeonCyan) } },
            dismissButton = { TextButton(onClick = { vm.denyAction() }) { Text("Nahi", color = YTextDim) } }
        )
    }
}

@Composable
private fun MicFab(listening: Boolean, onClick: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "fab")
    val pulse by inf.animateFloat(
        1f, 1.35f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse"
    )
    Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
        if (listening) {
            Box(
                Modifier.size(64.dp).scale(pulse).background(NeonPink.copy(alpha = 0.28f), CircleShape)
            )
        }
        FloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = if (listening) NeonPink else NeonCyan,
            contentColor = Color.Black,
            modifier = Modifier.size(64.dp)
        ) {
            Icon(if (listening) Icons.Default.Stop else Icons.Default.Mic, "Microphone", Modifier.size(30.dp))
        }
    }
}
