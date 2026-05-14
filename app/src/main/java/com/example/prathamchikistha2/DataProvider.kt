package com.example.prathamchikistha2

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning

object DataProvider {
    val emergencyCases = listOf(
        EmergencyCase(
            id = 1,
            titleEn = "Snake Bite",
            titleKn = "ಹಾವಿನ ಕಡಿತ",
            iconRes = android.R.drawable.ic_dialog_alert,
            steps = listOf(
                EmergencyStep("Keep the person calm.", "ವ್ಯಕ್ತಿಯನ್ನು ಶಾಂತವಾಗಿರಿಸಿ."),
                EmergencyStep("Keep the bitten area below the heart.", "ಕಚ್ಚಿದ ಭಾಗವನ್ನು ಹೃದಯಕ್ಕಿಂತ ಕೆಳಗೆ ಇರಿಸಿ."),
                EmergencyStep("Do not cut the wound.", "ಗಾಯವನ್ನು ಕತ್ತರಿಸಬೇಡಿ.", isDo = false),
                EmergencyStep("Do not try to suck out the venom.", "ವಿಷವನ್ನು ಹೀರುವ ಪ್ರಯತ್ನ ಮಾಡಬೇಡಿ.", isDo = false)
            )
        ),
        EmergencyCase(
            id = 2,
            titleEn = "Heart Attack",
            titleKn = "ಹೃದಯಾಘಾತ",
            iconRes = android.R.drawable.ic_dialog_info,
            steps = listOf(
                EmergencyStep("Call for help immediately.", "ತಕ್ಷಣ ಸಹಾಯಕ್ಕಾಗಿ ಕರೆ ಮಾಡಿ."),
                EmergencyStep("Make the person sit and rest.", "ವ್ಯಕ್ತಿಯನ್ನು ಕುಳಿತು ವಿಶ್ರಾಂತಿ ಪಡೆಯುವಂತೆ ಮಾಡಿ."),
                EmergencyStep("Loosen tight clothing.", "ಬಿಗಿಯಾದ ಬಟ್ಟೆಗಳನ್ನು ಸಡಿಲಗೊಳಿಸಿ.")
            )
        ),
        EmergencyCase(
            id = 3,
            titleEn = "Choking",
            titleKn = "ಉಸಿರುಗಟ್ಟುವಿಕೆ",
            iconRes = android.R.drawable.ic_menu_help,
            steps = listOf(
                EmergencyStep("Give 5 back blows.", "ಬೆನ್ನಿನ ಮೇಲೆ 5 ಬಾರಿ ಜೋರಾಗಿ ತಟ್ಟಿ."),
                EmergencyStep("Give 5 abdominal thrusts (Heimlich maneuver).", "ಹೊಟ್ಟೆಯ ಮೇಲೆ 5 ಬಾರಿ ಒತ್ತಡ ಹಾಕಿ (ಹೀಮ್ಲಿಚ್ ಕುಶಲತೆ).")
            )
        )
    )

    val hospitals = listOf(
        Hospital("City Hospital", "ಸಿಟಿ ಆಸ್ಪತ್ರೆ", "2.5 km", "080-1234567"),
        Hospital("Emergency Care Center", "ತುರ್ತು ಆರೈಕೆ ಕೇಂದ್ರ", "4.0 km", "080-7654321"),
        Hospital("Public Health Clinic", "ಸಾರ್ವಜನಿಕ ಆರೋಗ್ಯ ಚಿಕಿತ್ಸಾಲಯ", "5.2 km", "080-1122334")
    )
}
