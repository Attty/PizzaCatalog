package com.cpunks.pizza.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cpunks.pizza.domain.usecase.GetPizzasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// preloads the catalog while the splash animation runs
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getPizzas: GetPizzasUseCase,
) : ViewModel() {

    private val _dataSettled = MutableStateFlow(false)
    val dataSettled = _dataSettled.asStateFlow()

    init {
        preload()
    }

    private fun preload() {
        viewModelScope.launch {
            runCatching { getPizzas() }
            _dataSettled.value = true
        }
    }
}
