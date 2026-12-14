package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AdmissionEntity
import com.example.data.model.AssignmentEntity
import com.example.data.model.AssignmentSubmissionEntity
import com.example.data.model.AttendanceEntity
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
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.StudyMaterialEntity
import com.example.data.model.TimetableSlotEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrimeDao {

    // Users
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE (LOWER(email) = LOWER(:identifier) OR phone = :identifier) AND role = :role LIMIT 1")
    suspend fun findUserForLogin(identifier: String, role: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:identifier) OR phone = :identifier LIMIT 1")
    suspend fun findUserByIdentifier(identifier: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    // Courses & Batches
    @Query("SELECT * FROM courses ORDER BY code ASC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourse(course: CourseEntity)

    @Query("SELECT * FROM batches ORDER BY name ASC")
    fun observeBatches(): Flow<List<BatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<BatchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBatch(batch: BatchEntity)

    // Question Bank & Exams
    @Query("SELECT * FROM questions ORDER BY subject ASC, chapter ASC")
    fun observeQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions")
    suspend fun getAllQuestionsOnce(): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestion(question: QuestionEntity)

    @Query("SELECT * FROM exams ORDER BY examDate ASC")
    fun observeExams(): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE id = :examId LIMIT 1")
    suspend fun getExamById(examId: String): ExamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(exams: List<ExamEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExam(exam: ExamEntity)

    @Query("SELECT * FROM exam_attempts ORDER BY submittedAt DESC")
    fun observeExamAttempts(): Flow<List<ExamAttemptEntity>>

    @Query("SELECT * FROM exam_attempts WHERE examId = :examId AND studentId = :studentId LIMIT 1")
    suspend fun getAttemptForStudent(examId: String, studentId: String): ExamAttemptEntity?

    @Query("SELECT * FROM exam_attempts WHERE examId = :examId")
    suspend fun getAttemptsForExam(examId: String): List<ExamAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempts(attempts: List<ExamAttemptEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttempt(attempt: ExamAttemptEntity)

    @Query("SELECT * FROM exam_answers WHERE attemptId = :attemptId")
    fun observeAnswersForAttempt(attemptId: String): Flow<List<ExamAnswerEntity>>

    @Query("SELECT * FROM exam_answers WHERE attemptId = :attemptId")
    suspend fun getAnswersForAttemptOnce(attemptId: String): List<ExamAnswerEntity>

    @Query("SELECT * FROM exam_answers")
    fun observeAllAnswers(): Flow<List<ExamAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswers(answers: List<ExamAnswerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnswer(answer: ExamAnswerEntity)

    // Study Materials
    @Query("SELECT * FROM study_materials ORDER BY createdAt DESC")
    fun observeStudyMaterials(): Flow<List<StudyMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyMaterials(materials: List<StudyMaterialEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyMaterial(material: StudyMaterialEntity)

    @Query("DELETE FROM study_materials WHERE id = :id")
    suspend fun deleteStudyMaterial(id: String)

    // Assignments & Submissions
    @Query("SELECT * FROM assignments ORDER BY dueDate ASC")
    fun observeAssignments(): Flow<List<AssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignments(assignments: List<AssignmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssignment(assignment: AssignmentEntity)

    @Query("SELECT * FROM assignment_submissions ORDER BY submittedAt DESC")
    fun observeSubmissions(): Flow<List<AssignmentSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmissions(submissions: List<AssignmentSubmissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubmission(submission: AssignmentSubmissionEntity)

    // Attendance
    @Query("SELECT * FROM attendance ORDER BY date DESC")
    fun observeAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(records: List<AttendanceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceEntity)

    // Timetable & Academic Calendar
    @Query("SELECT * FROM timetable_slots ORDER BY dateLabel ASC, startTime ASC")
    fun observeTimetable(): Flow<List<TimetableSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetable(slots: List<TimetableSlotEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimetableSlot(slot: TimetableSlotEntity)

    @Query("SELECT * FROM academic_calendar ORDER BY date ASC")
    fun observeCalendarEvents(): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarEvents(events: List<CalendarEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCalendarEvent(event: CalendarEventEntity)

    // Fees & Payments
    @Query("SELECT * FROM fee_records ORDER BY dueDate ASC")
    fun observeFeeRecords(): Flow<List<FeeRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeRecords(records: List<FeeRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeeRecord(record: FeeRecordEntity)

    @Query("SELECT * FROM payment_transactions ORDER BY paidAt DESC")
    fun observePaymentTransactions(): Flow<List<PaymentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentTransactions(transactions: List<PaymentTransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPaymentTransaction(transaction: PaymentTransactionEntity)

    // Notices & Notifications
    @Query("SELECT * FROM notices ORDER BY isPinned DESC, publishDate DESC")
    fun observeNotices(): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<NoticeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotice(notice: NoticeEntity)

    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(notification: NotificationEntity)

    // Admissions
    @Query("SELECT * FROM admissions ORDER BY submittedAt DESC")
    fun observeAdmissions(): Flow<List<AdmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmissions(admissions: List<AdmissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdmission(admission: AdmissionEntity)

    // Settings & Audit Logs
    @Query("SELECT * FROM institute_settings WHERE id = 'default' LIMIT 1")
    fun observeSettings(): Flow<InstituteSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: InstituteSettingsEntity)

    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 100")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAuditLog(log: AuditLogEntity)
}
