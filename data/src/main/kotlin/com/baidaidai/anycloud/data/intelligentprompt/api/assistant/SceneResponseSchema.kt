package com.baidaidai.anycloud.data.intelligentprompt.api.assistant

import com.baidaidai.anycloud.domain.intelligentlife.model.SemanticScene
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** 根据领域场景生成各远端 Responses 端口共用的输出约束。 */
internal fun createSceneResponseSchema(): JsonObject = buildJsonObject {

    put(
        key = "type",
        value = "object"
    )
    putJsonObject(key = "properties") {
        putJsonObject(key = "scene") {
            put(
                key = "type",
                value = "string"
            )
            put(
                key = "enum",
                element = buildJsonArray {
                    SemanticScene.entries.forEach { scene ->
                        add(
                            element = JsonPrimitive(value = scene.name)
                        )
                    }
                }
            )
        }
    }
    putJsonArray(key = "required") {
        add(
            element = JsonPrimitive(value = "scene")
        )
    }
    put(
        key = "additionalProperties",
        value = false
    )

}
