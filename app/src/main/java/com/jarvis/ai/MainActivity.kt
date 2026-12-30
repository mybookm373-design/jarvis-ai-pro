package com.jarvis.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.speech.tts.TextToSpeech
import android.speech.RecognizerIntent
import android.content.Intent
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var tts: TextToSpeech
    private lateinit var input: EditText
    private lateinit var answer: TextView
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 12, 30)
        window.navigationBarColor = Color.BLACK

        tts = TextToSpeech(this) { result ->
            if (result == TextToSpeech.SUCCESS) {
                var language = tts.setLanguage(Locale("tg"))
                if (language == TextToSpeech.LANG_NOT_SUPPORTED ||
                    language == TextToSpeech.LANG_MISSING_DATA) {
                    language = tts.setLanguage(Locale("ru"))
                }
                ttsReady = language >= TextToSpeech.LANG_AVAILABLE
            }
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(25, 30, 25, 30)
        layout.setBackgroundColor(Color.rgb(5, 12, 30))

        val title = TextView(this)
        title.text = "J.A.R.V.I.S"
        title.textSize = 36f
        title.setTextColor(Color.CYAN)
        title.gravity = Gravity.CENTER

        val status = TextView(this)
        status.text = "● SYSTEM ONLINE"
        status.textSize = 18f
        status.setTextColor(Color.GREEN)
        status.gravity = Gravity.CENTER

        input = EditText(this)
        input.hint = "Ба JARVIS нависед..."
        input.setHintTextColor(Color.GRAY)
        input.setTextColor(Color.WHITE)
        input.setPadding(20, 20, 20, 20)

        val send = Button(this)
        send.text = "SEND MESSAGE"

        val voice = Button(this)
        voice.text = "🎤 VOICE COMMAND"

        answer = TextView(this)
        answer.text = "Салом! Ман JARVIS ҳастам."
        answer.textSize = 18f
        answer.setTextColor(Color.WHITE)
        answer.gravity = Gravity.CENTER
        answer.setPadding(10, 30, 10, 30)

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

        layout.addView(title)
        layout.addView(status)
        layout.addView(input)
        layout.addView(send)
        layout.addView(voice)
        layout.addView(answer)

        setContentView(layout)
    }

    private fun respond(text: String) {
        val message = text.trim().lowercase()

        val reply = when {
            message.contains("салом") ->
                "Салом! Хуш омадед. Ман JARVIS ҳастам."

            message.contains("номат") ->
                "Номи ман JARVIS аст."

            message.contains("ту кистӣ") ->
                "Ман ёрдамчии шахсии шумо ҳастам."

            message.contains("соат") ->
                "Соати ҳозира: ${
                    java.text.SimpleDateFormat(
                        "HH:mm",
                        Locale.getDefault()
                    ).format(java.util.Date())
                }"

            message.contains("сана") ->
                "Имрӯз ${
                    java.text.SimpleDateFormat(
                        "dd.MM.yyyy",
                        Locale.getDefault()
                    ).format(java.util.Date())
                } аст."

            message.contains("ташаккур") ->
                "Марҳамат! Ҳамеша омодаи кӯмак ҳастам."

            message.contains("хайр") ->
                "Хайр! То дидор."

            message.isEmpty() ->
                "Лутфан савол нависед."

            else ->
                "Ин саволро ҳоло намедонам. Ба зудӣ имкониятҳои зеҳни сунъӣ илова мешаванд."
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
