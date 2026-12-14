package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import com.example.ui.components.PrimeCard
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
    var selectedType by remember { mutableStateOf<String>("ALL") }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var readingMaterial by remember { mutableStateOf<StudyMaterialEntity?>(null) }
    var showUploadDialog by remember { mutableStateOf(false) }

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
                FloatingActionButton(onClick = { showUploadDialog = true }) {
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
                    subtitle = "Organized by Course → Class → Subject → Chapter → Topic",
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
                    PrimeCard {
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
        val mat = readingMaterial!!
        AlertDialog(
            onDismissRequest = { readingMaterial = null },
            title = { Text(mat.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(text = "${mat.subject} • ${mat.chapter} • ${mat.topic}", tone = BadgeTone.GOLD)
                    Text("Uploaded by ${mat.uploadedBy}", style = MaterialTheme.typography.labelSmall)
                    Text(mat.contentSummary, style = MaterialTheme.typography.bodyMedium)
                    Text("Document Reference: ${mat.attachmentLabel}", style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
                }
            },
            confirmButton = {
                Button(onClick = { exportDocLauncher.launch("${mat.attachmentLabel}.txt") }) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Download")
                }
            },
            dismissButton = { TextButton(onClick = { readingMaterial = null }) { Text("Close") } }
        )
    }

    if (showUploadDialog) {
        var title by remember { mutableStateOf("") }
        var courseId by remember { mutableStateOf(uiState.courses.firstOrNull()?.id ?: "crs_jee") }
        var batchId by remember { mutableStateOf(uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha") }
        var subject by remember { mutableStateOf("Physics") }
        var chapter by remember { mutableStateOf("Waves & Optics") }
        var topic by remember { mutableStateOf("Interference") }
        var summary by remember { mutableStateOf("") }
        var attachment by remember { mutableStateOf("Study_Note.pdf") }
        var matType by remember { mutableStateOf(MaterialType.PDF_NOTES) }
        var published by remember { mutableStateOf(true) }
        var typeExp by remember { mutableStateOf(false) }

        val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) attachment = uri.lastPathSegment ?: "Picked_Document.pdf"
        }

        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Upload Study Material") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") })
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
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Content Summary / Key Points") }, minLines = 3)
                    OutlinedButton(onClick = { filePicker.launch(arrayOf("application/pdf", "image/*")) }) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null)
                        Text(" Attach PDF / Image ($attachment)")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Publish Immediately")
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveMaterial(
                        StudyMaterialEntity(
                            id = "mat_${UUID.randomUUID().toString().take(6)}",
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
                            uploadedBy = uiState.currentUser?.fullName ?: "Faculty"
                        )
                    )
                    showUploadDialog = false
                }) { Text("Save Note") }
            },
            dismissButton = { TextButton(onClick = { showUploadDialog = false }) { Text("Cancel") } }
        )
    }
}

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

    var showCreateDialog by remember { mutableStateOf(false) }
    var submittingAssignment by remember { mutableStateOf<AssignmentEntity?>(null) }
    var reviewingSubmission by remember { mutableStateOf<AssignmentSubmissionEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (isStaff) {
                FloatingActionButton(onClick = { showCreateDialog = true }) {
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
                    subtitle = if (isStaff) "Create assignments and review student submissions" else "Track deadlines, upload work, and view teacher feedback"
                )
            }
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
                        Text("Submission: ${mySub.attachmentName}", style = MaterialTheme.typography.bodySmall)
                        if (mySub.status == SubmissionStatus.REVIEWED.name) {
                            Text("Marks: ${mySub.marksAwarded}/${asg.maxMarks} • Feedback: ${mySub.feedback}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    if (role == UserRole.STUDENT && mySub == null) {
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { submittingAssignment = asg }) {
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

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("Physics") }
        var chapter by remember { mutableStateOf("Current Electricity") }
        var instructions by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf("2026-12-24") }
        var maxMarks by remember { mutableStateOf("25") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Assignment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions") }, minLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = maxMarks, onValueChange = { maxMarks = it }, label = { Text("Max Marks") }, modifier = Modifier.weight(0.7f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveAssignment(
                        AssignmentEntity(
                            id = "asg_${UUID.randomUUID().toString().take(6)}",
                            title = title.ifBlank { "$subject Practice Sheet" },
                            courseId = uiState.courses.firstOrNull()?.id ?: "crs_jee",
                            batchId = uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha",
                            subject = subject,
                            chapter = chapter,
                            instructions = instructions.ifBlank { "Complete and submit before deadline." },
                            referenceDocName = "${subject}_Worksheet.pdf",
                            dueDate = dueDate,
                            maxMarks = maxMarks.toIntOrNull() ?: 25,
                            teacherId = uiState.currentUser?.id.orEmpty()
                        )
                    )
                    showCreateDialog = false
                }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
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

        AlertDialog(
            onDismissRequest = { submittingAssignment = null },
            title = { Text("Submit: ${submittingAssignment!!.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = answerText, onValueChange = { answerText = it }, label = { Text("Answer / Submission Notes") }, minLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                            Text("Attach Photo")
                        }
                        OutlinedButton(onClick = { docPicker.launch(arrayOf("application/pdf")) }) {
                            Text("Attach PDF")
                        }
                    }
                    Text("Selected file: $attachmentName", style = MaterialTheme.typography.labelSmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitAssignment(submittingAssignment!!, answerText, attachmentName)
                    submittingAssignment = null
                }) { Text("Submit Work") }
            },
            dismissButton = { TextButton(onClick = { submittingAssignment = null }) { Text("Cancel") } }
        )
    }

    if (reviewingSubmission != null) {
        val sub = reviewingSubmission!!
        var marks by remember { mutableStateOf(sub.marksAwarded.toString()) }
        var feedback by remember { mutableStateOf(sub.feedback) }
        AlertDialog(
            onDismissRequest = { reviewingSubmission = null },
            title = { Text("Evaluate ${sub.studentName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(sub.answerText, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = marks, onValueChange = { marks = it }, label = { Text("Marks Awarded") })
                    OutlinedTextField(value = feedback, onValueChange = { feedback = it }, label = { Text("Teacher Feedback") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReviewSubmission(sub, marks.toIntOrNull() ?: 0, feedback)
                    reviewingSubmission = null
                }) { Text("Save Review") }
            },
            dismissButton = { TextButton(onClick = { reviewingSubmission = null }) { Text("Cancel") } }
        )
    }
}
