package com.group24_msd_project.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R
import com.group24_msd_project.viewmodel.MAX_DISTANCE_KM
import kotlin.math.roundToInt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


// label defaults to "Password", confirm password passes its own
@Composable
fun PasswordField(password: String, onValueChange: (String) -> Unit, label: String = stringResource(R.string.password_field)) {
    OutlinedTextField(
        value = password,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun EmailField(email: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = email,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.email_field)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun UsernameField(username: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = username,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.user_field)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

// Red text under a field, only drawn when show is true
@Composable
fun FieldError(show: Boolean, text: String) {
    if (show) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FieldsColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterField(
    sports: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    maxDistanceKm: Int,
    hasLocation: Boolean,
    onDistanceChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.filter_sports),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            sports.forEach { sport ->
                // Whole row is tappable, not just the box. Not connected to real state yet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = sport in selected,
                            onValueChange = { onToggle(sport) },
                            role = Role.Checkbox
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // null because the Row handles the click
                    Checkbox(checked = sport in selected, onCheckedChange = null)
                    Spacer(Modifier.width(12.dp))
                    Text(sport)
                }
            }
            DistanceFilter(maxDistanceKm, hasLocation, onDistanceChange)

        }
    }
}

@Composable
fun DistanceFilter(maxKm: Int, enabled: Boolean, onChange: (Int) -> Unit) {
    // What's in the text box. Resets whenever the slider or arrows change the value
    var text by remember(maxKm) { mutableStateOf(maxKm.toString()) }
    val focusManager = LocalFocusManager.current

    // Saves the typed number. 25+ becomes 25, under 1 becomes 1, rubbish reverts
    fun commit() {
        val value = text.toIntOrNull()?.coerceIn(1, MAX_DISTANCE_KM) ?: maxKm
        text = value.toString()
        onChange(value)
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(stringResource(R.string.filter_distance), style = MaterialTheme.typography.titleMedium)
        Text(
            if (maxKm >= MAX_DISTANCE_KM) stringResource(R.string.filter_distance_any)
            else stringResource(R.string.filter_distance_within, maxKm)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.filter_distance_less)) {
                if (enabled) onChange(maxKm - 1)
            }
            Slider(
                value = maxKm.toFloat(),
                onValueChange = { onChange(it.roundToInt()) },
                valueRange = 1f..MAX_DISTANCE_KM.toFloat(),
                steps = MAX_DISTANCE_KM - 2, // 25 whole-number stops
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            AppIconButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.filter_distance_more)) {
                if (enabled) onChange(maxKm + 1)
            }
        }

        OutlinedTextField(
            value = text,
            // Digits only, max 2, so the box can be briefly empty while typing
            onValueChange = { new -> if (new.length <= 2 && new.all(Char::isDigit)) text = new },
            enabled = enabled,
            singleLine = true,
            suffix = { Text("km") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier
                .width(75.dp)
                .onFocusChanged { if (!it.isFocused) commit() } // saves on Done or tapping away
        )

        if (!enabled) {
            Text(
                stringResource(R.string.filter_distance_no_location),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}