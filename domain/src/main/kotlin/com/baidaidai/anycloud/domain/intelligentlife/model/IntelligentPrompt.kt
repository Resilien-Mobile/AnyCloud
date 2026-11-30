package com.baidaidai.anycloud.domain.intelligentlife.model

/**
 * 智能生活事项领域模型：sealed 契约，按 lifeType 分派类型安全的字段，
 * 替代原先所有类型共用 brand/number/content 三个 String? 的扁平模型。
 *
 * 每个子类型字段已经过 data 层校验（品牌白名单、码形状仲裁），
 * 消费方用 when 穷尽匹配即可，不再需要字符串猜测。
 */
sealed interface IntelligentPrompt

/** ILLEGAL：OCR 文本中没有可提取的生活事项。 */
data object IllegalPrompt : IntelligentPrompt

data class MoviePrompt(
    val cinemaName: String?,   // 影院名（如 万达影城）
    val seats: List<String>?,  // 多个座位号（如 ["5排9座", "5排10座"]），贪婪不透裁
    val showTime: String?,     // 开场时间（如 21:45）
) : IntelligentPrompt

data class TrainPrompt(
    val trainNumber: String?, // 车次号（如 G12）
    val seatAndTime: String?, // 座位+发车时间
) : IntelligentPrompt

data class PlanePrompt(
    val airline: String?,      // 航司
    val flightNumber: String?, // 航班号
    val seatAndTime: String?,  // 座位+起飞时间
) : IntelligentPrompt

data class MeetingPrompt(
    val meetingName: String?, // 会议名
    val meetingCode: String?, // 会议号
    val agendaAndTime: String?, // 议题+时间
) : IntelligentPrompt

data class DrinkPrompt(
    val brand: DrinkBrand,    // 候选池命中 ?: 保底池，永不为 null
    val pickupCode: String?,  // 取餐码（仲裁后，宁缺毋滥）
    val content: String?,     // 口味备注+预计可取时间
) : IntelligentPrompt

data class ParcelPrompt(
    val brand: String?,          // 快递品牌（如 圆通/顺丰/天猫），匹配到才非空
    val stage: String?,          // 驿站名（如 菜鸟驿站/妈妈驿站，快递柜也算），匹配到才非空
    val number: ParcelNumber?,   // 取件码或快递单号
) : IntelligentPrompt
