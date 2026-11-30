package com.baidaidai.anycloud.data.intelligentprompt.geteway

import android.graphics.Bitmap
import com.baidaidai.anycloud.core.array.formatAsMultilineString
import com.baidaidai.anycloud.data.intelligentprompt.model.DrinkDto
import com.baidaidai.anycloud.data.intelligentprompt.model.IllegalDto
import com.baidaidai.anycloud.data.intelligentprompt.model.IntelligentPromptDto
import com.baidaidai.anycloud.data.intelligentprompt.model.MovieDto
import com.baidaidai.anycloud.data.intelligentprompt.model.ParcelDto
import com.baidaidai.anycloud.data.intelligentprompt.mapper.IntelligentPromptMapper.toIntelligentPrompt
import com.baidaidai.anycloud.data.intelligentprompt.model.assistant.AssistantApi
import com.baidaidai.anycloud.data.intelligentprompt.model.ocr.OcrApi
import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkCategory
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.SemanticScene
import com.baidaidai.anycloud.utilities.prompt.drink.DrinkApi
import com.baidaidai.anycloud.utilities.prompt.movie.MovieApi
import com.baidaidai.anycloud.utilities.prompt.parcel.ParcelApi
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.getOrElse
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.runCatching
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IntelligentPromptGatewayImpl @Inject constructor(
    private val assistantApi: AssistantApi,
    private val ocrApi: OcrApi,
    private val drinkApi: DrinkApi,
    private val movieApi: MovieApi,
    private val parcelApi: ParcelApi,
) {

    /**
     * 智能生活识别主流程（编排）：
     * 1. OCR：截图 Bitmap → 正文；
     * 2. LLM 初筛：正文 → 单一 [SemanticScene]，多重语义/无可识别事项 → BROWSER；
     * 3. 委派 [resolveIntelligentPromptDto]：按 enum 分派到 utilities 辞海匹配 → 契约 [IntelligentPromptDto]；
     * 4. 交还 [IntelligentPrompt]（domain 模型）给 use case。
     */
    suspend fun resolveIntelligentPrompt(
        inputPicture: Bitmap
    ): Result<IntelligentPrompt, IntelligentLifeError> {

        // 1. OCR：截图 → 正文
        val ocrText = runCatching {

            ocrApi.resolveOcrContent(
                imageBitmap = inputPicture
            )

        }.mapError { throwable ->

            IntelligentLifeError(
                errorMessage = "OCR failed",
                errorCause = throwable.stackTrace.formatAsMultilineString(),
                errorCompanion = "The screenshot could not be recognized."
            )

        }.getOrElse { intelligentLifeError ->

            return Err(
                error = intelligentLifeError
            )

        }

        // 2. LLM 初筛：正文 → 单一语义场景（多重语义 → BROWSER）
        val scene = assistantApi.resolveScene(
            prompt = ocrText
        ).getOrElse { intelligentLifeError ->

            return Err(error = intelligentLifeError)

        }

        // 3. enum 分派 → 契约 DTO → 4. map 成 domain 模型交出
        return Ok(
            value = resolveIntelligentPromptDto(
                scene = scene,
                ocrText = ocrText,
            ).toIntelligentPrompt()
        )

    }

    /**
     * 委派上层 OCR→LLM 初筛产出的粗语义 [SemanticScene]，按 enum 分派到 utilities 辞海匹配，
     * 直接产出契约 [IntelligentPromptDto]（清洗裁决在出口单独做，此处不 sanitize）。
     *
     * 已接入（本地辞海确定性匹配）：
     * - DRINK：dispatch 到 utilities 的 [DrinkApi]（品牌/品类辞海 + 取餐码评分）；
     * - MOVIE：dispatch 到 utilities 的 [MovieApi]（影城辞海 + 座位/时间）；
     * - PARCEL：dispatch 到 utilities 的 [ParcelApi]（品牌/驿站辞海 + 取件码/单号）。
     *
     * 暂搁置（样本欠缺，后续填补匹配逻辑）：
     * - TRAIN / PLANE / MEETING：当前统一返回 [IllegalDto]，待补齐对应 utilities 匹配类后接入。
     */
    internal fun resolveIntelligentPromptDto(
        scene: SemanticScene,
        ocrText: String,
    ): IntelligentPromptDto = when (scene) {

        SemanticScene.DRINK -> {

            val brand = drinkApi.resolveDrinkBrand(ocrText)
            val category = drinkApi.resolveDrinkType(ocrText)
            val pickupCode = drinkApi.resolveDrinkPickupCode(ocrText)

            DrinkDto(
                brand = brand,
                brandFallback = category ?: DrinkCategory.FOOD,
                pickupCode = pickupCode,
                content = null,
            )

        }

        SemanticScene.MOVIE -> MovieDto(
            cinemaName = movieApi.resolveCinemaName(ocrText),
            seats = movieApi.resolveSeats(ocrText),
            showTime = movieApi.resolveShowTime(ocrText),
        )

        // 火车 / 航班 / 会议：样本欠缺暂搁置，统一返回 illegal，后续填补匹配逻辑
        SemanticScene.TRAIN,
        SemanticScene.PLANE,
        SemanticScene.MEETING,
        -> IllegalDto

        SemanticScene.PARCEL -> ParcelDto(
            brand = parcelApi.resolveParcelBrand(ocrText),
            stage = parcelApi.resolveParcelStage(ocrText),
            number = parcelApi.resolveParcelNumber(ocrText),
        )
        SemanticScene.BROWSER -> IllegalDto

    }

}
