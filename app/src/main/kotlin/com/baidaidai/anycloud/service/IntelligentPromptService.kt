package com.baidaidai.anycloud.service

import android.annotation.SuppressLint
import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.IBinder
import android.util.Log
import android.view.Display
import android.widget.Toast
import com.baidaidai.anycloud.R
import com.baidaidai.anycloud.application.intelligentlife.SyncIntelligentPromptUseCase
import com.baidaidai.anycloud.ui.R as UiR
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.runCatching
import dagger.Lazy
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * 核心逻辑已审
 */
@AndroidEntryPoint
class IntelligentPromptService : Service() {

    @Inject
    lateinit var syncIntelligentPromptUseCase: Lazy<SyncIntelligentPromptUseCase>

    private val mainCoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val ioCoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recognitionMutex = Mutex()
    private val startedIdList = mutableListOf<Int>()
    private var lastStarted: Int = 0


    override fun onBind(
        intent: Intent?
    ): IBinder? = null

    @SuppressLint("MissingPermission")
    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        startForeground()
        lastStarted = startId

        val useCaptureScreen = intent?.getBooleanExtra(EXTRA_CAPTURE_SCREEN, false) == true
        val imagePath = intent?.getStringExtra(EXTRA_IMAGE_PATH)
        val useImagePath = imagePath != null

        if (abortInvalidStartRequest(useCaptureScreen,useImagePath,startId)) return START_NOT_STICKY

        startedIdList.add(startId)
        ioCoroutineScope.launch {
            try {
                runCatching {
                    when {
                        useCaptureScreen -> {
                            // 等待快捷设置面板和透明 Activity 收起后，再截取当前页面。
                            delay(
                                timeMillis = 600
                            )
                            val bitmap = captureScreen()
                            if (bitmap == null) {
                                mainCoroutineScope.launch {
                                    showProcessingError()
                                }
                            } else {
                                try {
                                    recognitionMutex.withLock {
                                        syncIntelligentPromptUseCase.get()(
                                            inputPicture = bitmap
                                        )
                                    }
                                } finally {
                                    bitmap.recycle()
                                }
                            }
                        }

                        useImagePath -> {
                            recognitionMutex.withLock {
                                val file = File(
                                    imagePath
                                )
                                try {
                                    val bitmap = if (file.exists() && file.length() > 0) {
                                        decodeImage(
                                            file = file
                                        )
                                    } else {
                                        null
                                    }
                                    if (bitmap == null) {
                                        mainCoroutineScope.launch {
                                            showProcessingError()
                                        }
                                    } else {
                                        syncIntelligentPromptUseCase.get()(
                                            inputPicture = bitmap
                                        )
                                    }
                                } finally {
                                    file.delete()
                                }
                            }
                        }

                        else -> {
                            mainCoroutineScope.launch {
                                showProcessingError()
                            }
                        }
                    }
                }.onErr { throwable ->
                    Log.e(
                        "IntelligentPromptService",
                        "Intelligent prompt processing failed",
                        throwable
                    )
                    mainCoroutineScope.launch {
                        showProcessingError()
                    }
                }
            } finally {
                mainCoroutineScope.launch {
                    startedIdList.remove(startId)
                    if (startedIdList.isEmpty()) {
                        stopSelfResult(lastStarted)
                    }
                }
            }
        }

        return START_NOT_STICKY

    }

    override fun onDestroy() {

        ioCoroutineScope.cancel()
        mainCoroutineScope.cancel()
        super.onDestroy()

    }

    override fun onTimeout(
        startId: Int,
        fgsType: Int
    ) {

        ioCoroutineScope.cancel()
        stopSelf()

    }

    /**
     * 显示处理失败的提示，调用方应在主线程调用。
     */
    private fun showProcessingError() {

        Toast
            .makeText(
                this@IntelligentPromptService,
                UiR.string.intelligent_prompt_processing_failed,
                Toast.LENGTH_LONG
            )
            .show()

    }

    /**
     * 拒绝既没有截图指令、也没有图片路径的启动请求，避免无效请求进入识别流程。
     * 如果没有其他任务正在处理，则停止此次启动的服务；否则保留服务供已有任务使用。
     *
     * @return 请求无效并已中止时返回 true，否则返回 false。
     */
    private fun abortInvalidStartRequest(
        useCaptureScreen: Boolean,
        useImagePath: Boolean,
        startId: Int
    ): Boolean {

        if (useCaptureScreen || useImagePath) return false

        if (startedIdList.isEmpty()) {
            stopSelfResult(
                startId
            )
        }
        return true

    }

    private fun decodeImage(
        file: File
    ): Bitmap? {

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(
            file.absolutePath,
            bounds
        )
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null
        }

        return BitmapFactory.decodeFile(
            file.absolutePath
        )

    }

    private suspend fun captureScreen(
    ): Bitmap? = withTimeoutOrNull(
        timeMillis = 5_000
    ) {

        suspendCancellableCoroutine { continuation ->
            val service = AnyCloudAccessibilityConnection.service
            if (service == null) {
                continuation.resume(
                    value = null
                )
                return@suspendCancellableCoroutine
            }

            val callback = object : AccessibilityService.TakeScreenshotCallback {
                override fun onSuccess(
                    screenshot: AccessibilityService.ScreenshotResult
                ) {

                    // 截图缓冲区需要及时关闭；识别管道使用独立的软件 Bitmap。
                    val buffer = screenshot.hardwareBuffer
                    val bitmap = kotlin.runCatching {
                        try {
                            val hardwareBitmap = Bitmap.wrapHardwareBuffer(
                                buffer,
                                screenshot.colorSpace
                            )
                            try {
                                hardwareBitmap?.copy(
                                    Bitmap.Config.ARGB_8888,
                                    false
                                )
                            } finally {
                                hardwareBitmap?.recycle()
                            }
                        } finally {
                            buffer.close()
                        }
                    }.getOrNull()

                    continuation.resume(
                        value = bitmap
                    ) { _, value, _ -> value?.recycle() }

                }

                override fun onFailure(
                    errorCode: Int
                ) {

                    continuation.resume(
                        value = null
                    )

                }
            }

            kotlin.runCatching {
                service.takeScreenshot(
                    Display.DEFAULT_DISPLAY,
                    Dispatchers.IO.asExecutor(),
                    callback
                )
            }.onFailure {
                continuation.resume(
                    value = null
                )
            }
        }

    }

    private fun startForeground() {

        val channelId = CHANNEL_ID
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            channelId,
            "智能识别",
            NotificationManager.IMPORTANCE_LOW
        )
        notificationManager.createNotificationChannel(
            channel
        )

        val notification: Notification =
            Notification
                .Builder(
                    this,
                    channelId
                )
                .setContentTitle(
                    "AnyCloud"
                )
                .setContentText(
                    "正在识别图片…"
                )
                .setSmallIcon(
                    R.drawable.material_symbols_pending_actions
                )
                .build()

        startForeground(
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
        )

    }

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"
        const val EXTRA_CAPTURE_SCREEN = "capture_screen"
        private const val CHANNEL_ID = "intelligent_prompt_service"
        private const val NOTIFICATION_ID = 6003
    }
}
