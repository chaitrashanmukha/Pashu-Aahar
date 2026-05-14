package com.pashuaahar.data.model

data class Cow(
    val name: String,
    val breed: CowBreed,
    val weightKg: Double,
    val ageMonths: Int,
    val milkYieldLiters: Double,
    val lactationStage: LactationStage,
    val pregnancyStatus: Boolean
)

enum class CowBreed(
    val displayName: String,
    val proteinFactor: Double,
    val energyFactor: Double
) {
    JERSEY("Jersey", 1.0, 1.0),
    HOLSTEIN("Holstein Friesian", 1.1, 1.15),
    GIR("Gir", 0.95, 0.9),
    SAHIWAL("Sahiwal", 0.95, 0.92),
    RED_SINDHI("Red Sindhi", 0.92, 0.88),
    CROSSBREED("Crossbreed", 1.0, 1.0)
}

enum class LactationStage(
    val displayName: String,
    val modifier: Double
) {
    EARLY("Early lactation", 1.2),
    MID("Mid lactation", 1.0),
    LATE("Late lactation", 0.85),
    DRY("Dry period", 0.6)
}
