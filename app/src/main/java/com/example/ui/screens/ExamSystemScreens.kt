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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import com.example.ui.components.PrimeCard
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
    var showCreateExam by remember { mutableStateOf(false) }
    var showCreateQuestion by remember { mutableStateOf(false) }
    var showImportCsv by remember { mutableStateOf(false) }
    var detailAttempt by remember { mutableStateOf<Pair<ExamEntity, ExamAttemptEntity>?>(null) }

    val visibleExams = if (isStaff) uiState.exams else {
        val batchSet = targetStudent?.batchIdsCsv?.split(",")?.toSet().orEmpty()
        uiState.exams.filter { it.courseId == targetStudent?.courseId || it.batchId in batchSet }
    }

    Column(modifier = Modifier.fillMaxSize()) {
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
                            subtitle = if (isStaff) "Schedule tests, configure negative marking, and publish results" else "Proctored assessments with auto-save & instant objective checking",
                            actionLabel = if (isStaff) "+ Create Exam" else null,
                            onActionClick = if (isStaff) ({ showCreateExam = true }) else null
                        )
                    }
                    items(visibleExams, key = { it.id }) { exam ->
                        val myAttempt = uiState.attempts.firstOrNull { it.examId == exam.id && it.studentId == targetStudentId }
                        val qCount = exam.questionIdsCsv.split(",").count { it.isNotBlank() }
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
                            Text("${exam.subject} • ${exam.examDate} (${exam.startTime} – ${exam.endTime})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                        Text(if (exam.resultsPublished) "Withhold Results" else "Publish Results")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            isStaff && selectedTab == 1 -> {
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
                            actionLabel = "+ Add Question",
                            onActionClick = { showCreateQuestion = true }
                        )
                    }
                    item {
                        OutlinedButton(onClick = { showImportCsv = true }) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Import Questions via CSV")
                        }
                    }
                    items(uiState.questions, key = { it.id }) { q ->
                        val type = QuestionType.entries.firstOrNull { it.name == q.questionType } ?: QuestionType.MCQ
                        PrimeCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatusBadge(text = "${q.subject} • ${q.chapter}", tone = BadgeTone.PRIMARY)
                                StatusBadge(text = "${type.label} • ${q.difficulty}", tone = BadgeTone.GOLD)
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
                // Results & Subjective Evaluation Tab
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
                            subtitle = if (isStaff) "Review subjective answers & check ranks" else "Only results released by Institute Admin are shown"
                        )
                    }
                    if (relevantAttempts.isEmpty()) {
                        item {
                            PrimeCard {
                                Text("No published examination attempts yet.", style = MaterialTheme.typography.bodyMedium)
                            }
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

    if (showCreateExam) {
        var title by remember { mutableStateOf("") }
        var courseId by remember { mutableStateOf(uiState.courses.firstOrNull()?.id ?: "crs_jee") }
        var batchId by remember { mutableStateOf(uiState.batches.firstOrNull()?.id ?: "bat_jee_alpha") }
        var subject by remember { mutableStateOf("Physics") }
        var date by remember { mutableStateOf("2026-12-22") }
        var duration by remember { mutableStateOf("45") }
        var passing by remember { mutableStateOf("10") }
        var negEnabled by remember { mutableStateOf(true) }
        var instructions by remember { mutableStateOf("Read every question carefully. Objective answers auto-grade immediately.") }
        var selectedQIds by remember { mutableStateOf(uiState.questions.take(4).map { it.id }.toSet()) }

        AlertDialog(
            onDismissRequest = { showCreateExam = false },
            title = { Text("Create Examination") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Exam Title") })
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Mins") }, modifier = Modifier.weight(0.6f))
                    }
                    OutlinedTextField(value = passing, onValueChange = { passing = it }, label = { Text("Passing Marks") })
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Negative Marking", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = negEnabled, onCheckedChange = { negEnabled = it })
                    }
                    OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions") })
                    Text("Select Questions (${selectedQIds.size}):", style = MaterialTheme.typography.labelMedium)
                    uiState.questions.forEach { q ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                            selectedQIds = if (q.id in selectedQIds) selectedQIds - q.id else selectedQIds + q.id
                        }) {
                            Checkbox(checked = q.id in selectedQIds, onCheckedChange = {
                                selectedQIds = if (q.id in selectedQIds) selectedQIds - q.id else selectedQIds + q.id
                            })
                            Text("${q.subject}: ${q.prompt.take(45)}...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val chosen = uiState.questions.filter { it.id in selectedQIds }
                    val total = chosen.sumOf { it.marks }.coerceAtLeast(4.0)
                    onSaveExam(
                        ExamEntity(
                            id = "exm_${UUID.randomUUID().toString().take(6)}",
                            title = title.ifBlank { "$subject Assessment" },
                            courseId = courseId,
                            batchId = batchId,
                            subject = subject,
                            examDate = date,
                            startTime = "10:00 AM",
                            endTime = "11:00 AM",
                            durationMinutes = duration.toIntOrNull() ?: 45,
                            totalMarks = total,
                            passingMarks = passing.toDoubleOrNull() ?: 10.0,
                            negativeMarkingEnabled = negEnabled,
                            instructions = instructions,
                            questionIdsCsv = chosen.joinToString(",") { it.id },
                            status = ExamStatus.LIVE.name,
                            resultsPublished = false,
                            createdById = uiState.currentUser?.id.orEmpty()
                        )
                    )
                    showCreateExam = false
                }) { Text("Save Exam") }
            },
            dismissButton = { TextButton(onClick = { showCreateExam = false }) { Text("Cancel") } }
        )
    }

    if (showCreateQuestion) {
        var subject by remember { mutableStateOf("Physics") }
        var chapter by remember { mutableStateOf("Electrostatics") }
        var qType by remember { mutableStateOf(QuestionType.MCQ) }
        var difficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
        var prompt by remember { mutableStateOf("") }
        var optionsPipe by remember { mutableStateOf("Option A|Option B|Option C|Option D") }
        var correctAnswer by remember { mutableStateOf("0") }
        var explanation by remember { mutableStateOf("") }
        var marks by remember { mutableStateOf("4") }
        var negMarks by remember { mutableStateOf("1") }
        var typeExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateQuestion = false },
            title = { Text("Add Question to Bank") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Question Prompt") }, minLines = 2)
                    if (qType == QuestionType.MCQ || qType == QuestionType.MSQ || qType == QuestionType.TRUE_FALSE) {
                        OutlinedTextField(value = optionsPipe, onValueChange = { optionsPipe = it }, label = { Text("Options (separated by |)") })
                    }
                    OutlinedTextField(value = correctAnswer, onValueChange = { correctAnswer = it }, label = { Text("Correct Answer / Key") })
                    OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Solution Explanation") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = marks, onValueChange = { marks = it }, label = { Text("Marks") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = negMarks, onValueChange = { negMarks = it }, label = { Text("Neg Marks") }, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveQuestion(
                        QuestionEntity(
                            id = "q_${UUID.randomUUID().toString().take(6)}",
                            subject = subject.trim(),
                            chapter = chapter.trim(),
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
                    showCreateQuestion = false
                }) { Text("Save Question") }
            },
            dismissButton = { TextButton(onClick = { showCreateQuestion = false }) { Text("Cancel") } }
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
        AlertDialog(
            onDismissRequest = { showImportCsv = false },
            title = { Text("Import Question Bank CSV") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { picker.launch(arrayOf("text/csv", "text/*")) }) {
                        Text("Pick CSV File")
                    }
                    OutlinedTextField(value = csvText, onValueChange = { csvText = it }, minLines = 5)
                }
            },
            confirmButton = {
                Button(onClick = { onImportQuestionsCsv(csvText); showImportCsv = false }) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { showImportCsv = false }) { Text("Cancel") } }
        )
    }

    if (detailAttempt != null) {
        val (exam, attempt) = detailAttempt!!
        val attemptAnswers = uiState.answers.filter { it.attemptId == attempt.id }.associateBy { it.questionId }
        val qIds = exam.questionIdsCsv.split(",").filter { it.isNotBlank() }
        val qMap = uiState.questions.associateBy { it.id }

        AlertDialog(
            onDismissRequest = { detailAttempt = null },
            title = { Text("Scorecard • ${exam.title}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val pct = if (attempt.maxScore > 0) ((attempt.totalScore / attempt.maxScore) * 100).toInt() else 0
                    Text("Total: ${attempt.totalScore} / ${attempt.maxScore} ($pct%)", style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                    Text("Correct: ${attempt.correctCount} • Incorrect: ${attempt.incorrectCount} • Unattempted: ${attempt.unattemptedCount}", style = MaterialTheme.typography.bodySmall)
                    qIds.forEachIndexed { idx, qId ->
                        val q = qMap[qId] ?: return@forEachIndexed
                        val ans = attemptAnswers[qId]
                        val qType = QuestionType.entries.firstOrNull { it.name == q.questionType } ?: QuestionType.MCQ
                        PrimeCard {
                            Text("Q${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleSmall)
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
                                TextButton(onClick = {
                                    onEvaluateSubjective(attempt, ans, marksInput.toDoubleOrNull() ?: 0.0, remarkInput)
                                }) { Text("Save Subjective Grade") }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detailAttempt = null }) { Text("Close") } }
        )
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onExitWithoutSubmit, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Save and exit")
                            Text(" Pause")
                        }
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(session.exam.title, style = MaterialTheme.typography.titleLarge)

            // Question Palette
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
