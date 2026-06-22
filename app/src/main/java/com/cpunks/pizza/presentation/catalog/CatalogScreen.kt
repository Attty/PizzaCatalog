package com.cpunks.pizza.presentation.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cpunks.pizza.domain.model.PizzaSize
import com.cpunks.pizza.presentation.catalog.components.AddButton
import com.cpunks.pizza.presentation.catalog.components.PizzaImagePager
import com.cpunks.pizza.presentation.catalog.components.QuantitySelector
import com.cpunks.pizza.presentation.catalog.components.RoundIconButton
import com.cpunks.pizza.presentation.catalog.components.SizeSelector
import com.cpunks.pizza.presentation.theme.InkBlack
import com.cpunks.pizza.presentation.theme.Peach
import com.cpunks.pizza.presentation.util.asPrice
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.sqrt

private const val PEACH_FRACTION = 0.64f

@Composable
fun CatalogScreen(
    onOpenDetail: (imageUrl: String, name: String) -> Unit,
    viewModel: CatalogViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        when (val s = state) {
            is CatalogUiState.Loading -> LoadingState()
            is CatalogUiState.Error -> ErrorState(message = s.message, onRetry = viewModel::load)
            is CatalogUiState.Success -> CatalogContent(
                state = s,
                onSelectSize = viewModel::selectSize,
                onIncrement = viewModel::increment,
                onDecrement = viewModel::decrement,
                onOpenDetail = onOpenDetail,
                onAddToCart = {
                    scope.launch { snackbarHostState.showSnackbar("Added to cart (demo)") }
                },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars),
        )
    }
}

@Composable
private fun CatalogContent(
    state: CatalogUiState.Success,
    onSelectSize: (String, PizzaSize) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onOpenDetail: (String, String) -> Unit,
    onAddToCart: () -> Unit,
) {
    val pizzas = state.pizzas
    val realCount = pizzas.size
    // endless carousel: big virtual page count mapped onto real pizzas via modulo
    val pagerState = rememberPagerState(
        initialPage = (Int.MAX_VALUE / 2 / realCount) * realCount,
        pageCount = { Int.MAX_VALUE },
    )
    val currentIndex = pagerState.currentPage % realCount
    val current = pizzas[currentIndex]
    val selection = state.selectionFor(current)
    val total = current.priceFor(selection.size) * selection.quantity

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ---------- Peach zone (header + pizza carousel) ----------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(PEACH_FRACTION),
            ) {
                PeachCurveBackground(modifier = Modifier.fillMaxSize())

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(10.dp))
                    Header(title = current.name)
                    PizzaImagePager(
                        pizzas = pizzas,
                        pagerState = pagerState,
                        sizeScaleOf = { pizza -> state.selectionFor(pizza).size.scale },
                        onImageClick = { pizza -> onOpenDetail(pizza.imageUrl, pizza.name) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
            }

            // ---------- White zone (description + order line) ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - PEACH_FRACTION)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(34.dp))

                AnimatedContent(
                    targetState = current.description,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "description",
                ) { description ->
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkBlack,
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    QuantitySelector(
                        quantity = selection.quantity,
                        onDecrement = { onDecrement(current.id) },
                        onIncrement = { onIncrement(current.id) },
                    )
                    Text(
                        text = total.asPrice(),
                        style = MaterialTheme.typography.titleLarge,
                        color = InkBlack,
                    )
                    AddButton(onClick = onAddToCart)
                }

                Spacer(Modifier.height(16.dp))
                PageIndicator(count = pizzas.size, currentPage = currentIndex)
                Spacer(Modifier.height(12.dp))
            }
        }

        // ---------- Size chips overlapping the seam ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(PEACH_FRACTION),
            contentAlignment = Alignment.BottomCenter,
        ) {
            SizeSelector(
                sizes = current.availableSizes,
                selected = selection.size,
                onSelect = { onSelectSize(current.id, it) },
                modifier = Modifier.offset(y = 30.dp),
            )
        }
    }
}

@Composable
private fun Header(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton(icon = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Pizzas",
                style = MaterialTheme.typography.labelSmall,
                color = InkBlack,
            )
            Spacer(Modifier.height(2.dp))
            AnimatedContent(
                targetState = title,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "title",
            ) { name ->
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkBlack,
                    textAlign = TextAlign.Center,
                )
            }
        }
        RoundIconButton(icon = Icons.Rounded.FavoriteBorder, contentDescription = "Like")
    }
}

@Composable
private fun PeachCurveBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = 0.809f * w
        val half = w / 2f
        val chord = sqrt(r * r - half * half)   // vertical distance from circle centre to the edge points
        val sagitta = r - chord                  // curve depth (edge -> centre)
        val edgeY = h - sagitta                  // y where the curve meets the side edges
        val cyc = h - r                          // circle centre y (lowest point of circle at y = h)

        val startDeg = Math.toDegrees(atan2((edgeY - cyc).toDouble(), (0f - half).toDouble())).toFloat()
        val endDeg = Math.toDegrees(atan2((edgeY - cyc).toDouble(), (w - half).toDouble())).toFloat()

        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(0f, edgeY)
            arcTo(
                rect = Rect(Offset(half - r, cyc - r), Size(r * 2f, r * 2f)),
                startAngleDegrees = startDeg,
                sweepAngleDegrees = endDeg - startDeg,
                forceMoveTo = false,
            )
            lineTo(w, 0f)
            close()
        }
        drawPath(path, Peach)
    }
}

@Composable
private fun PageIndicator(count: Int, currentPage: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(if (selected) 22.dp else 8.dp, label = "dotWidth")
            val color by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary else Peach,
                label = "dotColor",
            )
            Box(
                modifier = Modifier
                    .size(width = width, height = 8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = InkBlack,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) { Text("Retry") }
        }
    }
}
