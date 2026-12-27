package com.example.animal_food_calc.data

import com.example.animal_food_calc.domain.AnimalType
import com.example.animal_food_calc.domain.CalculationResult
import com.google.gson.Gson
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

interface CalculationRepository {
    fun getLastResult(animal: AnimalType): CalculationResult?
    fun saveResult(animal: AnimalType, result: CalculationResult)
}

@Singleton
class CalculationRepositoryImpl @Inject constructor(
    private val dataSource: PreferencesDataSource,
    private val gson: Gson,
) : CalculationRepository {

    override fun getLastResult(animal: AnimalType): CalculationResult? {
        val json = dataSource.getString(key(animal)) ?: return null
        return runCatching { gson.fromJson(json, CalculationResult::class.java) }.getOrNull()
    }

    override fun saveResult(animal: AnimalType, result: CalculationResult) {
        dataSource.putString(key(animal), gson.toJson(result))
    }

    private fun key(animal: AnimalType) = "last_result_${animal.name}"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class CalculationRepositoryModule {
    @Binds
    abstract fun bindCalculationRepository(impl: CalculationRepositoryImpl): CalculationRepository
}
