package com.jarvis.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Intent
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
    private val background = Color.rgb(3, 9, 24)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = background
        window.navigationBarColor = background

        tts = TextToSpeech(this) {
            if (it == TextToSpeech.SUCCESS) {
                ttsReady = tts.setLanguage(Locale("ru")) >=
                        TextToSpeech.LANG_AVAILABLE
            }
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(22, 25, 22, 20)
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.setBackgroundColor(background)

        val title = TextView(this)
        title.text = "J.A.R.V.I.S"
        title.textSize = 34f
        title.typeface = Typeface.DEFAULT_BOLD
        title.setTextColor(cyan)
        title.gravity = Gravity.CENTER

        val subtitle = TextView(this)
        subtitle.text = "PERSONAL AI ASSISTANT"
        subtitle.textSize = 12f
        subtitle.setTextColor(Color.LTGRAY)
        subtitle.gravity = Gravity.CENTER

        val status = TextView(this)
        status.text = "\n● SYSTEM ONLINE\n"
        status.textSize = 15f
        status.setTextColor(Color.GREEN)
        status.gravity = Gravity.CENTER

        val circle = TextView(this)
        circle.text = "◉"
        circle.textSize = 105f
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
        answer.textSize = 16f
        answer.setTextColor(Color.WHITE)
        answer.gravity = Gravity.CENTER
        answer.setPadding(15, 20, 15, 20)
        answer.background = box()

        input = EditText(this)
        input.hint = "Ба JARVIS фармон диҳед..."
        input.setHintTextColor(Color.GRAY)
        input.setTextColor(Color.WHITE)
        input.setSingleLine(true)
        input.background = box()
        input.setPadding(18, 12, 18, 12)

        val send = makeButton("SEND MESSAGE")
        val voice = makeButton("🎤  VOICE COMMAND")
        val apps = makeButton("📱  OPEN SETTINGS")
        val time = makeButton("🕒  TIME & DATE")

        send.setOnClickListener {
            respond(input.text.toString())
        }

        voice.setOnClickListener {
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

        apps.setOnClickListener {
            startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
        }

        time.setOnClickListener {
            answer.text = "Вақт: " +
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) +
                "\nСана: " +
                SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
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
        root.addView(apps)
        root.addView(time)

        setContentView(root)
    }

    private fun box(): GradientDrawable {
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
            setTextColor(cyan)
            background = box()
            isAllCaps = false
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 58
            )
            params.setMargins(0, 8, 0, 8)
            layoutParams = params
        }
    }

    private fun respond(text: String) {
        val message = text.trim().lowercase()

        val reply = when {
            message.contains("салом") ->
                "Салом! Ман JARVIS ҳастам."

            message.contains("номат") ->
                "Номи ман JARVIS аст."

            message.contains("соат") ->
                "Соати ҳозира: " +
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

            message.contains("сана") ->
                "Имрӯз: " +
                SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

            message.contains("танзимот") ->
                "Барои кушодани танзимот тугмаи OPEN SETTINGS-ро пахш кунед."

            message.isEmpty() ->
                "Лутфан фармон диҳед."

            else ->
                "Фармон қабул шуд. Барои ҷавоби зеҳни сунъӣ баъдтар пайваст мешавем."
        }

        answer.text = reply

        if (ttsReady) {
            tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
        }

        input.text.clear()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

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
