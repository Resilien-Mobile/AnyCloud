package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.data.intelligentprompt.repository.IntelligentPromptRepositoryImpl
import javax.inject.Inject

class DeleteIntelligentPromptUseCase @Inject constructor(
    private val intelligentPromptRepositoryImpl: IntelligentPromptRepositoryImpl
) {

    suspend operator fun invoke(
        id: Long
    ) {

        intelligentPromptRepositoryImpl.deleteIntelligentPrompt(
            id = id
        )

    }

}
