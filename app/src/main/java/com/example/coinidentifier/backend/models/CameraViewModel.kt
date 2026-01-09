package com.example.coinidentifier.backend.models

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coinidentifier.data.SupabaseService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "CameraViewModel"
    private val supabaseService = SupabaseService(application)

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    /**
     * Upload image to Supabase
     * This runs in viewModelScope, so it won't be cancelled when the composable leaves
     */
    fun uploadImage(localImagePath: String, userId: String) {
        viewModelScope.launch {
            try {
                _uploadState.value = UploadState.Loading
                Log.d(TAG, "Starting upload for: $localImagePath")

                // Upload to Supabase - this coroutine survives navigation
                val publicUrl = supabaseService.uploadImage(localImagePath, userId)

                _uploadState.value = UploadState.Success(publicUrl)
                Log.d(TAG, "✅ Upload successful: $publicUrl")

            } catch (e: Exception) {
                Log.e(TAG, "❌ Upload failed: ${e.message}", e)
                _uploadState.value = UploadState.Error(e.message ?: "Unknown error")
            }
        }
    }

    /**
     * Reset upload state (call this when navigating away or starting a new upload)
     */
    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }
}