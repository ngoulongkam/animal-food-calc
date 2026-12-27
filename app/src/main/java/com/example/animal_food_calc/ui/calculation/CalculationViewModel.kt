package com.example.animal_food_calc.ui.calculation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.animal_food_calc.data.CalculationRepository
import com.example.animal_food_calc.data.FoodRepository
import com.example.animal_food_calc.domain.ActivityLevel
import com.example.animal_food_calc.domain.AnimalType
import com.example.animal_food_calc.domain.CalculationResult
import com.example.animal_food_calc.domain.CatFoodCalculator
import com.example.animal_food_calc.domain.DogFoodCalculator
import com.example.animal_food_calc.domain.Food
import com.example.animal_food_calc.domain.FoodCalculator
import com.example.animal_food_calc.domain.SelectedFood
import com.example.animal_food_calc.ui.common.format
import com.example.animal_food_calc.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlin.math.abs

/** How the day is shared between the foods. */
enum class SplitMode(val label: String) {
    PERCENTAGE("Percentage"),
    MEALS("Meals"),
}

/** A food added to the calculation. [value] is a percentage or a number of meals, depending on the [SplitMode]. */
data class FoodEntry(val food: Food, val value: String)

data class CalculationFormState(
    val weight: String = "",
    val activityLevel: ActivityLevel? = null,
    val mealsPerDay: String = "",
    val splitMode: SplitMode = SplitMode.PERCENTAGE,
    val foods: List<FoodEntry> = emptyList(),
    val result: CalculationResult? = null,
) {
    val weightValue: Double? get() = weight.toDoubleOrNull()?.takeIf { it > 0 }
    val mealsValue: Int? get() = mealsPerDay.toIntOrNull()?.takeIf { it >= 1 }

    /** Sum of the food values: percentages or meals, depending on the mode. */
    val splitTotal: Double get() = foods.sumOf { it.value.toDoubleOrNull() ?: 0.0 }

    /** What the food values must add up to: 100 (percentage) or the meals per day (meals). Null if not known yet. */
    val splitTarget: Double?
        get() = when (splitMode) {
            SplitMode.PERCENTAGE -> 100.0
            SplitMode.MEALS -> mealsValue?.toDouble()
        }

    val splitValid: Boolean
        get() {
            val target = splitTarget ?: return false
            if (foods.isEmpty()) return false
            val valuesOk = foods.all {
                when (splitMode) {
                    SplitMode.PERCENTAGE -> it.value.toDoubleOrNull() != null
                    SplitMode.MEALS -> (it.value.toIntOrNull() ?: 0) >= 1
                }
            }
            return valuesOk && abs(splitTotal - target) < 0.001
        }

    /** Message shown under the food list while the split is not valid, or null. */
    val splitError: String?
        get() {
            if (foods.isEmpty() || splitValid) return null
            return when (splitMode) {
                SplitMode.PERCENTAGE -> "Percentages must total 100 (currently ${splitTotal.format()})."
                SplitMode.MEALS ->
                    if (mealsValue == null) "Enter meals per day first."
                    else if (foods.any { (it.value.toIntOrNull() ?: 0) < 1 }) "Each food needs at least 1 meal."
                    else "Meals must total $mealsValue (currently ${splitTotal.format()})."
            }
        }

    val canCalculate: Boolean
        get() = weightValue != null && activityLevel != null && mealsValue != null && splitValid
}

@HiltViewModel
class CalculationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    foodRepository: FoodRepository,
    private val calculationRepository: CalculationRepository,
    dogCalculator: DogFoodCalculator,
    catCalculator: CatFoodCalculator,
) : ViewModel() {

    val animal: AnimalType = AnimalType.valueOf(checkNotNull(savedStateHandle[Routes.ANIMAL_ARG]))

    private val calculator: FoodCalculator = when (animal) {
        AnimalType.DOG -> dogCalculator
        AnimalType.CAT -> catCalculator
    }

    /** Only the foods saved for this animal are offered. */
    val savedFoods: StateFlow<List<Food>> = foodRepository.foods(animal)

    private val _state = MutableStateFlow(CalculationFormState(result = calculationRepository.getLastResult(animal)))
    val state: StateFlow<CalculationFormState> = _state.asStateFlow()

    fun onWeightChange(value: String) = _state.update { it.copy(weight = value) }

    fun onActivityChange(level: ActivityLevel) = _state.update { it.copy(activityLevel = level) }

    fun onMealsChange(value: String) = _state.update { it.copy(mealsPerDay = value) }

    fun onSplitModeChange(mode: SplitMode) = _state.update { s ->
        if (s.splitMode == mode) s else s.copy(splitMode = mode, foods = withDefaultValues(s.foods, mode, s.mealsValue))
    }

    /** The first food defaults to everything (100% or all the meals); later foods default to what is left. */
    fun addFood(food: Food) = _state.update { s ->
        if (s.foods.any { it.food.id == food.id }) return@update s
        s.copy(foods = withDefaultValues(s.foods + FoodEntry(food, ""), s.splitMode, s.mealsValue, keepFirst = s.foods.size))
    }

    fun removeFood(foodId: String) = _state.update { s ->
        s.copy(foods = s.foods.filterNot { it.food.id == foodId })
    }

    fun onValueChange(foodId: String, value: String) = _state.update { s ->
        s.copy(foods = s.foods.map { if (it.food.id == foodId) it.copy(value = value) else it })
    }

    /**
     * Fills in default values in order: each food gets what is left of the target.
     * The first [keepFirst] entries keep the values they already have.
     */
    private fun withDefaultValues(
        foods: List<FoodEntry>,
        mode: SplitMode,
        mealsPerDay: Int?,
        keepFirst: Int = 0,
    ): List<FoodEntry> {
        val target = if (mode == SplitMode.PERCENTAGE) 100.0 else mealsPerDay?.toDouble()
        var used = foods.take(keepFirst).sumOf { it.value.toDoubleOrNull() ?: 0.0 }
        return foods.mapIndexed { index, entry ->
            if (index < keepFirst) return@mapIndexed entry
            val left = if (target == null) null else (target - used).coerceAtLeast(0.0)
            used += left ?: 0.0
            entry.copy(value = left?.format() ?: "")
        }
    }

    fun calculate() {
        val s = _state.value
        if (!s.canCalculate) return
        val result = calculator.calculate(
            weightKg = s.weightValue!!,
            activityLevel = s.activityLevel!!,
            mealsPerDay = s.mealsValue!!,
            foods = s.foods.map { entry ->
                when (s.splitMode) {
                    SplitMode.PERCENTAGE -> SelectedFood(entry.food, entry.value.toDouble())
                    SplitMode.MEALS -> {
                        val meals = entry.value.toInt()
                        SelectedFood(entry.food, meals.toDouble() / s.mealsValue!! * 100, meals)
                    }
                }
            },
        )
        calculationRepository.saveResult(animal, result)
        _state.update { it.copy(result = result) }
    }
}
