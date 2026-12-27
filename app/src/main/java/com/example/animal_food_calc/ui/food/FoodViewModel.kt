package com.example.animal_food_calc.ui.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animal_food_calc.data.FoodRepository
import com.example.animal_food_calc.domain.AnimalType
import com.example.animal_food_calc.domain.Food
import com.example.animal_food_calc.domain.StandardFood
import com.example.animal_food_calc.ui.common.format
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class FoodFormState(
    val animal: AnimalType = AnimalType.DOG,
    val name: String = "",
    val kcalPerGram: String = "",
    /** The standard food picked in the dropdown, if any. Only used to show the selection. */
    val standardFood: StandardFood? = null,
) {
    val kcalValue: Double? get() = kcalPerGram.toDoubleOrNull()?.takeIf { it > 0 }
    val canSave: Boolean get() = name.isNotBlank() && kcalValue != null
}

@HiltViewModel
class FoodViewModel @Inject constructor(
    private val repository: FoodRepository,
) : ViewModel() {

    private val _form = MutableStateFlow(FoodFormState())
    val form: StateFlow<FoodFormState> = _form.asStateFlow()

    /** The saved foods for the animal currently selected on the toggle. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val foods: StateFlow<List<Food>> = _form
        .map { it.animal }
        .distinctUntilChanged()
        .flatMapLatest { repository.foods(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.foods(_form.value.animal).value)

    // Changing animal clears the picked standard food (the typed name and kcal stay).
    fun onAnimalChange(animal: AnimalType) = _form.update {
        if (it.animal == animal) it else it.copy(animal = animal, standardFood = null)
    }

    /** Fills the name and kcal fields from a standard food. Nothing is saved until [save]. */
    fun onStandardFoodSelected(food: StandardFood) = _form.update {
        it.copy(name = food.name, kcalPerGram = food.kcalPerGram.format(3), standardFood = food)
    }

    fun onNameChange(value: String) = _form.update { it.copy(name = value) }

    fun onKcalChange(value: String) = _form.update { it.copy(kcalPerGram = value) }

    fun remove(id: String) = repository.removeFood(_form.value.animal, id)

    fun save() {
        val state = _form.value
        val kcal = state.kcalValue ?: return
        if (!state.canSave) return
        repository.addFood(state.animal, state.name.trim(), kcal)
        // Keep the selected animal, clear the inputs.
        _form.value = FoodFormState(animal = state.animal)
    }
}
