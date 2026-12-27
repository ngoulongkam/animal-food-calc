package com.example.animal_food_calc.data

import android.content.SharedPreferences
import javax.inject.Inject

/** Thin wrapper over SharedPreferences. Only repositories should use it. */
class PreferencesDataSource @Inject constructor(
    private val prefs: SharedPreferences,
) {
    fun getString(key: String): String? = prefs.getString(key, null)

    fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }
}
