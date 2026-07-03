package com.perfect.scoreconnect.Service

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.utils.BadgeHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.perfect.scoreconnect.Activity.SplashActivity
import com.perfect.scoreconnect.Helper.MyApplication
import com.perfect.scoreconnect.R
import java.util.Random

@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class MyFirebaseMessagingService : FirebaseMessagingService() {
    private val CHANNEL_NAME = "Channel1"
    private val CHANNEL_DESCRIPTION = "Your Channel Description"
    var TAG = "MyFirebaseMessagingService"

    @SuppressLint("RemoteViewLayout")
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // TODO(developer): Handle FCM messages here.
        // Not getting messages here? See why this may be: https://goo.gl/39bRNJ
        Log.d(TAG, "123456701   From: ${remoteMessage.from}")
        Log.d(TAG, "123456702   Message data payload : ${remoteMessage.data}")
        if (remoteMessage.data.isNotEmpty() || remoteMessage.notification != null){
            Log.d(TAG, "12345670211   remoteMessage : ${remoteMessage.data}")
            Log.d(TAG, "12345670212   remoteMessage : ${remoteMessage.notification}")
            createNotificationChannel(this)
            sendNotification(this, remoteMessage)

//            showNotification(this, remoteMessage)
//            showCustomNotification(this, remoteMessage)

        }

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            Log.d(TAG, "123456703   Message Notification Body: ${it.body}")
        }

        // Also if you intend on generating your own notifications as a result of a received FCM
        // message, here is where that should be initiated. See sendNotification method below.
    }

    fun sendNotification(context: Context,remoteMessage : RemoteMessage) {

        val isAppOpen = MyApplication.lifecycleObserver.isAppInForeground()
//        val badgeHelper = BadgeHelper(this)
//        badgeHelper.setBadgeCount(5)  // Set badge count to 5
        Log.d(TAG,"123456704  isAppOpen  :  22222222    "+isAppOpen)
        //Log.e(TAG,"isAppOpen  :  22222222    "+remoteMessage.data.get("mydata2"))

//        if (MyApplication.isAppInForeground()) {
//            Log.e("AppStatus", "00221100   App is running in the foreground")
//            Log.e("AppStatus", "00221100   App is running in the foreground"  +MyApplication.lifecycleObserver.currentActivity)
//
//        } else {
//            Log.e("AppStatus", "00221100   App is in the background")
//        }
//        val notificationIntent = Intent(this, SplashActivity::class.java).apply {
//            putExtra("screen", "0000")
//            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//        }

//        val notificationIntent = Intent(this, SplashActivity::class.java)
//        notificationIntent.putExtra("screen", "0000")
//        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
       // val pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)

        val notificationIntent: Intent = if (MyApplication.isAppInForeground()) {
            Log.d(TAG,"1234567041   :   notificationIntent  ")
            Intent(this, MyApplication.lifecycleObserver.getCurrentActivityName()::class.java).apply {
                putExtra("screen", "001")
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        } else {
            Log.e("AppStatus", "00221100 App is in the background")

            Intent(this, SplashActivity::class.java).apply {
                putExtra("screen", "0000")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        }


        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        val title = remoteMessage.data["title"]
            ?: remoteMessage.notification?.title
            ?: "Default Title"

        val body = remoteMessage.data["body"]
            ?: remoteMessage.notification?.body
            ?: "Default Body"

        Log.d(TAG,"123456705   title :    "+title)
        Log.d(TAG,"123456705   body  :    "+body)

        val notificationBuilder = NotificationCompat.Builder(context, getString(R.string.notification_channel_id))
            .setSmallIcon(R.drawable.sclogo_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.notify(generateRandom(), notificationBuilder.build())
    }


    private fun showNotification(context: Context,remoteMessage : RemoteMessage) {
        val channelId = "your_channel_id"
        val channelName = "Your App Notifications"

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Handle Android 8+ with notification channels
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "All your app notifications"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        Log.e(TAG,"00000022222000000000"  +remoteMessage.data.get("title"))
        Log.e(TAG,"00000022222000000000"  +remoteMessage.data.get("body"))


        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_applogo) // Always show this icon
            .setContentTitle(remoteMessage.data.get("title"))
            .setContentText(remoteMessage.data.get("body"))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    private fun showCustomNotification(context: Context, remoteMessage: RemoteMessage) {
        val channelId = "your_channel_id"
        val channelName = "Your App Notifications"

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "All your app notifications"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        Log.e(TAG,"00000022222000000000"  +remoteMessage.data.get("title"))
        Log.e(TAG,"00000022222000000000"  +remoteMessage.data.get("body"))

        val title = remoteMessage.data["title"]
            ?: remoteMessage.notification?.title
            ?: "Default Title"

        val body = remoteMessage.data["body"]
            ?: remoteMessage.notification?.body
            ?: "Default Body"


        val customView = RemoteViews(packageName, R.layout.custom_notification).apply {
            setTextViewText(R.id.title, title)
            setTextViewText(R.id.body, body)
            setImageViewResource(R.id.image, R.mipmap.ic_applogo)
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_applogo) // Must be present
            .setCustomContentView(customView)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }



//    fun sendNotification(context: Context, remoteMessage: RemoteMessage) {
//        createNotificationChannel(context)
//
//        val notificationIntent: Intent = if (MyApplication.isAppInForeground()) {
//            Intent(this, MyApplication.lifecycleObserver.getCurrentActivityName()::class.java).apply {
//                putExtra("screen", "001")
//                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
//            }
//        } else {
//            Intent(this, SplashActivity::class.java).apply {
//                putExtra("screen", "0000")
//                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//            }
//        }
//
//        val pendingIntent = PendingIntent.getActivity(
//            this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
//        )
//
//        val customView = RemoteViews(packageName, R.layout.custom_notification).apply {
//            setTextViewText(R.id.title, remoteMessage.data["title"] ?: "Default Title")
//            setTextViewText(R.id.body, remoteMessage.data["body"] ?: "Default Body")
//            setImageViewResource(R.id.image, R.drawable.sclogo_notification)
//        }
//
//        val notification = NotificationCompat.Builder(context, getString(R.string.notification_channel_id))
//            .setSmallIcon(R.drawable.sclogo_notification)
//            .setCustomContentView(customView)
//            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
//            .setContentIntent(pendingIntent)
//            .setAutoCancel(true)
//            .build()
//
//        NotificationManagerCompat.from(context).notify(generateRandom(), notification)
//    }


    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                getString(R.string.notification_channel_id),
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun generateRandom(): Int {
        val random = Random()
        return random.nextInt(9999 - 1000) + 1000
    }


}