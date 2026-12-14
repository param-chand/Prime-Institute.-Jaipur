package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdmissionEntity
import com.example.data.model.UserRole
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BadgeTone
import com.example.ui.components.PrimeBrandMark
import com.example.ui.components.PrimeCard
import com.example.ui.components.StatusBadge
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.MutedGold
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen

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
    val tabs = listOf("Home", "Courses", "Faculty", "Results", "Admission", "Contact")
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimeBrandMark(compact = true)
                        Button(
                            onClick = onOpenLogin,
                            modifier = Modifier.testTag("public_login_button"),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Portal Login")
                        }
                    }
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        edgePadding = 16.dp,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                text = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (selectedTab) {
                0 -> PublicHomeSection(
                    uiState = uiState,
                    onExploreCourses = { selectedTab = 1 },
                    onApplyAdmission = { selectedTab = 4 },
                    onOpenLogin = onOpenLogin
                )
                1 -> PublicCoursesSection(uiState = uiState, onApply = { selectedTab = 4 })
                2 -> PublicFacultySection(uiState = uiState)
                3 -> PublicResultsSection(uiState = uiState)
                4 -> PublicAdmissionSection(uiState = uiState, onSubmitAdmission = onSubmitAdmission)
                else -> PublicContactSection(uiState = uiState, onOpenLogin = onOpenLogin)
            }
        }
    }
}

@Composable
private fun PublicHomeSection(
    uiState: PrimeUiState,
    onExploreCourses: () -> Unit,
    onApplyAdmission: () -> Unit,
    onOpenLogin: () -> Unit
) {
    val activeStudents = uiState.users.count { it.role == UserRole.STUDENT.name && it.isActive }
    val teachersCount = uiState.users.count { it.role == UserRole.TEACHER.name }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = NavyPrimary
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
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
                                        colors = listOf(Color.Transparent, NavyDeep.copy(alpha = 0.9f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            StatusBadge(text = "ACADEMIC SESSION ${uiState.settings.academicSession}", tone = BadgeTone.GOLD)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Learn Today. Lead Tomorrow.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "PRIME INSTITUTE delivers structured coaching across Class 11–12 Science & Commerce, IIT-JEE, NEET, CA Foundation, and CUET with live analytics, proctored online exams, and faculty mentorship.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onApplyAdmission,
                                modifier = Modifier.testTag("hero_apply_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MutedGold, contentColor = NavyDeep)
                            ) {
                                Text("Apply Now", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            OutlinedButton(
                                onClick = onOpenLogin,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Student / Staff Login")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimeCard(modifier = Modifier.weight(1f)) {
                    Text("${uiState.courses.size}", style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                    Text("Specialized Programs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PrimeCard(modifier = Modifier.weight(1f)) {
                    Text("$teachersCount", style = MaterialTheme.typography.headlineMedium, color = RoyalBlue)
                    Text("Expert Faculty", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PrimeCard(modifier = Modifier.weight(1f)) {
                    Text("$activeStudents+", style = MaterialTheme.typography.headlineMedium, color = SuccessGreen)
                    Text("Active Scholars", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            PrimeCard {
                Text("Why Choose Prime Institute", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                val pillars = listOf(
                    "Full-spectrum online examination engine with 7 question types & rank analytics",
                    "Curated PDF & handwritten chapter notes organized by Course → Subject → Topic",
                    "Transparent parent portal with live attendance, test trends, and fee receipts",
                    "Small mentor-led batches across Science, Commerce, JEE, NEET, CA & CUET"
                )
                pillars.forEach { item ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                        Text(item, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onExploreCourses, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Explore All 8 Courses & Syllabi")
                }
            }
        }

        if (uiState.notices.isNotEmpty()) {
            item {
                PrimeCard {
                    Text("Public Notice Board", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    uiState.notices.take(3).forEach { notice ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notice.title, style = MaterialTheme.typography.titleSmall)
                                Text(notice.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusBadge(text = notice.publishDate, tone = if (notice.isPinned) BadgeTone.GOLD else BadgeTone.NEUTRAL)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicCoursesSection(uiState: PrimeUiState, onApply: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Academic Programs (${uiState.courses.size})", style = MaterialTheme.typography.headlineMedium)
            Text("Comprehensive board and competitive coaching tracks.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(uiState.courses, key = { it.id }) { course ->
            PrimeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(text = "Track ${course.code}", tone = BadgeTone.GOLD)
                        Text(course.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Text("₹${course.baseFee.toInt()}", style = MaterialTheme.typography.titleSmall, color = RoyalBlue)
                }
                Spacer(Modifier.height(6.dp))
                Text(course.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text("Subjects: ${course.subjectsCsv.replace(",", " • ")}", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Duration: ${course.durationLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = onApply, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                        Text("Apply")
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicFacultySection(uiState: PrimeUiState) {
    val faculty = uiState.users.filter { it.role == UserRole.TEACHER.name && it.isActive }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Distinguished Faculty", style = MaterialTheme.typography.headlineMedium)
            Text("Dedicated academic mentors registered in Prime Institute.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(faculty, key = { it.id }) { teacher ->
            PrimeCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AvatarBadge(name = teacher.fullName, bgColor = NavyPrimary, size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(teacher.fullName, style = MaterialTheme.typography.titleMedium)
                        Text(teacher.qualificationOrBio.ifBlank { "Senior Subject Faculty" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        StatusBadge(text = "Faculty ID: ${teacher.code}", tone = BadgeTone.PRIMARY)
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicResultsSection(uiState: PrimeUiState) {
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
            Text("Verified Results & Achievements", style = MaterialTheme.typography.headlineMedium)
            Text("Published examination outcomes recorded directly in the institute database.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (topAttempts.isEmpty()) {
            item {
                PrimeCard {
                    Text("Published examination results will appear here once evaluated and released by faculty.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(topAttempts.take(8), key = { it.id }) { attempt ->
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
private fun PublicAdmissionSection(
    uiState: PrimeUiState,
    onSubmitAdmission: (String, String, String, String, String, String, String, String, String, String, (Result<AdmissionEntity>) -> Unit) -> Unit
) {
    var studentName by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("2009-05-15") }
    var selectedCourseId by remember { mutableStateOf(uiState.courses.firstOrNull()?.id ?: "crs_jee") }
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
                            Text("Admission Application Submitted", style = MaterialTheme.typography.titleLarge, color = SuccessGreen)
                            Text("Application No: ${app.applicationNo}", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Thank you, ${app.studentName}. Your application has been saved for Admin review. Once approved, your Student ID and portal credentials will be activated.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { confirmedApp = null }) {
                        Text("Submit Another Application")
                    }
                }
            }
        } else {
            item {
                Text("Online Admission Application", style = MaterialTheme.typography.headlineMedium)
                Text("Session ${uiState.settings.academicSession} • Instant registration tracking.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            label = { Text("Father's / Mother's Name *") }, modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = mobile, onValueChange = { mobile = it },
                                label = { Text("Mobile *") }, modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = guardianContact, onValueChange = { guardianContact = it },
                                label = { Text("Guardian Mobile") }, modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = email, onValueChange = { email = it },
                            label = { Text("Email Address *") }, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = dob, onValueChange = { dob = it },
                            label = { Text("Date of Birth (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth()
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
                            label = { Text("Previous Academic Qualification & Score") }, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address, onValueChange = { address = it },
                            label = { Text("Residential Address") }, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = notes, onValueChange = { notes = it },
                            label = { Text("Additional Notes / Batch Preference") }, modifier = Modifier.fillMaxWidth()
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
                            modifier = Modifier.fillMaxWidth().testTag("adm_submit_button")
                        ) {
                            Text("Submit Admission Application")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicContactSection(uiState: PrimeUiState, onOpenLogin: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Contact Prime Institute", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            PrimeCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = RoyalBlue)
                        Text(uiState.settings.address, style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = RoyalBlue)
                        Text(uiState.settings.contactPhone, style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Email, contentDescription = null, tint = RoyalBlue)
                        Text(uiState.settings.contactEmail, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(onClick = onOpenLogin, modifier = Modifier.fillMaxWidth()) {
                        Text("Sign In to Portal")
                    }
                }
            }
        }
    }
}
