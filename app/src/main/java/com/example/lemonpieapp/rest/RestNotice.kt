package com.example.lemonpieapp.rest

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.lemonpieapp.MainActivity
import com.example.lemonpieapp.R

/** El aviso de que terminó el descanso, para cuando la app no está a la vista. Al tocarlo se abre. */
object RestNotice {
    private const val CHANNEL = "rest"
    private const val ID = 1
    private const val EXPIRES_MILLIS = 10 * 60 * 1000L

    fun canShow(context: Context): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** @param next lo que sigue, como "Press de banca, serie 3 de 4". */
    @SuppressLint("MissingPermission") // Lo comprueba canShow
    fun show(context: Context, next: String) {
        if (!canShow(context)) return
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannel(channel())
        // El mismo intent del ícono de la app: vuelve a donde estaba en lugar de abrirla de nuevo.
        val open = Intent(context, MainActivity::class.java)
            .setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        manager.notify(
            ID,
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Terminó el descanso")
                .setContentText(next)
                .setContentIntent(PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE))
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setTimeoutAfter(EXPIRES_MILLIS)
                .build()
        )
    }

    fun hide(context: Context) = NotificationManagerCompat.from(context).cancel(ID)

    /** Sin sonido ni vibración propios: de vibrar se ocupa [RestReceiver], también sin permiso para avisos. */
    private fun channel() = NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_HIGH)
        .setName("Descanso")
        .setSound(null, null)
        .setVibrationEnabled(false)
        .build()
}
