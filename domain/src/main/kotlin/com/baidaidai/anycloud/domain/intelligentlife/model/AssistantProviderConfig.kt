package com.baidaidai.anycloud.domain.intelligentlife.model

data class AssistantProviderConfig(
    val assistantProvider: AssistantProvider,
    val apiKey: String?,
    val endpoint: String? = null,
    val modelName: String? = null
)
