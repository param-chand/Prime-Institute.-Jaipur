package com.example

import com.example.data.local.PasswordHasher
import com.example.data.local.PrimeDao
import com.example.data.model.AdmissionEntity
import com.example.data.model.AssignmentEntity
import com.example.data.model.AssignmentSubmissionEntity
import com.example.data.model.AttendanceEntity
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
import com.example.data.model.TimetableSlotEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.repository.PrimeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PrimeLogicUnitTest {

    private lateinit var fakeDao: InMemoryPrimeDao
    private lateinit var repo: PrimeRepository

    @Before
    fun setup() {
        fakeDao = InMemoryPrimeDao()
        repo = PrimeRepository(fakeDao, null)
    }

    @Test
    fun seededData_authenticatesAllRoles_andBlocksDeactivated() = runTest {
        repo.initialize()

        assertTrue(repo.login("admin@primeinstitute.edu.in", "Prime@2026", UserRole.ADMIN).isSuccess)
        assertTrue(repo.login("ananya.physics@primeinstitute.edu.in", "Prime@2026", UserRole.TEACHER).isSuccess)
        assertTrue(repo.login("aarav.sharma@student.prime.in", "Prime@2026", UserRole.STUDENT).isSuccess)
        assertTrue(repo.login("rajesh.parent@prime.in", "Prime@2026", UserRole.PARENT).isSuccess)

        val admin = repo.getUserById("usr_admin_1")!!
        val stu = repo.getUserById("usr_stu_1")!!
        repo.toggleUserActive(admin, stu)

        assertTrue(repo.login("aarav.sharma@student.prime.in", "Prime@2026", UserRole.STUDENT).isFailure)
    }

    @Test
    fun passwordReset_updatesHashAndAllowsNewLogin() = runTest {
        repo.initialize()
        val res = repo.resetPassword("9876500101", "NewPass@99")
        assertTrue(res.isSuccess)
        assertTrue(repo.login("9876500101", "NewPass@99", UserRole.STUDENT).isSuccess)
        assertFalse(repo.login("9876500101", "Prime@2026", UserRole.STUDENT).isSuccess)
    }

    @Test
    fun examEvaluation_autoGradesAllObjectiveTypes_andAppliesNegativeMarking() = runTest {
        repo.initialize()
        val student = repo.getUserById("usr_stu_3")!!
        val exam = fakeDao.getExamById("exm_jee_live")!!
        val attempt = repo.startOrResumeExamAttempt(exam, student)

        repo.saveExamAnswer(attempt.id, "q_phy_1", "1", false)       // +4
        repo.saveExamAnswer(attempt.id, "q_phy_2", "0,1", false)     // -1
        repo.saveExamAnswer(attempt.id, "q_phy_3", "False", false)   // +2
        repo.saveExamAnswer(attempt.id, "q_phy_4", "Denser", false)  // +2
        repo.saveExamAnswer(attempt.id, "q_phy_5", "40.0", false)    // +4
        repo.saveExamAnswer(attempt.id, "q_phy_6", "U = Q^2 / 2C", false)

        val evaluated = repo.submitExamAttempt(exam, attempt)
        assertEquals(11.0, evaluated.autoMarks, 0.001)
        assertEquals(4, evaluated.correctCount)
        assertEquals(1, evaluated.incorrectCount)
        assertEquals(1, evaluated.unattemptedCount)
    }

    @Test
    fun admissionApproval_andFeePayment_updatesDatabaseState() = runTest {
        repo.initialize()
        val admin = repo.getUserById("usr_admin_1")!!
        val app = repo.submitAdmission(
            "Meera Deshmukh", "Ramesh Deshmukh", "9890011223", "meera@example.com",
            "2009-08-14", "crs_ca", "Class 12 Commerce", "Pune", "9890011200", ""
        ).getOrThrow()

        val newStu = repo.approveAdmission(admin, app, "bat_ca_prime").getOrThrow()
        assertTrue(newStu.code.startsWith("PI-2026-"))

        val fee = repo.feesFlow.first().first { it.studentId == newStu.id }
        val payRes = repo.recordPayment(admin, fee, fee.totalFee, PaymentMode.RAZORPAY_VERIFIED, "pay_test", true)
        assertTrue(payRes.isSuccess)
        assertEquals(FeeStatus.PAID.name, repo.feesFlow.first().first { it.id == fee.id }.status)
    }

    @Test
    fun csvImport_parsesStudentsAndQuestions() = runTest {
        repo.initialize()
        val admin = repo.getUserById("usr_admin_1")!!
        val sCount = repo.importStudentsFromCsv(
            admin,
            "Name,Email,Phone,CourseId,BatchId,Guardian\nRhea Sen,rhea@prime.in,9811122233,crs_neet,bat_neet_med,Amit Sen",
            "crs_neet",
            "bat_neet_med"
        ).getOrThrow()
        assertEquals(1, sCount)

        val qCount = repo.importQuestionsFromCsv(
            admin,
            "Subject,Chapter,Topic,Type,Difficulty,Prompt,Options,Correct,Explanation,Marks,NegMarks\nChemistry,Atomic,Bohr,NUMERICAL,EASY,Ground state energy of H atom in eV,,-13.6,Standard value,4,0"
        ).getOrThrow()
        assertEquals(1, qCount)
        assertTrue(PasswordHasher.hash("Prime@2026").isNotBlank())
    }
}

private class InMemoryPrimeDao : PrimeDao {
    private val users = MutableStateFlow<List<UserEntity>>(emptyList())
    private val courses = MutableStateFlow<List<CourseEntity>>(emptyList())
    private val batches = MutableStateFlow<List<BatchEntity>>(emptyList())
    private val questions = MutableStateFlow<List<QuestionEntity>>(emptyList())
    private val exams = MutableStateFlow<List<ExamEntity>>(emptyList())
    private val attempts = MutableStateFlow<List<ExamAttemptEntity>>(emptyList())
    private val answers = MutableStateFlow<List<ExamAnswerEntity>>(emptyList())
    private val materials = MutableStateFlow<List<StudyMaterialEntity>>(emptyList())
    private val assignments = MutableStateFlow<List<AssignmentEntity>>(emptyList())
    private val submissions = MutableStateFlow<List<AssignmentSubmissionEntity>>(emptyList())
    private val attendance = MutableStateFlow<List<AttendanceEntity>>(emptyList())
    private val timetable = MutableStateFlow<List<TimetableSlotEntity>>(emptyList())
    private val calendar = MutableStateFlow<List<CalendarEventEntity>>(emptyList())
    private val fees = MutableStateFlow<List<FeeRecordEntity>>(emptyList())
    private val payments = MutableStateFlow<List<PaymentTransactionEntity>>(emptyList())
    private val notices = MutableStateFlow<List<NoticeEntity>>(emptyList())
    private val notifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
    private val admissions = MutableStateFlow<List<AdmissionEntity>>(emptyList())
    private val settings = MutableStateFlow<InstituteSettingsEntity?>(null)
    private val logs = MutableStateFlow<List<AuditLogEntity>>(emptyList())

    override fun observeAllUsers(): Flow<List<UserEntity>> = users
    override suspend fun getUserById(id: String): UserEntity? = users.value.firstOrNull { it.id == id }
    override suspend fun findUserForLogin(identifier: String, role: String): UserEntity? =
        users.value.firstOrNull { (it.email.equals(identifier, true) || it.phone == identifier) && it.role == role }
    override suspend fun findUserByIdentifier(identifier: String): UserEntity? =
        users.value.firstOrNull { it.email.equals(identifier, true) || it.phone == identifier }
    override suspend fun countUsers(): Int = users.value.size
    override suspend fun insertUsers(users: List<UserEntity>) { users.forEach { upsertUser(it) } }
    override suspend fun upsertUser(user: UserEntity) { users.value = users.value.filterNot { it.id == user.id } + user }
    override suspend fun updateUser(user: UserEntity) { upsertUser(user) }

    override fun observeCourses(): Flow<List<CourseEntity>> = courses
    override suspend fun insertCourses(courses: List<CourseEntity>) { courses.forEach { upsertCourse(it) } }
    override suspend fun upsertCourse(course: CourseEntity) { courses.value = courses.value.filterNot { it.id == course.id } + course }

    override fun observeBatches(): Flow<List<BatchEntity>> = batches
    override suspend fun insertBatches(batches: List<BatchEntity>) { batches.forEach { upsertBatch(it) } }
    override suspend fun upsertBatch(batch: BatchEntity) { batches.value = batches.value.filterNot { it.id == batch.id } + batch }

    override fun observeQuestions(): Flow<List<QuestionEntity>> = questions
    override suspend fun getAllQuestionsOnce(): List<QuestionEntity> = questions.value
    override suspend fun insertQuestions(questions: List<QuestionEntity>) { questions.forEach { upsertQuestion(it) } }
    override suspend fun upsertQuestion(question: QuestionEntity) { questions.value = questions.value.filterNot { it.id == question.id } + question }

    override fun observeExams(): Flow<List<ExamEntity>> = exams
    override suspend fun getExamById(examId: String): ExamEntity? = exams.value.firstOrNull { it.id == examId }
    override suspend fun insertExams(exams: List<ExamEntity>) { exams.forEach { upsertExam(it) } }
    override suspend fun upsertExam(exam: ExamEntity) { exams.value = exams.value.filterNot { it.id == exam.id } + exam }

    override fun observeExamAttempts(): Flow<List<ExamAttemptEntity>> = attempts
    override suspend fun getAttemptForStudent(examId: String, studentId: String): ExamAttemptEntity? =
        attempts.value.firstOrNull { it.examId == examId && it.studentId == studentId }
    override suspend fun getAttemptsForExam(examId: String): List<ExamAttemptEntity> =
        attempts.value.filter { it.examId == examId }
    override suspend fun insertAttempts(attempts: List<ExamAttemptEntity>) { attempts.forEach { upsertAttempt(it) } }
    override suspend fun upsertAttempt(attempt: ExamAttemptEntity) { attempts.value = attempts.value.filterNot { it.id == attempt.id } + attempt }

    override fun observeAnswersForAttempt(attemptId: String): Flow<List<ExamAnswerEntity>> =
        answers.map { list -> list.filter { it.attemptId == attemptId } }
    override suspend fun getAnswersForAttemptOnce(attemptId: String): List<ExamAnswerEntity> =
        answers.value.filter { it.attemptId == attemptId }
    override fun observeAllAnswers(): Flow<List<ExamAnswerEntity>> = answers
    override suspend fun insertAnswers(answers: List<ExamAnswerEntity>) { answers.forEach { upsertAnswer(it) } }
    override suspend fun upsertAnswer(answer: ExamAnswerEntity) { answers.value = answers.value.filterNot { it.id == answer.id } + answer }

    override fun observeStudyMaterials(): Flow<List<StudyMaterialEntity>> = materials
    override suspend fun insertStudyMaterials(materials: List<StudyMaterialEntity>) { materials.forEach { upsertStudyMaterial(it) } }
    override suspend fun upsertStudyMaterial(material: StudyMaterialEntity) { materials.value = materials.value.filterNot { it.id == material.id } + material }
    override suspend fun deleteStudyMaterial(id: String) { materials.value = materials.value.filterNot { it.id == id } }

    override fun observeAssignments(): Flow<List<AssignmentEntity>> = assignments
    override suspend fun insertAssignments(assignments: List<AssignmentEntity>) { assignments.forEach { upsertAssignment(it) } }
    override suspend fun upsertAssignment(assignment: AssignmentEntity) { assignments.value = assignments.value.filterNot { it.id == assignment.id } + assignment }

    override fun observeSubmissions(): Flow<List<AssignmentSubmissionEntity>> = submissions
    override suspend fun insertSubmissions(submissions: List<AssignmentSubmissionEntity>) { submissions.forEach { upsertSubmission(it) } }
    override suspend fun upsertSubmission(submission: AssignmentSubmissionEntity) { submissions.value = submissions.value.filterNot { it.id == submission.id } + submission }

    override fun observeAttendance(): Flow<List<AttendanceEntity>> = attendance
    override suspend fun insertAttendance(records: List<AttendanceEntity>) { records.forEach { upsertAttendance(it) } }
    override suspend fun upsertAttendance(record: AttendanceEntity) { attendance.value = attendance.value.filterNot { it.id == record.id } + record }

    override fun observeTimetable(): Flow<List<TimetableSlotEntity>> = timetable
    override suspend fun insertTimetable(slots: List<TimetableSlotEntity>) { slots.forEach { upsertTimetableSlot(it) } }
    override suspend fun upsertTimetableSlot(slot: TimetableSlotEntity) { timetable.value = timetable.value.filterNot { it.id == slot.id } + slot }

    override fun observeCalendarEvents(): Flow<List<CalendarEventEntity>> = calendar
    override suspend fun insertCalendarEvents(events: List<CalendarEventEntity>) { events.forEach { upsertCalendarEvent(it) } }
    override suspend fun upsertCalendarEvent(event: CalendarEventEntity) { calendar.value = calendar.value.filterNot { it.id == event.id } + event }

    override fun observeFeeRecords(): Flow<List<FeeRecordEntity>> = fees
    override suspend fun insertFeeRecords(records: List<FeeRecordEntity>) { records.forEach { upsertFeeRecord(it) } }
    override suspend fun upsertFeeRecord(record: FeeRecordEntity) { fees.value = fees.value.filterNot { it.id == record.id } + record }

    override fun observePaymentTransactions(): Flow<List<PaymentTransactionEntity>> = payments
    override suspend fun insertPaymentTransactions(transactions: List<PaymentTransactionEntity>) { transactions.forEach { upsertPaymentTransaction(it) } }
    override suspend fun upsertPaymentTransaction(transaction: PaymentTransactionEntity) { payments.value = payments.value.filterNot { it.id == transaction.id } + transaction }

    override fun observeNotices(): Flow<List<NoticeEntity>> = notices
    override suspend fun insertNotices(notices: List<NoticeEntity>) { notices.forEach { upsertNotice(it) } }
    override suspend fun upsertNotice(notice: NoticeEntity) { notices.value = notices.value.filterNot { it.id == notice.id } + notice }

    override fun observeNotifications(): Flow<List<NotificationEntity>> = notifications
    override suspend fun insertNotifications(notifications: List<NotificationEntity>) { notifications.forEach { upsertNotification(it) } }
    override suspend fun upsertNotification(notification: NotificationEntity) { notifications.value = notifications.value.filterNot { it.id == notification.id } + notification }

    override fun observeAdmissions(): Flow<List<AdmissionEntity>> = admissions
    override suspend fun insertAdmissions(admissions: List<AdmissionEntity>) { admissions.forEach { upsertAdmission(it) } }
    override suspend fun upsertAdmission(admission: AdmissionEntity) { admissions.value = admissions.value.filterNot { it.id == admission.id } + admission }

    override fun observeSettings(): Flow<InstituteSettingsEntity?> = settings
    override suspend fun upsertSettings(settings: InstituteSettingsEntity) { this.settings.value = settings }

    override fun observeAuditLogs(): Flow<List<AuditLogEntity>> = logs
    override suspend fun insertAuditLogs(logs: List<AuditLogEntity>) { logs.forEach { upsertAuditLog(it) } }
    override suspend fun upsertAuditLog(log: AuditLogEntity) { logs.value = logs.value.filterNot { it.id == log.id } + log }
}
