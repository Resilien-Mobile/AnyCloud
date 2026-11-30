package com.baidaidai.anycloud.data.intelligentprompt.module

import com.baidaidai.anycloud.data.intelligentprompt.api.assistant.AssistantApiLocally
import com.baidaidai.anycloud.data.intelligentprompt.model.assistant.AssistantApi
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProvideAssistantApiModule {

    @Binds
    @Singleton
    abstract fun ProvideAssistantApi(
        implementation: AssistantApiLocally
    ): AssistantApi

}
