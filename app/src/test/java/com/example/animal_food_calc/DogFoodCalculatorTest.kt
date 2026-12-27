package com.example.animal_food_calc

import com.example.animal_food_calc.domain.ActivityLevel
import com.example.animal_food_calc.domain.AnimalType
import com.example.animal_food_calc.domain.CatFoodCalculator
import com.example.animal_food_calc.domain.DogFoodCalculator
import com.example.animal_food_calc.domain.Food
import com.example.animal_food_calc.domain.SelectedFood
import org.junit.Assert.assertEquals
import org.junit.Test

class DogFoodCalculatorTest {
    private val calculator = DogFoodCalculator()
    private val food1 = Food("1", "Food 1", 3.256)
    private val food2 = Food("2", "Food 2", 3.16)

    @Test
    fun singleFood_matchesSpecExample() {
        val r = calculator.calculate(5.0, ActivityLevel.LESS_ACTIVE, 2, listOf(SelectedFood(food1, 100.0)))
        assertEquals(220.0, r.rer, 1e-9)
        assertEquals(308.0, r.dailyEnergy, 1e-9)
        assertEquals(95, r.foods[0].gramsPerDay)
        assertEquals(48, r.foods[0].gramsPerMeal)
    }

    @Test
    fun twoFoods_matchesSpecExample() {
        val r = calculator.calculate(
            5.0, ActivityLevel.LESS_ACTIVE, 1,
            listOf(SelectedFood(food1, 80.0), SelectedFood(food2, 20.0)),
        )
        assertEquals(76, r.foods[0].gramsPerDay)
        assertEquals(20, r.foods[1].gramsPerDay)
    }

    @Test
    fun splitByPercentageAndByMeals_matchSpecExample() {
        val a = Food("a", "Food A", 4.4)
        val b = Food("b", "Food B", 4.9)
        // 4 meals per day, 308 kcal/day (5 kg, Less Active)
        val byPercent = calculator.calculate(
            5.0, ActivityLevel.LESS_ACTIVE, 4,
            listOf(SelectedFood(a, 75.0), SelectedFood(b, 25.0)),
        )
        assertEquals(listOf(53, 16), byPercent.foods.map { it.gramsPerDay })
        assertEquals(listOf(14, 4), byPercent.foods.map { it.gramsPerMeal })
        assertEquals(listOf(4, 4), byPercent.foods.map { it.meals })

        val byMeals = calculator.calculate(
            5.0, ActivityLevel.LESS_ACTIVE, 4,
            listOf(SelectedFood(a, 75.0, meals = 3), SelectedFood(b, 25.0, meals = 1)),
        )
        assertEquals(listOf(53, 16), byMeals.foods.map { it.gramsPerDay })
        assertEquals(listOf(18, 16), byMeals.foods.map { it.gramsPerMeal })
        assertEquals(listOf(3, 1), byMeals.foods.map { it.meals })
    }

    @Test
    fun activityMultipliers() {
        assertEquals(
            listOf(1.8, 1.4, 1.2, 1.0),
            AnimalType.DOG.activityLevels.map { it.multiplier },
        )
        assertEquals(
            listOf("Active", "Less Active", "Weight Maintain", "Weight Loss"),
            AnimalType.DOG.activityLevels.map { it.label },
        )
    }

    @Test
    fun catActivityLevels() {
        assertEquals(
            listOf("Adult Entire cats", "Neutered Adult", "Weight Maintain", "Weight Loss"),
            AnimalType.CAT.activityLevels.map { it.label },
        )
        assertEquals(
            listOf(1.4, 1.2, 1.0, 0.8),
            AnimalType.CAT.activityLevels.map { it.multiplier },
        )
    }

    @Test
    fun cat_matchesSpecExample() {
        val food = Food("3", "Cat food", 4.0)
        val r = CatFoodCalculator().calculate(4.0, ActivityLevel.CAT_NEUTERED_ADULT, 2, listOf(SelectedFood(food, 100.0)))
        assertEquals(190.0, r.rer, 1e-9)
        assertEquals(228.0, r.dailyEnergy, 1e-9)
        assertEquals(57, r.foods[0].gramsPerDay)
        assertEquals(29, r.foods[0].gramsPerMeal)
    }
}
