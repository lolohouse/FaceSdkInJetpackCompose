package com.example.testfaceid.services

import android.content.Context
import android.graphics.Bitmap
import com.regula.facesdk.FaceSDK
import com.regula.facesdk.configuration.FaceCaptureConfiguration
import com.regula.facesdk.enums.ImageType
import com.regula.facesdk.model.MatchFacesImage
import com.regula.facesdk.model.results.matchfaces.MatchFacesSimilarityThresholdSplit
import com.regula.facesdk.request.MatchFacesRequest
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class FaceScanService(private val appContext: Context) {

    private var hasInitialized = false

    val configuration: FaceCaptureConfiguration = FaceCaptureConfiguration.Builder()
        .setCameraId(0)
        .setCameraSwitchEnabled(true)
        .build()

    suspend fun initialize(): Boolean {
        if (hasInitialized) return true

        return suspendCoroutine { continuation ->
            FaceSDK.Instance().initialize(appContext) { status, exception ->
                println("FaceSDK initialized with result: $status and exception: $exception")
                if (status) {
                    hasInitialized = true
                    continuation.resume(true)
                } else {
                    continuation.resume(false)
                }
            }
        }
    }

    fun deinitialize(){
        FaceSDK.Instance().deinitialize()
    }

    suspend fun scanFace(): Bitmap? {
        if (!hasInitialized) return null

        return suspendCoroutine { continuation ->
            FaceSDK.Instance().presentFaceCaptureActivity(appContext, configuration) { response ->
                println("FaceSDK response: $response")

                continuation.resume(response?.image?.bitmap)
            }
        }
    }

    suspend fun compareImages(imageOne: Bitmap, imageTwo: Bitmap): Double? {
        if (!hasInitialized) return null

        val request = MatchFacesRequest(
            listOf(
                MatchFacesImage(imageOne, ImageType.PRINTED),
                MatchFacesImage(imageTwo, ImageType.PRINTED),
            )
        )

        return suspendCoroutine { continuation ->

            FaceSDK.Instance().matchFaces(appContext, request) { response ->
                println("FaceSDK response: $response")

                val split = MatchFacesSimilarityThresholdSplit(response.results, 0.75)

                val similarity = if (split.matchedFaces.isNotEmpty()) {
                    split.matchedFaces[0].similarity
                } else if (split.unmatchedFaces.isNotEmpty()) {
                    split.unmatchedFaces[0].similarity
                } else {
                    0.0
                }

                if (response.exception != null) {
                    continuation.resume(null)
                } else {
                    continuation.resume(similarity)
                }
            }
        }
    }
}
