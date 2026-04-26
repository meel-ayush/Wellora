package com.wellness.habitlog

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.wellness.habitlog.ui.screens.*
import com.wellness.habitlog.viewmodel.HabitViewModel

object Routes {
    const val SPLASH      = "splash"
    const val MAIN        = "main"
    const val HABIT_STATS = "habit_stats/{habitType}"
    const val ADD_EDIT    = "add_edit?habitId={habitId}&habitType={habitType}"
    const val DETAIL      = "detail/{habitId}"

    fun habitStats(type: String) = "habit_stats/$type"

    fun addEdit(habitId: Int? = null, habitType: String? = null) = buildString {
        append("add_edit?")
        if (habitId != null) append("habitId=$habitId")
        if (habitType != null) {
            if (habitId != null) append("&")
            append("habitType=$habitType")
        }
    }

    fun detail(habitId: Int) = "detail/$habitId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: HabitViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MAIN) {
            MainScreen(
                viewModel = viewModel,
                onCategoryClick = { type ->
                    navController.navigate(Routes.habitStats(type))
                },
                onQuickAddClick = {
                    navController.navigate(Routes.addEdit())
                }
            )
        }

        composable(
            route = Routes.HABIT_STATS,
            arguments = listOf(navArgument("habitType") { type = NavType.StringType })
        ) { backStackEntry ->
            val habitType = backStackEntry.arguments?.getString("habitType") ?: ""
            HabitStatsScreen(
                viewModel = viewModel,
                habitType = habitType,
                onBack = { navController.popBackStack() },
                onAddClick = { type -> navController.navigate(Routes.addEdit(habitType = type)) },
                onEntryClick = { id -> navController.navigate(Routes.detail(id)) }
            )
        }

        composable(
            route = Routes.ADD_EDIT,
            arguments = listOf(
                navArgument("habitId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("habitType") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val habitIdStr = backStackEntry.arguments?.getString("habitId")
            val habitId    = habitIdStr?.toIntOrNull()
            val habitType  = backStackEntry.arguments?.getString("habitType")

            AddEditScreen(
                viewModel = viewModel,
                habitId   = habitId,
                initialHabitType = habitType,
                onSaved   = { navController.popBackStack() },
                onBack    = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("habitId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments!!.getInt("habitId")
            DetailScreen(
                viewModel = viewModel,
                habitId   = habitId,
                onBack    = { navController.popBackStack() },
                onEdit    = { id ->
                    navController.navigate(Routes.addEdit(habitId = id))
                }
            )
        }
    }
}
