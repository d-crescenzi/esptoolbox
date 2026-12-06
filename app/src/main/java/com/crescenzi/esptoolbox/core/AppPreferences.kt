package com.crescenzi.esptoolbox.core

import android.content.Context
import androidx.core.content.edit

class AppPreferences(context: Context) {

    companion object {
        private const val PREFS_NAME = "app_prefs"
        private const val KEY_CROSS_PROMO_SHOWN = "cross_promo_shown"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun consumeCrossPromo(): Boolean {
        if (prefs.getBoolean(KEY_CROSS_PROMO_SHOWN, false)) return false
        prefs.edit { putBoolean(KEY_CROSS_PROMO_SHOWN, true) }
        return true
    }
}
