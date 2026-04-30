package com.adlam.wordsearch.ui.screens

import android.app.Activity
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.adlam.wordsearch.billing.BillingManager
import com.adlam.wordsearch.data.SettingsRepository
import com.adlam.wordsearch.ui.components.AdlamText
import com.adlam.wordsearch.ui.theme.AdlamAccent
import com.adlam.wordsearch.ui.theme.AdlamBackground
import com.adlam.wordsearch.ui.theme.AdlamSurface
import com.android.billingclient.api.ProductDetails

@Composable
fun ShopScreen(
    navController: NavController,
    billingManager: BillingManager
) {
    val context = LocalContext.current
    val settingsRepo = remember { SettingsRepository(context.applicationContext) }
    
    val coins by settingsRepo.coins.collectAsState()
    val noAds by settingsRepo.noAds.collectAsState()
    val products by billingManager.products.collectAsState()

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
                    text = stringResource(R.string.btn_shop),
                    style = MaterialTheme.typography.headlineMedium.copy(color = AdlamAccent)
                )
                
                Spacer(Modifier.weight(1f))
                
                // Coin balance
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🪙", fontSize = 20.sp)
                    Spacer(Modifier.padding(4.dp))
                    Text(
                        text = coins.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(color = AdlamAccent)
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Display available products
                val coinProduct = products.find { it.productId == BillingManager.PRODUCT_COINS_100 }
                if (coinProduct != null) {
                    ShopItem(
                        icon = "💰",
                        title = "100 " + stringResource(R.string.label_coins),
                        description = coinProduct.description,
                        price = coinProduct.oneTimePurchaseOfferDetails?.formattedPrice ?: "Buy",
                        onClick = {
                            billingManager.launchBillingFlow(context as Activity, coinProduct)
                        }
                    )
                } else {
                    // Fallback visually if not loaded
                    ShopItem(
                        icon = "💰",
                        title = "100 " + stringResource(R.string.label_coins),
                        description = "Loading...",
                        price = "...",
                        onClick = {}
                    )
                }

                val noAdsProduct = products.find { it.productId == BillingManager.PRODUCT_NO_ADS }
                if (noAdsProduct != null && !noAds) {
                    ShopItem(
                        icon = "🚫",
                        title = stringResource(R.string.label_no_ads),
                        description = noAdsProduct.description,
                        price = noAdsProduct.oneTimePurchaseOfferDetails?.formattedPrice ?: "Buy",
                        onClick = {
                            billingManager.launchBillingFlow(context as Activity, noAdsProduct)
                        }
                    )
                } else if (noAds) {
                    ShopItem(
                        icon = "✅",
                        title = stringResource(R.string.label_no_ads),
                        description = "Purchased",
                        price = "Owned",
                        onClick = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItem(
    icon: String,
    title: String,
    description: String,
    price: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AdlamSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AdlamBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 24.sp)
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            AdlamText(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.White.copy(alpha = 0.6f)
                )
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(AdlamAccent.copy(alpha = 0.2f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = price,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = AdlamAccent,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
