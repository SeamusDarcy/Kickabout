package com.group24_msd_project.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R
import com.group24_msd_project.data.BookingResult
import com.group24_msd_project.data.Venue
import com.group24_msd_project.util.DateTimeHelper
import com.group24_msd_project.viewmodel.bookingMessage

// A page whose content scrolls while a row of buttons stays pinned along the bottom, like Back to map and Book.
// above sits just over the buttons, so something like the booking result is always seen right after pressing Book.
// The content scrolls on its own, so long pages still fit in landscape
@Composable
fun PinnedButtonsScreen(
    above: @Composable ColumnScope.() -> Unit = {},
    buttons: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // weight(1f) gives the scrolling part all the height the bottom bar doesn't use
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            above()
            // SpaceEvenly keeps the gaps either side of and between the buttons the same
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                content = buttons
            )
        }
    }
}

// A small heading above a group of controls, like "Pick a time"
@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

// The venue card at the top of the venue screen, under the venue name:
// where and what on the left (address, sports, indoor), when and how far on the right
// (opening hours, distance, the picked date), each pair on the same line.
// The date can be tapped to change it, onDateClick opens the date picker.
// distanceMetres is null when we don't know where the user is, so that spot is left blank
@Composable
fun VenueInfo(venue: Venue, distanceMetres: Double?, date: String, onDateClick: () -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoRow(
                venue.address,
                stringResource(R.string.venue_hours, venue.openingHour, venue.closingHour)
            )
            InfoRow(
                stringResource(R.string.venue_sports, sportListLabel(venue.sports)),
                if (distanceMetres != null) stringResource(R.string.venue_distance_away, distanceMetres / 1000) else ""
            )
            InfoRow(stringResource(if (venue.indoor) R.string.venue_indoor else R.string.venue_outdoor)) {
                EditableText(friendlyDate(date), stringResource(R.string.booking_change_date), onDateClick)
            }
        }
    }
}

// What the user is about to book, pinned just above the Back to map and Book buttons, laid out like the venue card.
// Private or open on the left with the time on the right, the sport with the date, then the address.
// hour and sport are null until picked, then it says nothing is selected yet.
// booked turns the card sand coloured and adds "Booked" under the date, this replaces the old success message
@Composable
fun BookingSummary(
    venue: Venue,
    date: String,
    hour: Int?,
    sport: String?,
    openGame: Boolean,
    totalSpots: Int,
    booked: Boolean = false
) {
    AppCard(modifier = Modifier.fillMaxWidth(), highlighted = booked) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoRow(
                if (openGame) stringResource(R.string.booking_summary_open, totalSpots)
                else stringResource(R.string.booking_summary_private),
                // every slot is one hour, so it ends at the next hour
                if (hour != null) stringResource(R.string.venue_hours, hour, hour + 1)
                else stringResource(R.string.booking_no_time)
            )
            // sportLabel so the sport shows in Irish too, the stored name stays English
            InfoRow(if (sport != null) sportLabel(sport) else stringResource(R.string.booking_no_sport), friendlyDate(date))
            if (booked) {
                // address on the left, Booked on the right so it sits right under the date
                InfoRow(venue.address) {
                    Text(
                        stringResource(R.string.booking_booked),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(venue.address)
            }
        }
    }
}

// A row of chips where one can be picked, wraps onto the next line when full.
// T is whatever the chips stand for (an hour, a sport...), label turns it into the text on the chip
// and isEnabled says if it can be tapped (taken slots are greyed out)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChipPicker(
    items: List<T>,
    selected: T?,
    label: @Composable (T) -> String,
    isEnabled: (T) -> Boolean = { true },
    onPick: (T) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (item in items) {
            FilterChip(
                selected = item == selected,
                onClick = { onPick(item) },
                enabled = isEnabled(item),
                label = { Text(label(item)) }
            )
        }
    }
}

// Text on the left, switch on the right. weight(1f) makes the text take the space.
// The text is styled like SectionTitle so it matches "Select a time" and "Select a sport"
@Composable
fun SwitchRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

// Minus button, the number, plus button, inside a thin grey rounded border like the time and sport chips.
// outlineVariant and shapes.small are the same colour and corners the chips use. The descriptions are read out by TalkBack
@Composable
fun NumberStepper(
    value: Int,
    lessDescription: String,
    moreDescription: String,
    onLess: () -> Unit,
    onMore: () -> Unit
) {
    Row(
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconButton(Icons.Default.Remove, lessDescription, onClick = onLess)
        Text(value.toString(), style = MaterialTheme.typography.titleMedium)
        AppIconButton(Icons.Default.Add, moreDescription, onClick = onMore)
    }
}

// Date picker popup where past days are greyed out.
// onPick gets the date as year first text like "2026-12-03", then the popup closes
// selectedDate is the date already chosen, so the picker opens with that day highlighted
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FutureDatePickerDialog(selectedDate: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val pickerState = rememberDatePickerState(
        // the picker works in midnight UTC millis not text, null just means no day highlighted
        initialSelectedDateMillis = DateTimeHelper.pickerMillisFromDate(selectedDate),
        // an object expression, kotlin's way of making a one off class that fills in an interface
        // (an anonymous class in java)
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val date = DateTimeHelper.dateFromPickerMillis(utcTimeMillis)
                return DateTimeHelper.dateIsTodayOrLater(date, DateTimeHelper.todayAsText())
            }
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            AppTextButton(stringResource(R.string.dialog_ok)) {
                // null if the user pressed OK without tapping a day
                val millis = pickerState.selectedDateMillis
                if (millis != null) {
                    onPick(DateTimeHelper.dateFromPickerMillis(millis))
                }
                onDismiss()
            }
        },
        dismissButton = {
            AppTextButton(stringResource(R.string.dialog_cancel), onDismiss)
        }
    ) {
        DatePicker(state = pickerState)
    }
}

// What went wrong after Book was pressed, in the theme's error colour.
// Draws nothing while result is null (nothing tried yet) or on success, the booking summary shows that instead
@Composable
fun BookingResultText(result: BookingResult?) {
    val messageId = bookingMessage(result)
    if (messageId != null) {
        FieldError(true, stringResource(messageId))
    }
}
