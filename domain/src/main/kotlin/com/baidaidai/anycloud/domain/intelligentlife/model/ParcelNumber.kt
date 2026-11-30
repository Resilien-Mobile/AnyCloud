package com.baidaidai.anycloud.domain.intelligentlife.model

/**
 * 快递码契约：一个码值对应两种互斥语义，按文本标签/格式判别。
 *
 * - [PickupCode]：取件码（如 快递柜/驿站的取件码，通常带 "-" 分隔或短纯数字，如 5-10-1011、647153）；
 * - [TrackingNo]：快递单号（通常字母前缀 + 长数字串，如 YT533129834、TM2104231098349）。
 */
sealed interface ParcelNumber {

    /** 取件码（驿站/快递柜取件用）。 */
    data class PickupCode(val raw: String) : ParcelNumber

    /** 快递单号（物流追踪用）。 */
    data class TrackingNo(val raw: String) : ParcelNumber
}
