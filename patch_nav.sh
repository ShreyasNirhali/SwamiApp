#!/bin/bash
sed -i 's/object AartiReading : Screen("aarti_reading\/{aartiId}", "आरती वाचन")/object AartiReading : Screen("aarti_reading\/{aartiId}", "आरती वाचन")\n    object StotraReading : Screen("stotra_reading\/{stotraId}", "स्तोत्र वाचन")/' app/src/main/java/com/example/ui/AppNavigation.kt

sed -i '/composable(Screen.StotraMantraSangrah.route)/i \        composable(\n            route = Screen.StotraReading.route,\n            arguments = listOf(navArgument("stotraId") { type = NavType.IntType })\n        ) { backStackEntry ->\n            val stotraId = backStackEntry.arguments?.getInt("stotraId") ?: 0\n            StotraReadingScreen(navController = navController, stotraId = stotraId)\n        }' app/src/main/java/com/example/ui/AppNavigation.kt
