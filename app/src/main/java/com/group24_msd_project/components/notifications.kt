package com.group24_msd_project.components
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

// Asks for the notification permission once, on Android 13 and up.
// Same shape as rememberLocationPermission in location.kt, but it returns nothing because no screen changes on the answer.
// JoinNotifier.showJoined checks areNotificationsEnabled every time, so if the user says no the app still works, just no popup.
// components/ is Jonah's folder, this item was moved to Seamus
@Composable
fun AskNotificationPermission() {
    // before Android 13 notifications are on by default so there is nothing to ask (TIRAMISU is the name for Android 13, API 33)
    // a return inside a composable is fine, it just draws nothing
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return
    }

    val context = LocalContext.current

    // rememberSaveable survives rotation, so the user isn't asked again every time the screen turns
    var askedForPermission by rememberSaveable { mutableStateOf(false) }

    // Shows the system permission popup. The lambda runs with the answer (true or false) but we don't need it
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    // LaunchedEffect(Unit) runs once when this composable first appears, not on every redraw
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted && !askedForPermission) {
            askedForPermission = true
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
