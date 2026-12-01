package com.baidaidai.anycloud.domain.intelligentlife.gateway

import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt


interface IntelligentPromptNotification {

    /** 识别结果 → 通知。 */
    fun syncIntelligentPrompt(
        intelligentPrompt: IntelligentPrompt,
        notificationID: Int = DEFAULT_NOTIFICATION_ID,
    )

    /** 撤下本域通知。 */
    fun cancelIntelligentPrompt(
        notificationID: Int = DEFAULT_NOTIFICATION_ID,
    )

    companion object {
        /** 本域 notification id 起点（1..100）。 */
        const val DEFAULT_NOTIFICATION_ID: Int = 1
    }
}
