package com.adlam.wordsearch

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.compose.rememberNavController
import com.adlam.wordsearch.billing.BillingManager
import com.adlam.wordsearch.data.SettingsRepository
import com.adlam.wordsearch.navigation.AdlamNavGraph
import com.adlam.wordsearch.ui.theme.AdlamTheme
import com.adlam.wordsearch.util.LanguageManager

class MainActivity : AppCompatActivity() {
    private lateinit var billingManager: BillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val settingsRepo = SettingsRepository(applicationContext)
        billingManager = BillingManager(applicationContext, settingsRepo)

        // Force Adlam only if no preference is already set (first run)
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            LanguageManager.setLanguage("ff")
        }
        
        enableEdgeToEdge()
        setContent {
            AdlamTheme {
                val navController = rememberNavController()
                AdlamNavGraph(navController = navController, billingManager = billingManager)
            }
        }
    }
}
