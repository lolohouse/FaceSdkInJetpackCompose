package com.example.testfaceid.features.facescan

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.testfaceid.R
import com.example.testfaceid.extensions.toDimension
import com.example.testfaceid.extensions.toStringResource
import com.google.accompanist.permissions.ExperimentalPermissionsApi

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun FaceScanScreen(
    viewModel: FaceScanViewModel = viewModel()
) {
    val sdkState = viewModel.sdkState
    val selectedImageUri = viewModel.selectedImageUri
    val scanImage = viewModel.scanImage
    val compareImagesState = viewModel.compareImagesState

    LaunchedEffect(key1 = Unit) {
        viewModel.initialize()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GetImagesForCompare(selectedImageUri, scanImage)

        CheckSdkState(
            sdkState,
            compareImagesState,
            viewModel,
            selectedImageUri,
            scanImage
        )

        CheckStatusCompareImages(compareImagesState)
    }
}

@Composable
private fun CheckStatusCompareImages(compareImagesState: CompareImagesState) {
    when (compareImagesState) {
        is CompareImagesState.Loading -> {
            Spacer(modifier = Modifier.height(R.dimen.spacing_big.toDimension()))
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(R.dimen.spacing_medium.toDimension()))
            Text(R.string.face_scan_screen_loading_compare.toStringResource())
        }

        is CompareImagesState.ErrorNoImagesToCompare -> {
            Text(
                R.string.face_scan_screen_error_not_images.toStringResource(),
                color = Color.Red
            )
        }

        is CompareImagesState.ErrorCompareImages -> {
            Text(
                R.string.face_scan_screen_error_compare.toStringResource(),
                color = Color.Red
            )
        }

        CompareImagesState.None -> {}
        is CompareImagesState.Success -> {
            Spacer(Modifier.height(R.dimen.spacing_medium.toDimension()))
            Text(R.string.face_scan_screen_similary.toStringResource(compareImagesState.mach * 100))
        }
    }
}

@Composable
private fun CheckSdkState(
    sdkState: SdkInitState,
    compareImagesState: CompareImagesState,
    viewModel: FaceScanViewModel,
    selectedImageUri: Bitmap?,
    scanImage: Bitmap?
) {
    val context = LocalContext.current
    val singlePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> saveImage(uri, viewModel, context) }
    )


    when (sdkState) {
        is SdkInitState.Loading -> {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(R.dimen.spacing_medium.toDimension()))
            Text(R.string.face_scan_screen_loading_sdk.toStringResource())
        }

        is SdkInitState.Success -> {
            Button(
                enabled = compareImagesState != CompareImagesState.Loading,
                onClick = {
                    singlePhotoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                Text(R.string.face_scan_screen_get_galery_image.toStringResource())
            }

            Spacer(modifier = Modifier.height(R.dimen.spacing_big.toDimension()))
            Button(
                enabled = compareImagesState != CompareImagesState.Loading,
                onClick = {
                    viewModel.scanFace()
                }) {
                Text(R.string.face_scan_screen_scan.toStringResource())
            }

            Spacer(modifier = Modifier.height(R.dimen.spacing_big.toDimension()))
            Button(
                enabled = selectedImageUri != null && scanImage != null && compareImagesState != CompareImagesState.Loading,
                onClick = {
                    viewModel.compareImages()
                }) {
                Text(R.string.face_scan_screen_compare_images.toStringResource())
            }
        }

        is SdkInitState.ErrorInitialize -> {
            Text(
                R.string.face_scan_screen_error_initialize_sdk.toStringResource(),
                color = Color.Red
            )
            Spacer(modifier = Modifier.height(R.dimen.spacing_big.toDimension()))
            Button(onClick = {
                viewModel.initialize()
            }) {
                Text(R.string.face_scan_screen_retry.toStringResource())
            }
        }
    }
}

@Composable
private fun GetImagesForCompare(
    selectedImageUri: Bitmap?,
    scanImage: Bitmap?
) {
    Row {
        if (selectedImageUri != null) {
            AsyncImage(
                model = selectedImageUri,
                contentDescription = null,
                modifier = Modifier.width(R.dimen.width_image.toDimension()),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(Modifier.width(R.dimen.spacing_medium.toDimension()))
        if (scanImage != null) {
            AsyncImage(
                model = scanImage,
                contentDescription = null,
                modifier = Modifier.width(R.dimen.width_image.toDimension()),
                contentScale = ContentScale.Fit
            )
        }
    }
}

fun saveImage(uri: Uri?, viewModel: FaceScanViewModel, context: Context) {
    uri?.let {
        val bitmap = if (Build.VERSION.SDK_INT < 28) {
            context.contentResolver.openInputStream(it)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } else {
            val source = ImageDecoder.createSource(context.contentResolver, it)
            ImageDecoder.decodeBitmap(source)
        }

        bitmap?.let { it ->
            viewModel.onImageSelected(it)
        }
    }
}
