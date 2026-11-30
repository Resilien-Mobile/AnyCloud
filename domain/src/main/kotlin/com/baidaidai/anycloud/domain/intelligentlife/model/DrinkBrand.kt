package com.baidaidai.anycloud.domain.intelligentlife.model

/**
 * 饮品品牌契约：LLM 不允许自由发挥品牌字符串，只能从两个互斥的枚举池输出：
 *
 * - 候选池 [KnownDrinkBrand]：应用限定的品牌 enum，命中时 [Known]；
 * - 保底池 [DrinkCategory]：基础品类（奶茶/咖啡/果汁/软饮/餐食/食品），
 *   新品牌或无法识别时由保底池兜底，[Generic]。
 *
 * 契约保证：
 * - 候选池 brand 可为 null，保底池 brandFallback 必须非 null；
 * - 最终 [DrinkPrompt.brand] = 候选池命中 ?: 保底池，永不为 null。
 */
sealed interface DrinkBrand {

    /** 候选池命中：应用限定的品牌枚举。 */
    data class Known(
        val name: KnownDrinkBrand
    ) : DrinkBrand

    /** 保底池兜底：基础品类枚举（新品牌/无法识别时出场）。 */
    data class Generic(
        val category: DrinkCategory
    ) : DrinkBrand

    /** 通知/界面展示用的中文标签。 */
    val displayLabel: String
        get() = when (this) {
            is Known -> name.displayName
            is Generic -> category.displayName
        }
}

/**
 * 候选池：应用限定的饮品品牌。
 *
 * wire 协议上 LLM 只能输出枚举名（JSON Schema enum 约束），
 * 文本中的品牌不在本列表（新品牌）时必须输出 null，交由保底池兜底。
 */
enum class KnownDrinkBrand(
    val displayName: String
) {
    LUCKIN("瑞幸"),
    MIXUE("蜜雪冰城"),
    STARBUCKS("星巴克"),
    HEYTEA("喜茶"),
    CUDI("库迪"),
    CHABAIDAO("茶百道"),
    CHAGEE("霸王茶姬"),
    NAYUKI("奈雪"),
    GUMING("古茗"),
    COCO("CoCo"),
    YIDIANDIAN("一点点"),
    HUSHANG("沪上阿姨"),
    SHUYI("书亦烧仙草"),
    YIHETANG("益禾堂"),
    CHAYAN("茶颜悦色"),
    MOLIBAI("茉莉奶白"),
    MANNER("Manner"),
    TIMS("Tims"),
    XINGYUNKA("幸运咖"),
}

/**
 * 保底池：饮品基础品类，brandFallback 字段专用，契约上非 null。
 *
 * 模型无法提供 brandFallback（缺失或枚举外）时，由 data 层兜底为 [FOOD]。
 */
enum class DrinkCategory(
    val displayName: String
) {
    MILK_TEA("奶茶"),
    COFFEE("咖啡"),
    JUICE("果汁"),
    FRUIT_TEA("果茶"),
    SOFT_DRINK("软饮"),
    ICE_CREAM("冰淇淋"),
    DESSERT("甜品"),
    MEAL("餐食"),
    FOOD("食品"),
}
