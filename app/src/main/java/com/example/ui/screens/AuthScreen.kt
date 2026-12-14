package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.UserRole
import com.example.ui.components.PrimeBottomSheet
import com.example.ui.components.PrimeBrandMark
import com.example.ui.components.PrimeCard

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onBackToPublic: () -> Unit,
    onLogin: (identifier: String, password: String, role: UserRole, onError: (String) -> Unit) -> Unit,
    onResetPassword: (identifier: String, newPassword: String, onDone: (Boolean, String) -> Unit) -> Unit
) {
    BackHandler { onBackToPublic() }

    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var identifier by remember { mutableStateOf("aarav.sharma@student.prime.in") }
    var password by remember { mutableStateOf("Prime@2026") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showForgotSheet by remember { mutableStateOf(false) }

    fun applyQuickDemo(role: UserRole) {
        selectedRole = role
        errorMessage = null
        identifier = when (role) {
            UserRole.ADMIN -> "admin@primeinstitute.edu.in"
            UserRole.TEACHER -> "ananya.physics@primeinstitute.edu.in"
            UserRole.STUDENT -> "aarav.sharma@student.prime.in"
            UserRole.PARENT -> "rajesh.parent@prime.in"
        }
        password = "Prime@2026"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account Sign In") },
                navigationIcon = {
                    IconButton(onClick = onBackToPublic) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PrimeBrandMark()

                PrimeCard {
                    Text("Choose Your Role", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Sign in with your registered email or mobile number.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        UserRole.entries.forEachIndexed { index, role ->
                            SegmentedButton(
                                selected = selectedRole == role,
                                onClick = { applyQuickDemo(role) },
                                shape = SegmentedButtonDefaults.itemShape(index, UserRole.entries.size),
                                modifier = Modifier.testTag("role_tab_${role.name.lowercase()}")
                            ) {
                                Text(
                                    text = when (role) {
                                        UserRole.ADMIN -> "Admin"
                                        UserRole.TEACHER -> "Teacher"
                                        UserRole.STUDENT -> "Student"
                                        UserRole.PARENT -> "Parent"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = identifier,
                        onValueChange = { identifier = it; errorMessage = null },
                        label = { Text("Email or Mobile Number") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_identifier_input")
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    if (errorMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showForgotSheet = true }) {
                            Text("Forgot / Reset Password?")
                        }
                    }

                    Button(
                        onClick = {
                            onLogin(identifier, password, selectedRole) { err ->
                                errorMessage = err
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_submit_button")
                    ) {
                        Text("Sign In as ${selectedRole.label}")
                    }
                }

                PrimeCard {
                    Text("Quick Switch Accounts", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Tap a role to prefill its active demo credentials (Prime@2026):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UserRole.entries.forEach { role ->
                            AssistChip(
                                onClick = { applyQuickDemo(role) },
                                label = { Text(role.label) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showForgotSheet) {
        var resetId by remember { mutableStateOf(identifier) }
        var newPass by remember { mutableStateOf("") }
        var resetStatus by remember { mutableStateOf<String?>(null) }
        PrimeBottomSheet(
            title = "Reset Password",
            subtitle = "Update password for your registered email or mobile",
            onDismiss = { showForgotSheet = false }
        ) {
            OutlinedTextField(
                value = resetId,
                onValueChange = { resetId = it },
                label = { Text("Email / Mobile") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = newPass,
                onValueChange = { newPass = it },
                label = { Text("New Password (min 6 chars)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (resetStatus != null) {
                Text(resetStatus!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Button(
                onClick = {
                    onResetPassword(resetId, newPass) { ok, msg ->
                        resetStatus = msg
                        if (ok) {
                            identifier = resetId
                            password = newPass
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Update Password")
            }
        }
    }
}
