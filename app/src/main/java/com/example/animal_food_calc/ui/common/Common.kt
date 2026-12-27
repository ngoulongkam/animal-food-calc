package com.example.animal_food_calc.ui.common

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import java.math.BigDecimal
import java.math.RoundingMode

/** Formats a number with up to [decimals] decimal places, dropping trailing zeros. */
fun Double.format(decimals: Int = 2): String =
    BigDecimal(this).setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

/** Returns [input] if it is a valid unsigned decimal being typed (accepts a comma as the separator), otherwise null. */
fun filterDecimal(input: String): String? {
    val text = input.replace(',', '.')
    return text.takeIf { it.matches(Regex("""\d*\.?\d*""")) }
}

fun filterInteger(input: String): String? = input.takeIf { it.matches(Regex("""\d*""")) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
    )
}
