package com.example.kutira_kushala.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.kutira_kushala.data.model.BusinessProfile
import com.example.kutira_kushala.data.repo.BusinessRepository
import com.example.kutira_kushala.data.repo.StorageRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditorScreen(navController: NavHostController) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val businessRepo = remember { BusinessRepository() }
    val storageRepo = remember { StorageRepository() }
    val remote by businessRepo.observeBusiness(uid).collectAsState(initial = null)

    var businessName by remember { mutableStateOf("") }
    var skill by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var teamUrl by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    LaunchedEffect(remote) {
        val p = remote ?: return@LaunchedEffect
        businessName = p.businessName
        skill = p.skillArea
        location = p.locationText
        district = p.district
        state = p.state
        contactPhone = p.contactPhone
        whatsapp = p.whatsappNumber
        teamUrl = p.teamPhotoUrl
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                statusIsError = false
                status = "Preparing photo…"
                val bytes = ImageCompressor.compressJpeg(context, uri)
                if (bytes.isEmpty()) {
                    statusIsError = true
                    status = "Could not read this image format. Try JPG/PNG from Files, or pick “Photos” instead of a cloud-only thumbnail."
                    return@launch
                }
                status = "Uploading photo…"
                val url = storageRepo.uploadBytes("businesses/$uid/team.jpg", bytes)
                teamUrl = url
                status = "Photo updated. Tap Save profile to publish."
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
                title = { Text("Edit business profile") },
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
                    model = teamUrl.takeIf { it.isNotBlank() },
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
            ) { Text("Upload family / team photo") }
            Button(onClick = {
                businessName = GenAiHelper.suggestBusinessTagline(skill, district)
            }) { Text("GenAI: suggest tagline") }
            OutlinedTextField(businessName, { businessName = it }, label = { Text("Business name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(skill, { skill = it }, label = { Text("Skill area") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(location, { location = it }, label = { Text("Location (text)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(district, { district = it }, label = { Text("District") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state, { state = it }, label = { Text("State") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                contactPhone,
                { contactPhone = it },
                label = { Text("Contact phone (for calls)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                whatsapp,
                { whatsapp = it },
                label = { Text("WhatsApp number (optional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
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
                            val trimmedName = businessName.trim()
                            val trimmedSkill = skill.trim()
                            val trimmedDistrict = district.trim()
                            val trimmedState = state.trim()
                            if (trimmedName.isBlank()) {
                                statusIsError = true
                                status = "Business name is required."
                                return@launch
                            }
                            if (trimmedSkill.isBlank()) {
                                statusIsError = true
                                status = "Skill area is required."
                                return@launch
                            }
                            if (trimmedDistrict.isBlank() || trimmedState.isBlank()) {
                                statusIsError = true
                                status = "District and state are required."
                                return@launch
                            }
                            val base = remote
                            val profile = BusinessProfile(
                                id = uid,
                                ownerUid = uid,
                                businessName = trimmedName,
                                skillArea = trimmedSkill,
                                locationText = location.trim(),
                                district = trimmedDistrict,
                                state = trimmedState,
                                teamPhotoUrl = teamUrl,
                                acceptingOrders = base?.acceptingOrders ?: false,
                                dailyCapacityText = base?.dailyCapacityText.orEmpty(),
                                weeklyCapacityNote = base?.weeklyCapacityNote.orEmpty(),
                                contactPhone = contactPhone.trim(),
                                whatsappNumber = whatsapp.trim(),
                                categories = base?.categories ?: emptyList(),
                            )
                            businessRepo.saveBusiness(profile)
                            navController.popBackStack()
                        } catch (e: Exception) {
                            statusIsError = true
                            status = e.message ?: "Save failed"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) { Text("Save profile") }
        }
    }
}
