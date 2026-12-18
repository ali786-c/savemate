package com.devwithguru.allinonevidedownloder.network

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.devwithguru.allinonevidedownloder.MainActivity
import com.devwithguru.allinonevidedownloder.R
import com.devwithguru.allinonevidedownloder.SettingsManager
import java.util.Random

object NotificationHelper {
    private const val CHANNEL_ID = "savemate_downloads"
    private const val CHANNEL_NAME = "SaveMate Downloads"
    private const val CHANNEL_DESC = "Video download status notifications"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun canPost(context: Context): Boolean {
        if (!SettingsManager(context).notifications) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) return false
        }
        return true
    }

    private fun makeOpenAppIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * Returns a Bitmap of the app's launcher icon to use as the large icon in notifications.
     * This shows the full colored app icon on the left side of the notification card.
     */
    private fun getAppIconBitmap(context: Context): Bitmap? {
        return try {
            val drawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
                ?: return BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
            if (drawable is BitmapDrawable) {
                drawable.bitmap
            } else {
                val size = 192 // large icon size
                val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, size, size)
                drawable.draw(canvas)
                bmp
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun showDownloadStartNotification(context: Context, title: String, downloadId: Long) {
        if (!canPost(context)) return
        createChannel(context)

        val notifId = downloadId.toInt()
        val appIcon = getAppIconBitmap(context)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)  // shows on pink bg
            .setColor(0xFFEC1C63.toInt())                      // VortexPink brand color as icon bg
            .setContentTitle("Download Started")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(makeOpenAppIntent(context, notifId))
            .setAutoCancel(true)

        if (appIcon != null) {
            builder.setLargeIcon(appIcon)
        }

        try {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun showDownloadCompleteNotification(context: Context, title: String, downloadId: Long, filePath: String = "") {
        if (!canPost(context)) return
        createChannel(context)

        val notifId = Random().nextInt(90000) + 10000
        val appIcon = getAppIconBitmap(context)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFFEC1C63.toInt())
            .setContentTitle("Download Completed ✓")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(makeOpenAppIntent(context, notifId))
            .setAutoCancel(true)

        if (appIcon != null) {
            builder.setLargeIcon(appIcon)
        }

        try {
            val nm = NotificationManagerCompat.from(context)
            nm.cancel(downloadId.toInt())
            nm.notify(notifId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun showDownloadFailedNotification(context: Context, title: String, downloadId: Long) {
        if (!canPost(context)) return
        createChannel(context)

        val notifId = Random().nextInt(90000) + 10000
        val appIcon = getAppIconBitmap(context)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFFEC1C63.toInt())
            .setContentTitle("Download Failed ✗")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(makeOpenAppIntent(context, notifId))
            .setAutoCancel(true)

        if (appIcon != null) {
            builder.setLargeIcon(appIcon)
        }

        try {
            val nm = NotificationManagerCompat.from(context)
            nm.cancel(downloadId.toInt())
            nm.notify(notifId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}
