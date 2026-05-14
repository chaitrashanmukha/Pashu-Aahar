package com.pashuaahar.data.model

data class Ingredient(
    val name: String,
    val localName: String,
    val proteinPercent: Double,
    val energyMjPerKg: Double,
    val dryMatterPercent: Double,
    val costPerKg: Double,
    val category: IngredientCategory
)

enum class IngredientCategory {
    GREEN_FODDER,
    DRY_FODDER,
    CONCENTRATE,
    SUPPLEMENT
}
