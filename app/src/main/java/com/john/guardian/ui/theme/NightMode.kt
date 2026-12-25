package com.john.guardian.ui.theme

import android.content.Context
import android.os.PowerManager
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.john.guardian.R

enum class NightMode(@StringRes val titleRes: Int) {
    System(R.string.menu_night_mode_system),
    Day(R.string.menu_night_mode_day),
    Night(R.string.menu_night_mode_night),

    /** Dark while battery saver is on. */
    Auto(R.string.menu_night_mode_auto);

    @Composable
    fun isDark(): Boolean = when (this) {
        System -> isSystemInDarkTheme()
        Day -> false
        Night -> true
        Auto -> {
            val context = LocalContext.current
            (context.getSystemService(Context.POWER_SERVICE) as PowerManager).isPowerSaveMode
        }
    }
}
