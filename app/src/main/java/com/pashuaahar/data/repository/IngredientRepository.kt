package com.pashuaahar.data.repository

import com.pashuaahar.data.model.Ingredient
import com.pashuaahar.data.model.IngredientCategory

class IngredientRepository {
    fun getLocalIngredients(): List<Ingredient> {
        return listOf(
            Ingredient("Green fodder", "Berseem / Napier", 3.0, 2.2, 22.0, 3.0, IngredientCategory.GREEN_FODDER),
            Ingredient("Wheat straw", "Gehu ka bhusa", 3.5, 6.0, 90.0, 6.0, IngredientCategory.DRY_FODDER),
            Ingredient("Maize grain", "Makka dana", 9.0, 13.5, 88.0, 24.0, IngredientCategory.CONCENTRATE),
            Ingredient("Cotton seed cake", "Binola khali", 22.0, 10.5, 90.0, 32.0, IngredientCategory.CONCENTRATE),
            Ingredient("Mustard cake", "Sarson khali", 35.0, 11.0, 90.0, 38.0, IngredientCategory.CONCENTRATE),
            Ingredient("Mineral mixture", "Khanij mishran", 0.0, 0.0, 98.0, 90.0, IngredientCategory.SUPPLEMENT),
            Ingredient("Salt", "Namak", 0.0, 0.0, 99.0, 15.0, IngredientCategory.SUPPLEMENT)
        )
    }
}
