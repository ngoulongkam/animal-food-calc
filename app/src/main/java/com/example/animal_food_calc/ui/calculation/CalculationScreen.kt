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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.font.FontWeight
import com.example.animal_food_calc.ui.common.SectionCard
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
import androidx.compose.ui.graphics.Color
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("${viewModel.animal.label} food calculation", onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          SectionCard(title = "${viewModel.animal.label} details") {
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
          }

          SectionCard(title = "Foods") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SplitMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = state.splitMode == mode,
                        onClick = { viewModel.onSplitModeChange(mode) },
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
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
                    IconButton(onClick = { viewModel.removeFood(entry.food.id) }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Remove ${entry.food.name}",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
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
          }

            Button(
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    viewModel.calculate()
                },
                enabled = state.canCalculate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) { Text("Calculate", style = MaterialTheme.typography.titleMedium) }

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
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Add food")
        }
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Result",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            ResultRow("Weight", "${result.weightKg.format()} kg")
            ResultRow("Activity level", result.activityLevel.label)
            ResultRow("RER", "${result.rer.format()} kcal")
            ResultRow("Daily energy requirement", "${result.dailyEnergy.format()} kcal")
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f),
            )
            Text(
                "Food to feed",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            result.foods.forEach { amount ->
                val share = if (amount.splitByMeals) {
                    "${amount.meals} of ${result.mealsPerDay} meals, ${amount.percentage.format()}%"
                } else {
                    "${amount.percentage.format()}%"
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ResultRow("${amount.foodName} ($share)", "${amount.gramsPerDay} g/day", emphasised = true)
                        // Results saved before the meals option have no meal count; they used the total meals per day.
                        val mealCount = amount.meals.takeIf { it > 0 } ?: result.mealsPerDay
                        Text(
                            "${amount.gramsPerMeal} g per meal x $mealCount ${if (mealCount == 1) "meal" else "meals"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, emphasised: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Text(
            value,
            style = if (emphasised) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (emphasised) MaterialTheme.colorScheme.primary else Color.Unspecified,
        )
    }
}
