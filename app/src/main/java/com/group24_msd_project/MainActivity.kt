package com.group24_msd_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.group24_msd_project.components.AppTheme
import com.group24_msd_project.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // AppTheme gives every screen the light or dark colours, following the phone's dark mode setting
            AppTheme {
                AppNavigation()
            }
        }
    }
}
