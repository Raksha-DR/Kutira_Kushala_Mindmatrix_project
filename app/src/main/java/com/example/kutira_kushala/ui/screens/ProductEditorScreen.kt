package com.example.kutira_kushala.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.kutira_kushala.data.ImageCompressor
import com.example.kutira_kushala.data.genai.GenAiHelper
import com.example.kutira_kushala.data.model.Product
import com.example.kutira_kushala.data.model.ProductCategory
import com.example.kutira_kushala.data.repo.BusinessRepository
import com.example.kutira_kushala.data.repo.StorageRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditorScreen(navController: NavHostController, existingId: String?) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val businessRepo = remember { BusinessRepository() }
    val storageRepo = remember { StorageRepository() }
    val db = remember { FirebaseFirestore.getInstance() }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var weeklyCapacity by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ProductCategory.OTHER) }
    var imageUrl by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var skillHint by remember { mutableStateOf("") }

    LaunchedEffect(uid) {
        val b = db.collection("businesses").document(uid).get().await()
        if (b.exists()) {
            skillHint = b.getString("skillArea").orEmpty()
        }
    }

    LaunchedEffect(existingId) {
        val id = existingId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val doc = db.collection("businesses").document(uid).collection("products").document(id).get().await()
        if (!doc.exists()) return@LaunchedEffect
        val p = Product.fromSnapshot(doc, uid)
        name = p.name
        description = p.description
        price = if (p.wholesalePrice == 0.0) "" else p.wholesalePrice.toString()
        unit = p.unit
        quantity = p.quantityText
        weeklyCapacity = p.weeklyCapacityText
        category = p.category
        imageUrl = p.imageUrl
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                statusIsError = false
                status = "Preparing image…"
                val bytes = ImageCompressor.compressJpeg(context, uri)
                if (bytes.isEmpty()) {
                    statusIsError = true
                    status = "Could not read this image format. Try JPG/PNG from Files, or pick “Photos” instead of a cloud-only thumbnail."
                    return@launch
                }
                status = "Uploading image…"
                val path = "businesses/$uid/products/${existingId ?: "new_${System.currentTimeMillis()}"}.jpg"
                val url = storageRepo.uploadBytes(path, bytes)
                imageUrl = url
                status = "Image uploaded."
            } catch (e: Exception) {
                statusIsError = true
                status = e.message ?: "Upload failed. Check Storage rules and network."
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (existingId.isNullOrBlank()) "Add product" else "Edit product") },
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
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AsyncImage(
                    model = imageUrl.takeIf { it.isNotBlank() },
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            Button(
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Product photo") }
            Button(onClick = {
                description = GenAiHelper.suggestProductDescription(
                    businessSkill = skillHint,
                    productName = name,
                    category = category,
                )
            }) { Text("GenAI: suggest description") }
            OutlinedTextField(name, { name = it }, label = { Text("Product name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                price,
                { value -> price = value.filter { it.isDigit() || it == '.' } },
                label = { Text("Wholesale price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(unit, { unit = it }, label = { Text("Unit (e.g. kg, dozen, piece)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                quantity,
                { quantity = it },
                label = { Text("Available quantity (e.g. 500 pieces)") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                weeklyCapacity,
                { weeklyCapacity = it },
                label = { Text("Capacity per week (e.g. 2,000 pieces/week)") },
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Category", style = MaterialTheme.typography.labelLarge)
            Box {
                TextButton(onClick = { menuExpanded = true }) {
                    Text("${category.label} ▼")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    ProductCategory.entries.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.label) },
                            onClick = {
                                category = c
                                menuExpanded = false
                            },
                        )
                    }
                }
            }

            status?.let {
                Text(
                    it,
                    color = if (statusIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        try {
                            val isNew = existingId.isNullOrBlank()
                            val trimmedName = name.trim()
                            val trimmedUnit = unit.trim()
                            val priceValue = price.toDoubleOrNull()
                            if (trimmedName.isBlank()) {
                                statusIsError = true
                                status = "Product name is required."
                                return@launch
                            }
                            if (priceValue == null || priceValue <= 0.0) {
                                statusIsError = true
                                status = "Enter a valid wholesale price."
                                return@launch
                            }
                            if (trimmedUnit.isBlank()) {
                                statusIsError = true
                                status = "Unit is required, for example kg, dozen, or piece."
                                return@launch
                            }
                            if (isNew && businessRepo.productCount(uid) >= BusinessRepository.MAX_PRODUCTS) {
                                statusIsError = true
                                status = "Maximum ${BusinessRepository.MAX_PRODUCTS} products per profile."
                                return@launch
                            }
                            val product = Product(
                                id = existingId.orEmpty(),
                                businessId = uid,
                                name = trimmedName,
                                description = description.trim(),
                                wholesalePrice = priceValue,
                                unit = trimmedUnit,
                                category = category,
                                quantityText = quantity.trim(),
                                weeklyCapacityText = weeklyCapacity.trim(),
                                imageUrl = imageUrl,
                            )
                            businessRepo.saveProduct(uid, product, existingId)
                            navController.popBackStack()
                        } catch (e: Exception) {
                            statusIsError = true
                            status = e.message ?: "Save failed"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) { Text("Save product") }

            if (!existingId.isNullOrBlank()) {
                TextButton(
                    onClick = {
                        scope.launch {
                            try {
                                businessRepo.deleteProduct(uid, existingId)
                                navController.popBackStack()
                            } catch (e: Exception) {
                                statusIsError = true
                                status = e.message ?: "Delete failed"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Delete product", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
