package com.wellness.habitlog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wellness.habitlog.data.HabitEntry
import com.wellness.habitlog.ui.components.habitColor
import com.wellness.habitlog.ui.components.habitIcon
import com.wellness.habitlog.viewmodel.HabitViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    viewModel: HabitViewModel,
    habitId: Int?,
    initialHabitType: String? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val isEditing = habitId != null

    var selectedHabitType by remember { 
        mutableStateOf(initialHabitType ?: HabitViewModel.HABIT_TYPES[0]) 
    }
    var quantityText      by remember { mutableStateOf("") }
    var notes             by remember { mutableStateOf("") }
    var selectedDate      by remember { mutableStateOf(System.currentTimeMillis()) }

    var quantityError by remember { mutableStateOf<String?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis <= System.currentTimeMillis()
        }
    )

    LaunchedEffect(habitId) {
        if (habitId != null) {
            val entry = viewModel.getHabitById(habitId)
            if (entry != null) {
                selectedHabitType = entry.habitType
                quantityText      = formatEditValue(entry.quantityOrDuration)
                notes             = entry.notes
                selectedDate      = entry.date
            }
        }
    }

    val currentUnit = HabitViewModel.getDefaultUnit(selectedHabitType)

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDate = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    fun validateAndSave() {
        val qty = quantityText.trim().toDoubleOrNull()
        when {
            quantityText.isBlank() -> {
                quantityError = "Please enter a value"
                return
            }
            qty == null -> {
                quantityError = "Please enter a valid number"
                return
            }
            qty <= 0 -> {
                quantityError = "Value must be greater than 0"
                return
            }
        }
        quantityError = null

        val cal = Calendar.getInstance()
        cal.timeInMillis = selectedDate
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val normalizedDate = cal.timeInMillis

        val entry = HabitEntry(
            id                 = habitId ?: 0,
            habitType          = selectedHabitType,
            quantityOrDuration = qty!!,
            unit               = currentUnit,
            notes              = notes.trim(),
            date               = normalizedDate,
            timestamp          = System.currentTimeMillis()
        )

        if (isEditing) viewModel.updateHabit(entry) else viewModel.addHabit(entry)
        onSaved()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Entry" else "Log $selectedHabitType",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            if (!isEditing && initialHabitType == null) {
                Text(
                    text = "Habit Type",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                HabitTypeSelector(
                    selectedType = selectedHabitType,
                    onTypeSelected = { selectedHabitType = it }
                )
            }

            OutlinedTextField(
                value = quantityText,
                onValueChange = {
                    quantityText  = it
                    quantityError = null
                },
                label = { Text("$selectedHabitType ($currentUnit)") },
                placeholder = {
                    Text(
                        when (selectedHabitType) {
                            "Water"      -> "e.g. 500"
                            "Exercise"   -> "e.g. 30"
                            "Sleep"      -> "e.g. 7.5"
                            "Meditation" -> "e.g. 10"
                            else         -> "Enter value"
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = habitIcon(selectedHabitType),
                        contentDescription = null,
                        tint = habitColor(selectedHabitType)
                    )
                },
                trailingIcon = {
                    Text(
                        text = currentUnit,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                },
                isError = quantityError != null,
                supportingText = quantityError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("How did it go?") },
                leadingIcon = {
                    Icon(Icons.Filled.Notes, contentDescription = null)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp),
                maxLines = 4
            )

            Text(
                text = "Date",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
                        .format(Date(selectedDate))
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = ::validateAndSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = if (isEditing) Icons.Filled.Save else Icons.Filled.Add,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEditing) "Save Changes" else "Log Habit",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun HabitTypeSelector(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    val types = HabitViewModel.HABIT_TYPES
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in types.chunked(2)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { type ->
                    val selected = selectedType == type
                    val accent   = habitColor(type)
                    FilterChip(
                        selected = selected,
                        onClick  = { onTypeSelected(type) },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = habitIcon(type),
                                    contentDescription = type,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(type)
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.15f),
                            selectedLabelColor     = accent,
                            selectedLeadingIconColor = accent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

private fun formatEditValue(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString()
    else value.toString()
