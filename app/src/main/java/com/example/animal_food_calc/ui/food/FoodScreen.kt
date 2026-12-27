package com.example.animal_food_calc.ui.food

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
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

    Scaffold(topBar = { AppTopBar("Food", onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AnimalType.entries.forEachIndexed { index, animal ->
                    SegmentedButton(
                        selected = form.animal == animal,
                        onClick = { viewModel.onAnimalChange(animal) },
                        shape = SegmentedButtonDefaults.itemShape(index, AnimalType.entries.size),
                    ) { Text(animal.label) }
                }
            }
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

            HorizontalDivider()
            Text("Saved ${form.animal.label} foods", style = MaterialTheme.typography.titleMedium)

            if (foods.isEmpty()) {
                Text("No ${form.animal.label} foods saved yet.", style = MaterialTheme.typography.bodyMedium)
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(foods, key = { it.id }) { food ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(food.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "${food.kcalPerGram.format(3)} kcal/g",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            TextButton(onClick = { viewModel.remove(food.id) }) { Text("Remove") }
                        }
                    }
                }
            }
        }
    }
}
