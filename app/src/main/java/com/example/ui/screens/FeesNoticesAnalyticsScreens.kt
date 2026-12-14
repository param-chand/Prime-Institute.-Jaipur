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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PrimeBottomSheet
import com.example.ui.components.PrimeCard
import com.example.ui.components.PrimeDatePickerField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.PrimeUiState
import com.example.ui.theme.MutedGold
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

    val baseRecords = if (isAdmin) uiState.feeRecords else uiState.feeRecords.filter { it.studentId == student?.id }
    val transactions = if (isAdmin) uiState.payments else uiState.payments.filter { it.studentId == student?.id }

    val statusFilters = listOf("ALL", FeeStatus.PARTIAL.name, FeeStatus.OVERDUE.name, FeeStatus.PAID.name)
    var selectedStatus by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredRecords = baseRecords.filter { fee ->
        val matchesStatus = selectedStatus == "ALL" || fee.status == selectedStatus
        val stuName = userMap[fee.studentId]?.fullName.orEmpty()
        val crsName = courseMap[fee.courseId]?.title.orEmpty()
        val matchesQuery = searchQuery.isBlank() ||
            stuName.contains(searchQuery, ignoreCase = true) ||
            crsName.contains(searchQuery, ignoreCase = true)
        matchesStatus && matchesQuery
    }

    var payTarget by remember { mutableStateOf<FeeRecordEntity?>(null) }
    var planTarget by remember { mutableStateOf<FeeRecordEntity?>(null) }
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

        if (isAdmin) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    label = { Text("Search student or course") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (isAdmin || baseRecords.size > 1) {
            item {
                FilterChipRow(
                    items = statusFilters,
                    selected = selectedStatus,
                    labelProvider = {
                        when (it) {
                            "ALL" -> "All (${baseRecords.size})"
                            FeeStatus.PARTIAL.name -> "Partial"
                            FeeStatus.OVERDUE.name -> "Overdue"
                            FeeStatus.PAID.name -> "Paid"
                            else -> it
                        }
                    },
                    onSelect = { selectedStatus = it }
                )
            }
        }

        if (filteredRecords.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No matching fee records",
                    message = "Fee plans matching your current filter will appear here."
                )
            }
        } else {
            items(filteredRecords, key = { it.id }) { fee ->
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stuName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "$crsName • ${fee.installmentPlan}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
                    if ((balance > 0.0 && (isAdmin || role == UserRole.STUDENT || role == UserRole.PARENT)) || isAdmin) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (balance > 0.0 && (isAdmin || role == UserRole.STUDENT || role == UserRole.PARENT)) {
                                Button(
                                    onClick = { payTarget = fee },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (isAdmin) "Record Payment" else "Pay Online")
                                }
                            }
                            if (isAdmin) {
                                OutlinedButton(
                                    onClick = { planTarget = fee },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Edit Plan")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Payment Receipts (${transactions.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (transactions.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No payment receipts yet",
                    message = "Confirmed fee installments generate official downloadable receipts."
                )
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                PrimeCard(onClick = { receiptTx = tx }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.receiptNo, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${userMap[tx.studentId]?.fullName ?: "Scholar"} • ${tx.paymentMode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("₹${tx.amount.toInt()}", style = MaterialTheme.typography.titleMedium, color = SuccessGreen)
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = "View receipt", tint = RoyalBlue)
                        }
                    }
                }
            }
        }
    }

    if (payTarget != null) {
        val fee = payTarget!!
        val netFee = (fee.totalFee - fee.discount).coerceAtLeast(0.0)
        val balance = (netFee - fee.paidAmount).coerceAtLeast(0.0)
        var amount by remember(fee.id) { mutableStateOf(balance.toInt().toString()) }
        var mode by remember(fee.id) { mutableStateOf(if (isAdmin) PaymentMode.CASH else PaymentMode.RAZORPAY_VERIFIED) }
        var refId by remember(fee.id) { mutableStateOf("") }
        var webhookVerified by remember(fee.id) { mutableStateOf(true) }

        PrimeBottomSheet(
            title = "Record Fee Payment",
            subtitle = "${userMap[fee.studentId]?.fullName ?: "Student"} • Remaining ₹${balance.toInt()}",
            onDismiss = { payTarget = null }
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Payment Mode", style = MaterialTheme.typography.labelLarge)
            FilterChipRow(
                items = PaymentMode.entries,
                selected = mode,
                labelProvider = { it.label },
                onSelect = { mode = it }
            )
            OutlinedTextField(
                value = refId,
                onValueChange = { refId = it },
                label = { Text("Transaction / Razorpay Ref ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (mode == PaymentMode.RAZORPAY_VERIFIED) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = webhookVerified, onCheckedChange = { webhookVerified = it })
                    Text("Server-side Razorpay signature & webhook verified", style = MaterialTheme.typography.bodySmall)
                }
                if (!uiState.settings.razorpayKeyConfigured) {
                    Text(
                        "Note: Configure RAZORPAY_KEY_ID in Admin Settings for live gateway checkout.",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarningOrange
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { payTarget = null },
                    modifier = Modifier.weight(1f)
                ) { Text("Cancel") }
                Button(
                    onClick = {
                        onRecordPayment(fee, amount.toDoubleOrNull() ?: 0.0, mode, refId, webhookVerified)
                        payTarget = null
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Confirm Payment") }
            }
        }
    }

    if (planTarget != null) {
        val fee = planTarget!!
        var discount by remember(fee.id) { mutableStateOf(fee.discount.toInt().toString()) }
        var plan by remember(fee.id) { mutableStateOf(fee.installmentPlan) }
        var dueDate by remember(fee.id) { mutableStateOf(fee.dueDate) }

        PrimeBottomSheet(
            title = "Edit Student Fee Plan",
            subtitle = "${userMap[fee.studentId]?.fullName ?: "Student"} • Gross Fee ₹${fee.totalFee.toInt()}",
            onDismiss = { planTarget = null }
        ) {
            OutlinedTextField(
                value = discount,
                onValueChange = { discount = it },
                label = { Text("Scholarship / Discount (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Installment Schedule", style = MaterialTheme.typography.labelLarge)
            FilterChipRow(
                items = listOf("Full Payment", "2 Installments", "3 Installments", "Monthly Plan"),
                selected = plan,
                labelProvider = { it },
                onSelect = { plan = it }
            )
            OutlinedTextField(
                value = plan,
                onValueChange = { plan = it },
                label = { Text("Custom Plan Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            PrimeDatePickerField(
                label = "Next Due Date",
                value = dueDate,
                onDateSelected = { dueDate = it },
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { planTarget = null }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(
                    onClick = {
                        onUpdateFeePlan(
                            fee,
                            (discount.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            plan.ifBlank { fee.installmentPlan },
                            dueDate.ifBlank { fee.dueDate }
                        )
                        planTarget = null
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Save Plan") }
            }
        }
    }

    if (receiptTx != null) {
        val tx = receiptTx!!
        PrimeBottomSheet(
            title = "Official Fee Receipt",
            subtitle = uiState.settings.instituteName,
            onDismiss = { receiptTx = null }
        ) {
            PrimeCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tx.receiptNo, style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                    StatusBadge(
                        text = if (tx.verified) "Verified Payment" else "Pending Verification",
                        tone = if (tx.verified) BadgeTone.SUCCESS else BadgeTone.WARNING
                    )
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(10.dp))
                Text("Student: ${userMap[tx.studentId]?.fullName ?: tx.studentId}", style = MaterialTheme.typography.bodyMedium)
                Text("Amount Paid: ₹${tx.amount.toInt()}", style = MaterialTheme.typography.titleMedium, color = SuccessGreen)
                Text("Payment Mode: ${tx.paymentMode}", style = MaterialTheme.typography.bodySmall)
                Text("Reference ID: ${tx.referenceId.ifBlank { "Internal Ledger" }}", style = MaterialTheme.typography.bodySmall)
                Text("Recorded By: ${tx.recordedBy}", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = { receiptTx = null }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Done")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    var selectedNotice by remember { mutableStateOf<NoticeEntity?>(null) }

    val myNotifications = uiState.notifications.filter {
        it.targetUserId == "ALL" || it.targetUserId == uiState.currentUser?.id || it.targetRole == role.name || it.targetRole == "ALL"
    }

    Scaffold(
        floatingActionButton = {
            if (canPublish && selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showCreateNotice = true },
                    modifier = Modifier.testTag("publish_notice_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Publish notice")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Notice Board (${uiState.notices.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Alerts (${myNotifications.count { !it.isRead }} unread)") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    if (uiState.notices.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No notices published",
                                message = "Academic circulars and exam announcements will appear here."
                            )
                        }
                    } else {
                        items(uiState.notices, key = { it.id }) { notice ->
                            PrimeCard(onClick = { selectedNotice = notice }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(
                                        text = notice.category,
                                        tone = if (notice.isPinned) BadgeTone.GOLD else BadgeTone.PRIMARY
                                    )
                                    if (notice.isPinned) {
                                        Icon(
                                            Icons.Rounded.PushPin,
                                            contentDescription = "Pinned",
                                            tint = MutedGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(notice.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    notice.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Published: ${notice.publishDate} • Expires: ${notice.expiryDate} • By ${notice.createdBy}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                } else {
                    if (myNotifications.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "All caught up",
                                message = "Personal alerts for attendance, exams, and fee dues appear here."
                            )
                        }
                    } else {
                        items(myNotifications, key = { it.id }) { ntf ->
                            PrimeCard(onClick = { if (!ntf.isRead) onMarkNotificationRead(ntf) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            ntf.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (ntf.isRead) FontWeight.Normal else FontWeight.Bold
                                        )
                                        Text(
                                            ntf.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "Channels: ${ntf.channel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue
                                        )
                                    }
                                    if (!ntf.isRead) {
                                        StatusBadge("Unread", BadgeTone.GOLD)
                                    } else {
                                        Icon(
                                            Icons.Rounded.MarkEmailRead,
                                            contentDescription = "Read",
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedNotice != null) {
        val notice = selectedNotice!!
        PrimeBottomSheet(
            title = notice.title,
            subtitle = "${notice.category} • Published ${notice.publishDate}",
            onDismiss = { selectedNotice = null }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(text = notice.category, tone = if (notice.isPinned) BadgeTone.GOLD else BadgeTone.PRIMARY)
                if (notice.isPinned) StatusBadge(text = "Pinned Notice", tone = BadgeTone.GOLD)
            }
            Text(notice.description, style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider()
            Text("Issued by: ${notice.createdBy}", style = MaterialTheme.typography.bodySmall)
            Text("Valid until: ${notice.expiryDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = { selectedNotice = null }, modifier = Modifier.fillMaxWidth()) {
                Text("Close")
            }
        }
    }

    if (showCreateNotice) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(NoticeCategory.ACADEMIC) }
        var pinned by remember { mutableStateOf(true) }
        var selectedChannels by remember { mutableStateOf(setOf("IN_APP", "EMAIL")) }
        var expiryDate by remember { mutableStateOf("2027-01-30") }

        PrimeBottomSheet(
            title = "Publish Notice & Alert",
            subtitle = "Broadcast circular across institute boards and push channels",
            onDismiss = { showCreateNotice = false }
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Notice Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Announcement Message") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Category", style = MaterialTheme.typography.labelLarge)
            FilterChipRow(
                items = NoticeCategory.entries,
                selected = cat,
                labelProvider = { it.label },
                onSelect = { cat = it }
            )
            Text("Delivery Channels", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("IN_APP", "EMAIL", "WHATSAPP").forEach { channel ->
                    val checked = channel in selectedChannels
                    FilterChip(
                        selected = checked,
                        onClick = {
                            selectedChannels = if (checked && selectedChannels.size > 1) {
                                selectedChannels - channel
                            } else {
                                selectedChannels + channel
                            }
                        },
                        label = { Text(channel) }
                    )
                }
            }
            PrimeDatePickerField(
                label = "Expiry Date",
                value = expiryDate,
                onDateSelected = { expiryDate = it },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pin Notice to Top")
                Switch(checked = pinned, onCheckedChange = { pinned = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { showCreateNotice = false }, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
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
                                expiryDate = expiryDate.ifBlank { "2027-01-30" },
                                createdBy = uiState.currentUser?.fullName ?: "Admin"
                            ),
                            selectedChannels.joinToString(",")
                        )
                        showCreateNotice = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Publish Notice")
                }
            }
        }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatusBadge(text = "#$rank", tone = if (rank == 1) BadgeTone.GOLD else BadgeTone.PRIMARY)
                            AvatarBadge(displayName)
                            Column {
                                Text(displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "$count Exam(s) • ${stu?.code ?: ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
    val statusFilters = listOf("ALL", AdmissionStatus.PENDING.name, AdmissionStatus.APPROVED.name, AdmissionStatus.REJECTED.name)
    var selectedFilter by remember { mutableStateOf("ALL") }
    var approveTarget by remember { mutableStateOf<AdmissionEntity?>(null) }

    val filteredAdmissions = uiState.admissions.filter {
        selectedFilter == "ALL" || it.status == selectedFilter
    }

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
        item {
            FilterChipRow(
                items = statusFilters,
                selected = selectedFilter,
                labelProvider = {
                    when (it) {
                        "ALL" -> "All (${uiState.admissions.size})"
                        AdmissionStatus.PENDING.name -> "Pending"
                        AdmissionStatus.APPROVED.name -> "Approved"
                        AdmissionStatus.REJECTED.name -> "Declined"
                        else -> it
                    }
                },
                onSelect = { selectedFilter = it }
            )
        }
        if (filteredAdmissions.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No applications in this status",
                    message = "Submitted online admission inquiries appear here for review."
                )
            }
        } else {
            items(filteredAdmissions, key = { it.id }) { adm ->
                val crs = courseMap[adm.courseId]
                val tone = when (adm.status) {
                    AdmissionStatus.APPROVED.name -> BadgeTone.SUCCESS
                    AdmissionStatus.REJECTED.name -> BadgeTone.ERROR
                    else -> BadgeTone.GOLD
                }
                PrimeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${adm.applicationNo} • ${adm.studentName}",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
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
                            Button(onClick = { approveTarget = adm }) {
                                Text("Approve & Assign Batch")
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

    if (approveTarget != null) {
        val adm = approveTarget!!
        val courseBatches = uiState.batches.filter { it.courseId == adm.courseId }.ifEmpty { uiState.batches }
        var selectedBatchId by remember(adm.id) { mutableStateOf(courseBatches.firstOrNull()?.id.orEmpty()) }
        val crs = courseMap[adm.courseId]

        PrimeBottomSheet(
            title = "Approve & Assign Batch",
            subtitle = "${adm.studentName} • ${crs?.title ?: adm.courseId}",
            onDismiss = { approveTarget = null }
        ) {
            Text(
                "Approving this application generates a Student ID, creates a Student account, and assigns the selected batch & course fee plan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Select Batch", style = MaterialTheme.typography.labelLarge)
            if (courseBatches.isEmpty()) {
                Text(
                    "No batches exist yet; student will be enrolled without a batch assignment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarningOrange
                )
            } else {
                courseBatches.forEach { batch ->
                    val chosen = batch.id == selectedBatchId
                    PrimeCard(
                        onClick = { selectedBatchId = batch.id },
                        containerColor = if (chosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(batch.name, style = MaterialTheme.typography.titleSmall)
                                Text("${batch.timing} • Room ${batch.room} • Cap ${batch.capacity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (chosen) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected batch", tint = SuccessGreen)
                            }
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { approveTarget = null }, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onApprove(adm, selectedBatchId)
                        approveTarget = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Confirm Approval")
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
                .widthIn(max = 900.dp)
                .imePadding(),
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
