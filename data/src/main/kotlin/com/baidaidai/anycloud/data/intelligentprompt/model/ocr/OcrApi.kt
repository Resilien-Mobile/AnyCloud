package com.baidaidai.anycloud.data.intelligentprompt.model.ocr

import android.graphics.Bitmap

interface OcrApi {

    fun startOcrService()

    suspend fun resolveOcrContent(
        imageBitmap: Bitmap
    ): String

    fun stopOcrService()


}