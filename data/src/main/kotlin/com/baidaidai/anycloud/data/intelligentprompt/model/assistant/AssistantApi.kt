package com.baidaidai.anycloud.data.intelligentprompt.model.assistant

import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.baidaidai.anycloud.domain.intelligentlife.model.SemanticScene
import com.github.michaelbull.result.Result

/** 推理可能耗时，调用方应使用协程。 */
interface AssistantApi {

    /**
     * 预处理语义筛选：文本 → 单一 [SemanticScene]。
     * 多重语义或无可识别事项 → [SemanticScene.BROWSER]；
     * 输出不可解析时同样兜底为 BROWSER（宁缺毋滥）。
     */
    suspend fun resolveScene(
        prompt: String
    ): Result<SemanticScene, IntelligentLifeError>

}
