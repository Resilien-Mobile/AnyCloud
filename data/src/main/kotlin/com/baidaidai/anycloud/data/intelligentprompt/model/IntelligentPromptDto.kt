package com.baidaidai.anycloud.data.intelligentprompt.model

import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantJudgeStatus
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkCategory
import com.baidaidai.anycloud.domain.intelligentlife.model.KnownDrinkBrand
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelNumber

/**
 * 智能生活识别契约 DTO：sealed interface，按 lifeType 分派到各自的 data class。
 *
 * 字段契约由 [IntelligentPromptSanitizer] 在解码后确定性裁决保证：
 * - 每个类型的 number/码字段都过了 [CodeArbitrator] 的形状与候选仲裁；
 * - [DrinkDto.brand] 只可能是 [KnownDrinkBrand] 候选池枚举（nullable），
 *   [DrinkDto.brandFallback] 只可能是 [DrinkCategory] 保底池枚举（非 null），
 *   LLM 不允许输出自由品牌字符串，门店名/地址/错别字品牌不会进入契约。
 */
sealed interface IntelligentPromptDto {
    val intelligentJudgeStatus: AssistantJudgeStatus
}

/** ILLEGAL：OCR 文本中没有可提取的生活事项。 */
data object IllegalDto : IntelligentPromptDto {
    override val intelligentJudgeStatus: AssistantJudgeStatus = AssistantJudgeStatus.ILLEGAL
}

data class MovieDto(
    override val intelligentJudgeStatus: AssistantJudgeStatus = AssistantJudgeStatus.LEGAL,
    val cinemaName: String?,   // 影院名（如 万达影城）
    val seats: List<String>?,  // 多个座位号（如 ["5排9座", "5排10座"]），贪婪不透裁
    val showTime: String?,     // 开场时间（如 21:45）
) : IntelligentPromptDto

data class TrainDto(
    override val intelligentJudgeStatus: AssistantJudgeStatus = AssistantJudgeStatus.LEGAL,
    val number: String?,  // 车次号
    val content: String?, // 座位+发车时间
) : IntelligentPromptDto

data class PlaneDto(
    override val intelligentJudgeStatus: AssistantJudgeStatus = AssistantJudgeStatus.LEGAL,
    val brand: String?,   // 航司
    val number: String?,  // 航班号
    val content: String?, // 座位+起飞时间
) : IntelligentPromptDto

data class MeetingDto(
    override val intelligentJudgeStatus: AssistantJudgeStatus = AssistantJudgeStatus.LEGAL,
    val brand: String?,   // 会议名
    val number: String?,  // 会议号
    val content: String?, // 议题+时间
) : IntelligentPromptDto

data class DrinkDto(
    override val intelligentJudgeStatus: AssistantJudgeStatus = AssistantJudgeStatus.LEGAL,
    val brand: KnownDrinkBrand?,  // 候选1：限定品牌 enum，可为 null（新品牌/无法识别）
    val brandFallback: DrinkCategory, // 保底2：基础品类 enum，契约上不可为 null
    val pickupCode: String?,      // 取餐码（仲裁后）
    val content: String?,         // 口味备注+预计可取时间
) : IntelligentPromptDto

data class ParcelDto(
    override val intelligentJudgeStatus: AssistantJudgeStatus = AssistantJudgeStatus.LEGAL,
    val brand: String?,          // 快递品牌（如 圆通/顺丰/天猫）
    val stage: String?,          // 驿站名（如 菜鸟驿站/妈妈驿站，快递柜也算）
    val number: ParcelNumber?,   // 取件码或快递单号
) : IntelligentPromptDto
