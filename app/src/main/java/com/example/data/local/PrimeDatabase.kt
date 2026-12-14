package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        UserEntity::class,
        CourseEntity::class,
        BatchEntity::class,
        QuestionEntity::class,
        ExamEntity::class,
        ExamAttemptEntity::class,
        ExamAnswerEntity::class,
        StudyMaterialEntity::class,
        AssignmentEntity::class,
        AssignmentSubmissionEntity::class,
        AttendanceEntity::class,
        TimetableSlotEntity::class,
        CalendarEventEntity::class,
        FeeRecordEntity::class,
        PaymentTransactionEntity::class,
        NoticeEntity::class,
        NotificationEntity::class,
        AdmissionEntity::class,
        InstituteSettingsEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PrimeDatabase : RoomDatabase() {
    abstract fun primeDao(): PrimeDao

    companion object {
        @Volatile
        private var INSTANCE: PrimeDatabase? = null

        fun getInstance(context: Context): PrimeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PrimeDatabase::class.java,
                    "prime_institute.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
