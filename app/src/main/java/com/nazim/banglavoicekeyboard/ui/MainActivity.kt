package com.nazim.banglavoicekeyboard.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.nazim.banglavoicekeyboard.R
import com.nazim.banglavoicekeyboard.engine.ThemeRegistry

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("kb_prefs", Context.MODE_PRIVATE)
        val tf = try {
            Typeface.createFromAsset(assets, "fonts/fn_badhon_anmona.ttf")
        } catch (_: Exception) { null }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0D1114"))
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(44, 54, 44, 60)
        }

        // Header with User Logo + App Name
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 28)
        }
        val logoView = ImageView(this).apply {
            setImageResource(R.drawable.app_logo)
            layoutParams = LinearLayout.LayoutParams(120, 120).apply { setMargins(0, 0, 28, 0) }
        }
        val titleCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        titleCol.addView(TextView(this).apply {
            text = "Nazim Voice Keyboard Pro"
            textSize = 19f
            setTextColor(Color.WHITE)
            tf?.let { typeface = it }
        })
        titleCol.addView(TextView(this).apply {
            text = "Keyboard settings"
            textSize = 13f
            setTextColor(Color.parseColor("#22C5A6"))
        })
        header.addView(logoView)
        header.addView(titleCol)
        root.addView(header)

        // Try it here box (Matches 1000307391.jpg)
        val tryBox = EditText(this).apply {
            hint = "Try it here..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 15f
            tf?.let { typeface = it }
            setPadding(32, 26, 32, 26)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#101619"))
                setStroke(3, Color.parseColor("#166556"))
                cornerRadius = 24f
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 28) }
        }
        root.addView(tryBox)

        // Gradient Theme Banner
        val curTheme = ThemeRegistry.getById(prefs.getString("theme", "dark-charcoal") ?: "dark-charcoal")
        val themeBanner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 30, 36, 30)
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.parseColor("#7C3AED"), Color.parseColor("#EC4899"), Color.parseColor("#F97316"))
            ).apply { cornerRadius = 36f }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }
        val themeTitle = TextView(this).apply {
            text = "Keyboard theme (Tap to change)"
            textSize = 15f
            setTextColor(Color.WHITE)
        }
        val themeSub = TextView(this).apply {
            text = curTheme.name
            textSize = 12f
            setTextColor(Color.parseColor("#F1F5F9"))
        }
        themeBanner.addView(themeTitle)
        themeBanner.addView(themeSub)
        themeBanner.setOnClickListener {
            val cur = prefs.getString("theme", "dark-charcoal") ?: "dark-charcoal"
            val idx = ThemeRegistry.themes.indexOfFirst { it.id == cur }
            val next = ThemeRegistry.themes[(idx + 1) % ThemeRegistry.themes.size]
            prefs.edit().putString("theme", next.id).apply()
            themeSub.text = next.name
            Toast.makeText(this, "Theme: " + next.name, Toast.LENGTH_SHORT).show()
        }
        root.addView(themeBanner)

        fun addSection(txt: String) {
            root.addView(TextView(this).apply {
                text = txt
                textSize = 13f
                setTextColor(Color.parseColor("#94A3B8"))
                setPadding(8, 22, 0, 10)
            })
        }

        fun addBtn(txt: String, onClick: () -> Unit) {
            root.addView(Button(this).apply {
                text = txt
                isAllCaps = false
                setTextColor(Color.WHITE)
                tf?.let { typeface = it }
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#181D22"))
                    setStroke(2, Color.parseColor("#262D34"))
                    cornerRadius = 24f
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 8, 0, 8) }
                setOnClickListener { onClick() }
            })
        }

        addSection("Setup Keyboard")
        addBtn("১. কীবোর্ড চালু করুন (Enable Keyboard)") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        addBtn("২. ডিফল্ট কীবোর্ড নির্বাচন করুন (Select Keyboard)") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
        addBtn("৩. মাইক্রোফোন অনুমতি দিন (Voice Permission)") {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
            } else {
                Toast.makeText(this, "মাইক্রোফোন অনুমতি দেওয়া আছে", Toast.LENGTH_SHORT).show()
            }
        }

        addSection("Languages and layouts")
        listOf("bn" to "বাংলা (FN Badhon Anmona)", "en" to "English (QWERTY)", "hi" to "हिन्दी", "ar" to "العربية").forEach { (code, name) ->
            root.addView(Switch(this).apply {
                text = name
                isChecked = prefs.getBoolean("lang_" + code, true)
                setTextColor(Color.WHITE)
                tf?.let { typeface = it }
                setPadding(16, 18, 16, 18)
                setOnCheckedChangeListener { _, checked ->
                    prefs.edit().putBoolean("lang_" + code, checked).apply()
                }
            })
        }

        addSection("How typing feels")
        root.addView(Switch(this).apply {
            text = "অটো দাঁড়ি ও কমা (Auto Punctuation)"
            isChecked = prefs.getBoolean("auto_punc", true)
            setTextColor(Color.WHITE)
            tf?.let { typeface = it }
            setPadding(16, 18, 16, 18)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("auto_punc", checked).apply()
            }
        })
        root.addView(Switch(this).apply {
            text = "Vibrate on keypress"
            isChecked = prefs.getBoolean("vibrate", true)
            setTextColor(Color.WHITE)
            setPadding(16, 18, 16, 18)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("vibrate", checked).apply()
            }
        })

        scroll.addView(root)
        setContentView(scroll)
    }
}
