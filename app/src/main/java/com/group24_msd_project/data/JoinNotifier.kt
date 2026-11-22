package com.group24_msd_project.data

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.group24_msd_project.MainActivity
import com.group24_msd_project.R

// Shows the "Someone joined your game" notification on the hosts phone.
// The booking listener in BookingRepository decides WHEN (through JoinNotification.shouldNotify), this class only does the android part of showing it
// kept apart from the rule so the rule stays plain kotlin and can be unit tested, this bit needs a real phone
// context is passed in from PitchBookingApp, same as AppDatabase.getInstance(this), it is what lets us reach android services and the strings
class JoinNotifier(private val context: Context) {

    // Android 8 and up wont show a notification unless it belongs to a channel, the channel is what the user can switch off in the apps settings
    // PitchBookingApp calls this once when the app starts, making the same channel again just does nothing so its safe
    fun createChannel() {
        // SDK_INT is the android version the phone is running, O is android 8 (version 26) where channels came in
        // our minSdk is 24 so phones on 7 can install the app, NotificationChannel does not exist on them so this if stops a crash
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, // our own name for the channel, the notification uses the same id to say which channel its in
                context.getString(R.string.notification_channel_join), // the name the user sees in settings
                NotificationManager.IMPORTANCE_DEFAULT // makes a sound and shows in the bar, but does not pop over the screen
            )
            // getSystemService hands back androids own notification service, ::class.java is the same as NotificationManager.class in java
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    // Shows the notification for one game that somebody just joined.
    // If notifications are off it quietly does nothing, so the booking still saves and nothing crashes
    // SuppressLint turns off the android studio warning that says notify needs the POST_NOTIFICATIONS permission
    // we check it ourselves with areNotificationsEnabled straight away, same thing Jonah does in UserLocationEffect for location
    @SuppressLint("MissingPermission")
    fun showJoined(booking: Booking) {
        // the Compat versions come from androidx.core and work the same on every android version, so we dont need our own if checks here
        val notificationManager = NotificationManagerCompat.from(context)
        // false if the user turned notifications off, or on android 13 and up if the permission was never given
        if (!notificationManager.areNotificationsEnabled()) {
            return
        }

        // An Intent is androids message saying what to open, here it is our MainActivity, MainActivity::class.java is MainActivity.class in java
        // FLAG_ACTIVITY_NEW_TASK is needed because we are starting it from outside a screen, CLEAR_TOP means it reuses the open app instead of a second copy
        val openAppIntent = Intent(context, MainActivity::class.java)
        openAppIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP // or is kotlins bitwise or, the | in java
        // PendingIntent wraps the intent so the notification can fire it later on our behalf, when the user taps it
        // FLAG_IMMUTABLE means nothing else can change it, android 12 and up insist on saying mutable or immutable
        val tapIntent = PendingIntent.getActivity(
            context,
            0, // request code, we only have one kind of tap so 0 is fine
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // NotificationCompat.Builder is a builder pattern like StringBuilder in java, each set call adds one thing then build() makes it
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat) // androids own built in icon, so we dont need to draw one
            .setContentTitle(context.getString(R.string.notification_join_title))
            // getString with extra values fills the %1$d and %2$d in the string, like String.format in java
            .setContentText(context.getString(R.string.notification_join_text, booking.filledSpots, booking.totalSpots))
            .setContentIntent(tapIntent) // what happens on a tap
            .setAutoCancel(true) // the notification goes away once its tapped
            .build()

        // the id is made from the booking id, so a second join on the same game replaces the old notification instead of stacking up a pile
        // hashCode turns the String into an Int, same as in java, because notify wants an Int
        notificationManager.notify(booking.id.hashCode(), notification)
    }

    // companion object is kotlins version of static in java, so CHANNEL_ID belongs to the class not to each object
    companion object {
        const val CHANNEL_ID = "join_channel" // const val is a compile time constant, like static final String in java
    }
}
