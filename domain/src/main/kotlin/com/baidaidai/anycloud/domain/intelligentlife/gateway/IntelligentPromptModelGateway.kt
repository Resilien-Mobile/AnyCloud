package com.baidaidai.anycloud.domain.intelligentlife.gateway

import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.github.michaelbull.result.Result

interface IntelligentPromptModelGateway {

    suspend fun importModel(
        modelUri: String
    ): Result<Unit, IntelligentLifeError>

}
