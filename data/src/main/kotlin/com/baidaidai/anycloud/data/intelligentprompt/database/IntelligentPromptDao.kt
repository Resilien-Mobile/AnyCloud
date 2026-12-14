package com.baidaidai.anycloud.data.intelligentprompt.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface IntelligentPromptDao {

    // Create
    @Insert
    suspend fun insertIntelligentPrompt(
        intelligentPromptEntity: IntelligentPromptEntity
    )

    // Update
    @Update
    suspend fun updateIntelligentPrompt(
        intelligentPromptEntity: IntelligentPromptEntity
    )

    // Read
    @Query("SELECT * FROM IntelligentPromptEntity ORDER BY unixTimeStamp DESC")
    fun observeIntelligentPrompts(): Flow<List<IntelligentPromptEntity>>

    // Delete
    @Query("DELETE FROM IntelligentPromptEntity WHERE unixTimeStamp = :unixTimeStamp")
    suspend fun deleteIntelligentPrompt(
        unixTimeStamp: Long
    )

}
