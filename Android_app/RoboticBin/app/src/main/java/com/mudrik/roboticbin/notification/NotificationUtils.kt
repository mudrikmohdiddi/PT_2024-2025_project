package com.mudrik.roboticbin.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.mudrik.roboticbin.R

object NotificationUtils {
    private const val CHANNEL_ID = "rdb_channel"
    private const val NOTIF_ID = 1005

    private const val PREFS_NAME = "app_settings"
    private const val KEY_VIBRATE = "vibration"
    private const val KEY_SOUND = "sound"
    private const val KEY_TONE_TYPE = "tone_type"

    fun showCryNotification(context: Context, appOpen: Boolean,wasteType:String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val soundOn     = prefs.getBoolean(KEY_SOUND, true)
        val vibrateOn   = prefs.getBoolean(KEY_VIBRATE, true)
        val toneType    = prefs.getString(KEY_TONE_TYPE, "alarm")!!

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Robotic Dustbin Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when dustbin has full"
                enableVibration(vibrateOn)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, context::class.java)
            .apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK }

        val pi = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.dustbin)
            .setContentTitle("Robotic Dustbin")
            .setContentText("Please check your $wasteType is full.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)

        if (soundOn) {
            val uri = when (toneType) {
                "alarm"    -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                "ringtone" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                else       -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }
            builder.setSound(uri)
        }

        if (vibrateOn && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            builder.setVibrate(longArrayOf(0, 1000, 500, 1000))
        }

        notificationManager.notify(NOTIF_ID, builder.build())

        if (appOpen) {
            Handler(Looper.getMainLooper()).postDelayed({
                notificationManager.cancel(NOTIF_ID)
            }, 5000)
        }
    }

    fun playLoudSound(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val soundOn   = prefs.getBoolean(KEY_SOUND, true)
        val vibrateOn = prefs.getBoolean(KEY_VIBRATE, true)
        val toneType  = prefs.getString(KEY_TONE_TYPE, "alarm")!!

        if (!soundOn && !vibrateOn) return


        if (soundOn) {
            try {
                val uri = when (toneType) {
                    "alarm"    -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    "ringtone" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    else       -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                }
                val mp = MediaPlayer().apply {
                    setDataSource(context, uri)
                    setAudioStreamType(AudioManager.STREAM_ALARM)
                    isLooping = false
                    prepare()
                    start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (vibrateOn) {
            try {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(5000, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(5000)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}