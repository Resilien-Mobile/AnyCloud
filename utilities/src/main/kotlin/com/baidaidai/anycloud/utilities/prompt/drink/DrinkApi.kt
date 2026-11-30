package com.baidaidai.anycloud.utilities.prompt.drink

import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkCategory
import com.baidaidai.anycloud.domain.intelligentlife.model.KnownDrinkBrand

/**
 * 饮品辞海匹配 API（本地确定性算法，不依赖 LLM）。
 *
 * 对外暴露三个独立的匹配能力，交由 [DrinkApiImpl] 实现：
 * - [resolveDrinkBrand]：品牌辞海命中 → [KnownDrinkBrand]，未命中 null；
 * - [resolveDrinkType]：品类辞海命中 → [DrinkCategory]，未命中 null（由调用方兜底）；
 * - [resolveDrinkPickupCode]：取餐码评分提取 → 最可能的取餐码，未命中 null。
 *
 * 接口化是为了熔断内部实现依赖，方便单测与 adapter 替换。
 */
interface DrinkApi {

    /** 品牌匹配：文本中命中候选池品牌别名时返回对应品牌，否则 null。 */
    fun resolveDrinkBrand(text: String): KnownDrinkBrand?

    /** 品类匹配：文本中命中品类关键词时返回对应品类，否则 null。 */
    fun resolveDrinkType(text: String): DrinkCategory?

    /** 取餐码匹配：数字评分后取最可能的取餐码，未命中 null。 */
    fun resolveDrinkPickupCode(text: String): String?
}
