package com.example.data.local

import com.example.data.model.AdmissionEntity
import com.example.data.model.AdmissionStatus
import com.example.data.model.AssignmentEntity
import com.example.data.model.AssignmentSubmissionEntity
import com.example.data.model.AttemptStatus
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuditLogEntity
import com.example.data.model.BatchEntity
import com.example.data.model.CalendarCategory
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
import com.example.data.model.MaterialType
import com.example.data.model.NoticeCategory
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
import java.security.MessageDigest

object PasswordHasher {
    fun hash(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

object DatabaseSeeder {
    suspend fun seedIfEmpty(dao: PrimeDao) {
        if (dao.countUsers() > 0) return
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val defaultPass = PasswordHasher.hash("Prime@2026")

        // 1. Settings
        dao.upsertSettings(InstituteSettingsEntity())

        // 2. Courses (A through H)
        val courses = listOf(
            CourseEntity(
                id = "crs_11_com", code = "A", title = "Class 11th Commerce",
                description = "Foundational board and conceptual mastery in Accounting, Business, and Economics.",
                durationLabel = "12 Months",
                subjectsCsv = "Accountancy,Business Studies,Economics,Applied Mathematics",
                baseFee = 42000.0
            ),
            CourseEntity(
                id = "crs_12_com", code = "B", title = "Class 12th Commerce",
                description = "Board excellence program with case-study workshops and weekly mock evaluations.",
                durationLabel = "12 Months",
                subjectsCsv = "Accountancy,Business Studies,Economics,English Core",
                baseFee = 46000.0
            ),
            CourseEntity(
                id = "crs_11_sci", code = "C", title = "Class 11th Science",
                description = "Strong conceptual groundwork across core PCMB streams for boards and competitive readiness.",
                durationLabel = "12 Months",
                subjectsCsv = "Physics,Chemistry,Mathematics,Biology",
                baseFee = 52000.0
            ),
            CourseEntity(
                id = "crs_12_sci", code = "D", title = "Class 12th Science",
                description = "Intensive NCERT + Board + entrance integrated curriculum with lab problem clinics.",
                durationLabel = "12 Months",
                subjectsCsv = "Physics,Chemistry,Mathematics,Biology",
                baseFee = 56000.0
            ),
            CourseEntity(
                id = "crs_jee", code = "E", title = "IIT-JEE Preparation",
                description = "Rigorous JEE Main & Advanced problem solving, rank booster tests, and doubt mentorship.",
                durationLabel = "24 Months",
                subjectsCsv = "Physics,Chemistry,Mathematics",
                baseFee = 88000.0
            ),
            CourseEntity(
                id = "crs_neet", code = "F", title = "NEET Preparation",
                description = "NCERT line-by-line mastery, clinical assertion-reasoning drills, and full NTA mocks.",
                durationLabel = "24 Months",
                subjectsCsv = "Physics,Chemistry,Biology",
                baseFee = 84000.0
            ),
            CourseEntity(
                id = "crs_ca", code = "G", title = "CA Foundation",
                description = "ICAI pattern preparation covering accounting principles, mercantile laws, and quantitative aptitude.",
                durationLabel = "9 Months",
                subjectsCsv = "Accounting,Business Laws,Quantitative Aptitude,Business Economics",
                baseFee = 38000.0
            ),
            CourseEntity(
                id = "crs_cuet", code = "H", title = "CUET Preparation",
                description = "Targeted domain subject speed drills, language comprehension, and General Test mastery.",
                durationLabel = "6 Months",
                subjectsCsv = "General Test,English,Domain Accountancy,Domain Physics",
                baseFee = 26000.0
            )
        )
        dao.insertCourses(courses)

        // 3. Users (Admin, Teachers, Students, Parents)
        val users = listOf(
            UserEntity(
                id = "usr_admin_1", code = "PI-ADM-001",
                fullName = "Dr. Vikramaditya Rao",
                email = "admin@primeinstitute.edu.in", phone = "9810422019",
                passwordHash = defaultPass, role = UserRole.ADMIN.name,
                qualificationOrBio = "Director & Academic Dean • 18+ Years EdTech & Coaching Leadership",
                createdAt = now - 60 * dayMs
            ),
            UserEntity(
                id = "usr_tch_1", code = "PI-FAC-101",
                fullName = "Prof. Ananya Deshmukh",
                email = "ananya.physics@primeinstitute.edu.in", phone = "9820114401",
                passwordHash = defaultPass, role = UserRole.TEACHER.name,
                courseId = "crs_jee", batchIdsCsv = "bat_jee_alpha,bat_12_sci",
                qualificationOrBio = "M.Tech IIT Delhi • Senior Physics Mentor (12 yrs exp)",
                createdAt = now - 45 * dayMs
            ),
            UserEntity(
                id = "usr_tch_2", code = "PI-FAC-102",
                fullName = "CA Siddharth Kulkarni",
                email = "siddharth.ca@primeinstitute.edu.in", phone = "9820114402",
                passwordHash = defaultPass, role = UserRole.TEACHER.name,
                courseId = "crs_ca", batchIdsCsv = "bat_ca_prime,bat_12_com",
                qualificationOrBio = "FCA, B.Com (Hons) • Accountancy & Corporate Law Faculty",
                createdAt = now - 40 * dayMs
            ),
            UserEntity(
                id = "usr_tch_3", code = "PI-FAC-103",
                fullName = "Dr. Meenakshi Iyer",
                email = "meenakshi.bio@primeinstitute.edu.in", phone = "9820114403",
                passwordHash = defaultPass, role = UserRole.TEACHER.name,
                courseId = "crs_neet", batchIdsCsv = "bat_neet_med,bat_11_sci",
                qualificationOrBio = "Ph.D. Life Sciences • NEET Biology Head (10 yrs exp)",
                createdAt = now - 35 * dayMs
            ),
            UserEntity(
                id = "usr_stu_1", code = "PI-2026-101",
                fullName = "Aarav Sharma",
                email = "aarav.sharma@student.prime.in", phone = "9876500101",
                passwordHash = defaultPass, role = UserRole.STUDENT.name,
                courseId = "crs_jee", batchIdsCsv = "bat_jee_alpha",
                qualificationOrBio = "Class 12 • Target IIT-JEE 2027",
                guardianName = "Rajesh Sharma",
                createdAt = now - 15 * dayMs
            ),
            UserEntity(
                id = "usr_stu_2", code = "PI-2026-102",
                fullName = "Diya Verma",
                email = "diya.verma@student.prime.in", phone = "9876500102",
                passwordHash = defaultPass, role = UserRole.STUDENT.name,
                courseId = "crs_jee", batchIdsCsv = "bat_jee_alpha",
                qualificationOrBio = "Class 12 • JEE Physics & Calculus Scholar",
                guardianName = "Sunita Verma",
                createdAt = now - 10 * dayMs
            ),
            UserEntity(
                id = "usr_stu_3", code = "PI-2026-103",
                fullName = "Kabir Malhotra",
                email = "kabir.malhotra@student.prime.in", phone = "9876500103",
                passwordHash = defaultPass, role = UserRole.STUDENT.name,
                courseId = "crs_ca", batchIdsCsv = "bat_ca_prime",
                qualificationOrBio = "CA Foundation • Evening Merit Batch",
                guardianName = "Neeraj Malhotra",
                createdAt = now - 5 * dayMs
            ),
            UserEntity(
                id = "usr_stu_4", code = "PI-2026-104",
                fullName = "Ishita Nair",
                email = "ishita.nair@student.prime.in", phone = "9876500104",
                passwordHash = defaultPass, role = UserRole.STUDENT.name,
                courseId = "crs_neet", batchIdsCsv = "bat_neet_med",
                qualificationOrBio = "NEET Target 2027 • Biology Merit Cohort",
                guardianName = "Prakash Nair",
                createdAt = now - 3 * dayMs
            ),
            UserEntity(
                id = "usr_par_1", code = "PI-PAR-101",
                fullName = "Rajesh Sharma",
                email = "rajesh.parent@prime.in", phone = "9811100201",
                passwordHash = defaultPass, role = UserRole.PARENT.name,
                linkedStudentId = "usr_stu_1",
                qualificationOrBio = "Parent of Aarav Sharma (PI-2026-101)",
                createdAt = now - 14 * dayMs
            )
        )
        dao.insertUsers(users)

        // 4. Batches
        val batches = listOf(
            BatchEntity("bat_jee_alpha", "JEE Morning Alpha", "crs_jee", "07:30 AM – 10:30 AM", "Lecture Hall 201", "usr_tch_1", 88000.0, 45),
            BatchEntity("bat_12_sci", "12th Science Elite", "crs_12_sci", "04:00 PM – 06:30 PM", "Hall 104", "usr_tch_1", 56000.0, 40),
            BatchEntity("bat_neet_med", "NEET Medicos Batch", "crs_neet", "08:00 AM – 11:00 AM", "Bio Lab Wing 3", "usr_tch_3", 84000.0, 45),
            BatchEntity("bat_11_sci", "11th Science Foundation", "crs_11_sci", "03:30 PM – 05:30 PM", "Hall 102", "usr_tch_3", 52000.0, 40),
            BatchEntity("bat_ca_prime", "CA Foundation Merit", "crs_ca", "05:00 PM – 07:30 PM", "Commerce Studio B", "usr_tch_2", 38000.0, 50),
            BatchEntity("bat_12_com", "12th Commerce Honors", "crs_12_com", "02:30 PM – 04:45 PM", "Commerce Studio A", "usr_tch_2", 46000.0, 45)
        )
        dao.insertBatches(batches)

        // 5. Question Bank (Covers all 7 types!)
        val questions = listOf(
            QuestionEntity(
                id = "q_phy_1", subject = "Physics", chapter = "Electrostatics", topic = "Gauss's Law",
                questionType = QuestionType.MCQ.name, difficulty = DifficultyLevel.MEDIUM.name,
                prompt = "A point charge +q is placed at the center of a cube of side a. What is the electric flux passing through one face of the cube?",
                optionsPipe = "q / ε₀|q / 6ε₀|q / 4ε₀|6q / ε₀",
                correctAnswer = "1",
                explanation = "By Gauss's Law total flux is q/ε₀; symmetry distributes it equally across 6 faces -> q/6ε₀.",
                marks = 4.0, negativeMarks = 1.0, diagramCaption = "Fig 1.1: Symmetric Cubic Gaussian Surface"
            ),
            QuestionEntity(
                id = "q_phy_2", subject = "Physics", chapter = "Rotational Motion", topic = "Moment of Inertia",
                questionType = QuestionType.MSQ.name, difficulty = DifficultyLevel.HARD.name,
                prompt = "Which of the following statements hold true for a solid uniform sphere rolling without slipping down an inclined plane?",
                optionsPipe = "Static friction does zero work|Total mechanical energy is conserved|Linear acceleration is g sinθ|Rotational KE is 2/5 of translational KE",
                correctAnswer = "0,1,3",
                explanation = "Pure rolling has zero instantaneous velocity at contact point, so static friction does zero work and mechanical energy is conserved. K²/R² = 2/5.",
                marks = 4.0, negativeMarks = 1.0
            ),
            QuestionEntity(
                id = "q_phy_3", subject = "Physics", chapter = "Current Electricity", topic = "Ohm's Law",
                questionType = QuestionType.TRUE_FALSE.name, difficulty = DifficultyLevel.EASY.name,
                prompt = "Drift velocity of free electrons in a metallic conductor increases when temperature rises at constant applied voltage.",
                optionsPipe = "True|False",
                correctAnswer = "False",
                explanation = "Higher temperature increases lattice collisions, lowering relaxation time τ and thus reducing drift velocity.",
                marks = 2.0, negativeMarks = 0.5
            ),
            QuestionEntity(
                id = "q_phy_4", subject = "Physics", chapter = "Optics", topic = "Snell's Law",
                questionType = QuestionType.FILL_BLANK.name, difficulty = DifficultyLevel.EASY.name,
                prompt = "The phenomenon responsible for total internal reflection inside optical fibers requires light to travel from a ______ medium to a rarer medium.",
                optionsPipe = "",
                correctAnswer = "denser",
                explanation = "TIR occurs only when light propagates from an optically denser medium toward a rarer medium at an angle exceeding the critical angle.",
                marks = 2.0, negativeMarks = 0.0
            ),
            QuestionEntity(
                id = "q_phy_5", subject = "Physics", chapter = "Kinematics", topic = "Projectile Motion",
                questionType = QuestionType.NUMERICAL.name, difficulty = DifficultyLevel.MEDIUM.name,
                prompt = "A projectile is launched at 45° with speed 20 m/s (take g = 10 m/s²). Calculate its maximum horizontal range in meters.",
                optionsPipe = "",
                correctAnswer = "40",
                explanation = "R = u² sin(2θ) / g = 400 * sin(90°) / 10 = 40 m.",
                marks = 4.0, negativeMarks = 0.0
            ),
            QuestionEntity(
                id = "q_phy_6", subject = "Physics", chapter = "Electrostatics", topic = "Capacitors",
                questionType = QuestionType.SHORT_ANSWER.name, difficulty = DifficultyLevel.MEDIUM.name,
                prompt = "Explain briefly what happens to the energy stored in an isolated charged parallel-plate capacitor when a dielectric slab (K > 1) is inserted.",
                optionsPipe = "",
                correctAnswer = "Charge Q remains constant while capacitance increases by factor K, so stored energy U = Q²/(2C) decreases by factor 1/K.",
                explanation = "Work is done by the electric field pulling the dielectric slab inward, reducing electrostatic potential energy.",
                marks = 3.0, negativeMarks = 0.0
            ),
            QuestionEntity(
                id = "q_phy_7", subject = "Physics", chapter = "Electromagnetism", topic = "Faraday's Law",
                questionType = QuestionType.LONG_ANSWER.name, difficulty = DifficultyLevel.HARD.name,
                prompt = "Derive the expression for motional EMF induced across a conducting rod of length L moving with uniform velocity v perpendicular to a uniform magnetic field B, and state Lenz's Law.",
                optionsPipe = "",
                correctAnswer = "EMF = B*L*v derived from magnetic Lorentz force F=qvB balanced by qE, integrated over length L. Lenz's law states induced current opposes the change in magnetic flux.",
                explanation = "Full derivation requires magnetic force balance, potential difference V = E*L = B*L*v, and energy conservation interpretation.",
                marks = 5.0, negativeMarks = 0.0
            ),
            QuestionEntity(
                id = "q_ca_1", subject = "Accounting", chapter = "Partnership", topic = "Goodwill Valuation",
                questionType = QuestionType.MCQ.name, difficulty = DifficultyLevel.EASY.name,
                prompt = "Under Super Profit Method, Goodwill is calculated as:",
                optionsPipe = "Super Profit × Number of Years' Purchase|Average Profit × Capital Employed|Normal Profit − Actual Profit|Net Assets ÷ Capitalization Rate",
                correctAnswer = "0",
                explanation = "Goodwill = Super Profit × Number of years' purchase.",
                marks = 4.0, negativeMarks = 1.0
            )
        )
        dao.insertQuestions(questions)

        // 6. Exams
        val exams = listOf(
            ExamEntity(
                id = "exm_jee_live",
                title = "JEE Physics Full-Spectrum Assessment #04",
                courseId = "crs_jee", batchId = "bat_jee_alpha", subject = "Physics",
                examDate = "2026-12-13", startTime = "09:00 AM", endTime = "12:00 PM",
                durationMinutes = 45, totalMarks = 24.0, passingMarks = 10.0,
                negativeMarkingEnabled = true,
                instructions = "Attempt all 7 questions spanning MCQ, MSQ, True/False, Fill in the Blanks, Numerical, and Subjective types. Negative marking (-1) applies to wrong MCQ/MSQ responses. Answers auto-save continuously.",
                questionIdsCsv = "q_phy_1,q_phy_2,q_phy_3,q_phy_4,q_phy_5,q_phy_6,q_phy_7",
                status = ExamStatus.LIVE.name,
                resultsPublished = true,
                createdById = "usr_tch_1"
            ),
            ExamEntity(
                id = "exm_jee_past",
                title = "Electrostatics & Mechanics Unit Test #03",
                courseId = "crs_jee", batchId = "bat_jee_alpha", subject = "Physics",
                examDate = "2026-12-06", startTime = "10:00 AM", endTime = "11:00 AM",
                durationMinutes = 30, totalMarks = 14.0, passingMarks = 6.0,
                negativeMarkingEnabled = true,
                instructions = "Objective & Numerical diagnostic test covering Electrostatics and Kinematics.",
                questionIdsCsv = "q_phy_1,q_phy_2,q_phy_3,q_phy_5",
                status = ExamStatus.COMPLETED.name,
                resultsPublished = true,
                createdById = "usr_tch_1"
            ),
            ExamEntity(
                id = "exm_ca_upcoming",
                title = "CA Foundation Accounting Mock #02",
                courseId = "crs_ca", batchId = "bat_ca_prime", subject = "Accounting",
                examDate = "2026-12-20", startTime = "05:00 PM", endTime = "06:30 PM",
                durationMinutes = 60, totalMarks = 4.0, passingMarks = 2.0,
                negativeMarkingEnabled = true,
                instructions = "ICAI pattern objective mock test.",
                questionIdsCsv = "q_ca_1",
                status = ExamStatus.UPCOMING.name,
                resultsPublished = false,
                createdById = "usr_tch_2"
            )
        )
        dao.insertExams(exams)

        // 7. Seeded Exam Attempts & Answers (for Leaderboard, Analytics, and Parent/Student History)
        dao.insertAttempts(
            listOf(
                ExamAttemptEntity(
                    id = "att_1", examId = "exm_jee_past", studentId = "usr_stu_2", batchId = "bat_jee_alpha",
                    status = AttemptStatus.EVALUATED.name, startedAt = now - 7 * dayMs, submittedAt = now - 7 * dayMs + 1500_000L,
                    autoMarks = 13.0, manualMarks = 0.0, totalScore = 13.0, maxScore = 14.0,
                    correctCount = 4, incorrectCount = 0, unattemptedCount = 0
                ),
                ExamAttemptEntity(
                    id = "att_2", examId = "exm_jee_past", studentId = "usr_stu_1", batchId = "bat_jee_alpha",
                    status = AttemptStatus.EVALUATED.name, startedAt = now - 7 * dayMs, submittedAt = now - 7 * dayMs + 1650_000L,
                    autoMarks = 11.5, manualMarks = 0.0, totalScore = 11.5, maxScore = 14.0,
                    correctCount = 3, incorrectCount = 1, unattemptedCount = 0
                )
            )
        )
        dao.insertAnswers(
            listOf(
                ExamAnswerEntity("ans_1", "att_2", "q_phy_1", "1", false, true, 4.0, ""),
                ExamAnswerEntity("ans_2", "att_2", "q_phy_2", "0,1,3", false, true, 4.0, ""),
                ExamAnswerEntity("ans_3", "att_2", "q_phy_3", "True", false, true, -0.5, ""),
                ExamAnswerEntity("ans_4", "att_2", "q_phy_5", "40", false, true, 4.0, "")
            )
        )

        // 8. Study Materials
        dao.insertStudyMaterials(
            listOf(
                StudyMaterialEntity(
                    id = "mat_1", title = "Gauss's Law & Flux Master Compendium",
                    courseId = "crs_jee", classLabel = "Class 12 / Target", subject = "Physics",
                    chapter = "Electrostatics", topic = "Gauss's Law Applications",
                    materialType = MaterialType.PDF_NOTES.name, batchId = "bat_jee_alpha",
                    contentSummary = "Complete derivations for spherical shells, infinite sheets, and cylindrical charge distributions with 18 JEE Advanced illustrations.",
                    attachmentLabel = "Electrostatics_Gauss_Notes.pdf",
                    isPublished = true, isBookmarked = true, downloadCount = 42,
                    uploadedBy = "Prof. Ananya Deshmukh", createdAt = now - 5 * dayMs
                ),
                StudyMaterialEntity(
                    id = "mat_2", title = "Rotational Dynamics Formula & Moment Sheet",
                    courseId = "crs_jee", classLabel = "Class 11 / Target", subject = "Physics",
                    chapter = "Rotational Motion", topic = "Moment of Inertia Table",
                    materialType = MaterialType.FORMULA_SHEET.name, batchId = "bat_jee_alpha",
                    contentSummary = "Quick-revision sheet covering parallel & perpendicular axis theorems, rolling friction constraints, and angular momentum conservation.",
                    attachmentLabel = "Rotational_Formulas_v2.pdf",
                    isPublished = true, isBookmarked = false, downloadCount = 67,
                    uploadedBy = "Prof. Ananya Deshmukh", createdAt = now - 3 * dayMs
                ),
                StudyMaterialEntity(
                    id = "mat_3", title = "CA Partnership Goodwill Handwritten Digest",
                    courseId = "crs_ca", classLabel = "CA Foundation", subject = "Accounting",
                    chapter = "Partnership", topic = "Valuation Methods",
                    materialType = MaterialType.HANDWRITTEN.name, batchId = "bat_ca_prime",
                    contentSummary = "Annotated ledger formats for Average Profit, Super Profit, and Capitalization methods.",
                    attachmentLabel = "CA_Partnership_Handwritten.pdf",
                    isPublished = true, isBookmarked = false, downloadCount = 29,
                    uploadedBy = "CA Siddharth Kulkarni", createdAt = now - 2 * dayMs
                ),
                StudyMaterialEntity(
                    id = "mat_4", title = "NCERT Human Physiology High-Yield PYQs",
                    courseId = "crs_neet", classLabel = "NEET Target", subject = "Biology",
                    chapter = "Human Physiology", topic = "Cardiac Cycle & ECG",
                    materialType = MaterialType.PREVIOUS_PAPER.name, batchId = "bat_neet_med",
                    contentSummary = "Last 12 years NEET assertion-reasoning and diagram-based questions with line-by-line NCERT page references.",
                    attachmentLabel = "NEET_Physiology_PYQ_Bank.pdf",
                    isPublished = true, isBookmarked = true, downloadCount = 53,
                    uploadedBy = "Dr. Meenakshi Iyer", createdAt = now - 1 * dayMs
                )
            )
        )

        // 9. Assignments & Submissions
        dao.insertAssignments(
            listOf(
                AssignmentEntity(
                    id = "asg_1", title = "Electrostatics Problem Set #05",
                    courseId = "crs_jee", batchId = "bat_jee_alpha",
                    subject = "Physics", chapter = "Electrostatics",
                    instructions = "Solve problems 1–12 from the attached sheet. Show full vector integration steps for continuous charge rings.",
                    referenceDocName = "JEE_Electrostatics_DPP_05.pdf",
                    dueDate = "2026-12-18", maxMarks = 30, teacherId = "usr_tch_1",
                    createdAt = now - 2 * dayMs
                ),
                AssignmentEntity(
                    id = "asg_2", title = "Partnership Reconstitution Journal Entries",
                    courseId = "crs_ca", batchId = "bat_ca_prime",
                    subject = "Accounting", chapter = "Partnership",
                    instructions = "Prepare Revaluation A/c and Partners' Capital A/c for Q3 and Q4.",
                    referenceDocName = "CA_Reconstitution_Worksheet.pdf",
                    dueDate = "2026-12-19", maxMarks = 25, teacherId = "usr_tch_2",
                    createdAt = now - 1 * dayMs
                )
            )
        )
        dao.insertSubmissions(
            listOf(
                AssignmentSubmissionEntity(
                    id = "sub_1", assignmentId = "asg_1", studentId = "usr_stu_2",
                    studentName = "Diya Verma",
                    answerText = "Completed all 12 vector integration solutions with Gauss surface sketches.",
                    attachmentName = "Diya_Electrostatics_DPP05.pdf",
                    status = SubmissionStatus.REVIEWED.name,
                    marksAwarded = 28, feedback = "Exemplary clarity in Question 9 radial field derivation.",
                    submittedAt = now - dayMs
                ),
                AssignmentSubmissionEntity(
                    id = "sub_2", assignmentId = "asg_1", studentId = "usr_stu_1",
                    studentName = "Aarav Sharma",
                    answerText = "Solved Q1 to Q10; attached scanned workbook for verification.",
                    attachmentName = "Aarav_DPP05_Work.pdf",
                    status = SubmissionStatus.SUBMITTED.name,
                    marksAwarded = 0, feedback = "",
                    submittedAt = now - 6 * 3600_000L
                )
            )
        )

        // 10. Attendance
        dao.insertAttendance(
            listOf(
                AttendanceEntity("attd_1", "2026-12-13", "bat_jee_alpha", "crs_jee", "usr_stu_1", AttendanceStatus.PRESENT.name, "On time", "usr_tch_1"),
                AttendanceEntity("attd_2", "2026-12-13", "bat_jee_alpha", "crs_jee", "usr_stu_2", AttendanceStatus.PRESENT.name, "On time", "usr_tch_1"),
                AttendanceEntity("attd_3", "2026-12-12", "bat_jee_alpha", "crs_jee", "usr_stu_1", AttendanceStatus.PRESENT.name, "", "usr_tch_1"),
                AttendanceEntity("attd_4", "2026-12-12", "bat_jee_alpha", "crs_jee", "usr_stu_2", AttendanceStatus.LATE.name, "10 mins late", "usr_tch_1"),
                AttendanceEntity("attd_5", "2026-12-11", "bat_jee_alpha", "crs_jee", "usr_stu_1", AttendanceStatus.ABSENT.name, "Medical leave", "usr_tch_1"),
                AttendanceEntity("attd_6", "2026-12-11", "bat_jee_alpha", "crs_jee", "usr_stu_2", AttendanceStatus.PRESENT.name, "", "usr_tch_1"),
                AttendanceEntity("attd_7", "2026-12-13", "bat_ca_prime", "crs_ca", "usr_stu_3", AttendanceStatus.PRESENT.name, "", "usr_tch_2"),
                AttendanceEntity("attd_8", "2026-12-13", "bat_neet_med", "crs_neet", "usr_stu_4", AttendanceStatus.PRESENT.name, "", "usr_tch_3")
            )
        )

        // 11. Timetable & Live Classes
        dao.insertTimetable(
            listOf(
                TimetableSlotEntity(
                    id = "tt_1", dayOfWeek = "Today", dateLabel = "2026-12-13",
                    startTime = "07:30 AM", endTime = "09:00 AM",
                    courseId = "crs_jee", batchId = "bat_jee_alpha",
                    subject = "Physics • Rotational Dynamics",
                    teacherId = "usr_tch_1", teacherName = "Prof. Ananya Deshmukh",
                    room = "Lecture Hall 201",
                    meetingLink = "https://meet.google.com/prime-jee-phy",
                    isLiveClass = true,
                    recordedVideoUrl = "https://primeinstitute.edu.in/lectures/rotational-dynamics-12"
                ),
                TimetableSlotEntity(
                    id = "tt_2", dayOfWeek = "Today", dateLabel = "2026-12-13",
                    startTime = "09:15 AM", endTime = "10:45 AM",
                    courseId = "crs_jee", batchId = "bat_jee_alpha",
                    subject = "Mathematics • Definite Integration",
                    teacherId = "usr_tch_1", teacherName = "Prof. Ananya Deshmukh",
                    room = "Lecture Hall 201",
                    meetingLink = "https://meet.google.com/prime-jee-math",
                    isLiveClass = false,
                    recordedVideoUrl = "https://primeinstitute.edu.in/lectures/calculus-part-4"
                ),
                TimetableSlotEntity(
                    id = "tt_3", dayOfWeek = "Tomorrow", dateLabel = "2026-12-14",
                    startTime = "05:00 PM", endTime = "06:45 PM",
                    courseId = "crs_ca", batchId = "bat_ca_prime",
                    subject = "Accounting • Partnership Valuation",
                    teacherId = "usr_tch_2", teacherName = "CA Siddharth Kulkarni",
                    room = "Commerce Studio B",
                    meetingLink = "https://meet.google.com/prime-ca-acc",
                    isLiveClass = true
                ),
                TimetableSlotEntity(
                    id = "tt_4", dayOfWeek = "Tomorrow", dateLabel = "2026-12-14",
                    startTime = "08:00 AM", endTime = "10:00 AM",
                    courseId = "crs_neet", batchId = "bat_neet_med",
                    subject = "Biology • Human Physiology",
                    teacherId = "usr_tch_3", teacherName = "Dr. Meenakshi Iyer",
                    room = "Bio Lab Wing 3",
                    meetingLink = "https://meet.google.com/prime-neet-bio",
                    isLiveClass = true
                )
            )
        )

        // 12. Academic Calendar
        dao.insertCalendarEvents(
            listOf(
                CalendarEventEntity("cal_1", "JEE Physics Assessment #04", "2026-12-13", CalendarCategory.MOCK_TEST.name, "crs_jee", "Full syllabus diagnostic test for JEE Alpha"),
                CalendarEventEntity("cal_2", "Electrostatics DPP #05 Deadline", "2026-12-18", CalendarCategory.DEADLINE.name, "crs_jee", "Submit PDF/image solutions before 11:59 PM"),
                CalendarEventEntity("cal_3", "CA Foundation Accounting Mock #02", "2026-12-20", CalendarCategory.MOCK_TEST.name, "crs_ca", "ICAI objective pattern 60-min evaluation"),
                CalendarEventEntity("cal_4", "Winter Academic Review & PTM", "2026-12-24", CalendarCategory.EVENT.name, "", "Parent-Teacher performance review across all batches"),
                CalendarEventEntity("cal_5", "Winter Break Holiday", "2026-12-25", CalendarCategory.HOLIDAY.name, "", "Institute closed for Winter Holiday"),
                CalendarEventEntity("cal_6", "All-India NEET Grand Mock Test", "2027-01-04", CalendarCategory.BOARD_EXAM.name, "crs_neet", "Full 720-mark NTA pattern mock exam")
            )
        )

        // 13. Fees & Transactions
        dao.insertFeeRecords(
            listOf(
                FeeRecordEntity("fee_1", "usr_stu_1", "crs_jee", "bat_jee_alpha", 88000.0, 8000.0, 50000.0, "2 Installments", "2026-12-28", FeeStatus.PARTIAL.name),
                FeeRecordEntity("fee_2", "usr_stu_2", "crs_jee", "bat_jee_alpha", 88000.0, 12000.0, 76000.0, "Full Payment", "2026-12-01", FeeStatus.PAID.name),
                FeeRecordEntity("fee_3", "usr_stu_3", "crs_ca", "bat_ca_prime", 38000.0, 2000.0, 18000.0, "2 Installments", "2026-12-10", FeeStatus.OVERDUE.name),
                FeeRecordEntity("fee_4", "usr_stu_4", "crs_neet", "bat_neet_med", 84000.0, 4000.0, 40000.0, "Quarterly", "2026-12-30", FeeStatus.PARTIAL.name)
            )
        )
        dao.insertPaymentTransactions(
            listOf(
                PaymentTransactionEntity("pay_1", "fee_1", "usr_stu_1", 50000.0, PaymentMode.RAZORPAY_VERIFIED.name, "RCPT-2026-8841", "pay_Rzp90281AA", true, now - 15 * dayMs, "Razorpay Webhook"),
                PaymentTransactionEntity("pay_2", "fee_2", "usr_stu_2", 76000.0, PaymentMode.UPI.name, "RCPT-2026-8790", "UPI/442198012", true, now - 10 * dayMs, "Dr. Vikramaditya Rao"),
                PaymentTransactionEntity("pay_3", "fee_3", "usr_stu_3", 18000.0, PaymentMode.CASH.name, "RCPT-2026-8902", "CASH-CTR-12", true, now - 5 * dayMs, "Dr. Vikramaditya Rao"),
                PaymentTransactionEntity("pay_4", "fee_4", "usr_stu_4", 40000.0, PaymentMode.BANK_TRANSFER.name, "RCPT-2026-8915", "NEFT-882104", true, now - 3 * dayMs, "Dr. Vikramaditya Rao")
            )
        )

        // 14. Notices & Notifications
        dao.insertNotices(
            listOf(
                NoticeEntity(
                    id = "not_1",
                    title = "JEE & NEET Rank Booster Test Series Schedule",
                    description = "Weekly proctored online & offline mock tests begin every Sunday at 9:00 AM. Admit passes and instructions are visible in Online Exams.",
                    category = NoticeCategory.EXAM.name,
                    targetCourseId = "", targetBatchId = "",
                    attachmentName = "Test_Series_Schedule_2026.pdf",
                    isPinned = true, publishDate = "2026-12-12", expiryDate = "2027-01-31",
                    createdBy = "Dr. Vikramaditya Rao"
                ),
                NoticeEntity(
                    id = "not_2",
                    title = "Parent-Teacher Academic Review on Dec 24",
                    description = "Individual progress sheets, attendance logs, and mock rank trajectories will be shared with parents.",
                    category = NoticeCategory.ACADEMIC.name,
                    targetCourseId = "", targetBatchId = "",
                    isPinned = false, publishDate = "2026-12-11", expiryDate = "2026-12-25",
                    createdBy = "Academic Office"
                ),
                NoticeEntity(
                    id = "not_3",
                    title = "New CUET 2027 Crash Batch Registrations Open",
                    description = "Admissions are now open for CUET General Test + Domain cohorts starting January 5.",
                    category = NoticeCategory.ADMISSION.name,
                    targetCourseId = "crs_cuet", targetBatchId = "",
                    isPinned = false, publishDate = "2026-12-10", expiryDate = "2027-01-10",
                    createdBy = "Admissions Desk"
                )
            )
        )

        dao.insertNotifications(
            listOf(
                NotificationEntity("ntf_1", "ALL", UserRole.STUDENT.name, "Live Assessment Open", "JEE Physics Full-Spectrum Assessment #04 is now live in Online Exams.", "IN_APP", false, now - 2 * 3600_000L),
                NotificationEntity("ntf_2", "usr_stu_1", UserRole.STUDENT.name, "New Study Material Uploaded", "Prof. Ananya Deshmukh uploaded Gauss's Law & Flux Master Compendium.", "IN_APP,EMAIL", false, now - 5 * 3600_000L),
                NotificationEntity("ntf_3", "usr_par_1", UserRole.PARENT.name, "Fee Installment Reminder", "Second installment of ₹30,000 for Aarav Sharma is due on 2026-12-28.", "IN_APP,WHATSAPP", false, now - 10 * 3600_000L),
                NotificationEntity("ntf_4", "usr_par_1", UserRole.PARENT.name, "Attendance Update", "Aarav Sharma was marked Present for today's JEE Morning Alpha session.", "IN_APP", true, now - 12 * 3600_000L)
            )
        )

        // 15. Admissions
        dao.insertAdmissions(
            listOf(
                AdmissionEntity(
                    id = "adm_1", applicationNo = "APP-2026-409",
                    studentName = "Rohan Deshpande", parentName = "Sanjay Deshpande",
                    mobile = "9822334455", email = "rohan.d@example.com", dob = "2009-04-18",
                    courseId = "crs_12_sci", previousQualification = "Class 11 Science (92.4%)",
                    address = "42 Shivaji Nagar, Pune", guardianContact = "9822334400",
                    notes = "Interested in evening Physics & Math doubt clinics.",
                    status = AdmissionStatus.PENDING.name, submittedAt = now - 8 * 3600_000L
                ),
                AdmissionEntity(
                    id = "adm_2", applicationNo = "APP-2026-408",
                    studentName = "Anika Bansal", parentName = "Meera Bansal",
                    mobile = "9811223344", email = "anika.b@example.com", dob = "2008-11-02",
                    courseId = "crs_ca", previousQualification = "Class 12 Commerce (94.0%)",
                    address = "18 Model Town, Delhi", guardianContact = "9811223399",
                    notes = "Applying for CA Foundation Merit Batch.",
                    status = AdmissionStatus.PENDING.name, submittedAt = now - 20 * 3600_000L
                )
            )
        )

        // 16. Audit Logs
        dao.insertAuditLogs(
            listOf(
                AuditLogEntity("log_1", "Dr. Vikramaditya Rao", "ADMIN", "Published Exam Results", "Released results for Electrostatics & Mechanics Unit Test #03", now - 48 * 3600_000L),
                AuditLogEntity("log_2", "Prof. Ananya Deshmukh", "TEACHER", "Uploaded Study Notes", "Published Gauss's Law & Flux Master Compendium to JEE Morning Alpha", now - 24 * 3600_000L),
                AuditLogEntity("log_3", "Dr. Vikramaditya Rao", "ADMIN", "Verified Fee Payment", "Confirmed payment receipt RCPT-2026-8841 via Razorpay Webhook", now - 12 * 3600_000L)
            )
        )
    }
}
