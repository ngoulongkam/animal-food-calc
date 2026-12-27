package com.example.animal_food_calc

import com.example.animal_food_calc.domain.Food
import com.example.animal_food_calc.ui.calculation.CalculationFormState
import com.example.animal_food_calc.ui.calculation.FoodEntry
import com.example.animal_food_calc.ui.calculation.SplitMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculationFormStateTest {
    private fun entry(id: String, value: String) = FoodEntry(Food(id, id, 3.0), value)

    private fun state(mode: SplitMode, meals: String, vararg values: String) = CalculationFormState(
        mealsPerDay = meals,
        splitMode = mode,
        foods = values.mapIndexed { i, v -> entry("f$i", v) },
    )

    @Test
    fun percentage_mustTotal100() {
        assertTrue(state(SplitMode.PERCENTAGE, "4", "75", "25").splitValid)
        assertFalse(state(SplitMode.PERCENTAGE, "4", "75", "20").splitValid)
    }

    @Test
    fun meals_mustTotalMealsPerDay() {
        assertTrue(state(SplitMode.MEALS, "4", "3", "1").splitValid)
        val bad = state(SplitMode.MEALS, "4", "3", "2")
        assertFalse(bad.splitValid)
        assertEquals("Meals must total 4 (currently 5).", bad.splitError)
    }

    @Test
    fun meals_needsMealsPerDayAndAtLeastOneMealEach() {
        assertEquals("Enter meals per day first.", state(SplitMode.MEALS, "", "3", "1").splitError)
        assertEquals("Each food needs at least 1 meal.", state(SplitMode.MEALS, "4", "4", "0").splitError)
    }

    @Test
    fun validSplitHasNoError() {
        assertNull(state(SplitMode.MEALS, "4", "3", "1").splitError)
    }
}
