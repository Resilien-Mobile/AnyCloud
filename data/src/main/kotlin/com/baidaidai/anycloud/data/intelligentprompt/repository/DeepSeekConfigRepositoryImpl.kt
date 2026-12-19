package com.baidaidai.anycloud.data.intelligentprompt.repository

import javax.inject.Inject
import javax.inject.Singleton

/** DeepSeek 配置读取入口；配置的写入和持久化后续接入。 */
@Singleton
class DeepSeekConfigRepositoryImpl @Inject constructor() {

    private var apiKey: String? = null
    private var model: String? = null

    fun getDeepSeekApiKey(): String? {

        return apiKey

    }

    fun getDeepSeekModel(): String? {

        return model

    }

}
