package com.pashuaahar.logic

import com.pashuaahar.data.model.Cow
import com.pashuaahar.data.model.CowBreed
import com.pashuaahar.data.model.LactationStage
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionCalculatorTest {
    @Test
    fun proteinRequirementForEarlyLactationCowIsCalculated() {
        val cow = Cow(
            name = "Lakshmi",
            breed = CowBreed.JERSEY,
            weightKg = 400.0,
            ageMonths = 48,
            milkYieldLiters = 15.0,
            lactationStage = LactationStage.EARLY,
            pregnancyStatus = false
        )

        val protein = NutritionCalculator().calculateProteinRequirement(cow)

        assertEquals(3.12, protein, 0.01)
    }
}
