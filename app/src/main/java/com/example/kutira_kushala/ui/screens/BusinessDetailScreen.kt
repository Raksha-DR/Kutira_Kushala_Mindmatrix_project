package com.example.kutira_kushala.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.kutira_kushala.data.model.Product
import com.example.kutira_kushala.data.repo.BusinessRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDetailScreen(navController: NavHostController, businessId: String) {
    val context = LocalContext.current
    val repo = remember { BusinessRepository() }
    val profile by repo.observeBusiness(businessId).collectAsState(initial = null)
    val products by repo.observeProducts(businessId).collectAsState(initial = emptyList())

    fun dial() {
        val raw = profile?.contactPhone?.trim().orEmpty()
        if (raw.isEmpty()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(raw)}"))
        context.startActivity(intent)
    }

    fun whatsapp() {
        val raw = profile?.whatsappNumber?.trim().orEmpty().filter { it.isDigit() }
        if (raw.isEmpty()) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$raw"))
        context.startActivity(intent)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(profile?.businessName.orEmpty().ifBlank { "Business" }) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                AsyncImage(
                    model = profile?.teamPhotoUrl?.takeIf { it.isNotBlank() },
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                )
                Text(profile?.skillArea.orEmpty(), style = MaterialTheme.typography.titleMedium)
                Text(
                    listOfNotNull(
                        profile?.locationText?.takeIf { it.isNotBlank() },
                        profile?.district?.takeIf { it.isNotBlank() },
                        profile?.state?.takeIf { it.isNotBlank() },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                Text("Capacity", style = MaterialTheme.typography.labelLarge)
                Text(profile?.dailyCapacityText.orEmpty().ifBlank { "—" }, style = MaterialTheme.typography.bodyLarge)
                Text(profile?.weeklyCapacityNote.orEmpty(), style = MaterialTheme.typography.bodySmall)
                Text(
                    if (profile?.acceptingOrders == true) "Ready to accept orders" else "Currently unavailable",
                    color = if (profile?.acceptingOrders == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { dial() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Call, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Call")
                        }
                    }
                    OutlinedButton(
                        onClick = { whatsapp() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("WhatsApp")
                        }
                    }
                }
            }
            item {
                Text("Products", style = MaterialTheme.typography.titleMedium)
            }
            items(products, key = { it.id }) { p ->
                ProductDetailCard(p)
            }
        }
    }
}

@Composable
private fun ProductDetailCard(product: Product) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = product.imageUrl.takeIf { it.isNotBlank() },
                contentDescription = null,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text(product.name.ifBlank { "Product" }, style = MaterialTheme.typography.titleSmall)
                Text(product.category.label, style = MaterialTheme.typography.labelMedium)
                Text(product.description, style = MaterialTheme.typography.bodySmall)
                Text(
                    "Wholesale ₹${"%.2f".format(product.wholesalePrice)} / ${product.unit.ifBlank { "unit" }}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (product.quantityText.isNotBlank()) {
                    Text("Available: ${product.quantityText}", style = MaterialTheme.typography.bodySmall)
                }
                if (product.weeklyCapacityText.isNotBlank()) {
                    Text("Weekly capacity: ${product.weeklyCapacityText}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
