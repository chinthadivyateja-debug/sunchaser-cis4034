package uk.ac.tees.mad.sunchaser

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import uk.ac.tees.mad.sunchaser.data.GOAL_MINUTES

object GoalNotifier {
    private const val CHANNEL = "daily_goal"

    fun show(context: Context) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Daily goal", NotificationManager.IMPORTANCE_DEFAULT)
        )

        val openApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )

        val note = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_sun)
            .setContentTitle("Daily goal reached")
            .setContentText("You got $GOAL_MINUTES minutes of bright light today.")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        manager.notify(1, note)
    }
}
