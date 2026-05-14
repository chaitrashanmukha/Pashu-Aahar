package com.pashuaahar.data.model

data class FeedRecipe(
    val cow: Cow,
    val requirements: NutritionRequirement,
    val items: List<RecipeItem>,
    val commercialFeedCostPerDay: Double
) {
    val totalProteinKg: Double = items.sumOf { it.proteinKg }
    val totalEnergyMj: Double = items.sumOf { it.energyMj }
    val totalDryMatterKg: Double = items.sumOf { it.dryMatterKg }
    val totalCost: Double = items.sumOf { it.cost }
    val dailySavings: Double = commercialFeedCostPerDay - totalCost
    val monthlySavings: Double = dailySavings * 30
}

data class RecipeItem(
    val ingredient: Ingredient,
    val quantityKg: Double
) {
    val proteinKg: Double = quantityKg * ingredient.proteinPercent / 100.0
    val energyMj: Double = quantityKg * ingredient.energyMjPerKg
    val dryMatterKg: Double = quantityKg * ingredient.dryMatterPercent / 100.0
    val cost: Double = quantityKg * ingredient.costPerKg
}

data class NutritionRequirement(
    val proteinKg: Double,
    val energyMj: Double,
    val dryMatterKg: Double
)
