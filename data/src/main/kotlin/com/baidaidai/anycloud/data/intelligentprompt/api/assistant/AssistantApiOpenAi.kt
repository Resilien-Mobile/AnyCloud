package com.baidaidai.anycloud.data.intelligentprompt.api.assistant

import com.baidaidai.anycloud.core.array.formatAsMultilineString
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.openai.OpenAiResponsesApi
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.openai.dto.OpenAiResponseDto
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.openai.dto.OpenAiResponseRequestDto
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.openai.dto.OpenAiTextConfigDto
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.api.openai.dto.OpenAiTextFormatDto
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

/** OpenAI 远端推理适配器，负责配置读取、请求协调和结果转换。 */
@Singleton
class AssistantApiOpenAi @Inject constructor(
    private val openAiResponsesApi: OpenAiResponsesApi,
    private val assistantProvidersRepositoryImpl: AssistantProvidersRepositoryImpl
) : AssistantApi {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    // 没必要流式推理，因为处理结果过于简单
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
                assistantProvider = AssistantProvider.OPEN_AI
            )
            val apiKey = assistantProviderEntity?.apiKey?.trim().orEmpty()
            val model = assistantProviderEntity?.modelName?.trim().orEmpty()

            if (apiKey.isEmpty() || model.isBlank()) {
                return@runSuspendCatching Err(
                    error = IntelligentLifeError(
                        errorMessage = "OpenAI configuration missing",
                        errorCause = "",
                        errorCompanion = "Provide an API key and model before requesting inference."
                    )
                )
            }

            val response = withTimeoutOrNull(
                timeMillis = 60_000L
            ) {
                openAiResponsesApi.fetchResponse(
                    apiKey = apiKey,
                    request = buildRequest(
                        prompt = prompt,
                        model = model
                    )
                )
            } ?: return@runSuspendCatching Err(
                error = IntelligentLifeError(
                    errorMessage = "OpenAI inference timed out",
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
                    errorMessage = "OpenAI inference failed",
                    errorCause = throwable.stackTrace.formatAsMultilineString(),
                    errorCompanion = when (throwable) {
                        is ResponseException -> "OpenAI returned HTTP ${throwable.response.status.value}. Check the configuration or try again."
                        else -> "The inference service could not complete the request."
                    }
                )
            )

        }

    }

    private fun buildRequest(
        prompt: String,
        model: String
    ): OpenAiResponseRequestDto {

        val schema = createSceneResponseSchema()

        return OpenAiResponseRequestDto(
            model = model,
            instructions = IntelligentPrompts.SCENE_CLASSIFICATION_INSTRUCTION,
            input = prompt,
            store = false,
            text = OpenAiTextConfigDto(
                format = OpenAiTextFormatDto(
                    type = "json_schema",
                    name = "semantic_scene",
                    strict = true,
                    schema = schema
                )
            )
        )

    }

    private fun parseResponse(
        response: OpenAiResponseDto
    ): Result<SemanticScene, IntelligentLifeError> {

        if (response.status != "completed") {
            return Err(
                error = IntelligentLifeError(
                    errorMessage = "OpenAI inference incomplete",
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
                    errorMessage = "OpenAI inference refused",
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
