package com.baidaidai.anycloud.data.intelligentprompt.api.assistant

import com.baidaidai.anycloud.core.array.formatAsMultilineString
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.deepseek.DeepSeekResponseApi
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.deepseek.dto.DeepSeekReasoningDto
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.deepseek.dto.DeepSeekResponseDto
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.deepseek.dto.DeepSeekResponseRequestDto
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.deepseek.dto.DeepSeekTextConfigDto
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.deepseek.dto.DeepSeekTextFormatDto
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.dto.SceneResponseDto
import com.baidaidai.anycloud.data.intelligentprompt.model.assistant.AssistantApi
import com.baidaidai.anycloud.data.intelligentprompt.model.assistant.IntelligentPrompts
import com.baidaidai.anycloud.data.intelligentprompt.repository.AssistantProvidersRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import com.baidaidai.anycloud.domain.intelligentlife.model.SemanticScene
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.coroutines.runSuspendCatching
import com.github.michaelbull.result.getOrElse
import io.ktor.client.plugins.ResponseException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json

/** DeepSeek 远端推理适配器，负责配置读取、请求协调和结果转换。 */
@Singleton
class AssistantApiDeepSeek @Inject constructor(
    private val deepSeekResponseApi: DeepSeekResponseApi,
    private val assistantProvidersRepositoryImpl: AssistantProvidersRepositoryImpl
) : AssistantApi {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    override suspend fun resolveScene(
        prompt: String
    ): Result<SemanticScene, IntelligentLifeError> {

        if (prompt.isBlank()) {
            return Err(
                error = IntelligentLifeError(
                    errorMessage = "Prompt required",
                    errorCause = "",
                    errorCompanion = "Enter some text before requesting a scene classification."
                )
            )
        }

        return runSuspendCatching {

            val assistantProviderEntity = assistantProvidersRepositoryImpl.getAssistantProviderEntity(
                assistantProvider = AssistantProvider.DEEP_SEEK
            )
            val apiKey = assistantProviderEntity?.apiKey?.trim().orEmpty()
            val model = assistantProviderEntity?.modelName?.trim().orEmpty()

            if (apiKey.isEmpty() || model.isBlank()) {
                return@runSuspendCatching Err(
                    error = IntelligentLifeError(
                        errorMessage = "DeepSeek configuration missing",
                        errorCause = "",
                        errorCompanion = "Provide an API key and model before requesting inference."
                    )
                )
            }

            val response = withTimeoutOrNull(
                timeMillis = 60_000L
            ) {
                val schema = createSceneResponseSchema()
                deepSeekResponseApi.fetchResponse(
                    apiKey = apiKey,
                    request = DeepSeekResponseRequestDto(
                        model = model,
                        instructions = IntelligentPrompts.SCENE_CLASSIFICATION_INSTRUCTION,
                        input = prompt,
                        text = DeepSeekTextConfigDto(
                            format = DeepSeekTextFormatDto(
                                type = "json_schema",
                                name = "semantic_scene",
                                schema = schema
                            )
                        ),
                        reasoning = DeepSeekReasoningDto(
                            effort = "none"
                        ),
                        maxOutputTokens = 1024,
                        stream = false
                    )
                )
            } ?: return@runSuspendCatching Err(
                error = IntelligentLifeError(
                    errorMessage = "DeepSeek inference timed out",
                    errorCause = "",
                    errorCompanion = "The inference service did not respond in time."
                )
            )

            parseResponse(
                response = response
            )

        }.getOrElse { throwable ->

            Err(
                error = IntelligentLifeError(
                    errorMessage = "DeepSeek inference failed",
                    errorCause = throwable.stackTrace.formatAsMultilineString(),
                    errorCompanion = when (throwable) {
                        is ResponseException -> "DeepSeek returned HTTP ${throwable.response.status.value}. Check the configuration or try again."
                        else -> "The inference service could not complete the request."
                    }
                )
            )

        }

    }

    private fun parseResponse(
        response: DeepSeekResponseDto
    ): Result<SemanticScene, IntelligentLifeError> {

        if (response.incompleteDetails?.reason == "content_filter") {
            return Err(
                error = IntelligentLifeError(
                    errorMessage = "DeepSeek inference refused",
                    errorCause = "",
                    errorCompanion = "The inference service declined the request."
                )
            )
        }
        if (response.status != "completed") {
            return Err(
                error = IntelligentLifeError(
                    errorMessage = "DeepSeek inference incomplete",
                    errorCause = "",
                    errorCompanion = "The inference service did not complete the response."
                )
            )
        }

        val content = response.output.orEmpty().flatMap { item ->
            item.content.orEmpty()
        }
        if (content.any { it.type == "refusal" }) {
            return Err(
                error = IntelligentLifeError(
                    errorMessage = "DeepSeek inference refused",
                    errorCause = "",
                    errorCompanion = "The inference service declined the request."
                )
            )
        }
        val text = content.firstOrNull {
            it.type == "output_text"
        }?.text
        val sceneName = text?.let { textContent ->
            kotlin.runCatching {
                json.decodeFromString<SceneResponseDto>(
                    string = textContent
                ).scene
            }.getOrNull()
        }
        val scene = SemanticScene.entries.firstOrNull {
            it.name == sceneName?.trim()?.uppercase()
        } ?: SemanticScene.BROWSER

        return Ok(
            value = scene
        )

    }

}
