package com.baidaidai.anycloud.data.intelligentprompt.repository

import com.baidaidai.anycloud.data.database.AnyCloudDataBase
import com.baidaidai.anycloud.data.intelligentprompt.mapper.IntelligentPromptEntityMapper.toIntelligentPrompt
import com.baidaidai.anycloud.data.intelligentprompt.mapper.IntelligentPromptEntityMapper.toIntelligentPromptEntity
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class IntelligentPromptRepositoryImpl @Inject constructor(
    private val anyCloudDataBase: AnyCloudDataBase
) {

    private val intelligentPromptDao = anyCloudDataBase.intelligentPromptDao()

    // Create
    suspend fun addIntelligentPrompt(
        intelligentPrompt: IntelligentPrompt
    ) {

        val unixTimeStamp = System.currentTimeMillis()
        val intelligentPromptEntity = intelligentPrompt.toIntelligentPromptEntity(
            unixTimeStamp = unixTimeStamp
        )
        intelligentPromptDao.insertIntelligentPrompt(
            intelligentPromptEntity = intelligentPromptEntity
        )

    }

    // Read
    fun observeIntelligentPrompts(): Flow<List<IntelligentPrompt>> {

        val intelligentPromptEntities = intelligentPromptDao.observeIntelligentPrompts()
        val intelligentPrompts = intelligentPromptEntities.map { entities ->
            entities.map { entity ->
                entity.toIntelligentPrompt()
            }
        }

        return intelligentPrompts

    }

}
