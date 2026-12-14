package com.example.data.repository

import android.content.Context
import com.example.data.local.DatabaseSeeder
import com.example.data.local.PasswordHasher
import com.example.data.local.PrimeDao
import com.example.data.model.AdmissionEntity
import com.example.data.model.AdmissionStatus
import com.example.data.model.AssignmentEntity
import com.example.data.model.AssignmentSubmissionEntity
import com.example.data.model.AttemptStatus
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuditLogEntity
import com.example.data.model.BatchEntity
import com.example.data.model.CalendarEventEntity
import com.example.data.model.CourseEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.ExamAnswerEntity
import com.example.data.model.ExamAttemptEntity
import com.example.data.model.ExamEntity
import com.example.data.model.ExamStatus
import com.example.data.model.FeeRecordEntity
import com.example.data.model.FeeStatus
import com.example.data.model.InstituteSettingsEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PaymentMode
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionType
import com.example.data.model.StudyMaterialEntity
import com.example.data.model.SubmissionStatus
import com.example.data.model.TimetableSlotEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.math.abs

class PrimeRepository(
    private val dao: PrimeDao,
    context: Context? = null
) {
    private val prefs = context?.applicationContext?.getSharedPreferences("prime_session", Context.MODE_PRIVATE)

    val usersFlow: Flow<List<UserEntity>> = dao.observeAllUsers()
    val coursesFlow: Flow<List<CourseEntity>> = dao.observeCourses()
    val batchesFlow: Flow<List<BatchEntity>> = dao.observeBatches()
    val questionsFlow: Flow<List<QuestionEntity>> = dao.observeQuestions()
    val examsFlow: Flow<List<ExamEntity>> = dao.observeExams()
    val attemptsFlow: Flow<List<ExamAttemptEntity>> = dao.observeExamAttempts()
    val answersFlow: Flow<List<ExamAnswerEntity>> = dao.observeAllAnswers()
    val materialsFlow: Flow<List<StudyMaterialEntity>> = dao.observeStudyMaterials()
    val assignmentsFlow: Flow<List<AssignmentEntity>> = dao.observeAssignments()
    val submissionsFlow: Flow<List<AssignmentSubmissionEntity>> = dao.observeSubmissions()
    val attendanceFlow: Flow<List<AttendanceEntity>> = dao.observeAttendance()
    val timetableFlow: Flow<List<TimetableSlotEntity>> = dao.observeTimetable()
    val calendarFlow: Flow<List<CalendarEventEntity>> = dao.observeCalendarEvents()
    val feesFlow: Flow<List<FeeRecordEntity>> = dao.observeFeeRecords()
    val paymentsFlow: Flow<List<PaymentTransactionEntity>> = dao.observePaymentTransactions()
    val noticesFlow: Flow<List<NoticeEntity>> = dao.observeNotices()
    val notificationsFlow: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val admissionsFlow: Flow<List<AdmissionEntity>> = dao.observeAdmissions()
    val settingsFlow: Flow<InstituteSettingsEntity> = dao.observeSettings().map { it ?: InstituteSettingsEntity() }
    val auditLogsFlow: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()

    suspend fun initialize() {
        DatabaseSeeder.seedIfEmpty(dao)
    }

    fun getSavedUserId(): String? = prefs?.getString("logged_in_user_id", null)

    fun saveSessionUserId(userId: String?) {
        prefs?.edit()?.apply {
            if (userId == null) remove("logged_in_user_id")
            else putString("logged_in_user_id", userId)
        }?.apply()
    }

    suspend fun getUserById(id: String): UserEntity? = dao.getUserById(id)

    suspend fun login(identifier: String, password: String, role: UserRole): Result<UserEntity> {
        val cleanId = identifier.trim()
        if (cleanId.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your email/mobile and password."))
        }
        val user = dao.findUserForLogin(cleanId, role.name)
            ?: return Result.failure(IllegalArgumentException("No ${role.label} account found for '$cleanId'."))
        if (!user.isActive) {
            return Result.failure(IllegalStateException("This account is currently deactivated. Contact Institute Admin."))
        }
        if (user.passwordHash != PasswordHasher.hash(password)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again or reset password."))
        }
        saveSessionUserId(user.id)
        return Result.success(user)
    }

    suspend fun resetPassword(identifier: String, newPassword: String): Result<String> {
        val cleanId = identifier.trim()
        if (cleanId.isBlank() || newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Enter a valid account identifier and password (min 6 chars)."))
        }
        val user = dao.findUserByIdentifier(cleanId)
            ?: return Result.failure(IllegalArgumentException("No account registered with '$cleanId'."))
        dao.upsertUser(user.copy(passwordHash = PasswordHasher.hash(newPassword)))
        logAudit(user.fullName, user.role, "Password Reset", "Updated password for ${user.code}")
        return Result.success("Password updated for ${user.fullName} (${user.role}).")
    }

    suspend fun updateProfile(user: UserEntity, fullName: String, phone: String, bio: String): Result<UserEntity> {
        if (fullName.isBlank()) return Result.failure(IllegalArgumentException("Name cannot be empty."))
        val updated = user.copy(fullName = fullName.trim(), phone = phone.trim(), qualificationOrBio = bio.trim())
        dao.upsertUser(updated)
        logAudit(updated.fullName, updated.role, "Profile Updated", "Updated profile contact details")
        return Result.success(updated)
    }

    // User Management
    suspend fun saveUser(
        actor: UserEntity,
        existingId: String?,
        fullName: String,
        email: String,
        phone: String,
        role: UserRole,
        courseId: String,
        batchIdsCsv: String,
        linkedStudentId: String,
        bio: String,
        guardianName: String,
        initialPassword: String = "Prime@2026"
    ): Result<UserEntity> {
        if (fullName.isBlank() || email.isBlank() || phone.isBlank()) {
            return Result.failure(IllegalArgumentException("Name, email, and mobile number are required."))
        }
        val existing = existingId?.let { dao.getUserById(it) }
        val uid = existing?.id ?: "usr_${role.name.lowercase()}_${newShortId()}"
        val codePrefix = when (role) {
            UserRole.ADMIN -> "PI-ADM"
            UserRole.TEACHER -> "PI-FAC"
            UserRole.STUDENT -> "PI-2026"
            UserRole.PARENT -> "PI-PAR"
        }
        val code = existing?.code ?: "$codePrefix-${(100..999).random()}"
        val user = UserEntity(
            id = uid,
            code = code,
            fullName = fullName.trim(),
            email = email.trim(),
            phone = phone.trim(),
            passwordHash = existing?.passwordHash ?: PasswordHasher.hash(initialPassword),
            role = role.name,
            isActive = existing?.isActive ?: true,
            courseId = courseId,
            batchIdsCsv = batchIdsCsv,
            linkedStudentId = linkedStudentId,
            qualificationOrBio = bio.trim(),
            guardianName = guardianName.trim(),
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        dao.upsertUser(user)
        if (existing == null && role == UserRole.STUDENT && courseId.isNotBlank()) {
            createDefaultFeeForStudent(user.id, courseId, batchIdsCsv.split(",").firstOrNull().orEmpty())
        }
        logAudit(actor.fullName, actor.role, if (existing == null) "Created User" else "Updated User", "${user.fullName} (${user.role})")
        return Result.success(user)
    }

    suspend fun toggleUserActive(actor: UserEntity, target: UserEntity) {
        val updated = target.copy(isActive = !target.isActive)
        dao.upsertUser(updated)
        logAudit(
            actor.fullName,
            actor.role,
            if (updated.isActive) "Activated Account" else "Deactivated Account",
            "${updated.fullName} (${updated.code})"
        )
    }

    suspend fun importStudentsFromCsv(actor: UserEntity, csvText: String, defaultCourseId: String, defaultBatchId: String): Result<Int> {
        val lines = csvText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return Result.failure(IllegalArgumentException("CSV file is empty."))
        var count = 0
        lines.forEachIndexed { idx, line ->
            if (idx == 0 && line.lowercase().contains("name")) return@forEachIndexed
            val parts = line.split(",").map { it.trim() }
            if (parts.size >= 3) {
                val name = parts[0]
                val email = parts[1]
                val phone = parts[2]
                val courseId = parts.getOrNull(3)?.takeIf { it.isNotBlank() } ?: defaultCourseId
                val batchId = parts.getOrNull(4)?.takeIf { it.isNotBlank() } ?: defaultBatchId
                val guardian = parts.getOrNull(5).orEmpty()
                if (name.isNotBlank() && email.isNotBlank()) {
                    val uid = "usr_stu_${newShortId()}"
                    val user = UserEntity(
                        id = uid,
                        code = "PI-2026-${(200..999).random()}",
                        fullName = name,
                        email = email,
                        phone = phone,
                        passwordHash = PasswordHasher.hash("Prime@2026"),
                        role = UserRole.STUDENT.name,
                        isActive = true,
                        courseId = courseId,
                        batchIdsCsv = batchId,
                        guardianName = guardian
                    )
                    dao.upsertUser(user)
                    if (courseId.isNotBlank()) {
                        createDefaultFeeForStudent(uid, courseId, batchId)
                    }
                    count++
                }
            }
        }
        logAudit(actor.fullName, actor.role, "Bulk Student CSV Import", "Imported $count student records")
        return Result.success(count)
    }

    private suspend fun createDefaultFeeForStudent(studentId: String, courseId: String, batchId: String) {
        val feeId = "fee_${newShortId()}"
        val defaultAmount = when (courseId) {
            "crs_jee" -> 88000.0
            "crs_neet" -> 84000.0
            "crs_12_sci" -> 56000.0
            "crs_11_sci" -> 52000.0
            "crs_12_com" -> 46000.0
            "crs_11_com" -> 42000.0
            "crs_ca" -> 38000.0
            else -> 26000.0
        }
        dao.upsertFeeRecord(
            FeeRecordEntity(
                id = feeId,
                studentId = studentId,
                courseId = courseId,
                batchId = batchId,
                totalFee = defaultAmount,
                discount = 0.0,
                paidAmount = 0.0,
                installmentPlan = "2 Installments",
                dueDate = "2027-01-15",
                status = FeeStatus.PARTIAL.name
            )
        )
    }

    // Courses & Batches
    suspend fun saveCourse(actor: UserEntity, course: CourseEntity) {
        dao.upsertCourse(course)
        logAudit(actor.fullName, actor.role, "Saved Course", "${course.title} (${course.subjectsCsv})")
    }

    suspend fun saveBatch(actor: UserEntity, batch: BatchEntity) {
        dao.upsertBatch(batch)
        logAudit(actor.fullName, actor.role, "Saved Batch", "${batch.name} • ${batch.timing}")
    }

    // Questions & Exams
    suspend fun saveQuestion(actor: UserEntity, question: QuestionEntity) {
        dao.upsertQuestion(question)
        logAudit(actor.fullName, actor.role, "Saved Question", "${question.subject} • ${question.chapter} (${question.questionType})")
    }

    suspend fun importQuestionsFromCsv(actor: UserEntity, csvText: String): Result<Int> {
        val lines = csvText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return Result.failure(IllegalArgumentException("CSV file is empty."))
        var count = 0
        lines.forEachIndexed { idx, line ->
            if (idx == 0 && line.lowercase().contains("subject")) return@forEachIndexed
            val cols = line.split(",").map { it.trim() }
            if (cols.size >= 6) {
                val type = QuestionType.entries.firstOrNull { it.name.equals(cols[3], true) } ?: QuestionType.MCQ
                val diff = DifficultyLevel.entries.firstOrNull { it.name.equals(cols.getOrNull(4), true) } ?: DifficultyLevel.MEDIUM
                val q = QuestionEntity(
                    id = "q_${newShortId()}",
                    subject = cols[0],
                    chapter = cols[1],
                    topic = cols[2],
                    questionType = type.name,
                    difficulty = diff.name,
                    prompt = cols[5],
                    optionsPipe = cols.getOrNull(6).orEmpty(),
                    correctAnswer = cols.getOrNull(7).orEmpty(),
                    explanation = cols.getOrNull(8).orEmpty(),
                    marks = cols.getOrNull(9)?.toDoubleOrNull() ?: 4.0,
                    negativeMarks = cols.getOrNull(10)?.toDoubleOrNull() ?: 1.0
                )
                dao.upsertQuestion(q)
                count++
            }
        }
        logAudit(actor.fullName, actor.role, "Imported Questions CSV", "Added $count questions to bank")
        return Result.success(count)
    }

    suspend fun saveExam(actor: UserEntity, exam: ExamEntity) {
        dao.upsertExam(exam)
        logAudit(actor.fullName, actor.role, "Saved Exam", "${exam.title} (${exam.status})")
        dao.upsertNotification(
            NotificationEntity(
                id = "ntf_${newShortId()}",
                targetUserId = "ALL",
                targetRole = UserRole.STUDENT.name,
                title = "Exam Scheduled: ${exam.title}",
                message = "${exam.subject} exam on ${exam.examDate} (${exam.startTime}). Duration: ${exam.durationMinutes} min.",
                channel = "IN_APP,EMAIL"
            )
        )
    }

    suspend fun toggleExamPublishResults(actor: UserEntity, exam: ExamEntity) {
        val updated = exam.copy(resultsPublished = !exam.resultsPublished)
        dao.upsertExam(updated)
        logAudit(
            actor.fullName,
            actor.role,
            if (updated.resultsPublished) "Published Results" else "Withheld Results",
            exam.title
        )
        if (updated.resultsPublished) {
            dao.upsertNotification(
                NotificationEntity(
                    id = "ntf_${newShortId()}",
                    targetUserId = "ALL",
                    targetRole = UserRole.STUDENT.name,
                    title = "Results Released: ${exam.title}",
                    message = "Check your score, subject breakdown, and rank in the Results tab.",
                    channel = "IN_APP"
                )
            )
        }
    }

    suspend fun startOrResumeExamAttempt(exam: ExamEntity, student: UserEntity): ExamAttemptEntity {
        val existing = dao.getAttemptForStudent(exam.id, student.id)
        if (existing != null) return existing
        val newAttempt = ExamAttemptEntity(
            id = "att_${newShortId()}",
            examId = exam.id,
            studentId = student.id,
            batchId = exam.batchId,
            status = AttemptStatus.IN_PROGRESS.name,
            startedAt = System.currentTimeMillis(),
            submittedAt = 0L,
            autoMarks = 0.0,
            manualMarks = 0.0,
            totalScore = 0.0,
            maxScore = exam.totalMarks,
            correctCount = 0,
            incorrectCount = 0,
            unattemptedCount = exam.questionIdsCsv.split(",").count { it.isNotBlank() }
        )
        dao.upsertAttempt(newAttempt)
        return newAttempt
    }

    suspend fun saveExamAnswer(
        attemptId: String,
        questionId: String,
        selectedAnswer: String,
        isMarkedForReview: Boolean
    ) {
        val existing = dao.getAnswersForAttemptOnce(attemptId).firstOrNull { it.questionId == questionId }
        val answer = ExamAnswerEntity(
            id = existing?.id ?: "ans_${newShortId()}",
            attemptId = attemptId,
            questionId = questionId,
            selectedAnswer = selectedAnswer,
            isMarkedForReview = isMarkedForReview,
            isAutoChecked = existing?.isAutoChecked ?: false,
            marksAwarded = existing?.marksAwarded ?: 0.0,
            teacherRemark = existing?.teacherRemark ?: ""
        )
        dao.upsertAnswer(answer)
    }

    suspend fun submitExamAttempt(exam: ExamEntity, attempt: ExamAttemptEntity): ExamAttemptEntity {
        val allQuestions = dao.getAllQuestionsOnce().associateBy { it.id }
        val qIds = exam.questionIdsCsv.split(",").filter { it.isNotBlank() }
        val answersMap = dao.getAnswersForAttemptOnce(attempt.id).associateBy { it.questionId }

        var autoMarks = 0.0
        var correct = 0
        var incorrect = 0
        var unattempted = 0
        var hasSubjective = false

        qIds.forEach { qId ->
            val question = allQuestions[qId] ?: return@forEach
            val answer = answersMap[qId]
            val response = answer?.selectedAnswer?.trim().orEmpty()
            val qType = QuestionType.entries.firstOrNull { it.name == question.questionType } ?: QuestionType.MCQ

            if (response.isBlank()) {
                unattempted++
                if (answer != null) {
                    dao.upsertAnswer(answer.copy(isAutoChecked = qType.isObjective, marksAwarded = 0.0))
                }
            } else if (qType.isObjective) {
                val isCorrect = evaluateObjectiveAnswer(question, response, qType)
                val awarded = if (isCorrect) {
                    correct++
                    question.marks
                } else {
                    incorrect++
                    if (exam.negativeMarkingEnabled) -question.negativeMarks else 0.0
                }
                autoMarks += awarded
                if (answer != null) {
                    dao.upsertAnswer(answer.copy(isAutoChecked = true, marksAwarded = awarded))
                }
            } else {
                hasSubjective = true
                if (answer != null) {
                    dao.upsertAnswer(answer.copy(isAutoChecked = false, marksAwarded = 0.0))
                }
            }
        }

        val evaluatedAttempt = attempt.copy(
            status = if (hasSubjective) AttemptStatus.SUBMITTED.name else AttemptStatus.EVALUATED.name,
            submittedAt = System.currentTimeMillis(),
            autoMarks = autoMarks,
            totalScore = autoMarks + attempt.manualMarks,
            maxScore = qIds.sumOf { allQuestions[it]?.marks ?: 0.0 }.coerceAtLeast(exam.totalMarks),
            correctCount = correct,
            incorrectCount = incorrect,
            unattemptedCount = unattempted
        )
        dao.upsertAttempt(evaluatedAttempt)
        return evaluatedAttempt
    }

    fun evaluateObjectiveAnswer(question: QuestionEntity, response: String, type: QuestionType): Boolean {
        val expected = question.correctAnswer.trim()
        return when (type) {
            QuestionType.MCQ -> response.equals(expected, ignoreCase = true)
            QuestionType.TRUE_FALSE -> response.equals(expected, ignoreCase = true)
            QuestionType.FILL_BLANK -> response.equals(expected, ignoreCase = true)
            QuestionType.MSQ -> {
                val expSet = expected.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                val resSet = response.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                expSet == resSet
            }
            QuestionType.NUMERICAL -> {
                val expNum = expected.toDoubleOrNull()
                val resNum = response.toDoubleOrNull()
                if (expNum != null && resNum != null) abs(expNum - resNum) <= 0.01
                else response.equals(expected, ignoreCase = true)
            }
            else -> false
        }
    }

    suspend fun evaluateSubjectiveAnswer(
        actor: UserEntity,
        attempt: ExamAttemptEntity,
        answer: ExamAnswerEntity,
        marks: Double,
        remark: String
    ) {
        dao.upsertAnswer(answer.copy(marksAwarded = marks, teacherRemark = remark, isAutoChecked = false))
        val allAnswers = dao.getAnswersForAttemptOnce(attempt.id)
        val questions = dao.getAllQuestionsOnce().associateBy { it.id }
        var auto = 0.0
        var manual = 0.0
        allAnswers.forEach { ans ->
            val q = questions[ans.questionId]
            val type = QuestionType.entries.firstOrNull { it.name == q?.questionType } ?: QuestionType.MCQ
            if (type.isObjective) auto += ans.marksAwarded else manual += ans.marksAwarded
        }
        dao.upsertAttempt(
            attempt.copy(
                autoMarks = auto,
                manualMarks = manual,
                totalScore = auto + manual,
                status = AttemptStatus.EVALUATED.name
            )
        )
        logAudit(actor.fullName, actor.role, "Evaluated Subjective Answer", "Awarded $marks marks on attempt ${attempt.id}")
    }

    // Study Materials
    suspend fun saveStudyMaterial(actor: UserEntity, material: StudyMaterialEntity) {
        dao.upsertStudyMaterial(material)
        logAudit(actor.fullName, actor.role, "Saved Study Material", "${material.title} (${material.subject})")
        if (material.isPublished) {
            dao.upsertNotification(
                NotificationEntity(
                    id = "ntf_${newShortId()}",
                    targetUserId = "ALL",
                    targetRole = UserRole.STUDENT.name,
                    title = "New Study Note: ${material.subject}",
                    message = "${material.title} (${material.chapter}) uploaded by ${actor.fullName}.",
                    channel = "IN_APP"
                )
            )
        }
    }

    suspend fun toggleBookmark(material: StudyMaterialEntity) {
        dao.upsertStudyMaterial(material.copy(isBookmarked = !material.isBookmarked))
    }

    suspend fun recordMaterialDownload(material: StudyMaterialEntity) {
        dao.upsertStudyMaterial(material.copy(downloadCount = material.downloadCount + 1))
    }

    suspend fun deleteStudyMaterial(actor: UserEntity, material: StudyMaterialEntity) {
        dao.deleteStudyMaterial(material.id)
        logAudit(actor.fullName, actor.role, "Deleted Study Material", material.title)
    }

    // Assignments
    suspend fun saveAssignment(actor: UserEntity, assignment: AssignmentEntity) {
        dao.upsertAssignment(assignment)
        logAudit(actor.fullName, actor.role, "Created Assignment", "${assignment.title} due ${assignment.dueDate}")
        dao.upsertNotification(
            NotificationEntity(
                id = "ntf_${newShortId()}",
                targetUserId = "ALL",
                targetRole = UserRole.STUDENT.name,
                title = "New Assignment: ${assignment.subject}",
                message = "${assignment.title} • Due ${assignment.dueDate}.",
                channel = "IN_APP"
            )
        )
    }

    suspend fun submitAssignment(
        assignment: AssignmentEntity,
        student: UserEntity,
        answerText: String,
        attachmentName: String
    ) {
        val submission = AssignmentSubmissionEntity(
            id = "sub_${newShortId()}",
            assignmentId = assignment.id,
            studentId = student.id,
            studentName = student.fullName,
            answerText = answerText.trim(),
            attachmentName = attachmentName.ifBlank { "Student_Work_${student.code}.pdf" },
            status = SubmissionStatus.SUBMITTED.name,
            submittedAt = System.currentTimeMillis()
        )
        dao.upsertSubmission(submission)
    }

    suspend fun reviewSubmission(actor: UserEntity, submission: AssignmentSubmissionEntity, marks: Int, feedback: String) {
        dao.upsertSubmission(
            submission.copy(
                status = SubmissionStatus.REVIEWED.name,
                marksAwarded = marks,
                feedback = feedback.trim()
            )
        )
        logAudit(actor.fullName, actor.role, "Reviewed Assignment", "Graded ${submission.studentName}: $marks marks")
    }

    // Attendance
    suspend fun markAttendance(
        actor: UserEntity,
        date: String,
        batchId: String,
        courseId: String,
        studentId: String,
        status: AttendanceStatus,
        remark: String
    ) {
        val id = "attd_${date}_${batchId}_${studentId}"
        dao.upsertAttendance(
            AttendanceEntity(
                id = id,
                date = date,
                batchId = batchId,
                courseId = courseId,
                studentId = studentId,
                status = status.name,
                remark = remark,
                markedByTeacherId = actor.id
            )
        )
    }

    // Timetable & Calendar
    suspend fun saveTimetableSlot(actor: UserEntity, slot: TimetableSlotEntity) {
        dao.upsertTimetableSlot(slot)
        logAudit(actor.fullName, actor.role, "Updated Timetable", "${slot.subject} on ${slot.dateLabel} ${slot.startTime}")
    }

    suspend fun toggleSlotCancelled(actor: UserEntity, slot: TimetableSlotEntity) {
        val updated = slot.copy(isCancelled = !slot.isCancelled)
        dao.upsertTimetableSlot(updated)
        logAudit(actor.fullName, actor.role, if (updated.isCancelled) "Cancelled Class" else "Restored Class", updated.subject)
    }

    suspend fun saveCalendarEvent(actor: UserEntity, event: CalendarEventEntity) {
        dao.upsertCalendarEvent(event)
        logAudit(actor.fullName, actor.role, "Saved Calendar Event", "${event.title} (${event.date})")
    }

    // Fees & Payments
    suspend fun updateFeeConfiguration(actor: UserEntity, record: FeeRecordEntity, discount: Double, installmentPlan: String, dueDate: String) {
        val netFee = (record.totalFee - discount).coerceAtLeast(0.0)
        val status = when {
            record.paidAmount >= netFee -> FeeStatus.PAID.name
            else -> record.status
        }
        dao.upsertFeeRecord(record.copy(discount = discount, installmentPlan = installmentPlan, dueDate = dueDate, status = status))
        logAudit(actor.fullName, actor.role, "Updated Fee Plan", "Fee ${record.id} • Discount ₹$discount")
    }

    suspend fun recordPayment(
        actor: UserEntity,
        feeRecord: FeeRecordEntity,
        amount: Double,
        mode: PaymentMode,
        referenceId: String,
        gatewayVerified: Boolean
    ): Result<PaymentTransactionEntity> {
        if (amount <= 0.0) return Result.failure(IllegalArgumentException("Payment amount must be positive."))
        if (mode == PaymentMode.RAZORPAY_VERIFIED && !gatewayVerified) {
            return Result.failure(IllegalStateException("Online payment awaits server-side Razorpay webhook verification."))
        }
        val receiptNo = "RCPT-2026-${(1000..9999).random()}"
        val tx = PaymentTransactionEntity(
            id = "pay_${newShortId()}",
            feeRecordId = feeRecord.id,
            studentId = feeRecord.studentId,
            amount = amount,
            paymentMode = mode.name,
            receiptNo = receiptNo,
            referenceId = referenceId.ifBlank { "REF-${newShortId().uppercase()}" },
            verified = gatewayVerified,
            paidAt = System.currentTimeMillis(),
            recordedBy = actor.fullName
        )
        dao.upsertPaymentTransaction(tx)

        val newPaid = feeRecord.paidAmount + amount
        val netDue = (feeRecord.totalFee - feeRecord.discount).coerceAtLeast(0.0)
        val newStatus = if (newPaid >= netDue) FeeStatus.PAID.name else FeeStatus.PARTIAL.name
        dao.upsertFeeRecord(feeRecord.copy(paidAmount = newPaid, status = newStatus))
        logAudit(actor.fullName, actor.role, "Recorded Fee Payment", "Receipt $receiptNo • ₹${amount.toInt()} (${mode.label})")
        return Result.success(tx)
    }

    // Notices & Notifications
    suspend fun publishNotice(actor: UserEntity, notice: NoticeEntity, channelsCsv: String) {
        dao.upsertNotice(notice)
        dao.upsertNotification(
            NotificationEntity(
                id = "ntf_${newShortId()}",
                targetUserId = "ALL",
                targetRole = "ALL",
                title = notice.title,
                message = notice.description,
                channel = channelsCsv
            )
        )
        logAudit(actor.fullName, actor.role, "Published Notice", notice.title)
    }

    suspend fun markNotificationRead(notification: NotificationEntity) {
        dao.upsertNotification(notification.copy(isRead = true))
    }

    // Admissions
    suspend fun submitAdmission(
        studentName: String,
        parentName: String,
        mobile: String,
        email: String,
        dob: String,
        courseId: String,
        prevQual: String,
        address: String,
        guardianContact: String,
        notes: String
    ): Result<AdmissionEntity> {
        if (studentName.isBlank() || mobile.isBlank() || email.isBlank() || courseId.isBlank()) {
            return Result.failure(IllegalArgumentException("Please fill all mandatory admission fields."))
        }
        val app = AdmissionEntity(
            id = "adm_${newShortId()}",
            applicationNo = "APP-2026-${(500..999).random()}",
            studentName = studentName.trim(),
            parentName = parentName.trim(),
            mobile = mobile.trim(),
            email = email.trim(),
            dob = dob.trim(),
            courseId = courseId,
            previousQualification = prevQual.trim(),
            address = address.trim(),
            guardianContact = guardianContact.trim(),
            notes = notes.trim(),
            status = AdmissionStatus.PENDING.name
        )
        dao.upsertAdmission(app)
        return Result.success(app)
    }

    suspend fun approveAdmission(actor: UserEntity, admission: AdmissionEntity, batchId: String): Result<UserEntity> {
        val studentCode = "PI-2026-${(300..999).random()}"
        val updatedAdm = admission.copy(status = AdmissionStatus.APPROVED.name, generatedStudentCode = studentCode)
        dao.upsertAdmission(updatedAdm)

        val student = UserEntity(
            id = "usr_stu_${newShortId()}",
            code = studentCode,
            fullName = admission.studentName,
            email = admission.email,
            phone = admission.mobile,
            passwordHash = PasswordHasher.hash("Prime@2026"),
            role = UserRole.STUDENT.name,
            isActive = true,
            courseId = admission.courseId,
            batchIdsCsv = batchId,
            qualificationOrBio = admission.previousQualification,
            guardianName = admission.parentName
        )
        dao.upsertUser(student)
        createDefaultFeeForStudent(student.id, admission.courseId, batchId)
        dao.upsertNotification(
            NotificationEntity(
                id = "ntf_${newShortId()}",
                targetUserId = student.id,
                targetRole = UserRole.STUDENT.name,
                title = "Welcome to Prime Institute!",
                message = "Admission ${admission.applicationNo} approved. Student ID: $studentCode.",
                channel = "IN_APP,EMAIL"
            )
        )
        logAudit(actor.fullName, actor.role, "Approved Admission", "${admission.studentName} -> $studentCode")
        return Result.success(student)
    }

    suspend fun rejectAdmission(actor: UserEntity, admission: AdmissionEntity) {
        dao.upsertAdmission(admission.copy(status = AdmissionStatus.REJECTED.name))
        logAudit(actor.fullName, actor.role, "Declined Admission", "${admission.applicationNo} (${admission.studentName})")
    }

    // Settings
    suspend fun updateSettings(actor: UserEntity, settings: InstituteSettingsEntity) {
        dao.upsertSettings(settings)
        logAudit(actor.fullName, actor.role, "Updated Institute Settings", "Leaderboard=${settings.leaderboardEnabled}, Session=${settings.academicSession}")
    }

    suspend fun logAudit(actorName: String, actorRole: String, action: String, details: String) {
        dao.upsertAuditLog(
            AuditLogEntity(
                id = "log_${newShortId()}",
                actorName = actorName,
                actorRole = actorRole,
                action = action,
                details = details
            )
        )
    }

    private fun newShortId(): String = UUID.randomUUID().toString().take(8)
}
