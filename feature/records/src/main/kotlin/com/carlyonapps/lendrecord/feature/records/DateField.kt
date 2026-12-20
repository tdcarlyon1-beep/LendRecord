package com.carlyonapps.lendrecord.feature.records

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * A labelled date field that opens Material 3's own [DatePickerDialog] rather
 * than a free-text entry — the gap this fills (Part 6.3/8). [allowClear]
 * shows a clear (×) action when a date is set, for optional dates such as
 * expected return.
 *
 * [DatePickerState.selectedDateMillis] is always UTC midnight of the chosen
 * day, regardless of device timezone — a well-known Compose Material3 quirk.
 * Everywhere else in this app treats a stored date `Long` as local-timezone
 * wall-clock time (e.g. `SimpleDateFormat("d MMM yyyy").format(Date(...))`
 * with the default timezone, used throughout Record Detail and elsewhere).
 * Converting both ways here — UTC midnight to local midnight on confirm, and
 * back on open — keeps that assumption true everywhere else in the app; left
 * unconverted, a date picked during British Summer Time would round-trip one
 * day off whenever displayed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DateField(
    label: String,
    dateMillis: Long?,
    onDateSelected: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    allowClear: Boolean = false,
) {
    var showPicker by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.UK) }

    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.CalendarToday, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(dateMillis?.let { dateFormat.format(Date(it)) } ?: "Not set")
            }
            if (allowClear && dateMillis != null) {
                IconButton(onClick = { onDateSelected(null) }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear $label")
                }
            }
        }
    }

    if (showPicker) {
        val initialUtcMillis = localMillisToUtcMidnight(dateMillis ?: System.currentTimeMillis())
        val state = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onDateSelected(utcMidnightToLocalMidnight(it)) }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(state = state)
        }
    }
}

/** Local-timezone millis (any time of day) -> UTC millis at midnight of the
 *  same calendar day, for initialising [DatePickerState]. Internal (not
 *  private) so DateFieldTimezoneTest can exercise it directly — this is the
 *  BST-bug-fix logic flagged in IMPLEMENTATION_STATUS.md, worth a regression
 *  test on its own rather than only indirectly via a Compose UI test. */
internal fun localMillisToUtcMidnight(localMillis: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = localMillis }
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }
    return utc.timeInMillis
}

/** The reverse: UTC midnight from [DatePickerState.selectedDateMillis] ->
 *  local-timezone midnight of the same calendar day, for storing/displaying
 *  consistently with the rest of the app. Internal for the same testing
 *  reason as [localMillisToUtcMidnight]. */
internal fun utcMidnightToLocalMidnight(utcMillis: Long): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
    val local = Calendar.getInstance().apply {
        clear()
        set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
    }
    return local.timeInMillis
}
