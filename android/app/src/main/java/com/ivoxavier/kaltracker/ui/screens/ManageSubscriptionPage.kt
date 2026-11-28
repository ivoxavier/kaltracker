/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.ListItemHeader
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import com.ivoxavier.kaltracker.ui.viewmodel.ChatSupportViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageSubscriptionPage(
    mainViewModel: MainViewModel,
    chatSupportViewModel: ChatSupportViewModel,
    onBack: () -> Unit,
    onNavigateCreateAccount: () -> Unit
) {
    val style = LocalAppStyle.current
    val context = LocalContext.current
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    val session by chatSupportViewModel.sessionState.collectAsState()
    val feedback by chatSupportViewModel.subscriptionFeedback.collectAsState()

    var showLoginDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        chatSupportViewModel.refreshSession()
    }

    val isLoggedIn = session.isAuthenticated
    val displayUsername = session.currentUsername.ifBlank { session.currentEmail }

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Chat Support", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = style.labelColor)
                    }
                },
                actions = {
                    if (isLoggedIn) {
                        IconButton(onClick = { chatSupportViewModel.refreshSession() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Status", tint = style.labelColor)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = style.mainViewBackgroundColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (feedback.isAuthenticating) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Text("Signing in, please wait...", color = style.labelColor)
                }
            }

            if (feedback.feedbackMessage.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (feedback.feedbackIsError) style.deleteButtonColor else style.confirmButtonColor
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (feedback.feedbackIsError) Icons.Default.Warning else Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Text(feedback.feedbackMessage, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { chatSupportViewModel.dismissFeedback() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White)
                        }
                    }
                }
            }

            // Status Card
            val statusCardBg = when {
                session.isSubscribed -> style.confirmButtonColor
                session.isPaymentPending -> LomiriColors.orange
                else -> style.shapeColor
            }
            val statusTextColor = if (session.isSubscribed || session.isPaymentPending) Color.White else style.labelColor
            val statusSubColor = if (session.isSubscribed || session.isPaymentPending) Color.White.copy(alpha = 0.9f) else style.secondaryLabelColor

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                color = statusCardBg,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SvgAssetIcon(
                            assetFileName = "chat-support_icon.svg",
                            contentDescription = null,
                            tint = statusTextColor,
                            modifier = Modifier.size(34.dp)
                        )
                        Column {
                            Text(
                                text = if (isLoggedIn) displayUsername else "KalTracker Team",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusTextColor
                            )
                            Text(
                                text = when {
                                    !isLoggedIn -> "Step 1: Account Required"
                                    session.isSubscribed -> "Monthly Subscription Active"
                                    session.isPaymentPending -> "Step 2: Verification Pending"
                                    else -> "Step 2: Payment Required (${session.subscriptionPrice} / month)"
                                },
                                fontSize = 13.sp,
                                color = statusSubColor
                            )
                        }
                    }
                    Text(
                        text = when {
                            !isLoggedIn -> "Create an account or sign in to subscribe to Chat Support (${session.subscriptionPrice} / month)."
                            session.isSubscribed -> "Monthly renewal date: ${session.renewalDate}"
                            session.isPaymentPending -> "We are verifying your payment. Your subscription will be unlocked shortly."
                            else -> "Complete your monthly subscription payment (${session.subscriptionPrice}) to unlock direct chat with our team."
                        },
                        fontSize = 13.sp,
                        color = statusSubColor
                    )
                }
            }

            ListItemHeader("1. Account")

            if (!isLoggedIn) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateCreateAccount)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = style.labelColor)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Create Account", fontWeight = FontWeight.SemiBold, color = style.labelColor)
                        Text("Register a new account for Chat Support", fontSize = 12.sp, color = style.secondaryLabelColor)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLoginDialog = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = style.labelColor)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Already have an account?", fontWeight = FontWeight.SemiBold, color = style.labelColor)
                        Text("Sign in to check your subscription", fontSize = 12.sp, color = style.secondaryLabelColor)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = style.labelColor)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(displayUsername, fontWeight = FontWeight.SemiBold, color = style.labelColor)
                        Text(session.currentEmail, fontSize = 12.sp, color = style.secondaryLabelColor)
                    }
                    OutlinedButton(onClick = { chatSupportViewModel.logout() }) {
                        Text("Logout", color = style.labelColor)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDeleteAccountDialog = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = style.deleteButtonColor)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Delete Account", fontWeight = FontWeight.SemiBold, color = style.deleteButtonColor)
                        Text("Permanently remove your account and chat history", fontSize = 12.sp, color = style.secondaryLabelColor)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
                }
            }

            ListItemHeader("2. Subscription & Payment")

            Button(
                onClick = { showPaymentDialog = true },
                enabled = isLoggedIn && !session.isSubscribed && !session.isPaymentPending,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        session.isSubscribed -> style.confirmButtonColor
                        session.isPaymentPending -> LomiriColors.orange
                        else -> style.actionButtonColor
                    }
                )
            ) {
                Text(
                    text = when {
                        session.isSubscribed -> "Subscription Active"
                        session.isPaymentPending -> "Awaiting Payment Approval..."
                        else -> "Subscribe (${session.subscriptionPrice} / month)"
                    },
                    color = Color.White
                )
            }

            ListItemHeader("3. Service Status")

            val serviceEnabled = isLoggedIn && session.isSubscribed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (serviceEnabled) 1f else 0.45f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SvgAssetIcon(assetFileName = "chat-support_icon.svg", contentDescription = null, modifier = Modifier.size(30.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("KalTracker Team", fontWeight = FontWeight.SemiBold, color = style.labelColor)
                    Text(
                        text = if (serviceEnabled) "Talk To Our Team" else "Requires account and active subscription",
                        fontSize = 12.sp,
                        color = style.secondaryLabelColor
                    )
                }
                Switch(
                    enabled = serviceEnabled,
                    checked = appSettings.is_chat_support_enabled,
                    onCheckedChange = { chatSupportViewModel.setChatSupportEnabled(it) }
                )
            }
        }
    }

    if (showLoginDialog) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            containerColor = style.shapeColor,
            title = { Text("Sign In", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            chatSupportViewModel.login(email, password)
                            showLoginDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = style.actionButtonColor)
                    ) {
                        Text("Login", color = Color.White)
                    }
                    OutlinedButton(onClick = { showLoginDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel", color = style.labelColor)
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            containerColor = style.shapeColor,
            title = { Text("Delete Account", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Are you sure you want to permanently delete your account and all chat history? This action cannot be undone.",
                        color = style.labelColor
                    )
                    Button(
                        onClick = {
                            chatSupportViewModel.deleteAccount()
                            showDeleteAccountDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = style.deleteButtonColor)
                    ) {
                        Text("Delete Permanently", color = Color.White)
                    }
                    OutlinedButton(onClick = { showDeleteAccountDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel", color = style.labelColor)
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            containerColor = style.shapeColor,
            title = { Text("Payment Instructions", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "To activate your monthly Chat Support subscription (${session.subscriptionPrice} / month), please complete the payment using the details below:",
                        color = style.labelColor,
                        fontSize = 13.sp
                    )
                    Surface(shape = RoundedCornerShape(12.dp), color = style.textInputShapeColor) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("1. Send ${session.subscriptionPrice} via PayPal.", fontWeight = FontWeight.SemiBold, color = style.labelColor, fontSize = 13.sp)
                            Text("2. IMPORTANT: Include your account email (${session.currentEmail}) in the payment note so we can identify your account.", color = style.labelColor, fontSize = 12.sp)
                            Text("3. Click the button below after completing the transfer. Your subscription will be activated as soon as we verify the payment.", color = style.secondaryLabelColor, fontSize = 12.sp)
                        }
                    }
                    Button(
                        onClick = {
                            if (session.paypalPaymentUrl.isNotEmpty()) {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(session.paypalPaymentUrl)))
                                } catch (_: Exception) {
                                }
                            }
                        },
                        enabled = session.paypalPaymentUrl.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = style.actionButtonColor)
                    ) {
                        Text("Open PayPal (${session.subscriptionPrice})", color = Color.White)
                    }
                    Button(
                        onClick = {
                            chatSupportViewModel.requestPaymentVerification()
                            showPaymentDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = style.confirmButtonColor)
                    ) {
                        Text("I Have Made the Payment", color = Color.White)
                    }
                    OutlinedButton(onClick = { showPaymentDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel", color = style.labelColor)
                    }
                }
            },
            confirmButton = {}
        )
    }
}
