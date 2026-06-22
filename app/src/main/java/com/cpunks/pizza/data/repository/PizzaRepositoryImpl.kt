package com.cpunks.pizza.data.repository

import com.cpunks.pizza.data.remote.PizzaApi
import com.cpunks.pizza.data.remote.dto.toDomain
import com.cpunks.pizza.domain.model.Pizza
import com.cpunks.pizza.domain.repository.PizzaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PizzaRepositoryImpl @Inject constructor(
    private val api: PizzaApi,
) : PizzaRepository {

    // cache so we hit the network once per session; mutex guards the first concurrent loads
    private val mutex = Mutex()
    @Volatile
    private var cache: List<Pizza>? = null

    override suspend fun getPizzas(): List<Pizza> {
        cache?.let { return it }
        return mutex.withLock {
            cache ?: withContext(Dispatchers.IO) {
                api.getPizzas().pizzas.map { it.toDomain() }
            }.also { cache = it }
        }
    }
}
