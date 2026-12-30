package com.jarvis.ai

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var chat: LinearLayout
    private lateinit var input: EditText
    private lateinit var status: TextView
    private lateinit var tts: TextToSpeech

    private val cyan = Color.rgb(0, 220, 255)
    private val dark = Color.rgb(3, 9, 24)
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 15, 16, 12)
            setBackgroundColor(dark)
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 34f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            setPadding(0, 12, 0, 4)
        }

        val subtitle = TextView(this).apply {
            text = "PERSONAL AI ASSISTANT"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        status = TextView(this).apply {
            text = "● SYSTEM ONLINE"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
            setPadding(0, 12, 0, 12)
        }

        val robot = TextView(this).apply {
            text = "◉"
            textSize = 75f
            gravity = Gravity.CENTER
            setTextColor(cyan)
        }

        chat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 10, 10, 10)
        }

        val scroll = ScrollView(this).apply {
            addView(chat)
            background = panel()
        }

        input = EditText(this).apply {
            hint = "Ба JARVIS нависед..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setPadding(14, 10, 14, 10)
            background = panel()
            maxLines = 3
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(robot)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(input)
        root.addView(makeButton("➤ SEND MESSAGE") {
            val message = input.text.toString()
            input.text.clear()
            processCommand(message)
        })

        root.addView(makeButton("🎤 VOICE COMMAND") {
            startVoice()
        })

        root.addView(makeButton("▶ YOUTUBE") {
            openUrl("https://www.youtube.com")
        })

        root.addView(makeButton("🌐 GOOGLE") {
            openUrl("https://www.google.com")
        })

        root.addView(makeButton("📷 CAMERA") {
            openCamera()
        })

        root.addView(makeButton("⚙ SETTINGS") {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        })

        root.addView(makeButton("🧮 CALCULATOR") {
            openCalculator()
        })

        root.addView(makeButton("CLEAR CHAT") {
            chat.removeAllViews()
            addMessage("JARVIS", "Суҳбат тоза шуд.")
        })

        setContentView(root)

        addMessage(
            "JARVIS",
            "Салом! Ман JARVIS ҳастам. Ба шумо чӣ ёрӣ расонам?"
        )
    }

    private fun panel(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.rgb(10, 22, 45))
            setStroke(2, cyan)
            cornerRadius = 18f
        }
    }

    private fun makeButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 12f
            setTextColor(cyan)
            background = panel()

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52
            ).apply {
                setMargins(0, 4, 0, 4)
            }

            setOnClickListener { action() }
        }
    }

    private fun addMessage(sender: String, message: String) {
        val view = TextView(this).apply {
            text = "$sender:\n$message"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
            background = panel()
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 6, 0, 6)
        chat.addView(view, params)
    }

    private fun processCommand(raw: String) {
        val message = raw.trim()
        if (message.isEmpty()) return

        addMessage("YOU", message)

        val command = message.lowercase(Locale.ROOT)

        when {
            command.contains("салом") ||
            command.contains("hello") ->
                reply("Салом! Чӣ ёрӣ лозим аст?")

            command.contains("номат") ->
                reply("Номи ман JARVIS аст.")

            command.contains("ту кистӣ") ->
                reply("Ман ёрдамчии рақамии JARVIS ҳастам.")

            command.contains("соат") ||
            command.contains("time") ->
                reply("Соат: " + SimpleDateFormat(
                    "HH:mm",
                    Locale.getDefault()
                ).format(Date()))

            command.contains("сана") ||
            command.contains("date") ->
                reply("Сана: " + SimpleDateFormat(
                    "dd.MM.yyyy",
                    Locale.getDefault()
                ).format(Date()))

            command.contains("ютуб") ||
            command.contains("youtube") -> {
                openUrl("https://www.youtube.com")
                reply("YouTube кушода мешавад.")
            }

            command.contains("google") ||
            command.contains("ҷустуҷӯ") -> {
                openUrl(
                    "https://www.google.com/search?q=" +
                    Uri.encode(message)
                )
                reply("Ҷустуҷӯ оғоз шуд.")
            }

            command.contains("камера") -> {
                openCamera()
                reply("Камера кушода мешавад.")
            }

            command.contains("танзимот") -> {
                startActivity(Intent(Settings.ACTION_SETTINGS))
                reply("Танзимот кушода шуд.")
            }

            command.contains("ҳисобкунак") ||
            command.contains("калькулятор") -> openCalculator()

            command.contains("обу ҳаво") ||
            command.contains("weather") -> {
                openUrl("https://www.google.com/search?q=weather")
                reply("Обу ҳаво ҷустуҷӯ мешавад.")
            }

            command.contains("хабар") ||
            command.contains("news") -> {
                openUrl("https://news.google.com")
                reply("Хабарҳо кушода мешаванд.")
            }

            command.contains("ташаккур") ->
                reply("Марҳамат!")

            command.contains("хайр") ->
                reply("То дидор!")

            else ->
                reply(
                    "Ман фармонро қабул кардам. Барои ҷавобҳои интеллектуалӣ бояд AI ба сервер пайваст карда шавад."
                )
        }
    }

    private fun reply(message: String) {
        addMessage("JARVIS", message)
        speak(message)
    }

    private fun speak(message: String) {
        if (ttsReady) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "JARVIS"
            )
        }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            val language = tts.setLanguage(Locale("ru"))
            ttsReady = language >= TextToSpeech.LANG_AVAILABLE
        }
    }

    private fun startVoice() {
        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "tg-TJ"
            )

            startActivityForResult(intent, 101)

        } catch (e: Exception) {
            reply("Шинохтани овоз дастрас нест.")
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            )
        } catch (e: Exception) {
            reply("Саҳифа кушода нашуд.")
        }
    }

    private fun openCamera() {
        try {
            startActivity(
                Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            )
        } catch (e: Exception) {
            reply("Камера дастрас нест.")
        }
    }

    private fun openCalculator() {
        val intent = packageManager.getLaunchIntentForPackage(
            "com.google.android.calculator"
        )

        if (intent != null) {
            startActivity(intent)
        } else {
            reply("Ҳисобкунак ёфт нашуд.")
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 101 && resultCode == RESULT_OK) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            processCommand(results?.firstOrNull().orEmpty())
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
