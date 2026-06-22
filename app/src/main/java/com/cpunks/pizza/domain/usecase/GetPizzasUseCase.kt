package com.cpunks.pizza.domain.usecase

import com.cpunks.pizza.domain.model.Pizza
import com.cpunks.pizza.domain.repository.PizzaRepository
import javax.inject.Inject

/** Returns the catalog, keeping only pizzas that actually have purchasable variants. */
class GetPizzasUseCase @Inject constructor(
    private val repository: PizzaRepository,
) {
    suspend operator fun invoke(): List<Pizza> =
        repository.getPizzas().filter { it.variants.isNotEmpty() }
}
