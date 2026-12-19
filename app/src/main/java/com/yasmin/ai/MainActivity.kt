package com.yasmin.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.yasmin.ai.ui.YasminRoot
import com.yasmin.ai.ui.YasminTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YasminTheme {
                YasminRoot()
            }
        }
    }
}
