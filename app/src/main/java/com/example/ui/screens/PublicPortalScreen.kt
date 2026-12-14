package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdmissionEntity
import com.example.data.model.CourseEntity
import com.example.data.model.UserRole
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BadgeTone
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PrimeBottomSheet
import com.example.ui.components.PrimeBrandMark
import com.example.ui.components.PrimeCard
import com.example.ui.components.PrimeDatePickerField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.MutedGold
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen

private data class WelcomeTab(
    val label: String,
    val icon: ImageVector
)

@Composable
fun PublicPortalScreen(
    uiState: PrimeUiState,
    onOpenLogin: () -> Unit,
    onSubmitAdmission: (
        studentName: String,
        parentName: String,
        mobile: String,
        email: String,
        dob: String,
        courseId: String,
        prevQual: String,
        address: String,
        guardianContact: String,
        notes: String,
        onResult: (Result<AdmissionEntity>) -> Unit
    ) -> Unit
) {
    val tabs = remember {
        listOf(
            WelcomeTab("Explore", Icons.Rounded.Explore),
            WelcomeTab("Programs", Icons.Rounded.School),
            WelcomeTab("Toppers", Icons.Rounded.Verified),
            WelcomeTab("Admit", Icons.Rounded.AssignmentTurnedIn)
        )
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var preselectedCourseId by remember { mutableStateOf(uiState.courses.firstOrNull()?.id ?: "crs_jee") }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimeBrandMark(compact = true)
                        Button(
                            onClick = onOpenLogin,
                            modifier = Modifier.testTag("public_login_button"),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign In")
                        }
                    }
                }
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.height(8.dp))
                        tabs.forEachIndexed { idx, tab ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(150))
                        },
                        label = "welcome_tab_transition"
                    ) { tabIdx ->
                        when (tabIdx) {
                            0 -> ExploreAppHome(
                                uiState = uiState,
                                onExploreCourses = { selectedTab = 1 },
                                onApplyAdmission = { selectedTab = 3 },
                                onOpenLogin = onOpenLogin
                            )
                            1 -> ProgramsDirectorySection(
                                uiState = uiState,
                                onApplyForCourse = { crsId ->
                                    preselectedCourseId = crsId
                                    selectedTab = 3
                                }
                            )
                            2 -> ToppersAndFacultySection(uiState = uiState)
                            else -> NativeAdmissionSection(
                                uiState = uiState,
                                initialCourseId = preselectedCourseId,
                                onSubmitAdmission = onSubmitAdmission
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreAppHome(
    uiState: PrimeUiState,
    onExploreCourses: () -> Unit,
    onApplyAdmission: () -> Unit,
    onOpenLogin: () -> Unit
) {
    val activeStudents = uiState.users.count { it.role == UserRole.STUDENT.name && it.isActive }
    val teachers = uiState.users.filter { it.role == UserRole.TEACHER.name && it.isActive }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NavyPrimary,
                shadowElevation = 3.dp
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_campus),
                            contentDescription = stringResource(R.string.cd_campus_hero),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, NavyDeep.copy(alpha = 0.92f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            StatusBadge(text = "SESSION ${uiState.settings.academicSession}", tone = BadgeTone.GOLD)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Learn Today. Lead Tomorrow.",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "All-in-one coaching companion for live classes, proctored tests, chapter notes, attendance & parent tracking.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = onOpenLogin,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MutedGold, contentColor = NavyDeep)
                            ) {
                                Text("Open Batch Login", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onApplyAdmission,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hero_apply_button"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("New Admission", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimeCard(modifier = Modifier.weight(1f), onClick = onExploreCourses) {
                    Text("${uiState.courses.size}", style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                    Text("Courses", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PrimeCard(modifier = Modifier.weight(1f)) {
                    Text("${teachers.size}", style = MaterialTheme.typography.headlineMedium, color = RoyalBlue)
                    Text("Mentors", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PrimeCard(modifier = Modifier.weight(1f)) {
                    Text("$activeStudents+", style = MaterialTheme.typography.headlineMedium, color = SuccessGreen)
                    Text("Scholars", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            SectionHeader(
                title = "Faculty Mentors",
                subtitle = "Swipe to meet our subject heads"
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(teachers, key = { it.id }) { teacher ->
                    PrimeCard(modifier = Modifier.width(240.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AvatarBadge(name = teacher.fullName, bgColor = NavyPrimary, size = 44.dp)
                            Column {
                                Text(teacher.fullName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                StatusBadge(text = teacher.code, tone = BadgeTone.PRIMARY)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = teacher.qualificationOrBio.ifBlank { "Senior Subject Faculty" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            PrimeCard {
                Text("Coaching Features", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                val pillars = listOf(
                    "Proctored online tests with 7 question types & rank cards",
                    "Course → Subject → Chapter digital notes & formula sheets",
                    "Live batch attendance register, timetable & fee receipts"
                )
                pillars.forEach { item ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                        Text(item, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onExploreCourses, modifier = Modifier.fillMaxWidth()) {
                    Text("Browse All ${uiState.courses.size} Programs")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }

        if (uiState.notices.isNotEmpty()) {
            item {
                PrimeCard {
                    SectionHeader("Latest Campus Announcements")
                    Spacer(Modifier.height(8.dp))
                    uiState.notices.take(3).forEach { notice ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(notice.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                StatusBadge(text = notice.publishDate, tone = if (notice.isPinned) BadgeTone.GOLD else BadgeTone.NEUTRAL)
                            }
                            Text(notice.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            PrimeCard {
                Text("Campus Helpdesk", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Text(uiState.settings.address, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Text(uiState.settings.contactPhone, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Email, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Text(uiState.settings.contactEmail, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgramsDirectorySection(
    uiState: PrimeUiState,
    onApplyForCourse: (String) -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    var selectedCourse by remember { mutableStateOf<CourseEntity?>(null) }

    val filtered = uiState.courses.filter { crs ->
        when (filter) {
            "Boards" -> crs.title.contains("Class 11") || crs.title.contains("Class 12")
            "Competitive" -> !crs.title.contains("Class 11") && !crs.title.contains("Class 12")
            else -> true
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Academic Programs", subtitle = "Tap any course to inspect batches and syllabus")
        }
        item {
            FilterChipRow(
                items = listOf("All", "Boards", "Competitive"),
                selected = filter,
                labelProvider = { it },
                onSelect = { filter = it }
            )
        }
        items(filtered, key = { it.id }) { course ->
            PrimeCard(onClick = { selectedCourse = course }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        StatusBadge(text = "Track ${course.code}", tone = BadgeTone.GOLD)
                        Text(course.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Text("₹${course.baseFee.toInt()}", style = MaterialTheme.typography.titleSmall, color = RoyalBlue, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(course.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    course.subjectsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { subj ->
                        StatusBadge(text = subj, tone = BadgeTone.PRIMARY)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Duration: ${course.durationLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(
                        onClick = { onApplyForCourse(course.id) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Apply")
                    }
                }
            }
        }
    }

    if (selectedCourse != null) {
        val crs = selectedCourse!!
        val crsBatches = uiState.batches.filter { it.courseId == crs.id }
        PrimeBottomSheet(
            title = crs.title,
            subtitle = "Track ${crs.code} • ${crs.durationLabel} • Fee ₹${crs.baseFee.toInt()}",
            onDismiss = { selectedCourse = null }
        ) {
            Text(crs.description, style = MaterialTheme.typography.bodyMedium)
            Text("Subjects Covered", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                crs.subjectsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { subj ->
                    StatusBadge(text = subj, tone = BadgeTone.PRIMARY)
                }
            }
            if (crsBatches.isNotEmpty()) {
                Text("Available Batches", style = MaterialTheme.typography.titleSmall)
                crsBatches.forEach { b ->
                    PrimeCard {
                        Text(b.name, style = MaterialTheme.typography.titleSmall)
                        Text("${b.timing} • ${b.room}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Button(
                onClick = {
                    selectedCourse = null
                    onApplyForCourse(crs.id)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Apply for ${crs.title}")
            }
        }
    }
}

@Composable
private fun ToppersAndFacultySection(uiState: PrimeUiState) {
    val publishedExams = uiState.exams.filter { it.resultsPublished }
    val userMap = uiState.users.associateBy { it.id }
    val topAttempts = uiState.attempts
        .filter { attempt -> publishedExams.any { it.id == attempt.examId } }
        .sortedByDescending { if (it.maxScore > 0) it.totalScore / it.maxScore else 0.0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Verified Toppers & Results", subtitle = "Published outcomes from recent assessments")
        }
        if (topAttempts.isEmpty()) {
            item {
                PrimeCard {
                    Text("Published examination results will appear here once released by faculty.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(topAttempts.take(10), key = { it.id }) { attempt ->
                val studentName = userMap[attempt.studentId]?.fullName ?: "Scholar"
                val examTitle = publishedExams.firstOrNull { it.id == attempt.examId }?.title ?: "Assessment"
                val pct = if (attempt.maxScore > 0) ((attempt.totalScore / attempt.maxScore) * 100).toInt() else 0
                PrimeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = MutedGold)
                            Column {
                                Text(studentName, style = MaterialTheme.typography.titleMedium)
                                Text(examTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        StatusBadge(text = "$pct% (${attempt.totalScore}/${attempt.maxScore})", tone = BadgeTone.SUCCESS)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NativeAdmissionSection(
    uiState: PrimeUiState,
    initialCourseId: String,
    onSubmitAdmission: (String, String, String, String, String, String, String, String, String, String, (Result<AdmissionEntity>) -> Unit) -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("2009-05-15") }
    var selectedCourseId by remember(initialCourseId) { mutableStateOf(initialCourseId) }
    var prevQual by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var guardianContact by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var courseMenuExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var confirmedApp by remember { mutableStateOf<AdmissionEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (confirmedApp != null) {
            item {
                val app = confirmedApp!!
                PrimeCard(borderColor = SuccessGreen) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.AssignmentTurnedIn, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(32.dp))
                        Column {
                            Text("Application Submitted", style = MaterialTheme.typography.titleLarge, color = SuccessGreen)
                            Text("Ref No: ${app.applicationNo}", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Thank you, ${app.studentName}. Once approved by the Admin desk, your Student ID and login credentials will be activated.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { confirmedApp = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("Submit Another Application")
                    }
                }
            }
        } else {
            item {
                SectionHeader("Admission Application", subtitle = "Session ${uiState.settings.academicSession} • Fast enrollment")
            }
            item {
                PrimeCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = studentName, onValueChange = { studentName = it },
                            label = { Text("Student Full Name *") }, modifier = Modifier.fillMaxWidth().testTag("adm_student_name")
                        )
                        OutlinedTextField(
                            value = parentName, onValueChange = { parentName = it },
                            label = { Text("Parent / Guardian Name *") }, modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = mobile, onValueChange = { mobile = it },
                                label = { Text("Student Mobile *") }, modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = guardianContact, onValueChange = { guardianContact = it },
                                label = { Text("Parent Mobile") }, modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = email, onValueChange = { email = it },
                            label = { Text("Email Address *") }, modifier = Modifier.fillMaxWidth()
                        )
                        PrimeDatePickerField(
                            label = "Date of Birth",
                            value = dob,
                            onDateSelected = { dob = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        val selectedCourse = uiState.courses.firstOrNull { it.id == selectedCourseId }
                        ExposedDropdownMenuBox(
                            expanded = courseMenuExpanded,
                            onExpandedChange = { courseMenuExpanded = !courseMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedCourse?.title ?: "Select Course",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Target Course") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseMenuExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = courseMenuExpanded,
                                onDismissRequest = { courseMenuExpanded = false }
                            ) {
                                uiState.courses.forEach { crs ->
                                    DropdownMenuItem(
                                        text = { Text("${crs.code}. ${crs.title}") },
                                        onClick = {
                                            selectedCourseId = crs.id
                                            courseMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = prevQual, onValueChange = { prevQual = it },
                            label = { Text("Previous Class & Score (%)") }, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address, onValueChange = { address = it },
                            label = { Text("City / Residential Address") }, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = notes, onValueChange = { notes = it },
                            label = { Text("Batch Preference / Notes") }, modifier = Modifier.fillMaxWidth()
                        )
                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                errorMsg = null
                                onSubmitAdmission(
                                    studentName, parentName, mobile, email, dob,
                                    selectedCourseId, prevQual, address, guardianContact, notes
                                ) { res ->
                                    res.onSuccess { confirmedApp = it }
                                        .onFailure { errorMsg = it.message }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("adm_submit_button")
                        ) {
                            Text("Submit Application")
                        }
                    }
                }
            }
        }
    }
}
