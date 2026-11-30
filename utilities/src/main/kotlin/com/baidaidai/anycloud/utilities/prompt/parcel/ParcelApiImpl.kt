package com.baidaidai.anycloud.utilities.prompt.parcel

import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelNumber
import javax.inject.Inject

/**
 * [ParcelApi] 的默认实现：快递品牌辞海 + 驿站辞海 + 取件码/单号判别，本地确定性匹配。
 *
 * - [resolveParcelBrand]：品牌辞海（快递公司 → 别名清单）首个命中返回品牌名，未命中 null；
 * - [resolveParcelStage]：驿站辞海（驿站/快递柜关键词）首个命中返回驿站名，未命中 null；
 * - [resolveParcelNumber]：判别取件码 vs 单号：
 *   1. 有"取件码/取货码/提货码"标签 → [ParcelNumber.PickupCode]；
 *   2. 有"单号/运单号/快递单号"标签 → [ParcelNumber.TrackingNo]；
 *   3. 无标签时按格式推断：带 "-" 分隔 或 纯数字短码（≤8位）→ 取件码；
 *      字母前缀 + 长数字串 或 长度 ≥8 → 单号；
 *   4. 均未命中 null。
 */
class ParcelApiImpl @Inject constructor() : ParcelApi {

    // ===== 快递品牌辞海：快递公司 → 别名清单 =====

    private data class BrandEntry(
        val canonical: String,
        val aliases: List<String>,
    )

    private val brandEntries: List<BrandEntry> = listOf(
        BrandEntry("圆通", listOf("圆通", "圆通速递", "圆通快递", "yto")),
        BrandEntry("中通", listOf("中通", "中通快递", "中通速递", "zto")),
        BrandEntry("申通", listOf("申通", "申通快递", "申通速递", "sto")),
        BrandEntry("韵达", listOf("韵达", "韵达快递", "韵达速递", "yunda")),
        BrandEntry("顺丰", listOf("顺丰", "顺丰速运", "顺丰快递", "sf express", "sfexpress")),
        BrandEntry("京东", listOf("京东", "京东物流", "京东快递", "jd")),
        BrandEntry("邮政", listOf("邮政", "中国邮政", "ems", "邮政ems")),
        BrandEntry("极兔", listOf("极兔", "极兔速递", "极兔快递", "j&t", "j&t express")),
        BrandEntry("德邦", listOf("德邦", "德邦快递", "德邦物流", "debang", "deppon")),
        BrandEntry("天猫", listOf("天猫", "天猫超市", "天猫国际", "tmall")),
        BrandEntry("菜鸟", listOf("菜鸟", "菜鸟裹裹", "菜鸟物流", "cainiao")),
        BrandEntry("丹鸟", listOf("丹鸟", "丹鸟物流", "丹鸟快递")),
        BrandEntry("百世", listOf("百世", "百世快递", "百世汇通", "百世物流")),
        BrandEntry("苏宁", listOf("苏宁", "苏宁物流", "苏宁快递")),
        BrandEntry("优速", listOf("优速", "优速快递")),
        BrandEntry("宅急送", listOf("宅急送")),
    )

    override fun resolveParcelBrand(text: String): String? {
        val lowered = text.lowercase()
        return brandEntries
            .firstOrNull { entry ->
                entry
                    .aliases
                    .any { alias ->
                        lowered.contains(alias)
                    }
            }
            ?.canonical
    }

    // ===== 驿站辞海：驿站/快递柜关键词 =====

    private data class StageEntry(
        val canonical: String,
        val keywords: List<String>,
    )

    private val stageEntries: List<StageEntry> = listOf(
        StageEntry("菜鸟驿站", listOf("菜鸟驿站", "菜鸟", "驿站")),
        StageEntry("妈妈驿站", listOf("妈妈驿站")),
        StageEntry("丰巢", listOf("丰巢", "丰巢快递柜", "丰巢柜")),
        StageEntry("快递柜", listOf("快递柜", "智能快递柜", "自提柜", "智能柜")),
        StageEntry("速递易", listOf("速递易", "速递易快递柜")),
        StageEntry("近邻宝", listOf("近邻宝", "近邻宝快递柜")),
    )

    override fun resolveParcelStage(text: String): String? {
        val lowered = text.lowercase()
        return stageEntries
            .firstOrNull { entry ->
                entry
                    .keywords
                    .any { keyword ->
                        lowered.contains(keyword)
                    }
            }
            ?.canonical
    }

    // ===== 取件码 vs 单号判别 =====

    private companion object {
        // 取件码标签
        private val pickupLabelPattern = Regex("""(?:取件码|取货码|提货码)\s*[:：]?\s*([A-Za-z0-9\-]+)""")
        // 单号标签
        private val trackingLabelPattern = Regex("""(?:运单号|快递单号|单号)\s*[:：]?\s*([A-Za-z0-9]+)""")
        // 纯数字短码（取件码常见形态：6 位内纯数字）
        private val shortPureDigitPattern = Regex("""\b[0-9]{4,8}\b""")
        // 长码（单号：字母前缀 + 长数字，或长度 ≥8 的字母数字）
        private val trackingNoPattern = Regex("""\b[A-Za-z]{1,4}[0-9]{8,20}\b""")
        // 带 "-" 分隔的取件码（如 5-10-1011）
        private val dashedPickupPattern = Regex("""\b[0-9]+(?:-[0-9]+)+\b""")
    }

    override fun resolveParcelNumber(text: String): ParcelNumber? {
        // 1. 优先看标签
        pickupLabelPattern.find(text)?.let { match ->
            val raw = match.groupValues[1]
            if (raw.isNotBlank()) return ParcelNumber.PickupCode(raw)
        }
        trackingLabelPattern.find(text)?.let { match ->
            val raw = match.groupValues[1]
            if (raw.isNotBlank()) return ParcelNumber.TrackingNo(raw)
        }

        // 2. 无标签时按格式推断
        dashedPickupPattern.find(text)?.let { match ->
            return ParcelNumber.PickupCode(match.value)
        }
        trackingNoPattern.find(text)?.let { match ->
            return ParcelNumber.TrackingNo(match.value)
        }
        shortPureDigitPattern.find(text)?.let { match ->
            return ParcelNumber.PickupCode(match.value)
        }

        return null
    }
}
