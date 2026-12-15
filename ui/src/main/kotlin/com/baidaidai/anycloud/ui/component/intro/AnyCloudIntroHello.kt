package com.baidaidai.anycloud.ui.component.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * 未审
 */
@Composable
fun AnyCloudIntroHello(
    modifier: Modifier = Modifier
) {

    val progress = remember { Animatable(initialValue = 0f) }
    val color = MaterialTheme.colorScheme.primary
    val isPreview = LocalInspectionMode.current
    var greetingIndex by remember { mutableIntStateOf(0) }
    val systemGreetings = remember {
        listOf(
            R.raw.apple_hello_zh_cn to "你好",
            R.raw.apple_hello_ja to "こんにちは",
            R.raw.apple_hello_fr to "bonjour"
        )
    }
    val pathMeasures = remember {
        listOf(
            "M208,338c38-16.67,73.74-45.72,97.33-66,21.33-18.33,32.67-35.67,37.33-52.67C347.12,203.12,344,192,332,192c-11,0-21,10.33-24.94,27.68-4.52,19.89-22.06,107.82-29.39,149,15.67-72.33,36.33-81.33,53.67-81.33,22.33,0,24.67,18.67,19.42,39-5.43,21.07-7.42,44.32,17.91,44.32,18,0,35.53-8.17,52.67-20,14-9.67,23-24,23-40,0-13.42-8-23.33-20.67-23.33s-24.33,12-24.33,33.33c0,27,16.33,48,44,48,25.67,0,47.67-19.67,62-44.67,13.61-23.74,30.67-64.67,33.33-92.67s-5.33-36-18.67-36-24.67,17.33-28.67,43.33S486,302,491.33,330s28,37.67,46,37.67,38.17-15.67,52-37c16.54-25.51,35.87-67.45,38.67-102,2-24.67-8.67-33.33-20-33.33-14.67,0-23.33,13.33-28,38-4.5,23.81-8,64-2,94,4.64,23.21,25.33,40.33,44.67,40.33s32.67-19,36.67-42.33",
            "M697.33,287.33C672,287.33,661.33,305,659,327c-2.81,26.54,10.33,41.67,29.67,41.67,22,0,34.54-20.78,36.67-40.67,2-18.67-7.39-39.13-28-40.67",
            "M714.8,295.12c12.11,12.26,43.53,9.55,56.53-5.79"
        ).map { pathData ->
            val path = PathParser().parsePathString(pathData = pathData).toPath()
            PathMeasure().apply { setPath(path = path, forceClosed = false) }
        }
    }

    LaunchedEffect(Unit) {
        while (isActive && !isPreview) {
            progress.snapTo(targetValue = 0f)
            progress.animateTo(
                targetValue = 1900f,
                animationSpec = tween(
                    durationMillis = 1900,
                    delayMillis = 60,
                    easing = LinearEasing
                )
            )
            delay(timeMillis = 1200)
            greetingIndex = (greetingIndex + 1) % (systemGreetings.size + 1)
        }
    }

    if (greetingIndex > 0) {
        val (resource, description) = systemGreetings[greetingIndex - 1]
        AnyCloudIntroSystemGreeting(
            resource = resource,
            description = description,
            progress = progress.value / 1900f,
            modifier = modifier
        )
        return
    }

    Canvas(
        modifier = modifier
            .widthIn(max = 200.dp)
            .fillMaxWidth()
            .aspectRatio(ratio = 582f / 197f)
            .semantics { contentDescription = "hello" }
    ) {
        val elapsed = if (isPreview) 1900f else progress.value
        // 路径依次书写，沿用原动画的间隔和时长。
        val fractions = listOf(
            (elapsed / 1250f).coerceIn(0f, 1f),
            ((elapsed - 1300f) / 300f).coerceIn(0f, 1f),
            ((elapsed - 1625f) / 250f).coerceIn(0f, 1f)
        )
        scale(scale = size.width / 582f, pivot = Offset.Zero) {
            // SVG 三条路径使用相同的坐标平移，末尾的点已经是视口坐标。
            translate(left = -199f, top = -183f) {
                pathMeasures.forEachIndexed { index, measure ->
                    val visiblePath = Path()
                    measure.getSegment(
                        startDistance = 0f,
                        stopDistance = measure.length * fractions[index],
                        destination = visiblePath,
                        startWithMoveTo = true
                    )
                    drawPath(
                        path = visiblePath,
                        color = color,
                        style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
            val dotProgress = ((elapsed - 1875f) / 25f).coerceIn(0f, 1f)
            if (dotProgress > 0f) {
                drawCircle(
                    color = color,
                    radius = 6f * dotProgress,
                    center = Offset(x = 561f, y = 181.67f)
                )
            }
        }
    }

}

@PreviewLightDark
@Composable
private fun AnyCloudIntroHelloPreview() {

    AnyCloudTheme { AnyCloudIntroHello() }

}
