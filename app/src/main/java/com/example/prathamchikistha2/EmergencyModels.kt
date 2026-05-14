package com.example.prathamchikistha2

import androidx.annotation.DrawableRes

data class EmergencyCase(
    val id: Int,
    val titleEn: String,
    val titleKn: String,
    @DrawableRes val iconRes: Int,
    val steps: List<EmergencyStep>
)

data class EmergencyStep(
    val instructionEn: String,
    val instructionKn: String,
    val isDo: Boolean = true
)

data class Hospital(
    val nameEn: String,
    val nameKn: String,
    val distance: String,
    val contact: String
)

sealed class AppScreen {
    object Home : AppScreen()
    data class Details(val emergencyCase: EmergencyCase) : AppScreen()
    object Hospitals : AppScreen()
}
