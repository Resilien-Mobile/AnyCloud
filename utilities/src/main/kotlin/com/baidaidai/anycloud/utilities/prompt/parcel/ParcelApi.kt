package com.baidaidai.anycloud.utilities.prompt.parcel

import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelNumber

/**
 * 快递场景本地匹配 API（确定性算法，不依赖 LLM）。
 *
 * 对外暴露三个独立匹配能力：
 * - [resolveParcelBrand]：快递品牌辞海命中 → 品牌名，未命中 null；
 * - [resolveParcelStage]：驿站辞海命中 → 驿站名（快递柜也算），未命中 null；
 * - [resolveParcelNumber]：按标签/格式判别取件码 vs 单号，均未命中 null。
 *
 * 接口化是为了熔断内部实现依赖，方便单测与 adapter 替换。
 */
interface ParcelApi {

    /** 快递品牌：如 圆通/顺丰/天猫/中通/韵达，未命中 null。 */
    fun resolveParcelBrand(text: String): String?

    /** 驿站/快递柜：如 菜鸟驿站/妈妈驿站/丰巢，未命中 null。 */
    fun resolveParcelStage(text: String): String?

    /** 快递码：取件码或单号，未命中 null。 */
    fun resolveParcelNumber(text: String): ParcelNumber?
}
