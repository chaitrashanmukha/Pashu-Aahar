package com.pashuaahar.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.pashuaahar.R
import com.pashuaahar.data.repository.ProfileStore

class ProfileActivity : Activity() {
    private lateinit var username: String
    private lateinit var profileStore: ProfileStore
    private lateinit var profileImage: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        username = intent.getStringExtra(EXTRA_USERNAME).orEmpty().ifBlank { "Farmer" }
        profileStore = ProfileStore(this)
        setContentView(buildScreen())
        showSavedImage()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PICK_IMAGE && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some gallery apps return non-persistable URIs. The current preview still works.
            }
            profileStore.saveProfileImage(username, uri.toString())
            profileImage.setImageURI(uri)
            toast("Profile picture saved.")
        }
    }

    private fun buildScreen(): View {
        val chooseButton = Button(this).apply {
            text = "Choose profile picture"
            textSize = 17f
            isAllCaps = false
            setTextColor(Colors.primaryDark)
            minHeight = dp(56)
            background = rounded(Colors.accent, dp(16))
            setOnClickListener { openImagePicker() }
        }

        val continueButton = Button(this).apply {
            text = "Continue to cow details"
            textSize = 17f
            isAllCaps = false
            setTextColor(Colors.primaryDark)
            minHeight = dp(56)
            background = rounded(0xFFFFFFFF.toInt(), dp(16), Colors.line)
            setOnClickListener { openMain() }
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(28))
            addView(hero())
            addView(
                card {
                    addView(sectionTitle("Add profile picture"))
                    addView(body("Hi $username, add a photo so each account feels personal. You can skip it and continue."))
                    profileImage = ImageView(this@ProfileActivity).apply {
                        setImageResource(R.drawable.cow_illustration)
                        contentDescription = "Profile picture"
                        adjustViewBounds = true
                        background = rounded(0xFFF8FCF5.toInt(), dp(24), Colors.line)
                        setPadding(dp(16), dp(16), dp(16), dp(16))
                    }
                    addView(
                        profileImage,
                        LinearLayout.LayoutParams(dp(180), dp(180)).apply {
                            gravity = Gravity.CENTER_HORIZONTAL
                            topMargin = dp(20)
                            bottomMargin = dp(20)
                        }
                    )
                    addView(chooseButton, matchWrap())
                    addView(continueButton, matchWrap(top = 12))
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

    private fun showSavedImage() {
        val saved = profileStore.getProfileImage(username) ?: return
        profileImage.setImageURI(Uri.parse(saved))
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_PICK_IMAGE)
    }

    private fun openMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_USERNAME, username)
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
                LinearLayout(this@ProfileActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(
                        TextView(this@ProfileActivity).apply {
                            text = "Profile setup"
                            textSize = 31f
                            setTextColor(0xFFFFFFFF.toInt())
                            setTypeface(typeface, Typeface.BOLD)
                        }
                    )
                    addView(
                        TextView(this@ProfileActivity).apply {
                            text = "Step before cow details"
                            textSize = 16f
                            setTextColor(0xFFE9F7EF.toInt())
                            setPadding(0, dp(8), dp(8), 0)
                        }
                    )
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                ImageView(this@ProfileActivity).apply {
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

    private fun body(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(Colors.text)
            setLineSpacing(4f, 1f)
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
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    companion object {
        const val EXTRA_USERNAME = "extra_username"
        private const val REQUEST_PICK_IMAGE = 45
    }
}
