package com.baidaidai.anycloud.application.intelligentlife

import android.Manifest
import android.graphics.Bitmap
import androidx.annotation.RequiresPermission
import com.baidaidai.anycloud.application.dailycount.SyncTotalPlanCountUseCase
import com.baidaidai.anycloud.data.intelligentprompt.geteway.IntelligentPromptGatewayImpl
import com.baidaidai.anycloud.data.intelligentprompt.repository.IntelligentPromptRepositoryImpl
import com.baidaidai.anycloud.domain.intelligentlife.gateway.IntelligentPromptNotification
import com.baidaidai.anycloud.domain.intelligentlife.model.IllegalPrompt
import com.github.michaelbull.result.getOrElse
import javax.inject.Inject


class SyncIntelligentPromptUseCase @Inject constructor(
    private val intelligentPromptGatewayImpl: IntelligentPromptGatewayImpl,
    private val intelligentPromptNotification: IntelligentPromptNotification,
    private val intelligentPromptRepositoryImpl: IntelligentPromptRepositoryImpl,
    private val syncTotalPlanCountUseCase: SyncTotalPlanCountUseCase,
) {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    suspend operator fun invoke(
        inputPicture: Bitmap
    ) {

        val intelligentPrompt = intelligentPromptGatewayImpl
            .resolveIntelligentPrompt(
                inputPicture = inputPicture
            )
            .getOrElse { return }

        if (intelligentPrompt != IllegalPrompt) {
            intelligentPromptRepositoryImpl.addIntelligentPrompt(
                intelligentPrompt = intelligentPrompt
            )
            syncTotalPlanCountUseCase()
        }

        intelligentPromptNotification.syncIntelligentPrompt(
            intelligentPrompt = intelligentPrompt
        )

    }

}
