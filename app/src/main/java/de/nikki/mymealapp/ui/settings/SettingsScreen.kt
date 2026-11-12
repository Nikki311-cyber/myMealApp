package de.nikki.mymealapp.ui.settings

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.nikki.mymealapp.R
import de.nikki.mymealapp.data.ReminderSettings
import de.nikki.mymealapp.reminders.ReminderType
import de.nikki.mymealapp.reminders.hasNotificationPermission
import de.nikki.mymealapp.ui.SelectDropdown
import de.nikki.mymealapp.ui.HintCard
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var hasPermission by remember { mutableStateOf(hasNotificationPermission(context)) }

    // Fragt Android nach der Erlaubnis und meldet das Ergebnis zurück
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    // Kommst du aus den System-Einstellungen zurück, nochmal prüfen
    LifecycleResumeEffect(Unit) {
        hasPermission = hasNotificationPermission(context)
        onPauseOrDispose {  }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) } }
            )
        }
    ) { innnerPadding ->
        settings?.let { current ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innnerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!hasPermission) {
                    HintCard(stringResource(R.string.settings_permission_missing))
                    Row {
                        TextButton(onClick = {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }) { Text(stringResource(R.string.settings_permission_allow)) }
                        TextButton(onClick = {
                            // Falls Android nicht mehr fragt: direkt in die System-Einstellungen
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            context.startActivity(intent)
                        }) { Text(stringResource(R.string.settings_system_settings)) }
                    }
                }

                ReminderType.entries.forEach { type ->
                    ReminderSection(
                        type = type,
                        reminder = current.forType(type),
                        onChange = { viewModel.updateReminder(type, it) },
                        onTest = { viewModel.sendTestNotification(type) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSection(
    type: ReminderType,
    reminder: ReminderSettings,
    onChange: (ReminderSettings) -> Unit,
    onTest: () -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(type.labelRes), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(type.descriptionRes), style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = reminder.enabled,
                    onCheckedChange = { onChange(reminder.copy(enabled = it)) }
                )
            }

            if (reminder.enabled) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectDropdown(
                        selected = reminder.day,
                        options = DayOfWeek.values().toList(),
                        optionText = { it.getDisplayName(TextStyle.FULL, Locale.getDefault()) },
                        onSelect = { onChange(reminder.copy(day = it)) }
                    )
                    OutlinedButton(onClick = { showTimePicker = true }) {
                        val time = reminder.time.format(timeFormatter)
                        Text(stringResource(R.string.settings_time, time))
                    }
                }
                TextButton(onClick = onTest) {
                    Text(stringResource(R.string.settings_test_notification))
                }
            }
        }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(
            initialHour = reminder.time.hour,
            initialMinute = reminder.time.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    onChange(reminder.copy(time = LocalTime.of(state.hour, state.minute)))
                    showTimePicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}