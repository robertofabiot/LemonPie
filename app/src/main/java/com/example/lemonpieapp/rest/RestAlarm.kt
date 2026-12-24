package com.example.lemonpieapp.rest

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Despierta a [RestReceiver] cuando termina el descanso. Lo hace el sistema, así que funciona con
 * la pantalla apagada y aunque la app se haya cerrado.
 */
class RestAlarm @Inject constructor(@ApplicationContext private val context: Context) {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    private val intent: PendingIntent
        get() = PendingIntent.getBroadcast(
            context, 0,
            Intent(context, RestReceiver::class.java).addFlags(Intent.FLAG_RECEIVER_FOREGROUND),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    /** Reemplaza al aviso anterior, si había. [endsAt] es una hora de `SystemClock.elapsedRealtime`. */
    fun schedule(endsAt: Long) {
        // En Android 12 se puede quitar este permiso desde los ajustes del teléfono: avisa igual, pero menos puntual.
        val canBeExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
        if (canBeExact) alarms.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, endsAt, intent)
        else alarms.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, endsAt, intent)
    }

    fun cancel() = alarms.cancel(intent)
}
