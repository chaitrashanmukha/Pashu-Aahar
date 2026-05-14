package com.pashuaahar.logic

import com.pashuaahar.data.model.Cow
import com.pashuaahar.data.model.FeedRecipe
import com.pashuaahar.data.model.Ingredient
import com.pashuaahar.data.model.IngredientCategory
import com.pashuaahar.data.model.RecipeItem

class FeedOptimizer(
    private val nutritionCalculator: NutritionCalculator = NutritionCalculator()
) {
    fun generateRecipe(cow: Cow, ingredients: List<Ingredient>): FeedRecipe {
        val requirements = nutritionCalculator.calculate(cow)
        val greenFodder = ingredients.firstByCategory(IngredientCategory.GREEN_FODDER)
        val dryFodder = ingredients.firstByCategory(IngredientCategory.DRY_FODDER)
        val maize = ingredients.first { it.name == "Maize grain" }
        val cottonCake = ingredients.first { it.name == "Cotton seed cake" }
        val mustardCake = ingredients.first { it.name == "Mustard cake" }
        val mineral = ingredients.first { it.name == "Mineral mixture" }
        val salt = ingredients.first { it.name == "Salt" }

        val greenKg = (requirements.dryMatterKg * 0.35) / (greenFodder.dryMatterPercent / 100.0)
        val dryKg = (requirements.dryMatterKg * 0.25) / (dryFodder.dryMatterPercent / 100.0)
        val concentrateDryMatter = requirements.dryMatterKg * 0.4
        val baseMaizeKg = concentrateDryMatter * 0.45 / 0.88
        val baseCakeKg = concentrateDryMatter * 0.45 / 0.9

        val initialItems = mutableListOf(
            RecipeItem(greenFodder, greenKg),
            RecipeItem(dryFodder, dryKg),
            RecipeItem(maize, baseMaizeKg),
            RecipeItem(cottonCake, baseCakeKg),
            RecipeItem(mineral, 0.05),
            RecipeItem(salt, 0.03)
        )

        val proteinGap = requirements.proteinKg - initialItems.sumOf { it.proteinKg }
        if (proteinGap > 0.0) {
            val mustardKg = (proteinGap / (mustardCake.proteinPercent / 100.0)).coerceAtMost(2.0)
            initialItems.add(RecipeItem(mustardCake, mustardKg))
        }

        val commercialFeedCost = cow.milkYieldLiters * 11.0
        return FeedRecipe(cow, requirements, initialItems, commercialFeedCost)
    }

    private fun List<Ingredient>.firstByCategory(category: IngredientCategory): Ingredient {
        return first { it.category == category }
    }
}
