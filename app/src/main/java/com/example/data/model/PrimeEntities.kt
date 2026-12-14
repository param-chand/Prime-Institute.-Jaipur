package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val code: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val role: String,
    val isActive: Boolean = true,
    val courseId: String = "",
    val batchIdsCsv: String = "",
    val linkedStudentId: String = "",
    val qualificationOrBio: String = "",
    val guardianName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val code: String,
    val title: String,
    val description: String,
    val durationLabel: String,
    val subjectsCsv: String,
    val baseFee: Double,
    val isActive: Boolean = true
)

@Entity(tableName = "batches")
data class BatchEntity(
    @PrimaryKey val id: String,
    val name: String,
    val courseId: String,
    val timing: String,
    val room: String,
    val teacherId: String,
    val feeAmount: Double,
    val capacity: Int = 45
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val chapter: String,
    val topic: String,
    val questionType: String,
    val difficulty: String,
    val prompt: String,
    val optionsPipe: String,
    val correctAnswer: String,
    val explanation: String,
    val marks: Double,
    val negativeMarks: Double,
    val diagramCaption: String = ""
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey val id: String,
    val title: String,
    val courseId: String,
    val batchId: String,
    val subject: String,
    val examDate: String,
    val startTime: String,
    val endTime: String,
    val durationMinutes: Int,
    val totalMarks: Double,
    val passingMarks: Double,
    val negativeMarkingEnabled: Boolean,
    val instructions: String,
    val questionIdsCsv: String,
    val status: String,
    val resultsPublished: Boolean,
    val createdById: String
)

@Entity(tableName = "exam_attempts")
data class ExamAttemptEntity(
    @PrimaryKey val id: String,
    val examId: String,
    val studentId: String,
    val batchId: String,
    val status: String,
    val startedAt: Long,
    val submittedAt: Long,
    val autoMarks: Double,
    val manualMarks: Double,
    val totalScore: Double,
    val maxScore: Double,
    val correctCount: Int,
    val incorrectCount: Int,
    val unattemptedCount: Int,
    val markedForReviewCsv: String = ""
)

@Entity(tableName = "exam_answers")
data class ExamAnswerEntity(
    @PrimaryKey val id: String,
    val attemptId: String,
    val questionId: String,
    val selectedAnswer: String,
    val isMarkedForReview: Boolean = false,
    val isAutoChecked: Boolean = false,
    val marksAwarded: Double = 0.0,
    val teacherRemark: String = ""
)

@Entity(tableName = "study_materials")
data class StudyMaterialEntity(
    @PrimaryKey val id: String,
    val title: String,
    val courseId: String,
    val classLabel: String,
    val subject: String,
    val chapter: String,
    val topic: String,
    val materialType: String,
    val batchId: String,
    val contentSummary: String,
    val attachmentLabel: String,
    val isPublished: Boolean = true,
    val isBookmarked: Boolean = false,
    val downloadCount: Int = 0,
    val uploadedBy: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val courseId: String,
    val batchId: String,
    val subject: String,
    val chapter: String,
    val instructions: String,
    val referenceDocName: String,
    val dueDate: String,
    val maxMarks: Int,
    val teacherId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "assignment_submissions")
data class AssignmentSubmissionEntity(
    @PrimaryKey val id: String,
    val assignmentId: String,
    val studentId: String,
    val studentName: String,
    val answerText: String,
    val attachmentName: String,
    val status: String,
    val marksAwarded: Int = 0,
    val feedback: String = "",
    val submittedAt: Long = 0L
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey val id: String,
    val date: String,
    val batchId: String,
    val courseId: String,
    val studentId: String,
    val status: String,
    val remark: String = "",
    val markedByTeacherId: String = ""
)

@Entity(tableName = "timetable_slots")
data class TimetableSlotEntity(
    @PrimaryKey val id: String,
    val dayOfWeek: String,
    val dateLabel: String,
    val startTime: String,
    val endTime: String,
    val courseId: String,
    val batchId: String,
    val subject: String,
    val teacherId: String,
    val teacherName: String,
    val room: String,
    val meetingLink: String = "",
    val isLiveClass: Boolean = false,
    val recordedVideoUrl: String = "",
    val isCancelled: Boolean = false,
    val isRecurring: Boolean = true
)

@Entity(tableName = "academic_calendar")
data class CalendarEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val category: String,
    val courseId: String,
    val description: String
)

@Entity(tableName = "fee_records")
data class FeeRecordEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val courseId: String,
    val batchId: String,
    val totalFee: Double,
    val discount: Double,
    val paidAmount: Double,
    val installmentPlan: String,
    val dueDate: String,
    val status: String
)

@Entity(tableName = "payment_transactions")
data class PaymentTransactionEntity(
    @PrimaryKey val id: String,
    val feeRecordId: String,
    val studentId: String,
    val amount: Double,
    val paymentMode: String,
    val receiptNo: String,
    val referenceId: String,
    val verified: Boolean = true,
    val paidAt: Long = System.currentTimeMillis(),
    val recordedBy: String = ""
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val targetCourseId: String,
    val targetBatchId: String,
    val attachmentName: String = "",
    val isPinned: Boolean = false,
    val publishDate: String,
    val expiryDate: String,
    val createdBy: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val targetUserId: String,
    val targetRole: String,
    val title: String,
    val message: String,
    val channel: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admissions")
data class AdmissionEntity(
    @PrimaryKey val id: String,
    val applicationNo: String,
    val studentName: String,
    val parentName: String,
    val mobile: String,
    val email: String,
    val dob: String,
    val courseId: String,
    val previousQualification: String,
    val address: String,
    val guardianContact: String,
    val notes: String,
    val status: String,
    val generatedStudentCode: String = "",
    val submittedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "institute_settings")
data class InstituteSettingsEntity(
    @PrimaryKey val id: String = "default",
    val instituteName: String = "PRIME INSTITUTE",
    val tagline: String = "Learn Today. Lead Tomorrow.",
    val contactPhone: String = "+91 98104 22019",
    val contactEmail: String = "admissions@primeinstitute.edu.in",
    val address: String = "Academic Enclave, Sector 14, Knowledge Park, New Delhi",
    val academicSession: String = "2026–2027",
    val leaderboardEnabled: Boolean = true,
    val negativeMarkingDefault: Boolean = true,
    val razorpayKeyConfigured: Boolean = false,
    val emailAlertsEnabled: Boolean = true,
    val whatsappAlertsEnabled: Boolean = true
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
