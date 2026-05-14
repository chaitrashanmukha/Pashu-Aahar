package com.pashuaahar.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.pashuaahar.R
import com.pashuaahar.data.repository.UserStore

class LoginActivity : Activity() {
    private lateinit var userStore: UserStore
    private var isSignUpMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userStore = UserStore(this)
        setContentView(buildScreen())
    }

    private fun buildScreen(): View {
        val usernameInput = input("Username", InputType.TYPE_CLASS_TEXT)
        val contactInput = input("Phone number or email", InputType.TYPE_CLASS_TEXT)
        val passwordInput = input("Password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val titleText = sectionTitle("Login")
        val subtitleText = body("Welcome back. Login to continue tracking cow details.")
        val primaryButton = Button(this)
        val switchButton = Button(this)
        val forgotButton = Button(this)

        fun refreshMode() {
            titleText.text = if (isSignUpMode) "Create account" else "Login"
            subtitleText.text = if (isSignUpMode) {
                "Create a local account with username, phone/email, and password."
            } else {
                "Welcome back. Login to continue tracking cow details."
            }
            contactInput.visibility = if (isSignUpMode) View.VISIBLE else View.GONE
            primaryButton.text = if (isSignUpMode) "Sign up" else "Login"
            switchButton.text = if (isSignUpMode) "Already have an account? Login" else "New user? Create account"
        }

        primaryButton.apply {
            textSize = 18f
            isAllCaps = false
            setTextColor(Colors.primaryDark)
            minHeight = dp(56)
            background = rounded(Colors.accent, dp(16))
            setOnClickListener {
                val username = usernameInput.text.toString()
                val contact = contactInput.text.toString()
                val password = passwordInput.text.toString()
                if (isSignUpMode) {
                    if (userStore.createAccount(username, contact, password)) {
                        openMain(username)
                    } else {
                        toast("Use a new username, contact, and password of at least 4 characters.")
                    }
                } else {
                    if (userStore.login(username, password)) {
                        openMain(username)
                    } else {
                        toast("Username or password is incorrect.")
                    }
                }
            }
        }

        switchButton.apply {
            textSize = 15f
            isAllCaps = false
            setTextColor(Colors.primary)
            background = rounded(0x00000000, dp(16))
            setOnClickListener {
                isSignUpMode = !isSignUpMode
                refreshMode()
            }
        }

        forgotButton.apply {
            text = "Forgot password?"
            textSize = 15f
            isAllCaps = false
            setTextColor(Colors.muted)
            background = rounded(0x00000000, dp(16))
            setOnClickListener {
                val message = userStore.passwordHint(usernameInput.text.toString())
                    ?: "No account found for this username. Please create a new account."
                toast(message)
            }
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(28))
            addView(hero())
            addView(
                card {
                    addView(titleText)
                    addView(subtitleText)
                    addView(label("Username"))
                    addView(usernameInput)
                    addView(label("Phone or email"))
                    addView(contactInput)
                    addView(label("Password"))
                    addView(passwordInput)
                    addView(primaryButton, matchWrap(top = 20))
                    addView(forgotButton, matchWrap(top = 8))
                    addView(switchButton, matchWrap(top = 4))
                },
                matchWrap(top = 18)
            )
        }

        refreshMode()
        return ScrollView(this).apply {
            isFillViewport = true
            background = gradient(Colors.background, Colors.backgroundDeep)
            addView(content)
        }
    }

    private fun openMain(username: String) {
        val cleanUsername = username.trim().ifBlank { "Farmer" }
        val intent = Intent(this, ProfileActivity::class.java).apply {
            putExtra(ProfileActivity.EXTRA_USERNAME, cleanUsername)
        }
        startActivity(intent)
        finish()
    }

    private fun hero(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = gradient(Colors.primaryDark, Colors.primary, dp(22), GradientDrawable.Orientation.LEFT_RIGHT)
            addView(
                LinearLayout(this@LoginActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(
                        TextView(this@LoginActivity).apply {
                            text = getString(R.string.app_name)
                            textSize = 33f
                            setTextColor(0xFFFFFFFF.toInt())
                            setTypeface(typeface, Typeface.BOLD)
                        }
                    )
                    addView(
                        TextView(this@LoginActivity).apply {
                            text = "Personal feed records for every farmer"
                            textSize = 16f
                            setTextColor(0xFFE9F7EF.toInt())
                            setPadding(0, dp(8), dp(8), 0)
                        }
                    )
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                ImageView(this@LoginActivity).apply {
                    setImageResource(R.drawable.app_logo)
                    contentDescription = "Pashu-Aahar logo"
                    adjustViewBounds = true
                    background = rounded(0x22FFFFFF, dp(18))
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                },
                LinearLayout.LayoutParams(dp(94), dp(94))
            )
        }
    }

    private fun card(content: LinearLayout.() -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(Colors.surfaceWarm, dp(18), Colors.line)
            content()
        }
    }

    private fun sectionTitle(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 24f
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

    private fun input(hint: String, type: Int): EditText {
        return EditText(this).apply {
            this.hint = hint
            inputType = type
            textSize = 17f
            setSingleLine(true)
            minHeight = dp(54)
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(Colors.input, dp(14), Colors.line)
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

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
