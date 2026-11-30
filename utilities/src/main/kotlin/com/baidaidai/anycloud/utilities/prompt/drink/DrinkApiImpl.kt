package com.baidaidai.anycloud.utilities.prompt.drink

import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkCategory
import com.baidaidai.anycloud.domain.intelligentlife.model.KnownDrinkBrand
import javax.inject.Inject

/**
 * [DrinkApi] 的默认实现：品牌辞海 + 品类辞海内聚于此，本地确定性匹配，不依赖 LLM。
 *
 * 匹配规则（声明顺序即优先级，首个命中即返回）：
 * - [resolveDrinkBrand]：品牌别名辞海，大小写不敏感，一个文本命中多品牌时取先声明者；
 * - [resolveDrinkType]：品类关键词辞海，未命中返回 null（由调用方兜底为 FOOD）。
 */
class DrinkApiImpl @Inject constructor() : DrinkApi {

    // ===== 品牌辞海：候选池品牌 → 文本别名清单 =====

    private data class BrandEntry(
        val brand: KnownDrinkBrand,
        val aliases: List<String>,
    )

    // 新增品牌只需在此列表加一条，resolveDrinkBrand 自动生效。
    private val brandEntries: List<BrandEntry> = listOf(
        BrandEntry(KnownDrinkBrand.LUCKIN, listOf("瑞幸", "瑞幸咖啡", "瑞星", "瑞辛", "luckin", "luckin coffee")),
        BrandEntry(KnownDrinkBrand.MIXUE, listOf("蜜雪冰城", "蜜雪", "雪王", "mixue")),
        BrandEntry(KnownDrinkBrand.STARBUCKS, listOf("星巴克", "starbucks")),
        BrandEntry(KnownDrinkBrand.HEYTEA, listOf("喜茶", "heytea")),
        BrandEntry(KnownDrinkBrand.CUDI, listOf("库迪", "库迪咖啡", "cotti")),
        BrandEntry(KnownDrinkBrand.CHABAIDAO, listOf("茶百道", "chabaidao")),
        BrandEntry(KnownDrinkBrand.CHAGEE, listOf("霸王茶姬", "霸王", "chagee")),
        BrandEntry(KnownDrinkBrand.NAYUKI, listOf("奈雪", "奈雪的茶", "nayuki")),
        BrandEntry(KnownDrinkBrand.GUMING, listOf("古茗")),
        BrandEntry(KnownDrinkBrand.COCO, listOf("coco", "都可")),
        BrandEntry(KnownDrinkBrand.YIDIANDIAN, listOf("一点点", "1点点")),
        BrandEntry(KnownDrinkBrand.HUSHANG, listOf("沪上阿姨")),
        BrandEntry(KnownDrinkBrand.SHUYI, listOf("书亦烧仙草", "书亦")),
        BrandEntry(KnownDrinkBrand.YIHETANG, listOf("益禾堂")),
        BrandEntry(KnownDrinkBrand.CHAYAN, listOf("茶颜悦色", "茶颜")),
        BrandEntry(KnownDrinkBrand.MOLIBAI, listOf("茉莉奶白")),
        BrandEntry(KnownDrinkBrand.MANNER, listOf("manner")),
        BrandEntry(KnownDrinkBrand.TIMS, listOf("tims")),
        BrandEntry(KnownDrinkBrand.XINGYUNKA, listOf("幸运咖")),
    )

    override fun resolveDrinkBrand(text: String): KnownDrinkBrand? {
        val lowered = text.lowercase()
        return brandEntries
            .firstOrNull { entry ->
                entry
                    .aliases
                    .any { string ->
                        lowered.contains(string)
                    }
            }
            ?.brand
    }

    // ===== 品类辞海（保底池）：关键词 → 基础品类 =====

    private data class CategoryRule(
        val category: DrinkCategory,
        val keywords: List<String>,
    )

    // 新增品类只需在此列表加一条，resolveDrinkType 自动生效。
    private val categoryRules: List<CategoryRule> = listOf(
        CategoryRule(DrinkCategory.COFFEE, listOf("咖啡", "拿铁", "美式", "意式", "浓缩", "摩卡", "卡布奇诺", "冷萃", "馥芮白", "澳白", "生椰")),
        CategoryRule(DrinkCategory.MILK_TEA, listOf("奶茶", "奶盖", "珍珠", "波霸", "芋泥", "轻乳茶", "奶绿")),
        CategoryRule(DrinkCategory.FRUIT_TEA, listOf("果茶", "柠檬茶", "柠檬水", "水果茶")),
        CategoryRule(DrinkCategory.JUICE, listOf("果汁", "鲜榨", "橙汁", "西瓜汁", "石榴汁")),
        CategoryRule(DrinkCategory.SOFT_DRINK, listOf("可乐", "雪碧", "气泡水", "苏打水", "碳酸", "元气森林", "奶昔", "冰沙")),
        CategoryRule(DrinkCategory.ICE_CREAM, listOf("冰淇淋", "冰激凌", "雪糕", "圣代", "甜筒")),
        CategoryRule(DrinkCategory.DESSERT, listOf("甜品", "杨枝甘露", "西米露", "双皮奶", "烧仙草", "布丁", "蛋糕")),
        CategoryRule(DrinkCategory.MEAL, listOf("面包", "吐司", "三明治", "披萨", "贝果", "轻食", "饭团")),
    )

    override fun resolveDrinkType(text: String): DrinkCategory? {
        val lowered = text.lowercase()
        return categoryRules
            .firstOrNull { rule ->
                rule
                    .keywords
                    .any { string ->
                        lowered.contains(string)
                    }
            }
            ?.category
    }

    // ===== 取餐码评分提取 =====

    private companion object {
        // 字母数字连续串
        private val alnumRunPattern = Regex("""[A-Za-z0-9]+""")
        // 时间（如 8:30、14:20）：打分前剔除
        private val timePattern = Regex("""[0-9]{1,2}[:：][0-9]{2}""")
        // 日期（如 2026-8-27）：打分前剔除
        private val datePattern = Regex("""[0-9]{4}[-/.年][0-9]{1,2}(?:[-/.月][0-9]{1,2})?""")

        private const val PICKUP_CODE_CEILING = 9999L
        private const val MIXED_LENGTH_CEILING = 10
    }

    /**
     * 取餐码评分提取：不考虑标签文本，只对数字串打分，返回最可能的取餐码。
     *
     * 打分规则：
     * 1. 纯数字且 < 9999 → 候选取餐码（按数值降序，优先）；
     * 2. 字母数字混合且 ≤ 10 位 → 候选取餐码（按长度升序，次之）；
     * 3. 其它 → 序列号（按长度升序）。
     * 取餐码候选 → 序列号候选 → null。
     */
    override fun resolveDrinkPickupCode(text: String): String? {
        val cleaned = text
            .replace(timePattern, " ")
            .replace(datePattern, " ")

        val tokens = alnumRunPattern.findAll(cleaned)
            .map { it.value }
            .filter { token -> token.any { it.isDigit() } }
            .toList()

        val pureDigitPickups = mutableListOf<String>()
        val mixedPickups = mutableListOf<String>()
        val serials = mutableListOf<String>()

        for (token in tokens) {
            val pureDigit = token.all { it.isDigit() }
            val numericValue = if (pureDigit) token.toLongOrNull() else null
            when {
                pureDigit && numericValue != null && numericValue < PICKUP_CODE_CEILING ->
                    pureDigitPickups += token
                pureDigit ->
                    serials += token
                token.length <= MIXED_LENGTH_CEILING ->
                    mixedPickups += token
                else ->
                    serials += token
            }
        }

        val pickupCodes = pureDigitPickups.sortedByDescending { it.toLong() } +
            mixedPickups.sortedWith(compareBy({ it.length }, { it }))
        val serialNumbers = serials.sortedWith(compareBy({ it.length }, { it }))

        return pickupCodes.firstOrNull() ?: serialNumbers.firstOrNull()
    }
}
