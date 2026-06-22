package com.cpunks.pizza.presentation.catalog.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cpunks.pizza.R
import com.cpunks.pizza.domain.model.PizzaSize
import com.cpunks.pizza.presentation.theme.Figtree
import com.cpunks.pizza.presentation.theme.InkBlack
import com.cpunks.pizza.presentation.theme.PureWhite

private const val CHIP_DP = 48
private const val CENTER_GAP_DP = 50
private const val MIDDLE_DROP_DP = 16

@Composable
fun SizeSelector(
    sizes: List<PizzaSize>,
    selected: PizzaSize,
    onSelect: (PizzaSize) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.banana_for_scale),
            contentDescription = "banana for scale",
            modifier = Modifier
                .size(width = 104.dp, height = 68.dp)
                .offset(y = (-14).dp),
        )

        Row(verticalAlignment = Alignment.Top) {
            sizes.forEachIndexed { index, size ->
                val isMiddle = index == 1
                SizeChip(
                    size = size,
                    isSelected = size == selected,
                    onClick = { onSelect(size) },
                    modifier = Modifier.offset(y = if (isMiddle) MIDDLE_DROP_DP.dp else 0.dp),
                )
                if (index != sizes.lastIndex) {
                    Box(Modifier.size(width = CENTER_GAP_DP.dp, height = 1.dp))
                }
            }
        }
    }
}

@Composable
private fun SizeChip(
    size: PizzaSize,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(if (isSelected) InkBlack else PureWhite, label = "chipBg")
    val fg by animateColorAsState(if (isSelected) PureWhite else InkBlack, label = "chipFg")
    val shape = CircleShape

    Box(
        modifier = modifier
            .size(CHIP_DP.dp)
            .then(if (!isSelected) Modifier.shadow(6.dp, shape, clip = false) else Modifier)
            .clip(shape)
            .background(bg)
            .then(if (isSelected) Modifier.border(2.dp, PureWhite, shape) else Modifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .semantics {
                this.selected = isSelected
                contentDescription = "Size ${size.label}"
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = size.label,
            color = fg,
            fontFamily = Figtree,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
        )
    }
}
