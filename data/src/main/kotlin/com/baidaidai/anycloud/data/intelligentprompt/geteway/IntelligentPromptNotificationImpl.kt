package com.baidaidai.anycloud.data.intelligentprompt.geteway

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.baidaidai.anycloud.data.R
import com.baidaidai.anycloud.domain.intelligentlife.gateway.IntelligentPromptNotification
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkBrand
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IllegalPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MeetingPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MoviePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelNumber
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.PlanePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.TrainPrompt
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Intelligent Prompt 域专属的通知 Gateway：只服务本域，语义单一，不再像
 * notification 域那样用「通用 pushContent」模糊语义。
 *
 * 职责：
 * - [syncIntelligentPrompt]：接收 [IntelligentPrompt]，按 sealed 子类选择展示文本与图标，发通知；
 * - [cancelIntelligentPrompt]：撤下本域通知。
 *
 * channel id = "0"（见 strings），notification id 本域占 1..100，当前固定起点为 1，
 * 后续 repository 组织多通知时再分配具体 id。
 */
@Singleton
class IntelligentPromptNotificationImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : IntelligentPromptNotification {

    private val notificationManager = NotificationManagerCompat.from(context)

    /**
     * 识别结果 → 通知。根据 sealed 契约穷尽分派，每个子类只展示自己的语义字段，
     * 文本与图标都在本 Gateway 内决定，不泄漏到上层。
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun syncIntelligentPrompt(
        intelligentPrompt: IntelligentPrompt,
        notificationID: Int,
    ) {

        ensureChannel()

        val notification = NotificationCompat
            .Builder(
                context,
                context.getString(R.string.intelligent_prompt_notification_channel_id)
            )
            .setSmallIcon(
                resolveDrawable(intelligentPrompt)
            )
            .setContentTitle(
                resolveTitle(intelligentPrompt)
            )
            .setContentText(
                resolveContent(intelligentPrompt)
            )
            .setShortCriticalText(
                resolveShortCriticalText(intelligentPrompt)
            )
            .setStyle(
                NotificationCompat
                    .BigTextStyle()
                    .bigText(
                        resolveContent(intelligentPrompt)
                    )
            )

            // Promotion for LiveUpdate
            .setRequestPromotedOngoing(true)
            .setOngoing(true)
            .setAutoCancel(true)
            .setPriority(
                NotificationCompat.PRIORITY_MAX
            )
            .build()

        notificationManager
            .notify(
                notificationID,
                notification
            )

    }

    /** 撤下本域通知（id 不定时统一清默认起点）。 */
    override fun cancelIntelligentPrompt(
        notificationID: Int,
    ) {
        notificationManager.cancel(notificationID)
    }

    /** 首次使用时保证 channel 存在（幂等）。 */
    internal fun ensureChannel() {

        val channelId = context.getString(R.string.intelligent_prompt_notification_channel_id)
        val channelName = context.getString(R.string.intelligent_prompt_notification_channel_name)
        val channel = NotificationChannel(
            channelId,
            channelName,
            NotificationManager.IMPORTANCE_DEFAULT
        )
        channel.description = "智能识别内容和意图"

        val systemManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        systemManager.createNotificationChannel(channel)

    }

    /**
     * 标题：取最具体的主体名（品牌/影院/品类），拿不到才退大类名。
     * - Movie：电影院，否则 "电影"；
     * - Parcel：品牌 ?: 驿站，否则 "快递"；
     * - Drink：品牌 ?: 品类（[DrinkBrand.displayLabel] 已含此兜底）。
     */
    internal fun resolveTitle(
        intelligentPrompt: IntelligentPrompt
    ): String = when (intelligentPrompt) {
        is IllegalPrompt -> "AnyCloud"
        is MoviePrompt -> intelligentPrompt.cinemaName ?: "电影"
        is TrainPrompt -> "火车"
        is PlanePrompt -> "航班"
        is MeetingPrompt -> "会议"
        is DrinkPrompt -> intelligentPrompt.brand.displayLabel
        is ParcelPrompt -> intelligentPrompt.brand ?: intelligentPrompt.stage ?: "快递"
    }

    /**
     * 正文：只保留必要字段（座位/时间/码/口味），不重复 title 里的主体名。
     * - Movie：座位号 + 时间；
     * - Parcel：取件码（或单号）；
     * - Drink：取餐码 + 口味。
     * 其余类型（Train/Plane/Meeting）暂维持旧的全字段拼接，待后续一起校准。
     */
    internal fun resolveContent(
        intelligentPrompt: IntelligentPrompt
    ): String = when (intelligentPrompt) {
        is IllegalPrompt -> {
            "未识别到明确的生活事项"
        }
        is MoviePrompt -> {
            listOfNotNull(
                intelligentPrompt.seats?.joinToString(","),
                intelligentPrompt.showTime?.let { "${it}开场" }
            ).joinToString(" · ")
        }
        is TrainPrompt -> {
            listOfNotNull(
                intelligentPrompt.trainNumber?.let { "车次 $it" },
                intelligentPrompt.seatAndTime
            ).joinToString(" · ")
        }
        is PlanePrompt -> {
            listOfNotNull(
                intelligentPrompt.airline,
                intelligentPrompt.flightNumber?.let { "航班号 $it" },
                intelligentPrompt.seatAndTime
            ).joinToString(" · ")
        }
        is MeetingPrompt -> {
            listOfNotNull(
                intelligentPrompt.meetingName,
                intelligentPrompt.meetingCode,
                intelligentPrompt.agendaAndTime
            ).joinToString(" · ")
        }
        is DrinkPrompt -> {
            listOfNotNull(
                intelligentPrompt.pickupCode?.let { "取餐码 $it" },
                intelligentPrompt.content
            ).joinToString(" · ")
        }
        is ParcelPrompt -> {
            intelligentPrompt.number?.let { number ->
                when (number) {
                    is ParcelNumber.PickupCode -> "取件码 ${number.raw}"
                    is ParcelNumber.TrackingNo -> "单号 ${number.raw}"
                }
            } ?: ""
        }
    }

    /**
     * 状态胶囊（status chip）的短关键文本：
     * - Drink -> 取餐码值；
     * - Parcel -> 取件码值（单号不显示）；
     * - Movie -> 开场时间；
     * 其余类型返回 null（不设）。
     */
    internal fun resolveShortCriticalText(
        intelligentPrompt: IntelligentPrompt
    ): String? = when (intelligentPrompt) {
        is DrinkPrompt -> intelligentPrompt.pickupCode
        is ParcelPrompt -> (intelligentPrompt.number as? ParcelNumber.PickupCode)?.raw
        is MoviePrompt -> intelligentPrompt.showTime
        else -> null
    }

    /**
     * 图标：按类型选择小图标。当前统一用占位图标（cloud），
     * 后续为每个语义补专属 Material Symbols 图标。
     */
    internal fun resolveDrawable(
        intelligentPrompt: IntelligentPrompt
    ): Int = when (intelligentPrompt) {
        is IllegalPrompt -> R.drawable.material_symbols_cloud
        is MoviePrompt -> R.drawable.material_symbols_ticket
        is TrainPrompt -> R.drawable.material_symbols_cloud
        is PlanePrompt -> R.drawable.material_symbols_cloud
        is MeetingPrompt -> R.drawable.material_symbols_cloud
        is DrinkPrompt -> R.drawable.material_symbols_fastfood
        is ParcelPrompt -> R.drawable.material_symbols_box
    }

}
