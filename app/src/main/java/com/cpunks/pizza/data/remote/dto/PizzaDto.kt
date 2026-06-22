package com.cpunks.pizza.data.remote.dto

import com.cpunks.pizza.domain.model.Pizza
import com.cpunks.pizza.domain.model.PizzaSize
import com.cpunks.pizza.domain.model.PizzaVariant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Root response of GET /api/pizzas. */
@Serializable
data class PizzaResponseDto(
    val pizzas: List<PizzaDto> = emptyList(),
)

@Serializable
data class PizzaDto(
    val id: String,
    val name: String,
    val description: String,
    @SerialName("image_url") val imageUrl: String,
    val variants: List<VariantDto> = emptyList(),
    @SerialName("default_size") val defaultSize: String? = null,
)

@Serializable
data class VariantDto(
    val size: String,
    val price: Double,
)

/** Maps the network DTO into a clean domain model, dropping unparsable variants. */
fun PizzaDto.toDomain(): Pizza {
    val mappedVariants = variants.mapNotNull { dto ->
        val size = PizzaSize.fromApi(dto.size) ?: return@mapNotNull null
        PizzaVariant(size = size, price = dto.price)
    }.sortedBy { it.size.ordinal }

    val default = PizzaSize.fromApi(defaultSize)
        ?: mappedVariants.getOrNull(mappedVariants.size / 2)?.size
        ?: PizzaSize.M

    return Pizza(
        id = id,
        name = name,
        description = description,
        imageUrl = imageUrl,
        variants = mappedVariants,
        defaultSize = default,
    )
}
