package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.Assignment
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
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.ExamStatus
import com.example.data.model.SubmissionStatus
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BadgeTone
import com.example.ui.components.BarChartCard
import com.example.ui.components.DonutProgressIndicator
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PrimeCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.AppModule
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.MutedGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange

@OptIn(ExperimentalLayoutApi::class)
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
            PrimeCard {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val actions = listOf(
                        Triple("Add Student / Staff", Icons.Rounded.PersonAdd, AppModule.USERS),
                        Triple("Create Exam", Icons.Rounded.Quiz, AppModule.EXAMS),
                        Triple("Upload Notes", Icons.Rounded.MenuBook, AppModule.STUDY_MATERIALS),
                        Triple("Schedule Class", Icons.Rounded.Schedule, AppModule.ATTENDANCE_TIMETABLE),
                        Triple("Add Notice", Icons.Rounded.Campaign, AppModule.NOTICES),
                        Triple("Manage Fees", Icons.Rounded.AccountBalanceWallet, AppModule.FEES),
                        Triple("Admissions", Icons.Rounded.HowToReg, AppModule.ADMISSIONS),
                        Triple("Export Reports", Icons.Rounded.Download, AppModule.REPORTS)
                    )
                    actions.forEach { (label, icon, target) ->
                        AssistChip(
                            onClick = { onNavigate(target) },
                            label = { Text(label) },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) }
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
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
}

@OptIn(ExperimentalLayoutApi::class)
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
            PrimeCard {
                Text("Faculty Quick Actions", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { onNavigate(AppModule.ATTENDANCE_TIMETABLE) }, label = { Text("Mark Attendance") })
                    AssistChip(onClick = { onNavigate(AppModule.EXAMS) }, label = { Text("Create Exam & Evaluate") })
                    AssistChip(onClick = { onNavigate(AppModule.STUDY_MATERIALS) }, label = { Text("Upload Notes") })
                    AssistChip(onClick = { onNavigate(AppModule.ASSIGNMENTS) }, label = { Text("Grade Homework") })
                    AssistChip(onClick = { onNavigate(AppModule.NOTICES) }, label = { Text("Send Batch Alert") })
                }
            }
        }
        item {
            PrimeCard {
                Text("Your Assigned Batches", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                assignedBatches.forEach { batch ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(batch.name, style = MaterialTheme.typography.titleSmall)
                            Text("${batch.timing} • ${batch.room}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusBadge(text = "Cap ${batch.capacity}", tone = BadgeTone.PRIMARY)
                    }
                }
            }
        }
    }
}

@Composable
fun StudentDashboardScreen(
    uiState: PrimeUiState,
    onNavigate: (AppModule) -> Unit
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
                        Text("Welcome, ${student.fullName}", style = MaterialTheme.typography.headlineSmall, color = androidx.compose.ui.graphics.Color.White)
                        Text(myCourse?.title ?: "Enrolled Scholar", style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f))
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
                myClasses.take(3).forEach { slot ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(slot.subject, style = MaterialTheme.typography.titleSmall)
                            Text("${slot.startTime}–${slot.endTime} • ${slot.teacherName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusBadge(text = if (slot.isLiveClass) "Live Link" else slot.room, tone = if (slot.isLiveClass) BadgeTone.GOLD else BadgeTone.PRIMARY)
                    }
                }
            }
        }

        item {
            PrimeCard {
                SectionHeader("Latest Institute Notices", actionLabel = "Notices", onActionClick = { onNavigate(AppModule.NOTICES) })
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
                        Text(child.fullName, style = MaterialTheme.typography.headlineSmall, color = androidx.compose.ui.graphics.Color.White)
                        Text("${course?.title ?: "Enrolled"} • ${child.email}", style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.82f))
                    }
                }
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
                Button(onClick = { onUpdateProfile(name, phone, bio) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save Profile Changes")
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onLogout,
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

@Composable
fun ModuleDirectoryScreen(
    role: UserRole,
    onSelectModule: (AppModule) -> Unit
) {
    val modules: List<Triple<AppModule, String, ImageVector>> = when (role) {
        UserRole.ADMIN -> listOf(
            Triple(AppModule.FEES, "Fee Plans, Receipts & Overdue Tracking", Icons.Rounded.AccountBalanceWallet),
            Triple(AppModule.ATTENDANCE_TIMETABLE, "Attendance & Class Timetable", Icons.Rounded.EventAvailable),
            Triple(AppModule.STUDY_MATERIALS, "Digital Notes & Study Library", Icons.Rounded.MenuBook),
            Triple(AppModule.ASSIGNMENTS, "Assignments & Submissions", Icons.AutoMirrored.Rounded.Assignment),
            Triple(AppModule.CALENDAR, "Academic Calendar & Exam Dates", Icons.Rounded.CalendarMonth),
            Triple(AppModule.LIVE_CLASSES, "Live Classes & Recorded Lectures", Icons.Rounded.VideoCall),
            Triple(AppModule.NOTICES, "Notice Board & Notifications", Icons.Rounded.Campaign),
            Triple(AppModule.ANALYTICS_RANK, "Performance Analytics & Leaderboard", Icons.Rounded.Leaderboard),
            Triple(AppModule.ADMISSIONS, "Admission Applications & Approvals", Icons.Rounded.HowToReg),
            Triple(AppModule.REPORTS, "Export CSV Reports", Icons.Rounded.Description),
            Triple(AppModule.SETTINGS, "Institute Settings & Audit Logs", Icons.Rounded.Settings),
            Triple(AppModule.PROFILE, "My Profile & Sign Out", Icons.Rounded.Person)
        )
        UserRole.TEACHER -> listOf(
            Triple(AppModule.COURSES_BATCHES, "Assigned Courses & Batches", Icons.Rounded.School),
            Triple(AppModule.ASSIGNMENTS, "Homework & Submission Reviews", Icons.AutoMirrored.Rounded.Assignment),
            Triple(AppModule.CALENDAR, "Academic Calendar & Exam Dates", Icons.Rounded.CalendarMonth),
            Triple(AppModule.LIVE_CLASSES, "Live Sessions & Recordings", Icons.Rounded.VideoCall),
            Triple(AppModule.NOTICES, "Announcements & Alerts", Icons.Rounded.Campaign),
            Triple(AppModule.ANALYTICS_RANK, "Batch Performance & Leaderboard", Icons.Rounded.Analytics),
            Triple(AppModule.PROFILE, "Faculty Profile & Sign Out", Icons.Rounded.Person)
        )
        UserRole.STUDENT -> listOf(
            Triple(AppModule.COURSES_BATCHES, "My Courses & Batch Details", Icons.Rounded.School),
            Triple(AppModule.ASSIGNMENTS, "Assignments & Homework", Icons.AutoMirrored.Rounded.Assignment),
            Triple(AppModule.CALENDAR, "Exam Schedule & Academic Calendar", Icons.Rounded.CalendarMonth),
            Triple(AppModule.LIVE_CLASSES, "Live Classes & Recorded Lectures", Icons.Rounded.VideoCall),
            Triple(AppModule.FEES, "Fee Status & Payment Receipts", Icons.Rounded.AccountBalanceWallet),
            Triple(AppModule.NOTICES, "Notice Board & Notifications", Icons.Rounded.Notifications),
            Triple(AppModule.ANALYTICS_RANK, "Performance Analytics & Leaderboard", Icons.Rounded.Leaderboard),
            Triple(AppModule.PROFILE, "My Profile & Sign Out", Icons.Rounded.Person)
        )
        UserRole.PARENT -> listOf(
            Triple(AppModule.ASSIGNMENTS, "Child Homework & Feedback", Icons.AutoMirrored.Rounded.Assignment),
            Triple(AppModule.CALENDAR, "Exam Schedule & Calendar", Icons.Rounded.CalendarMonth),
            Triple(AppModule.ANALYTICS_RANK, "Child Performance & Ranks", Icons.Rounded.Analytics),
            Triple(AppModule.NOTICES, "Notice Board & Alerts", Icons.Rounded.Notifications),
            Triple(AppModule.PROFILE, "Parent Profile & Sign Out", Icons.Rounded.Person)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("All Modules", subtitle = "Complete ${role.label} Portal Workspace")
        }
        items(modules, key = { it.first.name }) { (module, desc, icon) ->
            PrimeCard(onClick = { onSelectModule(module) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(icon, contentDescription = null, tint = RoyalBlue)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(module.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
