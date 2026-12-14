package com.baidaidai.anycloud.data.intelligentprompt.geteway

import android.content.Context
import com.baidaidai.anycloud.core.array.formatAsMultilineString
import com.baidaidai.anycloud.data.R
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.AssistantApiLocally
import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.baidaidai.anycloud.domain.intelligentlife.gateway.IntelligentPromptModelGateway
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.runCatching
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import androidx.core.net.toUri

@Singleton
class IntelligentPromptModelGatewayImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val assistantApiLocally: AssistantApiLocally
) : IntelligentPromptModelGateway {

    // 文件复制和校验可能耗时，放到 IO 线程执行，避免阻塞界面。
    override suspend fun importModel(
        modelUri: String
    ): Result<Unit, IntelligentLifeError> = withContext(Dispatchers.IO) {

        // 记录临时文件，导入成功或失败后都尝试清理。
        var stagedModelFile: File? = null
        val result = runCatching {

            // 临时文件与正式模型放在同一目录，校验通过之前不覆盖现有模型。
            val externalDirectory = requireNotNull(context.getExternalFilesDir(null)) {
                context.getString(R.string.intelligent_prompt_model_directory_unavailable)
            }
            val modelDirectory = File(externalDirectory, "models")
            check(modelDirectory.isDirectory || modelDirectory.mkdirs()) {
                context.getString(R.string.intelligent_prompt_model_directory_create_failed)
            }
            val temporaryFile = File.createTempFile(
                "intelligent-prompt-",
                ".litertlm",
                modelDirectory
            )
            stagedModelFile = temporaryFile

            // 文件选择器返回的地址由 Gateway 转为 Uri，再通过 ContentResolver 读取。
            val uri = modelUri.toUri()
            val inputStream = requireNotNull(context.contentResolver.openInputStream(uri)) {
                context.getString(R.string.intelligent_prompt_model_file_open_failed)
            }
            inputStream.use { input ->
                temporaryFile.outputStream().use { output ->
                    input.copyTo(out = output)
                }
            }

            // 这里只检查 LiteRT-LM 的文件头，不代表模型一定能够成功初始化或推理。
            val header = temporaryFile.inputStream().use { input ->
                input.readNBytes(8)
            }
            require(header.contentEquals("LITERTLM".toByteArray(Charsets.US_ASCII))) {
                context.getString(R.string.intelligent_prompt_model_file_invalid)
            }

            // 复制结束后检查协程是否已取消，避免取消后继续替换正式模型。
            currentCoroutineContext().ensureActive()
            val modelFile = File(modelDirectory, "Qwen.litertlm")

            // 与引擎初始化和推理共用同一把锁，先关闭旧引擎再原子替换模型。
            synchronized(assistantApiLocally) {
                assistantApiLocally.closeLlmEngine()
                Files.move(
                    temporaryFile.toPath(),
                    modelFile.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                )
            }

            Unit

        }

        // 替换成功后临时文件已移动；失败时删除残留文件，不触碰原模型。
        stagedModelFile?.delete()
        result.mapError { error ->

            IntelligentLifeError(
                errorMessage = context.getString(R.string.intelligent_prompt_model_import_failed),
                errorCause = error.stackTrace.formatAsMultilineString(),
                errorCompanion = error.message
                    ?: context.getString(R.string.intelligent_prompt_model_import_failed_description)
            )

        }

    }

}
