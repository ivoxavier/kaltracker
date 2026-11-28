/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ivoxavier.kaltracker.repository.models.AdminChatItemModel
import com.ivoxavier.kaltracker.repository.models.ChatMessageModel
import com.ivoxavier.kaltracker.repository.services.remote.chatsupport.ChatSupportSessionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SubscriptionFeedbackState(
    val isAuthenticating: Boolean = false,
    val feedbackMessage: String = "",
    val feedbackIsError: Boolean = false
)

data class CreateAccountUiState(
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val statusMessage: String = ""
)

class ChatSupportViewModel(private val container: AppContainer) : ViewModel() {

    val sessionState: StateFlow<ChatSupportSessionState> = container.chatSupport.sessionState

    private val _subscriptionFeedback = MutableStateFlow(SubscriptionFeedbackState())
    val subscriptionFeedback: StateFlow<SubscriptionFeedbackState> = _subscriptionFeedback.asStateFlow()

    private val _createAccountState = MutableStateFlow(CreateAccountUiState())
    val createAccountState: StateFlow<CreateAccountUiState> = _createAccountState.asStateFlow()

    private val _adminChats = MutableStateFlow<List<AdminChatItemModel>>(emptyList())
    val adminChats: StateFlow<List<AdminChatItemModel>> = _adminChats.asStateFlow()

    private val _isLoadingAdminChats = MutableStateFlow(false)
    val isLoadingAdminChats: StateFlow<Boolean> = _isLoadingAdminChats.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessageModel>>(emptyList())
    val messages: StateFlow<List<ChatMessageModel>> = _messages.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    fun getTranslatedMessage(code: String): String = when (code) {
        "LOGIN_SUCCESS" -> "Signed in successfully."
        "ACCOUNT_CREATED" -> "Account created successfully."
        "ACCOUNT_DELETED" -> "Your account has been permanently deleted."
        "INVALID_CREDENTIALS" -> "Incorrect email or password. Please try again."
        "EMAIL_NOT_CONFIRMED" -> "Please confirm your email address before signing in."
        "EMAIL_ALREADY_EXISTS" -> "An account with this email already exists."
        "WEAK_PASSWORD" -> "Password is too weak. Please use at least 6 characters."
        "NETWORK_ERROR" -> "No internet connection. Please check your network and try again."
        "REGISTRATION_FAILED" -> "Could not create account. Please verify your details and try again."
        else -> "Service temporarily unavailable. Please try again later."
    }

    fun refreshSession() {
        viewModelScope.launch(Dispatchers.IO) {
            container.chatSupport.verifySession()
            container.chatSupport.fetchSubscriptionPrice()
        }
    }

    fun login(email: String, password: String) {
        _subscriptionFeedback.value = SubscriptionFeedbackState(isAuthenticating = true)
        viewModelScope.launch(Dispatchers.IO) {
            val res = container.chatSupport.login(email.trim(), password)
            _subscriptionFeedback.value = SubscriptionFeedbackState(
                isAuthenticating = false,
                feedbackMessage = getTranslatedMessage(res.message),
                feedbackIsError = !res.success
            )
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            container.chatSupport.logout()
            container.appSettings.setIsChatSupportEnabled(false)
        }
    }

    fun deleteAccount() {
        _subscriptionFeedback.value = SubscriptionFeedbackState(isAuthenticating = true)
        viewModelScope.launch(Dispatchers.IO) {
            val res = container.chatSupport.deleteAccount()
            if (res.success) {
                container.appSettings.setIsChatSupportEnabled(false)
            }
            _subscriptionFeedback.value = SubscriptionFeedbackState(
                isAuthenticating = false,
                feedbackMessage = getTranslatedMessage(res.message),
                feedbackIsError = !res.success
            )
        }
    }

    fun requestPaymentVerification() {
        viewModelScope.launch(Dispatchers.IO) {
            container.chatSupport.requestPaymentVerification()
        }
    }

    fun setChatSupportEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            container.appSettings.setIsChatSupportEnabled(enabled)
        }
    }

    fun dismissFeedback() {
        _subscriptionFeedback.value = _subscriptionFeedback.value.copy(feedbackMessage = "")
    }

    fun resetCreateAccountState() {
        _createAccountState.value = CreateAccountUiState()
    }

    fun createAccount(email: String, username: String, password: String, onSuccessDelayed: () -> Unit) {
        val cleanEmail = email.trim().lowercase()
        val cleanUser = username.trim()
        if (cleanEmail.isEmpty() || cleanUser.isEmpty() || password.isEmpty()) {
            _createAccountState.value = CreateAccountUiState(
                isSubmitting = false,
                isSuccess = false,
                statusMessage = "Please fill in all fields."
            )
            return
        }

        _createAccountState.value = CreateAccountUiState(isSubmitting = true)
        viewModelScope.launch(Dispatchers.IO) {
            val res = container.chatSupport.createAccount(cleanEmail, cleanUser, password)
            _createAccountState.value = CreateAccountUiState(
                isSubmitting = false,
                isSuccess = res.success,
                statusMessage = getTranslatedMessage(res.message)
            )
            if (res.success) {
                kotlinx.coroutines.delay(1200L)
                withContext(Dispatchers.Main) { onSuccessDelayed() }
            }
        }
    }

    fun loadAdminChats() {
        _isLoadingAdminChats.value = true
        viewModelScope.launch(Dispatchers.IO) {
            container.chatSupport.verifySession()
            _adminChats.value = container.chatSupport.fetchAdminChatList()
            _isLoadingAdminChats.value = false
        }
    }

    fun fetchMessages(targetUserEmail: String) {
        if (targetUserEmail.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            _messages.value = container.chatSupport.fetchMessages(targetUserEmail)
        }
    }

    fun sendMessage(targetUserEmail: String, senderEmail: String, messageText: String, onSent: (Boolean) -> Unit = {}) {
        val clean = messageText.trim()
        if (clean.isEmpty()) return
        _isSending.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val connected = container.internetChecker.checkInternetConnection()
            if (!connected) {
                _messages.value = _messages.value + ChatMessageModel(
                    sender_email = "system",
                    message = "Error: No internet connection. Please check your network and try again."
                )
                _isSending.value = false
                withContext(Dispatchers.Main) { onSent(false) }
                return@launch
            }
            val ok = container.chatSupport.sendMessage(targetUserEmail, senderEmail, clean)
            if (ok) {
                _messages.value = container.chatSupport.fetchMessages(targetUserEmail)
            } else {
                _messages.value = _messages.value + ChatMessageModel(
                    sender_email = "system",
                    message = "Error: Could not send message."
                )
            }
            _isSending.value = false
            withContext(Dispatchers.Main) { onSent(ok) }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ChatSupportViewModel(container) as T
                }
            }
    }
}
