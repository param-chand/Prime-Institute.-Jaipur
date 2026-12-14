package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.PrimeBrandMark
import com.example.ui.components.StatusBadge
import com.example.ui.state.AppModule
import com.example.ui.state.PreAuthScreen
import com.example.ui.state.PrimeUiState
import com.example.ui.state.PrimeViewModel

private data class NavDest(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val module: AppModule?
)

@Composable
fun PrimeAppRoot(
    uiState: PrimeUiState,
    viewModel: PrimeViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.bannerMessage) {
        val msg = uiState.bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    if (!uiState.isReady) {
        Scaffold { pad ->
            Box(
                modifier = Modifier.fillMaxSize().padding(pad),
                contentAlignment = Alignment.Center
            ) {
                PrimeBrandMark()
            }
        }
        return
    }

    if (uiState.activeExamSession != null) {
        ExamPlayerScreen(
            session = uiState.activeExamSession,
            existingAnswers = uiState.answers,
            onSaveAnswer = viewModel::saveAnswer,
            onSubmitExam = viewModel::submitActiveExam,
            onExitWithoutSubmit = viewModel::exitExamWithoutSubmit
        )
        return
    }

    val currentUser = uiState.currentUser
    if (currentUser == null) {
        when (uiState.preAuthScreen) {
            PreAuthScreen.PUBLIC_PORTAL -> PublicPortalScreen(
                uiState = uiState,
                onOpenLogin = { viewModel.navigatePreAuth(PreAuthScreen.LOGIN) },
                onSubmitAdmission = viewModel::submitAdmission
            )
            PreAuthScreen.LOGIN -> AuthScreen(
                onBackToPublic = { viewModel.navigatePreAuth(PreAuthScreen.PUBLIC_PORTAL) },
                onLogin = viewModel::login,
                onResetPassword = viewModel::resetPassword
            )
        }
        return
    }

    val role = uiState.currentRole ?: UserRole.STUDENT
    var showingMoreHub by remember(currentUser.id) { mutableStateOf(false) }

    BackHandler(enabled = showingMoreHub || uiState.activeModule != AppModule.DASHBOARD) {
        if (showingMoreHub) {
            showingMoreHub = false
        } else {
            viewModel.navigateModule(AppModule.DASHBOARD)
        }
    }

    val navItems = remember(role) {
        when (role) {
            UserRole.ADMIN -> listOf(
                NavDest("dash", "Dashboard", Icons.Rounded.Dashboard, AppModule.DASHBOARD),
                NavDest("users", "Users", Icons.Rounded.Groups, AppModule.USERS),
                NavDest("courses", "Courses", Icons.Rounded.School, AppModule.COURSES_BATCHES),
                NavDest("exams", "Exams", Icons.Rounded.Quiz, AppModule.EXAMS),
                NavDest("more", "More", Icons.Rounded.Apps, null)
            )
            UserRole.TEACHER -> listOf(
                NavDest("dash", "Home", Icons.Rounded.Dashboard, AppModule.DASHBOARD),
                NavDest("exams", "Exams", Icons.Rounded.Quiz, AppModule.EXAMS),
                NavDest("att", "Attend", Icons.Rounded.EventAvailable, AppModule.ATTENDANCE_TIMETABLE),
                NavDest("notes", "Notes", Icons.Rounded.MenuBook, AppModule.STUDY_MATERIALS),
                NavDest("more", "More", Icons.Rounded.Apps, null)
            )
            UserRole.STUDENT -> listOf(
                NavDest("dash", "Home", Icons.Rounded.Dashboard, AppModule.DASHBOARD),
                NavDest("exams", "Exams", Icons.Rounded.Quiz, AppModule.EXAMS),
                NavDest("notes", "Notes", Icons.Rounded.MenuBook, AppModule.STUDY_MATERIALS),
                NavDest("att", "Schedule", Icons.Rounded.EventAvailable, AppModule.ATTENDANCE_TIMETABLE),
                NavDest("more", "All Apps", Icons.Rounded.Apps, null)
            )
            UserRole.PARENT -> listOf(
                NavDest("dash", "Child", Icons.Rounded.Dashboard, AppModule.DASHBOARD),
                NavDest("att", "Attend", Icons.Rounded.EventAvailable, AppModule.ATTENDANCE_TIMETABLE),
                NavDest("exams", "Results", Icons.Rounded.Quiz, AppModule.EXAMS),
                NavDest("fees", "Fees", Icons.Rounded.AccountBalanceWallet, AppModule.FEES),
                NavDest("more", "More", Icons.Rounded.Apps, null)
            )
        }
    }

    val unreadNotifs = uiState.notifications.count {
        !it.isRead && (it.targetUserId == "ALL" || it.targetUserId == currentUser.id || it.targetRole == role.name || it.targetRole == "ALL")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimeBrandMark(compact = true)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(text = role.label, tone = BadgeTone.GOLD)
                            IconButton(
                                onClick = {
                                    showingMoreHub = false
                                    viewModel.navigateModule(AppModule.NOTICES)
                                },
                                modifier = Modifier.testTag("top_notifications_button")
                            ) {
                                BadgedBox(badge = {
                                    if (unreadNotifs > 0) Badge { Text("$unreadNotifs") }
                                }) {
                                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications")
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        navItems.forEach { dest ->
                            val selected = if (dest.module == null) showingMoreHub else (!showingMoreHub && uiState.activeModule == dest.module)
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (dest.module == null) {
                                        showingMoreHub = true
                                    } else {
                                        showingMoreHub = false
                                        viewModel.navigateModule(dest.module)
                                    }
                                },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.key}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.padding(top = 8.dp))
                        navItems.forEach { dest ->
                            val selected = if (dest.module == null) showingMoreHub else (!showingMoreHub && uiState.activeModule == dest.module)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (dest.module == null) {
                                        showingMoreHub = true
                                    } else {
                                        showingMoreHub = false
                                        viewModel.navigateModule(dest.module)
                                    }
                                },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (showingMoreHub) {
                        ModuleDirectoryScreen(
                            role = role,
                            onSelectModule = { mod ->
                                showingMoreHub = false
                                viewModel.navigateModule(mod)
                            }
                        )
                    } else {
                        val isAdmin = role == UserRole.ADMIN
                        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
                        when (uiState.activeModule) {
                            AppModule.DASHBOARD -> when (role) {
                                UserRole.ADMIN -> AdminDashboardScreen(uiState, viewModel::navigateModule)
                                UserRole.TEACHER -> TeacherDashboardScreen(uiState, viewModel::navigateModule)
                                UserRole.STUDENT -> StudentDashboardScreen(uiState, viewModel::navigateModule)
                                UserRole.PARENT -> ParentDashboardScreen(uiState, viewModel::navigateModule)
                            }
                            AppModule.USERS -> UserManagementScreen(
                                uiState = uiState,
                                onSaveUser = viewModel::saveUser,
                                onToggleActive = viewModel::toggleUserActive,
                                onImportCsv = viewModel::importStudentsCsv
                            )
                            AppModule.COURSES_BATCHES -> CourseBatchScreen(
                                uiState = uiState,
                                canEdit = isAdmin,
                                onSaveCourse = viewModel::saveCourse,
                                onSaveBatch = viewModel::saveBatch
                            )
                            AppModule.EXAMS -> ExamModuleScreen(
                                uiState = uiState,
                                onStartExam = viewModel::startExam,
                                onSaveExam = viewModel::saveExam,
                                onTogglePublishResults = viewModel::togglePublishResults,
                                onSaveQuestion = viewModel::saveQuestion,
                                onImportQuestionsCsv = viewModel::importQuestionsCsv,
                                onEvaluateSubjective = viewModel::evaluateSubjectiveAnswer
                            )
                            AppModule.STUDY_MATERIALS -> StudyMaterialScreen(
                                uiState = uiState,
                                onSaveMaterial = viewModel::saveStudyMaterial,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onRecordDownload = viewModel::recordDownload,
                                onDeleteMaterial = viewModel::deleteMaterial
                            )
                            AppModule.ASSIGNMENTS -> AssignmentScreen(
                                uiState = uiState,
                                onSaveAssignment = viewModel::saveAssignment,
                                onSubmitAssignment = viewModel::submitAssignment,
                                onReviewSubmission = viewModel::reviewSubmission
                            )
                            AppModule.ATTENDANCE_TIMETABLE -> AttendanceTimetableScreen(
                                uiState = uiState,
                                onMarkAttendance = viewModel::markAttendance,
                                onSaveSlot = viewModel::saveTimetableSlot,
                                onToggleCancelSlot = viewModel::toggleSlotCancelled
                            )
                            AppModule.CALENDAR -> AcademicCalendarScreen(
                                uiState = uiState,
                                canEdit = isAdmin,
                                onSaveEvent = viewModel::saveCalendarEvent
                            )
                            AppModule.LIVE_CLASSES -> LiveClassesScreen(uiState = uiState)
                            AppModule.FEES -> FeesFinanceScreen(
                                uiState = uiState,
                                onUpdateFeePlan = viewModel::updateFeeConfiguration,
                                onRecordPayment = viewModel::recordPayment
                            )
                            AppModule.NOTICES -> NoticeNotificationScreen(
                                uiState = uiState,
                                canPublish = isStaff,
                                onPublishNotice = viewModel::publishNotice,
                                onMarkNotificationRead = viewModel::markNotificationRead
                            )
                            AppModule.ANALYTICS_RANK -> AnalyticsLeaderboardScreen(uiState = uiState)
                            AppModule.ADMISSIONS -> AdmissionsManagementScreen(
                                uiState = uiState,
                                onApprove = viewModel::approveAdmission,
                                onReject = viewModel::rejectAdmission
                            )
                            AppModule.REPORTS -> ReportsExportScreen(
                                buildReportCsv = viewModel::buildReportCsv,
                                onExported = viewModel::showBanner
                            )
                            AppModule.SETTINGS -> AdminSettingsAuditScreen(
                                uiState = uiState,
                                onUpdateSettings = viewModel::updateSettings
                            )
                            AppModule.PROFILE -> ProfileScreen(
                                user = currentUser,
                                onUpdateProfile = viewModel::updateProfile,
                                onLogout = viewModel::logout
                            )
                        }
                    }
                }
            }
        }
    }
}
