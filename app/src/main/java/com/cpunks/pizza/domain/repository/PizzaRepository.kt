package com.cpunks.pizza.domain.repository

import com.cpunks.pizza.domain.model.Pizza

interface PizzaRepository {
    /** Fetches the pizza catalog from the remote source. */
    suspend fun getPizzas(): List<Pizza>
}
