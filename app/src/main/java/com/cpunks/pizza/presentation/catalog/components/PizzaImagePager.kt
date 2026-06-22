package com.cpunks.pizza.presentation.catalog.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import coil.compose.AsyncImage
import com.cpunks.pizza.domain.model.Pizza
import kotlin.math.absoluteValue

@Composable
fun PizzaImagePager(
    pizzas: List<Pizza>,
    pagerState: PagerState,
    sizeScaleOf: (Pizza) -> Float,
    onImageClick: (Pizza) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 62.dp),
        pageSpacing = 0.dp,
        modifier = modifier.fillMaxWidth(),
    ) { page ->
        val pizza = pizzas[page % pizzas.size]
        val sizeScale = animateFloatAsState(
            targetValue = sizeScaleOf(pizza),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
            label = "sizeScale",
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AsyncImage(
                model = pizza.imageUrl,
                contentDescription = pizza.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val pageOffset = (
                            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            ).absoluteValue.coerceIn(0f, 1f)
                        val depth = 1f - pageOffset
                        val carousel = lerp(0.34f, 1f, depth)
                        val s = carousel * sizeScale.value
                        scaleX = s
                        scaleY = s
                        alpha = lerp(0.85f, 1f, depth)
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onImageClick(pizza) },
                    ),
            )
        }
    }
}
