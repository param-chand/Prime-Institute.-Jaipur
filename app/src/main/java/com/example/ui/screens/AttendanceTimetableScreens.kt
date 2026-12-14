package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.CalendarCategory
import com.example.data.model.CalendarEventEntity
import com.example.data.model.TimetableSlotEntity
import com.example.data.model.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.DonutProgressIndicator
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PrimeCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange
import java.util.UUID

@Composable
fun AttendanceTimetableScreen(
    uiState: PrimeUiState,
    onMarkAttendance: (date: String, batchId: String, courseId: String, studentId: String, status: AttendanceStatus, remark: String) -> Unit,
    onSaveSlot: (TimetableSlotEntity) -> Unit,
    onToggleCancelSlot: (TimetableSlotEntity) -> Unit
) {
    val role = uiState.currentRole ?: UserRole.STUDENT
    val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
    val student = if (role == UserRole.PARENT) uiState.linkedStudent else uiState.currentUser

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedBatchId by remember { mutableStateOf(uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha") }
    var selectedDate by remember { mutableStateOf("2026-12-13") }
    var calendarViewMode by remember { mutableStateOf(false) }
    var showAddSlotDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Attendance") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Timetable") })
        }

        if (selectedTab == 0) {
            if (isStaff) {
                val selectedBatch = uiState.batches.firstOrNull { it.id == selectedBatchId }
                val batchStudents = uiState.users.filter {
                    it.role == UserRole.STUDENT.name && it.batchIdsCsv.contains(selectedBatchId)
                }
                val dateRecords = uiState.attendance.filter { it.date == selectedDate && it.batchId == selectedBatchId }
                    .associateBy { it.studentId }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 900.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader("Digital Attendance Register", subtitle = "Mark Present, Absent, or Late with date selection")
                    }
                    item {
                        FilterChipRow(
                            items = uiState.batches,
                            selected = selectedBatch ?: uiState.batches.first(),
                            labelProvider = { it.name },
                            onSelect = { selectedBatchId = it.id }
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = selectedDate,
                            onValueChange = { selectedDate = it },
                            label = { Text("Date (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(batchStudents, key = { it.id }) { stu ->
                        val existing = dateRecords[stu.id]
                        val currentStatus = AttendanceStatus.entries.firstOrNull { it.name == existing?.status }
                        var remark by remember(stu.id, selectedDate, existing?.remark) { mutableStateOf(existing?.remark.orEmpty()) }
                        PrimeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(stu.fullName, style = MaterialTheme.typography.titleMedium)
                                    Text(stu.code, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (currentStatus != null) {
                                    StatusBadge(
                                        text = currentStatus.label,
                                        tone = when (currentStatus) {
                                            AttendanceStatus.PRESENT -> BadgeTone.SUCCESS
                                            AttendanceStatus.LATE -> BadgeTone.WARNING
                                            AttendanceStatus.ABSENT -> BadgeTone.ERROR
                                        }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AttendanceStatus.entries.forEach { st ->
                                    FilterChip(
                                        selected = currentStatus == st,
                                        onClick = {
                                            onMarkAttendance(
                                                selectedDate,
                                                selectedBatchId,
                                                selectedBatch?.courseId ?: stu.courseId,
                                                stu.id,
                                                st,
                                                remark
                                            )
                                        },
                                        label = { Text(st.label) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = remark,
                                onValueChange = { remark = it },
                                label = { Text("Remark (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                // Student / Parent Read-Only Attendance Report
                val records = uiState.attendance.filter { it.studentId == student?.id }
                val total = records.size
                val present = records.count { it.status == AttendanceStatus.PRESENT.name }
                val late = records.count { it.status == AttendanceStatus.LATE.name }
                val absent = records.count { it.status == AttendanceStatus.ABSENT.name }
                val pct = if (total > 0) ((present + late) * 100f) / total else 100f

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 900.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        PrimeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Attendance Overview", style = MaterialTheme.typography.titleLarge)
                                    Text("Total: $total • Present: $present • Late: $late • Absent: $absent", style = MaterialTheme.typography.bodySmall)
                                }
                                DonutProgressIndicator(percentage = pct, centerLabel = "${pct.toInt()}%", ringColor = SuccessGreen)
                            }
                        }
                    }
                    items(records, key = { it.id }) { rec ->
                        val tone = when (rec.status) {
                            AttendanceStatus.PRESENT.name -> BadgeTone.SUCCESS
                            AttendanceStatus.LATE.name -> BadgeTone.WARNING
                            else -> BadgeTone.ERROR
                        }
                        PrimeCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(rec.date, style = MaterialTheme.typography.titleSmall)
                                    if (rec.remark.isNotBlank()) Text(rec.remark, style = MaterialTheme.typography.bodySmall)
                                }
                                StatusBadge(text = rec.status, tone = tone)
                            }
                        }
                    }
                }
            }
        } else {
            // Timetable Tab (List & Calendar grouped views)
            val context = LocalContext.current
            val slots = if (isStaff) uiState.timetable else {
                val myBatches = student?.batchIdsCsv?.split(",")?.toSet().orEmpty()
                uiState.timetable.filter { it.courseId == student?.courseId || it.batchId in myBatches }
            }

            Scaffold(
                floatingActionButton = {
                    if (isStaff) {
                        FloatingActionButton(onClick = { showAddSlotDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Schedule class")
                        }
                    }
                }
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .widthIn(max = 900.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader(
                            title = "Class Timetable",
                            subtitle = if (calendarViewMode) "Calendar Date Grouping" else "Chronological List View",
                            actionLabel = if (calendarViewMode) "List View" else "Calendar View",
                            onActionClick = { calendarViewMode = !calendarViewMode }
                        )
                    }
                    val grouped = if (calendarViewMode) slots.groupBy { it.dateLabel } else mapOf("All Scheduled Sessions" to slots)
                    grouped.forEach { (header, groupSlots) ->
                        item {
                            Text(header, style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                        }
                        items(groupSlots, key = { it.id }) { slot ->
                            PrimeCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(
                                        text = "${slot.dayOfWeek} • ${slot.startTime}–${slot.endTime}",
                                        tone = if (slot.isCancelled) BadgeTone.ERROR else BadgeTone.PRIMARY
                                    )
                                    if (slot.isCancelled) StatusBadge("Cancelled", BadgeTone.ERROR)
                                    else if (slot.isLiveClass) StatusBadge("Live Class", BadgeTone.GOLD)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(slot.subject, style = MaterialTheme.typography.titleMedium)
                                Text("Faculty: ${slot.teacherName} • Room: ${slot.room}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (slot.meetingLink.isNotBlank() && !slot.isCancelled) {
                                        OutlinedButton(onClick = {
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slot.meetingLink))) }
                                        }) {
                                            Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Join Link")
                                        }
                                    }
                                    if (isStaff) {
                                        TextButton(onClick = { onToggleCancelSlot(slot) }) {
                                            Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (slot.isCancelled) "Restore" else "Cancel Class")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSlotDialog) {
        var subject by remember { mutableStateOf("") }
        var day by remember { mutableStateOf("Today") }
        var date by remember { mutableStateOf("2026-12-15") }
        var start by remember { mutableStateOf("04:00 PM") }
        var end by remember { mutableStateOf("05:30 PM") }
        var room by remember { mutableStateOf("Hall 201") }
        var meetingLink by remember { mutableStateOf("https://meet.google.com/prime-live") }
        var isLive by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddSlotDialog = false },
            title = { Text("Schedule Class") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject & Topic") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = day, onValueChange = { day = it }, label = { Text("Day Label") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Classroom") })
                    OutlinedTextField(value = meetingLink, onValueChange = { meetingLink = it }, label = { Text("Meeting Link (optional)") })
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Live Online Session")
                        Switch(checked = isLive, onCheckedChange = { isLive = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveSlot(
                        TimetableSlotEntity(
                            id = "tt_${UUID.randomUUID().toString().take(6)}",
                            dayOfWeek = day,
                            dateLabel = date,
                            startTime = start,
                            endTime = end,
                            courseId = uiState.courses.firstOrNull()?.id ?: "crs_jee",
                            batchId = uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha",
                            subject = subject.ifBlank { "Special Doubt Clinic" },
                            teacherId = uiState.currentUser?.id.orEmpty(),
                            teacherName = uiState.currentUser?.fullName ?: "Faculty",
                            room = room,
                            meetingLink = meetingLink,
                            isLiveClass = isLive
                        )
                    )
                    showAddSlotDialog = false
                }) { Text("Schedule") }
            },
            dismissButton = { TextButton(onClick = { showAddSlotDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun LiveClassesScreen(uiState: PrimeUiState) {
    val context = LocalContext.current
    val liveSessions = uiState.timetable.filter { it.isLiveClass && !it.isCancelled }
    val recorded = uiState.timetable.filter { it.recordedVideoUrl.isNotBlank() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Live & Recorded Video Learning", subtitle = "External meeting sessions and organized lecture archives")
        }
        item {
            Text("Upcoming Live Sessions", style = MaterialTheme.typography.titleMedium)
        }
        items(liveSessions, key = { "live_${it.id}" }) { slot ->
            PrimeCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(slot.subject, style = MaterialTheme.typography.titleMedium)
                        Text("${slot.dateLabel} • ${slot.startTime} – ${slot.endTime} • ${slot.teacherName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slot.meetingLink))) }
                    }) {
                        Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Join")
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            Text("Recorded Lectures Archive", style = MaterialTheme.typography.titleMedium)
        }
        items(recorded, key = { "rec_${it.id}" }) { slot ->
            PrimeCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(slot.subject, style = MaterialTheme.typography.titleSmall)
                        Text("${slot.teacherName} • Recorded Session", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slot.recordedVideoUrl))) }
                    }) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Watch")
                    }
                }
            }
        }
    }
}

@Composable
fun AcademicCalendarScreen(
    uiState: PrimeUiState,
    canEdit: Boolean,
    onSaveEvent: (CalendarEventEntity) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("ALL") }
    var showAddEvent by remember { mutableStateOf(false) }

    val filtered = uiState.calendarEvents.filter { selectedCategory == "ALL" || it.category == selectedCategory }

    Scaffold(
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(onClick = { showAddEvent = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add academic event")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .widthIn(max = 900.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader("Academic & Exam Calendar", subtitle = "Unit tests, mock exams, board dates, deadlines, and holidays")
            }
            item {
                val cats = listOf("ALL") + CalendarCategory.entries.map { it.name }
                FilterChipRow(
                    items = cats,
                    selected = selectedCategory,
                    labelProvider = { k -> CalendarCategory.entries.firstOrNull { it.name == k }?.label ?: "All Events" },
                    onSelect = { selectedCategory = it }
                )
            }
            items(filtered, key = { it.id }) { ev ->
                val cat = CalendarCategory.entries.firstOrNull { it.name == ev.category } ?: CalendarCategory.EVENT
                val tone = when (cat) {
                    CalendarCategory.HOLIDAY -> BadgeTone.SUCCESS
                    CalendarCategory.DEADLINE -> BadgeTone.WARNING
                    CalendarCategory.BOARD_EXAM, CalendarCategory.EXAM, CalendarCategory.MOCK_TEST -> BadgeTone.GOLD
                    else -> BadgeTone.PRIMARY
                }
                PrimeCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge(text = cat.label, tone = tone)
                        Text(ev.date, style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(ev.title, style = MaterialTheme.typography.titleMedium)
                    Text(ev.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showAddEvent) {
        var title by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("2026-12-28") }
        var desc by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(CalendarCategory.MOCK_TEST) }

        AlertDialog(
            onDismissRequest = { showAddEvent = false },
            title = { Text("Add Calendar Date") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event / Exam Title") })
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") })
                    FilterChipRow(items = CalendarCategory.entries, selected = cat, labelProvider = { it.label }, onSelect = { cat = it })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveEvent(
                        CalendarEventEntity(
                            id = "cal_${UUID.randomUUID().toString().take(6)}",
                            title = title.ifBlank { "Academic Event" },
                            date = date,
                            category = cat.name,
                            courseId = "",
                            description = desc
                        )
                    )
                    showAddEvent = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddEvent = false }) { Text("Cancel") } }
        )
    }
}
