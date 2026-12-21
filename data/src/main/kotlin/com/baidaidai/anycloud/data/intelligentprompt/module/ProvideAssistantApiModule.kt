package com.baidaidai.anycloud.data.intelligentprompt.module

import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.AssistantApiDeepSeek
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.AssistantApiCustomOpenAi
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.AssistantApiLocally
import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.AssistantApiOpenAi
import com.baidaidai.anycloud.data.intelligentprompt.model.assistant.AssistantApi
import com.baidaidai.anycloud.data.setting.repository.SettingRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import com.baidaidai.anycloud.domain.intelligentlife.model.SemanticScene
import com.github.michaelbull.result.Result
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProvideAssistantApiModule {

    @Provides
    @Singleton
    fun provideAssistantApi(
        settings: SettingRepositoryImpl,
        locally: Provider<AssistantApiLocally>,
        openAi: Provider<AssistantApiOpenAi>,
        deepSeek: Provider<AssistantApiDeepSeek>,
        customOpenAi: Provider<AssistantApiCustomOpenAi>
    ): AssistantApi = object : AssistantApi {

        override suspend fun resolveScene(
            prompt: String
        ): Result<SemanticScene, IntelligentLifeError> {

            // 每次识别读取当前配置，使单例注入后仍可切换提供商。
            return when (settings.getAssistantProvider()) {
                AssistantProvider.LOCALLY -> locally.get()
                AssistantProvider.OPEN_AI -> openAi.get()
                AssistantProvider.DEEP_SEEK -> deepSeek.get()
                AssistantProvider.CUSTOM -> customOpenAi.get()
            }.resolveScene(
                prompt = prompt
            )
        }
    }

}
