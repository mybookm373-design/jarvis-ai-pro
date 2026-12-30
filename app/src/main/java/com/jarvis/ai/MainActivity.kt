package com.jarvis.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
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
import android.view.View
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
    private val white = Color.WHITE

    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 20, 18, 15)
            setBackgroundColor(dark)
        }

        val header = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 34f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            setPadding(0, 10, 0, 5)
        }

        val subtitle = TextView(this).apply {
            text = "PERSONAL ARTIFICIAL INTELLIGENCE"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        status = TextView(this).apply {
            text = "● SYSTEM ONLINE"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
            setPadding(0, 15, 0, 15)
        }

        val robot = TextView(this).apply {
            text = "◉"
            textSize = 85f
            gravity = Gravity.CENTER
            setTextColor(cyan)
        }

        chat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
        }

        val scroll = ScrollView(this).apply {
            addView(chat)
            background = box()
        }

        input = EditText(this).apply {
            hint = "Ба JARVIS нависед..."
            setHintTextColor(Color.GRAY)
            setTextColor(white)
            textSize = 16f
            setPadding(15, 12, 15, 12)
            background = box()
            maxLines = 3
        }

        val send = button("➤ SEND MESSAGE") {
            val message = input.text.toString()
            input.text.clear()
            processCommand(message)
        }

        val voice = button("🎤 VOICE COMMAND") {
            startVoice()
        }

        val wake = button("⚡ HEY JARVIS") {
            startWakeService()
        }

        val stop = button("■ STOP MICROPHONE") {
            stopWakeService()
        }

        val youtube = button("▶ YOUTUBE") {
            openUrl("https://www.youtube.com")
        }

        val google = button("🌐 GOOGLE SEARCH") {
            openUrl("https://www.google.com")
        }

        val camera = button("📷 CAMERA") {
            openCamera()
        }

        val settings = button("⚙ SETTINGS") {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }

        val calculator = button("🧮 CALCULATOR") {
            openCalculator()
        }

        val clear = button("CLEAR CHAT") {
            chat.removeAllViews()
            addMessage("JARVIS", "Суҳбат тоза карда шуд.")
        }

        root.addView(header)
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
        root.addView(send)
        root.addView(voice)
        root.addView(wake)
        root.addView(stop)
        root.addView(youtube)
        root.addView(google)
        root.addView(camera)
        root.addView(settings)
        root.addView(calculator)
        root.addView(clear)

        setContentView(root)

        addMessage(
            "JARVIS",
            "Салом! Ман JARVIS ҳастам. Ба шумо чӣ ёрӣ расонам?"
        )
    }

    private fun box(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.rgb(10, 22, 45))
            setStroke(2, cyan)
            cornerRadius = 20f
        }
    }

    private fun button(
        text: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            this.text = text
            textSize = 12f
            isAllCaps = false
            setTextColor(cyan)
            background = box()

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                55
            ).apply {
                setMargins(0, 5, 0, 5)
            }

            setOnClickListener { action() }
        }
    }

    private fun addMessage(
        sender: String,
        message: String
    ) {
        val view = TextView(this).apply {
            text = "$sender:\n$message"
            textSize = 16f
            setTextColor(white)
            setPadding(15, 12, 15, 12)
            background = box()
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 7, 0, 7)
        chat.addView(view, params)
    }

    private fun processCommand(raw: String) {

        val message = raw.trim()
        val command = message.lowercase(Locale.ROOT)

        if (message.isBlank()) return

        addMessage("YOU", message)

        when {

            command.contains("салом") ->
                reply("Салом! Ман JARVIS ҳастам.")

            command.contains("номат") ->
                reply("Номи ман JARVIS аст.")

            command.contains("ту кистӣ") ->
                reply("Ман ёрдамчии шахсии JARVIS ҳастам.")

            command.contains("соат") ->
                reply(
                    "Соат: " +
                    SimpleDateFormat(
                        "HH:mm",
                        Locale.getDefault()
                    ).format(Date())
                )

            command.contains("сана") ->
                reply(
                    "Сана: " +
                    SimpleDateFormat(
                        "dd.MM.yyyy",
                        Locale.getDefault()
                    ).format(Date())
                )

            command.contains("youtube") ||
            command.contains("ютуб") -> {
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
                startActivity(
                    Intent(Settings.ACTION_SETTINGS)
                )
                reply("Танзимот кушода мешавад.")
            }

            command.contains("ҳисобкунак") ||
            command.contains("калькулятор") -> {
                openCalculator()
            }

            command.contains("ташаккур") ->
                reply("Марҳамат!")

            command.contains("хайр") ->
                reply("То дидор!")

            command.contains("тарҷума") ->
                reply("Барои тарҷума матнро бо калимаи тарҷума фиристед.")

            command.contains("обу ҳаво") ->
                openUrl("https://www.google.com/search?q=weather")

            command.contains("хабар") ->
                openUrl("https://news.google.com")

            command.contains("таърих") ->
                reply("Имрӯз: " +
                    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date()))

            else ->
                reply(
                    "Фармон қабул шуд. Барои ҷавобҳои пурраи зеҳни сунъӣ сервери AI пайваст кардан лозим аст."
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

        if (checkSelfPermission(
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                100
            )
            return
        }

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

    private fun startWakeService() {
        try {
            val intent = Intent(this, WakeWordService::class.java)
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(Manifest.permission.RECORD_AUDIO),
                    100
                )
                return
            }

            if (android.os.Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }

            status.text = "● MICROPHONE ACTIVE"

        } catch (e: Exception) {
            reply("Хизмати HEY JARVIS ҳоло дастрас нест.")
        }
    }

    private fun stopWakeService() {
        stopService(Intent(this, WakeWordService::class.java))
        status.text = "● MICROPHONE OFF"
        reply("Микрофон хомӯш карда шуд.")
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
        val intent = packageManager
            .getLaunchIntentForPackage(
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
        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (requestCode == 101 &&
            resultCode == RESULT_OK
        ) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val spoken = results?.firstOrNull().orEmpty()

            processCommand(spoken)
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
