package com.baidaidai.anycloud

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.baidaidai.anycloud.service.IntelligentPromptService
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

/**
 * 分享面板入口：接收 SEND/VIEW 的图片 Uri，在临时读权限有效期内把图片内容
 * 落盘为 app 自己的 cache 文件，交给 [com.baidaidai.anycloud.service.IntelligentPromptService]（前台服务）后台处理，
 * 然后立即 finish；透明无 UI，不进最近任务，几乎无感知。
 *
 * 真正耗时（OCR + LLM 推理 + 通知）全部在前台服务里完成（保证 GPU 可用），
 * 不占用 Activity 前台界面。
 *
 * 为何要落盘：ACTION_SEND/VIEW 授予的 content:// 临时读权限只绑定在接收 Intent 的
 * Activity 上（不延续到同进程的 Service，前台服务 openInputStream 仍会 SecurityException），
 * 而 Bitmap 又无法通过 Intent 传给 Service（binder 1MB 限制）。因此必须在 Activity 里、
 * 权限有效期内把字节读出来存成自己的文件，Service 读自己文件 decode，彻底摆脱 content:// 权限。
 */
@AndroidEntryPoint
class IntelligentPromptActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val imageUri = resolveImageUri(getIntent())
        val cachedFile = imageUri?.let { cacheImage(it) }

        if (cachedFile != null) {
            startService(cachedFile)
        }

        finish()
    }

    /** 在临时读权限有效期内，把 Uri 的内容拷贝到 app 自己的 cache 文件。 */
    private fun cacheImage(uri: Uri): File? {
        return try {
            val cacheDir = File(cacheDir, "shared_image")
            cacheDir.mkdirs()
            val target = File(cacheDir, "share_${System.currentTimeMillis()}.jpg")

            contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            if (target.length() > 0) target else null
        } catch (_: Exception) {
            null
        }
    }

    private fun startService(cachedFile: File) {
        val intent = Intent(
            this,
            IntelligentPromptService::class.java
        )
            .putExtra(
                IntelligentPromptService.EXTRA_IMAGE_PATH,
                cachedFile.absolutePath
            )

        startForegroundService(intent)
    }

    private fun resolveImageUri(intent: Intent?): Uri? =
        when (intent?.action) {
            Intent.ACTION_SEND -> {
                intent.getParcelableExtra(
                    Intent.EXTRA_STREAM,
                    Uri::class.java,
                )
            }
            Intent.ACTION_VIEW -> {
                intent.data
            }
            else -> null
        }

}
