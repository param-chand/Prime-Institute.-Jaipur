package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdmissionEntity
import com.example.data.model.AssignmentEntity
import com.example.data.model.AssignmentSubmissionEntity
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuditLogEntity
import com.example.data.model.BatchEntity
import com.example.data.model.CalendarEventEntity
import com.example.data.model.CourseEntity
import com.example.data.model.ExamAnswerEntity
import com.example.data.model.ExamAttemptEntity
import com.example.data.model.ExamEntity
import com.example.data.model.FeeRecordEntity
import com.example.data.model.InstituteSettingsEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PaymentMode
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.StudyMaterialEntity
import com.example.data.model.TimetableSlotEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.repository.PrimeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PreAuthScreen {
    PUBLIC_PORTAL,
    LOGIN
}

enum class AppModule(val title: String) {
    DASHBOARD("Dashboard"),
    USERS("Users & Directory"),
    COURSES_BATCHES("Courses & Batches"),
    EXAMS("Online Exams & Results"),
    STUDY_MATERIALS("Study Materials"),
    ASSIGNMENTS("Assignments"),
    ATTENDANCE_TIMETABLE("Attendance & Timetable"),
    CALENDAR("Academic Calendar"),
    LIVE_CLASSES("Live & Recorded Classes"),
    FEES("Fees & Payments"),
    NOTICES("Notices & Alerts"),
    ANALYTICS_RANK("Analytics & Leaderboard"),
    ADMISSIONS("Admissions"),
    REPORTS("Reports & Exports"),
    SETTINGS("Settings & Audit Logs"),
    PROFILE("My Profile")
}

data class ActiveExamSession(
    val exam: ExamEntity,
    val attempt: ExamAttemptEntity,
    val questions: List<QuestionEntity>,
    val remainingSeconds: Int
)

data class PrimeUiState(
    val isReady: Boolean = false,
    val preAuthScreen: PreAuthScreen = PreAuthScreen.PUBLIC_PORTAL,
    val currentUser: UserEntity? = null,
    val activeModule: AppModule = AppModule.DASHBOARD,
    val activeExamSession: ActiveExamSession? = null,
    val users: List<UserEntity> = emptyList(),
    val courses: List<CourseEntity> = emptyList(),
    val batches: List<BatchEntity> = emptyList(),
    val questions: List<QuestionEntity> = emptyList(),
    val exams: List<ExamEntity> = emptyList(),
    val attempts: List<ExamAttemptEntity> = emptyList(),
    val answers: List<ExamAnswerEntity> = emptyList(),
    val materials: List<StudyMaterialEntity> = emptyList(),
    val assignments: List<AssignmentEntity> = emptyList(),
    val submissions: List<AssignmentSubmissionEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val timetable: List<TimetableSlotEntity> = emptyList(),
    val calendarEvents: List<CalendarEventEntity> = emptyList(),
    val feeRecords: List<FeeRecordEntity> = emptyList(),
    val payments: List<PaymentTransactionEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val admissions: List<AdmissionEntity> = emptyList(),
    val settings: InstituteSettingsEntity = InstituteSettingsEntity(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val bannerMessage: String? = null
) {
    val currentRole: UserRole?
        get() = currentUser?.let { u -> UserRole.entries.firstOrNull { it.name == u.role } }

    val linkedStudent: UserEntity?
        get() = if (currentRole == UserRole.PARENT) {
            users.firstOrNull { it.id == currentUser?.linkedStudentId }
        } else null
}

private data class SessionSlice(
    val isReady: Boolean,
    val preAuthScreen: PreAuthScreen,
    val currentUser: UserEntity?,
    val activeModule: AppModule,
    val activeExamSession: ActiveExamSession?,
    val bannerMessage: String?
)

private data class CoreCatalogSlice(
    val users: List<UserEntity>,
    val courses: List<CourseEntity>,
    val batches: List<BatchEntity>,
    val questions: List<QuestionEntity>,
    val exams: List<ExamEntity>,
    val attempts: List<ExamAttemptEntity>,
    val answers: List<ExamAnswerEntity>
)

private data class LearningOpsSlice(
    val materials: List<StudyMaterialEntity>,
    val assignments: List<AssignmentEntity>,
    val submissions: List<AssignmentSubmissionEntity>,
    val attendance: List<AttendanceEntity>,
    val timetable: List<TimetableSlotEntity>,
    val calendarEvents: List<CalendarEventEntity>
)

private data class FinanceAdminSlice(
    val feeRecords: List<FeeRecordEntity>,
    val payments: List<PaymentTransactionEntity>,
    val notices: List<NoticeEntity>,
    val notifications: List<NotificationEntity>,
    val admissions: List<AdmissionEntity>,
    val settings: InstituteSettingsEntity,
    val auditLogs: List<AuditLogEntity>
)

class PrimeViewModel(private val repository: PrimeRepository) : ViewModel() {

    private val isReadyFlow = MutableStateFlow(false)
    private val preAuthFlow = MutableStateFlow(PreAuthScreen.PUBLIC_PORTAL)
    private val currentUserFlow = MutableStateFlow<UserEntity?>(null)
    private val activeModuleFlow = MutableStateFlow(AppModule.DASHBOARD)
    private val activeExamFlow = MutableStateFlow<ActiveExamSession?>(null)
    private val bannerFlow = MutableStateFlow<String?>(null)
    private var timerJob: Job? = null

    private val sessionSlice = combine(
        isReadyFlow,
        preAuthFlow,
        currentUserFlow,
        activeModuleFlow,
        activeExamFlow
    ) { ready, preAuth, user, module, examSession ->
        SessionSlice(ready, preAuth, user, module, examSession, null)
    }.combine(bannerFlow) { slice, msg -> slice.copy(bannerMessage = msg) }

    private val catalogSlice = combine(
        repository.usersFlow,
        repository.coursesFlow,
        repository.batchesFlow,
        repository.questionsFlow,
        repository.examsFlow
    ) { users, courses, batches, questions, exams ->
        CoreCatalogSlice(users, courses, batches, questions, exams, emptyList(), emptyList())
    }.combine(repository.attemptsFlow) { slice, attempts ->
        slice.copy(attempts = attempts)
    }.combine(repository.answersFlow) { slice, answers ->
        slice.copy(answers = answers)
    }

    private val learningSlice = combine(
        repository.materialsFlow,
        repository.assignmentsFlow,
        repository.submissionsFlow,
        repository.attendanceFlow,
        repository.timetableFlow
    ) { materials, assignments, submissions, attendance, timetable ->
        LearningOpsSlice(materials, assignments, submissions, attendance, timetable, emptyList())
    }.combine(repository.calendarFlow) { slice, calendar ->
        slice.copy(calendarEvents = calendar)
    }

    private val financeSlice = combine(
        repository.feesFlow,
        repository.paymentsFlow,
        repository.noticesFlow,
        repository.notificationsFlow,
        repository.admissionsFlow
    ) { fees, payments, notices, notifications, admissions ->
        FinanceAdminSlice(fees, payments, notices, notifications, admissions, InstituteSettingsEntity(), emptyList())
    }.combine(repository.settingsFlow) { slice, settings ->
        slice.copy(settings = settings)
    }.combine(repository.auditLogsFlow) { slice, logs ->
        slice.copy(auditLogs = logs)
    }

    val uiState: StateFlow<PrimeUiState> = combine(
        sessionSlice,
        catalogSlice,
        learningSlice,
        financeSlice
    ) { session, catalog, learning, finance ->
        val latestUser = session.currentUser?.let { cu ->
            catalog.users.firstOrNull { it.id == cu.id } ?: cu
        }
        PrimeUiState(
            isReady = session.isReady,
            preAuthScreen = session.preAuthScreen,
            currentUser = latestUser,
            activeModule = session.activeModule,
            activeExamSession = session.activeExamSession,
            users = catalog.users,
            courses = catalog.courses,
            batches = catalog.batches,
            questions = catalog.questions,
            exams = catalog.exams,
            attempts = catalog.attempts,
            answers = catalog.answers,
            materials = learning.materials,
            assignments = learning.assignments,
            submissions = learning.submissions,
            attendance = learning.attendance,
            timetable = learning.timetable,
            calendarEvents = learning.calendarEvents,
            feeRecords = finance.feeRecords,
            payments = finance.payments,
            notices = finance.notices,
            notifications = finance.notifications,
            admissions = finance.admissions,
            settings = finance.settings,
            auditLogs = finance.auditLogs,
            bannerMessage = session.bannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PrimeUiState()
    )

    init {
        viewModelScope.launch {
            repository.initialize()
            val savedId = repository.getSavedUserId()
            if (!savedId.isNullOrBlank()) {
                val user = repository.getUserById(savedId)
                if (user != null && user.isActive) {
                    currentUserFlow.value = user
                } else {
                    repository.saveSessionUserId(null)
                }
            }
            isReadyFlow.value = true
        }
    }

    fun clearBanner() {
        bannerFlow.value = null
    }

    fun showBanner(message: String) {
        bannerFlow.value = message
    }

    fun navigatePreAuth(screen: PreAuthScreen) {
        preAuthFlow.value = screen
    }

    fun navigateModule(module: AppModule) {
        activeModuleFlow.value = module
    }

    fun login(identifier: String, password: String, role: UserRole, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.login(identifier, password, role)
            result.onSuccess { user ->
                currentUserFlow.value = user
                activeModuleFlow.value = AppModule.DASHBOARD
                bannerFlow.value = "Welcome back, ${user.fullName}"
            }.onFailure { err ->
                onError(err.message ?: "Authentication failed.")
            }
        }
    }

    fun resetPassword(identifier: String, newPassword: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val res = repository.resetPassword(identifier, newPassword)
            res.onSuccess { msg -> onDone(true, msg) }
                .onFailure { err -> onDone(false, err.message ?: "Reset failed.") }
        }
    }

    fun logout() {
        timerJob?.cancel()
        activeExamFlow.value = null
        repository.saveSessionUserId(null)
        currentUserFlow.value = null
        preAuthFlow.value = PreAuthScreen.PUBLIC_PORTAL
        activeModuleFlow.value = AppModule.DASHBOARD
    }

    fun updateProfile(fullName: String, phone: String, bio: String) {
        val user = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.updateProfile(user, fullName, phone, bio)
                .onSuccess { updated ->
                    currentUserFlow.value = updated
                    bannerFlow.value = "Profile updated successfully."
                }
                .onFailure { bannerFlow.value = it.message }
        }
    }

    // Admissions
    fun submitAdmission(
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
    ) {
        viewModelScope.launch {
            val res = repository.submitAdmission(
                studentName, parentName, mobile, email, dob,
                courseId, prevQual, address, guardianContact, notes
            )
            onResult(res)
        }
    }

    fun approveAdmission(admission: AdmissionEntity, batchId: String) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.approveAdmission(actor, admission, batchId)
                .onSuccess { stu -> bannerFlow.value = "Approved ${stu.fullName} • ID ${stu.code}" }
        }
    }

    fun rejectAdmission(admission: AdmissionEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.rejectAdmission(actor, admission)
            bannerFlow.value = "Application ${admission.applicationNo} marked as declined."
        }
    }

    // User Management
    fun saveUser(
        existingId: String?,
        fullName: String,
        email: String,
        phone: String,
        role: UserRole,
        courseId: String,
        batchIdsCsv: String,
        linkedStudentId: String,
        bio: String,
        guardianName: String
    ) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveUser(
                actor, existingId, fullName, email, phone, role,
                courseId, batchIdsCsv, linkedStudentId, bio, guardianName
            ).onSuccess { u ->
                bannerFlow.value = "Saved ${u.fullName} (${u.code})"
            }.onFailure { err ->
                bannerFlow.value = err.message
            }
        }
    }

    fun toggleUserActive(target: UserEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.toggleUserActive(actor, target)
            bannerFlow.value = "${target.fullName} is now ${if (!target.isActive) "Active" else "Deactivated"}."
        }
    }

    fun importStudentsCsv(csvText: String, defaultCourseId: String, defaultBatchId: String) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.importStudentsFromCsv(actor, csvText, defaultCourseId, defaultBatchId)
                .onSuccess { count -> bannerFlow.value = "Imported $count students from CSV." }
                .onFailure { err -> bannerFlow.value = err.message }
        }
    }

    // Courses & Batches
    fun saveCourse(course: CourseEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveCourse(actor, course)
            bannerFlow.value = "Saved course: ${course.title}"
        }
    }

    fun saveBatch(batch: BatchEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveBatch(actor, batch)
            bannerFlow.value = "Saved batch: ${batch.name}"
        }
    }

    // Questions & Exams
    fun saveQuestion(question: QuestionEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveQuestion(actor, question)
            bannerFlow.value = "Question added to bank."
        }
    }

    fun importQuestionsCsv(csvText: String) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.importQuestionsFromCsv(actor, csvText)
                .onSuccess { c -> bannerFlow.value = "Imported $c questions into Question Bank." }
                .onFailure { bannerFlow.value = it.message }
        }
    }

    fun saveExam(exam: ExamEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveExam(actor, exam)
            bannerFlow.value = "Saved exam: ${exam.title}"
        }
    }

    fun togglePublishResults(exam: ExamEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.toggleExamPublishResults(actor, exam)
            bannerFlow.value = if (!exam.resultsPublished) "Results published for ${exam.title}" else "Results withheld for ${exam.title}"
        }
    }

    fun startExam(exam: ExamEntity) {
        val student = currentUserFlow.value ?: return
        viewModelScope.launch {
            val attempt = repository.startOrResumeExamAttempt(exam, student)
            val allQ = uiState.value.questions.associateBy { it.id }
            val qList = exam.questionIdsCsv.split(",").mapNotNull { allQ[it] }
            val elapsedSec = ((System.currentTimeMillis() - attempt.startedAt) / 1000L).toInt().coerceAtLeast(0)
            val totalSec = exam.durationMinutes * 60
            val remSec = (totalSec - elapsedSec).coerceAtLeast(60)
            activeExamFlow.value = ActiveExamSession(exam, attempt, qList, remSec)
            startExamTimer()
        }
    }

    private fun startExamTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = activeExamFlow.value ?: break
                if (session.remainingSeconds <= 1) {
                    submitActiveExam()
                    break
                } else {
                    activeExamFlow.value = session.copy(remainingSeconds = session.remainingSeconds - 1)
                }
            }
        }
    }

    fun saveAnswer(attemptId: String, questionId: String, selectedAnswer: String, markedForReview: Boolean) {
        viewModelScope.launch {
            repository.saveExamAnswer(attemptId, questionId, selectedAnswer, markedForReview)
        }
    }

    fun submitActiveExam() {
        val session = activeExamFlow.value ?: return
        timerJob?.cancel()
        viewModelScope.launch {
            val evaluated = repository.submitExamAttempt(session.exam, session.attempt)
            activeExamFlow.value = null
            bannerFlow.value = "Exam submitted! Objective score: ${evaluated.autoMarks}/${evaluated.maxScore}"
        }
    }

    fun exitExamWithoutSubmit() {
        timerJob?.cancel()
        activeExamFlow.value = null
    }

    fun evaluateSubjectiveAnswer(attempt: ExamAttemptEntity, answer: ExamAnswerEntity, marks: Double, remark: String) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.evaluateSubjectiveAnswer(actor, attempt, answer, marks, remark)
            bannerFlow.value = "Saved evaluation ($marks marks)."
        }
    }

    // Study Materials
    fun saveStudyMaterial(material: StudyMaterialEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveStudyMaterial(actor, material)
            bannerFlow.value = "Saved study material: ${material.title}"
        }
    }

    fun toggleBookmark(material: StudyMaterialEntity) {
        viewModelScope.launch { repository.toggleBookmark(material) }
    }

    fun recordDownload(material: StudyMaterialEntity) {
        viewModelScope.launch {
            repository.recordMaterialDownload(material)
            bannerFlow.value = "Downloaded ${material.attachmentLabel}"
        }
    }

    fun deleteMaterial(material: StudyMaterialEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.deleteStudyMaterial(actor, material)
            bannerFlow.value = "Removed ${material.title}"
        }
    }

    // Assignments
    fun saveAssignment(assignment: AssignmentEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveAssignment(actor, assignment)
            bannerFlow.value = "Assignment published."
        }
    }

    fun submitAssignment(assignment: AssignmentEntity, answerText: String, attachmentName: String) {
        val student = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.submitAssignment(assignment, student, answerText, attachmentName)
            bannerFlow.value = "Assignment submitted successfully."
        }
    }

    fun reviewSubmission(submission: AssignmentSubmissionEntity, marks: Int, feedback: String) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.reviewSubmission(actor, submission, marks, feedback)
            bannerFlow.value = "Feedback saved for ${submission.studentName}."
        }
    }

    // Attendance & Timetable
    fun markAttendance(date: String, batchId: String, courseId: String, studentId: String, status: AttendanceStatus, remark: String) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.markAttendance(actor, date, batchId, courseId, studentId, status, remark)
        }
    }

    fun saveTimetableSlot(slot: TimetableSlotEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveTimetableSlot(actor, slot)
            bannerFlow.value = "Timetable updated."
        }
    }

    fun toggleSlotCancelled(slot: TimetableSlotEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.toggleSlotCancelled(actor, slot)
        }
    }

    fun saveCalendarEvent(event: CalendarEventEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.saveCalendarEvent(actor, event)
            bannerFlow.value = "Academic calendar event saved."
        }
    }

    // Fees & Payments
    fun updateFeeConfiguration(record: FeeRecordEntity, discount: Double, installmentPlan: String, dueDate: String) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.updateFeeConfiguration(actor, record, discount, installmentPlan, dueDate)
            bannerFlow.value = "Fee plan updated."
        }
    }

    fun recordPayment(record: FeeRecordEntity, amount: Double, mode: PaymentMode, refId: String, verified: Boolean) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.recordPayment(actor, record, amount, mode, refId, verified)
                .onSuccess { tx -> bannerFlow.value = "Receipt ${tx.receiptNo} issued (₹${tx.amount.toInt()})." }
                .onFailure { bannerFlow.value = it.message }
        }
    }

    // Notices & Notifications
    fun publishNotice(notice: NoticeEntity, channelsCsv: String) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.publishNotice(actor, notice, channelsCsv)
            bannerFlow.value = "Notice published across $channelsCsv."
        }
    }

    fun markNotificationRead(notification: NotificationEntity) {
        viewModelScope.launch { repository.markNotificationRead(notification) }
    }

    // Settings
    fun updateSettings(settings: InstituteSettingsEntity) {
        val actor = currentUserFlow.value ?: return
        viewModelScope.launch {
            repository.updateSettings(actor, settings)
            bannerFlow.value = "Institute settings updated."
        }
    }

    // CSV Report Builder
    fun buildReportCsv(reportType: String): String {
        val state = uiState.value
        val courseMap = state.courses.associateBy { it.id }
        val userMap = state.users.associateBy { it.id }
        return when (reportType) {
            "Students" -> buildString {
                appendLine("Code,Full Name,Email,Phone,Course,Batches,Status")
                state.users.filter { it.role == UserRole.STUDENT.name }.forEach { u ->
                    appendLine("${u.code},${u.fullName},${u.email},${u.phone},${courseMap[u.courseId]?.title ?: u.courseId},${u.batchIdsCsv},${if (u.isActive) "Active" else "Inactive"}")
                }
            }
            "Attendance" -> buildString {
                appendLine("Date,Student,Course,Batch,Status,Remark")
                state.attendance.forEach { a ->
                    appendLine("${a.date},${userMap[a.studentId]?.fullName ?: a.studentId},${courseMap[a.courseId]?.title ?: a.courseId},${a.batchId},${a.status},${a.remark}")
                }
            }
            "Fees" -> buildString {
                appendLine("Student,Course,Total Fee,Discount,Paid,Balance,Status,Due Date")
                state.feeRecords.forEach { f ->
                    val net = (f.totalFee - f.discount).coerceAtLeast(0.0)
                    val bal = (net - f.paidAmount).coerceAtLeast(0.0)
                    appendLine("${userMap[f.studentId]?.fullName ?: f.studentId},${courseMap[f.courseId]?.title ?: f.courseId},${f.totalFee},${f.discount},${f.paidAmount},$bal,${f.status},${f.dueDate}")
                }
            }
            "Results" -> buildString {
                appendLine("Exam,Student,Status,Auto Marks,Manual Marks,Total Score,Max Score")
                val examMap = state.exams.associateBy { it.id }
                state.attempts.forEach { at ->
                    appendLine("${examMap[at.examId]?.title ?: at.examId},${userMap[at.studentId]?.fullName ?: at.studentId},${at.status},${at.autoMarks},${at.manualMarks},${at.totalScore},${at.maxScore}")
                }
            }
            else -> buildString {
                appendLine("Timestamp,Actor,Role,Action,Details")
                state.auditLogs.forEach { log ->
                    appendLine("${log.timestamp},${log.actorName},${log.actorRole},${log.action},${log.details}")
                }
            }
        }
    }
}
