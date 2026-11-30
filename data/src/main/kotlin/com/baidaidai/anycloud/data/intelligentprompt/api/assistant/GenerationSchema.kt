package com.baidaidai.anycloud.data.intelligentprompt.api.assistant

/**
 * 语义场景分类（预处理语义筛选）用的小 schema：
 * 输出只有一个 scene 字段，token 开销极小，小模型也能稳定命中。
 */
internal object GenerationSchema {

    val sceneJson: String = """
        {
          "type": "object",
          "properties": {
            "scene": {
              "type": "string",
              "enum": ["MOVIE", "TRAIN", "PLANE", "MEETING", "DRINK", "PARCEL", "BROWSER"],
              "description": "画面所属的单一语义场景；多重语义或无可识别事项返回 BROWSER。"
            }
          },
          "required": ["scene"]
        }
    """.trimIndent()
}
