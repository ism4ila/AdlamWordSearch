package com.adlam.wordsearch.ui.screens

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.adlam.wordsearch.R
import com.adlam.wordsearch.data.SettingsRepository
import com.adlam.wordsearch.ui.components.AdlamText
import com.adlam.wordsearch.ui.theme.AdlamAccent
import com.adlam.wordsearch.ui.theme.AdlamBackground
import com.adlam.wordsearch.ui.theme.AdlamSurface
import com.adlam.wordsearch.util.LanguageManager

@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val settingsRepo = remember { SettingsRepository(context.applicationContext) }
    
    val soundEnabled by settingsRepo.soundEnabled.collectAsState()
    val hapticEnabled by settingsRepo.hapticEnabled.collectAsState()
    
    // Use AppCompatDelegate as the source of truth for the UI state
    val currentLocales = AppCompatDelegate.getApplicationLocales()
    val currentLang = if (currentLocales.isEmpty) "ff" else currentLocales.toLanguageTags()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdlamBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Text("←", fontSize = 24.sp, color = Color.White)
                }
                
                AdlamText(
                    text = stringResource(R.string.title_settings),
                    style = MaterialTheme.typography.headlineMedium.copy(color = AdlamAccent)
                )
            }

            Spacer(Modifier.height(32.dp))

            // Settings Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(AdlamSurface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingToggle(
                    icon = "🔊",
                    label = stringResource(R.string.label_sound),
                    subLabel = stringResource(R.string.sub_sound),
                    enabled = soundEnabled,
                    onToggle = { settingsRepo.setSoundEnabled(it) }
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                SettingToggle(
                    icon = "𞤑",
                    label = stringResource(R.string.label_haptic),
                    subLabel = stringResource(R.string.sub_haptic),
                    enabled = hapticEnabled,
                    onToggle = { settingsRepo.setHapticEnabled(it) }
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                // Language selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AdlamBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🌐", fontSize = 20.sp)
                        }
                        AdlamText(
                            text = stringResource(R.string.label_language),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    val languages = listOf(
                        "ff" to "𞤀𞤣𞤤𞤢𞤥",
                        "en" to "English",
                        "fr" to "Français",
                        "ar" to "العربية"
                    )

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        languages.forEachIndexed { index, (code, label) ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = languages.size),
                                onClick = {
                                    settingsRepo.setLanguage(code)
                                    LanguageManager.setLanguage(code)
                                },
                                selected = currentLang == code,
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = AdlamAccent,
                                    activeContentColor = Color.Black,
                                    inactiveContainerColor = AdlamBackground,
                                    inactiveContentColor = Color.White
                                )
                            ) {
                                Text(label, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            
            // About section (optional)
            Text(
                text = "Version 1.0",
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun SettingToggle(
    icon: String,
    label: String,
    subLabel: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AdlamBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 20.sp)
        }

        Column(modifier = Modifier.weight(1f)) {
            AdlamText(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.White.copy(alpha = 0.6f)
                )
            )
        }

        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AdlamAccent,
                checkedTrackColor = AdlamAccent.copy(alpha = 0.5f)
            )
        )
    }
}
