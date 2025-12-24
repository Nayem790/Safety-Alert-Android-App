package com.example.womensafetysos

import android.app.*
import android.content.Intent
import android.media.MediaPlayer
import android.os.*
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat

class SosService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        startForeground(1, notification())

        playAlarm()

        Handler(Looper.getMainLooper()).postDelayed({
            sendEmergencySMS()
        }, 15000) // 15 sec no response

        return START_NOT_STICKY
    }

    private fun notification(): Notification {
        val channelId = "sos_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "SOS Alert",
                NotificationManager.IMPORTANCE_HIGH
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("🚨 SOS ACTIVE")
            .setContentText("Emergency timer running")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .build()
    }

    private fun playAlarm() {
        mediaPlayer = MediaPlayer.create(this, R.raw.alert)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()
    }

    private fun sendEmergencySMS() {
        val phone = "017XXXXXXXX" // demo number
        val msg = "🚨 EMERGENCY! User did not respond after SOS."
        SmsManager.getDefault().sendTextMessage(phone, null, msg, null, null)
    }

    override fun onDestroy() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null
}
