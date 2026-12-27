package com.example.animal_food_calc.ui.food

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.example.animal_food_calc.domain.StandardFood
import com.example.animal_food_calc.domain.StandardFoods
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.font.FontWeight
import com.example.animal_food_calc.ui.common.SectionCard
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.animal_food_calc.domain.AnimalType
import com.example.animal_food_calc.ui.common.AppTopBar
import com.example.animal_food_calc.ui.common.filterDecimal
import com.example.animal_food_calc.ui.common.format

@Composable
fun FoodScreen(onBack: () -> Unit, viewModel: FoodViewModel = hiltViewModel()) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val foods by viewModel.foods.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("Food", onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          SectionCard(title = "Add a food") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AnimalType.entries.forEachIndexed { index, animal ->
                    SegmentedButton(
                        selected = form.animal == animal,
                        onClick = { viewModel.onAnimalChange(animal) },
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        shape = SegmentedButtonDefaults.itemShape(index, AnimalType.entries.size),
                    ) { Text(animal.label) }
                }
            }
            StandardFoodDropdown(
                foods = StandardFoods.forAnimal(form.animal),
                selected = form.standardFood,
                onSelect = viewModel::onStandardFoodSelected,
            )
            OutlinedTextField(
                value = form.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Food name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.kcalPerGram,
                onValueChange = { filterDecimal(it)?.let(viewModel::onKcalChange) },
                label = { Text("kcal per gram") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = viewModel::save,
                enabled = form.canSave,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Save") }
          }

            Text(
                "Saved ${form.animal.label} foods",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )

            if (foods.isEmpty()) {
                Text(
                    "No ${form.animal.label} foods saved yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(foods, key = { it.id }) { food ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(food.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(
                                    "${food.kcalPerGram.format(3)} kcal/g",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { viewModel.remove(food.id) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Remove ${food.name}",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Dropdown with a search field at the top; typing filters the list to names beginning with the text. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StandardFoodDropdown(
    foods: List<StandardFood>,
    selected: StandardFood?,
    onSelect: (StandardFood) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val matches = StandardFoods.filter(foods, query)

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selected?.name.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text("Standard food") },
            placeholder = { Text("Choose a standard food (optional)") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth(),
        )
        // Transparent layer so a tap anywhere on the field opens the menu (a read-only field swallows taps).
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    query = ""
                    expanded = true
                },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.9f),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search by name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .focusRequester(focusRequester),
            )
            Column(
                modifier = Modifier
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                if (matches.isEmpty()) {
                    DropdownMenuItem(text = { Text("No matching foods") }, onClick = {}, enabled = false)
                }
                matches.forEach { food ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(food.name)
                                Text(
                                    "${food.kcalPerGram.format(3)} kcal/g",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        },
                        onClick = {
                            onSelect(food)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
    LaunchedEffect(expanded) {
        if (expanded) focusRequester.requestFocus()
    }
}
