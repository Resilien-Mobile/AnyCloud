package com.baidaidai.anycloud.application.intelligentlife

import com.baidaidai.anycloud.data.setting.repository.SettingRepositoryImpl
import javax.inject.Inject

class GetIntelligentPromptSetupCompletedUseCase @Inject constructor(
    private val settingRepositoryImpl: SettingRepositoryImpl
) {

    operator fun invoke(): Boolean = settingRepositoryImpl.getIntelligentPromptSetupCompleted()

}
