package com.jarvis.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var tts: TextToSpeech
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 12, 30)
        window.navigationBarColor = Color.BLACK

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = tts.language = Locale("ru") != TextToSpeech.LANG_MISSING_DATA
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

        val subtitle = TextView(this)
        subtitle.text = "YOUR PERSONAL AI ASSISTANT"
        subtitle.setTextColor(Color.WHITE)
        subtitle.gravity = Gravity.CENTER

        val status = TextView(this)
        status.text = "\n● SYSTEM ONLINE\n"
        status.textSize = 18f
        status.setTextColor(Color.GREEN)
        status.gravity = Gravity.CENTER

        val input = EditText(this)
        input.hint = "Ба JARVIS нависед..."
        input.setHintTextColor(Color.GRAY)
        input.setTextColor(Color.WHITE)

        val button = Button(this)
        button.text = "SEND MESSAGE"

        val answer = TextView(this)
        answer.text = "Салом! Ман JARVIS ҳастам."
        answer.textSize = 18f
        answer.setTextColor(Color.WHITE)
        answer.gravity = Gravity.CENTER
        answer.setPadding(10, 30, 10, 30)

        button.setOnClickListener {
            val message = input.text.toString().trim()

            if (message.isNotEmpty()) {
                val reply = "Шумо навиштед: $message\n\nJARVIS фармони шуморо қабул кард."

                answer.text = reply

                if (ttsReady) {
                    tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
                }

                input.text.clear()
            } else {
                answer.text = "Лутфан аввал паём нависед!"
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(status)
       
