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

/** A food added to the calculation, with its percentage as typed by the user. */
data class FoodEntry(val food: Food, val percentage: String)

data class CalculationFormState(
    val weight: String = "",
    val activityLevel: ActivityLevel? = null,
    val mealsPerDay: String = "",
    val foods: List<FoodEntry> = emptyList(),
    val result: CalculationResult? = null,
) {
    val weightValue: Double? get() = weight.toDoubleOrNull()?.takeIf { it > 0 }
    val mealsValue: Int? get() = mealsPerDay.toIntOrNull()?.takeIf { it >= 1 }
    val percentageTotal: Double get() = foods.sumOf { it.percentage.toDoubleOrNull() ?: 0.0 }
    val percentagesValid: Boolean
        get() = foods.isNotEmpty() && foods.all { it.percentage.toDoubleOrNull() != null } &&
            abs(percentageTotal - 100.0) < 0.001

    val canCalculate: Boolean
        get() = weightValue != null && activityLevel != null && mealsValue != null && percentagesValid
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

    /** The first food defaults to 100%; later foods default to whatever is left. */
    fun addFood(food: Food) = _state.update { s ->
        if (s.foods.any { it.food.id == food.id }) return@update s
        val remaining = (100.0 - s.percentageTotal).coerceAtLeast(0.0)
        s.copy(foods = s.foods + FoodEntry(food, remaining.format()))
    }

    fun removeFood(foodId: String) = _state.update { s ->
        s.copy(foods = s.foods.filterNot { it.food.id == foodId })
    }

    fun onPercentageChange(foodId: String, value: String) = _state.update { s ->
        s.copy(foods = s.foods.map { if (it.food.id == foodId) it.copy(percentage = value) else it })
    }

    fun calculate() {
        val s = _state.value
        if (!s.canCalculate) return
        val result = calculator.calculate(
            weightKg = s.weightValue!!,
            activityLevel = s.activityLevel!!,
            mealsPerDay = s.mealsValue!!,
            foods = s.foods.map { SelectedFood(it.food, it.percentage.toDouble()) },
        )
        calculationRepository.saveResult(animal, result)
        _state.update { it.copy(result = result) }
    }
}
