package com.adlam.wordsearch.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.adlam.wordsearch.R
import com.adlam.wordsearch.data.ScoreRepository
import com.adlam.wordsearch.navigation.Screen
import com.adlam.wordsearch.ui.components.AdlamText
import com.adlam.wordsearch.ui.theme.AdlamAccent
import com.adlam.wordsearch.ui.theme.AdlamAccent2
import com.adlam.wordsearch.ui.theme.AdlamBackground
import com.adlam.wordsearch.ui.theme.AdlamSurface

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val scoreRepository = remember { ScoreRepository(context.applicationContext) }
    val bestScore by produceState(initialValue = 0) {
        scoreRepository.getBestGlobalScoreFlow().collect { value = it }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdlamBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Meilleur score
            BestScoreBadge(
                score = bestScore,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )

            // Settings Button
            IconButton(
                onClick = { navController.navigate(Screen.Settings.route) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Text("⚙️", fontSize = 24.sp)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Logo gradient "𞤐𞤑"
                AdlamLogoBadge()

                Spacer(modifier = Modifier.height(28.dp))

                // Titre
                AdlamText(
                    text = stringResource(R.string.home_title),
                    modifier = Modifier.testTag("home_title"),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = AdlamAccent,
                        textAlign = TextAlign.Center
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(64.dp))

                // Bouton Jouer
                GradientButton(
                    text = stringResource(R.string.btn_play),
                    gradient = Brush.horizontalGradient(listOf(AdlamAccent, AdlamAccent2)),
                    textColor = Color(0xFF0F172A),
                    onClick = { navController.navigate(Screen.Selection.route) },
                    modifier = Modifier.fillMaxWidth().testTag("home_play")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Bouton Scores
                SecondaryButton(
                    text = stringResource(R.string.btn_scores),
                    onClick = { navController.navigate(Screen.Scores.route) },
                    modifier = Modifier.fillMaxWidth().testTag("home_scores")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Bouton Lexique
                SecondaryButton(
                    text = stringResource(R.string.btn_lexique),
                    onClick = { navController.navigate(Screen.Lexique.route) },
                    modifier = Modifier.fillMaxWidth().testTag("home_lexique")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Bouton Boutique
                SecondaryButton(
                    text = stringResource(R.string.btn_shop),
                    onClick = { navController.navigate(Screen.Shop.route) },
                    modifier = Modifier.fillMaxWidth().testTag("home_shop")
                )
            }
        }
    }
}

@Composable
private fun AdlamLogoBadge() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .size(100.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(listOf(AdlamAccent, AdlamAccent2))
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "𞤐𞤑",
            style = MaterialTheme.typography.headlineMedium.copy(
                color = Color(0xFF0F172A),
                fontSize = 40.sp,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
private fun BestScoreBadge(score: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AdlamSurface)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "⭐", fontSize = 14.sp)
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.labelSmall.copy(color = AdlamAccent)
        )
    }
}

@Composable
private fun GradientButton(
    text: String,
    gradient: Brush,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AdlamText(
            text = text,
            style = MaterialTheme.typography.titleLarge.copy(color = textColor),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(AdlamSurface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AdlamText(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(color = AdlamAccent2),
            textAlign = TextAlign.Center
        )
    }
}
