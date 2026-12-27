package com.example.animal_food_calc.domain

data class Food(
    val id: String,
    val name: String,
    val kcalPerGram: Double,
)

enum class AnimalType(val label: String) {
    DOG("Dog"),
    CAT("Cat");

    /** The activity options offered for this animal. */
    val activityLevels: List<ActivityLevel>
        get() = ActivityLevel.entries.filter { it.animal == this }
}

// Enum names are stored in saved results, so don't rename existing entries.
enum class ActivityLevel(val animal: AnimalType, val label: String, val multiplier: Double) {
    ACTIVE(AnimalType.DOG, "Active", 1.8),
    LESS_ACTIVE(AnimalType.DOG, "Less Active", 1.4),
    WEIGHT_MAINTAIN(AnimalType.DOG, "Weight Maintain", 1.2),
    WEIGHT_LOSS(AnimalType.DOG, "Weight Loss", 1.0),

    CAT_ADULT_ENTIRE(AnimalType.CAT, "Adult Entire cats", 1.4),
    CAT_NEUTERED_ADULT(AnimalType.CAT, "Neutered Adult", 1.2),
    CAT_WEIGHT_MAINTAIN(AnimalType.CAT, "Weight Maintain", 1.0),
    CAT_WEIGHT_LOSS(AnimalType.CAT, "Weight Loss", 0.8),
}

/** A saved food chosen on the calculation screen, with the share (0-100) of the daily energy it provides. */
data class SelectedFood(
    val food: Food,
    val percentage: Double,
    /** Set when the day is split by meals: the number of meals this food is fed over. Null when split by percentage. */
    val meals: Int? = null,
)

data class FoodAmount(
    val foodName: String,
    val percentage: Double,
    val gramsPerDay: Int,
    val gramsPerMeal: Int,
    /** The number of meals [gramsPerMeal] is for: the food's own meals when split by meals, else the total meals per day. */
    val meals: Int = 0,
    val splitByMeals: Boolean = false,
)

data class CalculationResult(
    val weightKg: Double,
    val activityLevel: ActivityLevel,
    val mealsPerDay: Int,
    val rer: Double,
    val dailyEnergy: Double,
    val foods: List<FoodAmount>,
)
