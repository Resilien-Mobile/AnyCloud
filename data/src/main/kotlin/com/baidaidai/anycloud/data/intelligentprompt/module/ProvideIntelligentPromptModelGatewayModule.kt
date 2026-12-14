package com.baidaidai.anycloud.data.intelligentprompt.module

import com.baidaidai.anycloud.data.intelligentprompt.geteway.IntelligentPromptModelGatewayImpl
import com.baidaidai.anycloud.domain.intelligentlife.gateway.IntelligentPromptModelGateway
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ProvideIntelligentPromptModelGatewayModule {

    @Binds
    abstract fun provideIntelligentPromptModelGateway(
        implementation: IntelligentPromptModelGatewayImpl
    ): IntelligentPromptModelGateway

}
