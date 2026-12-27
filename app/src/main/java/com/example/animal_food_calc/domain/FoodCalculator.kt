package com.example.animal_food_calc.domain

import javax.inject.Inject
import kotlin.math.ceil

interface FoodCalculator {
    fun calculate(
        weightKg: Double,
        activityLevel: ActivityLevel,
        mealsPerDay: Int,
        foods: List<SelectedFood>,
    ): CalculationResult
}

/** Formulas from SPEC.md section 2.4. Dog and Cat share them; only the activity multipliers differ. */
abstract class RerFoodCalculator : FoodCalculator {

    override fun calculate(
        weightKg: Double,
        activityLevel: ActivityLevel,
        mealsPerDay: Int,
        foods: List<SelectedFood>,
    ): CalculationResult {
        val rer = 30 * weightKg + 70
        val dailyEnergy = rer * activityLevel.multiplier
        val amounts = foods.map { selected ->
            val mealCount = selected.meals ?: mealsPerDay
            val gramsPerDay = dailyEnergy / selected.food.kcalPerGram * (selected.percentage / 100)
            FoodAmount(
                foodName = selected.food.name,
                percentage = selected.percentage,
                gramsPerDay = roundUp(gramsPerDay),
                gramsPerMeal = roundUp(gramsPerDay / mealCount),
                meals = mealCount,
                splitByMeals = selected.meals != null,
            )
        }
        return CalculationResult(weightKg, activityLevel, mealsPerDay, rer, dailyEnergy, amounts)
    }

    // The small tolerance stops floating point noise (e.g. 20.000000000001) rounding up an extra gram.
    private fun roundUp(value: Double): Int = ceil(value - 1e-9).toInt()
}

class DogFoodCalculator @Inject constructor() : RerFoodCalculator()

class CatFoodCalculator @Inject constructor() : RerFoodCalculator()
