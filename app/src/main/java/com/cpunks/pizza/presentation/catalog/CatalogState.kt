package com.cpunks.pizza.presentation.catalog

import com.cpunks.pizza.domain.model.Pizza
import com.cpunks.pizza.domain.model.PizzaSize

/** Per-pizza user choices that drive price and total. */
data class PizzaSelection(
    val size: PizzaSize,
    val quantity: Int = 1,
)

sealed interface CatalogUiState {
    data object Loading : CatalogUiState

    data class Error(val message: String) : CatalogUiState

    data class Success(
        val pizzas: List<Pizza>,
        val selections: Map<String, PizzaSelection>,
    ) : CatalogUiState {
        fun selectionFor(pizza: Pizza): PizzaSelection =
            selections[pizza.id] ?: PizzaSelection(pizza.defaultSize)
    }
}
