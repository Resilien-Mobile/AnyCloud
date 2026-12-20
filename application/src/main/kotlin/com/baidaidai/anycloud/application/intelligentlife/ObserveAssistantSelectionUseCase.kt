package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.data.intelligentprompt.repository.AssistantProvidersRepositoryImpl
import com.baidaidai.anycloud.data.setting.repository.SettingRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProviderConfig
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest

class ObserveAssistantSelectionUseCase @Inject constructor(
    private val assistantProvidersRepositoryImpl: AssistantProvidersRepositoryImpl,
    private val settingRepositoryImpl: SettingRepositoryImpl
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<AssistantProviderConfig> {

        return settingRepositoryImpl
            .observeAssistantProvider()
            .mapLatest { assistantProvider ->
                requireNotNull(
                    value = assistantProvidersRepositoryImpl.getAssistantProviderConfig(
                        assistantProvider = assistantProvider
                    )
                )
            }

    }
}
