package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttemptStatus
import com.example.data.model.DifficultyLevel
import com.example.data.model.ExamAnswerEntity
import com.example.data.model.ExamAttemptEntity
import com.example.data.model.ExamEntity
import com.example.data.model.ExamStatus
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionType
import com.example.data.model.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PrimeBottomSheet
import com.example.ui.components.PrimeCard
import com.example.ui.components.PrimeDatePickerField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.ActiveExamSession
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.MutedGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExamModuleScreen(
    uiState: PrimeUiState,
    onStartExam: (ExamEntity) -> Unit,
    onSaveExam: (ExamEntity) -> Unit,
    onTogglePublishResults: (ExamEntity) -> Unit,
    onSaveQuestion: (QuestionEntity) -> Unit,
    onImportQuestionsCsv: (String) -> Unit,
    onEvaluateSubjective: (ExamAttemptEntity, ExamAnswerEntity, Double, String) -> Unit
) {
    val role = uiState.currentRole ?: UserRole.STUDENT
    val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
    val targetStudentId = when (role) {
        UserRole.STUDENT -> uiState.currentUser?.id.orEmpty()
        UserRole.PARENT -> uiState.linkedStudent?.id.orEmpty()
        else -> ""
    }
    val targetStudent = uiState.users.firstOrNull { it.id == targetStudentId }

    val tabs = if (isStaff) listOf("Examinations", "Question Bank", "Evaluate & Results") else listOf("Available Exams", "My Results")
    var selectedTab by remember { mutableIntStateOf(0) }
    var showExamSheet by remember { mutableStateOf(false) }
    var editingExam by remember { mutableStateOf<ExamEntity?>(null) }
    var showQuestionSheet by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<QuestionEntity?>(null) }
    var showImportCsv by remember { mutableStateOf(false) }
    var detailAttempt by remember { mutableStateOf<Pair<ExamEntity, ExamAttemptEntity>?>(null) }

    val visibleExams = if (isStaff) uiState.exams else {
        val batchSet = targetStudent?.batchIdsCsv?.split(",")?.toSet().orEmpty()
        uiState.exams.filter { it.courseId == targetStudent?.courseId || it.batchId in batchSet }
    }

    Scaffold(
        floatingActionButton = {
            if (isStaff && (selectedTab == 0 || selectedTab == 1)) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingExam = null
                            showExamSheet = true
                        } else {
                            editingQuestion = null
                            showQuestionSheet = true
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = if (selectedTab == 0) "Create exam" else "Add question")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { i, title ->
                    Tab(selected = selectedTab == i, onClick = { selectedTab = i }, text = { Text(title) })
                }
            }

            when {
                selectedTab == 0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 900.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Image(
                                painter = painterResource(id = R.drawable.img_exam_banner),
                                contentDescription = stringResource(R.string.cd_exam_banner),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(132.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop
                            )
                        }
                        item {
                            SectionHeader(
                                title = if (isStaff) "Examination Control" else "Online Examinations",
                                subtitle = if (isStaff) "Create exams, assign batches, and release scorecards" else "Timed tests with auto-save & instant objective evaluation"
                            )
                        }
                        if (visibleExams.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "No Exams Scheduled",
                                    message = "Scheduled tests for your enrolled course and batch will appear here."
                                )
                            }
                        } else {
                            items(visibleExams, key = { it.id }) { exam ->
                                val myAttempt = uiState.attempts.firstOrNull { it.examId == exam.id && it.studentId == targetStudentId }
                                val qCount = exam.questionIdsCsv.split(",").count { it.isNotBlank() }
                                val crsTitle = uiState.courses.firstOrNull { it.id == exam.courseId }?.title
                                val batName = uiState.batches.firstOrNull { it.id == exam.batchId }?.name
                                PrimeCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusBadge(
                                            text = exam.status,
                                            tone = when (exam.status) {
                                                ExamStatus.LIVE.name -> BadgeTone.SUCCESS
                                                ExamStatus.UPCOMING.name -> BadgeTone.GOLD
                                                else -> BadgeTone.NEUTRAL
                                            }
                                        )
                                        StatusBadge(
                                            text = if (exam.resultsPublished) "Results Published" else "Results Withheld",
                                            tone = if (exam.resultsPublished) BadgeTone.PRIMARY else BadgeTone.WARNING
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(exam.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${exam.subject}${if (!crsTitle.isNullOrBlank()) " • $crsTitle" else ""}${if (!batName.isNullOrBlank()) " ($batName)" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text("${exam.examDate} (${exam.startTime} – ${exam.endTime})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "$qCount Questions • ${exam.durationMinutes} min • Total ${exam.totalMarks.toInt()} Marks • Pass ${exam.passingMarks.toInt()} • ${if (exam.negativeMarkingEnabled) "Negative Marking On" else "No Negative Marking"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalBlue
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (role == UserRole.STUDENT) {
                                            if (myAttempt == null || myAttempt.status == AttemptStatus.IN_PROGRESS.name) {
                                                Button(
                                                    onClick = { onStartExam(exam) },
                                                    modifier = Modifier.testTag("start_exam_${exam.id}")
                                                ) {
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(if (myAttempt == null) "Start Exam" else "Resume Exam")
                                                }
                                            } else if (exam.resultsPublished) {
                                                OutlinedButton(onClick = { detailAttempt = exam to myAttempt }) {
                                                    Text("View Scorecard (${myAttempt.totalScore}/${myAttempt.maxScore})")
                                                }
                                            } else {
                                                StatusBadge(text = "Submitted • Awaiting Result Release", tone = BadgeTone.WARNING)
                                            }
                                        } else if (role == UserRole.PARENT) {
                                            if (myAttempt != null && exam.resultsPublished) {
                                                OutlinedButton(onClick = { detailAttempt = exam to myAttempt }) {
                                                    Text("View Child Result (${myAttempt.totalScore}/${myAttempt.maxScore})")
                                                }
                                            } else {
                                                Text(
                                                    text = if (myAttempt == null) "Not yet attempted by student" else "Awaiting result publication",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        } else if (isStaff) {
                                            OutlinedButton(onClick = { onTogglePublishResults(exam) }) {
                                                Icon(if (exam.resultsPublished) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (exam.resultsPublished) "Withhold" else "Publish")
                                            }
                                            TextButton(onClick = { editingExam = exam; showExamSheet = true }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Edit")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                isStaff && selectedTab == 1 -> {
                    var qSearch by remember { mutableStateOf("") }
                    var subjectFilter by remember { mutableStateOf("ALL") }
                    val subjects = listOf("ALL") + uiState.questions.map { it.subject }.distinct().sorted()
                    val filteredQuestions = uiState.questions.filter { q ->
                        (subjectFilter == "ALL" || q.subject == subjectFilter) &&
                            (qSearch.isBlank() || q.prompt.contains(qSearch, true) || q.chapter.contains(qSearch, true))
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 900.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = "Question Bank (${uiState.questions.size})",
                                subtitle = "All 7 question types organized by subject & chapter",
                                actionLabel = "CSV Import",
                                onActionClick = { showImportCsv = true }
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = qSearch,
                                onValueChange = { qSearch = it },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                placeholder = { Text("Search question prompt or chapter...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            FilterChipRow(
                                items = subjects,
                                selected = subjectFilter,
                                labelProvider = { if (it == "ALL") "All Subjects" else it },
                                onSelect = { subjectFilter = it }
                            )
                        }
                        items(filteredQuestions, key = { it.id }) { q ->
                            val type = QuestionType.entries.firstOrNull { it.name == q.questionType } ?: QuestionType.MCQ
                            PrimeCard(onClick = { editingQuestion = q; showQuestionSheet = true }) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(text = "${q.subject} • ${q.chapter}", tone = BadgeTone.PRIMARY)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        StatusBadge(text = "${type.label} • ${q.difficulty}", tone = BadgeTone.GOLD)
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit question", modifier = Modifier.size(16.dp), tint = RoyalBlue)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(q.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(4.dp))
                                Text("Marks: +${q.marks} / -${q.negativeMarks} • Key: ${q.correctAnswer}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                if (q.explanation.isNotBlank()) {
                                    Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                else -> {
                    val relevantAttempts = if (isStaff) uiState.attempts else {
                        uiState.attempts.filter { att ->
                            att.studentId == targetStudentId &&
                                uiState.exams.any { it.id == att.examId && it.resultsPublished }
                        }
                    }
                    val userMap = uiState.users.associateBy { it.id }
                    val examMap = uiState.exams.associateBy { it.id }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 900.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = if (isStaff) "Attempts & Subjective Evaluation" else "Published Result History",
                                subtitle = if (isStaff) "Tap any attempt to review answers & grade subjective responses" else "Only results released by Institute Admin are shown"
                            )
                        }
                        if (relevantAttempts.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "No Published Results Yet",
                                    message = "Completed examination scorecards will appear here once released."
                                )
                            }
                        } else {
                            items(relevantAttempts, key = { it.id }) { att ->
                                val exam = examMap[att.examId]
                                val stu = userMap[att.studentId]
                                val examAttempts = uiState.attempts.filter { it.examId == att.examId }.sortedByDescending { it.totalScore }
                                val rank = examAttempts.indexOfFirst { it.id == att.id } + 1
                                val pct = if (att.maxScore > 0) ((att.totalScore / att.maxScore) * 100).toInt() else 0

                                PrimeCard(onClick = { if (exam != null) detailAttempt = exam to att }) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(exam?.title ?: "Examination", style = MaterialTheme.typography.titleMedium)
                                            if (isStaff) {
                                                Text("Student: ${stu?.fullName ?: att.studentId}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            Text("Score: ${att.totalScore}/${att.maxScore} ($pct%) • Rank #$rank of ${examAttempts.size}", style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
                                        }
                                        StatusBadge(
                                            text = att.status,
                                            tone = if (att.status == AttemptStatus.EVALUATED.name) BadgeTone.SUCCESS else BadgeTone.WARNING
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExamSheet) {
        ExamEditorBottomSheet(
            uiState = uiState,
            existingExam = editingExam,
            onSave = { ex ->
                onSaveExam(ex)
                showExamSheet = false
            },
            onDismiss = { showExamSheet = false }
        )
    }

    if (showQuestionSheet) {
        QuestionEditorBottomSheet(
            existingQuestion = editingQuestion,
            onSave = { q ->
                onSaveQuestion(q)
                showQuestionSheet = false
            },
            onDismiss = { showQuestionSheet = false }
        )
    }

    if (showImportCsv) {
        val context = LocalContext.current
        var csvText by remember {
            mutableStateOf("Subject,Chapter,Topic,Type,Difficulty,Prompt,Options,Correct,Explanation,Marks,NegMarks\nChemistry,Thermodynamics,Enthalpy,MCQ,MEDIUM,For an isothermal reversible expansion of an ideal gas ΔU equals:,Zero|Positive|Negative|Infinite,0,Internal energy depends only on T,4,1")
        }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val txt = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!txt.isNullOrBlank()) csvText = txt
            }
        }
        PrimeBottomSheet(
            title = "Import Question Bank CSV",
            subtitle = "Upload a CSV file or paste question rows",
            onDismiss = { showImportCsv = false }
        ) {
            OutlinedButton(
                onClick = { picker.launch(arrayOf("text/csv", "text/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Pick CSV File from Device")
            }
            OutlinedTextField(
                value = csvText,
                onValueChange = { csvText = it },
                label = { Text("CSV Rows") },
                minLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onImportQuestionsCsv(csvText); showImportCsv = false },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Import Questions")
            }
        }
    }

    if (detailAttempt != null) {
        val (exam, attempt) = detailAttempt!!
        val attemptAnswers = uiState.answers.filter { it.attemptId == attempt.id }.associateBy { it.questionId }
        val qIds = exam.questionIdsCsv.split(",").filter { it.isNotBlank() }
        val qMap = uiState.questions.associateBy { it.id }

        PrimeBottomSheet(
            title = "Scorecard • ${exam.title}",
            subtitle = "Detailed performance & question breakdown",
            onDismiss = { detailAttempt = null }
        ) {
            val pct = if (attempt.maxScore > 0) ((attempt.totalScore / attempt.maxScore) * 100).toInt() else 0
            PrimeCard {
                Text("Total Score: ${attempt.totalScore} / ${attempt.maxScore} ($pct%)", style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge("Correct: ${attempt.correctCount}", BadgeTone.SUCCESS)
                    StatusBadge("Incorrect: ${attempt.incorrectCount}", BadgeTone.ERROR)
                    StatusBadge("Unattempted: ${attempt.unattemptedCount}", BadgeTone.NEUTRAL)
                }
            }
            qIds.forEachIndexed { idx, qId ->
                val q = qMap[qId] ?: return@forEachIndexed
                val ans = attemptAnswers[qId]
                val qType = QuestionType.entries.firstOrNull { it.name == q.questionType } ?: QuestionType.MCQ
                PrimeCard {
                    Text("Q${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text("Response: ${ans?.selectedAnswer?.ifBlank { "Unattempted" } ?: "Unattempted"}", style = MaterialTheme.typography.bodySmall)
                    if (exam.resultsPublished || isStaff) {
                        Text("Key: ${q.correctAnswer} • Marks: ${ans?.marksAwarded ?: 0.0}/${q.marks}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                        if (q.explanation.isNotBlank()) {
                            Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (isStaff && !qType.isObjective && ans != null) {
                        var marksInput by remember(ans.id) { mutableStateOf(ans.marksAwarded.toString()) }
                        var remarkInput by remember(ans.id) { mutableStateOf(ans.teacherRemark) }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = marksInput, onValueChange = { marksInput = it }, label = { Text("Marks (/${q.marks})") }, modifier = Modifier.weight(0.5f))
                            OutlinedTextField(value = remarkInput, onValueChange = { remarkInput = it }, label = { Text("Remark") }, modifier = Modifier.weight(0.8f))
                        }
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(onClick = {
                            onEvaluateSubjective(attempt, ans, marksInput.toDoubleOrNull() ?: 0.0, remarkInput)
                        }) {
                            Text("Save Subjective Grade")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamEditorBottomSheet(
    uiState: PrimeUiState,
    existingExam: ExamEntity?,
    onSave: (ExamEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(existingExam?.title.orEmpty()) }
    var courseId by remember { mutableStateOf(existingExam?.courseId ?: uiState.courses.firstOrNull()?.id ?: "crs_jee") }
    var batchId by remember { mutableStateOf(existingExam?.batchId ?: uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha") }
    var subject by remember { mutableStateOf(existingExam?.subject ?: "Physics") }
    var date by remember { mutableStateOf(existingExam?.examDate ?: "2026-12-22") }
    var duration by remember { mutableStateOf((existingExam?.durationMinutes ?: 45).toString()) }
    var passing by remember { mutableStateOf((existingExam?.passingMarks?.toInt() ?: 10).toString()) }
    var negEnabled by remember { mutableStateOf(existingExam?.negativeMarkingEnabled ?: uiState.settings.negativeMarkingDefault) }
    var status by remember {
        mutableStateOf(
            ExamStatus.entries.firstOrNull { it.name == existingExam?.status } ?: ExamStatus.LIVE
        )
    }
    var instructions by remember {
        mutableStateOf(existingExam?.instructions ?: "Read every question carefully. Objective answers auto-grade immediately.")
    }
    var selectedQIds by remember {
        mutableStateOf(
            existingExam?.questionIdsCsv?.split(",")?.filter { it.isNotBlank() }?.toSet()
                ?: uiState.questions.take(4).map { it.id }.toSet()
        )
    }
    var crsExpanded by remember { mutableStateOf(false) }
    var batExpanded by remember { mutableStateOf(false) }
    val matchingBatches = uiState.batches.filter { it.courseId == courseId }.ifEmpty { uiState.batches }

    PrimeBottomSheet(
        title = if (existingExam == null) "Create Examination" else "Edit Examination",
        subtitle = "Configure target batch, schedule, marking & question set",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Exam Title *") }, modifier = Modifier.fillMaxWidth())
        ExposedDropdownMenuBox(expanded = crsExpanded, onExpandedChange = { crsExpanded = !crsExpanded }) {
            OutlinedTextField(
                value = uiState.courses.firstOrNull { it.id == courseId }?.title ?: "Select Course",
                onValueChange = {},
                readOnly = true,
                label = { Text("Target Course") },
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
                label = { Text("Target Batch") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(batExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(expanded = batExpanded, onDismissRequest = { batExpanded = false }) {
                matchingBatches.forEach { b ->
                    DropdownMenuItem(text = { Text(b.name) }, onClick = { batchId = b.id; batExpanded = false })
                }
            }
        }
        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimeDatePickerField(label = "Exam Date", value = date, onDateSelected = { date = it }, modifier = Modifier.weight(1.1f))
            OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Mins") }, modifier = Modifier.weight(0.6f))
            OutlinedTextField(value = passing, onValueChange = { passing = it }, label = { Text("Pass") }, modifier = Modifier.weight(0.6f))
        }
        Text("Exam Status", style = MaterialTheme.typography.labelMedium)
        FilterChipRow(
            items = ExamStatus.entries,
            selected = status,
            labelProvider = { it.name },
            onSelect = { status = it }
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Negative Marking", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = negEnabled, onCheckedChange = { negEnabled = it })
        }
        OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Text("Select Questions (${selectedQIds.size} selected):", style = MaterialTheme.typography.titleSmall)
        uiState.questions.forEach { q ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedQIds = if (q.id in selectedQIds) selectedQIds - q.id else selectedQIds + q.id
                    }
            ) {
                Checkbox(
                    checked = q.id in selectedQIds,
                    onCheckedChange = {
                        selectedQIds = if (q.id in selectedQIds) selectedQIds - q.id else selectedQIds + q.id
                    }
                )
                Text("${q.subject}: ${q.prompt.take(55)}...", style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(
            onClick = {
                val chosen = uiState.questions.filter { it.id in selectedQIds }
                val total = chosen.sumOf { it.marks }.coerceAtLeast(4.0)
                onSave(
                    ExamEntity(
                        id = existingExam?.id ?: "exm_${UUID.randomUUID().toString().take(6)}",
                        title = title.ifBlank { "$subject Assessment" },
                        courseId = courseId,
                        batchId = batchId,
                        subject = subject.ifBlank { "General" },
                        examDate = date,
                        startTime = existingExam?.startTime ?: "10:00 AM",
                        endTime = existingExam?.endTime ?: "11:00 AM",
                        durationMinutes = duration.toIntOrNull() ?: 45,
                        totalMarks = total,
                        passingMarks = passing.toDoubleOrNull() ?: 10.0,
                        negativeMarkingEnabled = negEnabled,
                        instructions = instructions,
                        questionIdsCsv = chosen.joinToString(",") { it.id },
                        status = status.name,
                        resultsPublished = existingExam?.resultsPublished ?: false,
                        createdById = existingExam?.createdById ?: uiState.currentUser?.id.orEmpty()
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (existingExam == null) "Publish Examination" else "Save Exam Changes")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionEditorBottomSheet(
    existingQuestion: QuestionEntity?,
    onSave: (QuestionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var subject by remember { mutableStateOf(existingQuestion?.subject ?: "Physics") }
    var chapter by remember { mutableStateOf(existingQuestion?.chapter ?: "Electrostatics") }
    var qType by remember {
        mutableStateOf(QuestionType.entries.firstOrNull { it.name == existingQuestion?.questionType } ?: QuestionType.MCQ)
    }
    var difficulty by remember {
        mutableStateOf(DifficultyLevel.entries.firstOrNull { it.name == existingQuestion?.difficulty } ?: DifficultyLevel.MEDIUM)
    }
    var prompt by remember { mutableStateOf(existingQuestion?.prompt.orEmpty()) }
    var optionsPipe by remember { mutableStateOf(existingQuestion?.optionsPipe?.ifBlank { "Option A|Option B|Option C|Option D" } ?: "Option A|Option B|Option C|Option D") }
    var correctAnswer by remember { mutableStateOf(existingQuestion?.correctAnswer ?: "0") }
    var explanation by remember { mutableStateOf(existingQuestion?.explanation.orEmpty()) }
    var marks by remember { mutableStateOf((existingQuestion?.marks?.toInt() ?: 4).toString()) }
    var negMarks by remember { mutableStateOf((existingQuestion?.negativeMarks ?: 1.0).toString()) }
    var typeExpanded by remember { mutableStateOf(false) }

    PrimeBottomSheet(
        title = if (existingQuestion == null) "Add Question to Bank" else "Edit Question",
        subtitle = "Supports MCQ, MSQ, True/False, Fill Blank, Numerical & Subjective",
        onDismiss = onDismiss
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") }, modifier = Modifier.weight(1f))
        }
        ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) {
            OutlinedTextField(
                value = qType.label,
                onValueChange = {},
                readOnly = true,
                label = { Text("Question Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                QuestionType.entries.forEach { t ->
                    DropdownMenuItem(text = { Text(t.label) }, onClick = { qType = t; typeExpanded = false })
                }
            }
        }
        FilterChipRow(
            items = DifficultyLevel.entries,
            selected = difficulty,
            labelProvider = { it.name },
            onSelect = { difficulty = it }
        )
        OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Question Prompt *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        if (qType == QuestionType.MCQ || qType == QuestionType.MSQ || qType == QuestionType.TRUE_FALSE) {
            OutlinedTextField(value = optionsPipe, onValueChange = { optionsPipe = it }, label = { Text("Options (separated by |)") }, modifier = Modifier.fillMaxWidth())
        }
        OutlinedTextField(
            value = correctAnswer,
            onValueChange = { correctAnswer = it },
            label = {
                Text(
                    when (qType) {
                        QuestionType.MCQ -> "Correct Option Index (0, 1, 2, 3)"
                        QuestionType.MSQ -> "Correct Indices (e.g. 0,1,3)"
                        QuestionType.TRUE_FALSE -> "Correct Answer (True or False)"
                        else -> "Correct Answer / Model Key"
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Solution Explanation") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = marks, onValueChange = { marks = it }, label = { Text("Marks") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = negMarks, onValueChange = { negMarks = it }, label = { Text("Neg Marks") }, modifier = Modifier.weight(1f))
        }
        Button(
            onClick = {
                onSave(
                    QuestionEntity(
                        id = existingQuestion?.id ?: "q_${UUID.randomUUID().toString().take(6)}",
                        subject = subject.trim().ifBlank { "Physics" },
                        chapter = chapter.trim().ifBlank { "General" },
                        topic = chapter.trim(),
                        questionType = qType.name,
                        difficulty = difficulty.name,
                        prompt = prompt.trim().ifBlank { "Sample Question" },
                        optionsPipe = if (qType == QuestionType.TRUE_FALSE) "True|False" else optionsPipe,
                        correctAnswer = correctAnswer.trim(),
                        explanation = explanation.trim(),
                        marks = marks.toDoubleOrNull() ?: 4.0,
                        negativeMarks = negMarks.toDoubleOrNull() ?: 1.0
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (existingQuestion == null) "Save Question" else "Update Question")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamPlayerScreen(
    session: ActiveExamSession,
    existingAnswers: List<ExamAnswerEntity>,
    onSaveAnswer: (attemptId: String, questionId: String, selectedAnswer: String, markedForReview: Boolean) -> Unit,
    onSubmitExam: () -> Unit,
    onExitWithoutSubmit: () -> Unit
) {
    BackHandler { onExitWithoutSubmit() }

    var currentIndex by remember { mutableIntStateOf(0) }
    var showInstructions by remember { mutableStateOf(true) }
    var showSubmitConfirm by remember { mutableStateOf(false) }

    val answerMap = existingAnswers.filter { it.attemptId == session.attempt.id }.associateBy { it.questionId }
    val currentQuestion = session.questions.getOrNull(currentIndex)

    val mins = session.remainingSeconds / 60
    val secs = session.remainingSeconds % 60
    val timerText = "%02d:%02d".format(mins, secs)

    Scaffold(
        topBar = {
            Surface(color = NavyPrimary, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onExitWithoutSubmit, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Save and exit")
                        Text(" Pause")
                    }
                    Surface(shape = RoundedCornerShape(999.dp), color = MutedGold) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(16.dp))
                            Text(timerText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        }
                    }
                    Button(
                        onClick = { showSubmitConfirm = true },
                        modifier = Modifier.testTag("exam_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) {
                        Text("Submit")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(session.exam.title, style = MaterialTheme.typography.titleLarge)

            PrimeCard {
                Text("Question Palette (${session.questions.size})", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    session.questions.forEachIndexed { idx, q ->
                        val ans = answerMap[q.id]
                        val attempted = !ans?.selectedAnswer.isNullOrBlank()
                        val marked = ans?.isMarkedForReview == true
                        val bg = when {
                            idx == currentIndex -> NavyPrimary
                            marked -> WarningOrange
                            attempted -> SuccessGreen
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = if (idx == currentIndex || marked || attempted) Color.White else MaterialTheme.colorScheme.onSurface
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { currentIndex = idx },
                            shape = RoundedCornerShape(8.dp),
                            color = bg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${idx + 1}", style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (currentQuestion != null) {
                val saved = answerMap[currentQuestion.id]
                var localResponse by remember(currentQuestion.id, saved?.selectedAnswer) {
                    mutableStateOf(saved?.selectedAnswer.orEmpty())
                }
                var markedForReview by remember(currentQuestion.id, saved?.isMarkedForReview) {
                    mutableStateOf(saved?.isMarkedForReview ?: false)
                }
                val qType = QuestionType.entries.firstOrNull { it.name == currentQuestion.questionType } ?: QuestionType.MCQ
                val options = currentQuestion.optionsPipe.split("|").filter { it.isNotBlank() }

                PrimeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(text = "Q${currentIndex + 1} • ${qType.label}", tone = BadgeTone.PRIMARY)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("+${currentQuestion.marks} / -${currentQuestion.negativeMarks}", style = MaterialTheme.typography.labelSmall)
                            TextButton(onClick = {
                                markedForReview = !markedForReview
                                onSaveAnswer(session.attempt.id, currentQuestion.id, localResponse, markedForReview)
                            }) {
                                Icon(
                                    imageVector = if (markedForReview) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Mark for review",
                                    tint = WarningOrange
                                )
                                Text(if (markedForReview) "Marked" else "Review", color = WarningOrange)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(currentQuestion.prompt, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    if (currentQuestion.diagramCaption.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(currentQuestion.diagramCaption, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(10.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    when (qType) {
                        QuestionType.MCQ, QuestionType.TRUE_FALSE -> {
                            options.forEachIndexed { optIdx, optText ->
                                val keyVal = if (qType == QuestionType.TRUE_FALSE) optText else optIdx.toString()
                                val selected = localResponse == keyVal
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable {
                                            localResponse = keyVal
                                            onSaveAnswer(session.attempt.id, currentQuestion.id, keyVal, markedForReview)
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (selected) RoyalBlue else MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                        RadioButton(selected = selected, onClick = {
                                            localResponse = keyVal
                                            onSaveAnswer(session.attempt.id, currentQuestion.id, keyVal, markedForReview)
                                        })
                                        Text(optText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                        QuestionType.MSQ -> {
                            val selectedSet = localResponse.split(",").filter { it.isNotBlank() }.toSet()
                            options.forEachIndexed { optIdx, optText ->
                                val idxStr = optIdx.toString()
                                val checked = idxStr in selectedSet
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable {
                                            val updated = if (checked) selectedSet - idxStr else selectedSet + idxStr
                                            val joined = updated.sorted().joinToString(",")
                                            localResponse = joined
                                            onSaveAnswer(session.attempt.id, currentQuestion.id, joined, markedForReview)
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (checked) RoyalBlue else MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                        Checkbox(checked = checked, onCheckedChange = {
                                            val updated = if (checked) selectedSet - idxStr else selectedSet + idxStr
                                            val joined = updated.sorted().joinToString(",")
                                            localResponse = joined
                                            onSaveAnswer(session.attempt.id, currentQuestion.id, joined, markedForReview)
                                        })
                                        Text(optText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                        QuestionType.FILL_BLANK, QuestionType.NUMERICAL -> {
                            OutlinedTextField(
                                value = localResponse,
                                onValueChange = {
                                    localResponse = it
                                    onSaveAnswer(session.attempt.id, currentQuestion.id, it, markedForReview)
                                },
                                label = { Text(if (qType == QuestionType.NUMERICAL) "Enter Numerical Value" else "Type Missing Word / Phrase") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        QuestionType.SHORT_ANSWER, QuestionType.LONG_ANSWER -> {
                            OutlinedTextField(
                                value = localResponse,
                                onValueChange = {
                                    localResponse = it
                                    onSaveAnswer(session.attempt.id, currentQuestion.id, it, markedForReview)
                                },
                                label = { Text("Write Your Answer (Subjective Evaluation)") },
                                minLines = if (qType == QuestionType.LONG_ANSWER) 5 else 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(
                            onClick = { if (currentIndex > 0) currentIndex-- },
                            enabled = currentIndex > 0
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                            Text(" Previous")
                        }
                        Button(
                            onClick = {
                                if (currentIndex < session.questions.lastIndex) currentIndex++
                                else showSubmitConfirm = true
                            }
                        ) {
                            Text(if (currentIndex < session.questions.lastIndex) "Next " else "Finish ")
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }

    if (showInstructions) {
        AlertDialog(
            onDismissRequest = { showInstructions = false },
            title = { Text("Exam Instructions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(session.exam.instructions, style = MaterialTheme.typography.bodyMedium)
                    Text("• Duration: ${session.exam.durationMinutes} minutes", style = MaterialTheme.typography.bodySmall)
                    Text("• Answers save automatically as you type or select.", style = MaterialTheme.typography.bodySmall)
                    Text("• Correct answers remain sealed until results are published.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { showInstructions = false }) { Text("Begin / Resume") }
            }
        )
    }

    if (showSubmitConfirm) {
        val attemptedCount = session.questions.count { !answerMap[it.id]?.selectedAnswer.isNullOrBlank() }
        ConfirmDialog(
            title = "Submit Examination?",
            message = "You have attempted $attemptedCount of ${session.questions.size} questions. Objective responses will be evaluated immediately.",
            confirmLabel = "Submit Now",
            onConfirm = {
                showSubmitConfirm = false
                onSubmitExam()
            },
            onDismiss = { showSubmitConfirm = false }
        )
    }
}
