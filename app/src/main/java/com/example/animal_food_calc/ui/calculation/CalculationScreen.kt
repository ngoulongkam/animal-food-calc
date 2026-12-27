package com.example.animal_food_calc.ui.calculation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.animal_food_calc.domain.ActivityLevel
import com.example.animal_food_calc.domain.CalculationResult
import com.example.animal_food_calc.ui.common.AppTopBar
import com.example.animal_food_calc.ui.common.filterDecimal
import com.example.animal_food_calc.ui.common.filterInteger
import com.example.animal_food_calc.ui.common.format

@Composable
fun CalculationScreen(onBack: () -> Unit, viewModel: CalculationViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val savedFoods by viewModel.savedFoods.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(topBar = { AppTopBar("${viewModel.animal.label} food calculation", onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.weight,
                onValueChange = { filterDecimal(it)?.let(viewModel::onWeightChange) },
                label = { Text("Weight (kg)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            ActivityDropdown(viewModel.animal.activityLevels, state.activityLevel, viewModel::onActivityChange)

            OutlinedTextField(
                value = state.mealsPerDay,
                onValueChange = { filterInteger(it)?.let(viewModel::onMealsChange) },
                label = { Text("Meals per day") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            HorizontalDivider()
            Text("Foods", style = MaterialTheme.typography.titleMedium)

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SplitMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = state.splitMode == mode,
                        onClick = { viewModel.onSplitModeChange(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index, SplitMode.entries.size),
                    ) { Text(mode.label) }
                }
            }

            state.foods.forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.food.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${entry.food.kcalPerGram.format(3)} kcal/g",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    val byMeals = state.splitMode == SplitMode.MEALS
                    OutlinedTextField(
                        value = entry.value,
                        onValueChange = { text ->
                            val filtered = if (byMeals) filterInteger(text) else filterDecimal(text)
                            filtered?.let { viewModel.onValueChange(entry.food.id, it) }
                        },
                        label = { Text(if (byMeals) "Meals" else "%") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (byMeals) KeyboardType.Number else KeyboardType.Decimal,
                        ),
                        modifier = Modifier.width(96.dp),
                    )
                    TextButton(onClick = { viewModel.removeFood(entry.food.id) }) { Text("Remove") }
                }
            }

            state.splitError?.let { message ->
                Text(
                    message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            AddFoodButton(
                available = savedFoods.filter { saved -> state.foods.none { it.food.id == saved.id } },
                noFoodsSaved = savedFoods.isEmpty(),
                animalLabel = viewModel.animal.label.lowercase(),
                onSelect = viewModel::addFood,
            )

            Button(
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    viewModel.calculate()
                },
                enabled = state.canCalculate,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Calculate") }

            state.result?.let { ResultCard(it) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActivityDropdown(levels: List<ActivityLevel>, selected: ActivityLevel?, onSelect: (ActivityLevel) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected?.label.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text("Activity level") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            levels.forEach { level ->
                DropdownMenuItem(
                    text = { Text(level.label) },
                    onClick = {
                        onSelect(level)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun AddFoodButton(
    available: List<com.example.animal_food_calc.domain.Food>,
    noFoodsSaved: Boolean,
    animalLabel: String,
    onSelect: (com.example.animal_food_calc.domain.Food) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text("Add food") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (available.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(if (noFoodsSaved) "No saved $animalLabel foods. Add some on the Food screen." else "All saved foods added") },
                    onClick = { expanded = false },
                    enabled = false,
                )
            }
            available.forEach { food ->
                DropdownMenuItem(
                    text = { Text("${food.name} (${food.kcalPerGram.format(3)} kcal/g)") },
                    onClick = {
                        onSelect(food)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ResultCard(result: CalculationResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Result", style = MaterialTheme.typography.titleMedium)
            ResultRow("Weight", "${result.weightKg.format()} kg")
            ResultRow("Activity level", result.activityLevel.label)
            ResultRow("RER", "${result.rer.format()} kcal")
            ResultRow("Daily energy requirement", "${result.dailyEnergy.format()} kcal")
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text("Food to feed", style = MaterialTheme.typography.titleSmall)
            result.foods.forEach { amount ->
                val share = if (amount.splitByMeals) {
                    "${amount.meals} of ${result.mealsPerDay} meals, ${amount.percentage.format()}%"
                } else {
                    "${amount.percentage.format()}%"
                }
                ResultRow("${amount.foodName} ($share)", "${amount.gramsPerDay} g/day")
                // Results saved before the meals option have no meal count; they used the total meals per day.
                val mealCount = amount.meals.takeIf { it > 0 } ?: result.mealsPerDay
                Text(
                    "${amount.gramsPerMeal} g per meal x $mealCount ${if (mealCount == 1) "meal" else "meals"}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}
