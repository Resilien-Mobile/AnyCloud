package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.data.intelligentprompt.repository.AssistantProvidersRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProviderConfig
import javax.inject.Inject

class SyncAssistantProviderConfigUseCase @Inject constructor(
    private val assistantProvidersRepositoryImpl: AssistantProvidersRepositoryImpl
) {

    suspend operator fun invoke(
        assistantProvider: AssistantProvider,
        apiKey: String,
        endpoint: String? = null,
        modelName: String? = null
    ) {

        val assistantProviderConfig = AssistantProviderConfig(
            assistantProvider = assistantProvider,
            apiKey = apiKey,
            endpoint = endpoint,
            modelName = modelName
        )
        assistantProvidersRepositoryImpl.syncAssistantProviderConfig(
            assistantProviderConfig = assistantProviderConfig
        )

    }
}
