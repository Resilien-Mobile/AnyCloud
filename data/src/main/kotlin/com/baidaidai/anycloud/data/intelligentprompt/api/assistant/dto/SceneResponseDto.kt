package com.baidaidai.anycloud.data.intelligentprompt.api.assistant.dto

import kotlinx.serialization.Serializable

/**
 * 语义场景分类的模型原始输出容器（lenient 解码用，字段全 String?）。
 */
@Serializable
data class SceneResponseDto(
    val scene: String? = null,
)
