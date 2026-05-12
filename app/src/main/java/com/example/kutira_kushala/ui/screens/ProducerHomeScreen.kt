package com.example.kutira_kushala.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.kutira_kushala.data.model.Product
import com.example.kutira_kushala.data.repo.BusinessRepository
import com.example.kutira_kushala.navigation.NavRoutes
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProducerHomeScreen(navController: NavHostController) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val scope = rememberCoroutineScope()
    val repo = remember { BusinessRepository() }
    val profile by repo.observeBusiness(uid).collectAsState(initial = null)
    val products by repo.observeProducts(uid).collectAsState(initial = emptyList())

    var daily by remember { mutableStateOf("") }
    var weekly by remember { mutableStateOf("") }
    var accepting by remember { mutableStateOf(false) }

    LaunchedEffect(uid) {
        runCatching { repo.ensureBusinessStub(uid) }
    }

    LaunchedEffect(products.map { it.category }) {
        if (products.isNotEmpty()) {
            runCatching { repo.syncCategories(uid) }
        }
    }

    LaunchedEffect(profile?.dailyCapacityText, profile?.weeklyCapacityNote, profile?.acceptingOrders) {
        profile?.let {
            daily = it.dailyCapacityText
            weekly = it.weeklyCapacityNote
            accepting = it.acceptingOrders
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("My Showcase")
                        Text(
                            "${products.size}/${BusinessRepository.MAX_PRODUCTS} products listed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                actions = {
                    TextButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate(NavRoutes.SIGN_IN) {
                            popUpTo(NavRoutes.PRODUCER) { inclusive = true }
                        }
                    }) { Text("Sign out") }
                },
            )
        },
        floatingActionButton = {
            if (products.size < BusinessRepository.MAX_PRODUCTS) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(NavRoutes.productEdit("new"))
                    },
                    modifier = Modifier.padding(bottom = 8.dp),
                ) { Icon(Icons.Default.Add, contentDescription = "Add product") }
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Capacity meter", style = MaterialTheme.typography.titleMedium)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Ready to accept orders")
                            Switch(
                                checked = accepting,
                                onCheckedChange = { v ->
                                    accepting = v
                                    scope.launch {
                                        repo.updateCapacity(uid, v, daily, weekly)
                                    }
                                },
                            )
                        }
                        OutlinedTextField(
                            value = daily,
                            onValueChange = { daily = it },
                            label = { Text("Daily capacity (e.g. 500 baskets/day)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = weekly,
                            onValueChange = { weekly = it },
                            label = { Text("Weekly capacity note (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        TextButton(
                            onClick = {
                                scope.launch { repo.updateCapacity(uid, accepting, daily, weekly) }
                            },
                            modifier = Modifier.align(Alignment.End),
                        ) { Text("Save capacity") }
                    }
                }
            }
            item {
                Text("Business profile", style = MaterialTheme.typography.titleMedium)
                Card(
                    Modifier.clickable { navController.navigate(NavRoutes.PROFILE_EDIT) },
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = profile?.teamPhotoUrl?.takeIf { it.isNotBlank() },
                            contentDescription = null,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(profile?.businessName.orEmpty().ifBlank { "Untitled business" }, style = MaterialTheme.typography.titleMedium)
                            Text(profile?.skillArea.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                            Text(profile?.locationText.orEmpty(), style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(4.dp))
                            Text("Tap to edit profile", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Products (${products.size}/${BusinessRepository.MAX_PRODUCTS})", style = MaterialTheme.typography.titleMedium)
                }
            }
            items(products, key = { it.id }) { p ->
                ProductSummaryCard(p) {
                    navController.navigate(NavRoutes.productEdit(p.id))
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun ProductSummaryCard(product: Product, onClick: () -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = product.imageUrl.takeIf { it.isNotBlank() },
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text(product.name.ifBlank { "Unnamed product" }, style = MaterialTheme.typography.titleSmall)
                Text(product.category.label, style = MaterialTheme.typography.labelMedium)
                Text("Wholesale ₹${"%.2f".format(product.wholesalePrice)} / ${product.unit.ifBlank { "unit" }}", style = MaterialTheme.typography.bodySmall)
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
