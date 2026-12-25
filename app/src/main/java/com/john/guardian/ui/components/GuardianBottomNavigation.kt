package com.john.guardian.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.john.guardian.R
import com.john.guardian.ui.navigation.NewsTab
import com.john.guardian.ui.theme.MenuSelected

/** White in both day and night mode, as in the original design. */
@Composable
fun GuardianBottomNavigation(
    currentTab: NewsTab,
    onTabSelected: (NewsTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .testTag(stringResource(id = R.string.navigation_bottom))
            .shadow(8.dp)
            .background(Color.White)
            .fillMaxWidth()
            .height(56.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.Center
    ) {
        NewsTab.values().forEach { tab ->
            val selected = tab == currentTab
            val color = if (selected) MenuSelected else Color.Black
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 168.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .selectable(
                        selected = selected,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = rememberRipple(bounded = false, color = MenuSelected),
                        role = Role.Tab,
                        onClick = { onTabSelected(tab) }
                    )
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = tab.iconRes),
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = stringResource(id = tab.titleRes),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = color
                )
            }
        }
    }
}
