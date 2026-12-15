package com.baidaidai.anycloud.ui.component.intro

import android.animation.ValueAnimator
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.baidaidai.anycloud.ui.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.isActive

/**
 * 未审
 */
@Composable
fun IntroFloatingIcons(
    origin: Offset,
    cloudBounds: Rect,
    modifier: Modifier = Modifier
) {

    val iconResources = listOf(
        R.drawable.material_symbols_task,
        R.drawable.material_symbols_bolt_boost,
        R.drawable.material_symbols_mic,
        R.drawable.material_symbols_neurology,
        R.drawable.material_symbols_assistant_navigation,
        R.drawable.material_symbols_ticket,
        R.drawable.material_symbols_train,
        R.drawable.material_symbols_flight_takeoff,
        R.drawable.material_symbols_fastfood,
        R.drawable.material_symbols_box,
        R.drawable.material_symbols_person_raised_hand,
        R.drawable.material_symbols_settings,
        R.drawable.material_symbols_cloud_lock,
        R.drawable.material_symbols_sync_alt,
        R.drawable.material_symbols_folder_open,
        R.drawable.material_symbols_replay
    )
    // 每个图标保留独立 Painter，避免不同尺寸共用同一份矢量缓存。
    val painters = List(24) { index ->
        key(index) {
            painterResource(id = iconResources[index % iconResources.size])
        }
    }
    val particles = remember {
        List(24) {
            val direction = Random.nextFloat() * (2f * PI.toFloat())
            val speed = 42f + Random.nextFloat() * 34f
            IntroFloatingIcon(
                velocityX = cos(direction) * speed,
                velocityY = sin(direction) * speed,
                size = 18f + Random.nextFloat() * 20f
            )
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current.density
    val hapticFeedback = LocalHapticFeedback.current
    val isInspection = LocalInspectionMode.current
    val animationEnabled = remember { ValueAnimator.areAnimatorsEnabled() && !isInspection }
    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val iconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.13f)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isResumed, animationEnabled, origin, canvasSize, density, cloudBounds) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@LaunchedEffect

        if (!animationEnabled) {
            // 系统关闭动画时直接展示静态图标，不播放震动。
            particles.forEachIndexed { index, particle ->
                val radius = iconRadius(
                    particle = particle,
                    density = density,
                    canvasSize = canvasSize
                )
                val distance = minOf(canvasSize.width, canvasSize.height) * (0.12f + (index % 4) * 0.08f)
                val direction = index * (2f * PI.toFloat() / particles.size)
                particle.centerX = (origin.x + cos(direction) * distance)
                    .coerceIn(radius, canvasSize.width - radius)
                particle.centerY = (origin.y + sin(direction) * distance)
                    .coerceIn(radius, canvasSize.height - radius)
                particle.isVisible = true
                particle.hasExitedCloud = true
            }
            resolveIconOverlaps(
                particles = particles,
                density = density,
                canvasSize = canvasSize,
                cloudBounds = cloudBounds
            )
            elapsedSeconds = 8f
        } else if (isResumed) {
            var lastFrame = withFrameNanos { it }
            while (isActive) {
                val frame = withFrameNanos { it }
                val deltaSeconds = ((frame - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
                val nextElapsedSeconds = elapsedSeconds + deltaSeconds
                var hasHapticEvent = false

                // 逐个从云中心生成，并根据实际速度更新位置。
                particles.forEachIndexed { index, particle ->
                    val spawnTime = (index + 1) * 0.1f
                    val radius = iconRadius(
                        particle = particle,
                        density = density,
                        canvasSize = canvasSize
                    )
                    if (!particle.isVisible && nextElapsedSeconds >= spawnTime) {
                        particle.centerX = origin.x.coerceIn(radius, canvasSize.width - radius)
                        particle.centerY = origin.y.coerceIn(radius, canvasSize.height - radius)
                        particle.isVisible = true
                        hasHapticEvent = true
                    }
                    if (particle.isVisible) {
                        val previousAge = (elapsedSeconds - spawnTime).coerceAtLeast(0f)
                        val movementSeconds = (nextElapsedSeconds - spawnTime).coerceAtLeast(0f) - previousAge
                        particle.centerX += particle.velocityX * density * movementSeconds
                        particle.centerY += particle.velocityY * density * movementSeconds
                        if (!particle.hasExitedCloud && !overlapsBounds(
                                particle = particle,
                                radius = radius,
                                bounds = cloudBounds
                            )
                        ) {
                            particle.hasExitedCloud = true
                        }
                        if (bounceFromScreenEdge(
                                particle = particle,
                                radius = radius,
                                canvasSize = canvasSize
                            )
                        ) {
                            hasHapticEvent = true
                        }
                    }
                }

                // 多轮分离同时处理图标、云和边界，减少连锁碰撞后的重叠。
                if (resolveIconOverlaps(
                        particles = particles,
                        density = density,
                        canvasSize = canvasSize,
                        cloudBounds = cloudBounds
                    )
                ) {
                    hasHapticEvent = true
                }
                if (hasHapticEvent) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                }

                elapsedSeconds = nextElapsedSeconds
                lastFrame = frame
            }
        }
    }

    Canvas(
        modifier = modifier.onSizeChanged { size -> canvasSize = size }
    ) {
        particles.forEachIndexed { index, particle ->
            val age = elapsedSeconds - (index + 1) * 0.1f
            if (particle.isVisible && age >= 0f) {
                val iconSize = particle.size.dp.toPx().coerceAtMost(minOf(size.width, size.height))
                val appearance = (age / 0.2f).coerceIn(0f, 1f)
                val drawnSize = iconSize * (0.65f + 0.35f * appearance)

                translate(
                    left = particle.centerX - drawnSize / 2f,
                    top = particle.centerY - drawnSize / 2f
                ) {
                    with(painters[index]) {
                        draw(
                            size = Size(
                                width = drawnSize,
                                height = drawnSize
                            ),
                            alpha = appearance,
                            colorFilter = ColorFilter.tint(color = iconColor)
                        )
                    }
                }
            }
        }
    }

}

private class IntroFloatingIcon(
    var velocityX: Float,
    var velocityY: Float,
    val size: Float
) {

    var centerX = 0f
    var centerY = 0f
    var isVisible = false
    var hasExitedCloud = false

}

private fun iconRadius(
    particle: IntroFloatingIcon,
    density: Float,
    canvasSize: IntSize
): Float {

    return (particle.size * density).coerceAtMost(
        minOf(canvasSize.width, canvasSize.height).toFloat()
    ) / 2f

}

private fun bounceFromScreenEdge(
    particle: IntroFloatingIcon,
    radius: Float,
    canvasSize: IntSize
): Boolean {

    var hasBounced = false
    val maxX = canvasSize.width - radius
    val maxY = canvasSize.height - radius

    if (particle.centerX < radius) {
        particle.centerX = radius
        if (particle.velocityX < 0f) hasBounced = true
        particle.velocityX = abs(particle.velocityX)
    } else if (particle.centerX > maxX) {
        particle.centerX = maxX
        if (particle.velocityX > 0f) hasBounced = true
        particle.velocityX = -abs(particle.velocityX)
    }
    if (particle.centerY < radius) {
        particle.centerY = radius
        if (particle.velocityY < 0f) hasBounced = true
        particle.velocityY = abs(particle.velocityY)
    } else if (particle.centerY > maxY) {
        particle.centerY = maxY
        if (particle.velocityY > 0f) hasBounced = true
        particle.velocityY = -abs(particle.velocityY)
    }

    return hasBounced

}

private fun resolveIconOverlaps(
    particles: List<IntroFloatingIcon>,
    density: Float,
    canvasSize: IntSize,
    cloudBounds: Rect
): Boolean {

    var hasEdgeImpact = false
    repeat(6) {
        particles.forEachIndexed { firstIndex, first ->
            if (!first.isVisible) return@forEachIndexed
            for (secondIndex in firstIndex + 1 until particles.size) {
                val second = particles[secondIndex]
                if (!second.isVisible) continue

                bounceFromIcon(
                    first = first,
                    firstRadius = iconRadius(
                        particle = first,
                        density = density,
                        canvasSize = canvasSize
                    ),
                    second = second,
                    secondRadius = iconRadius(
                        particle = second,
                        density = density,
                        canvasSize = canvasSize
                    )
                )
            }
        }

        particles.forEach { particle ->
            if (!particle.isVisible) return@forEach
            val radius = iconRadius(
                particle = particle,
                density = density,
                canvasSize = canvasSize
            )
            // 从云中发出时允许穿过；离开后不再进入云。
            if (particle.hasExitedCloud) {
                bounceFromBounds(
                    particle = particle,
                    radius = radius,
                    bounds = cloudBounds
                )
            }
            if (bounceFromScreenEdge(
                    particle = particle,
                    radius = radius,
                    canvasSize = canvasSize
                )
            ) {
                hasEdgeImpact = true
            }
        }
    }

    return hasEdgeImpact

}

private fun overlapsBounds(
    particle: IntroFloatingIcon,
    radius: Float,
    bounds: Rect
): Boolean {

    return bounds.width > 0f && bounds.height > 0f &&
        particle.centerX + radius > bounds.left && particle.centerX - radius < bounds.right &&
        particle.centerY + radius > bounds.top && particle.centerY - radius < bounds.bottom

}

private fun bounceFromBounds(
    particle: IntroFloatingIcon,
    radius: Float,
    bounds: Rect
) {

    if (!overlapsBounds(particle = particle, radius = radius, bounds = bounds)) return

    val left = particle.centerX + radius - bounds.left
    val right = bounds.right - particle.centerX + radius
    val top = particle.centerY + radius - bounds.top
    val bottom = bounds.bottom - particle.centerY + radius
    when (minOf(left, right, top, bottom)) {
        left -> {
            particle.centerX = bounds.left - radius
            if (particle.velocityX > 0f) particle.velocityX = -particle.velocityX
        }
        right -> {
            particle.centerX = bounds.right + radius
            if (particle.velocityX < 0f) particle.velocityX = -particle.velocityX
        }
        top -> {
            particle.centerY = bounds.top - radius
            if (particle.velocityY > 0f) particle.velocityY = -particle.velocityY
        }
        else -> {
            particle.centerY = bounds.bottom + radius
            if (particle.velocityY < 0f) particle.velocityY = -particle.velocityY
        }
    }

}

private fun bounceFromIcon(
    first: IntroFloatingIcon,
    firstRadius: Float,
    second: IntroFloatingIcon,
    secondRadius: Float
) {

    val deltaX = second.centerX - first.centerX
    val deltaY = second.centerY - first.centerY
    val minimumDistance = firstRadius + secondRadius
    val overlapX = minimumDistance - abs(deltaX)
    val overlapY = minimumDistance - abs(deltaY)
    if (overlapX <= 0f || overlapY <= 0f) return

    // 按图标的方形绘制范围分离，避免圆形碰撞区域漏掉四角重叠。
    if (overlapX < overlapY) {
        val direction = if (deltaX >= 0f) 1f else -1f
        val separation = (overlapX + 0.1f) / 2f
        first.centerX -= direction * separation
        second.centerX += direction * separation
        val relativeVelocity = (second.velocityX - first.velocityX) * direction
        if (relativeVelocity < 0f) {
            first.velocityX += relativeVelocity * direction
            second.velocityX -= relativeVelocity * direction
        }
    } else {
        val direction = if (deltaY >= 0f) 1f else -1f
        val separation = (overlapY + 0.1f) / 2f
        first.centerY -= direction * separation
        second.centerY += direction * separation
        val relativeVelocity = (second.velocityY - first.velocityY) * direction
        if (relativeVelocity < 0f) {
            first.velocityY += relativeVelocity * direction
            second.velocityY -= relativeVelocity * direction
        }
    }

}

