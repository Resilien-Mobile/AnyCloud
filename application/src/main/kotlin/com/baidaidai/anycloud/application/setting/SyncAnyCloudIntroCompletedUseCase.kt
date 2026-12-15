package com.baidaidai.anycloud.application.setting

import com.baidaidai.anycloud.data.setting.repository.SettingRepositoryImpl
import javax.inject.Inject

class SyncAnyCloudIntroCompletedUseCase @Inject constructor(
    private val settingRepositoryImpl: SettingRepositoryImpl
) {

    operator fun invoke(
        isCompleted: Boolean
    ) {

        settingRepositoryImpl.syncAnyCloudIntroCompleted(
            isCompleted = isCompleted
        )

    }

}
