package com.baidaidai.anycloud.data.intelligentprompt.module

import com.baidaidai.anycloud.data.intelligentprompt.geteway.IntelligentPromptNotificationImpl
import com.baidaidai.anycloud.domain.intelligentlife.gateway.IntelligentPromptNotification
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProvideIntelligentPromptNotificationModule {

    @Binds
    @Singleton
    abstract fun ProvideIntelligentPromptNotification(
        implementation: IntelligentPromptNotificationImpl
    ): IntelligentPromptNotification

}
