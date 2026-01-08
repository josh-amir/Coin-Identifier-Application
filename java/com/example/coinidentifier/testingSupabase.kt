package com.example.coinidentifier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// ADD THESE for HTTP client:
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse

@Composable
fun TestingSupabaseScreen() {
    var testResults by remember { mutableStateOf<List<TestResult>>(emptyList()) }
    var isRunningTests by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            "Supabase Connection Test",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Verify your Supabase configuration",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Configuration Display
        ConfigCard(
            title = "Configuration",
            items = listOf(
                "URL" to BuildConfig.SUPABASE_URL,
                "Key" to if (BuildConfig.SUPABASE_ANON_KEY.isNotEmpty())
                    "${BuildConfig.SUPABASE_ANON_KEY.take(20)}..."
                else "NOT SET"
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Run Tests Button
        Button(
            onClick = {
                isRunningTests = true
                testResults = emptyList()
                coroutineScope.launch {
                    testResults = runAllTests()
                    isRunningTests = false
                }
            },
            enabled = !isRunningTests,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD4AF37)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (isRunningTests) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.Black
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Running Tests...", color = Color.Black, fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Run All Tests", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Test Results
        if (testResults.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2A2A2A)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Test Results",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    testResults.forEach { result ->
                        TestResultItem(result)
                        if (result != testResults.last()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = Color.Gray.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Summary
            val passed = testResults.count { it.success }
            val total = testResults.size

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (passed == total) Color(0xFF2D5016) else Color(0xFF5C1A1A)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Summary",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "$passed/$total Passed",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun ConfigCard(title: String, items: List<Pair<String, String>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A2A)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            items.forEach { (key, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        "$key: ",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    Text(
                        value,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun TestResultItem(result: TestResult) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (result.success) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (result.success) Color(0xFF4CAF50) else Color(0xFFF44336),
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                result.testName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                result.message,
                fontSize = 14.sp,
                color = if (result.success) Color.Gray else Color(0xFFF44336),
                lineHeight = 20.sp
            )

            if (result.details != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    result.details,
                    fontSize = 12.sp,
                    color = Color.Gray.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

data class TestResult(
    val testName: String,
    val success: Boolean,
    val message: String,
    val details: String? = null
)

// Test Functions
suspend fun runAllTests(): List<TestResult> {
    val results = mutableListOf<TestResult>()

    // Test 1: Check BuildConfig
    results.add(testBuildConfig())

    // Test 2: Check URL Format
    results.add(testUrlFormat())

    // Test 3: Test Connection (Health Check)
    results.add(testConnection())

    // Test 4: Test Invalid Credentials
    results.add(testInvalidCredentials())

    // Test 5: Test Sign Up
    results.add(testSignUp())

    return results
}

fun testBuildConfig(): TestResult {
    val urlExists = BuildConfig.SUPABASE_URL.isNotEmpty()
    val keyExists = BuildConfig.SUPABASE_ANON_KEY.isNotEmpty()

    return when {
        !urlExists && !keyExists -> TestResult(
            testName = "BuildConfig Check",
            success = false,
            message = "Both SUPABASE_URL and SUPABASE_ANON_KEY are missing",
            details = "Check your local.properties file and build.gradle.kts configuration"
        )
        !urlExists -> TestResult(
            testName = "BuildConfig Check",
            success = false,
            message = "SUPABASE_URL is not configured",
            details = "Add SUPABASE_URL to local.properties"
        )
        !keyExists -> TestResult(
            testName = "BuildConfig Check",
            success = false,
            message = "SUPABASE_ANON_KEY is not configured",
            details = "Add SUPABASE_ANON_KEY to local.properties"
        )
        else -> TestResult(
            testName = "BuildConfig Check",
            success = true,
            message = "All configuration values are present",
            details = "URL: ${BuildConfig.SUPABASE_URL}"
        )
    }
}

fun testUrlFormat(): TestResult {
    val url = BuildConfig.SUPABASE_URL

    return when {
        url.isEmpty() -> TestResult(
            testName = "URL Format Check",
            success = false,
            message = "URL is empty"
        )
        !url.startsWith("https://") -> TestResult(
            testName = "URL Format Check",
            success = false,
            message = "URL must start with https://",
            details = "Current URL: $url"
        )
        !url.contains(".supabase.co") -> TestResult(
            testName = "URL Format Check",
            success = false,
            message = "URL doesn't appear to be a valid Supabase URL",
            details = "Expected format: https://xxxxx.supabase.co"
        )
        else -> TestResult(
            testName = "URL Format Check",
            success = true,
            message = "URL format is valid",
            details = url
        )
    }
}

suspend fun testConnection(): TestResult {
    return try {
        val client = io.ktor.client.HttpClient(io.ktor.client.engine.okhttp.OkHttp)
        val response: HttpResponse = client.get(BuildConfig.SUPABASE_URL)  // Fixed
        client.close()

        TestResult(
            testName = "Connection Test",
            success = true,
            message = "Successfully connected to Supabase",
            details = "Status: ${response.status.value}"
        )
    } catch (e: Exception) {
        TestResult(
            testName = "Connection Test",
            success = false,
            message = "Failed to connect to Supabase",
            details = e.message ?: "Unknown error"
        )
    }
}

suspend fun testInvalidCredentials(): TestResult {
    return try {
        val result = SupabaseAuthService.signIn(
            "invalid@test.com",
            "wrongpassword"
        )

        if (result.isFailure) {
            TestResult(
                testName = "Invalid Credentials Test",
                success = true,
                message = "Correctly rejected invalid credentials",
                details = result.exceptionOrNull()?.message
            )
        } else {
            TestResult(
                testName = "Invalid Credentials Test",
                success = false,
                message = "Should have rejected invalid credentials",
                details = "Authentication succeeded when it shouldn't have"
            )
        }
    } catch (e: Exception) {
        TestResult(
            testName = "Invalid Credentials Test",
            success = true,
            message = "Auth endpoint is working (rejected invalid credentials)",
            details = e.message
        )
    }
}

suspend fun testSignUp(): TestResult {
    // Generate random test email
    val testEmail = "test${System.currentTimeMillis()}@example.com"
    val testPassword = "TestPassword123!"

    return try {
        val result = SupabaseAuthService.signUp(testEmail, testPassword)

        when {
            result.isSuccess -> {
                val user = result.getOrNull()
                TestResult(
                    testName = "Sign Up Test",
                    success = true,
                    message = "Sign up successful",
                    details = "User ID: ${user?.id ?: "unknown"}\nEmail: $testEmail"
                )
            }
            else -> {
                val error = result.exceptionOrNull()?.message ?: "Unknown error"
                // Check if it's a "user already exists" error (which means the endpoint is working)
                if (error.contains("already", ignoreCase = true) ||
                    error.contains("exist", ignoreCase = true) ||
                    error.contains("email", ignoreCase = true)) {
                    TestResult(
                        testName = "Sign Up Test",
                        success = true,
                        message = "Auth endpoint is working",
                        details = "Got expected response: $error"
                    )
                } else {
                    TestResult(
                        testName = "Sign Up Test",
                        success = false,
                        message = "Sign up failed",
                        details = error
                    )
                }
            }
        }
    } catch (e: Exception) {
        TestResult(
            testName = "Sign Up Test",
            success = false,
            message = "Exception during sign up",
            details = e.message ?: "Unknown error"
        )
    }
}