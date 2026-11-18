package com.group24_msd_project.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

// True if the user has already allowed either fine or coarse location
private fun hasLocationPermission(context: Context) = LOCATION_PERMISSIONS.any {
    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
}

// Asks for location once when the screen first opens and returns whether we're allowed to use it.
// The value changes to true straight after the user taps Allow. If refused, screens should still work without it
@Composable
fun rememberLocationPermission(): Boolean {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(hasLocationPermission(context)) }

    // rememberSaveable survives rotation, so the user isn't asked again every time the screen turns
    var askedForPermission by rememberSaveable { mutableStateOf(false) }

    // Shows the system permission popup. The lambda runs with the user's answer.
    // Either permission being granted is enough (coarse is less accurate but still works)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        granted = results.values.any { it }
    }

    LaunchedEffect(Unit) {
        if (!granted && !askedForPermission) {
            askedForPermission = true
            permissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }
    return granted
}

// Gets the phone's current position once permission is granted and hands it to onLocation.
// Runs again whenever permission changes, so it fires right after the user taps Allow.
// The permission check is done by hand with hasPermission, so the lint warning is turned off
@SuppressLint("MissingPermission")
@Composable
fun UserLocationEffect(hasPermission: Boolean, onLocation: (LatLng) -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            LocationServices.getFusedLocationProviderClient(context)
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { location ->
                    // location can be null if the phone has no fix yet, so do nothing then
                    if (location != null) {
                        onLocation(LatLng(location.latitude, location.longitude))
                    }
                }
        }
    }
}
