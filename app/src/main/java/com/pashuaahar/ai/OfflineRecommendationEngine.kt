package com.pashuaahar.ai

import com.pashuaahar.data.model.FeedRecipe
import com.pashuaahar.data.model.LactationStage

class OfflineRecommendationEngine {
    fun recommendationsFor(recipe: FeedRecipe): List<String> {
        val tips = mutableListOf<String>()

        if (recipe.totalProteinKg < recipe.requirements.proteinKg) {
            tips.add("Protein is slightly low. Add mustard cake or cotton seed cake if available.")
        } else {
            tips.add("Protein level is meeting the current requirement.")
        }

        if (recipe.totalEnergyMj < recipe.requirements.energyMj) {
            tips.add("Energy is low. Increase maize grain gradually and monitor digestion.")
        } else {
            tips.add("Energy level is suitable for the current milk yield.")
        }

        when (recipe.cow.lactationStage) {
            LactationStage.EARLY -> tips.add("Early lactation needs careful feeding. Split concentrate into two meals.")
            LactationStage.MID -> tips.add("Maintain the current balance and review recipe when milk yield changes.")
            LactationStage.LATE -> tips.add("Avoid overfeeding concentrate in late lactation.")
            LactationStage.DRY -> tips.add("Dry cows need controlled energy and steady mineral support.")
        }

        if (recipe.cow.pregnancyStatus) {
            tips.add("Pregnant animals need consistent minerals and clean water.")
        }

        return tips
    }
}
