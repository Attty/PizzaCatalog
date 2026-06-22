package com.cpunks.pizza

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Application entry point. Hilt builds the DI graph here. */
@HiltAndroidApp
class PizzaApp : Application()
