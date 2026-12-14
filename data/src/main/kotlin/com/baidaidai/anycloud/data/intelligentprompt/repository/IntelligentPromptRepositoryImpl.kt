package com.baidaidai.anycloud.data.intelligentprompt.repository

import com.baidaidai.anycloud.data.database.AnyCloudDataBase
import com.baidaidai.anycloud.data.intelligentprompt.mapper.IntelligentPromptEntityMapper.toIntelligentPromptRecord
import com.baidaidai.anycloud.data.intelligentprompt.mapper.IntelligentPromptEntityMapper.toIntelligentPromptEntity
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPromptRecord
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
        ) ?: return
        intelligentPromptDao.insertIntelligentPrompt(
            intelligentPromptEntity = intelligentPromptEntity
        )

    }

    // Update
    suspend fun updateIntelligentPrompt(
        record: IntelligentPromptRecord
    ) {

        val intelligentPromptEntity = record.prompt.toIntelligentPromptEntity(
            unixTimeStamp = record.id
        ) ?: return
        intelligentPromptDao.updateIntelligentPrompt(
            intelligentPromptEntity = intelligentPromptEntity
        )

    }

    // Read
    fun observeIntelligentPrompts(): Flow<List<IntelligentPromptRecord>> {

        val intelligentPromptEntities = intelligentPromptDao.observeIntelligentPrompts()
        val intelligentPrompts = intelligentPromptEntities.map { entities ->
            entities.map { entity ->
                entity.toIntelligentPromptRecord()
            }
        }

        return intelligentPrompts

    }

    // Delete
    suspend fun deleteIntelligentPrompt(
        id: Long
    ) {

        intelligentPromptDao.deleteIntelligentPrompt(
            unixTimeStamp = id
        )

    }

}
