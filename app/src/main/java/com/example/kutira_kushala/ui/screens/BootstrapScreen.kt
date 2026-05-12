package com.example.kutira_kushala.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.kutira_kushala.data.model.UserRole
import com.example.kutira_kushala.data.repo.UserRepository
import com.example.kutira_kushala.navigation.NavRoutes
import com.google.firebase.auth.FirebaseAuth

@Composable
fun BootstrapScreen(navController: NavHostController) {
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        if (user == null) {
            navController.navigate(NavRoutes.SIGN_IN) {
                popUpTo(NavRoutes.BOOTSTRAP) { inclusive = true }
            }
            return@LaunchedEffect
        }
        val roleStr = try {
            UserRepository().getRole(user.uid)
        } catch (_: Exception) {
            message = "Could not reach your profile. Choose a role to continue."
            null
        }
        val dest = when (UserRole.fromFirestore(roleStr)) {
            null -> NavRoutes.ROLE
            UserRole.PRODUCER -> NavRoutes.PRODUCER
            UserRole.BUYER -> NavRoutes.BUYER
        }
        navController.navigate(dest) {
            popUpTo(NavRoutes.BOOTSTRAP) { inclusive = true }
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (message == null) {
            CircularProgressIndicator()
        }
    }
}
