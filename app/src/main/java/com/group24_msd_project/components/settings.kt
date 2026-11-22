package com.group24_msd_project.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R

// Who is signed in, shown at the top of the Settings screen: a small "Signed in as" label with the username under it.
// username is null while it loads (or if nobody is signed in), then nothing is drawn
@Composable
fun ProfileHeader(username: String?) {
    if (username == null) {
        return
    }
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            stringResource(R.string.settings_signed_in_as),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(username, style = MaterialTheme.typography.titleLarge)
    }
}

// A thin grey line between two sections on the Settings screen, like under Theme.
// outlineVariant is the same soft grey as the chip borders, and it changes with dark mode
@Composable
fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 8.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}
