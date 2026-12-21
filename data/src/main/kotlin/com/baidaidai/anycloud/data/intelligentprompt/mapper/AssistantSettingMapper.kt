package com.baidaidai.anycloud.data.intelligentprompt.mapper

import com.baidaidai.anycloud.data.intelligentprompt.database.AssistantProviderEntity
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProviderConfig

object AssistantSettingMapper {

    internal fun AssistantProviderEntity.toAssistantProviderConfig(): AssistantProviderConfig {

        val assistantProvider = enumValueOf<AssistantProvider>(
            name = this.assistantProvider
        )
        val assistantProviderConfig = AssistantProviderConfig(
            assistantProvider = assistantProvider,
            apiKey = apiKey,
            endpoint = endpoint,
            modelName = modelName
        )


        return assistantProviderConfig

    }

    internal fun AssistantProviderConfig.toAssistantProviderEntity(
        modelName: String,
        endpoint: String?
    ): AssistantProviderEntity {

        val assistantProviderEntity = AssistantProviderEntity(
            assistantProvider = assistantProvider.name,
            apiKey = apiKey,
            modelName = modelName,
            endpoint = endpoint
        )

        return assistantProviderEntity

    }

}
