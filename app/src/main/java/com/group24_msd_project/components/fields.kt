package com.group24_msd_project.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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

// How tall the search box is, thinner than a normal text field (56dp)
private val SEARCH_HEIGHT = 44.dp

// The search box on the View all list. A magnifying glass at the start, an X to clear it once something's typed.
// A normal OutlinedTextField can't be made thinner than 56dp, so this is the plain BasicTextField
// dressed up with the same outline and icons using OutlinedTextFieldDefaults.DecorationBox, with the top and bottom padding taken out.
// focusRequester lets the screen put the cursor straight in it, like when arriving from the map's search bar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() }
) {
    val focusManager = LocalFocusManager.current
    // lets the outline know when the box is focused so it can change to the primary colour
    val interactionSource = remember { MutableInteractionSource() }
    val colors = searchColors()
    BasicTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = modifier
            .height(SEARCH_HEIGHT)
            .focusRequester(focusRequester),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        // the keyboard's enter key shows a search icon and just closes the keyboard, the list already updates as you type
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        interactionSource = interactionSource
    ) { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = text,
            innerTextField = innerTextField,
            enabled = true,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interactionSource,
            placeholder = { Text(stringResource(R.string.search_venues)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (text.isNotEmpty()) {
                {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = stringResource(R.string.search_clear),
                        modifier = Modifier.clickable { onTextChange("") }
                    )
                }
            } else {
                null
            },
            colors = colors,
            contentPadding = OutlinedTextFieldDefaults.contentPadding(top = 0.dp, bottom = 0.dp),
            container = {
                OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = false,
                    interactionSource = interactionSource,
                    colors = colors,
                    shape = MaterialTheme.shapes.extraLarge
                )
            }
        )
    }
}

// Looks exactly like SearchField but can't be typed in, tapping it calls onClick instead.
// Used on the map, where tapping search takes the user to View all to do the searching.
// Shows what's already been searched, or the "Search" hint if nothing has
@Composable
fun SearchButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(SEARCH_HEIGHT)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text.ifEmpty { stringResource(R.string.search_venues) },
            style = MaterialTheme.typography.bodyLarge,
            color = if (text.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

// A small number box, shorter than a normal text field, like the km box in the filter sheet.
// Same BasicTextField and DecorationBox idea as SearchField, with the suffix (like "km") shown after the number
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompactNumberField(
    text: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    suffix: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    BasicTextField(
        value = text,
        onValueChange = onValueChange,
        modifier = modifier.height(36.dp),
        enabled = enabled,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        interactionSource = interactionSource
    ) { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = text,
            innerTextField = innerTextField,
            enabled = enabled,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interactionSource,
            suffix = { Text(suffix) },
            contentPadding = OutlinedTextFieldDefaults.contentPadding(start = 10.dp, end = 10.dp, top = 0.dp, bottom = 0.dp)
        )
    }
}

// Search box colours, filled with the page colour so it stays readable on top of the map
@Composable
private fun searchColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface
)

// The small menu along the top of the map and the View all list: the filter button on the left,
// the search in the middle taking the spare width, and an optional button on the right (Back to map).
// search is the search box itself, SearchField on View all or SearchButton on the map
@Composable
fun VenueSearchBar(
    filtersOn: Boolean,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
    end: @Composable () -> Unit = {},
    search: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterButton(filtersOn, onFilterClick)
        search()
        end()
    }
}

// Error text under a field, in the theme's error colour, only drawn when show is true
@Composable
fun FieldError(show: Boolean, text: String, modifier: Modifier = Modifier) {
    if (show) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = modifier.fillMaxWidth()
        )
    }
}

// The centred column the Sign In and Sign Up fields sit in.
// It scrolls, so in landscape the fields and the button can still be reached.
// fillMaxSize comes before verticalScroll so the column is still at least one screen tall and Center still centres it
@Composable
fun FieldsColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
    // AppSheet gives it the same edge in dark mode as the Edit booking sheet
    AppSheet(onDismiss) {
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

            // Three sports per row. chunked(3) splits the list into groups of 3, the last group can be shorter
            sports.chunked(3).forEach { rowSports ->
                // IntrinsicSize.Min makes the row only as tall as its tallest item, so the dividers can fill that height
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // forEachIndexed gives the position too, so a divider goes before every item except the first
                    rowSports.forEachIndexed { index, sport ->
                        if (index > 0) {
                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        SportCheckbox(sport, sport in selected, { onToggle(sport) }, Modifier.weight(1f))
                    }
                    // a short last row still leaves gaps the size of the missing items, so the columns line up
                    repeat(3 - rowSports.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            DistanceFilter(maxDistanceKm, hasLocation, onDistanceChange)

        }
    }
}

// One sport in the filter sheet, a checkbox and the name. The whole thing is tappable, not just the box
@Composable
fun SportCheckbox(sport: String, checked: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .toggleable(value = checked, onValueChange = { onToggle() }, role = Role.Checkbox)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // null because the Row handles the click
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(Modifier.width(8.dp))
        Text(sportLabel(sport), style = MaterialTheme.typography.bodyMedium)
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
        // The heading with the km box right next to it, then the slider underneath
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.filter_distance), style = MaterialTheme.typography.titleMedium)
            CompactNumberField(
                text = text,
                // Digits only, max 2, so the box can be briefly empty while typing
                onValueChange = { new -> if (new.length <= 2 && new.all(Char::isDigit)) text = new },
                enabled = enabled,
                suffix = "km",
                onDone = { focusManager.clearFocus() },
                modifier = Modifier
                    .width(72.dp)
                    .onFocusChanged { if (!it.isFocused) commit() } // saves on Done or tapping away
            )
            Text(
                if (maxKm >= MAX_DISTANCE_KM) stringResource(R.string.filter_distance_any)
                else stringResource(R.string.filter_distance_within, maxKm),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.filter_distance_less)) {
                if (enabled) onChange(maxKm - 1)
            }
            Slider(
                value = maxKm.toFloat(),
                onValueChange = { onChange(it.roundToInt()) },
                valueRange = 1f..MAX_DISTANCE_KM.toFloat(),
                steps = MAX_DISTANCE_KM - 2, // 25 whole-number stops, it still snaps to them
                // the stops are still there, just the dots marking them are made see-through
                colors = SliderDefaults.colors(
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                    disabledActiveTickColor = Color.Transparent,
                    disabledInactiveTickColor = Color.Transparent
                ),
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            AppIconButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.filter_distance_more)) {
                if (enabled) onChange(maxKm + 1)
            }
        }

        if (!enabled) {
            Text(
                stringResource(R.string.filter_distance_no_location),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}