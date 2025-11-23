package com.coursecampus.doubletaptolike


import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt


@Composable
fun DoubleTapLikeScreen(
    modifier: Modifier = Modifier,
    heartSizeDp: Int = 100
) {
    // state list of hearts currently animating
    val hearts = remember { mutableStateListOf<HeartModel>() }
    val idGenerator = remember { AtomicLong(0L) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color = androidx.compose.ui.graphics.Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        // offset is in local pixels (x,y) relative to this Box
                        val id = idGenerator.incrementAndGet()
                        hearts += HeartModel(id = id, pos = offset)
                    }
                )
            }
    ) {
        // You can put video/background content here (e.g., VideoPlayer composable)
        // Example center text (optional)
        // Text("Double-tap anywhere", color = Color.White, modifier = Modifier.align(Alignment.Center))

        // Show a HeartItem for each heart in the list
        hearts.forEach { heart ->
            HeartItem(
                heart = heart,
                sizeDp = heartSizeDp.dp,
                onAnimationEnd = { id -> hearts.removeAll { it.id == id } }
            )
        }
    }
}

@Composable
private fun HeartItem(
    heart: HeartModel,
    sizeDp: androidx.compose.ui.unit.Dp,
    onAnimationEnd: (Long) -> Unit
) {
    // We need heart size in px to offset the composable so the center of the heart is at tapped point
    val density = LocalDensity.current
    val sizePx = with(density) { sizeDp.toPx() }

    // Animatables for scale and alpha
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) } // optional small rotation

    // Start the animation when this composable enters composition
    LaunchedEffect(heart.id) {
        // pop (0f -> 1.4f), settle back to 1f, wait, then fade out
        // timing values can be adjusted
        scale.animateTo(
            targetValue = 1.4f,
            animationSpec = tween(durationMillis = 200)
        )
        scale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 100)
        )
        // optional: a little rotation for more "life"
        rotation.animateTo(8f, animationSpec = tween(120))
        rotation.animateTo(0f, animationSpec = tween(120))

        // keep visible briefly
        delay(300)

        // fade out
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 300)
        )

        // notify parent to remove heart from list
        onAnimationEnd(heart.id)
    }

    // Place the heart exactly at tapped coordinates, subtracting half size to center it
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // offset expects integer pixels when providing IntOffset via lambda
        Box(
            modifier = Modifier
                .size(sizeDp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                    rotationZ = rotation.value
                }
                .offset {
                    IntOffset(
                        x = (heart.pos.x - sizePx / 2f).roundToInt(),
                        y = (heart.pos.y - sizePx / 2f).roundToInt()
                    )
                }
        ) {
            // Heart icon — you can replace with an Image or custom vector
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Like",
                tint = androidx.compose.ui.graphics.Color.Red,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
