package com.example.wheathernew.data

import androidx.compose.runtime.internal.StabilityInferred
import java.util.concurrent.locks.Condition

data class WheatherModel(
    val city: String,
    val time: String,
    val currentTemp: String,
    val condition: String,
    val icon: String,
    val maxTemp: String,
    val minTemp: String,
    val hours: String
)
