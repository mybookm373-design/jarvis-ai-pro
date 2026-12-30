package com.jarvis.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

class MainActivity : Activity() {

    private lateinit var answer: TextView
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech

    private var ttsReady = false

    private val cyan = Color.rgb(0, 220, 255)
    private val dark = Color.rgb(3, 9, 24)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        tts = TextToSpeech(this) { result ->
            if (result == TextToSpeech.SUCCESS) {
                ttsReady = tts.setLanguage(Locale("ru")) >=
                        TextToSpeech.LANG_AVAILABLE
            }
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.setPadding(22, 25, 22, 25)
        root.setBackgroundColor(dark)

        val scroll = ScrollView(this)
        scroll.addView(root)

        val title = TextView(this)
        title.text = "J.A.R.V.I.S"
        title.textSize = 36f
        title.typeface = Typeface.DEFAULT_BOLD
        title.setTextColor(cyan)
        title.gravity = Gravity.CENTER

        val subtitle = TextView(this)
        subtitle.text = "PERSONAL AI ASSISTANT"
        subtitle.textSize = 13f
        subtitle.setTextColor(Color.LTGRAY)
        subtitle.gravity = Gravity.CENTER

        val status = TextView(this)
        status.text = "\n● SYSTEM ONLINE\n"
        status.textSize = 16f
        status.setTextColor(Color.GREEN)
        status.gravity = Gravity.CENTER

        val circle = TextView(this)
        circle.text = "◉"
        circle.textSize = 110f
        circle.setTextColor(cyan)
        circle.gravity = Gravity.CENTER
        circle.setPadding(0, 20, 0, 20)

        val listening = TextView(this)
        listening.text = "JARVIS IS READY"
        listening.textSize = 14f
        listening.setTextColor(cyan)
        listening.gravity = Gravity.CENTER

        answer = TextView(this)
        answer.text = "Салом! Ман JARVIS ҳастам."
        answer.textSize = 17f
        answer.setTextColor(Color.WHITE)
        answer.gravity = Gravity.CENTER
        answer.setPadding(15, 20, 15, 20)
        answer.background = makeBox()

        input = EditText(this)
        input.hint = "Ба JARVIS фармон диҳед..."
        input.setHintTextColor(Color.GRAY)
        input.setTextColor(Color.WHITE)
        input.setSingleLine(true)
        input.setPadding(18, 15, 18, 15)
        input.background = makeBox()

        val send = makeButton("SEND MESSAGE")
        val voice = makeButton("🎤 VOICE COMMAND")
        val settings = makeButton("⚙ OPEN SETTINGS")
        val camera = makeButton("📷 OPEN CAMERA")
        val youtube = makeButton("▶ OPEN YOUTUBE")
        val browser = makeButton("🌐 OPEN BROWSER")

        send.setOnClickListener {
            respond(input.text.toString())
        }

        voice.setOnClickListener {
            startVoice()
        }

        settings.setOnClickListener {
            openSettings()
        }

        camera.setOnClickListener {
            openCamera()
        }

        youtube.setOnClickListener {
            openYouTube()
        }

        browser.setOnClickListener {
            openBrowser()
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(circle)
        root.addView(listening)
        root.addView(answer)
        root.addView(input)
        root.addView(send)
        root.addView(voice)
        root.addView(settings)
        root.addView(camera)
        root.addView(youtube)
        root.addView(browser)

        setContentView(scroll)
    }

    private fun makeBox(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.rgb(10, 22, 45))
            setStroke(2, cyan)
            cornerRadius = 22f
        }
    }

    private fun makeButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            textSize = 13f
            isAllCaps = false
            setTextColor(cyan)
            background = makeBox()

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                58
            )

            params.setMargins(0, 8, 0, 8)
            layoutParams = params
        }
    }

    private fun startVoice() {
        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "tg-TJ"
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            startActivityForResult(intent, 100)

        } catch (e: Exception) {
            answer.text = "Шинохтани овоз дастрас нест."
        }
    }

    private fun respond(text: String) {

        val message = text.trim().lowercase()

        when {

            message.contains("youtube") ||
            message.contains("ютуб") ->
                openYouTube()

            message.contains("камера") ->
                openCamera()

            message.contains("танзимот") ->
                openSettings()

            message.contains("браузер") ||
            message.contains("интернет") ->
                openBrowser()

            message.contains("ҳисобкунак") ||
            message.contains("калькулятор") ->
                openCalculator()

            message.contains("салом") ->
                speak("Салом! Ман JARVIS ҳастам.")

            message.contains("номат") ->
                speak("Номи ман JARVIS аст.")

            message.contains("ту кистӣ") ->
                speak("Ман ёрдамчии шахсии JARVIS ҳастам.")

            message.contains("соат") ->
                speak(
                    "Соати ҳозира: " +
                    SimpleDateFormat(
                        "HH:mm",
                        Locale.getDefault()
                    ).format(Date())
                )

            message.contains("сана") ->
                speak(
                    "Имрӯз: " +
                    SimpleDateFormat(
                        "dd.MM.yyyy",
                        Locale.getDefault()
                    ).format(Date())
                )

            message.contains("ташаккур") ->
                speak("Марҳамат!")

            message.contains("хайр") ->
                speak("Хайр! То дидор.")

            message.isEmpty() ->
                speak("Лутфан фармон диҳед.")

            else ->
                speak("Фармони шумо қабул шуд. " +
                      "Ин имконият ҳоло дастрас нест.")
        }

        input.text.clear()
    }

    private fun speak(text: String) {
        answer.text = text

        if (ttsReady) {
            tts.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "jarvis"
            )
        }
    }

    private fun openSettings() {
        startActivity(
            Intent(Settings.ACTION_SETTINGS)
        )
    }

    private fun openCamera() {
        try {
            startActivity(
                Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            )
        } catch (e: Exception) {
            answer.text = "Камера дастрас нест."
        }
    }

    private fun openYouTube() {
        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com")
            )
            startActivity(intent)
        } catch (e: Exception) {
            answer.text = "YouTube кушода нашуд."
        }
    }

    private fun openBrowser() {
        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com")
            )
            startActivity(intent)
        } catch (e: Exception) {
            answer.text = "Браузер кушода нашуд."
        }
    }

    private fun openCalculator() {
        val intent = packageManager
            .getLaunchIntentForPackage(
                "com.google.android.calculator"
            )

        if (intent != null) {
            startActivity(intent)
        } else {
            answer.text = "Ҳисобкунак ёфт нашуд."
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (requestCode == 100 && resultCode == RESULT_OK) {

            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val spoken = results?.firstOrNull() ?: ""

            input.setText(spoken)
            respond(spoken)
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
