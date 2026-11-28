/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.ChatSupportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminChatsPage(
    chatSupportViewModel: ChatSupportViewModel,
    onBack: () -> Unit,
    onOpenChatRoom: (targetUserEmail: String, targetUsername: String, myEmail: String) -> Unit
) {
    val style = LocalAppStyle.current
    val session by chatSupportViewModel.sessionState.collectAsState()
    val chats by chatSupportViewModel.adminChats.collectAsState()
    val isLoading by chatSupportViewModel.isLoadingAdminChats.collectAsState()

    LaunchedEffect(Unit) {
        chatSupportViewModel.loadAdminChats()
    }

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Support Chats", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = style.labelColor)
                    }
                },
                actions = {
                    IconButton(onClick = { chatSupportViewModel.loadAdminChats() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = style.labelColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = style.mainViewBackgroundColor)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isLoading && chats.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (!isLoading && chats.isEmpty()) {
                Text(
                    text = "No active user chats found.",
                    color = style.secondaryLabelColor,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(chats, key = { it.user_email }) { item ->
                        val title = "${item.username.ifBlank { "User" }} (${item.user_email})"
                        val subtitle = if (item.last_message.isBlank()) {
                            "No messages yet"
                        } else {
                            val prefix = if (session.currentEmail.isNotEmpty() && item.last_sender == session.currentEmail) "You: " else ""
                            prefix + item.last_message
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onOpenChatRoom(
                                        item.user_email,
                                        item.username.ifBlank { item.user_email },
                                        session.currentEmail
                                    )
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = style.shapeColor,
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = if (item.is_subscribed) style.confirmButtonColor else style.secondaryLabelColor,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, fontWeight = FontWeight.SemiBold, color = style.labelColor, fontSize = 14.sp)
                                    Text(subtitle, color = style.secondaryLabelColor, fontSize = 12.sp)
                                }
                                Text(
                                    text = if (item.is_subscribed) "PRO" else "FREE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.is_subscribed) style.confirmButtonColor else style.secondaryLabelColor
                                )
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
                            }
                        }
                    }
                }
            }
        }
    }
}
