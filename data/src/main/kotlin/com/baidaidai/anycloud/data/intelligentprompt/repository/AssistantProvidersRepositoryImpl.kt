package com.baidaidai.anycloud.data.intelligentprompt.repository

import com.baidaidai.anycloud.data.database.AnyCloudDataBase
import com.baidaidai.anycloud.data.intelligentprompt.database.AssistantProviderEntity
import com.baidaidai.anycloud.data.intelligentprompt.mapper.AssistantSettingMapper.toAssistantProviderConfig
import com.baidaidai.anycloud.data.intelligentprompt.mapper.AssistantSettingMapper.toAssistantProviderEntity
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProviderConfig
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class AssistantProvidersRepositoryImpl @Inject constructor(
    private val anyCloudDataBase: AnyCloudDataBase
) {

    private val assistantProviderDao = anyCloudDataBase.assistantProviderDao()

    // CURD
    // Create

    // Update
    suspend fun syncAssistantProviderConfig(
        assistantProviderConfig: AssistantProviderConfig
    ) {

        val existingAssistantProviderEntity = requireNotNull(
            value = assistantProviderDao.getAssistantProviderEntity(
                assistantProvider = assistantProviderConfig.assistantProvider.name
            )
        )
        val assistantProviderEntity = assistantProviderConfig.toAssistantProviderEntity(
            modelName = assistantProviderConfig.modelName ?: existingAssistantProviderEntity.modelName,
            endpoint = assistantProviderConfig.endpoint ?: existingAssistantProviderEntity.endpoint
        )

        assistantProviderDao.syncAssistantProviderEntity(
            assistantProviderEntity = assistantProviderEntity
        )

    }

    // Read
    fun observeAssistantProviderConfigs(
        assistantProvider: AssistantProvider
    ): Flow<List<AssistantProviderConfig>> {

        val assistantConfig = assistantProviderDao.observeAssistantProviderEntity(
            assistantProvider = assistantProvider.name
        )

        return assistantConfig.map { assistantProviderEntity ->
            listOfNotNull(assistantProviderEntity?.toAssistantProviderConfig())
        }

    }

    suspend fun getAssistantProviderConfig(
        assistantProvider: AssistantProvider
    ): AssistantProviderConfig? {

        val assistantProviderEntity = assistantProviderDao.getAssistantProviderEntity(
            assistantProvider = assistantProvider.name
        )
        val assistantProviderConfig = assistantProviderEntity?.toAssistantProviderConfig()

        return assistantProviderConfig

    }

    suspend fun getAssistantProviderEntity(
        assistantProvider: AssistantProvider
    ): AssistantProviderEntity? {

        return assistantProviderDao.getAssistantProviderEntity(
            assistantProvider = assistantProvider.name
        )

    }

    // Delete

}
