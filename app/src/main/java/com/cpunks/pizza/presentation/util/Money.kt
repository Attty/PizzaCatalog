package com.cpunks.pizza.presentation.util

import java.util.Locale

/** Formats a price as US currency, e.g. 17.9 -> "$17.90". */
fun Double.asPrice(): String = String.format(Locale.US, "$%.2f", this)
