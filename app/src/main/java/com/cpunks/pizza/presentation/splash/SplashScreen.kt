package com.cpunks.pizza.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cpunks.pizza.R
import com.cpunks.pizza.presentation.theme.PureWhite
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private const val SLICE_COUNT = 8
private const val FLY_STAGGER_MS = 110
private const val FLY_MS = 900
private const val SPIN_MS = 4200
private const val MIN_SPLASH_MS = 3600L
private const val GAP_DEG = 4f
private const val EXPLODE_DP = 6f
private const val START_FLY_DP = 700f
private const val STAGE_DP = 240

private val SPLASH_PIZZAS = listOf(
    R.drawable.splash_pizza_pepperoni,
    R.drawable.splash_pizza_midnight,
    R.drawable.splash_pizza_shrimp,
)

@Composable
fun SplashScreen(
    onReady: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val dataSettled by viewModel.dataSettled.collectAsStateWithLifecycle()

    val slices = remember { List(SLICE_COUNT) { Animatable(0f) } }
    val spin = remember { Animatable(0f) }
    var animationDone by remember { mutableStateOf(false) }
    var minTimePassed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        coroutineScope {
            slices.forEachIndexed { index, anim ->
                launch {
                    anim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = FLY_MS,
                            delayMillis = index * FLY_STAGGER_MS,
                            easing = FastOutSlowInEasing,
                        ),
                    )
                }
            }
        }
        animationDone = true
    }

    LaunchedEffect(animationDone) {
        if (animationDone) {
            while (true) {
                spin.animateTo(
                    targetValue = spin.value + 360f,
                    animationSpec = tween(durationMillis = SPIN_MS, easing = LinearEasing),
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(MIN_SPLASH_MS)
        minTimePassed = true
    }
    LaunchedEffect(animationDone, dataSettled, minTimePassed) {
        if (animationDone && dataSettled && minTimePassed) onReady()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(STAGE_DP.dp)
                .graphicsLayer { rotationZ = spin.value },
            contentAlignment = Alignment.Center,
        ) {
            slices.forEachIndexed { index, anim ->
                PizzaWedge(
                    anim = anim,
                    index = index,
                    imageRes = SPLASH_PIZZAS[index % SPLASH_PIZZAS.size],
                )
            }
        }
    }
}

@Composable
private fun PizzaWedge(
    anim: Animatable<Float, *>,
    index: Int,
    imageRes: Int,
) {
    val sweep = 360f / SLICE_COUNT - GAP_DEG
    val startAngle = -90f + index * (360f / SLICE_COUNT) + GAP_DEG / 2f
    val midRad = Math.toRadians((startAngle + sweep / 2f).toDouble())
    val dirX = cos(midRad).toFloat()
    val dirY = sin(midRad).toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val dist = lerp(START_FLY_DP.dp.toPx(), EXPLODE_DP.dp.toPx(), anim.value)
                translationX = dirX * dist
                translationY = dirY * dist
            }
            .clip(WedgeShape(startAngle, sweep)),
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private class WedgeShape(
    private val startAngleDeg: Float,
    private val sweepDeg: Float,
) : Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val path = Path().apply {
            moveTo(cx, cy)
            arcTo(
                rect = Rect(Offset(cx - radius, cy - radius), Offset(cx + radius, cy + radius)),
                startAngleDegrees = startAngleDeg,
                sweepAngleDegrees = sweepDeg,
                forceMoveTo = false,
            )
            close()
        }
        return Outline.Generic(path)
    }
}
