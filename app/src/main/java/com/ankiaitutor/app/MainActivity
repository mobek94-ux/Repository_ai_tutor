package com.ankiaitutor.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("anki_tutor_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(36), dp(24), dp(24))
            setBackgroundColor(Color.parseColor("#F5F7FA"))
        }

        val title = TextView(this).apply {
            text = "Anki AI Tutor"
            textSize = 26f
            setTextColor(Color.parseColor("#1A237E"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        }

        val subtitle = TextView(this).apply {
            text = "اشرح أسئلة أنكي تلقائياً باستخدام Gemini"
            textSize = 15f
            setTextColor(Color.parseColor("#546E7A"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(24))
        }

        val keyLabel = TextView(this).apply {
            text = "1. أدخل مفتاح Gemini API Key:"
            textSize = 15f
            setTextColor(Color.parseColor("#263238"))
            setPadding(0, 0, 0, dp(8))
        }

        val apiKeyInput = EditText(this).apply {
            hint = "AIzaSy..."
            setText(prefs.getString("api_key", ""))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(10).toFloat()
                setStroke(dp(1), Color.parseColor("#CFD8DC"))
            }
        }

        val saveBtn = Button(this).apply {
            text = "حفظ المفتاح"
            setTextColor(Color.WHITE)
            textSize = 16f
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E88E5"))
                cornerRadius = dp(10).toFloat()
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(12)
                bottomMargin = dp(24)
            }
            layoutParams = params
            setOnClickListener {
                val key = apiKeyInput.text.toString().trim()
                if (key.isEmpty()) {
                    Toast.makeText(this@MainActivity, "اكتب الـ API Key الأول", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().putString("api_key", key).apply()
                    Toast.makeText(this@MainActivity, "تم حفظ المفتاح بنجاح ✓", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val serviceLabel = TextView(this).apply {
            text = "2. فعّل خدمة القراءة التلقائية (إمكانية الوصول):"
            textSize = 15f
            setTextColor(Color.parseColor("#263238"))
            setPadding(0, 0, 0, dp(8))
        }

        val openSettingsBtn = Button(this).apply {
            text = "فتح إعدادات إمكانية الوصول"
            setTextColor(Color.WHITE)
            textSize = 16f
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#43A047"))
                cornerRadius = dp(10).toFloat()
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(20)
            }
            layoutParams = params
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val guide = TextView(this).apply {
            text = "طريقة التشغيل:\n" +
                "• هات مفتاح مجاني من aistudio.google.com واحفظه فوق.\n" +
                "• اضغط الزر الأخضر وفعّل Anki AI Tutor من التطبيقات المثبتة.\n" +
                "• افتح تطبيق AnkiDroid، وأول ما يظهر سؤال هيظهرلك شرحه تلقائياً فوق الشاشة."
            textSize = 14f
            setTextColor(Color.parseColor("#455A64"))
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E8EAF6"))
                cornerRadius = dp(10).toFloat()
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(keyLabel)
        root.addView(apiKeyInput)
        root.addView(saveBtn)
        root.addView(serviceLabel)
        root.addView(openSettingsBtn)
        root.addView(guide)

        val scroll = ScrollView(this).apply {
            addView(root)
        }
        setContentView(scroll)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
