package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.data.intelligentprompt.repository.IntelligentPromptRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveIntelligentPromptsUseCase @Inject constructor(
    private val intelligentPromptRepositoryImpl: IntelligentPromptRepositoryImpl
) {

    operator fun invoke(): Flow<List<IntelligentPrompt>> {

        return intelligentPromptRepositoryImpl.observeIntelligentPrompts()

    }

}
