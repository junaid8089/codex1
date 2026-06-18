package com.example.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.nfc.Tag
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.perfect.scoreconnect.Activity.SplashActivity
import com.perfect.scoreconnect.R

class BadgeHelper(private val context: Context) {

    var TAG = "BadgeHelper"

    fun setBadgeCount(count: Int) {
        val manufacturer = Build.MANUFACTURER.lowercase()

        Log.e(TAG,"22222222  "+manufacturer)

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                // For Android 8.0+ (Oreo and later)
                showBadgeNotification(count)
            }
            manufacturer.contains("samsung") -> setSamsungBadge(count)
            manufacturer.contains("xiaomi") -> setXiaomiBadge(count)
            manufacturer.contains("huawei") -> setHuaweiBadge(count)
            manufacturer.contains("oppo") -> setOppoBadge(count)
            else -> {
                // Default to Notification-based badge
                showBadgeNotification(count)
            }
        }
    }

    private fun showBadgeNotification(count: Int) {
        Log.e(TAG,"222222221  "+count)
        val channelId = "badge_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Badge Notifications", NotificationManager.IMPORTANCE_LOW)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("New Messages")
            .setContentText("You have $count new messages.")
            .setNumber(count) // Sets badge count
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
    }

    private fun setSamsungBadge(count: Int) {
        Log.e(TAG,"222222222  "+count)
        val intent = Intent("android.intent.action.BADGE_COUNT_UPDATE")
        intent.putExtra("badge_count", count)
        intent.putExtra("badge_count_package_name", context.packageName)
        intent.putExtra("badge_count_class_name", SplashActivity::class.java.name)
        context.sendBroadcast(intent)
    }

    private fun setXiaomiBadge(count: Int) {
        Log.e(TAG,"222222223  "+count)
        val intent = Intent("android.intent.action.APPLICATION_MESSAGE_UPDATE")
        intent.putExtra("android.intent.extra.update_application_component_name", "${context.packageName}/${SplashActivity::class.java.name}")
        intent.putExtra("android.intent.extra.update_application_message_text", count.toString())
        context.sendBroadcast(intent)
    }

    private fun setHuaweiBadge(count: Int) {
        Log.e(TAG,"222222224  "+count)
        val intent = Intent("com.huawei.android.launcher.action.CHANGE_BADGE")
        intent.putExtra("package", context.packageName)
        intent.putExtra("class", SplashActivity::class.java.name)
        intent.putExtra("badgenumber", count)
        context.sendBroadcast(intent)
    }

    private fun setOppoBadge(count: Int) {
        Log.e(TAG,"222222225  "+count)
        val intent = Intent("com.oppo.launcher.action.SET_BADGE")
        intent.putExtra("packageName", context.packageName)
        intent.putExtra("className", SplashActivity::class.java.name)
        intent.putExtra("badgenumber", count)
        context.sendBroadcast(intent)
    }
}
