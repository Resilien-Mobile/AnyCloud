package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.data.setting.repository.SettingRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import javax.inject.Inject

class SyncAssistantProviderUseCase @Inject constructor(
    private val settingRepositoryImpl: SettingRepositoryImpl
) {
    operator fun invoke(
        assistantProvider: AssistantProvider
    ) {

        settingRepositoryImpl.syncAssistantProvider(
            provider = assistantProvider
        )

    }
}
