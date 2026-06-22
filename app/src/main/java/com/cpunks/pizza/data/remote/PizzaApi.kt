package com.cpunks.pizza.data.remote

import com.cpunks.pizza.data.remote.dto.PizzaResponseDto
import retrofit2.http.GET

interface PizzaApi {

    @GET("api/pizzas")
    suspend fun getPizzas(): PizzaResponseDto

    companion object {
        const val BASE_URL = "https://oursongapp.com/"
    }
}
