package com.example.coinidentifier.backend.testing
}
    }
        )
            details = e.message ?: "Unknown error"
            message = "Exception during sign up",
            success = false,
            testName = "Sign Up Test",
        TestResult(
    } catch (e: Exception) {
        }
            }
                }
                    )
                        details = error
                        message = "Sign up failed",
                        success = false,
                        testName = "Sign Up Test",
                    TestResult(
                } else {
                    )
                        details = "Got expected response: $error"
                        message = "Auth endpoint is working",
                        success = true,
                        testName = "Sign Up Test",
                    TestResult(
                    error.contains("email", ignoreCase = true)) {
                    error.contains("exist", ignoreCase = true) ||
                if (error.contains("already", ignoreCase = true) ||
                // Check if it's a "user already exists" error (which means the endpoint is working)
                val error = result.exceptionOrNull()?.message ?: "Unknown error"
            else -> {
            }
                )
                    details = "User ID: ${user?.id ?: "unknown"}\nEmail: $testEmail"
                    message = "Sign up successful",
                    success = true,
                    testName = "Sign Up Test",
                TestResult(
                val user = result.getOrNull()
            result.isSuccess -> {
        when {

        val result = SupabaseAuthService.signUp(testEmail, testPassword)
    return try {

    val testPassword = "TestPassword123!"
    val testEmail = "test${System.currentTimeMillis()}@example.com"
    // Generate random test email
suspend fun testSignUp(): TestResult {

}
    }
        )
            details = e.message
            message = "Auth endpoint is working (rejected invalid credentials)",
            success = true,
            testName = "Invalid Credentials Test",
        TestResult(
    } catch (e: Exception) {
        }
            )
                details = "Authentication succeeded when it shouldn't have"
                message = "Should have rejected invalid credentials",
                success = false,
                testName = "Invalid Credentials Test",
            TestResult(
        } else {
            )
                details = result.exceptionOrNull()?.message
                message = "Correctly rejected invalid credentials",
                success = true,
                testName = "Invalid Credentials Test",
            TestResult(
        if (result.isFailure) {

        )
            "wrongpassword"
            "invalid@test.com",
        val result = SupabaseAuthService.signIn(
    return try {
suspend fun testInvalidCredentials(): TestResult {

}
    }
        )
            details = e.message ?: "Unknown error"
            message = "Failed to connect to Supabase",
            success = false,
            testName = "Connection Test",
        TestResult(
    } catch (e: Exception) {
        )
            details = "Status: ${response.status.value}"
            message = "Successfully connected to Supabase",
            success = true,
            testName = "Connection Test",
        TestResult(

        client.close()
        val response: HttpResponse = client.get(BuildConfig.SUPABASE_URL)
        val client = io.ktor.client.HttpClient(io.ktor.client.engine.okhttp.OkHttp)
    return try {
suspend fun testConnection(): TestResult {

}
    }
        )
            details = url
            message = "URL format is valid",
            success = true,
            testName = "URL Format Check",
        else -> TestResult(
        )
            details = "Expected format: https://xxxxx.supabase.co"
            message = "URL doesn't appear to be a valid Supabase URL",
            success = false,
            testName = "URL Format Check",
        !url.contains(".supabase.co") -> TestResult(
        )
            details = "Current URL: $url"
            message = "URL must start with https://",
            success = false,
            testName = "URL Format Check",
        !url.startsWith("https://") -> TestResult(
        )
            message = "URL is empty"
            success = false,
            testName = "URL Format Check",
        url.isEmpty() -> TestResult(
    return when {

    val url = BuildConfig.SUPABASE_URL
fun testUrlFormat(): TestResult {

}
    }
        )
            details = "URL: ${BuildConfig.SUPABASE_URL}"
            message = "All configuration values are present",
            success = true,
            testName = "BuildConfig Check",
        else -> TestResult(
        )
            details = "Add SUPABASE_ANON_KEY to local.properties"
            message = "SUPABASE_ANON_KEY is not configured",
            success = false,
            testName = "BuildConfig Check",
        !keyExists -> TestResult(
        )
            details = "Add SUPABASE_URL to local.properties"
            message = "SUPABASE_URL is not configured",
            success = false,
            testName = "BuildConfig Check",
        !urlExists -> TestResult(
        )
            details = "Check your local.properties file and build.gradle.kts configuration"
            message = "Both SUPABASE_URL and SUPABASE_ANON_KEY are missing",
            success = false,
            testName = "BuildConfig Check",
        !urlExists && !keyExists -> TestResult(
    return when {

    val keyExists = BuildConfig.SUPABASE_ANON_KEY.isNotEmpty()
    val urlExists = BuildConfig.SUPABASE_URL.isNotEmpty()
fun testBuildConfig(): TestResult {

}
    return results

    results.add(testSignUp())
    // Test 5: Test Sign Up

    results.add(testInvalidCredentials())
    // Test 4: Test Invalid Credentials

    results.add(testConnection())
    // Test 3: Test Connection (Health Check)

    results.add(testUrlFormat())
    // Test 2: Check URL Format

    results.add(testBuildConfig())
    // Test 1: Check BuildConfig

    val results = mutableListOf<TestResult>()
suspend fun runAllTests(): List<TestResult> {
// Test Functions

)
    val details: String? = null
    val message: String,
    val success: Boolean,
    val testName: String,
data class TestResult(

}
    }
        }
            }
                )
                    lineHeight = 16.sp
                    color = Color.Gray.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    result.details,
                Text(
                Spacer(modifier = Modifier.height(4.dp))
            if (result.details != null) {

            )
                lineHeight = 20.sp
                color = if (result.success) Color.Gray else Color(0xFFF44336),
                fontSize = 14.sp,
                result.message,
            Text(

            Spacer(modifier = Modifier.height(4.dp))

            )
                color = Color.White
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                result.testName,
            Text(
        Column(modifier = Modifier.weight(1f)) {

        Spacer(modifier = Modifier.width(12.dp))

        )
            modifier = Modifier.size(24.dp)
            tint = if (result.success) Color(0xFF4CAF50) else Color(0xFFF44336),
            contentDescription = null,
            imageVector = if (result.success) Icons.Default.CheckCircle else Icons.Default.Cancel,
        Icon(
    ) {
        verticalAlignment = Alignment.Top
        modifier = Modifier.fillMaxWidth(),
    Row(
fun TestResultItem(result: TestResult) {
@Composable

}
    }
        }
            }
                }
                    )
                        fontWeight = FontWeight.Medium
                        fontSize = 14.sp,
                        color = Color.White,
                        value,
                    Text(
                    )
                        fontSize = 14.sp
                        color = Color.Gray,
                        "$key: ",
                    Text(
                ) {
                        .padding(vertical = 4.dp)
                        .fillMaxWidth()
                    modifier = Modifier
                Row(
            items.forEach { (key, value) ->

            Spacer(modifier = Modifier.height(12.dp))

            )
                color = Color.White
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                title,
            Text(
        Column(modifier = Modifier.padding(16.dp)) {
    ) {
        shape = RoundedCornerShape(12.dp)
        ),
            containerColor = Color(0xFF2A2A2A)
        colors = CardDefaults.cardColors(
        modifier = Modifier.fillMaxWidth(),
    Card(
fun ConfigCard(title: String, items: List<Pair<String, String>>) {
@Composable

}
    }
        }
            }
                }
                    )
                        color = Color.White
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        "$passed/$total Passed",
                    Text(
                    )
                        color = Color.White
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        "Summary",
                    Text(
                ) {
                    verticalAlignment = Alignment.CenterVertically
                    horizontalArrangement = Arrangement.SpaceBetween,
                        .padding(16.dp),
                        .fillMaxWidth()
                    modifier = Modifier
                Row(
            ) {
                shape = RoundedCornerShape(12.dp)
                ),
                    containerColor = if (passed == total) Color(0xFF2D5016) else Color(0xFF5C1A1A)
                colors = CardDefaults.cardColors(
                modifier = Modifier.fillMaxWidth(),
            Card(

            val total = testResults.size
            val passed = testResults.count { it.success }
            // Summary

            Spacer(modifier = Modifier.height(16.dp))

            }
                }
                    }
                        }
                            )
                                color = Color.Gray.copy(alpha = 0.3f)
                                modifier = Modifier.padding(vertical = 12.dp),
                            HorizontalDivider(
                        if (result != testResults.last()) {
                        TestResultItem(result)
                    testResults.forEach { result ->

                    Spacer(modifier = Modifier.height(16.dp))

                    )
                        color = Color.White
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        "Test Results",
                    Text(
                Column(modifier = Modifier.padding(16.dp)) {
            ) {
                shape = RoundedCornerShape(12.dp)
                ),
                    containerColor = Color(0xFF2A2A2A)
                colors = CardDefaults.cardColors(
                modifier = Modifier.fillMaxWidth(),
            Card(
        if (testResults.isNotEmpty()) {
        // Test Results

        Spacer(modifier = Modifier.height(24.dp))

        }
            }
                Text("Run All Tests", color = Color.Black, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
            } else {
                Text("Running Tests...", color = Color.Black, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(12.dp))
                )
                    color = Color.Black
                    modifier = Modifier.size(24.dp),
                CircularProgressIndicator(
            if (isRunningTests) {
        ) {
                .height(56.dp)
                .fillMaxWidth()
            modifier = Modifier
            shape = RoundedCornerShape(12.dp),
            ),
                containerColor = Color(0xFFD4AF37)
            colors = ButtonDefaults.buttonColors(
            enabled = !isRunningTests,
            },
                }
                    isRunningTests = false
                    testResults = runAllTests()
                coroutineScope.launch {
                testResults = emptyList()
                isRunningTests = true
            onClick = {
        Button(
        // Run Tests Button

        Spacer(modifier = Modifier.height(24.dp))

        )
            )
                else "NOT SET"
                    "${BuildConfig.SUPABASE_ANON_KEY.take(20)}..."
                "Key" to if (BuildConfig.SUPABASE_ANON_KEY.isNotEmpty())
                "URL" to BuildConfig.SUPABASE_URL,
            items = listOf(
            title = "Configuration",
        ConfigCard(
        // Configuration Display

        Spacer(modifier = Modifier.height(32.dp))

        )
            color = Color.Gray
            fontSize = 14.sp,
            "Verify your Supabase configuration",
        Text(

        Spacer(modifier = Modifier.height(8.dp))

        )
            color = Color.White
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            "Supabase Connection Test",
        Text(
        // Header
    ) {
        horizontalAlignment = Alignment.CenterHorizontally
            .verticalScroll(rememberScrollState()),
            .padding(24.dp)
            .background(Color(0xFF1E1E1E))
            .fillMaxSize()
        modifier = Modifier
    Column(

    val coroutineScope = rememberCoroutineScope()
    var isRunningTests by remember { mutableStateOf(false) }
    var testResults by remember { mutableStateOf<List<TestResult>>(emptyList()) }
fun TestingSupabaseScreen() {
@Composable

import io.ktor.client.statement.HttpResponse
import io.ktor.client.request.get
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.HttpClient
// ADD THESE for HTTP client:

import kotlinx.coroutines.launch
import com.example.coinidentifier.SupabaseAuthService
import com.example.coinidentifier.BuildConfig
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background


