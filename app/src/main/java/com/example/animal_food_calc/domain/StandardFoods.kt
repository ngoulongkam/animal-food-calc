package com.example.animal_food_calc.domain

/** A built-in food. Not saved by the user and cannot be edited or removed. */
data class StandardFood(val name: String, val kcalPerGram: Double)

object StandardFoods {

    // Names start with the brand so searching by brand ("Roy") works.
    private val dog = listOf(
        // Royal Canin
        StandardFood("Royal Canin Gastrointestinal Dry", 4.1),
        StandardFood("Royal Canin Gastrointestinal Tin", 0.94),
        StandardFood("Royal Canin Gastrointestinal Tin Loaf", 1.1),
        StandardFood("Royal Canin Recovery Liquid 200ml", 1.0),
        StandardFood("Royal Canin Recovery Ultra Soft Mousse 195g Can", 1.15),
        // Purina Canine
        StandardFood("Purina Canine EN Gastrointestinal Dry", 3.7),
        StandardFood("Purina Canine EN Gastrointestinal Wet", 1.1),
        // Hills Canine
        StandardFood("Hill I/D Gastrointestinal Biome Chicken Tin", 0.86),
        StandardFood("Hill I/D Digestive Care Dry", 3.5),
        StandardFood("Hills A/D Wet Tin", 1.17),
        // Burns
        StandardFood("Burns Wild Fish with Carrots and Rice", 0.91),
        StandardFood("Burns Lamb with Carrot and Rice", 0.9),
        // Chappie
        StandardFood("Chappie Original Wet", 1.18),
        // Cooked in House
        StandardFood("Freshly Cooked Chicken", 1.17),
        StandardFood("Freshly Cooked Fish", 0.64),
    )

    private val cat = listOf(
        // Royal Canin Feline
        StandardFood("Royal Canin Feline Gastrointestinal Dry", 4.0),
        StandardFood("Royal Canin Feline Gastrointestinal Pouch 85g", 0.9),
        StandardFood("Royal Canin Feline Sensitivity Control Dry", 3.49),
        StandardFood("Royal Canin Feline Sensitivity Control Chicken (Gravy) 85g", 0.96),
        StandardFood("Royal Canin Feline Recovery Ultra Soft Mousse 195g Can", 1.15),
        // Purina Feline Diets
        StandardFood("Purina Feline EN Gastrointestinal Dry", 4.1),
        StandardFood("Purina Feline EN Gastrointestinal Wet Can", 1.0),
        StandardFood("Purina Feline EN Gastrointestinal Wet Pouch Chicken/Salmon", 1.1),
        StandardFood("Purina Feline EN Gastrointestinal Mousse", 1.0),
        // Hills Feline Diets
        StandardFood("Hills Gastrointestinal Biome Wet Pouch", 0.96),
        StandardFood("Hills Gastrointestinal Biome Digestive Care Dry", 3.8),
        StandardFood("Hills A/D Wet Tin", 1.17),
        // Applaws Tins
        StandardFood("Applaws Chicken Breast in Broth", 0.82),
        StandardFood("Applaws Chicken Breast with Pumpkin in Broth", 0.57),
        StandardFood("Applaws Ocean Fish in Broth", 0.95),
        // Felix As Good as It Looks
        StandardFood("Felix Meat Flavours in Gravy", 0.71),
        StandardFood("Felix Meat Flavours in Jelly", 0.73),
        // Cooked in House
        StandardFood("Freshly Cooked Chicken", 1.17),
        StandardFood("Freshly Cooked Fish", 0.64),
    )

    /** The standard foods for [animal], sorted alphabetically. */
    fun forAnimal(animal: AnimalType): List<StandardFood> =
        when (animal) {
            AnimalType.DOG -> dog
            AnimalType.CAT -> cat
        }.sortedBy { it.name.lowercase() }

    /** Foods whose name begins with [query], ignoring case. A blank query returns everything. */
    fun filter(foods: List<StandardFood>, query: String): List<StandardFood> {
        val q = query.trim()
        return if (q.isEmpty()) foods else foods.filter { it.name.startsWith(q, ignoreCase = true) }
    }
}
