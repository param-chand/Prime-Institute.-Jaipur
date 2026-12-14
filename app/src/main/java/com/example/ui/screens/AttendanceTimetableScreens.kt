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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PrimeBottomSheet
import com.example.ui.components.PrimeCard
import com.example.ui.components.PrimeDatePickerField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceTimetableScreen(
    uiState: PrimeUiState,
    onMarkAttendance: (date: String, batchId: String, courseId: String, studentId: String, status: AttendanceStatus, remark: String) -> Unit,
    onSaveSlot: (TimetableSlotEntity) -> Unit,
    onToggleCancelSlot: (TimetableSlotEntity) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val role = uiState.currentRole ?: UserRole.STUDENT
    val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
    val student = if (role == UserRole.PARENT) uiState.linkedStudent else uiState.currentUser

    val availableBatches = remember(uiState.batches, uiState.currentUser, role) {
        if (role == UserRole.TEACHER) {
            val assignedIds = uiState.currentUser?.batchIdsCsv?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty()
            val mine = uiState.batches.filter { it.teacherId == uiState.currentUser?.id || it.id in assignedIds }
            val others = uiState.batches.filterNot { it in mine }
            mine + others
        } else {
            uiState.batches
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedBatchId by remember { mutableStateOf(availableBatches.firstOrNull()?.id ?: "bat_jee_alpha") }
    var selectedDate by remember { mutableStateOf("2026-12-13") }
    var calendarViewMode by remember { mutableStateOf(false) }
    var showSlotSheet by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<TimetableSlotEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Attendance") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Timetable") })
        }

        if (selectedTab == 0) {
            if (isStaff) {
                val selectedBatch = availableBatches.firstOrNull { it.id == selectedBatchId } ?: availableBatches.firstOrNull()
                val batchStudents = uiState.users.filter {
                    it.role == UserRole.STUDENT.name && it.batchIdsCsv.contains(selectedBatchId)
                }
                val dateRecords = uiState.attendance
                    .filter { it.date == selectedDate && it.batchId == selectedBatchId }
                    .associateBy { it.studentId }

                val presentCount = batchStudents.count { dateRecords[it.id]?.status == AttendanceStatus.PRESENT.name }
                val lateCount = batchStudents.count { dateRecords[it.id]?.status == AttendanceStatus.LATE.name }
                val absentCount = batchStudents.count { dateRecords[it.id]?.status == AttendanceStatus.ABSENT.name }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 900.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader("Digital Attendance Register", subtitle = "Pick batch & date, then mark students")
                    }
                    if (availableBatches.isNotEmpty()) {
                        item {
                            FilterChipRow(
                                items = availableBatches,
                                selected = selectedBatch ?: availableBatches.first(),
                                labelProvider = { it.name },
                                onSelect = { selectedBatchId = it.id }
                            )
                        }
                    }
                    item {
                        PrimeDatePickerField(
                            label = "Attendance Date",
                            value = selectedDate,
                            onDateSelected = { selectedDate = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        PrimeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Batch Summary (${batchStudents.size} students)", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Present: $presentCount • Late: $lateCount • Absent: $absentCount",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (batchStudents.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = {
                                            batchStudents.forEach { stu ->
                                                val existingRemark = dateRecords[stu.id]?.remark.orEmpty()
                                                onMarkAttendance(
                                                    selectedDate,
                                                    selectedBatchId,
                                                    selectedBatch?.courseId ?: stu.courseId,
                                                    stu.id,
                                                    AttendanceStatus.PRESENT,
                                                    existingRemark
                                                )
                                            }
                                            onShowMessage("Marked all ${batchStudents.size} students Present for $selectedDate.")
                                        }
                                    ) {
                                        Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("All Present")
                                    }
                                }
                            }
                        }
                    }

                    if (batchStudents.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No Students in Batch",
                                message = "Assign students to ${selectedBatch?.name ?: "this batch"} from the User Directory."
                            )
                        }
                    } else {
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
                                    } else {
                                        StatusBadge(text = "Unmarked", tone = BadgeTone.NEUTRAL)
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
                                                onShowMessage("${stu.fullName}: ${st.label}")
                                            },
                                            label = { Text(st.label) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = remark,
                                    onValueChange = { remark = it },
                                    label = { Text("Remark (optional)") },
                                    singleLine = true,
                                    trailingIcon = {
                                        if (remark != existing?.remark.orEmpty()) {
                                            IconButton(onClick = {
                                                onMarkAttendance(
                                                    selectedDate,
                                                    selectedBatchId,
                                                    selectedBatch?.courseId ?: stu.courseId,
                                                    stu.id,
                                                    currentStatus ?: AttendanceStatus.PRESENT,
                                                    remark
                                                )
                                                onShowMessage("Saved remark for ${stu.fullName}")
                                            }) {
                                                Icon(Icons.Rounded.Check, contentDescription = "Save remark", tint = SuccessGreen)
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            } else {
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
                    if (records.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No Attendance Logs Yet",
                                message = "Attendance records marked by your batch mentor will show here."
                            )
                        }
                    } else {
                        items(records, key = { it.id }) { rec ->
                            val tone = when (rec.status) {
                                AttendanceStatus.PRESENT.name -> BadgeTone.SUCCESS
                                AttendanceStatus.LATE.name -> BadgeTone.WARNING
                                else -> BadgeTone.ERROR
                            }
                            PrimeCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(rec.date, style = MaterialTheme.typography.titleSmall)
                                        if (rec.remark.isNotBlank()) Text(rec.remark, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusBadge(text = rec.status, tone = tone)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val context = LocalContext.current
            val slots = if (isStaff) uiState.timetable else {
                val myBatches = student?.batchIdsCsv?.split(",")?.toSet().orEmpty()
                uiState.timetable.filter { it.courseId == student?.courseId || it.batchId in myBatches }
            }

            Scaffold(
                floatingActionButton = {
                    if (isStaff) {
                        FloatingActionButton(onClick = { editingSlot = null; showSlotSheet = true }) {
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
                            subtitle = if (calendarViewMode) "Grouped by Date" else "All Scheduled Sessions",
                            actionLabel = if (calendarViewMode) "List View" else "Calendar View",
                            onActionClick = { calendarViewMode = !calendarViewMode }
                        )
                    }
                    val grouped = if (calendarViewMode) slots.groupBy { it.dateLabel } else mapOf("Scheduled Sessions" to slots)
                    grouped.forEach { (header, groupSlots) ->
                        item {
                            Text(header, style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                        }
                        items(groupSlots, key = { it.id }) { slot ->
                            val batchName = uiState.batches.firstOrNull { it.id == slot.batchId }?.name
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
                                Text(
                                    "Faculty: ${slot.teacherName} • Room: ${slot.room}${if (!batchName.isNullOrBlank()) " • $batchName" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (slot.meetingLink.isNotBlank() && !slot.isCancelled) {
                                        OutlinedButton(onClick = {
                                            val ok = runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slot.meetingLink)))
                                            }.isSuccess
                                            if (!ok) onShowMessage("No meeting app installed for ${slot.meetingLink}")
                                        }) {
                                            Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Join Live")
                                        }
                                    }
                                    if (isStaff) {
                                        TextButton(onClick = { editingSlot = slot; showSlotSheet = true }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Edit")
                                        }
                                        TextButton(onClick = { onToggleCancelSlot(slot) }) {
                                            Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (slot.isCancelled) "Restore" else "Cancel")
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

    if (showSlotSheet) {
        TimetableSlotEditorSheet(
            uiState = uiState,
            existingSlot = editingSlot,
            onSave = { slot ->
                onSaveSlot(slot)
                showSlotSheet = false
            },
            onDismiss = { showSlotSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimetableSlotEditorSheet(
    uiState: PrimeUiState,
    existingSlot: TimetableSlotEntity?,
    onSave: (TimetableSlotEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val teachers = uiState.users.filter { it.role == UserRole.TEACHER.name && it.isActive }
    var subject by remember { mutableStateOf(existingSlot?.subject.orEmpty()) }
    var courseId by remember { mutableStateOf(existingSlot?.courseId ?: uiState.courses.firstOrNull()?.id.orEmpty()) }
    var batchId by remember { mutableStateOf(existingSlot?.batchId ?: uiState.batches.firstOrNull()?.id.orEmpty()) }
    var teacherId by remember {
        mutableStateOf(
            existingSlot?.teacherId?.ifBlank { uiState.currentUser?.id }
                ?: teachers.firstOrNull()?.id
                ?: uiState.currentUser?.id.orEmpty()
        )
    }
    var day by remember { mutableStateOf(existingSlot?.dayOfWeek ?: "Today") }
    var date by remember { mutableStateOf(existingSlot?.dateLabel ?: "2026-12-15") }
    var start by remember { mutableStateOf(existingSlot?.startTime ?: "04:00 PM") }
    var end by remember { mutableStateOf(existingSlot?.endTime ?: "05:30 PM") }
    var room by remember { mutableStateOf(existingSlot?.room ?: "Hall 201") }
    var meetingLink by remember { mutableStateOf(existingSlot?.meetingLink ?: "https://meet.google.com/prime-live") }
    var recordedUrl by remember { mutableStateOf(existingSlot?.recordedVideoUrl.orEmpty()) }
    var isLive by remember { mutableStateOf(existingSlot?.isLiveClass ?: true) }

    var crsExpanded by remember { mutableStateOf(false) }
    var batExpanded by remember { mutableStateOf(false) }
    var tchExpanded by remember { mutableStateOf(false) }

    val matchingBatches = uiState.batches.filter { it.courseId == courseId }.ifEmpty { uiState.batches }

    PrimeBottomSheet(
        title = if (existingSlot == null) "Schedule Class Session" else "Edit Class Session",
        subtitle = "Assign course, batch, faculty, and live/recorded links",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject & Topic *") },
            modifier = Modifier.fillMaxWidth()
        )
        ExposedDropdownMenuBox(expanded = crsExpanded, onExpandedChange = { crsExpanded = !crsExpanded }) {
            OutlinedTextField(
                value = uiState.courses.firstOrNull { it.id == courseId }?.title ?: "Select Course",
                onValueChange = {},
                readOnly = true,
                label = { Text("Course") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(crsExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(expanded = crsExpanded, onDismissRequest = { crsExpanded = false }) {
                uiState.courses.forEach { crs ->
                    DropdownMenuItem(
                        text = { Text(crs.title) },
                        onClick = {
                            courseId = crs.id
                            batchId = uiState.batches.firstOrNull { it.courseId == crs.id }?.id ?: batchId
                            crsExpanded = false
                        }
                    )
                }
            }
        }
        ExposedDropdownMenuBox(expanded = batExpanded, onExpandedChange = { batExpanded = !batExpanded }) {
            OutlinedTextField(
                value = uiState.batches.firstOrNull { it.id == batchId }?.name ?: "Select Batch",
                onValueChange = {},
                readOnly = true,
                label = { Text("Batch") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(batExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(expanded = batExpanded, onDismissRequest = { batExpanded = false }) {
                matchingBatches.forEach { b ->
                    DropdownMenuItem(
                        text = { Text("${b.name} (${b.timing})") },
                        onClick = { batchId = b.id; batExpanded = false }
                    )
                }
            }
        }
        if (teachers.isNotEmpty()) {
            ExposedDropdownMenuBox(expanded = tchExpanded, onExpandedChange = { tchExpanded = !tchExpanded }) {
                OutlinedTextField(
                    value = teachers.firstOrNull { it.id == teacherId }?.fullName ?: uiState.currentUser?.fullName ?: "Faculty",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Faculty Mentor") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(tchExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = tchExpanded, onDismissRequest = { tchExpanded = false }) {
                    teachers.forEach { t ->
                        DropdownMenuItem(
                            text = { Text(t.fullName) },
                            onClick = { teacherId = t.id; tchExpanded = false }
                        )
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = day, onValueChange = { day = it }, label = { Text("Day Label") }, modifier = Modifier.weight(0.9f))
            PrimeDatePickerField(label = "Date", value = date, onDateSelected = { date = it }, modifier = Modifier.weight(1.1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End") }, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Classroom / Studio") }, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Live Online Session", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = isLive, onCheckedChange = { isLive = it })
        }
        OutlinedTextField(value = meetingLink, onValueChange = { meetingLink = it }, label = { Text("Meeting URL (optional)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = recordedUrl, onValueChange = { recordedUrl = it }, label = { Text("Recorded Lecture URL (optional)") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                val chosenTeacher = teachers.firstOrNull { it.id == teacherId }
                onSave(
                    TimetableSlotEntity(
                        id = existingSlot?.id ?: "tt_${UUID.randomUUID().toString().take(6)}",
                        dayOfWeek = day.ifBlank { "Scheduled" },
                        dateLabel = date,
                        startTime = start,
                        endTime = end,
                        courseId = courseId,
                        batchId = batchId,
                        subject = subject.ifBlank { "Special Doubt Clinic" },
                        teacherId = chosenTeacher?.id ?: uiState.currentUser?.id.orEmpty(),
                        teacherName = chosenTeacher?.fullName ?: uiState.currentUser?.fullName ?: "Faculty",
                        room = room,
                        meetingLink = meetingLink.trim(),
                        isLiveClass = isLive,
                        recordedVideoUrl = recordedUrl.trim(),
                        isCancelled = existingSlot?.isCancelled ?: false
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (existingSlot == null) "Schedule Session" else "Save Changes")
        }
    }
}

@Composable
fun LiveClassesScreen(
    uiState: PrimeUiState,
    onSaveSlot: (TimetableSlotEntity) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val role = uiState.currentRole ?: UserRole.STUDENT
    val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
    val student = if (role == UserRole.PARENT) uiState.linkedStudent else uiState.currentUser
    val myBatches = student?.batchIdsCsv?.split(",")?.toSet().orEmpty()

    val visibleTimetable = if (isStaff) uiState.timetable else {
        uiState.timetable.filter { it.courseId == student?.courseId || it.batchId in myBatches }
    }
    val liveSessions = visibleTimetable.filter { it.isLiveClass && !it.isCancelled }
    val recorded = visibleTimetable.filter { it.recordedVideoUrl.isNotBlank() }
    var showAddLiveSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            if (isStaff) {
                FloatingActionButton(onClick = { showAddLiveSheet = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add live or recorded session")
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
                SectionHeader("Live & Recorded Video Learning", subtitle = "Join batch streams or replay lecture recordings")
            }
            item {
                Text("Live Sessions (${liveSessions.size})", style = MaterialTheme.typography.titleMedium)
            }
            if (liveSessions.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No Live Classes Active",
                        message = "Scheduled live online sessions for your batch will appear here."
                    )
                }
            } else {
                items(liveSessions, key = { "live_${it.id}" }) { slot ->
                    PrimeCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusBadge(text = "${slot.dayOfWeek} • ${slot.startTime} – ${slot.endTime}", tone = BadgeTone.GOLD)
                                Spacer(Modifier.height(4.dp))
                                Text(slot.subject, style = MaterialTheme.typography.titleMedium)
                                Text("${slot.dateLabel} • ${slot.teacherName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Button(onClick = {
                                if (slot.meetingLink.isBlank()) {
                                    onShowMessage("Meeting link has not been added for this session yet.")
                                } else {
                                    val ok = runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slot.meetingLink)))
                                    }.isSuccess
                                    if (!ok) onShowMessage("No compatible browser or video app found for ${slot.meetingLink}")
                                }
                            }) {
                                Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Join")
                            }
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(6.dp))
                Text("Recorded Lectures Archive (${recorded.size})", style = MaterialTheme.typography.titleMedium)
            }
            if (recorded.isEmpty()) {
                item {
                    PrimeCard {
                        Text("Recorded lecture replays will appear here once uploaded by faculty.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(recorded, key = { "rec_${it.id}" }) { slot ->
                    PrimeCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(slot.subject, style = MaterialTheme.typography.titleSmall)
                                Text("${slot.teacherName} • Recorded Replay", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = {
                                val ok = runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slot.recordedVideoUrl)))
                                }.isSuccess
                                if (!ok) onShowMessage("No video player/browser found for ${slot.recordedVideoUrl}")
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
    }

    if (showAddLiveSheet) {
        TimetableSlotEditorSheet(
            uiState = uiState,
            existingSlot = null,
            onSave = { slot ->
                onSaveSlot(slot)
                showAddLiveSheet = false
            },
            onDismiss = { showAddLiveSheet = false }
        )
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

        PrimeBottomSheet(
            title = "Add Calendar Event",
            subtitle = "Publish exam dates, deadlines, or holidays",
            onDismiss = { showAddEvent = false }
        ) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event / Exam Title *") }, modifier = Modifier.fillMaxWidth())
            PrimeDatePickerField(label = "Event Date", value = date, onDateSelected = { date = it }, modifier = Modifier.fillMaxWidth())
            FilterChipRow(items = CalendarCategory.entries, selected = cat, labelProvider = { it.label }, onSelect = { cat = it })
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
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
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Save Calendar Event")
            }
        }
    }
}
