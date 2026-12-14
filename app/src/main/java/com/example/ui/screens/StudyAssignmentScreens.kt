package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.AssignmentEntity
import com.example.data.model.AssignmentSubmissionEntity
import com.example.data.model.MaterialType
import com.example.data.model.StudyMaterialEntity
import com.example.data.model.SubmissionStatus
import com.example.data.model.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PrimeBottomSheet
import com.example.ui.components.PrimeCard
import com.example.ui.components.PrimeDatePickerField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.MutedGold
import com.example.ui.theme.RoyalBlue
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyMaterialScreen(
    uiState: PrimeUiState,
    onSaveMaterial: (StudyMaterialEntity) -> Unit,
    onToggleBookmark: (StudyMaterialEntity) -> Unit,
    onRecordDownload: (StudyMaterialEntity) -> Unit,
    onDeleteMaterial: (StudyMaterialEntity) -> Unit
) {
    val context = LocalContext.current
    val role = uiState.currentRole ?: UserRole.STUDENT
    val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
    val student = if (role == UserRole.PARENT) uiState.linkedStudent else uiState.currentUser
    val myBatches = student?.batchIdsCsv?.split(",")?.toSet().orEmpty()

    var search by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("ALL") }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var readingMaterial by remember { mutableStateOf<StudyMaterialEntity?>(null) }
    var editingMaterial by remember { mutableStateOf<StudyMaterialEntity?>(null) }
    var showUploadSheet by remember { mutableStateOf(false) }

    val exportDocLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        val mat = readingMaterial
        if (uri != null && mat != null) {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                it.write("${mat.title}\nSubject: ${mat.subject} | Chapter: ${mat.chapter} | Topic: ${mat.topic}\n\n${mat.contentSummary}")
            }
            onRecordDownload(mat)
        }
    }

    val visibleMaterials = uiState.materials.filter { m ->
        val roleAllowed = isStaff || (m.isPublished && (m.courseId == student?.courseId || m.batchId in myBatches))
        val matchesType = selectedType == "ALL" || m.materialType == selectedType
        val matchesBookmark = !onlyBookmarked || m.isBookmarked
        val matchesSearch = search.isBlank() ||
            m.title.contains(search, true) ||
            m.subject.contains(search, true) ||
            m.chapter.contains(search, true) ||
            m.topic.contains(search, true)
        roleAllowed && matchesType && matchesBookmark && matchesSearch
    }

    Scaffold(
        floatingActionButton = {
            if (isStaff) {
                FloatingActionButton(onClick = { editingMaterial = null; showUploadSheet = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Upload notes")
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
                    title = "Digital Notes & Study Library",
                    subtitle = "Organized by Course → Subject → Chapter → Topic",
                    actionLabel = if (onlyBookmarked) "Show All" else "Bookmarks",
                    onActionClick = { onlyBookmarked = !onlyBookmarked }
                )
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Search subject, chapter, topic, or title...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                val filterKeys = listOf("ALL") + MaterialType.entries.map { it.name }
                FilterChipRow(
                    items = filterKeys,
                    selected = selectedType,
                    labelProvider = { k -> MaterialType.entries.firstOrNull { it.name == k }?.label ?: "All Notes" },
                    onSelect = { selectedType = it }
                )
            }

            if (visibleMaterials.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No Study Materials Found",
                        message = "Adjust your search or filter, or ask faculty to publish notes for your batch."
                    )
                }
            } else {
                items(visibleMaterials, key = { it.id }) { mat ->
                    val crsTitle = uiState.courses.firstOrNull { it.id == mat.courseId }?.title ?: mat.classLabel
                    val typeLabel = MaterialType.entries.firstOrNull { it.name == mat.materialType }?.label ?: mat.materialType
                    PrimeCard(onClick = { readingMaterial = mat }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(text = "$crsTitle → ${mat.subject}", tone = BadgeTone.PRIMARY)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onToggleBookmark(mat) }) {
                                    Icon(
                                        imageVector = if (mat.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark note",
                                        tint = MutedGold
                                    )
                                }
                                if (isStaff) {
                                    IconButton(onClick = { editingMaterial = mat; showUploadSheet = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit material")
                                    }
                                    IconButton(onClick = { onDeleteMaterial(mat) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete material")
                                    }
                                }
                            }
                        }
                        Text(mat.title, style = MaterialTheme.typography.titleMedium)
                        Text("${mat.chapter} → ${mat.topic} • $typeLabel", style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                        Spacer(Modifier.height(6.dp))
                        Text(mat.contentSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${mat.attachmentLabel} • ${mat.downloadCount} downloads", style = MaterialTheme.typography.labelSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isStaff) {
                                    OutlinedButton(onClick = { onSaveMaterial(mat.copy(isPublished = !mat.isPublished)) }) {
                                        Text(if (mat.isPublished) "Unpublish" else "Publish")
                                    }
                                }
                                Button(onClick = { readingMaterial = mat }) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Read")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (readingMaterial != null) {
        val mat = uiState.materials.firstOrNull { it.id == readingMaterial!!.id } ?: readingMaterial!!
        PrimeBottomSheet(
            title = mat.title,
            subtitle = "${mat.subject} • ${mat.chapter} • ${mat.topic}",
            onDismiss = { readingMaterial = null }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(text = "By ${mat.uploadedBy}", tone = BadgeTone.GOLD)
                StatusBadge(text = "${mat.downloadCount} downloads", tone = BadgeTone.PRIMARY)
            }
            PrimeCard {
                Text(mat.contentSummary, style = MaterialTheme.typography.bodyMedium)
            }
            Text("Attachment: ${mat.attachmentLabel}", style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onToggleBookmark(mat) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(if (mat.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (mat.isBookmarked) "Bookmarked" else "Bookmark")
                }
                Button(
                    onClick = { exportDocLauncher.launch("${mat.attachmentLabel}.txt") },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Save Copy")
                }
            }
        }
    }

    if (showUploadSheet) {
        var title by remember { mutableStateOf(editingMaterial?.title.orEmpty()) }
        var courseId by remember { mutableStateOf(editingMaterial?.courseId ?: uiState.courses.firstOrNull()?.id ?: "crs_jee") }
        var batchId by remember { mutableStateOf(editingMaterial?.batchId ?: uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha") }
        var subject by remember { mutableStateOf(editingMaterial?.subject ?: "Physics") }
        var chapter by remember { mutableStateOf(editingMaterial?.chapter ?: "Waves & Optics") }
        var topic by remember { mutableStateOf(editingMaterial?.topic ?: "Interference") }
        var summary by remember { mutableStateOf(editingMaterial?.contentSummary.orEmpty()) }
        var attachment by remember { mutableStateOf(editingMaterial?.attachmentLabel ?: "Study_Note.pdf") }
        var matType by remember {
            mutableStateOf(MaterialType.entries.firstOrNull { it.name == editingMaterial?.materialType } ?: MaterialType.PDF_NOTES)
        }
        var published by remember { mutableStateOf(editingMaterial?.isPublished ?: true) }
        var typeExp by remember { mutableStateOf(false) }
        var crsExp by remember { mutableStateOf(false) }
        var batExp by remember { mutableStateOf(false) }
        val matchingBatches = uiState.batches.filter { it.courseId == courseId }.ifEmpty { uiState.batches }

        val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) attachment = uri.lastPathSegment ?: "Picked_Document.pdf"
        }

        PrimeBottomSheet(
            title = if (editingMaterial == null) "Upload Study Material" else "Edit Study Material",
            subtitle = "Assign course, batch, chapter notes & downloadable document",
            onDismiss = { showUploadSheet = false }
        ) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Note Title *") }, modifier = Modifier.fillMaxWidth())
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
                        DropdownMenuItem(
                            text = { Text(crs.title) },
                            onClick = {
                                courseId = crs.id
                                batchId = uiState.batches.firstOrNull { it.courseId == crs.id }?.id ?: batchId
                                crsExp = false
                            }
                        )
                    }
                }
            }
            ExposedDropdownMenuBox(expanded = batExp, onExpandedChange = { batExp = !batExp }) {
                OutlinedTextField(
                    value = uiState.batches.firstOrNull { it.id == batchId }?.name ?: "Select Batch",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Batch") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(batExp) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = batExp, onDismissRequest = { batExp = false }) {
                    matchingBatches.forEach { b ->
                        DropdownMenuItem(text = { Text(b.name) }, onClick = { batchId = b.id; batExp = false })
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") }, modifier = Modifier.fillMaxWidth())
            ExposedDropdownMenuBox(expanded = typeExp, onExpandedChange = { typeExp = !typeExp }) {
                OutlinedTextField(
                    value = matType.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Material Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExp) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = typeExp, onDismissRequest = { typeExp = false }) {
                    MaterialType.entries.forEach { t ->
                        DropdownMenuItem(text = { Text(t.label) }, onClick = { matType = t; typeExp = false })
                    }
                }
            }
            OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Content Summary / Key Points") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedButton(
                onClick = { filePicker.launch(arrayOf("application/pdf", "image/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Attach PDF / Image ($attachment)")
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Publish Immediately")
                Switch(checked = published, onCheckedChange = { published = it })
            }
            Button(
                onClick = {
                    onSaveMaterial(
                        StudyMaterialEntity(
                            id = editingMaterial?.id ?: "mat_${UUID.randomUUID().toString().take(6)}",
                            title = title.ifBlank { "$subject Notes" },
                            courseId = courseId,
                            classLabel = uiState.courses.firstOrNull { it.id == courseId }?.title ?: "Course",
                            subject = subject,
                            chapter = chapter,
                            topic = topic,
                            materialType = matType.name,
                            batchId = batchId,
                            contentSummary = summary.ifBlank { "Comprehensive lecture notes and solved examples." },
                            attachmentLabel = attachment,
                            isPublished = published,
                            isBookmarked = editingMaterial?.isBookmarked ?: false,
                            downloadCount = editingMaterial?.downloadCount ?: 0,
                            uploadedBy = editingMaterial?.uploadedBy ?: uiState.currentUser?.fullName ?: "Faculty"
                        )
                    )
                    showUploadSheet = false
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (editingMaterial == null) "Publish Study Material" else "Save Changes")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentScreen(
    uiState: PrimeUiState,
    onSaveAssignment: (AssignmentEntity) -> Unit,
    onSubmitAssignment: (AssignmentEntity, String, String) -> Unit,
    onReviewSubmission: (AssignmentSubmissionEntity, Int, String) -> Unit
) {
    val role = uiState.currentRole ?: UserRole.STUDENT
    val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
    val student = if (role == UserRole.PARENT) uiState.linkedStudent else uiState.currentUser
    val myBatches = student?.batchIdsCsv?.split(",")?.toSet().orEmpty()

    val visibleAssignments = if (isStaff) uiState.assignments else {
        uiState.assignments.filter { it.courseId == student?.courseId || it.batchId in myBatches }
    }

    var showCreateSheet by remember { mutableStateOf(false) }
    var submittingAssignment by remember { mutableStateOf<AssignmentEntity?>(null) }
    var reviewingSubmission by remember { mutableStateOf<AssignmentSubmissionEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (isStaff) {
                FloatingActionButton(onClick = { showCreateSheet = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create assignment")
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
                    title = "Assignments & Homework",
                    subtitle = if (isStaff) "Create homework sheets and grade student submissions" else "Track deadlines, upload work, and view teacher feedback"
                )
            }
            if (visibleAssignments.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No Assignments Posted",
                        message = "New homework sheets and practice sets for your batch will appear here."
                    )
                }
            } else {
                items(visibleAssignments, key = { it.id }) { asg ->
                    val allSubs = uiState.submissions.filter { it.assignmentId == asg.id }
                    val mySub = allSubs.firstOrNull { it.studentId == student?.id }
                    val statusLabel = mySub?.status ?: SubmissionStatus.PENDING.name
                    val tone = when (statusLabel) {
                        SubmissionStatus.REVIEWED.name -> BadgeTone.SUCCESS
                        SubmissionStatus.SUBMITTED.name -> BadgeTone.PRIMARY
                        SubmissionStatus.LATE.name -> BadgeTone.ERROR
                        else -> BadgeTone.WARNING
                    }

                    PrimeCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(text = "${asg.subject} • ${asg.chapter}", tone = BadgeTone.PRIMARY)
                            if (!isStaff) {
                                StatusBadge(text = statusLabel, tone = tone)
                            } else {
                                StatusBadge(text = "${allSubs.size} Submissions", tone = BadgeTone.GOLD)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(asg.title, style = MaterialTheme.typography.titleMedium)
                        Text(asg.instructions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Text("Due: ${asg.dueDate} • Max Marks: ${asg.maxMarks} • Ref: ${asg.referenceDocName}", style = MaterialTheme.typography.labelSmall, color = RoyalBlue)

                        if (mySub != null) {
                            Spacer(Modifier.height(8.dp))
                            Text("Submitted File: ${mySub.attachmentName}", style = MaterialTheme.typography.bodySmall)
                            if (mySub.answerText.isNotBlank()) {
                                Text("Notes: ${mySub.answerText}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (mySub.status == SubmissionStatus.REVIEWED.name) {
                                Text("Marks: ${mySub.marksAwarded}/${asg.maxMarks} • Feedback: ${mySub.feedback}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        if (role == UserRole.STUDENT && mySub == null) {
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = { submittingAssignment = asg }, modifier = Modifier.fillMaxWidth()) {
                                Text("Submit Answer / File")
                            }
                        }

                        if (isStaff && allSubs.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            allSubs.forEach { sub ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${sub.studentName} (${sub.status})", style = MaterialTheme.typography.labelMedium)
                                        Text(sub.answerText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(onClick = { reviewingSubmission = sub }) {
                                        Text(if (sub.status == SubmissionStatus.REVIEWED.name) "${sub.marksAwarded}/${asg.maxMarks}" else "Evaluate")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        var title by remember { mutableStateOf("") }
        var courseId by remember { mutableStateOf(uiState.courses.firstOrNull()?.id ?: "crs_jee") }
        var batchId by remember { mutableStateOf(uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha") }
        var subject by remember { mutableStateOf("Physics") }
        var chapter by remember { mutableStateOf("Current Electricity") }
        var instructions by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf("2026-12-24") }
        var maxMarks by remember { mutableStateOf("25") }
        var crsExp by remember { mutableStateOf(false) }
        var batExp by remember { mutableStateOf(false) }
        val matchingBatches = uiState.batches.filter { it.courseId == courseId }.ifEmpty { uiState.batches }

        PrimeBottomSheet(
            title = "Create Assignment",
            subtitle = "Assign homework to a specific course and batch",
            onDismiss = { showCreateSheet = false }
        ) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Assignment Title *") }, modifier = Modifier.fillMaxWidth())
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
                        DropdownMenuItem(
                            text = { Text(crs.title) },
                            onClick = {
                                courseId = crs.id
                                batchId = uiState.batches.firstOrNull { it.courseId == crs.id }?.id ?: batchId
                                crsExp = false
                            }
                        )
                    }
                }
            }
            ExposedDropdownMenuBox(expanded = batExp, onExpandedChange = { batExp = !batExp }) {
                OutlinedTextField(
                    value = uiState.batches.firstOrNull { it.id == batchId }?.name ?: "Select Batch",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Batch") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(batExp) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = batExp, onDismissRequest = { batExp = false }) {
                    matchingBatches.forEach { b ->
                        DropdownMenuItem(text = { Text(b.name) }, onClick = { batchId = b.id; batExp = false })
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimeDatePickerField(label = "Due Date", value = dueDate, onDateSelected = { dueDate = it }, modifier = Modifier.weight(1.1f))
                OutlinedTextField(value = maxMarks, onValueChange = { maxMarks = it }, label = { Text("Max Marks") }, modifier = Modifier.weight(0.7f))
            }
            Button(
                onClick = {
                    onSaveAssignment(
                        AssignmentEntity(
                            id = "asg_${UUID.randomUUID().toString().take(6)}",
                            title = title.ifBlank { "$subject Practice Sheet" },
                            courseId = courseId,
                            batchId = batchId,
                            subject = subject,
                            chapter = chapter,
                            instructions = instructions.ifBlank { "Complete and submit before deadline." },
                            referenceDocName = "${subject}_Worksheet.pdf",
                            dueDate = dueDate,
                            maxMarks = maxMarks.toIntOrNull() ?: 25,
                            teacherId = uiState.currentUser?.id.orEmpty()
                        )
                    )
                    showCreateSheet = false
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Publish Assignment")
            }
        }
    }

    if (submittingAssignment != null) {
        var answerText by remember { mutableStateOf("") }
        var attachmentName by remember { mutableStateOf("Homework_Solution.pdf") }
        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) attachmentName = "Image_${uri.lastPathSegment ?: "scan"}.jpg"
        }
        val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) attachmentName = uri.lastPathSegment ?: "Homework.pdf"
        }

        PrimeBottomSheet(
            title = "Submit Assignment",
            subtitle = submittingAssignment!!.title,
            onDismiss = { submittingAssignment = null }
        ) {
            OutlinedTextField(
                value = answerText,
                onValueChange = { answerText = it },
                label = { Text("Answer / Submission Notes") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Attach Photo")
                }
                OutlinedButton(
                    onClick = { docPicker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Attach PDF")
                }
            }
            Text("Selected file: $attachmentName", style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
            Button(
                onClick = {
                    onSubmitAssignment(submittingAssignment!!, answerText, attachmentName)
                    submittingAssignment = null
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Submit Work")
            }
        }
    }

    if (reviewingSubmission != null) {
        val sub = reviewingSubmission!!
        var marks by remember { mutableStateOf(sub.marksAwarded.toString()) }
        var feedback by remember { mutableStateOf(sub.feedback) }
        PrimeBottomSheet(
            title = "Evaluate Submission",
            subtitle = "${sub.studentName} • ${sub.attachmentName}",
            onDismiss = { reviewingSubmission = null }
        ) {
            PrimeCard {
                Text(sub.answerText.ifBlank { "No text notes provided." }, style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedTextField(value = marks, onValueChange = { marks = it }, label = { Text("Marks Awarded") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = feedback, onValueChange = { feedback = it }, label = { Text("Teacher Feedback") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onReviewSubmission(sub, marks.toIntOrNull() ?: 0, feedback)
                    reviewingSubmission = null
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Save Review & Marks")
            }
        }
    }
}
