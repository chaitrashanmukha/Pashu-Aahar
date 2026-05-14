package com.pashuaahar.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import com.pashuaahar.R
import com.pashuaahar.data.model.Cow
import com.pashuaahar.data.model.CowBreed
import com.pashuaahar.data.model.LactationStage
import com.pashuaahar.data.repository.CowHistoryStore
import com.pashuaahar.data.repository.ProfileStore

class MainActivity : Activity() {
    private var selectedBreed = CowBreed.JERSEY
    private var selectedStage = LactationStage.EARLY
    private lateinit var username: String
    private lateinit var cowHistoryStore: CowHistoryStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        username = intent.getStringExtra(EXTRA_USERNAME).orEmpty().ifBlank { "Farmer" }
        cowHistoryStore = CowHistoryStore(this)
        setContentView(buildScreen())
    }

    private fun buildScreen(): View {
        val nameInput = input("Cow name", "Lakshmi", InputType.TYPE_CLASS_TEXT)
        val weightInput = input("Weight in kg", "400", decimalInputType())
        val ageInput = input("Age in months", "48", InputType.TYPE_CLASS_NUMBER)
        val milkInput = input("Milk liters per day", "15", decimalInputType())
        val pregnantInput = CheckBox(this).apply {
            text = getString(R.string.pregnant)
            textSize = 17f
            setTextColor(Colors.text)
            setPadding(0, dp(10), 0, dp(10))
        }

        val breedSpinner = spinner(CowBreed.entries.map { it.displayName }) { index ->
            selectedBreed = CowBreed.entries[index]
        }
        val stageSpinner = spinner(LactationStage.entries.map { it.displayName }) { index ->
            selectedStage = LactationStage.entries[index]
        }

        val calculateButton = Button(this).apply {
            text = getString(R.string.calculate_recipe)
            textSize = 18f
            setTextColor(Colors.primaryDark)
            isAllCaps = false
            minHeight = dp(58)
            background = rounded(Colors.accent, dp(16))
            setOnClickListener {
                val cow = Cow(
                    name = nameInput.text.toString().ifBlank { "Lakshmi" },
                    breed = selectedBreed,
                    weightKg = weightInput.doubleOrDefault(400.0),
                    ageMonths = ageInput.intOrDefault(48),
                    milkYieldLiters = milkInput.doubleOrDefault(15.0),
                    lactationStage = selectedStage,
                    pregnancyStatus = pregnantInput.isChecked
                )
                cowHistoryStore.saveCow(username, cow)
                val intent = Intent(this@MainActivity, ResultActivity::class.java).apply {
                    putExtra(ResultActivity.EXTRA_USERNAME, username)
                    putExtra(ResultActivity.EXTRA_NAME, cow.name)
                    putExtra(ResultActivity.EXTRA_BREED, cow.breed.name)
                    putExtra(ResultActivity.EXTRA_WEIGHT, cow.weightKg)
                    putExtra(ResultActivity.EXTRA_AGE, cow.ageMonths)
                    putExtra(ResultActivity.EXTRA_MILK, cow.milkYieldLiters)
                    putExtra(ResultActivity.EXTRA_STAGE, cow.lactationStage.name)
                    putExtra(ResultActivity.EXTRA_PREGNANT, cow.pregnancyStatus)
                }
                startActivity(intent)
            }
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(28))
            addView(hero())
            addView(
                card {
                    addView(stepText("Step 1 of 2"))
                    addView(sectionTitle("Cow profile"))
                    addView(body("Logged in as $username. Saved cows: ${cowHistoryStore.getCowCount(username)}"))
                    addView(body("Fill the basic details. The feed plan will open on the next page."))
                    addView(label("Name"))
                    addView(nameInput)
                    addView(label("Breed"))
                    addView(breedSpinner)
                },
                matchWrap(top = 18)
            )
            addView(
                card {
                    addView(sectionTitle("Milk and body details"))
                    addView(label("Weight and age"))
                    addView(row(weightInput, ageInput))
                    addView(label("Milk and pregnancy"))
                    addView(row(milkInput, pregnantInput))
                    addView(label("Lactation stage"))
                    addView(stageSpinner)
                },
                matchWrap(top = 14)
            )
            addView(calculateButton, matchWrap(top = 18))
        }

        return ScrollView(this).apply {
            isFillViewport = true
            background = gradient(Colors.background, Colors.backgroundDeep)
            addView(content)
        }
    }

    private fun hero(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = gradient(Colors.primaryDark, Colors.primary, dp(22), GradientDrawable.Orientation.LEFT_RIGHT)

            addView(
                LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(
                        TextView(this@MainActivity).apply {
                            text = getString(R.string.app_name)
                            textSize = 33f
                            setTextColor(0xFFFFFFFF.toInt())
                            setTypeface(typeface, Typeface.BOLD)
                        }
                    )
                    addView(
                        TextView(this@MainActivity).apply {
                            text = getString(R.string.app_tagline)
                            textSize = 16f
                            setTextColor(0xFFE9F7EF.toInt())
                            setPadding(0, dp(8), dp(8), 0)
                        }
                    )
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )

            addView(
                ImageView(this@MainActivity).apply {
                    val profileUri = ProfileStore(this@MainActivity).getProfileImage(username)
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
                LinearLayout.LayoutParams(dp(98), dp(98))
            )
        }
    }

    private fun card(content: LinearLayout.() -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(Colors.surface, dp(18), Colors.line)
            content()
        }
    }

    private fun row(left: View, right: View): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(left, weightWrap(right = 8))
            addView(right, weightWrap(left = 8))
        }
    }

    private fun stepText(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(Colors.primary)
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

    private fun label(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(Colors.muted)
            setPadding(0, dp(16), 0, dp(6))
        }
    }

    private fun body(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(Colors.text)
            setLineSpacing(4f, 1f)
        }
    }

    private fun input(hint: String, value: String, type: Int): EditText {
        return EditText(this).apply {
            this.hint = hint
            setText(value)
            inputType = type
            textSize = 17f
            setSingleLine(true)
            minHeight = dp(54)
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(Colors.input, dp(14), Colors.line)
        }
    }

    private fun spinner(labels: List<String>, onSelect: (Int) -> Unit): Spinner {
        return Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                labels
            )
            minimumHeight = dp(54)
            background = rounded(Colors.input, dp(14), Colors.line)
            setPadding(dp(10), 0, dp(10), 0)
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    onSelect(position)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
        }
    }

    private fun matchWrap(top: Int = 0): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = top
        }
    }

    private fun weightWrap(left: Int = 0, right: Int = 0): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            leftMargin = dp(left)
            rightMargin = dp(right)
            topMargin = dp(4)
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

    private fun decimalInputType(): Int {
        return InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun EditText.doubleOrDefault(default: Double): Double {
        return text.toString().toDoubleOrNull() ?: default
    }

    private fun EditText.intOrDefault(default: Int): Int {
        return text.toString().toIntOrNull() ?: default
    }

    companion object {
        const val EXTRA_USERNAME = "extra_username"
    }
}
