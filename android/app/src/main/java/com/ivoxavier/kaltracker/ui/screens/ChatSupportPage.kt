/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.ChatSupportViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatSupportPage(
    mainViewModel: MainViewModel,
    chatSupportViewModel: ChatSupportViewModel,
    onBack: () -> Unit
) {
    val style = LocalAppStyle.current
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    val messages by chatSupportViewModel.messages.collectAsState()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }

    val targetUserEmail = appSettings.chat_user_email
    val myEmail = appSettings.chat_user_email

    LaunchedEffect(targetUserEmail) {
        if (targetUserEmail.isNotEmpty()) {
            while (true) {
                chatSupportViewModel.fetchMessages(targetUserEmail)
                delay(5000L)
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun send() {
        val clean = inputText.trim()
        if (clean.isNotEmpty()) {
            inputText = ""
            chatSupportViewModel.sendMessage(targetUserEmail, myEmail, clean)
        }
    }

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
                    IconButton(onClick = { chatSupportViewModel.fetchMessages(targetUserEmail) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = style.labelColor)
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
                .imePadding()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(messages) { _, msg ->
                    val isUser = msg.sender_email == myEmail
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 290.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isUser) style.actionButtonColor else style.textInputShapeColor
                        ) {
                            Text(
                                text = msg.message,
                                color = if (isUser) Color.White else style.labelColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(style.shapeColor)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Write a message...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { send() },
                    colors = ButtonDefaults.buttonColors(containerColor = style.actionButtonColor)
                ) {
                    Text("Send", color = Color.White)
                }
            }
        }
    }
}
