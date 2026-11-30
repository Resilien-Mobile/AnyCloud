package com.baidaidai.anycloud.domain.intelligentlife.model

/**
 * 语义场景（预处理语义筛选的输出词汇表）：
 * 由 LLM 对 OCR 文本做一次轻量分类得出，只描述"画面属于哪种单一生活语义场景"。
 *
 * - 多重语义（如电影取票与饮品订单混杂）或无可识别事项 → [BROWSER]，直接判 illegal；
 * - 单一语义 → 对应场景，交给各自的场景处理器解析参数。
 */
enum class SemanticScene(val displayName: String) {
    MOVIE("电影"),
    TRAIN("火车"),
    PLANE("航班"),
    MEETING("会议"),
    DRINK("饮品"),
    PARCEL("快递"),
    BROWSER("浏览"),
    ;

    /** BROWSER 之外均可映射到 [LifeStyle]；BROWSER 返回 null（无事项）。 */
    fun toLifeStyleOrNull(): LifeStyle? = when (this) {
        MOVIE -> LifeStyle.MOVIE
        TRAIN -> LifeStyle.TRAIN
        PLANE -> LifeStyle.PLANE
        MEETING -> LifeStyle.MEETING
        DRINK -> LifeStyle.DRINK
        PARCEL -> LifeStyle.PARCEL
        BROWSER -> null
    }
}
