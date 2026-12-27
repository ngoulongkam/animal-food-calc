package com.example.animal_food_calc.data

import com.example.animal_food_calc.domain.AnimalType
import com.example.animal_food_calc.domain.Food
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Foods are kept in a separate list per animal. */
interface FoodRepository {
    fun foods(animal: AnimalType): StateFlow<List<Food>>
    fun addFood(animal: AnimalType, name: String, kcalPerGram: Double)
    fun removeFood(animal: AnimalType, id: String)
}

@Singleton
class FoodRepositoryImpl @Inject constructor(
    private val dataSource: PreferencesDataSource,
    private val gson: Gson,
) : FoodRepository {

    private val lists: Map<AnimalType, MutableStateFlow<List<Food>>> =
        AnimalType.entries.associateWith { MutableStateFlow(load(it)) }

    override fun foods(animal: AnimalType): StateFlow<List<Food>> = lists.getValue(animal).asStateFlow()

    override fun addFood(animal: AnimalType, name: String, kcalPerGram: Double) {
        lists.getValue(animal).update { it + Food(UUID.randomUUID().toString(), name, kcalPerGram) }
        persist(animal)
    }

    override fun removeFood(animal: AnimalType, id: String) {
        lists.getValue(animal).update { list -> list.filterNot { it.id == id } }
        persist(animal)
    }

    private fun persist(animal: AnimalType) {
        dataSource.putString(key(animal), gson.toJson(lists.getValue(animal).value))
    }

    private fun load(animal: AnimalType): List<Food> {
        val json = dataSource.getString(key(animal)) ?: return emptyList()
        return runCatching {
            gson.fromJson<List<Food>>(json, object : TypeToken<List<Food>>() {}.type)
        }.getOrNull().orEmpty()
    }

    private fun key(animal: AnimalType) = "saved_foods_${animal.name}"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class FoodRepositoryModule {
    @Binds
    abstract fun bindFoodRepository(impl: FoodRepositoryImpl): FoodRepository
}
