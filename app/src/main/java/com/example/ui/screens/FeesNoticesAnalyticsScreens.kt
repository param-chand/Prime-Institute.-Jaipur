package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdmissionEntity
import com.example.data.model.AdmissionStatus
import com.example.data.model.FeeRecordEntity
import com.example.data.model.FeeStatus
import com.example.data.model.InstituteSettingsEntity
import com.example.data.model.NoticeCategory
import com.example.data.model.NoticeEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PaymentMode
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.UserRole
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BadgeTone
import com.example.ui.components.BarChartCard
import com.example.ui.components.FilterChipRow
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PrimeCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.MutedGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange
import java.util.UUID

@Composable
fun FeesFinanceScreen(
    uiState: PrimeUiState,
    onUpdateFeePlan: (FeeRecordEntity, Double, String, String) -> Unit,
    onRecordPayment: (FeeRecordEntity, Double, PaymentMode, String, Boolean) -> Unit
) {
    val role = uiState.currentRole ?: UserRole.STUDENT
    val isAdmin = role == UserRole.ADMIN
    val student = if (role == UserRole.PARENT) uiState.linkedStudent else uiState.currentUser
    val userMap = uiState.users.associateBy { it.id }
    val courseMap = uiState.courses.associateBy { it.id }

    val records = if (isAdmin) uiState.feeRecords else uiState.feeRecords.filter { it.studentId == student?.id }
    val transactions = if (isAdmin) uiState.payments else uiState.payments.filter { it.studentId == student?.id }

    var payTarget by remember { mutableStateOf<FeeRecordEntity?>(null) }
    var receiptTx by remember { mutableStateOf<PaymentTransactionEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Fees & Payment Ledger", subtitle = "Course fee plans, installments, verified receipts & overdue tracking")
        }
        items(records, key = { it.id }) { fee ->
            val netFee = (fee.totalFee - fee.discount).coerceAtLeast(0.0)
            val balance = (netFee - fee.paidAmount).coerceAtLeast(0.0)
            val stuName = userMap[fee.studentId]?.fullName ?: "Student"
            val crsName = courseMap[fee.courseId]?.title ?: fee.courseId
            val tone = when (fee.status) {
                FeeStatus.PAID.name -> BadgeTone.SUCCESS
                FeeStatus.OVERDUE.name -> BadgeTone.ERROR
                else -> BadgeTone.WARNING
            }
            PrimeCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stuName, style = MaterialTheme.typography.titleMedium)
                        Text("$crsName • ${fee.installmentPlan}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusBadge(text = fee.status, tone = tone)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Net Fee: ₹${netFee.toInt()} (Discount ₹${fee.discount.toInt()}) • Paid: ₹${fee.paidAmount.toInt()} • Balance: ₹${balance.toInt()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalBlue
                )
                Text("Due Date: ${fee.dueDate}", style = MaterialTheme.typography.bodySmall)
                if (balance > 0.0 && (isAdmin || role == UserRole.STUDENT || role == UserRole.PARENT)) {
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { payTarget = fee }) {
                        Text(if (isAdmin) "Record / Manage Payment" else "Pay Installment Online")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Payment Receipts (${transactions.size})", style = MaterialTheme.typography.titleMedium)
        }
        items(transactions, key = { it.id }) { tx ->
            PrimeCard(onClick = { receiptTx = tx }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(tx.receiptNo, style = MaterialTheme.typography.titleSmall)
                        Text("${userMap[tx.studentId]?.fullName ?: "Scholar"} • ${tx.paymentMode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("₹${tx.amount.toInt()}", style = MaterialTheme.typography.titleMedium, color = SuccessGreen)
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = "View receipt", tint = RoyalBlue)
                    }
                }
            }
        }
    }

    if (payTarget != null) {
        val fee = payTarget!!
        val netFee = (fee.totalFee - fee.discount).coerceAtLeast(0.0)
        val balance = (netFee - fee.paidAmount).coerceAtLeast(0.0)
        var amount by remember { mutableStateOf(balance.toInt().toString()) }
        var mode by remember { mutableStateOf(if (isAdmin) PaymentMode.CASH else PaymentMode.RAZORPAY_VERIFIED) }
        var refId by remember { mutableStateOf("") }
        var webhookVerified by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { payTarget = null },
            title = { Text("Record Fee Payment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Remaining Balance: ₹${balance.toInt()}", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (₹)") })
                    FilterChipRow(
                        items = PaymentMode.entries,
                        selected = mode,
                        labelProvider = { it.label },
                        onSelect = { mode = it }
                    )
                    OutlinedTextField(value = refId, onValueChange = { refId = it }, label = { Text("Transaction / Razorpay Ref ID") })
                    if (mode == PaymentMode.RAZORPAY_VERIFIED) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = webhookVerified, onCheckedChange = { webhookVerified = it })
                            Text("Server-side Razorpay signature & webhook verified", style = MaterialTheme.typography.bodySmall)
                        }
                        if (!uiState.settings.razorpayKeyConfigured) {
                            Text("Note: Configure RAZORPAY_KEY_ID in Admin Settings for live gateway checkout.", style = MaterialTheme.typography.labelSmall, color = WarningOrange)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRecordPayment(fee, amount.toDoubleOrNull() ?: 0.0, mode, refId, webhookVerified)
                    payTarget = null
                }) { Text("Confirm Payment") }
            },
            dismissButton = { TextButton(onClick = { payTarget = null }) { Text("Cancel") } }
        )
    }

    if (receiptTx != null) {
        val tx = receiptTx!!
        AlertDialog(
            onDismissRequest = { receiptTx = null },
            title = { Text("Official Fee Receipt") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(uiState.settings.instituteName, style = MaterialTheme.typography.titleMedium)
                    Text("Receipt No: ${tx.receiptNo}", style = MaterialTheme.typography.titleSmall, color = RoyalBlue)
                    Text("Student: ${userMap[tx.studentId]?.fullName ?: tx.studentId}")
                    Text("Amount Paid: ₹${tx.amount.toInt()}")
                    Text("Mode: ${tx.paymentMode}")
                    Text("Reference: ${tx.referenceId}")
                    Text("Recorded By: ${tx.recordedBy}")
                    StatusBadge(text = if (tx.verified) "Verified Payment" else "Pending Verification", tone = BadgeTone.SUCCESS)
                }
            },
            confirmButton = { TextButton(onClick = { receiptTx = null }) { Text("Done") } }
        )
    }
}

@Composable
fun NoticeNotificationScreen(
    uiState: PrimeUiState,
    canPublish: Boolean,
    onPublishNotice: (NoticeEntity, String) -> Unit,
    onMarkNotificationRead: (NotificationEntity) -> Unit
) {
    val role = uiState.currentRole ?: UserRole.STUDENT
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateNotice by remember { mutableStateOf(false) }

    val myNotifications = uiState.notifications.filter {
        it.targetUserId == "ALL" || it.targetUserId == uiState.currentUser?.id || it.targetRole == role.name || it.targetRole == "ALL"
    }

    Scaffold(
        floatingActionButton = {
            if (canPublish && selectedTab == 0) {
                FloatingActionButton(onClick = { showCreateNotice = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Publish notice")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Notice Board (${uiState.notices.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Notifications (${myNotifications.count { !it.isRead }} unread)") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    items(uiState.notices, key = { it.id }) { notice ->
                        PrimeCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(text = notice.category, tone = if (notice.isPinned) BadgeTone.GOLD else BadgeTone.PRIMARY)
                                if (notice.isPinned) Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = MutedGold, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(notice.title, style = MaterialTheme.typography.titleMedium)
                            Text(notice.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            Text("Published: ${notice.publishDate} • Expires: ${notice.expiryDate} • By ${notice.createdBy}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                } else {
                    items(myNotifications, key = { it.id }) { ntf ->
                        PrimeCard(onClick = { if (!ntf.isRead) onMarkNotificationRead(ntf) }) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ntf.title, style = MaterialTheme.typography.titleSmall, fontWeight = if (ntf.isRead) FontWeight.Normal else FontWeight.Bold)
                                    Text(ntf.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Channels: ${ntf.channel}", style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                                }
                                if (!ntf.isRead) {
                                    StatusBadge("Unread", BadgeTone.GOLD)
                                } else {
                                    Icon(Icons.Rounded.MarkEmailRead, contentDescription = "Read", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateNotice) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(NoticeCategory.ACADEMIC) }
        var pinned by remember { mutableStateOf(true) }
        var channels by remember { mutableStateOf("IN_APP,EMAIL") }

        AlertDialog(
            onDismissRequest = { showCreateNotice = false },
            title = { Text("Publish Notice & Alert") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notice Title") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Announcement Message") }, minLines = 3)
                    FilterChipRow(items = NoticeCategory.entries, selected = cat, labelProvider = { it.label }, onSelect = { cat = it })
                    OutlinedTextField(value = channels, onValueChange = { channels = it }, label = { Text("Channels (IN_APP,EMAIL,WHATSAPP)") })
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Pin to Top")
                        Switch(checked = pinned, onCheckedChange = { pinned = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onPublishNotice(
                        NoticeEntity(
                            id = "not_${UUID.randomUUID().toString().take(6)}",
                            title = title.ifBlank { "Institute Update" },
                            description = desc.ifBlank { "Please check portal updates." },
                            category = cat.name,
                            targetCourseId = "",
                            targetBatchId = "",
                            isPinned = pinned,
                            publishDate = "2026-12-13",
                            expiryDate = "2027-01-30",
                            createdBy = uiState.currentUser?.fullName ?: "Admin"
                        ),
                        channels
                    )
                    showCreateNotice = false
                }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showCreateNotice = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AnalyticsLeaderboardScreen(uiState: PrimeUiState) {
    val role = uiState.currentRole ?: UserRole.STUDENT
    val targetStudentId = when (role) {
        UserRole.STUDENT -> uiState.currentUser?.id
        UserRole.PARENT -> uiState.linkedStudent?.id
        else -> null
    }
    val userMap = uiState.users.associateBy { it.id }

    // Compute per-student averages from real DB attempts
    val studentAggregates = uiState.attempts
        .groupBy { it.studentId }
        .map { (stuId, atts) ->
            val avgPct = atts.map { if (it.maxScore > 0) (it.totalScore * 100.0 / it.maxScore) else 0.0 }.average()
            Triple(stuId, avgPct, atts.size)
        }
        .sortedByDescending { it.second }

    val focusAttempts = if (targetStudentId != null) {
        uiState.attempts.filter { it.studentId == targetStudentId }
    } else {
        uiState.attempts
    }
    val trendEntries = focusAttempts.take(5).mapIndexed { idx, att ->
        "T${idx + 1}" to (if (att.maxScore > 0) ((att.totalScore / att.maxScore) * 100f).toFloat() else 0f)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Performance Analytics & Leaderboard", subtitle = "Exam scores, test trajectories & merit standings")
        }
        item {
            BarChartCard(
                title = "Exam Score Trajectory (%)",
                subtitle = if (targetStudentId != null) "Your recent assessment percentages" else "Institute-wide recent assessment percentages",
                entries = trendEntries,
                barColor = RoyalBlue
            )
        }

        if (uiState.settings.leaderboardEnabled || role == UserRole.ADMIN || role == UserRole.TEACHER) {
            item {
                Text(
                    text = if (uiState.settings.leaderboardEnabled) "Institute Merit Leaderboard" else "Leaderboard (Hidden from Students by Admin)",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(studentAggregates, key = { it.first }) { (stuId, avgPct, count) ->
                val rank = studentAggregates.indexOfFirst { it.first == stuId } + 1
                val stu = userMap[stuId]
                val displayName = stu?.fullName ?: "Scholar"
                PrimeCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatusBadge(text = "#$rank", tone = if (rank == 1) BadgeTone.GOLD else BadgeTone.PRIMARY)
                            AvatarBadge(displayName)
                            Column {
                                Text(displayName, style = MaterialTheme.typography.titleMedium)
                                Text("$count Exam(s) • ${stu?.code ?: ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("${avgPct.toInt()}%", style = MaterialTheme.typography.titleMedium, color = SuccessGreen)
                    }
                }
            }
        } else {
            item {
                PrimeCard {
                    Text("Leaderboard visibility has been disabled by Institute Admin.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun AdmissionsManagementScreen(
    uiState: PrimeUiState,
    onApprove: (AdmissionEntity, String) -> Unit,
    onReject: (AdmissionEntity) -> Unit
) {
    val courseMap = uiState.courses.associateBy { it.id }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Admission Applications", subtitle = "Review online applications & generate Student IDs on approval")
        }
        items(uiState.admissions, key = { it.id }) { adm ->
            val crs = courseMap[adm.courseId]
            val defaultBatch = uiState.batches.firstOrNull { it.courseId == adm.courseId }?.id ?: uiState.batches.firstOrNull()?.id.orEmpty()
            val tone = when (adm.status) {
                AdmissionStatus.APPROVED.name -> BadgeTone.SUCCESS
                AdmissionStatus.REJECTED.name -> BadgeTone.ERROR
                else -> BadgeTone.GOLD
            }
            PrimeCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${adm.applicationNo} • ${adm.studentName}", style = MaterialTheme.typography.titleMedium)
                    StatusBadge(text = adm.status, tone = tone)
                }
                Spacer(Modifier.height(6.dp))
                Text("Course: ${crs?.title ?: adm.courseId} • Parent: ${adm.parentName}", style = MaterialTheme.typography.bodySmall)
                Text("Contact: ${adm.mobile} • ${adm.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Qualification: ${adm.previousQualification}", style = MaterialTheme.typography.bodySmall)
                if (adm.generatedStudentCode.isNotBlank()) {
                    Text("Generated Student ID: ${adm.generatedStudentCode}", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                }
                if (adm.status == AdmissionStatus.PENDING.name) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onApprove(adm, defaultBatch) }) {
                            Text("Approve & Create Account")
                        }
                        OutlinedButton(onClick = { onReject(adm) }) {
                            Text("Decline")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportsExportScreen(
    buildReportCsv: (String) -> String,
    onExported: (String) -> Unit
) {
    val context = LocalContext.current
    val reportTypes = listOf("Students", "Attendance", "Fees", "Results", "Audit Logs")
    var activeReport by remember { mutableStateOf("Students") }
    var previewCsv by remember { mutableStateOf(buildReportCsv("Students")) }

    val saveCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                it.write(previewCsv)
            }
            onExported("Exported $activeReport CSV report successfully.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Reports & CSV Downloads", subtitle = "Generate live database exports across academic & financial records")
        }
        item {
            FilterChipRow(
                items = reportTypes,
                selected = activeReport,
                labelProvider = { it },
                onSelect = {
                    activeReport = it
                    previewCsv = buildReportCsv(it)
                }
            )
        }
        item {
            PrimeCard {
                Text("$activeReport Report Preview", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(previewCsv, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { saveCsvLauncher.launch("PrimeInstitute_${activeReport.lowercase()}.csv") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export $activeReport as CSV / Excel")
                }
            }
        }
    }
}

@Composable
fun AdminSettingsAuditScreen(
    uiState: PrimeUiState,
    onUpdateSettings: (InstituteSettingsEntity) -> Unit
) {
    var settings by remember(uiState.settings) { mutableStateOf(uiState.settings) }
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Control Panel") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Audit Logs (${uiState.auditLogs.size})") })
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                item {
                    PrimeCard {
                        Text("Branding & Institute Settings", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = settings.instituteName, onValueChange = { settings = settings.copy(instituteName = it) }, label = { Text("Institute Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = settings.academicSession, onValueChange = { settings = settings.copy(academicSession = it) }, label = { Text("Academic Session") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = settings.contactPhone, onValueChange = { settings = settings.copy(contactPhone = it) }, label = { Text("Contact Phone") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = settings.contactEmail, onValueChange = { settings = settings.copy(contactEmail = it) }, label = { Text("Contact Email") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Show Leaderboard to Students")
                            Switch(checked = settings.leaderboardEnabled, onCheckedChange = { settings = settings.copy(leaderboardEnabled = it) })
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Default Negative Marking")
                            Switch(checked = settings.negativeMarkingDefault, onCheckedChange = { settings = settings.copy(negativeMarkingDefault = it) })
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Email Notifications")
                            Switch(checked = settings.emailAlertsEnabled, onCheckedChange = { settings = settings.copy(emailAlertsEnabled = it) })
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("WhatsApp Alerts Integration")
                            Switch(checked = settings.whatsappAlertsEnabled, onCheckedChange = { settings = settings.copy(whatsappAlertsEnabled = it) })
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Razorpay Live Gateway Ready")
                            Switch(checked = settings.razorpayKeyConfigured, onCheckedChange = { settings = settings.copy(razorpayKeyConfigured = it) })
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { onUpdateSettings(settings) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Save Control Panel Settings")
                        }
                    }
                }
            } else {
                items(uiState.auditLogs, key = { it.id }) { log ->
                    PrimeCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.titleSmall)
                            StatusBadge(text = log.actorRole, tone = BadgeTone.PRIMARY)
                        }
                        Text("${log.actorName} — ${log.details}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
