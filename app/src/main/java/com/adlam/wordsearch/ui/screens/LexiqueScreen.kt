package com.adlam.wordsearch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.adlam.wordsearch.data.WordRepository
import com.adlam.wordsearch.ui.LexiqueData
import com.adlam.wordsearch.ui.components.AdlamText
import com.adlam.wordsearch.ui.theme.AdlamAccent
import com.adlam.wordsearch.ui.theme.AdlamBackground
import com.adlam.wordsearch.ui.theme.AdlamSurface
import androidx.compose.runtime.collectAsState
import com.adlam.wordsearch.data.SettingsRepository
import org.json.JSONArray

@Composable
fun LexiqueScreen(navController: NavController) {
    val context = LocalContext.current
    val settingsRepo = remember { SettingsRepository(context.applicationContext) }
    val unlockedWords by settingsRepo.unlockedWords.collectAsState()
    
    var searchQuery by remember { mutableStateOf("") }
    
    // Load all words from all themes
    val allWords = remember {
        WordRepository.THEME_RES.keys.flatMap { theme ->
            try {
                val json = context.assets.open("words/$theme.json").bufferedReader().readText()
                val arr = JSONArray(json)
                (0 until arr.length()).map { i ->
                    val w = arr.getString(i)
                    LexiqueEntry(
                        word = w,
                        theme = theme,
                        translation = LexiqueData.getTranslation(w)
                    )
                }
            } catch (e: Exception) {
                emptyList()
            }
        }.sortedBy { it.word }
    }

    val filteredWords = allWords.filter { 
        it.word.contains(searchQuery, ignoreCase = true) || it.translation.contains(searchQuery, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdlamBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Text("←", fontSize = 24.sp, color = Color.White)
                }
                
                AdlamText(
                    text = stringResource(R.string.btn_lexique),
                    style = MaterialTheme.typography.headlineMedium.copy(color = AdlamAccent)
                )
                
                Spacer(Modifier.weight(1f))
                
                // Progress
                Text(
                    text = "${unlockedWords.size} / ${allWords.size}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = AdlamAccent)
                )
            }

            // Search Bar
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.search_placeholder), color = Color.White.copy(alpha = 0.4f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = AdlamSurface,
                    unfocusedContainerColor = AdlamSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
            ) {
                items(filteredWords) { entry ->
                    LexiqueItem(entry, isUnlocked = entry.word in unlockedWords)
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color.White.copy(alpha = 0.05f)
                    )
                }
            }
        }
    }
}

data class LexiqueEntry(val word: String, val theme: String, val translation: String)

@Composable
private fun LexiqueItem(entry: LexiqueEntry, isUnlocked: Boolean) {
    val alpha = if (isUnlocked) 1f else 0.4f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isUnlocked) AdlamSurface else AdlamBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(if (isUnlocked) (WordRepository.THEME_EMOJI[entry.theme] ?: "🔤") else "🔒", fontSize = 20.sp)
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            AdlamText(
                text = if (isUnlocked) entry.word else "?????",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = alpha),
                    fontSize = 22.sp
                )
            )
            
            Text(
                text = stringResource(WordRepository.THEME_RES[entry.theme] ?: R.string.btn_play),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdlamAccent.copy(alpha = alpha * 0.7f)
                )
            )
        }

        Text(
            text = if (isUnlocked) entry.translation else "???",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White.copy(alpha = alpha * 0.8f),
                fontWeight = FontWeight.Medium
            )
        )
    }
}
