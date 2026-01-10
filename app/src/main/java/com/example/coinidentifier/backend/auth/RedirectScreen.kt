package com.example.coinidentifier.backend.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay

@Composable
fun RedirectScreen(navController: NavHostController, targetRoute: String) {
    // Show a loading screen
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1000) // 1 second
        navController.navigate(targetRoute) {
            popUpTo("redirect_to_auth") { inclusive = true }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
        Text("Redirecting to Login Page", modifier = Modifier.padding(top = 16.dp))
    }
}


