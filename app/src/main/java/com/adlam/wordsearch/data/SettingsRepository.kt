package com.adlam.wordsearch.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)

    private val _soundEnabled = MutableStateFlow(prefs.getBoolean("sound_enabled", true))
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _hapticEnabled = MutableStateFlow(prefs.getBoolean("haptic_enabled", true))
    val hapticEnabled: StateFlow<Boolean> = _hapticEnabled.asStateFlow()

    private val _coins = MutableStateFlow(prefs.getInt("coins", 100)) // Starting bonus
    val coins: StateFlow<Int> = _coins.asStateFlow()

    private val _noAds = MutableStateFlow(prefs.getBoolean("no_ads", false))
    val noAds: StateFlow<Boolean> = _noAds.asStateFlow()

    private val _language = MutableStateFlow(prefs.getString("language", "ff-Adlm") ?: "ff-Adlm")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _unlockedWords = MutableStateFlow(
        try {
            val json = prefs.getString("unlocked_words", "[]")
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.getString(it) }.toSet()
        } catch (e: Exception) {
            emptySet()
        }
    )
    val unlockedWords: StateFlow<Set<String>> = _unlockedWords.asStateFlow()

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sound_enabled", enabled).apply()
        _soundEnabled.value = enabled
    }

    fun setHapticEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("haptic_enabled", enabled).apply()
        _hapticEnabled.value = enabled
    }

    fun addCoins(amount: Int) {
        val newAmount = _coins.value + amount
        prefs.edit().putInt("coins", newAmount).apply()
        _coins.value = newAmount
    }

    fun spendCoins(amount: Int): Boolean {
        if (_coins.value >= amount) {
            val newAmount = _coins.value - amount
            prefs.edit().putInt("coins", newAmount).apply()
            _coins.value = newAmount
            return true
        }
        return false
    }

    fun setNoAds(enabled: Boolean) {
        prefs.edit().putBoolean("no_ads", enabled).apply()
        _noAds.value = enabled
    }

    fun setLanguage(lang: String) {
        prefs.edit().putString("language", lang).apply()
        _language.value = lang
    }

    fun unlockWords(words: Set<String>) {
        val current = _unlockedWords.value
        val newlyUnlocked = current + words
        if (newlyUnlocked.size != current.size) {
            val arr = JSONArray(newlyUnlocked.toList())
            prefs.edit().putString("unlocked_words", arr.toString()).apply()
            _unlockedWords.value = newlyUnlocked
        }
    }
}
