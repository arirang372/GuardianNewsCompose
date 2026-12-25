package com.john.guardian.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.john.guardian.ui.theme.NightMode
import com.john.guardian.ui.theme.TheGuardianNewsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var nightMode by rememberSaveable { mutableStateOf(NightMode.System) }
            TheGuardianNewsTheme(darkTheme = nightMode.isDark()) {
                TheGuardianNewsApp(
                    nightMode = nightMode,
                    onNightModeSelected = { nightMode = it }
                )
            }
        }
    }
}
