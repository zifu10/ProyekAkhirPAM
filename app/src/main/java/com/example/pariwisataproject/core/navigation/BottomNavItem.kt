package com.example.pariwisataproject.core.navigation

import androidx.annotation.DrawableRes
import com.example.pariwisataproject.R

sealed class BottomNavItem(
    val route: String,
    val label: String,
    @DrawableRes val icon: Int
) {
    object Home : BottomNavItem(AppRoute.HOME, "Home", R.drawable.ic_home)
    object Destinasi : BottomNavItem(AppRoute.DESTINASI, "Destinasi", R.drawable.ic_map)
    object Community : BottomNavItem(AppRoute.COMMUNITY, "Komunitas", R.drawable.ic_community)
    object Setting : BottomNavItem(AppRoute.SETTING, "Setting", R.drawable.ic_setting)

    companion object {
        val items = listOf(Home, Destinasi, Community, Setting)
    }
}
