package com.example.testfaceid

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.testfaceid.features.facescan.FaceScanScreen
import com.example.testfaceid.features.home.HomeScreen

object Routes {
    const val HOME_SCREEN = "home_screen"
    const val SCAN_SCREEN = "scan_screen"
}

@SuppressLint("UnrememberedGetBackStackEntry")
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME_SCREEN) {

        composable(Routes.HOME_SCREEN) {
            HomeScreen(navController = navController)
        }

        composable(Routes.SCAN_SCREEN) {
            FaceScanScreen()
        }
    }
}