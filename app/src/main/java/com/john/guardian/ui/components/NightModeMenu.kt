package com.john.guardian.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.john.guardian.R
import com.john.guardian.ui.theme.NightMode

// The menu covers the button that opens it.
private val MENU_OFFSET = DpOffset(0.dp, (-48).dp)
private val MENU_WIDTH = 196.dp

private enum class OpenMenu { None, Overflow, NightMode }

@Composable
fun NightModeMenu(
    nightMode: NightMode,
    onNightModeSelected: (NightMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var openMenu by remember { mutableStateOf(OpenMenu.None) }
    val close = { openMenu = OpenMenu.None }

    Box(modifier = modifier) {
        IconButton(onClick = { openMenu = OpenMenu.Overflow }) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(id = R.string.more_options),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        DropdownMenu(
            expanded = openMenu == OpenMenu.Overflow,
            onDismissRequest = close,
            offset = MENU_OFFSET,
            modifier = Modifier.width(MENU_WIDTH)
        ) {
            DropdownMenuItem(
                text = { MenuText(stringResource(id = R.string.menu_night_mode)) },
                trailingIcon = {
                    Icon(imageVector = Icons.Filled.ArrowRight, contentDescription = null)
                },
                onClick = { openMenu = OpenMenu.NightMode }
            )
        }
        DropdownMenu(
            expanded = openMenu == OpenMenu.NightMode,
            onDismissRequest = close,
            offset = MENU_OFFSET,
            modifier = Modifier.width(MENU_WIDTH)
        ) {
            Text(
                text = stringResource(id = R.string.menu_night_mode),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            NightMode.values().forEach { mode ->
                val select = {
                    close()
                    onNightModeSelected(mode)
                }
                DropdownMenuItem(
                    text = { MenuText(stringResource(id = mode.titleRes)) },
                    trailingIcon = { RadioButton(selected = mode == nightMode, onClick = select) },
                    onClick = select
                )
            }
        }
    }
}

@Composable
private fun MenuText(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurface
    )
}
