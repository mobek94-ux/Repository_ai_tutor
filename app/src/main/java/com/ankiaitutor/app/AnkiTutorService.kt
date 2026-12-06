package com.ankiaitutor.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class AnkiTutorService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var overlayView: LinearLayout? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var contentScroll: ScrollView? = null
    private var explanationText: TextView? = null
    private var toggleBtn: Button? = null

    private var isExpanded = true
    private var lastQuestion = ""

    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private var pendingRunnable: Runnable? = null

    private val ignoredWords = setOf(
        "show answer", "again", "hard", "good", "easy",
        "إظهار الإجابة", "مرة أخرى", "صعب", "جيد", "سهل",
        "ankidroid", "more options", "navigate up"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg != "com.ichi2.anki") return

        pendingRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingRunnable = Runnable { processCurrentScreen() }
        mainHandler.postDelayed(pendingRunnable!!, 1000)
    }

    private fun processCurrentScreen() {
        val root = rootInActiveWindow ?: return
        val texts = mutableListOf<String>()
        collectText(root, texts)

        val cleaned = texts
            .map { it.trim() }
            .filter { it.length >= 4 }
            .filter { !ignoredWords.contains(it.lowercase()) }
            .filter { !it.matches(Regex("^[0-9:+\\-\\s]+$")) }
            .distinct()
            .joinToString("\n")
            .take(1200)

        if (cleaned.length < 10 || cleaned == lastQuestion) return
        lastQuestion = cleaned

        showOverlay("جاري تبسيط السؤال بواسطة Gemini...")
        askGemini(cleaned)
    }

    private fun collectText(node: AccessibilityNodeInfo?, out: MutableList<String>) {
        if (node == null) return
        val cls = node.className?.toString() ?: ""
        if (!cls.contains("Button", ignoreCase = true)) {
            val txt = node.text?.toString()?.trim()
            if (!txt.isNullOrEmpty()) {
                out.add(txt)
            } else {
                val desc = node.contentDescription?.toString()?.trim()
                if (!desc.isNullOrEmpty()) {
                    out.add(desc)
                }
            }
        }
        for (i in 0 until node.childCount) {
            collectText(node.getChild(i), out)
        }
    }

    private fun askGemini(questionText: String) {
        val prefs = getSharedPreferences("anki_tutor_prefs", Context.MODE_PRIVATE)
        val apiKey = prefs.getString("api_key", "")?.trim().orEmpty()

        if (apiKey.isEmpty()) {
            showOverlay("من فضلك افتح تطبيق Anki AI Tutor وأضف Gemini API Key أولاً.")
            return
        }

        executor.execute {
            try {
                val endpoint =
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    doOutput = true
                    connectTimeout = 15000
                    readTimeout = 20000
                }

                val prompt = "أنت معلم ذكي ومبسط. اشرح بطاقة أنكي التالية بشرح بسيط ومختصر جداً باللغة العربية (في 3 إلى 5 نقاط أو جمل سهلة الفهم) بدون حشو:\n\n$questionText"

                val body = JSONObject().put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )

                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                    it.write(body.toString())
                }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val response = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use {
                    it.readText()
                }
                conn.disconnect()

                if (code in 200..299) {
                    val json = JSONObject(response)
                    val reply = json.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")
                        .trim()
                    mainHandler.post { showOverlay(reply) }
                } else {
                    mainHandler.post {
                        showOverlay("خطأ من Gemini (كود $code). تأكد من صحة الـ API Key والإنترنت.")
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    showOverlay("تعذر الاتصال بـ Gemini: ${e.message}")
                }
            }
        }
    }

    private fun showOverlay(text: String) {
        if (overlayView == null) {
            createOverlay()
        }
        explanationText?.text = text
        overlayView?.visibility = View.VISIBLE
    }

    private fun createOverlay() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F21E293B"))
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), Color.parseColor("#38BDF8"))
            }
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val headerTitle = TextView(this).apply {
            text = "✨ شرح Gemini"
            textSize = 14f
            setTextColor(Color.parseColor("#38BDF8"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val collapseBtn = Button(this).apply {
            text = "تصغير"
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(dp(8), dp(2), dp(8), dp(2))
            minimumHeight = 0
            minimumWidth = 0
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#334155"))
                cornerRadius = dp(8).toFloat()
            }
            setOnClickListener { toggleOverlay() }
        }
        toggleBtn = collapseBtn

        val closeBtn = Button(this).apply {
            text = "✕"
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(dp(10), dp(2), dp(10), dp(2))
            minimumHeight = 0
            minimumWidth = 0
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#DC2626"))
                cornerRadius = dp(8).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { leftMargin = dp(6) }
            setOnClickListener {
                overlayView?.visibility = View.GONE
            }
        }

        header.addView(headerTitle)
        header.addView(collapseBtn)
        header.addView(closeBtn)

        val bodyText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, dp(8), 0, dp(4))
        }
        explanationText = bodyText

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(160)
            )
            addView(bodyText)
        }
        contentScroll = scroll

        container.addView(header)
        container.addView(scroll)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = dp(70)
        }

        overlayView = container
        overlayParams = params
        try {
            windowManager?.addView(container, params)
        } catch (_: Exception) {
        }
    }

    private fun toggleOverlay() {
        isExpanded = !isExpanded
        contentScroll?.visibility = if (isExpanded) View.VISIBLE else View.GONE
        toggleBtn?.text = if (isExpanded) "تصغير" else "إظهار"
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        pendingRunnable?.let { mainHandler.removeCallbacks(it) }
        executor.shutdownNow()
        try {
            overlayView?.let { windowManager?.removeView(it) }
        } catch (_: Exception) {
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
