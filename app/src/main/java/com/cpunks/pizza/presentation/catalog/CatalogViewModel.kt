package com.cpunks.pizza.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cpunks.pizza.domain.model.PizzaSize
import com.cpunks.pizza.domain.usecase.GetPizzasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MIN_QTY = 1
private const val MAX_QTY = 20

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val getPizzas: GetPizzasUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = CatalogUiState.Loading
        viewModelScope.launch {
            runCatching { getPizzas() }
                .onSuccess { pizzas ->
                    if (pizzas.isEmpty()) {
                        _state.value = CatalogUiState.Error("No pizzas available right now.")
                    } else {
                        val selections = pizzas.associate {
                            it.id to PizzaSelection(it.defaultSize)
                        }
                        _state.value = CatalogUiState.Success(pizzas, selections)
                    }
                }
                .onFailure {
                    _state.value = CatalogUiState.Error(
                        "Couldn't load the menu. Check your connection and try again.",
                    )
                }
        }
    }

    fun selectSize(pizzaId: String, size: PizzaSize) = updateSelection(pizzaId) {
        it.copy(size = size)
    }

    fun increment(pizzaId: String) = updateSelection(pizzaId) {
        it.copy(quantity = (it.quantity + 1).coerceAtMost(MAX_QTY))
    }

    fun decrement(pizzaId: String) = updateSelection(pizzaId) {
        it.copy(quantity = (it.quantity - 1).coerceAtLeast(MIN_QTY))
    }

    private inline fun updateSelection(
        pizzaId: String,
        crossinline transform: (PizzaSelection) -> PizzaSelection,
    ) {
        _state.update { current ->
            if (current !is CatalogUiState.Success) return@update current
            val pizza = current.pizzas.firstOrNull { it.id == pizzaId } ?: return@update current
            val existing = current.selections[pizzaId] ?: PizzaSelection(pizza.defaultSize)
            current.copy(selections = current.selections + (pizzaId to transform(existing)))
        }
    }
}
