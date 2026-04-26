package com.wellness.habitlog.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wellness.habitlog.data.HabitEntry
import com.wellness.habitlog.ui.components.HabitCard
import com.wellness.habitlog.ui.components.formatValue
import com.wellness.habitlog.ui.components.habitColor
import com.wellness.habitlog.ui.components.habitContainerColor
import com.wellness.habitlog.ui.components.habitIcon
import com.wellness.habitlog.viewmodel.HabitViewModel
import java.text.SimpleDateFormat
import java.util.*


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitStatsScreen(
    viewModel: HabitViewModel,
    habitType: String,
    onBack: () -> Unit,
    onAddClick: (String) -> Unit,
    onEntryClick: (Int) -> Unit
) {
    val filteredHabits by viewModel.habits.collectAsStateWithLifecycle()
    val summaries by viewModel.summaries.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()


    val allHabitEntries by viewModel.getHabitsByType(habitType).collectAsStateWithLifecycle(initialValue = emptyList())

    val accent = habitColor(habitType)
    val container = habitContainerColor(habitType)
    val summary = summaries.find { it.habitType == habitType }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var entryToDelete by remember { mutableStateOf<HabitEntry?>(null) }

    if (entryToDelete != null) {
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = { Text("Delete Entry") },
            text = { Text("Are you sure you want to delete this log? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteHabit(entryToDelete!!)
                    entryToDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { entryToDelete = null }) { Text("Cancel") } }
        )
    }

    LaunchedEffect(habitType) {
        viewModel.setHabitTypeFilter(habitType)
        val (s, e) = thisWeekRange()
        viewModel.setDateRangeFilter(s, e)
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { date ->
                        val start = date
                        val end = date + 86_400_000L - 1L
                        viewModel.setDateRangeFilter(start, end)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(habitType, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = accent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAddClick(habitType) },
                containerColor = accent,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Log $habitType") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                StatsSummaryHeader(summary, accent, container)
            }

            item {
                DynamicActivityChart(allHabitEntries, filterState, accent)
            }

            item {
                FilterSection(
                    currentStart = filterState.startDate,
                    currentEnd = filterState.endDate,
                    accentColor = accent,
                    onRangeSelected = { start, end -> viewModel.setDateRangeFilter(start, end) },
                    onPickDate = { showDatePicker = true }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Badge(containerColor = accent.copy(alpha = 0.1f), contentColor = accent) {
                        Text("${filteredHabits.size} Logs", modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp))
                    }
                }
            }

            if (filteredHabits.isEmpty()) {
                item { EmptyHistoryState(habitType, accent) }
            } else {
                items(filteredHabits, key = { it.id }) { entry ->
                    HabitCard(
                        entry = entry,
                        onClick = { onEntryClick(entry.id) },
                        onDelete = { entryToDelete = entry }
                    )
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun StatsSummaryHeader(summary: com.wellness.habitlog.viewmodel.HabitSummary?, accent: Color, container: Color) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(habitIcon(summary?.habitType ?: ""), null, tint = accent, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Current Streak", style = MaterialTheme.typography.labelMedium, color = accent.copy(alpha = 0.6f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${summary?.streak ?: 0} Days", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = accent)
                        if ((summary?.streak ?: 0) > 0) {
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFFF6F00), modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
            
            Spacer(Modifier.height(24.dp))
            HorizontalDivider(thickness = 1.dp, color = accent.copy(alpha = 0.08f))
            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem("Today", formatValue(summary?.totalToday ?: 0.0, summary?.unit ?: ""), accent)
                StatItem("This Week", formatValue(summary?.totalThisWeek ?: 0.0, summary?.unit ?: ""), accent)
                StatItem("This Month", formatValue(summary?.totalThisMonth ?: 0.0, summary?.unit ?: ""), accent)
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, accent: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = accent.copy(alpha = 0.6f), fontWeight = FontWeight.Medium)
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = accent)
    }
}

@Composable
fun DynamicActivityChart(entries: List<HabitEntry>, filter: com.wellness.habitlog.viewmodel.FilterState, accent: Color) {
    val (todayStart, todayEnd) = todayRange()
    val (weekStart, weekEnd) = thisWeekRange()
    val (monthStart, monthEnd) = thisMonthRange()

    val chartData = remember(entries, filter) {
        when {
            // SINGLE DAY (including Today or Specific Date): Show 4 intervals of 6 hours
            filter.startDate != null && filter.endDate != null && (filter.endDate!! - filter.startDate!! <= 86400000L) -> {
                val intervals = mutableListOf<Pair<String, Double>>()
                val labels = listOf("6am", "12pm", "6pm", "12am")
                for (i in 0..3) {
                    val start = filter.startDate!! + i * 6 * 3600000L
                    val end = start + 6 * 3600000L
                    val total = entries.filter { it.timestamp in start until end }.sumOf { it.quantityOrDuration }
                    intervals.add(labels[i] to total)
                }
                intervals
            }

            filter.startDate == weekStart && filter.endDate == weekEnd -> {
                val days = mutableListOf<Pair<String, Double>>()
                val cal = Calendar.getInstance()
                cal.firstDayOfWeek = Calendar.MONDAY
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                for (i in 0..6) {
                    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                    val s = cal.timeInMillis
                    val e = s + 86400000L
                    val total = entries.filter { it.date in s until e }.sumOf { it.quantityOrDuration }
                    days.add(SimpleDateFormat("EEE", Locale.getDefault()).format(cal.time) to total)
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
                days
            }

            filter.startDate == monthStart && filter.endDate == monthEnd -> {
                val weeks = mutableListOf<Pair<String, Double>>()
                for (i in 3 downTo 0) {
                    val e = System.currentTimeMillis() - i * 7 * 86400000L
                    val s = e - 7 * 86400000L
                    val total = entries.filter { it.date in s until e }.sumOf { it.quantityOrDuration }
                    weeks.add("W${4-i}" to total)
                }
                weeks
            }

            else -> {
                val months = mutableListOf<Pair<String, Double>>()
                val cal = Calendar.getInstance()
                for (i in 5 downTo 0) {
                    cal.timeInMillis = System.currentTimeMillis()
                    cal.add(Calendar.MONTH, -i)
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    val s = cal.timeInMillis
                    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                    val eCal = cal.clone() as Calendar
                    eCal.add(Calendar.MONTH, 1)
                    val e = eCal.timeInMillis
                    val total = entries.filter { it.date in s until e }.sumOf { it.quantityOrDuration }
                    months.add(SimpleDateFormat("MMM", Locale.getDefault()).format(s) to total)
                }
                months
            }
        }
    }

    val maxVal = chartData.maxOfOrNull { it.second }?.coerceAtLeast(1.0) ?: 1.0

    Card(
        shape = RoundedCornerShape(32.dp),
        modifier = Modifier.fillMaxWidth().height(260.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Activity Analytics", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    repeat(4) { HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)) }
                }
                
                Row(
                    modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    chartData.forEach { (label, value) ->
                        val barHeightFactor = if (value > 0) (value / (maxVal * 1.1)).coerceIn(0.1, 1.0).toFloat() else 0.02f
                        val animatedHeight by animateFloatAsState(targetValue = barHeightFactor, animationSpec = tween(1000), label = "barHeight")

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .wrapContentHeight(Alignment.Bottom)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(animatedHeight)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (value > 0) accent else accent.copy(alpha = 0.1f))
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterSection(currentStart: Long?, currentEnd: Long?, accentColor: Color, onRangeSelected: (Long?, Long?) -> Unit, onPickDate: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Analyze Period", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 16.dp)
        ) {
            item { FilterChipStyled("All Time", currentStart == null, accentColor) { onRangeSelected(null, null) } }
            item { 
                val (s, e) = todayRange()
                FilterChipStyled("Today", currentStart == s && currentEnd == e, accentColor) { onRangeSelected(s, e) } 
            }
            item { 
                val (s, e) = thisWeekRange()
                FilterChipStyled("This Week", currentStart == s && currentEnd == e, accentColor) { onRangeSelected(s, e) } 
            }
            item { 
                val (s, e) = thisMonthRange()
                FilterChipStyled("This Month", currentStart == s && currentEnd == e, accentColor) { onRangeSelected(s, e) } 
            }
            item { 
                IconButton(
                    onClick = onPickDate,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(accentColor.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.CalendarMonth, null, tint = accentColor, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun FilterChipStyled(label: String, selected: Boolean, accentColor: Color, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accentColor,
            selectedLabelColor = Color.White,
            containerColor = Color.Transparent,
            labelColor = accentColor
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = accentColor.copy(alpha = 0.3f),
            selectedBorderColor = accentColor,
            borderWidth = 1.dp
        )
    )
}

@Composable
fun EmptyHistoryState(habitType: String, accent: Color) {
    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(habitIcon(habitType), null, modifier = Modifier.size(64.dp), tint = accent.copy(alpha = 0.15f))
            Spacer(Modifier.height(16.dp))
            Text("No records found for this period.", color = MaterialTheme.colorScheme.outline, fontSize = 14.sp)
        }
    }
}

private fun todayRange(): Pair<Long, Long> {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    val s = cal.timeInMillis
    return s to s + 86_400_000L - 1L
}

private fun thisWeekRange(): Pair<Long, Long> {
    val cal = Calendar.getInstance()
    cal.firstDayOfWeek = Calendar.MONDAY
    cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    val s = cal.timeInMillis
    return s to s + 7 * 86_400_000L - 1L
}

private fun thisMonthRange(): Pair<Long, Long> {
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    val s = cal.timeInMillis
    cal.add(Calendar.MONTH, 1)
    return s to cal.timeInMillis - 1L
}
