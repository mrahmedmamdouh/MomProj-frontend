package com.evelolvetech.momproj.navigation

import androidx.navigation.NavController

class Navigator(private val navController: NavController) {

    fun navigateToSuccess() {
        navController.navigate(Screen.Success) {
            popUpTo(Screen.MomRegistration) { inclusive = true }
            popUpTo(Screen.DoctorRegistration) { inclusive = true }
        }
    }

    fun navigateToMomDashboard() {
        navController.navigate(Screen.MomDashboard) {
            popUpTo(Screen.Success) { inclusive = true }
            popUpTo(Screen.Login) { inclusive = true }
        }
    }

    fun navigateToDoctorDashboard() {
        navController.navigate(Screen.DoctorDashboard) {
            popUpTo(Screen.Success) { inclusive = true }
            popUpTo(Screen.Login) { inclusive = true }
        }
    }

    fun navigateToLogin() {
        navController.navigate(Screen.Login) {
            popUpTo(Screen.MomDashboard) { inclusive = true }
            popUpTo(Screen.DoctorDashboard) { inclusive = true }
        }
    }

    fun navigateToMomRegistration() {
        navController.navigate(Screen.MomRegistration)
    }

    fun navigateToDoctorRegistration() {
        navController.navigate(Screen.DoctorRegistration)
    }

    fun navigateToRegistration() {
        navController.navigate(Screen.MomRegistration)
    }

    fun navigateToMomProfile() {
        navController.navigate(Screen.MomProfile)
    }

    fun navigateToDoctorProfile() {
        navController.navigate(Screen.DoctorProfile)
    }

    fun navigateToStore() {
        navController.navigate(Screen.Store)
    }

    fun navigateToCart() {
        navController.navigate(Screen.Cart)
    }

    fun popBack(): Boolean {
        return navController.popBackStack()
    }

    fun popBackTo(screen: Screen, inclusive: Boolean = false): Boolean {
        return navController.popBackStack(screen, inclusive)
    }
}
