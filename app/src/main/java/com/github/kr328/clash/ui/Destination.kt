package com.github.kr328.clash.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.github.kr328.clash.R

/** 四个一级目的地。 */
enum class Destination(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    @DrawableRes val selectedIconRes: Int,
) {
    Home(
        R.string.nav_home,
        R.drawable.ic_home_outlined,
        R.drawable.ic_home_filled,
    ),
    Proxy(
        R.string.nav_proxy,
        R.drawable.ic_route_outlined,
        R.drawable.ic_route_filled,
    ),
    Profiles(
        R.string.nav_profiles,
        R.drawable.ic_list_outlined,
        R.drawable.ic_list_filled,
    ),
    Settings(
        R.string.nav_settings,
        R.drawable.ic_settings_outlined,
        R.drawable.ic_settings_filled,
    ),
}
