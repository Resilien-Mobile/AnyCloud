package com.baidaidai.anycloud.data.intelligentprompt.repository

import javax.inject.Inject
import javax.inject.Singleton

/** OpenAI 配置读取入口；配置的写入和持久化后续接入。 */
@Singleton
class OpenAiConfigRepositoryImpl @Inject constructor() {

    private var apiKey: String? = null
    private var model: String? = null

    fun getOpenAiApiKey(): String? {

        return apiKey

    }

    fun getOpenAiModel(): String? {

        return model

    }

}
