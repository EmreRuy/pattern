package com.emreuyar.pattern.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.ui.graphics.vector.ImageVector
import com.emreuyar.pattern.R

data class BottomNavigationItem(
    @param:StringRes val label: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any
) {
    companion object {
        fun items(): List<BottomNavigationItem> = listOf(
            BottomNavigationItem(
                label = R.string.nav_habits,
                selectedIcon = Icons.Rounded.GridView,
                unselectedIcon = Icons.Outlined.GridView,
                route = Destination.Home
            ),
            BottomNavigationItem(
                label = R.string.add,
                selectedIcon = Icons.Rounded.Add,
                unselectedIcon = Icons.Rounded.Add,
                route = Destination.Add
            ),
            BottomNavigationItem(
                label = R.string.nav_insights,
                selectedIcon = Icons.Rounded.Analytics,
                unselectedIcon = Icons.Outlined.Analytics,
                route = Destination.Profile
            )
        )
    }
}
