package com.yasmin.ai.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PermissionsScreen(vm: YasminViewModel, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.refreshStatus()
        if (!granted) vm.notify("Mic permission nahi mili. Zarurat ho to App settings se allow karo.")
    }
    fun launch(intent: Intent) {
        try { ctx.startActivity(intent) } catch (_: Exception) { vm.notify("Ye settings screen open nahi hui.") }
    }

    Column(
        modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Permission Manager", color = NeonCyan, fontSize = 20.sp, modifier = Modifier.padding(top = 8.dp))
        Text("Yasmin sirf wahi karti hai jo aap allow karte ho. Kuch bhi chhupa kar nahi.", color = YTextDim, fontSize = 13.sp)

        PermCard(
            Icons.Default.Mic, "Microphone", "Voice input ke liye. Sirf tab record hota hai jab aap mic button dabate ho.",
            vm.micGranted, if (vm.micGranted) "App settings" else "Allow karo"
        ) {
            if (vm.micGranted) launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}")))
            else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        PermCard(
            Icons.Default.Wifi, "Internet", "Gemini AI se baat karne ke liye. Ye install ke time automatically milti hai.",
            true, null
        ) {}

        PermCard(
            Icons.Default.AccessibilityNew, "Accessibility Service",
            "Sirf Back / Home / Recents / Notifications jaise navigation actions ke liye. Ye screen ka content nahi padhti. " +
                "Note: sideload ki hui app me Android pehle \"Restricted settings\" block kar sakta hai — App info → ⋮ → Allow restricted settings.",
            vm.a11yEnabled, "Accessibility settings"
        ) { launch(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }

        GlassCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Screen actions allow karo", color = YText, fontSize = 15.sp)
                    Text(
                        "ON hone par bhi Yasmin har action se pehle aapse poochegi.",
                        color = YTextDim, fontSize = 12.sp
                    )
                }
                Switch(
                    checked = vm.a11yAuthorized,
                    onCheckedChange = { vm.setA11yAuthorized(it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = NeonCyan, checkedThumbColor = Color.Black)
                )
            }
        }

        GlassCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, null, tint = YOk, modifier = Modifier.size(22.dp))
                Text("  Privacy promise", color = YOk, fontSize = 15.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "• Yasmin kabhi chupke se phone control nahi karti.\n" +
                    "• Har app-open / YouTube / screen action se pehle aapse permission maangi jaati hai.\n" +
                    "• Passwords, OTP, PIN ya private data kabhi collect nahi hota.\n" +
                    "• Accessibility Service screen ka text nahi padhti.\n" +
                    "• Aapki API key phone me encrypted store hoti hai.\n" +
                    "• Aapke messages sirf Google Gemini ko jawab banane ke liye bheje jaate hain.",
                color = YText, fontSize = 13.sp, lineHeight = 20.sp
            )
        }

        OutlinedButton(
            onClick = { launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Android App info kholo", color = NeonCyan) }
        Spacer(Modifier.height(96.dp))
    }
}

@Composable
private fun PermCard(
    icon: ImageVector, title: String, desc: String, granted: Boolean,
    buttonText: String?, onClick: () -> Unit
) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (granted) NeonCyan else YWarn, modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(title, color = YText, fontSize = 15.sp)
                Text(if (granted) "Enabled ✓" else "Not enabled", color = if (granted) YOk else YWarn, fontSize = 12.sp)
            }
        }
        Text(desc, color = YTextDim, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 8.dp))
        if (buttonText != null) {
            Button(
                onClick = onClick,
                modifier = Modifier.padding(top = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
            ) { Text(buttonText) }
        }
    }
}
