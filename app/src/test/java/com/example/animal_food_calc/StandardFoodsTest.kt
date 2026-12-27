package com.example.animal_food_calc

import com.example.animal_food_calc.domain.AnimalType
import com.example.animal_food_calc.domain.StandardFoods
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StandardFoodsTest {
    private val dog = StandardFoods.forAnimal(AnimalType.DOG)
    private val cat = StandardFoods.forAnimal(AnimalType.CAT)

    @Test
    fun listSizes() {
        assertEquals(15, dog.size)
        assertEquals(19, cat.size)
    }

    @Test
    fun sortedAlphabetically() {
        assertEquals(dog.sortedBy { it.name.lowercase() }, dog)
    }

    @Test
    fun filterIsPrefixAndCaseInsensitive() {
        val roy = StandardFoods.filter(dog, "roy")
        assertEquals(5, roy.size)
        assertTrue(roy.all { it.name.startsWith("Royal Canin") })
        assertTrue(StandardFoods.filter(dog, "Canin").isEmpty())
    }

    @Test
    fun blankQueryReturnsAll() {
        assertEquals(cat, StandardFoods.filter(cat, "  "))
    }

    @Test
    fun listsAreSeparate() {
        assertTrue(StandardFoods.filter(dog, "Felix").isEmpty())
        assertEquals(2, StandardFoods.filter(cat, "Felix").size)
    }
}
