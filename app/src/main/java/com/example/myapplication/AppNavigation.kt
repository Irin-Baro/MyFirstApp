package com.example.myapplication

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.domain.AppDomain

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = "app_list"
    ) {
        // Экран списка приложений
        composable("app_list") {
            AppListScreen(
                onAppClick = { app ->
                    // Передаем ID и ИМЯ в URL
                    navController.navigate("app_details/${app.id}?appName=${app.name}")
                }
            )
        }

        // Экран деталей приложения
        composable(
            route = "app_details/{appId}?appName={appName}",
            arguments = listOf(
                navArgument("appId") { type = NavType.StringType },
                navArgument("appName") { type = NavType.StringType; defaultValue = "Загрузка..." }
            )
        ) { backStackEntry ->
            val appId = backStackEntry.arguments?.getString("appId")
            val appName = backStackEntry.arguments?.getString("appName") ?: "Загрузка..."

            // Передаем реальное имя из URL
            AppDetailsScreen(
                app = AppDomain(appId ?: "", appName, "", ""),
                onBackClick = { navController.popBackStack() },
                onShareClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Посмотри это приложение: $appName")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Поделиться через…"))
                },
                onShowcaseAppClick = { clickedApp ->
                    navController.navigate("app_details/${clickedApp.id}?appName=${clickedApp.name}")
                }
            )
        }
    }
}