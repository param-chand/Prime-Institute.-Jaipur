package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.ExamStatus
import com.example.data.model.SubmissionStatus
import com.example.data.model.TimetableSlotEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BadgeTone
import com.example.ui.components.BarChartCard
import com.example.ui.components.DonutProgressIndicator
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PrimeBottomSheet
import com.example.ui.components.PrimeCard
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.AppModule
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MutedGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange

@Composable
fun AdminDashboardScreen(
    uiState: PrimeUiState,
    onNavigate: (AppModule) -> Unit
) {
    val students = uiState.users.filter { it.role == UserRole.STUDENT.name }
    val activeStudents = students.count { it.isActive }
    val teachers = uiState.users.filter { it.role == UserRole.TEACHER.name }
    val upcomingExams = uiState.exams.count { it.status == ExamStatus.UPCOMING.name || it.status == ExamStatus.LIVE.name }
    val pendingAssignments = uiState.assignments.count { asg ->
        uiState.submissions.none { it.assignmentId == asg.id && it.status == SubmissionStatus.REVIEWED.name }
    }
    val todayAttendance = uiState.attendance.filter { it.date == "2026-12-13" }
    val attendancePct = if (todayAttendance.isNotEmpty()) {
        (todayAttendance.count { it.status != AttendanceStatus.ABSENT.name } * 100) / todayAttendance.size
    } else 0

    val collectedFees = uiState.feeRecords.sumOf { it.paidAmount }
    val pendingFees = uiState.feeRecords.sumOf { ((it.totalFee - it.discount).coerceAtLeast(0.0) - it.paidAmount).coerceAtLeast(0.0) }

    val courseEnrollmentChart = uiState.courses.take(5).map { crs ->
        crs.code to students.count { it.courseId == crs.id }.toFloat()
    }
    val feeChart = uiState.feeRecords.take(4).mapIndexed { i, f ->
        "S${i + 1}" to (f.paidAmount / 1000.0).toFloat()
    }

    var selectedSlot by remember { mutableStateOf<TimetableSlotEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 960.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Institute Command Center",
                subtitle = "${uiState.settings.instituteName} • Session ${uiState.settings.academicSession}"
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Total Students",
                    value = "${students.size}",
                    subtitle = "$activeStudents Active",
                    icon = Icons.Rounded.Groups,
                    accentColor = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.USERS) }
                )
                KpiMetricCard(
                    title = "Faculty & Courses",
                    value = "${teachers.size} / ${uiState.courses.size}",
                    subtitle = "${uiState.batches.size} Batches",
                    icon = Icons.Rounded.School,
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.COURSES_BATCHES) }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Today's Attendance",
                    value = "$attendancePct%",
                    subtitle = "${todayAttendance.size} marked today",
                    icon = Icons.Rounded.EventAvailable,
                    accentColor = SuccessGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.ATTENDANCE_TIMETABLE) }
                )
                KpiMetricCard(
                    title = "Exams & Homework",
                    value = "$upcomingExams / $pendingAssignments",
                    subtitle = "Exams / Pending Review",
                    icon = Icons.Rounded.Quiz,
                    accentColor = WarningOrange,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.EXAMS) }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Fees Collected",
                    value = "₹${(collectedFees / 1000).toInt()}k",
                    subtitle = "Verified receipts",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accentColor = SuccessGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.FEES) }
                )
                KpiMetricCard(
                    title = "Pending Fees",
                    value = "₹${(pendingFees / 1000).toInt()}k",
                    subtitle = "${uiState.admissions.count { it.status == "PENDING" }} New Admissions",
                    icon = Icons.Rounded.HowToReg,
                    accentColor = MutedGold,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.ADMISSIONS) }
                )
            }
        }

        item {
            SectionHeader("Quick Coaching Tools")
        }
        item {
            val row1 = listOf(
                Triple("Add User", Icons.Rounded.PersonAdd, AppModule.USERS),
                Triple("New Exam", Icons.Rounded.Quiz, AppModule.EXAMS),
                Triple("Upload Note", Icons.Rounded.MenuBook, AppModule.STUDY_MATERIALS),
                Triple("Timetable", Icons.Rounded.Schedule, AppModule.ATTENDANCE_TIMETABLE)
            )
            val row2 = listOf(
                Triple("Notice", Icons.Rounded.Campaign, AppModule.NOTICES),
                Triple("Fees", Icons.Rounded.AccountBalanceWallet, AppModule.FEES),
                Triple("Admissions", Icons.Rounded.HowToReg, AppModule.ADMISSIONS),
                Triple("Reports", Icons.Rounded.Download, AppModule.REPORTS)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row1.forEach { (label, icon, target) ->
                        QuickActionTile(
                            label = label,
                            icon = icon,
                            accentColor = RoyalBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(target) }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row2.forEach { (label, icon, target) ->
                        QuickActionTile(
                            label = label,
                            icon = icon,
                            accentColor = NavyPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(target) }
                        )
                    }
                }
            }
        }

        item {
            BarChartCard(
                title = "Course Enrollment Distribution",
                subtitle = "Live student counts across Tracks A–E",
                entries = courseEnrollmentChart,
                barColor = RoyalBlue
            )
        }

        item {
            BarChartCard(
                title = "Fee Collection Overview (₹ in Thousands)",
                subtitle = "Collected amounts per active student fee record",
                entries = feeChart,
                barColor = SuccessGreen
            )
        }

        item {
            PrimeCard {
                SectionHeader("Today's Classes", actionLabel = "Timetable", onActionClick = { onNavigate(AppModule.ATTENDANCE_TIMETABLE) })
                Spacer(Modifier.height(8.dp))
                val todayClasses = uiState.timetable.filter { it.dayOfWeek == "Today" }
                if (todayClasses.isEmpty()) {
                    Text("No classes scheduled for today.", style = MaterialTheme.typography.bodySmall)
                } else {
                    todayClasses.forEach { slot ->
                        Surface(
                            onClick = { selectedSlot = slot },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(slot.subject, style = MaterialTheme.typography.titleSmall)
                                    Text("${slot.startTime}–${slot.endTime} • ${slot.teacherName} • ${slot.room}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(
                                    text = if (slot.isCancelled) "Cancelled" else if (slot.isLiveClass) "Live" else "Offline",
                                    tone = if (slot.isCancelled) BadgeTone.ERROR else BadgeTone.SUCCESS
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            PrimeCard {
                SectionHeader("Recent Student Registrations", actionLabel = "Directory", onActionClick = { onNavigate(AppModule.USERS) })
                Spacer(Modifier.height(8.dp))
                students.take(4).forEach { stu ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AvatarBadge(stu.fullName)
                            Column {
                                Text(stu.fullName, style = MaterialTheme.typography.titleSmall)
                                Text("${stu.code} • ${stu.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        StatusBadge(text = if (stu.isActive) "Active" else "Inactive", tone = if (stu.isActive) BadgeTone.SUCCESS else BadgeTone.NEUTRAL)
                    }
                }
            }
        }
    }

    if (selectedSlot != null) {
        ClassDetailSheet(
            slot = selectedSlot!!,
            onOpenTimetable = { selectedSlot = null; onNavigate(AppModule.ATTENDANCE_TIMETABLE) },
            onDismiss = { selectedSlot = null }
        )
    }
}

@Composable
fun TeacherDashboardScreen(
    uiState: PrimeUiState,
    onNavigate: (AppModule) -> Unit
) {
    val teacher = uiState.currentUser ?: return
    val assignedBatchIds = teacher.batchIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
    val assignedBatches = uiState.batches.filter { it.teacherId == teacher.id || it.id in assignedBatchIds }
    val todaySlots = uiState.timetable.filter { it.teacherId == teacher.id || it.batchId in assignedBatchIds }
    val pendingEvaluations = uiState.submissions.count { it.status == SubmissionStatus.SUBMITTED.name } +
        uiState.attempts.count { it.status == "SUBMITTED" }
    var selectedSlot by remember { mutableStateOf<TimetableSlotEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 960.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Faculty Workspace",
                subtitle = "${teacher.fullName} • ${teacher.qualificationOrBio.ifBlank { "Senior Faculty" }}"
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Assigned Batches",
                    value = "${assignedBatches.size}",
                    subtitle = "${todaySlots.size} Scheduled Slots",
                    icon = Icons.Rounded.Class,
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.ATTENDANCE_TIMETABLE) }
                )
                KpiMetricCard(
                    title = "Pending Reviews",
                    value = "$pendingEvaluations",
                    subtitle = "Exams & Homework",
                    icon = Icons.AutoMirrored.Rounded.Assignment,
                    accentColor = WarningOrange,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.ASSIGNMENTS) }
                )
            }
        }
        item {
            SectionHeader("Quick Classroom Actions")
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickActionTile("Attendance", Icons.Rounded.EventAvailable, SuccessGreen, Modifier.weight(1f)) { onNavigate(AppModule.ATTENDANCE_TIMETABLE) }
                QuickActionTile("Exams", Icons.Rounded.Quiz, RoyalBlue, Modifier.weight(1f)) { onNavigate(AppModule.EXAMS) }
                QuickActionTile("Notes", Icons.Rounded.MenuBook, NavyPrimary, Modifier.weight(1f)) { onNavigate(AppModule.STUDY_MATERIALS) }
                QuickActionTile("Homework", Icons.AutoMirrored.Rounded.Assignment, WarningOrange, Modifier.weight(1f)) { onNavigate(AppModule.ASSIGNMENTS) }
            }
        }
        item {
            PrimeCard {
                SectionHeader("Your Assigned Batches", actionLabel = "Take Roll", onActionClick = { onNavigate(AppModule.ATTENDANCE_TIMETABLE) })
                Spacer(Modifier.height(8.dp))
                assignedBatches.forEach { batch ->
                    val batchStuCount = uiState.users.count { it.role == UserRole.STUDENT.name && it.batchIdsCsv.contains(batch.id) }
                    Surface(
                        onClick = { onNavigate(AppModule.ATTENDANCE_TIMETABLE) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(batch.name, style = MaterialTheme.typography.titleSmall)
                                Text("${batch.timing} • ${batch.room}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusBadge(text = "$batchStuCount / ${batch.capacity}", tone = BadgeTone.PRIMARY)
                        }
                    }
                }
            }
        }
        if (todaySlots.isNotEmpty()) {
            item {
                PrimeCard {
                    SectionHeader("Upcoming Sessions", actionLabel = "Live Hub", onActionClick = { onNavigate(AppModule.LIVE_CLASSES) })
                    Spacer(Modifier.height(8.dp))
                    todaySlots.take(4).forEach { slot ->
                        Surface(
                            onClick = { selectedSlot = slot },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(slot.subject, style = MaterialTheme.typography.titleSmall)
                                    Text("${slot.dayOfWeek} • ${slot.startTime}–${slot.endTime} • ${slot.room}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(text = if (slot.isLiveClass) "Live" else "Room", tone = if (slot.isLiveClass) BadgeTone.GOLD else BadgeTone.PRIMARY)
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedSlot != null) {
        ClassDetailSheet(
            slot = selectedSlot!!,
            onOpenTimetable = { selectedSlot = null; onNavigate(AppModule.ATTENDANCE_TIMETABLE) },
            onDismiss = { selectedSlot = null }
        )
    }
}

@Composable
fun StudentDashboardScreen(
    uiState: PrimeUiState,
    onNavigate: (AppModule) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val student = uiState.currentUser ?: return
    val myCourse = uiState.courses.firstOrNull { it.id == student.courseId }
    val myBatchIds = student.batchIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
    val myAttendance = uiState.attendance.filter { it.studentId == student.id }
    val attPct = if (myAttendance.isNotEmpty()) {
        (myAttendance.count { it.status != AttendanceStatus.ABSENT.name } * 100f) / myAttendance.size
    } else 100f
    val myFee = uiState.feeRecords.firstOrNull { it.studentId == student.id }
    val feeBal = myFee?.let { ((it.totalFee - it.discount).coerceAtLeast(0.0) - it.paidAmount).coerceAtLeast(0.0) } ?: 0.0
    val myAttempts = uiState.attempts.filter { it.studentId == student.id }
    val upcomingExams = uiState.exams.filter { it.courseId == student.courseId || it.batchId in myBatchIds }
    val myClasses = uiState.timetable.filter { it.courseId == student.courseId || it.batchId in myBatchIds }
    val pendingAsg = uiState.assignments.filter { asg ->
        (asg.courseId == student.courseId || asg.batchId in myBatchIds) &&
            uiState.submissions.none { it.assignmentId == asg.id && it.studentId == student.id }
    }
    var selectedSlot by remember { mutableStateOf<TimetableSlotEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 960.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PrimeCard(containerColor = NavyPrimary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge(text = student.code, tone = BadgeTone.GOLD)
                        Spacer(Modifier.height(6.dp))
                        Text("Hi, ${student.fullName}", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text(myCourse?.title ?: "Enrolled Scholar", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                    }
                    DonutProgressIndicator(
                        percentage = attPct,
                        centerLabel = "${attPct.toInt()}%",
                        ringColor = MutedGold,
                        size = 74.dp
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickActionTile("Live Class", Icons.Rounded.VideoCall, RoyalBlue, Modifier.weight(1f)) { onNavigate(AppModule.LIVE_CLASSES) }
                QuickActionTile("Tests", Icons.Rounded.Quiz, SuccessGreen, Modifier.weight(1f)) { onNavigate(AppModule.EXAMS) }
                QuickActionTile("Homework", Icons.AutoMirrored.Rounded.Assignment, WarningOrange, Modifier.weight(1f)) { onNavigate(AppModule.ASSIGNMENTS) }
                QuickActionTile("My Rank", Icons.Rounded.Leaderboard, NavyPrimary, Modifier.weight(1f)) { onNavigate(AppModule.ANALYTICS_RANK) }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Online Exams",
                    value = "${upcomingExams.size}",
                    subtitle = "${myAttempts.size} Attempted",
                    icon = Icons.Rounded.Quiz,
                    accentColor = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.EXAMS) }
                )
                KpiMetricCard(
                    title = "Pending Homework",
                    value = "${pendingAsg.size}",
                    subtitle = "Assignments due",
                    icon = Icons.AutoMirrored.Rounded.Assignment,
                    accentColor = WarningOrange,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.ASSIGNMENTS) }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Study Materials",
                    value = "${uiState.materials.count { it.isPublished && (it.courseId == student.courseId || it.batchId in myBatchIds) }}",
                    subtitle = "Notes & PYQs",
                    icon = Icons.Rounded.MenuBook,
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.STUDY_MATERIALS) }
                )
                KpiMetricCard(
                    title = "Fee Balance",
                    value = "₹${feeBal.toInt()}",
                    subtitle = if (feeBal <= 0.0) "Cleared" else "Installment due",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accentColor = if (feeBal <= 0.0) SuccessGreen else WarningOrange,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.FEES) }
                )
            }
        }

        item {
            PrimeCard {
                SectionHeader("Today's Timetable & Live Classes", actionLabel = "View All", onActionClick = { onNavigate(AppModule.ATTENDANCE_TIMETABLE) })
                Spacer(Modifier.height(8.dp))
                if (myClasses.isEmpty()) {
                    Text("No sessions scheduled for your batch yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    myClasses.take(3).forEach { slot ->
                        Surface(
                            onClick = { selectedSlot = slot },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(slot.subject, style = MaterialTheme.typography.titleSmall)
                                    Text("${slot.startTime}–${slot.endTime} • ${slot.teacherName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusBadge(text = if (slot.isLiveClass) "Join Live" else slot.room, tone = if (slot.isLiveClass) BadgeTone.GOLD else BadgeTone.PRIMARY)
                            }
                        }
                    }
                }
            }
        }

        item {
            PrimeCard(onClick = { onNavigate(AppModule.NOTICES) }) {
                SectionHeader("Latest Institute Notices", actionLabel = "All Notices", onActionClick = { onNavigate(AppModule.NOTICES) })
                Spacer(Modifier.height(8.dp))
                uiState.notices.take(3).forEach { notice ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(notice.title, style = MaterialTheme.typography.titleSmall)
                        Text(notice.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (selectedSlot != null) {
        ClassDetailSheet(
            slot = selectedSlot!!,
            onOpenTimetable = { selectedSlot = null; onNavigate(AppModule.LIVE_CLASSES) },
            onShowMessage = onShowMessage,
            onDismiss = { selectedSlot = null }
        )
    }
}

@Composable
fun ParentDashboardScreen(
    uiState: PrimeUiState,
    onNavigate: (AppModule) -> Unit
) {
    val child = uiState.linkedStudent
    if (child == null) {
        PrimeCard(modifier = Modifier.padding(16.dp)) {
            Text("No linked student profile found. Please contact Prime Institute Admin.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    val course = uiState.courses.firstOrNull { it.id == child.courseId }
    val att = uiState.attendance.filter { it.studentId == child.id }
    val attPct = if (att.isNotEmpty()) (att.count { it.status != AttendanceStatus.ABSENT.name } * 100) / att.size else 100
    val fee = uiState.feeRecords.firstOrNull { it.studentId == child.id }
    val feeBal = fee?.let { ((it.totalFee - it.discount).coerceAtLeast(0.0) - it.paidAmount).coerceAtLeast(0.0) } ?: 0.0
    val childAttempts = uiState.attempts.filter { it.studentId == child.id }
    val childSubs = uiState.submissions.filter { it.studentId == child.id }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 960.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PrimeCard(containerColor = NavyPrimary) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AvatarBadge(child.fullName, bgColor = MutedGold, size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        StatusBadge(text = "LINKED STUDENT • ${child.code}", tone = BadgeTone.GOLD)
                        Spacer(Modifier.height(4.dp))
                        Text(child.fullName, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text("${course?.title ?: "Enrolled"} • ${child.email}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.82f))
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickActionTile("Attendance", Icons.Rounded.EventAvailable, SuccessGreen, Modifier.weight(1f)) { onNavigate(AppModule.ATTENDANCE_TIMETABLE) }
                QuickActionTile("Scorecards", Icons.Rounded.Quiz, RoyalBlue, Modifier.weight(1f)) { onNavigate(AppModule.EXAMS) }
                QuickActionTile("Pay Fees", Icons.Rounded.AccountBalanceWallet, WarningOrange, Modifier.weight(1f)) { onNavigate(AppModule.FEES) }
                QuickActionTile("Progress", Icons.Rounded.Analytics, NavyPrimary, Modifier.weight(1f)) { onNavigate(AppModule.ANALYTICS_RANK) }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Child Attendance",
                    value = "$attPct%",
                    subtitle = "${att.count { it.status == AttendanceStatus.ABSENT.name }} Absent days",
                    icon = Icons.Rounded.EventAvailable,
                    accentColor = SuccessGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.ATTENDANCE_TIMETABLE) }
                )
                KpiMetricCard(
                    title = "Fee Balance",
                    value = "₹${feeBal.toInt()}",
                    subtitle = fee?.status ?: "Active",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accentColor = if (feeBal <= 0.0) SuccessGreen else WarningOrange,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.FEES) }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Exam Attempts",
                    value = "${childAttempts.size}",
                    subtitle = "View scorecards",
                    icon = Icons.Rounded.Quiz,
                    accentColor = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.EXAMS) }
                )
                KpiMetricCard(
                    title = "Homework Status",
                    value = "${childSubs.size} Submitted",
                    subtitle = "${childSubs.count { it.status == SubmissionStatus.REVIEWED.name }} Reviewed",
                    icon = Icons.AutoMirrored.Rounded.Assignment,
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppModule.ASSIGNMENTS) }
                )
            }
        }

        item {
            PrimeCard {
                Text("Institute Contact & Support", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text("${uiState.settings.instituteName} • ${uiState.settings.contactPhone}", style = MaterialTheme.typography.bodyMedium)
                Text(uiState.settings.contactEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { onNavigate(AppModule.NOTICES) }) {
                    Text("View Notices & Alerts")
                }
            }
        }
    }
}

@Composable
private fun ClassDetailSheet(
    slot: TimetableSlotEntity,
    onOpenTimetable: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    PrimeBottomSheet(
        title = slot.subject,
        subtitle = "${slot.dayOfWeek} (${slot.dateLabel}) • ${slot.startTime} – ${slot.endTime}",
        onDismiss = onDismiss
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge(
                text = if (slot.isCancelled) "Cancelled" else if (slot.isLiveClass) "Live Online" else "In-Class",
                tone = if (slot.isCancelled) BadgeTone.ERROR else BadgeTone.GOLD
            )
            StatusBadge(text = slot.room, tone = BadgeTone.PRIMARY)
        }
        Text("Faculty: ${slot.teacherName}", style = MaterialTheme.typography.bodyMedium)
        if (slot.meetingLink.isNotBlank() && !slot.isCancelled) {
            Button(
                onClick = {
                    val launched = runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slot.meetingLink)))
                    }.isSuccess
                    if (!launched) {
                        onShowMessage("No meeting/browser app available to open ${slot.meetingLink}")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.VideoCall, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Join Live Class")
            }
        }
        if (slot.recordedVideoUrl.isNotBlank()) {
            OutlinedButton(
                onClick = {
                    val launched = runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slot.recordedVideoUrl)))
                    }.isSuccess
                    if (!launched) {
                        onShowMessage("No video player/browser available for ${slot.recordedVideoUrl}")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Watch Recorded Lecture")
            }
        }
        OutlinedButton(onClick = onOpenTimetable, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Open Full Schedule & Attendance")
        }
    }
}

@Composable
fun ProfileScreen(
    user: UserEntity,
    onUpdateProfile: (fullName: String, phone: String, bio: String) -> Unit,
    onLogout: () -> Unit
) {
    var name by remember(user.id) { mutableStateOf(user.fullName) }
    var phone by remember(user.id) { mutableStateOf(user.phone) }
    var bio by remember(user.id) { mutableStateOf(user.qualificationOrBio) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PrimeCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AvatarBadge(user.fullName, size = 54.dp)
                    Column {
                        Text(user.fullName, style = MaterialTheme.typography.titleLarge)
                        Text("${user.role} • ${user.code}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                    }
                }
            }
        }
        item {
            PrimeCard {
                Text("Edit Profile Information", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile Number") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Academic Bio / Qualification") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Button(onClick = { onUpdateProfile(name, phone, bio) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("Save Profile Changes")
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCrimson),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out Safely")
            }
        }
    }
}

private data class ModuleMenuItem(
    val module: AppModule,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun ModuleDirectoryScreen(
    role: UserRole,
    onSelectModule: (AppModule) -> Unit
) {
    val sections: List<Pair<String, List<ModuleMenuItem>>> = when (role) {
        UserRole.ADMIN -> listOf(
            "Academics & Classroom" to listOf(
                ModuleMenuItem(AppModule.ATTENDANCE_TIMETABLE, "Attendance Register & Class Timetable", Icons.Rounded.EventAvailable, SuccessGreen),
                ModuleMenuItem(AppModule.STUDY_MATERIALS, "Digital Notes & Study Library", Icons.Rounded.MenuBook, RoyalBlue),
                ModuleMenuItem(AppModule.ASSIGNMENTS, "Assignments & Submission Grading", Icons.AutoMirrored.Rounded.Assignment, WarningOrange),
                ModuleMenuItem(AppModule.LIVE_CLASSES, "Live Classes & Recorded Archive", Icons.Rounded.VideoCall, NavyPrimary),
                ModuleMenuItem(AppModule.CALENDAR, "Academic Calendar & Exam Dates", Icons.Rounded.CalendarMonth, RoyalBlue)
            ),
            "Finance & Admissions" to listOf(
                ModuleMenuItem(AppModule.FEES, "Fee Plans, Receipts & Overdue Tracking", Icons.Rounded.AccountBalanceWallet, SuccessGreen),
                ModuleMenuItem(AppModule.ADMISSIONS, "Admission Applications & Approvals", Icons.Rounded.HowToReg, MutedGold),
                ModuleMenuItem(AppModule.ANALYTICS_RANK, "Performance Analytics & Leaderboard", Icons.Rounded.Leaderboard, RoyalBlue),
                ModuleMenuItem(AppModule.REPORTS, "Export CSV Reports", Icons.Rounded.Description, NavyPrimary)
            ),
            "Communication & System" to listOf(
                ModuleMenuItem(AppModule.NOTICES, "Notice Board & Push Alerts", Icons.Rounded.Campaign, WarningOrange),
                ModuleMenuItem(AppModule.SETTINGS, "Institute Settings & Audit Logs", Icons.Rounded.Settings, NavyPrimary),
                ModuleMenuItem(AppModule.PROFILE, "My Profile & Sign Out", Icons.Rounded.Person, RoyalBlue)
            )
        )
        UserRole.TEACHER -> listOf(
            "Teaching & Classroom" to listOf(
                ModuleMenuItem(AppModule.COURSES_BATCHES, "Assigned Courses & Batches", Icons.Rounded.School, NavyPrimary),
                ModuleMenuItem(AppModule.ASSIGNMENTS, "Homework & Submission Reviews", Icons.AutoMirrored.Rounded.Assignment, WarningOrange),
                ModuleMenuItem(AppModule.LIVE_CLASSES, "Live Sessions & Recordings", Icons.Rounded.VideoCall, RoyalBlue),
                ModuleMenuItem(AppModule.CALENDAR, "Academic Calendar & Exam Dates", Icons.Rounded.CalendarMonth, SuccessGreen)
            ),
            "Insights & Account" to listOf(
                ModuleMenuItem(AppModule.NOTICES, "Announcements & Alerts", Icons.Rounded.Campaign, WarningOrange),
                ModuleMenuItem(AppModule.ANALYTICS_RANK, "Batch Performance & Leaderboard", Icons.Rounded.Analytics, RoyalBlue),
                ModuleMenuItem(AppModule.PROFILE, "Faculty Profile & Sign Out", Icons.Rounded.Person, NavyPrimary)
            )
        )
        UserRole.STUDENT -> listOf(
            "Learning & Classes" to listOf(
                ModuleMenuItem(AppModule.COURSES_BATCHES, "My Courses & Batch Details", Icons.Rounded.School, NavyPrimary),
                ModuleMenuItem(AppModule.ASSIGNMENTS, "Assignments & Homework", Icons.AutoMirrored.Rounded.Assignment, WarningOrange),
                ModuleMenuItem(AppModule.LIVE_CLASSES, "Live Classes & Recorded Lectures", Icons.Rounded.VideoCall, RoyalBlue),
                ModuleMenuItem(AppModule.CALENDAR, "Exam Schedule & Academic Calendar", Icons.Rounded.CalendarMonth, SuccessGreen)
            ),
            "Progress, Fees & Account" to listOf(
                ModuleMenuItem(AppModule.ANALYTICS_RANK, "Performance Analytics & Leaderboard", Icons.Rounded.Leaderboard, RoyalBlue),
                ModuleMenuItem(AppModule.FEES, "Fee Status & Payment Receipts", Icons.Rounded.AccountBalanceWallet, SuccessGreen),
                ModuleMenuItem(AppModule.NOTICES, "Notice Board & Notifications", Icons.Rounded.Notifications, WarningOrange),
                ModuleMenuItem(AppModule.PROFILE, "My Profile & Sign Out", Icons.Rounded.Person, NavyPrimary)
            )
        )
        UserRole.PARENT -> listOf(
            "Child Monitoring" to listOf(
                ModuleMenuItem(AppModule.ASSIGNMENTS, "Child Homework & Feedback", Icons.AutoMirrored.Rounded.Assignment, WarningOrange),
                ModuleMenuItem(AppModule.ANALYTICS_RANK, "Child Performance & Ranks", Icons.Rounded.Analytics, RoyalBlue),
                ModuleMenuItem(AppModule.CALENDAR, "Exam Schedule & Calendar", Icons.Rounded.CalendarMonth, SuccessGreen)
            ),
            "Updates & Account" to listOf(
                ModuleMenuItem(AppModule.NOTICES, "Notice Board & Alerts", Icons.Rounded.Notifications, WarningOrange),
                ModuleMenuItem(AppModule.PROFILE, "Parent Profile & Sign Out", Icons.Rounded.Person, NavyPrimary)
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        sections.forEach { (sectionTitle, itemsList) ->
            item {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(itemsList, key = { it.module.name }) { item ->
                PrimeCard(onClick = { onSelectModule(item.module) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = item.color.copy(alpha = 0.12f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(22.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.module.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
