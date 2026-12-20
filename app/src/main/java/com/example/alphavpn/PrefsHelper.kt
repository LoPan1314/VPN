package com.example.alphavpn

import android.content.Context
import android.content.SharedPreferences

object PrefsHelper {
    const val PREFS_NAME = "alpha_vpn_prefs"
    const val KEY_TARGET_PACKAGES = "target_packages"
    const val KEY_CLASH_PACKAGE = "clash_package"
    const val DEFAULT_CLASH_PKG = "com.github.metacubex.clash.meta"

    @Suppress("DEPRECATION")
    fun getPrefs(context: Context): SharedPreferences {
        return try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE)
        } catch (e: SecurityException) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun getTargetPackages(context: Context): Set<String> {
        return getPrefs(context).getStringSet(KEY_TARGET_PACKAGES, emptySet()) ?: emptySet()
    }

    fun setTargetPackages(context: Context, pkgs: Set<String>) {
        getPrefs(context).edit().putStringSet(KEY_TARGET_PACKAGES, pkgs).apply()
    }
}
