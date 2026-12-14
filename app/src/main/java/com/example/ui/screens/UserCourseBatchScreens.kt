package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import com.example.data.model.BatchEntity
import com.example.data.model.CourseEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BadgeTone
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PrimeBottomSheet
import com.example.ui.components.PrimeCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.PrimeUiState
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserManagementScreen(
    uiState: PrimeUiState,
    onSaveUser: (String?, String, String, String, UserRole, String, String, String, String, String) -> Unit,
    onToggleActive: (UserEntity) -> Unit,
    onImportCsv: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedRoleFilter by remember { mutableStateOf(UserRole.STUDENT) }
    var search by remember { mutableStateOf("") }
    var showUserSheet by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }
    var showCsvSheet by remember { mutableStateOf(false) }
    var csvText by remember {
        mutableStateOf("Name,Email,Phone,CourseId,BatchId,Guardian\nRiya Kapoor,riya.k@student.prime.in,9810011223,crs_jee,bat_jee_alpha,Anil Kapoor")
    }

    val csvPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!content.isNullOrBlank()) {
                csvText = content
                showCsvSheet = true
            }
        }
    }

    val batchNameMap = uiState.batches.associate { it.id to it.name }
    val filteredUsers = uiState.users.filter {
        it.role == selectedRoleFilter.name &&
            (search.isBlank() || it.fullName.contains(search, true) || it.email.contains(search, true) || it.code.contains(search, true))
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editingUser = null; showUserSheet = true }) {
                Icon(Icons.Rounded.Add, contentDescription = "Add user")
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
                    title = "User & Role Directory",
                    subtitle = "Manage Students, Teachers, Parents, and Admin accounts",
                    actionLabel = "CSV Import",
                    onActionClick = { showCsvSheet = true }
                )
            }
            item {
                FilterChipRow(
                    items = listOf(UserRole.STUDENT, UserRole.TEACHER, UserRole.PARENT, UserRole.ADMIN),
                    selected = selectedRoleFilter,
                    labelProvider = { it.label },
                    onSelect = { selectedRoleFilter = it }
                )
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Search by name, email, or code...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (filteredUsers.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No Users Found",
                        message = "Try a different search filter or tap + to add a new account."
                    )
                }
            } else {
                items(filteredUsers, key = { it.id }) { user ->
                    val courseTitle = uiState.courses.firstOrNull { it.id == user.courseId }?.title
                    val batchLabels = user.batchIdsCsv.split(",")
                        .filter { it.isNotBlank() }
                        .joinToString(", ") { batchNameMap[it] ?: it }
                    PrimeCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AvatarBadge(user.fullName)
                                Column {
                                    Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                                    Text("${user.code} • ${user.email} • ${user.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (!courseTitle.isNullOrBlank()) {
                                        Text("$courseTitle • ${batchLabels.ifBlank { "No batch assigned" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { editingUser = user; showUserSheet = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit user")
                                    }
                                    Switch(
                                        checked = user.isActive,
                                        onCheckedChange = { onToggleActive(user) }
                                    )
                                }
                                StatusBadge(text = if (user.isActive) "Active" else "Inactive", tone = if (user.isActive) BadgeTone.SUCCESS else BadgeTone.ERROR)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUserSheet) {
        var name by remember { mutableStateOf(editingUser?.fullName.orEmpty()) }
        var email by remember { mutableStateOf(editingUser?.email.orEmpty()) }
        var phone by remember { mutableStateOf(editingUser?.phone.orEmpty()) }
        var role by remember { mutableStateOf(editingUser?.role?.let { r -> UserRole.entries.firstOrNull { it.name == r } } ?: selectedRoleFilter) }
        var courseId by remember { mutableStateOf(editingUser?.courseId?.ifBlank { uiState.courses.firstOrNull()?.id.orEmpty() } ?: uiState.courses.firstOrNull()?.id.orEmpty()) }
        var selectedBatchIds by remember {
            mutableStateOf(
                editingUser?.batchIdsCsv?.split(",")?.filter { it.isNotBlank() }?.toSet()
                    ?: setOfNotNull(uiState.batches.firstOrNull()?.id)
            )
        }
        val studentsList = uiState.users.filter { it.role == UserRole.STUDENT.name }
        var linkedStudent by remember {
            mutableStateOf(editingUser?.linkedStudentId?.ifBlank { studentsList.firstOrNull()?.id.orEmpty() } ?: studentsList.firstOrNull()?.id.orEmpty())
        }
        var bio by remember { mutableStateOf(editingUser?.qualificationOrBio.orEmpty()) }
        var guardian by remember { mutableStateOf(editingUser?.guardianName.orEmpty()) }
        var crsExpanded by remember { mutableStateOf(false) }
        var stuExpanded by remember { mutableStateOf(false) }

        PrimeBottomSheet(
            title = if (editingUser == null) "Add ${role.label}" else "Edit ${editingUser!!.fullName}",
            subtitle = "Default password for new accounts: Prime@2026",
            onDismiss = { showUserSheet = false }
        ) {
            if (editingUser == null) {
                FilterChipRow(
                    items = UserRole.entries,
                    selected = role,
                    labelProvider = { it.label },
                    onSelect = { role = it }
                )
            }
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile Number *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (role == UserRole.STUDENT || role == UserRole.TEACHER) {
                ExposedDropdownMenuBox(expanded = crsExpanded, onExpandedChange = { crsExpanded = !crsExpanded }) {
                    OutlinedTextField(
                        value = uiState.courses.firstOrNull { it.id == courseId }?.title ?: "Select Course",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Primary Course") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(crsExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = crsExpanded, onDismissRequest = { crsExpanded = false }) {
                        uiState.courses.forEach { crs ->
                            DropdownMenuItem(text = { Text(crs.title) }, onClick = { courseId = crs.id; crsExpanded = false })
                        }
                    }
                }
                Text("Assign Batches:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    uiState.batches.forEach { batch ->
                        val isPicked = batch.id in selectedBatchIds
                        FilterChip(
                            selected = isPicked,
                            onClick = {
                                selectedBatchIds = if (isPicked) selectedBatchIds - batch.id else selectedBatchIds + batch.id
                            },
                            label = { Text(batch.name) }
                        )
                    }
                }
            }
            if (role == UserRole.PARENT) {
                ExposedDropdownMenuBox(expanded = stuExpanded, onExpandedChange = { stuExpanded = !stuExpanded }) {
                    val linkedObj = studentsList.firstOrNull { it.id == linkedStudent }
                    OutlinedTextField(
                        value = linkedObj?.let { "${it.fullName} (${it.code})" } ?: "Select Linked Student",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Linked Student") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(stuExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = stuExpanded, onDismissRequest = { stuExpanded = false }) {
                        studentsList.forEach { stu ->
                            DropdownMenuItem(
                                text = { Text("${stu.fullName} (${stu.code})") },
                                onClick = { linkedStudent = stu.id; stuExpanded = false }
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(value = guardian, onValueChange = { guardian = it }, label = { Text("Guardian Name / Qualification") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Notes / Academic Bio") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSaveUser(
                        editingUser?.id,
                        name,
                        email,
                        phone,
                        role,
                        courseId,
                        selectedBatchIds.joinToString(","),
                        linkedStudent,
                        bio,
                        guardian
                    )
                    showUserSheet = false
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (editingUser == null) "Create Account" else "Save User Changes")
            }
        }
    }

    if (showCsvSheet) {
        PrimeBottomSheet(
            title = "Bulk Import Students via CSV",
            subtitle = "Format: Name,Email,Phone,CourseId,BatchId,Guardian",
            onDismiss = { showCsvSheet = false }
        ) {
            OutlinedButton(
                onClick = { csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Pick CSV File from Device")
            }
            OutlinedTextField(
                value = csvText,
                onValueChange = { csvText = it },
                label = { Text("CSV Content") },
                minLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onImportCsv(
                        csvText,
                        uiState.courses.firstOrNull()?.id ?: "crs_jee",
                        uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha"
                    )
                    showCsvSheet = false
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Import Students")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CourseBatchScreen(
    uiState: PrimeUiState,
    canEdit: Boolean,
    onSaveCourse: (CourseEntity) -> Unit,
    onSaveBatch: (BatchEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var showCourseSheet by remember { mutableStateOf(false) }
    var editingBatch by remember { mutableStateOf<BatchEntity?>(null) }
    var showBatchSheet by remember { mutableStateOf(false) }
    var viewStudentsCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var viewStudentsBatch by remember { mutableStateOf<BatchEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingCourse = null
                            showCourseSheet = true
                        } else {
                            editingBatch = null
                            showBatchSheet = true
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = if (selectedTab == 0) "New course" else "New batch")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Courses (${uiState.courses.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Batches (${uiState.batches.size})") })
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 900.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    item {
                        SectionHeader(
                            title = "Courses & Syllabi",
                            subtitle = if (canEdit) "Manage programs, subjects, and base tuition fees" else "Enrolled and available coaching tracks"
                        )
                    }
                    items(uiState.courses, key = { it.id }) { course ->
                        val enrolledCount = uiState.users.count { it.role == UserRole.STUDENT.name && it.courseId == course.id }
                        val subjects = course.subjectsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        PrimeCard(onClick = { viewStudentsCourse = course }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                    StatusBadge(text = course.code, tone = BadgeTone.GOLD)
                                    Text(course.title, style = MaterialTheme.typography.titleMedium)
                                }
                                if (canEdit) {
                                    IconButton(onClick = { editingCourse = course; showCourseSheet = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit course")
                                    }
                                }
                            }
                            Text(course.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                subjects.forEach { subj ->
                                    StatusBadge(text = subj, tone = BadgeTone.PRIMARY)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Duration: ${course.durationLabel} • Fee: ₹${course.baseFee.toInt()}", style = MaterialTheme.typography.labelMedium)
                                StatusBadge(text = "$enrolledCount Students", tone = BadgeTone.SUCCESS)
                            }
                        }
                    }
                } else {
                    item {
                        SectionHeader(
                            title = "Batches & Timings",
                            subtitle = if (canEdit) "Assign mentors, classrooms, and batch capacities" else "Active study batches and timings"
                        )
                    }
                    items(uiState.batches, key = { it.id }) { batch ->
                        val course = uiState.courses.firstOrNull { it.id == batch.courseId }
                        val teacher = uiState.users.firstOrNull { it.id == batch.teacherId }
                        val batchStudents = uiState.users.count { it.role == UserRole.STUDENT.name && it.batchIdsCsv.contains(batch.id) }
                        PrimeCard(onClick = { viewStudentsBatch = batch }) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(batch.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${course?.title ?: ""} • ${batch.timing}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Faculty: ${teacher?.fullName ?: "TBA"} • Room: ${batch.room} • Fee: ₹${batch.feeAmount.toInt()}", style = MaterialTheme.typography.labelSmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    StatusBadge(text = "$batchStudents / ${batch.capacity}", tone = BadgeTone.SUCCESS)
                                    if (canEdit) {
                                        IconButton(onClick = { editingBatch = batch; showBatchSheet = true }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit batch")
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

    if (showCourseSheet) {
        var code by remember { mutableStateOf(editingCourse?.code ?: "I") }
        var title by remember { mutableStateOf(editingCourse?.title.orEmpty()) }
        var desc by remember { mutableStateOf(editingCourse?.description.orEmpty()) }
        var duration by remember { mutableStateOf(editingCourse?.durationLabel ?: "12 Months") }
        var fee by remember { mutableStateOf(editingCourse?.baseFee?.toInt()?.toString() ?: "45000") }
        var subjects by remember { mutableStateOf(editingCourse?.subjectsCsv?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: listOf("Physics", "Chemistry")) }
        var newSubject by remember { mutableStateOf("") }

        PrimeBottomSheet(
            title = if (editingCourse == null) "Create Course" else "Edit ${editingCourse!!.title}",
            subtitle = "Configure track code, duration, fee, and subjects",
            onDismiss = { showCourseSheet = false }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code") }, modifier = Modifier.weight(0.3f))
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Course Title *") }, modifier = Modifier.weight(0.7f))
            }
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = fee, onValueChange = { fee = it }, label = { Text("Fee (₹)") }, modifier = Modifier.weight(1f))
            }
            Text("Subjects (tap to remove):", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                subjects.forEach { subj ->
                    InputChip(selected = true, onClick = { subjects = subjects - subj }, label = { Text("$subj ×") })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newSubject, onValueChange = { newSubject = it }, label = { Text("Add Subject") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = {
                    if (newSubject.isNotBlank()) {
                        subjects = (subjects + newSubject.trim()).distinct()
                        newSubject = ""
                    }
                }) { Text("Add") }
            }
            Button(
                onClick = {
                    val c = CourseEntity(
                        id = editingCourse?.id ?: "crs_${UUID.randomUUID().toString().take(6)}",
                        code = code.trim().ifBlank { "X" },
                        title = title.trim().ifBlank { "New Course" },
                        description = desc.trim(),
                        durationLabel = duration.trim(),
                        subjectsCsv = subjects.joinToString(","),
                        baseFee = fee.toDoubleOrNull() ?: 40000.0
                    )
                    onSaveCourse(c)
                    showCourseSheet = false
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Save Course")
            }
        }
    }

    if (showBatchSheet) {
        val teachers = uiState.users.filter { it.role == UserRole.TEACHER.name && it.isActive }
        var name by remember { mutableStateOf(editingBatch?.name.orEmpty()) }
        var courseId by remember { mutableStateOf(editingBatch?.courseId ?: uiState.courses.firstOrNull()?.id.orEmpty()) }
        var timing by remember { mutableStateOf(editingBatch?.timing ?: "04:00 PM – 06:00 PM") }
        var room by remember { mutableStateOf(editingBatch?.room ?: "Hall 101") }
        var teacherId by remember { mutableStateOf(editingBatch?.teacherId ?: teachers.firstOrNull()?.id.orEmpty()) }
        var fee by remember { mutableStateOf(editingBatch?.feeAmount?.toInt()?.toString() ?: "48000") }
        var capacity by remember { mutableStateOf((editingBatch?.capacity ?: 45).toString()) }
        var crsExp by remember { mutableStateOf(false) }
        var tchExp by remember { mutableStateOf(false) }

        PrimeBottomSheet(
            title = if (editingBatch == null) "Create Batch" else "Edit ${editingBatch!!.name}",
            subtitle = "Link course, mentor faculty, timing & classroom",
            onDismiss = { showBatchSheet = false }
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Batch Name *") }, modifier = Modifier.fillMaxWidth())
            ExposedDropdownMenuBox(expanded = crsExp, onExpandedChange = { crsExp = !crsExp }) {
                OutlinedTextField(
                    value = uiState.courses.firstOrNull { it.id == courseId }?.title ?: "Select Course",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Course") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(crsExp) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = crsExp, onDismissRequest = { crsExp = false }) {
                    uiState.courses.forEach { crs ->
                        DropdownMenuItem(text = { Text(crs.title) }, onClick = { courseId = crs.id; crsExp = false })
                    }
                }
            }
            if (teachers.isNotEmpty()) {
                ExposedDropdownMenuBox(expanded = tchExp, onExpandedChange = { tchExp = !tchExp }) {
                    OutlinedTextField(
                        value = teachers.firstOrNull { it.id == teacherId }?.fullName ?: "Assign Faculty",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Lead Faculty Mentor") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(tchExp) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = tchExp, onDismissRequest = { tchExp = false }) {
                        teachers.forEach { t ->
                            DropdownMenuItem(text = { Text(t.fullName) }, onClick = { teacherId = t.id; tchExp = false })
                        }
                    }
                }
            }
            OutlinedTextField(value = timing, onValueChange = { timing = it }, label = { Text("Timing") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Classroom / Studio") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fee, onValueChange = { fee = it }, label = { Text("Batch Fee (₹)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = capacity, onValueChange = { capacity = it }, label = { Text("Capacity") }, modifier = Modifier.weight(0.7f))
            }
            Button(
                onClick = {
                    onSaveBatch(
                        BatchEntity(
                            id = editingBatch?.id ?: "bat_${UUID.randomUUID().toString().take(6)}",
                            name = name.trim().ifBlank { "Batch Alpha" },
                            courseId = courseId,
                            timing = timing.trim(),
                            room = room.trim(),
                            teacherId = teacherId,
                            feeAmount = fee.toDoubleOrNull() ?: 48000.0,
                            capacity = capacity.toIntOrNull() ?: 45
                        )
                    )
                    showBatchSheet = false
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Save Batch")
            }
        }
    }

    if (viewStudentsCourse != null) {
        val list = uiState.users.filter { it.role == UserRole.STUDENT.name && it.courseId == viewStudentsCourse!!.id }
        PrimeBottomSheet(
            title = viewStudentsCourse!!.title,
            subtitle = "${list.size} Enrolled Students",
            onDismiss = { viewStudentsCourse = null }
        ) {
            if (list.isEmpty()) {
                Text("No students enrolled in this course yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                list.forEach { s ->
                    PrimeCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AvatarBadge(s.fullName)
                            Column {
                                Text(s.fullName, style = MaterialTheme.typography.titleSmall)
                                Text("${s.code} • ${s.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (viewStudentsBatch != null) {
        val list = uiState.users.filter { it.role == UserRole.STUDENT.name && it.batchIdsCsv.contains(viewStudentsBatch!!.id) }
        PrimeBottomSheet(
            title = viewStudentsBatch!!.name,
            subtitle = "${viewStudentsBatch!!.timing} • ${list.size} Students",
            onDismiss = { viewStudentsBatch = null }
        ) {
            if (list.isEmpty()) {
                Text("No students assigned to this batch yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                list.forEach { s ->
                    PrimeCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AvatarBadge(s.fullName)
                            Column {
                                Text(s.fullName, style = MaterialTheme.typography.titleSmall)
                                Text("${s.code} • ${s.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
