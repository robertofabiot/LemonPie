package com.example.lemonpieapp.rest

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.example.lemonpieapp.MainActivity

/** Terminó el descanso. */
class RestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        vibrate(context)
        if (!MainActivity.isVisible) RestNotice.show(context, intent.getStringExtra(NEXT).orEmpty())
    }

    /** Vibra como una alarma: es lo único que el sistema permite con la pantalla apagada. */
    @Suppress("DEPRECATION") // Los reemplazos no existen en los Android más viejos que admite la app
    private fun vibrate(context: Context) {
        val vibrator = context.getSystemService(Vibrator::class.java) ?: return
        val asAlarm = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(PATTERN, -1), asAlarm)
        } else {
            vibrator.vibrate(PATTERN, -1, asAlarm)
        }
    }

    companion object {
        const val NEXT = "next"

        /** Dos golpes: espera, vibra, espera, vibra. */
        private val PATTERN = longArrayOf(0, 300, 160, 300)
    }
}
