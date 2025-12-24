package com.example.womensafetysos

import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var timerText: TextView
    private lateinit var sosButton: Button
    private lateinit var safeButton: Button
    private lateinit var spinner: Spinner

    private var countdown: CountDownTimer? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isSafePressed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timerText = findViewById(R.id.timerText)
        sosButton = findViewById(R.id.sosButton)
        safeButton = findViewById(R.id.safeButton)
        spinner = findViewById(R.id.timeSpinner)

        val times = arrayOf("10 sec", "20 sec", "30 sec")
        spinner.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, times)

        sosButton.setOnClickListener {
            isSafePressed = false
            val duration = when (spinner.selectedItem.toString()) {
                "10 sec" -> 10_000L
                "20 sec" -> 20_000L
                else -> 30_000L
            }
            startTimer(duration)
        }

        safeButton.setOnClickListener {
            isSafePressed = true
            stopAlert()
            countdown?.cancel()
            timerText.text = "✅ You are SAFE"
        }
    }

    private fun startTimer(time: Long) {
        countdown?.cancel()

        countdown = object : CountDownTimer(time, 1000) {
            override fun onTick(ms: Long) {
                timerText.text = "⏳ ${ms / 1000} sec remaining"
            }

            override fun onFinish() {
                timerText.text = "🚨 NO RESPONSE!"
                playAlert()
                checkUserResponse()
            }
        }.start()
    }

    private fun playAlert() {
        mediaPlayer = MediaPlayer.create(this, R.raw.alert)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()
    }

    private fun stopAlert() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun checkUserResponse() {
        if (!isSafePressed) {
            Toast.makeText(
                this,
                "⚠️ Alert will be sent to emergency contact",
                Toast.LENGTH_LONG
            ).show()

            // 🔜 Future: SMS / Call / Location send here
        }
    }
}
