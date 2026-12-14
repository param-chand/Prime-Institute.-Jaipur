package com.example.data.model

enum class UserRole(val label: String) {
    ADMIN("Super Admin"),
    TEACHER("Faculty"),
    STUDENT("Student"),
    PARENT("Parent")
}

enum class QuestionType(val label: String, val isObjective: Boolean) {
    MCQ("Multiple Choice (MCQ)", true),
    MSQ("Multiple Select (MSQ)", true),
    TRUE_FALSE("True / False", true),
    FILL_BLANK("Fill in the Blanks", true),
    NUMERICAL("Numerical", true),
    SHORT_ANSWER("Short Answer", false),
    LONG_ANSWER("Long Answer", false)
}

enum class DifficultyLevel(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

enum class ExamStatus(val label: String) {
    UPCOMING("Upcoming"),
    LIVE("Live Now"),
    COMPLETED("Completed")
}

enum class AttemptStatus(val label: String) {
    IN_PROGRESS("In Progress"),
    SUBMITTED("Pending Evaluation"),
    EVALUATED("Evaluated")
}

enum class MaterialType(val label: String) {
    PDF_NOTES("PDF Notes"),
    HANDWRITTEN("Handwritten Notes"),
    WORKSHEET("Practice Worksheet"),
    PREVIOUS_PAPER("Previous Year Paper"),
    FORMULA_SHEET("Formula Sheet"),
    STUDY_GUIDE("Study Guide")
}

enum class SubmissionStatus(val label: String) {
    PENDING("Pending"),
    SUBMITTED("Submitted"),
    LATE("Late"),
    REVIEWED("Reviewed")
}

enum class AttendanceStatus(val label: String) {
    PRESENT("Present"),
    ABSENT("Absent"),
    LATE("Late")
}

enum class CalendarCategory(val label: String) {
    EXAM("Examination"),
    UNIT_TEST("Unit Test"),
    MOCK_TEST("Mock Test"),
    BOARD_EXAM("Board Exam"),
    DEADLINE("Assignment Due"),
    HOLIDAY("Holiday"),
    EVENT("Academic Event")
}

enum class FeeStatus(val label: String) {
    PAID("Paid"),
    PARTIAL("Partial"),
    OVERDUE("Overdue")
}

enum class PaymentMode(val label: String) {
    CASH("Cash / Counter"),
    UPI("UPI Transfer"),
    BANK_TRANSFER("NEFT / Bank"),
    RAZORPAY_VERIFIED("Razorpay Verified")
}

enum class NoticeCategory(val label: String) {
    EXAM("Exam Notice"),
    HOLIDAY("Holiday"),
    ADMISSION("Admission"),
    BATCH("New Batch"),
    ACADEMIC("Academic"),
    EVENT("Events")
}

enum class AdmissionStatus(val label: String) {
    PENDING("Under Review"),
    APPROVED("Approved"),
    REJECTED("Declined")
}
