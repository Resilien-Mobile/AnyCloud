package com.baidaidai.anycloud

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.IBinder
import com.baidaidai.anycloud.application.intelligentlife.SyncIntelligentPromptUseCase
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class IntelligentPromptService : Service() {

    @Inject
    lateinit var syncIntelligentPromptUseCase: SyncIntelligentPromptUseCase

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("MissingPermission")
    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        startForeground()

        val imagePath = intent?.getStringExtra(EXTRA_IMAGE_PATH)

        if (imagePath == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        coroutineScope.launch {
            try {
                val file = File(imagePath)
                if (file.exists() && file.length() > 0) {
                    val bitmap = decodeImage(file)
                    if (bitmap != null) {
                        syncIntelligentPromptUseCase(inputPicture = bitmap)
                    }
                    file.delete()
                }
            } finally {
                stopSelf()
            }
        }

        return START_NOT_STICKY

    }

    override fun onDestroy() {

        coroutineScope.cancel()
        super.onDestroy()

    }

    private fun decodeImage(
        file: File
    ): Bitmap? {

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null
        }

        return BitmapFactory.decodeFile(file.absolutePath)

    }

    private fun startForeground() {

        val channelId = CHANNEL_ID
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            channelId,
            "智能识别",
            NotificationManager.IMPORTANCE_LOW
        )
        notificationManager.createNotificationChannel(channel)

        val notification: Notification =
            Notification
                .Builder(
                    this,
                    channelId
                )
                .setContentTitle("AnyCloud")
                .setContentText("正在识别图片…")
                .setSmallIcon(R.drawable.material_symbols_pending_actions)
                .build()

        startForeground(
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
        )

    }

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"
        private const val CHANNEL_ID = "intelligent_prompt_service"
        private const val NOTIFICATION_ID = 6003
    }
}
