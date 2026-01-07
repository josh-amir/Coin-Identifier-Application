package com.example.coinidentifier.FrontEndUIUX.Screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBackClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Privacy Policy",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = cs.surface,
                    titleContentColor = cs.onSurface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Last Updated: December 2024",
                fontSize = 14.sp,
                color = cs.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrivacySection(
                title = "Introduction",
                content = "Welcome to Sinsilyo. We are committed to protecting your privacy and ensuring the security of your personal information. This Privacy Policy explains how we collect, use, store, and protect your information when you use our Coin Identifier app."
            )

            PrivacySection(
                title = "Information We Collect",
                content = """
                    • Camera and Photos: To identify coins through image recognition
                    • User Collections: To maintain your personal coin collections
                    • Device Information: To ensure app functionality
                    • Usage Analytics: To improve app features (optional)
                """.trimIndent()
            )

            PrivacySection(
                title = "Data Storage",
                content = "All your personal data, including photos and collections, is stored locally on your device. We do not store your photos or collection data on our servers. You maintain full control over your data."
            )

            PrivacySection(
                title = "Data Sharing",
                content = "We DO NOT sell, trade, or rent your personal information to third parties. Your data remains private and secure on your device."
            )

            PrivacySection(
                title = "Your Rights",
                content = """
                    • Access: View all data stored within the app
                    • Deletion: Delete specific items or your entire collection
                    • Opt-Out: Disable analytics in settings
                    • Camera Permissions: Revoke access in device settings
                """.trimIndent()
            )

            PrivacySection(
                title = "Contact Us",
                content = "If you have questions about this Privacy Policy, please contact us at support@sinsilyo.app"
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PrivacySection(
    title: String,
    content: String
) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(
            title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            content,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 20.sp
        )
    }
}

