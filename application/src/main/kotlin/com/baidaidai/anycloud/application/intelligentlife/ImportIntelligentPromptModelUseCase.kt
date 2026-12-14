package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.baidaidai.anycloud.domain.intelligentlife.gateway.IntelligentPromptModelGateway
import com.github.michaelbull.result.Result
import javax.inject.Inject

class ImportIntelligentPromptModelUseCase @Inject constructor(
    private val intelligentPromptModelGateway: IntelligentPromptModelGateway
) {

    suspend operator fun invoke(
        modelUri: String
    ): Result<Unit, IntelligentLifeError> {

        return intelligentPromptModelGateway.importModel(
            modelUri = modelUri
        )

    }

}
