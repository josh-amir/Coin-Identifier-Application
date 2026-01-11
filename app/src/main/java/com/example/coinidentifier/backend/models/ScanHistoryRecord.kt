package com.example.coinidentifier.backend.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Matches the scan_history table structure in Supabase
 */
@Serializable
data class ScanHistoryRecord(
    val id: String? = null,

    @SerialName("user_id")
    val userId: String,

    @SerialName("coin_name")
    val coinName: String,

    @SerialName("reference_price")
    val referencePrice: String? = null,

    val country: String? = null,
    val year: String? = null,
    val denomination: String? = null,
    val confidence: Double? = null,

    @SerialName("image_url")
    val imageUrl: String? = null,

    @SerialName("local_path")
    val localPath: String? = null,

    @SerialName("denomination_symbol")
    val denominationSymbol: String? = "?",

    val period: String? = "Unknown",

    @SerialName("coin_type")
    val coinType: String? = "Unknown",

    val composition: String? = "Unknown",
    val weight: String? = "Unknown",
    val diameter: String? = "Unknown",
    val thickness: String? = "Unknown",
    val edge: String? = "Unknown",
    val shape: String? = "Round",

    @SerialName("obverse_lettering")
    val obverseLettering: String? = "Unknown",

    @SerialName("reverse_lettering")
    val reverseLettering: String? = "Unknown",

    @SerialName("krause_number")
    val krauseNumber: String? = "Unknown",

    @SerialName("obverse_image_res")
    val obverseImageRes: Int? = null,

    @SerialName("reverse_image_res")
    val reverseImageRes: Int? = null,

    @SerialName("size_image_res")
    val sizeImageRes: Int? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)

/**
 * Request body for inserting new scan history
 */
@Serializable
data class ScanHistoryInsert(
    @SerialName("user_id")
    val userId: String,

    @SerialName("coin_name")
    val coinName: String,

    @SerialName("reference_price")
    val referencePrice: String? = null,

    val country: String? = null,
    val year: String? = null,
    val denomination: String? = null,
    val confidence: Double? = null,

    @SerialName("image_url")
    val imageUrl: String? = null,

    @SerialName("local_path")
    val localPath: String? = null,

    @SerialName("denomination_symbol")
    val denominationSymbol: String? = "?",

    val period: String? = "Unknown",

    @SerialName("coin_type")
    val coinType: String? = "Unknown",

    val composition: String? = "Unknown",
    val weight: String? = "Unknown",
    val diameter: String? = "Unknown",
    val thickness: String? = "Unknown",
    val edge: String? = "Unknown",
    val shape: String? = "Round",

    @SerialName("obverse_lettering")
    val obverseLettering: String? = "Unknown",

    @SerialName("reverse_lettering")
    val reverseLettering: String? = "Unknown",

    @SerialName("krause_number")
    val krauseNumber: String? = "Unknown",

    @SerialName("obverse_image_res")
    val obverseImageRes: Int? = null,

    @SerialName("reverse_image_res")
    val reverseImageRes: Int? = null,

    @SerialName("size_image_res")
    val sizeImageRes: Int? = null
)