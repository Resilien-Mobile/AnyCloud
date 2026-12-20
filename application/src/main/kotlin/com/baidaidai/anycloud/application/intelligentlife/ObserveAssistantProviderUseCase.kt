package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.data.setting.repository.SettingRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAssistantProviderUseCase @Inject constructor(
    private val repository: SettingRepositoryImpl
) {
    operator fun invoke(): Flow<AssistantProvider> = repository.observeAssistantProvider()
}
