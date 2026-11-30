package com.baidaidai.anycloud.application.intelligentlife

import android.Manifest
import android.graphics.Bitmap
import androidx.annotation.RequiresPermission
import com.baidaidai.anycloud.data.intelligentprompt.geteway.IntelligentPromptGatewayImpl
import com.baidaidai.anycloud.data.notification.liveupdate.gateway.LiveUpdateNotificationGatewayImpl
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IllegalPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MeetingPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MoviePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelNumber
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.PlanePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.TrainPrompt
import com.baidaidai.anycloud.domain.notification.model.LiveUpdateProgressConfig
import com.github.michaelbull.result.getOrElse
import javax.inject.Inject

class SyncIntelligentPromptUseCase @Inject constructor(
    private val intelligentPromptGatewayImpl: IntelligentPromptGatewayImpl,
    private val liveUpdateNotificationGatewayImpl: LiveUpdateNotificationGatewayImpl,
) {

    /**
     * 智能生活识别主流程：截图 → OCR → 语义筛选 → 场景处理器编排 → Live Update 通知。
     * 全程假设一切正常；解析失败时按乐观假设静默跳过，不抛出、不返回错误，返回 Unit。
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    suspend operator fun invoke(
        inputPicture: Bitmap
    ) {

        // 乐观假设：解析结果一定拿得到
        val intelligentPrompt = intelligentPromptGatewayImpl
            .resolveIntelligentPrompt(
                inputPicture = inputPicture
            )
            .getOrElse { return }

        liveUpdateNotificationGatewayImpl.pushOneBasicLiveActivity(
            notificationTitle = "AnyCloud",
            notificationContent = buildNotificationContent(intelligentPrompt),
            notificationID = INTELLIGENT_LIFE_NOTIFICATION_ID,
            progressConfig = buildSingleTaskProgressConfig()
        )

    }

    /** 按 sealed 契约穷尽分派，每个类型只格式化自己的字段，杜绝字符串错位。 */
    private fun buildNotificationContent(
        intelligentPrompt: IntelligentPrompt
    ): String = when (intelligentPrompt) {
        is IllegalPrompt -> "未识别到明确的生活事项"
        is MoviePrompt -> "电影: ${listOfNotNull(
            intelligentPrompt.cinemaName,
            intelligentPrompt.seats?.joinToString(","),
            intelligentPrompt.showTime?.let { "${it}开场" }
        ).joinToString(" · ")}"
        is TrainPrompt -> "火车: ${listOfNotNull(
            intelligentPrompt.trainNumber?.let { "车次 $it" },
            intelligentPrompt.seatAndTime
        ).joinToString(" · ")}"
        is PlanePrompt -> "航班: ${listOfNotNull(
            intelligentPrompt.airline,
            intelligentPrompt.flightNumber?.let { "航班号 $it" },
            intelligentPrompt.seatAndTime
        ).joinToString(" · ")}"
        is MeetingPrompt -> "会议: ${listOfNotNull(
            intelligentPrompt.meetingName,
            intelligentPrompt.meetingCode,
            intelligentPrompt.agendaAndTime
        ).joinToString(" · ")}"
        is DrinkPrompt -> "饮品: ${listOfNotNull(
            intelligentPrompt.brand.displayLabel,
            intelligentPrompt.pickupCode?.let { "取餐码 $it" },
            intelligentPrompt.content
        ).joinToString(" · ")}"
        is ParcelPrompt -> "快递: ${listOfNotNull(
            intelligentPrompt.brand,
            intelligentPrompt.stage,
            intelligentPrompt.number?.let { number ->
                when (number) {
                    is ParcelNumber.PickupCode -> "取件码 ${number.raw}"
                    is ParcelNumber.TrackingNo -> "单号 ${number.raw}"
                }
            }
        ).joinToString(" · ")}"
    }

    private fun buildSingleTaskProgressConfig(): LiveUpdateProgressConfig =
        LiveUpdateProgressConfig(
            progressGapList = listOf(100),
            progressPointList = listOf(100),
            progressCursor = 0
        )

    private companion object {
        const val INTELLIGENT_LIFE_NOTIFICATION_ID = 6002
    }

}
