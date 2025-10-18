package com.example.testfaceid.features.facescan

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.testfaceid.services.FaceScanService

import kotlinx.coroutines.launch

sealed interface SdkInitState {
    object Loading : SdkInitState
    object Success : SdkInitState
    object ErrorInitialize : SdkInitState
}

sealed interface CompareImagesState {
    object None : CompareImagesState
    object Loading : CompareImagesState
    object ErrorNoImagesToCompare: CompareImagesState
    object ErrorCompareImages: CompareImagesState
    data class Success(val mach: Double) : CompareImagesState
}

class FaceScanViewModel(application: Application) : AndroidViewModel(application) {
    private val faceScanService = FaceScanService(application.applicationContext)

    var sdkState: SdkInitState by mutableStateOf(SdkInitState.Loading)
        private set

    var selectedImageUri by mutableStateOf<Bitmap?>(null)
        private set

    var scanImage by mutableStateOf<Bitmap?>(null)
        private set

    var compareImagesState: CompareImagesState by mutableStateOf(CompareImagesState.None)
        private set

    fun initialize() {
        if (sdkState is SdkInitState.Success) return

        sdkState = SdkInitState.Loading

         viewModelScope.launch {
             val result = faceScanService.initialize()
             sdkState = if (result) {
                 SdkInitState.Success
             } else {
                 SdkInitState.ErrorInitialize
             }
         }
    }

    fun  scanFace() {
        viewModelScope.launch {
            scanImage = faceScanService.scanFace()
        }
    }

    fun compareImages(){
        compareImagesState = CompareImagesState.Loading

        if(scanImage == null || selectedImageUri == null) {
            compareImagesState = CompareImagesState.ErrorNoImagesToCompare
        }

        viewModelScope.launch {
            val result = faceScanService.compareImages(scanImage!!, selectedImageUri!!)
            compareImagesState =  if( result == null) {
                CompareImagesState.ErrorCompareImages
            } else {
                CompareImagesState.Success( result)
            }
        }
    }

    fun onImageSelected(uri: Bitmap?) {
        selectedImageUri = uri
    }

    override fun onCleared() {
        super.onCleared()
        faceScanService.deinitialize()
    }
}
