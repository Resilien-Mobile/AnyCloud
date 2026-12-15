package com.baidaidai.anycloud.ui.component.intro

import android.content.Context
import androidx.annotation.RawRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.json.JSONObject

private data class GreetingDrawing(
    val strokes: List<PathMeasure>,
    val bounds: Rect,
    val totalLength: Float
)

/**
 * 未审
 */
@Composable
fun AnyCloudIntroSystemGreeting(
    @RawRes resource: Int,
    description: String,
    progress: Float,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current
    val drawing = remember(context, resource) {
        readGreetingDrawing(
            context = context,
            resource = resource
        )
    }
    val color = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = modifier
            .widthIn(max = 200.dp)
            .fillMaxWidth()
            .aspectRatio(ratio = 582f / 197f)
            .semantics { contentDescription = description }
    ) {
        val bounds = drawing.bounds
        val scale = minOf(
            size.width / (bounds.width + 60f),
            size.height / (bounds.height + 60f)
        )
        val offsetX = (size.width - bounds.width * scale) / 2f - bounds.left * scale
        val offsetY = (size.height - bounds.height * scale) / 2f - bounds.top * scale
        var remainingLength = drawing.totalLength * progress.coerceIn(0f, 1f)

        translate(left = offsetX, top = offsetY) {
            scale(scale = scale, pivot = Offset.Zero) {
                drawing.strokes.forEach { measure ->
                    val visibleLength = remainingLength.coerceIn(0f, measure.length)
                    if (visibleLength > 0f) {
                        val visiblePath = Path()
                        measure.getSegment(
                            startDistance = 0f,
                            stopDistance = visibleLength,
                            destination = visiblePath,
                            startWithMoveTo = true
                        )
                        drawPath(
                            path = visiblePath,
                            color = color,
                            style = Stroke(width = 48f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    remainingLength -= measure.length
                }
            }
        }
    }

}

private fun readGreetingDrawing(
    context: Context,
    @RawRes resource: Int
): GreetingDrawing {

    val content = context.resources.openRawResource(resource).bufferedReader().use { reader ->
        reader.readText()
    }
    val strokes = JSONObject(content).getJSONArray("strokes")
    val paths = List(strokes.length()) { strokeIndex ->
        val segments = strokes.getJSONArray(strokeIndex)
        Path().apply {
            for (segmentIndex in 0 until segments.length()) {
                val segment = segments.getJSONObject(segmentIndex)
                val start = segment.getJSONArray("p0")
                val control1 = segment.getJSONArray("p1")
                val control2 = segment.getJSONArray("p2")
                val end = segment.getJSONArray("p3")
                if (segmentIndex == 0) {
                    moveTo(x = start.getDouble(0).toFloat(), y = -start.getDouble(1).toFloat())
                }
                cubicTo(
                    x1 = control1.getDouble(0).toFloat(),
                    y1 = -control1.getDouble(1).toFloat(),
                    x2 = control2.getDouble(0).toFloat(),
                    y2 = -control2.getDouble(1).toFloat(),
                    x3 = end.getDouble(0).toFloat(),
                    y3 = -end.getDouble(1).toFloat()
                )
            }
        }
    }

    // 系统笔画使用字体坐标，先合并边界，再统一缩放到当前画布。
    val bounds = paths.map { path -> path.getBounds() }.reduce { first, second ->
        Rect(
            left = minOf(first.left, second.left),
            top = minOf(first.top, second.top),
            right = maxOf(first.right, second.right),
            bottom = maxOf(first.bottom, second.bottom)
        )
    }
    val measures = paths.map { path ->
        PathMeasure().apply { setPath(path = path, forceClosed = false) }
    }

    return GreetingDrawing(
        strokes = measures,
        bounds = bounds,
        totalLength = measures.sumOf { measure -> measure.length.toDouble() }.toFloat()
    )

}
