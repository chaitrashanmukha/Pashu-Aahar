package com.pashuaahar.logic

import com.pashuaahar.data.model.Cow
import com.pashuaahar.data.model.LactationStage
import com.pashuaahar.data.model.NutritionRequirement
import kotlin.math.pow

class NutritionCalculator {
    fun calculate(cow: Cow): NutritionRequirement {
        return NutritionRequirement(
            proteinKg = calculateProteinRequirement(cow),
            energyMj = calculateEnergyRequirement(cow),
            dryMatterKg = calculateDryMatterIntake(cow)
        )
    }

    fun calculateProteinRequirement(cow: Cow): Double {
        val maintenanceProtein = 0.35 * (cow.weightKg / 100.0)
        val milkProtein = 0.08 * cow.milkYieldLiters
        val pregnancyProtein = if (cow.pregnancyStatus) 0.2 else 0.0
        return (maintenanceProtein + milkProtein + pregnancyProtein) *
            cow.breed.proteinFactor *
            cow.lactationStage.modifier
    }

    fun calculateEnergyRequirement(cow: Cow): Double {
        val maintenanceEnergy = 0.53 * cow.weightKg.pow(0.75)
        val milkEnergy = 5.0 * cow.milkYieldLiters
        val activityEnergy = maintenanceEnergy * 0.1
        val pregnancyEnergy = if (cow.pregnancyStatus) 10.0 else 0.0
        return (maintenanceEnergy + milkEnergy + activityEnergy + pregnancyEnergy) *
            cow.breed.energyFactor *
            cow.lactationStage.modifier
    }

    fun calculateDryMatterIntake(cow: Cow): Double {
        val baseIntake = cow.weightKg * 0.03
        return when (cow.lactationStage) {
            LactationStage.EARLY -> baseIntake * 1.1
            LactationStage.MID -> baseIntake
            LactationStage.LATE -> baseIntake * 0.95
            LactationStage.DRY -> baseIntake * 0.8
        }
    }
}
