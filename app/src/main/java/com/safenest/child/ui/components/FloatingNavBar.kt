package com.safenest.child.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
// import com.safenest.child.navigation.Screen

@Composable
fun FloatingNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        GlassCard(
            padding = 4.dp,
            config = LiquidGlassConfig.navBar
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassBottomNavItem(
                    icon = Icons.Default.Dashboard,
                    label = "Home",
//                     selected = currentRoute == Screen.Dashboard.route,
//                     onClick = { onNavigate(Screen.Dashboard.route) }
                )
                GlassBottomNavItem(
                    icon = Icons.Default.LocationOn,
                    label = "Location",
//                     selected = currentRoute == Screen.Location.route,
//                     onClick = { onNavigate(Screen.Location.route) }
                )
                GlassBottomNavItem(
                    icon = Icons.Default.SettingsRemote,
                    label = "Controls",
//                     selected = currentRoute == Screen.Controls.route,
//                     onClick = { onNavigate(Screen.Controls.route) }
                )
                GlassBottomNavItem(
                    icon = Icons.Default.Timeline,
                    label = "Activity",
//                     selected = currentRoute == Screen.AppUsage.route,
//                     onClick = { onNavigate(Screen.AppUsage.route) }
                )
            }
        }
    }
}
