package com.example.ankiaitutor

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val layout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(32, 32, 32, 32)
        setBackgroundColor(Color.WHITE)
    }

    val title = TextView(this).apply {
        text = "Anki AI Tutor"
        textSize = 28f
        setTextColor(Color.BLACK)
        gravity = Gravity.CENTER
    }

    val subtitle = TextView(this).apply {
        text = "Your personal medical study companion"
        textSize = 16f
        setTextColor(Color.DKGRAY)
        gravity = Gravity.CENTER
    }

    layout.addView(title)
    layout.addView(subtitle)

    setContentView(layout)
}
}
