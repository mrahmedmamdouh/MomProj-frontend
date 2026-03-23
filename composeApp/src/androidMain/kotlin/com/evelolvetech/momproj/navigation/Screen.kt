package com.evelolvetech.momproj.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    @Serializable
    data object Splash : Screen()

    @Serializable
    data object Login : Screen()

    @Serializable
    data object MomRegistration : Screen()

    @Serializable
    data object DoctorRegistration : Screen()

    @Serializable
    data object Success : Screen()

    @Serializable
    data object MomProfile : Screen()

    @Serializable
    data object DoctorProfile : Screen()

    @Serializable
    data object MomDashboard : Screen()

    @Serializable
    data object DoctorDashboard : Screen()

    @Serializable
    data object Store : Screen()

    @Serializable
    data object Cart : Screen()

    @Serializable
    data object Sessions : Screen()

    @Serializable
    data object Persona : Screen()

    @Serializable
    data class LiveSession(val sessionId: String, val isDoctor: Boolean) : Screen()
}
