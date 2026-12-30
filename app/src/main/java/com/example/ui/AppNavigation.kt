package com.example.ui

import android.app.Activity
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.ui.screens.*
import com.example.utils.SettingsManager

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    object Home : Screen("home", "मुख्यपृष्ठ", Icons.Filled.Home)
    
    // Sub-screens
    object CharitraSaramrut : Screen("charitra_saramrut", "श्री स्वामी चरित्र सारामृत")
    object CharitraReading : Screen("charitra_reading/{adhyayIndex}", "वाचन")
    object AartiSangrah : Screen("aarti_sangrah", "स्वामी आरती संग्रह")
    object AartiReading : Screen("aarti_reading/{aartiId}", "आरती वाचन")
    object StotraReading : Screen("stotra_reading/{stotraId}", "स्तोत्र वाचन")
    object StotraMantraSangrah : Screen("stotra_mantra_sangrah", "स्तोत्र आणि मंत्र संग्रह")
    object ParayanPaddhati : Screen("parayan_paddhati", "पारायण पद्धती")
    object Japamala : Screen("japamala", "जपमाळ")
    object Falshruti : Screen("falshruti", "फलश्रुती")
    object SwaminVishayiMahiti : Screen("swamin_vishayi_mahiti", "स्वामींविषयी माहिती")
    object AboutUs : Screen("about_us", "आमच्याबद्दल")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // These screens have a dark header in both themes, so they need light status bar icons.
    val route = navController.currentBackStackEntryAsState().value?.destination?.route
    val view = LocalView.current
    val context = LocalContext.current
    val darkMode by remember { SettingsManager.getInstance(context) }.darkMode.collectAsState()
    LaunchedEffect(route, darkMode) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val darkHeader = route == null || route == Screen.Home.route || route == Screen.Japamala.route
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkMode && !darkHeader
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        
        // Sub-screens
        composable(Screen.CharitraSaramrut.route) { CharitraSaramrutScreen(navController = navController) }
        composable(
            route = Screen.CharitraReading.route,
            arguments = listOf(navArgument("adhyayIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val adhyayIndex = backStackEntry.arguments?.getInt("adhyayIndex") ?: 0
            CharitraReadingScreen(navController = navController, adhyayIndex = adhyayIndex)
        }
        composable(Screen.AartiSangrah.route) { AartiSangrahScreen(navController = navController) }
        composable(
            route = Screen.AartiReading.route,
            arguments = listOf(navArgument("aartiId") { type = NavType.IntType })
        ) { backStackEntry ->
            val aartiId = backStackEntry.arguments?.getInt("aartiId") ?: 0
            AartiReadingScreen(navController = navController, aartiId = aartiId)
        }
        composable(
            route = Screen.StotraReading.route,
            arguments = listOf(navArgument("stotraId") { type = NavType.IntType })
        ) { backStackEntry ->
            val stotraId = backStackEntry.arguments?.getInt("stotraId") ?: 0
            StotraReadingScreen(navController = navController, stotraId = stotraId)
        }
        composable(Screen.StotraMantraSangrah.route) { StotraMantraSangrahScreen(navController = navController) }
        composable(Screen.ParayanPaddhati.route) { ParayanPaddhatiScreen(navController = navController) }
        composable(Screen.Japamala.route) { JapamalaScreen(navController = navController) }
        composable(Screen.Falshruti.route) { FalshrutiScreen(navController = navController) }
        composable(Screen.SwaminVishayiMahiti.route) { SwaminVishayiMahitiScreen(navController = navController) }
        composable(Screen.AboutUs.route) { AboutUsScreen(navController = navController) }
    }
}
