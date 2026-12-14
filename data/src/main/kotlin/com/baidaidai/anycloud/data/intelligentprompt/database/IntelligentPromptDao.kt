package com.baidaidai.anycloud.data.intelligentprompt.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IntelligentPromptDao {

    // Create
    @Insert
    suspend fun insertIntelligentPrompt(
        intelligentPromptEntity: IntelligentPromptEntity
    )

    // Read
    @Query("SELECT * FROM IntelligentPromptEntity ORDER BY unixTimeStamp DESC")
    fun observeIntelligentPrompts(): Flow<List<IntelligentPromptEntity>>

}
