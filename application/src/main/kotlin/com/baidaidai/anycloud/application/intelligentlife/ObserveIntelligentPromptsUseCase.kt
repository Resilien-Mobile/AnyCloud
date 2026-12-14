package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.data.intelligentprompt.repository.IntelligentPromptRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPromptRecord
import com.baidaidai.anycloud.domain.intelligentlife.model.IllegalPrompt
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveIntelligentPromptsUseCase @Inject constructor(
    private val intelligentPromptRepositoryImpl: IntelligentPromptRepositoryImpl
) {

    operator fun invoke(): Flow<List<IntelligentPromptRecord>> {

        val intelligentPromptRecords = intelligentPromptRepositoryImpl.observeIntelligentPrompts()
        val recognizedRecords = intelligentPromptRecords.map { records ->
            records.filter { record -> record.prompt != IllegalPrompt }
        }

        return recognizedRecords

    }

}
