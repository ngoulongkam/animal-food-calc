package com.example.animal_food_calc.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.animal_food_calc.domain.AnimalType
import com.example.animal_food_calc.ui.calculation.CalculationScreen
import com.example.animal_food_calc.ui.food.FoodScreen
import com.example.animal_food_calc.ui.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val FOOD = "food"
    const val ANIMAL_ARG = "animal"
    const val CALCULATION = "calculation/{$ANIMAL_ARG}"
    fun calculation(animal: AnimalType) = "calculation/${animal.name}"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onDog = { navController.navigate(Routes.calculation(AnimalType.DOG)) },
                onCat = { navController.navigate(Routes.calculation(AnimalType.CAT)) },
                onFood = { navController.navigate(Routes.FOOD) },
            )
        }
        composable(Routes.FOOD) {
            FoodScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.CALCULATION,
            arguments = listOf(navArgument(Routes.ANIMAL_ARG) { type = NavType.StringType }),
        ) {
            CalculationScreen(onBack = { navController.popBackStack() })
        }
    }
}
