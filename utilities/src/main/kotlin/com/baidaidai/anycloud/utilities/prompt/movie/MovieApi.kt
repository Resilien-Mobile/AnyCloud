package com.baidaidai.anycloud.utilities.prompt.movie

/**
 * 电影场景本地匹配 API（确定性算法，不依赖 LLM）。
 *
 * 受限于无远端 LLM/VLM 且端侧大模型跑不动，电影场景不做片名推测，只做确定性提取：
 * - [resolveCinemaName]：影城辞海匹配，命中返回正式影城名，未命中兜底 [FALLBACK_CINEMA_NAME]；
 * - [resolveSeats]：贪婪提取所有座位号（多人/多张票场景，如 5排9座,5排10座），无匹配返回 null；
 * - [resolveShowTime]：提取开场时间，无匹配返回 null。
 *
 * 接口化是为了熔断内部实现依赖，方便单测与 adapter 替换。
 */
interface MovieApi {

    /** 影院名匹配：影城辞海（连锁影院）命中即返回正式名，未命中兜底"电影票"。 */
    fun resolveCinemaName(text: String): String

    /** 贪婪提取所有座位号（如 "5排9座"，多人票逐个列出），无匹配返回 null。 */
    fun resolveSeats(text: String): List<String>?

    /** 开场时间（如 "21:45"），无匹配返回 null。 */
    fun resolveShowTime(text: String): String?

    companion object {
        /** 影城辞海未命中时的兜底展示名。 */
        const val FALLBACK_CINEMA_NAME: String = "电影票"
    }
}
