package com.pashuaahar.ui

import android.app.Activity
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.pashuaahar.R
import com.pashuaahar.ai.OfflineRecommendationEngine
import com.pashuaahar.data.model.Cow
import com.pashuaahar.data.model.CowBreed
import com.pashuaahar.data.model.FeedRecipe
import com.pashuaahar.data.model.LactationStage
import com.pashuaahar.data.repository.CowHistoryStore
import com.pashuaahar.data.repository.IngredientRepository
import com.pashuaahar.data.repository.ProfileStore
import com.pashuaahar.logic.FeedOptimizer
import java.text.DecimalFormat

class ResultActivity : Activity() {
    private val money = DecimalFormat("0")
    private val number = DecimalFormat("0.00")
    private val ingredientRepository = IngredientRepository()
    private val feedOptimizer = FeedOptimizer()
    private val recommendationEngine = OfflineRecommendationEngine()
    private lateinit var username: String
    private lateinit var cowHistoryStore: CowHistoryStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        username = intent.getStringExtra(EXTRA_USERNAME).orEmpty().ifBlank { "Farmer" }
        cowHistoryStore = CowHistoryStore(this)
        val cow = cowFromIntent()
        val recipe = feedOptimizer.generateRecipe(cow, ingredientRepository.getLocalIngredients())
        setContentView(buildScreen(recipe))
    }

    private fun buildScreen(recipe: FeedRecipe): ScrollView {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(28))
            addView(hero(recipe))
            addView(summaryCards(recipe), matchWrap(top = 16))
            addView(recipeCard(recipe), matchWrap(top = 14))
            addView(costCard(recipe), matchWrap(top = 14))
            addView(adviceCard(recipe), matchWrap(top = 14))
            addView(
                Button(this@ResultActivity).apply {
                    text = "Edit cow details"
                    textSize = 17f
                    isAllCaps = false
                    setTextColor(Colors.primaryDark)
                    minHeight = dp(56)
                    background = rounded(Colors.accent, dp(16))
                    setOnClickListener { finish() }
                },
                matchWrap(top = 18)
            )
        }

        return ScrollView(this).apply {
            isFillViewport = true
            background = gradient(Colors.background, Colors.backgroundDeep)
            addView(content)
        }
    }

    private fun hero(recipe: FeedRecipe): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = gradient(Colors.primaryDark, Colors.primary, dp(22), GradientDrawable.Orientation.LEFT_RIGHT)
            addView(
                LinearLayout(this@ResultActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(stepText("Step 2 of 2"))
                    addView(
                        TextView(this@ResultActivity).apply {
                            text = "${recipe.cow.name}'s feed plan"
                            textSize = 29f
                            setTextColor(0xFFFFFFFF.toInt())
                            setTypeface(typeface, Typeface.BOLD)
                        }
                    )
                    addView(
                        TextView(this@ResultActivity).apply {
                            text = "${recipe.cow.breed.displayName} | ${number.format(recipe.cow.milkYieldLiters)} L milk/day | $username"
                            textSize = 15f
                            setTextColor(0xFFE9F7EF.toInt())
                            setPadding(0, dp(8), 0, 0)
                        }
                    )
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                ImageView(this@ResultActivity).apply {
                    val profileUri = ProfileStore(this@ResultActivity).getProfileImage(username)
                    if (profileUri != null) {
                        setImageURI(Uri.parse(profileUri))
                    } else {
                        setImageResource(R.drawable.cow_illustration)
                    }
                    contentDescription = "Profile picture"
                    adjustViewBounds = true
                    background = rounded(0x33FFFFFF, dp(18))
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                },
                LinearLayout.LayoutParams(dp(94), dp(94))
            )
        }
    }

    private fun summaryCards(recipe: FeedRecipe): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(
                card {
                    addView(sectionTitle("Daily nutrition needs"))
                    addView(tableHeader("Nutrient", "Required", "Unit"))
                    addView(tableRow("Protein", number.format(recipe.requirements.proteinKg), "kg/day"))
                    addView(tableRow("Energy", number.format(recipe.requirements.energyMj), "MJ/day"))
                    addView(tableRow("Dry matter", number.format(recipe.requirements.dryMatterKg), "kg/day"))
                }
            )
        }
    }

    private fun recipeCard(recipe: FeedRecipe): LinearLayout {
        return card {
            addView(sectionTitle("Recommended feed recipe"))
            addView(tableHeader("Ingredient", "Qty", "Cost"))
            recipe.items.forEach { item ->
                addView(
                    tableRow(
                        item.ingredient.name,
                        "${number.format(item.quantityKg)} kg",
                        "Rs ${money.format(item.cost)}"
                    )
                )
                addView(smallText(item.ingredient.localName))
            }
        }
    }

    private fun costCard(recipe: FeedRecipe): LinearLayout {
        return card {
            addView(sectionTitle("Cost analysis"))
            addView(highlight("DIY feed cost", "Rs ${money.format(recipe.totalCost)}/day"))
            addView(tableHeader("Item", "Amount", ""))
            addView(tableRow("Commercial estimate", "Rs ${money.format(recipe.commercialFeedCostPerDay)}", "day"))
            addView(tableRow("Daily savings", "Rs ${money.format(recipe.dailySavings.coerceAtLeast(0.0))}", "day"))
            addView(tableRow("Monthly savings", "Rs ${money.format(recipe.monthlySavings.coerceAtLeast(0.0))}", "month"))
        }
    }

    private fun adviceCard(recipe: FeedRecipe): LinearLayout {
        return card {
            addView(sectionTitle("Simple advice"))
            addView(smallText("Saved cow records for $username: ${cowHistoryStore.getCowCount(username)}"))
            recommendationEngine.recommendationsFor(recipe).forEach { tip ->
                addView(advice(tip))
            }
            cowHistoryStore.getRecentCows(username).forEach { record ->
                addView(smallText("Recent: $record"))
            }
        }
    }

    private fun cowFromIntent(): Cow {
        val breed = CowBreed.valueOf(intent.getStringExtra(EXTRA_BREED) ?: CowBreed.JERSEY.name)
        val stage = LactationStage.valueOf(intent.getStringExtra(EXTRA_STAGE) ?: LactationStage.EARLY.name)
        return Cow(
            name = intent.getStringExtra(EXTRA_NAME).orEmpty().ifBlank { "Lakshmi" },
            breed = breed,
            weightKg = intent.getDoubleExtra(EXTRA_WEIGHT, 400.0),
            ageMonths = intent.getIntExtra(EXTRA_AGE, 48),
            milkYieldLiters = intent.getDoubleExtra(EXTRA_MILK, 15.0),
            lactationStage = stage,
            pregnancyStatus = intent.getBooleanExtra(EXTRA_PREGNANT, false)
        )
    }

    private fun card(content: LinearLayout.() -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(Colors.surface, dp(18), Colors.line)
            content()
        }
    }

    private fun stepText(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(0xFFD8F3DC.toInt())
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, dp(6))
        }
    }

    private fun sectionTitle(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 22f
            setTextColor(Colors.primaryDark)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, dp(8))
        }
    }

    private fun metric(name: String, value: String): TextView {
        return TextView(this).apply {
            text = "$name: $value"
            textSize = 17f
            setTextColor(Colors.text)
            setPadding(0, dp(7), 0, dp(7))
        }
    }

    private fun tableHeader(first: String, second: String, third: String): LinearLayout {
        return tableBase(Colors.accentSoft).apply {
            addView(tableCell(first, 1.5f, true))
            addView(tableCell(second, 1f, true, Gravity.END))
            addView(tableCell(third, 0.9f, true, Gravity.END))
        }
    }

    private fun tableRow(first: String, second: String, third: String): LinearLayout {
        return tableBase(0x00FFFFFF).apply {
            addView(tableCell(first, 1.5f, false))
            addView(tableCell(second, 1f, false, Gravity.END))
            addView(tableCell(third, 0.9f, false, Gravity.END))
        }
    }

    private fun tableBase(backgroundColor: Int): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(9), dp(10), dp(9))
            if (backgroundColor != 0x00FFFFFF) {
                background = rounded(backgroundColor, dp(10))
            }
        }
    }

    private fun tableCell(
        text: String,
        weight: Float,
        isHeader: Boolean,
        gravityValue: Int = Gravity.START
    ): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = if (isHeader) 14f else 15f
            setTextColor(if (isHeader) Colors.primaryDark else Colors.text)
            gravity = gravityValue
            if (isHeader) setTypeface(typeface, Typeface.BOLD)
            setPadding(dp(3), 0, dp(3), 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight)
        }
    }

    private fun smallText(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(Colors.muted)
            setPadding(0, 0, 0, dp(8))
        }
    }

    private fun highlight(name: String, value: String): TextView {
        return TextView(this).apply {
            text = "$name: $value"
            textSize = 20f
            setTextColor(Colors.primaryDark)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(8), 0, dp(8))
        }
    }

    private fun advice(text: String): TextView {
        return TextView(this).apply {
            this.text = highlightedAdvice("- $text")
            textSize = 16f
            setTextColor(Colors.text)
            setLineSpacing(5f, 1f)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(Colors.surfaceWarm, dp(12), Colors.line)
        }
    }

    private fun highlightedAdvice(text: String): SpannableString {
        val span = SpannableString(text)
        val keywords = listOf(
            "Protein",
            "Energy",
            "Early lactation",
            "Mid lactation",
            "Late lactation",
            "Dry cows",
            "Pregnant",
            "mustard cake",
            "cotton seed cake",
            "maize grain",
            "mineral",
            "clean water",
            "concentrate"
        )
        keywords.forEach { keyword ->
            val start = text.indexOf(keyword, ignoreCase = true)
            if (start >= 0) {
                val end = start + keyword.length
                span.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                span.setSpan(ForegroundColorSpan(Colors.primaryDark), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                span.setSpan(BackgroundColorSpan(Colors.accentSoft), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        return span
    }

    private fun matchWrap(top: Int = 0): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = top
        }
    }

    private fun rounded(color: Int, radius: Int, strokeColor: Int? = null): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            strokeColor?.let { setStroke(dp(1), it) }
        }
    }

    private fun gradient(
        startColor: Int,
        endColor: Int,
        radius: Int = 0,
        orientation: GradientDrawable.Orientation = GradientDrawable.Orientation.TOP_BOTTOM
    ): GradientDrawable {
        return GradientDrawable(orientation, intArrayOf(startColor, endColor)).apply {
            cornerRadius = radius.toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    companion object {
        const val EXTRA_USERNAME = "extra_username"
        const val EXTRA_NAME = "extra_name"
        const val EXTRA_BREED = "extra_breed"
        const val EXTRA_WEIGHT = "extra_weight"
        const val EXTRA_AGE = "extra_age"
        const val EXTRA_MILK = "extra_milk"
        const val EXTRA_STAGE = "extra_stage"
        const val EXTRA_PREGNANT = "extra_pregnant"
    }
}
