package com.example.coinidentifier

// Android Core
import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast

// Compose Activity & Result APIs
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

// AndroidX Core
import androidx.core.content.ContextCompat

// Compose Foundation
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

// Compose Animation
import androidx.compose.animation.*
import androidx.compose.animation.core.*

// Compose Material3
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*

// Compose Runtime
import androidx.compose.runtime.*

// Compose UI
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Project Resources
import com.example.coinidentifier.R

// Coroutines
import kotlinx.coroutines.delay

// File I/O
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset

// ============================================
// UPDATED: Added imageResources property
// ============================================

data class CoinResult(
    val denomination: String,           // "1 peso", "5 peso", etc.
    val denominationSymbol: String,     // "₱1", "₱5", etc.
    val country: String,                // "Philippines"
    val yearsOfMinting: String,         // "2017-2019"
    val period: String,                 // "Republic of the Philippines (1995 - 2023)"
    val coinType: String,               // "Circulation coins"
    val composition: String,            // "Nickel plated Steel"
    val weight: String,                 // "0.21 oz"
    val diameter: String,               // "0.91 in"
    val thickness: String,              // "0.08 in"
    val edge: String,                   // "Reeded and smooth section"
    val shape: String,                  // "Round"
    val obverseLettering: String,       // "1 PESO JOSE RIZAL REPUBLIKA NG PILIPINAS"
    val reverseLettering: String,       // "BANGKO SENTRAL NG PILIPINAS WALING WALING"
    val krauseNumber: String,           // "KM# 300"
    val isNGC: Boolean = true,          // Is it NGC series?
    val confidence: Float = 0.95f,      // 0.0 to 1.0
    val referencePrice: String = "$0.67-$1.06",
    // NEW: Add drawable resource IDs
    val obverseImageRes: Int? = null,   // R.drawable.1p_obverse
    val reverseImageRes: Int? = null,   // R.drawable.1p_reverse
    val sizeImageRes: Int? = null       // R.drawable.size_1p
)

enum class ResultType {
    SUCCESS,        // Coin identified
    NOT_NGC,        // Coin is not NGC series
    NOT_RECOGNIZED  // Cannot identify coin
}

// ============================================
// UPDATED MOCK DATA with drawable resources
// ============================================

object MockCoinResults {

    fun getOnePeso() = CoinResult(
        denomination = "1 peso",
        denominationSymbol = "₱1",
        country = "Philippines",
        yearsOfMinting = "2017-2019",
        period = "Republic of the Philippines (1995 - 2023)",
        coinType = "Circulation coins",
        composition = "Nickel plated Steel",
        weight = "0.21 oz",
        diameter = "0.91 in",
        thickness = "0.08 in",
        edge = "Reeded and smooth section",
        shape = "Round",
        obverseLettering = "1 PESO JOSE RIZAL REPUBLIKA NG PILIPINAS",
        reverseLettering = "BANGKO SENTRAL NG PILIPINAS WALING WALING",
        krauseNumber = "KM# 300",
        isNGC = true,
        confidence = 0.97f,
        referencePrice = "$0.67-$1.06",
        obverseImageRes = R.drawable.obverse_1p,
        reverseImageRes = R.drawable.reverse_1p,
        sizeImageRes = R.drawable.size_1p
    )

    fun getFivePeso() = CoinResult(
        denomination = "5 peso",
        denominationSymbol = "₱5",
        country = "Philippines",
        yearsOfMinting = "2018-2023",
        period = "Republic of the Philippines (1995 - 2023)",
        coinType = "Circulation coins",
        composition = "Copper-Nickel-Zinc",
        weight = "0.22 oz",
        diameter = "0.95 in",
        thickness = "0.09 in",
        edge = "Continuous reeding",
        shape = "Round",
        obverseLettering = "5 PISO EMILIO AGUINALDO REPUBLIKA NG PILIPINAS",
        reverseLettering = "BANGKO SENTRAL NG PILIPINAS MALAYAN PIT VIPER",
        krauseNumber = "KM# 301",
        isNGC = true,
        confidence = 0.94f,
        referencePrice = "$1.20-$2.10",
        obverseImageRes = R.drawable.obverse_5p,
        reverseImageRes = R.drawable.reverse_5p,
        sizeImageRes = R.drawable.size_5p
    )

    fun getTenPeso() = CoinResult(
        denomination = "10 peso",
        denominationSymbol = "₱10",
        country = "Philippines",
        yearsOfMinting = "2018-2023",
        period = "Republic of the Philippines (1995 - 2023)",
        coinType = "Circulation coins",
        composition = "Copper-Nickel Alloy",
        weight = "0.26 oz",
        diameter = "1.02 in",
        thickness = "0.09 in",
        edge = "Intermittent reeding",
        shape = "Round",
        obverseLettering = "10 PISO APOLINARIO MABINI REPUBLIKA NG PILIPINAS",
        reverseLettering = "BANGKO SENTRAL NG PILIPINAS",
        krauseNumber = "KM# 302",
        isNGC = true,
        confidence = 0.96f,
        referencePrice = "$2.40-$4.20",
        obverseImageRes = R.drawable.obverse_10p,
        reverseImageRes = R.drawable.reverse_10p,
        sizeImageRes = R.drawable.size_10p
    )

    fun getTwentyPeso() = CoinResult(
        denomination = "20 peso",
        denominationSymbol = "₱20",
        country = "Philippines",
        yearsOfMinting = "2019-2023",
        period = "Republic of the Philippines (1995 - 2023)",
        coinType = "Circulation coins",
        composition = "Nickel-Brass",
        weight = "0.29 oz",
        diameter = "1.06 in",
        thickness = "0.10 in",
        edge = "Segmented reeding",
        shape = "Round",
        obverseLettering = "20 PISO MANUEL L. QUEZON REPUBLIKA NG PILIPINAS",
        reverseLettering = "BANGKO SENTRAL NG PILIPINAS",
        krauseNumber = "KM# 303",
        isNGC = true,
        confidence = 0.98f,
        referencePrice = "$4.80-$8.40",
        obverseImageRes = R.drawable.obverse_20p,
        reverseImageRes = R.drawable.reverse_20p,
        sizeImageRes = R.drawable.size_20p
    )

    fun getNotNGC() = CoinResult(
        denomination = "Unknown",
        denominationSymbol = "?",
        country = "Philippines",
        yearsOfMinting = "Unknown",
        period = "Pre-NGC Series",
        coinType = "Unknown",
        composition = "Unknown",
        weight = "Unknown",
        diameter = "Unknown",
        thickness = "Unknown",
        edge = "Unknown",
        shape = "Round",
        obverseLettering = "Cannot read lettering",
        reverseLettering = "Cannot read lettering",
        krauseNumber = "Unknown",
        isNGC = false,
        confidence = 0.45f
    )
}

// ============================================
// SCREENSHOT UTILITY FUNCTION
// ============================================

fun saveScreenshotToGallery(
    context: Context,
    view: android.view.View,
    coinName: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    try {
        // Create bitmap from view
        val bitmap = Bitmap.createBitmap(
            view.width,
            view.height,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        // Generate filename
        val timestamp = System.currentTimeMillis()
        val fileName = "Sinsilyo_${coinName.replace(" ", "_")}_$timestamp.jpg"

        val outputStream: OutputStream?

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // For Android 10 and above - use MediaStore
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Sinsilyo")
            }

            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            )

            outputStream = uri?.let { context.contentResolver.openOutputStream(it) }
        } else {
            // For Android 9 and below - use traditional file storage
            val imagesDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES
            ).toString() + "/Sinsilyo"

            val dir = File(imagesDir)
            if (!dir.exists()) {
                dir.mkdirs()
            }

            val image = File(dir, fileName)
            outputStream = FileOutputStream(image)
        }

        outputStream?.use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)
            onSuccess()
        } ?: run {
            onError("Failed to create output stream")
        }

        bitmap.recycle()

    } catch (e: Exception) {
        onError(e.message ?: "Unknown error")
    }
}

// ============================================
// UPDATED: MAIN RESULT SCREEN WITH DOWNLOAD
// ============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinResultScreen(
    coinResult: CoinResult,
    resultType: ResultType = ResultType.SUCCESS,
    capturedImagePath: String? = null,
    showLowConfidenceWarning: Boolean = false,
    onScanAgain: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val view = LocalView.current
    var isVisible by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    // Storage permission launcher for Android 9 and below
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                Toast.makeText(context, "Permission granted! Try saving again.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Storage permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    )

    // Function to handle save
    fun handleSaveResult() {
        // Check if we need storage permission (Android 9 and below)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                return
            }
        }

        // Start saving
        isSaving = true

        // Add small delay to show saving state
        view.postDelayed({
            val coinName = "${coinResult.denomination}_${coinResult.country}_${coinResult.yearsOfMinting}"

            saveScreenshotToGallery(
                context = context,
                view = view,
                coinName = coinName,
                onSuccess = {
                    isSaving = false
                    Toast.makeText(
                        context,
                        "Result saved to gallery!",
                        Toast.LENGTH_LONG
                    ).show()
                },
                onError = { error ->
                    isSaving = false
                    Toast.makeText(
                        context,
                        "Failed to save: $error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }, 100)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(cs.background)
        ) {
            TopBar(
                denomination = if (resultType == ResultType.SUCCESS) coinResult.denominationSymbol else "Result",
                confidence = if (resultType == ResultType.SUCCESS) coinResult.confidence else 0f,
                onBack = onBack
            )

            when (resultType) {
                ResultType.SUCCESS -> {
                    SuccessResultContent(
                        coinResult = coinResult,
                        capturedImagePath = capturedImagePath,
                        isVisible = isVisible
                    )
                }
                ResultType.NOT_NGC -> {
                    NotNGCContent(onScanAgain = onScanAgain)
                }
                ResultType.NOT_RECOGNIZED -> {
                    NotRecognizedContent(
                        onScanAgain = onScanAgain,
                        onTryDifferentAngle = onScanAgain
                    )
                }
            }
        }

        // Bottom buttons (only for SUCCESS)
        if (resultType == ResultType.SUCCESS) {
            BottomActionButtons(
                onScanAgain = onScanAgain,
                onSaveResult = ::handleSaveResult
            )
        }

        // Low confidence warning overlay
        if (showLowConfidenceWarning && resultType == ResultType.SUCCESS) {
            LowConfidenceBanner()
        }

        // Saving overlay
        if (isSaving) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.size(60.dp),
                        strokeWidth = 6.dp
                    )
                    Text(
                        "Saving result...",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


@Composable
private fun BoxScope.LowConfidenceBanner() {
    Box(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(16.dp)
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .background(Color(0xFFFF6B35), RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Text(
            "Low confidence: The coin may not be identified correctly.",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// TOP BAR (No changes)
@Composable
private fun TopBar(
    denomination: String,
    confidence: Float,
    onBack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = cs.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .background(cs.surfaceVariant, CircleShape)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = cs.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    "Best matches",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
            }

            if (confidence > 0) {
                Surface(
                    color = when {
                        confidence >= 0.90f -> Color(0xFF4CAF50)
                        confidence >= 0.70f -> Color(0xFFFFCA28)
                        else -> Color(0xFFFF6B35)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "${(confidence * 100).toInt()}% Match",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// SUCCESS RESULT CONTENT (No changes)
@Composable
private fun SuccessResultContent(
    coinResult: CoinResult,
    capturedImagePath: String?,
    isVisible: Boolean
) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn() + slideInVertically()
        ) {
            HeroSection(
                coinResult = coinResult,
                capturedImagePath = capturedImagePath
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn() + slideInVertically(),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "${coinResult.denomination}, ${coinResult.country}, ${coinResult.yearsOfMinting}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onBackground
                )

                ReferencePrice(coinResult.referencePrice)
                CompositionSection(coinResult.composition)
                SizeSection(
                    weight = coinResult.weight,
                    diameter = coinResult.diameter,
                    thickness = coinResult.thickness,
                    sizeImageRes = coinResult.sizeImageRes // PASS THE IMAGE
                )
                LetteringSection(coinResult.obverseLettering, coinResult.reverseLettering)
                AdditionalDetails(coinResult)
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

// ============================================
// UPDATED: HERO SECTION with real images
// ============================================

@Composable
private fun HeroSection(
    coinResult: CoinResult,
    capturedImagePath: String?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF5F5F5),
                            Color(0xFFE0E0E0)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // UPDATED: Obverse with real image
                CoinImagePlaceholder(
                    label = "Obverse",
                    imageRes = coinResult.obverseImageRes
                )

                // UPDATED: Reverse with real image
                CoinImagePlaceholder(
                    label = "Reverse",
                    imageRes = coinResult.reverseImageRes
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-20).dp)
        ) {
            CapturedPhotoCircle(
                denomination = coinResult.denominationSymbol,
                imagePath = capturedImagePath
            )
        }
    }
}

// ============================================
// UPDATED: Coin image with real drawable support
// ============================================

@Composable
private fun CoinImagePlaceholder(
    label: String,
    imageRes: Int? = null // ADD THIS PARAMETER
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .shadow(4.dp, CircleShape)
                .background(Color.White, CircleShape)
                .border(2.dp, Color(0xFFE0E0E0), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (imageRes != null) {
                // LOAD REAL IMAGE
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = label,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                // FALLBACK: Icon placeholder
                Icon(
                    Icons.Filled.MonetizationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(60.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            label,
            fontSize = 12.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CapturedPhotoCircle(
    denomination: String,
    imagePath: String?
) {
    Box(
        modifier = Modifier
            .size(140.dp)
            .shadow(8.dp, CircleShape)
            .background(Color.White, CircleShape)
            .border(4.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (imagePath != null && File(imagePath).exists()) {
            // Show the actual captured image
            Image(
                painter = rememberAsyncImagePainter(File(imagePath)),
                contentDescription = "Captured coin",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            // Optional: Add overlay with denomination text
            /*Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f), CircleShape)
            )

            Text(
                denomination,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = MaterialTheme.typography.displaySmall.copy(
                    shadow = Shadow(
                        color = Color.Black,
                        offset = Offset(2f, 2f),
                        blurRadius = 4f
                    )
                )
            )*/
        } else {
            // Fallback when no image
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Image,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

// ============================================
// INFORMATION SECTIONS
// ============================================

@Composable
private fun ReferencePrice(price: String) {
    InfoCard(
        icon = Icons.Filled.Money,
        title = "Reference price",
        iconColor = Color(0xFFFFCA28)
    ) {
        Text(
            price,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFCA28)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "The actual value of the coin may differ depending on its condition, luster, rarity, and other factors. This is a rough estimation.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun CompositionSection(composition: String) {
    InfoCard(
        icon = Icons.Filled.Layers,
        title = "Composition",
        iconColor = Color(0xFF8D6E63)
    ) {
        Text(
            composition,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ============================================
// UPDATED: SIZE SECTION with real diagram image
// ============================================

@Composable
private fun SizeSection(
    weight: String,
    diameter: String,
    thickness: String,
    sizeImageRes: Int? = null
) {
    InfoCard(
        icon = Icons.Filled.Straighten,
        title = "Size",
        iconColor = Color(0xFF9C27B0)
    ) {
        // Just the image, no text details
        if (sizeImageRes != null) {
            Image(
                painter = painterResource(id = sizeImageRes),
                contentDescription = "Coin size diagram",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp), // Adjust height as needed for landscape
                contentScale = ContentScale.Fit
            )
        } else {
            // FALLBACK: Simple placeholder if no image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Size diagram not available",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun LetteringSection(obverse: String, reverse: String) {
    InfoCard(
        icon = Icons.Filled.TextFields,
        title = "Lettering",
        iconColor = Color(0xFF2196F3)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text(
                    "Obverse:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    obverse,
                    fontSize = 14.sp,
                    color = Color(0xFFFFCA28),
                    lineHeight = 20.sp
                )
            }

            Column {
                Text(
                    "Reverse:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    reverse,
                    fontSize = 14.sp,
                    color = Color(0xFFFFCA28),
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun AdditionalDetails(coinResult: CoinResult) {
    InfoCard(
        icon = Icons.Filled.Info,
        title = "Additional Details",
        iconColor = Color(0xFF757575)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailRow("Krause number:", coinResult.krauseNumber)
            DetailRow("Country:", coinResult.country)
            DetailRow("Denomination:", coinResult.denomination)
            DetailRow("Years of minting:", coinResult.yearsOfMinting)
            DetailRow("Period:", coinResult.period)
            DetailRow("Coin type:", coinResult.coinType)
            DetailRow("Edge:", coinResult.edge)
            DetailRow("Shape:", coinResult.shape)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    iconColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

// ============================================
// UPDATED: BOTTOM ACTION BUTTONS WITH DOWNLOAD
// ============================================

@Composable
private fun BoxScope.BottomActionButtons(
    onScanAgain: () -> Unit,
    onSaveResult: () -> Unit // Changed from onAddToCollection
) {
    Surface(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        val cs = MaterialTheme.colorScheme

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Scan Again FAB
            FloatingActionButton(
                onClick = onScanAgain,
                containerColor = cs.primary,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    Icons.Filled.CameraAlt,
                    contentDescription = "Scan again",
                    tint = Color.White
                )
            }

            // Download/Save Result Button
            Button(
                onClick = onSaveResult,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50), // Green color for download
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    Icons.Filled.Download,
                    contentDescription = "Download result",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Download Result",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// NOT NGC CONTENT (No changes)
@Composable
private fun NotNGCContent(onScanAgain: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.Info,
            contentDescription = null,
            tint = Color(0xFFFFCA28),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Not NGC Series",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "This coin is not from the New Generation Currency series (2017-present). We currently don't have data for older coin series.",
            fontSize = 16.sp,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onScanAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF6B35)
            )
        ) {
            Icon(Icons.Filled.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Try Another Coin", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ============================================
// NOT RECOGNIZED CONTENT
// ============================================

@Composable
private fun NotRecognizedContent(
    onScanAgain: () -> Unit,
    onTryDifferentAngle: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.QuestionMark,
            contentDescription = null,
            tint = Color(0xFFFF6B35),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Coin Not Recognized",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "We couldn't identify this coin. This might be due to:",
            fontSize = 16.sp,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            TipBullet("• Poor lighting or image quality")
            TipBullet("• Coin is worn or damaged")
            TipBullet("• Not a Philippine peso coin")
            TipBullet("• Camera angle is not optimal")
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onScanAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF6B35)
            )
        ) {
            Icon(Icons.Filled.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Try Again", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onTryDifferentAngle,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(Icons.Filled.FlipCameraAndroid, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("View Scan Tips", fontSize = 16.sp)
        }
    }
}

@Composable
private fun TipBullet(text: String) {
    Text(
        text,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}