package com.baidaidai.anycloud.utilities.prompt.movie

import javax.inject.Inject

/**
 * [MovieApi] 的默认实现：影城辞海匹配 + 座位/时间正则提取，本地确定性匹配。
 *
 * - [resolveCinemaName]：影城辞海（连锁影院品牌 → 别名清单）首个命中返回正式名，
 *   未命中兜底 [MovieApi.FALLBACK_CINEMA_NAME]（"电影票"）；
 * - [resolveSeats]：贪婪提取所有座位号（多人票场景，如 "5排9座,5排10座"），
 *   无匹配返回 null；
 * - [resolveShowTime]：提取开场时间，策略如下（截图常带状态栏时间，需避开干扰）：
 *   1. 优先：匹配 "A~B" / "A～B" 时间区间字符对，取 A 作为开场时间；
 *   2. 兜底：未找到 "~" 纽带时，退而取文本里第一个 HH:MM。
 */
class MovieApiImpl @Inject constructor() : MovieApi {

    // ===== 影城辞海：连锁影院 → 文本别名清单 =====

    private data class CinemaEntry(
        val canonical: String,
        val aliases: List<String>,
    )

    // 新增影城只需在此列表加一条，resolveCinemaName 自动生效；
    // 声明顺序即优先级：一个文本命中多个影城时取先声明者。
    private val cinemaEntries: List<CinemaEntry> = listOf(
        CinemaEntry("万达影城", listOf("万达影城", "万达影院", "万达电影", "wanda")),
        CinemaEntry("中影国际影城", listOf("中影国际影城", "中影国际", "中影影城")),
        CinemaEntry("大地影院", listOf("大地影院", "大地影城")),
        CinemaEntry("金逸影城", listOf("金逸影城", "金逸国际影城", "金逸影院")),
        CinemaEntry("博纳国际影城", listOf("博纳国际影城", "博纳影城", "博纳影院")),
        CinemaEntry("CGV影城", listOf("cgv影城", "cgv")),
        CinemaEntry("横店电影城", listOf("横店电影城", "横店影城", "横店影视城")),
        CinemaEntry("幸福蓝海国际影城", listOf("幸福蓝海国际影城", "幸福蓝海影城", "幸福蓝海", "幸福海蓝")),
        CinemaEntry("卢米埃影城", listOf("卢米埃影城", "卢米埃影院", "卢米埃", "lumiere")),
        CinemaEntry("百老汇影城", listOf("百老汇影城", "百老汇影院", "broadway")),
        CinemaEntry("英皇电影城", listOf("英皇电影城", "英皇影院")),
        CinemaEntry("UME影城", listOf("ume影城", "ume国际影城", "ume")),
        CinemaEntry("完美世界影城", listOf("完美世界影城", "完美影城")),
        CinemaEntry("保利国际影城", listOf("保利国际影城", "保利影城", "保利影院")),
        CinemaEntry("华谊兄弟影院", listOf("华谊兄弟影院", "华谊兄弟影城")),
        CinemaEntry("SFC上影影城", listOf("sfc上影影城", "sfc上影", "上影影城", "sfc")),
        CinemaEntry("星轶影城", listOf("星轶影城", "星轶starx", "starx")),
        CinemaEntry("奥斯卡影城", listOf("奥斯卡影城", "奥斯卡影院", "奥斯卡国际影城")),
        CinemaEntry("耀莱成龙国际影城", listOf("耀莱成龙国际影城", "耀莱影城")),
        CinemaEntry("嘉禾影城", listOf("嘉禾影城", "嘉禾影院", "橙天嘉禾影城", "橙天嘉禾")),
        CinemaEntry("太平洋影城", listOf("太平洋影城", "太平洋影院")),
        CinemaEntry("苏宁影城", listOf("苏宁影城")),
        CinemaEntry("中影星美国际影城", listOf("中影星美国际影城", "中影星美", "星美影城", "星美国际影城")),
        CinemaEntry("沃美影城", listOf("沃美影城")),
        CinemaEntry("华夏国际影城", listOf("华夏国际影城", "华夏影城")),
        CinemaEntry("百丽宫影城", listOf("百丽宫影城")),
        CinemaEntry("万象影城", listOf("万象影城")),
        CinemaEntry("梦露歌剧院", listOf("梦露歌剧院")),
    )

    override fun resolveCinemaName(text: String): String {
        val lowered = text.lowercase()
        return cinemaEntries
            .firstOrNull { entry ->
                entry
                    .aliases
                    .any { string ->
                        lowered.contains(string)
                    }
            }
            ?.canonical
            ?: MovieApi.FALLBACK_CINEMA_NAME
    }

    // ===== 座位 + 开场时间 =====

    private companion object {
        // 座位号：3排5座 / 3排5坐 / 7排6座（数字+排/行，数字+座/坐）
        private val seatPattern = Regex("""[0-9]{1,2}\s*[排行]\s*[0-9]{1,2}\s*[座坐]""")
        // 单个时间：HH:MM 或 HH：MM（全角冒号）
        private val timePattern = Regex("""[0-9]{1,2}[:：][0-9]{2}""")
        // 时间区间：HH:MM ~ HH:MM（半角/全角波浪线均可，两侧容忍空格），捕获 A 作为开场时间
        private val timeRangePattern = Regex("""([0-9]{1,2}[:：][0-9]{2})\s*[~～]\s*[0-9]{1,2}[:：][0-9]{2}""")
    }

    override fun resolveSeats(text: String): List<String>? {
        val seats = seatPattern.findAll(text)
            .map { it.value }
            .toList()
        return seats.ifEmpty { null }
    }

    override fun resolveShowTime(text: String): String? {
        val rangeMatch = timeRangePattern.find(text)
        if (rangeMatch != null) {
            return rangeMatch.groupValues[1]
        }
        return timePattern.find(text)?.value
    }
}
