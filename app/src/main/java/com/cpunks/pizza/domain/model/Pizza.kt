package com.cpunks.pizza.domain.model

/** A pizza size with the relative scale used to animate the image when selected. */
enum class PizzaSize(val label: String, val scale: Float) {
    S("S", 0.78f),
    M("M", 0.90f),
    L("L", 1.0f);

    companion object {
        fun fromApi(raw: String?): PizzaSize? =
            entries.firstOrNull { it.label.equals(raw?.trim(), ignoreCase = true) }
    }
}

data class PizzaVariant(
    val size: PizzaSize,
    val price: Double,
)

data class Pizza(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val variants: List<PizzaVariant>,
    val defaultSize: PizzaSize,
) {
    fun priceFor(size: PizzaSize): Double =
        variants.firstOrNull { it.size == size }?.price
            ?: variants.firstOrNull()?.price
            ?: 0.0

    val availableSizes: List<PizzaSize> get() = variants.map { it.size }
}
