package com.practice.quzzy.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.core.firebase.FirebaseConfigChecker
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.domain.usecase.auth.LoginUseCase
import com.practice.quzzy.domain.usecase.auth.LogoutUseCase
import com.practice.quzzy.domain.usecase.auth.ObserveCurrentUserUseCase
import com.practice.quzzy.domain.usecase.auth.RegisterUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUserUseCase: RegisterUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val firebaseConfigChecker: FirebaseConfigChecker
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isFirebaseConfigured = firebaseConfigChecker.isConfigured())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            observeCurrentUserUseCase().collect { user ->
                _uiState.update { state ->
                    state.copy(
                        currentUser = user,
                        isCheckingSession = false
                    )
                }
            }
        }
    }

    fun onRoleSelected(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role, errorMessage = null, successMessage = null) }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onMobileNumberChanged(value: String) {
        if (value.all { it.isDigit() || it == '+' || it == ' ' || it == '-' }) {
            _uiState.update { it.copy(mobileNumber = value, errorMessage = null) }
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun consumeRegistrationCompleted() {
        _uiState.update { it.copy(registrationCompleted = false) }
    }

    fun signIn() {
        val snapshot = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = loginUseCase(snapshot.email, snapshot.password, snapshot.selectedRole)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = result.data,
                            password = "",
                            errorMessage = null,
                            successMessage = null
                        )
                    }
                }

                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun registerAccount() {
        val snapshot = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (
                val result = registerUserUseCase(
                    name = snapshot.name,
                    email = snapshot.email,
                    mobileNumber = snapshot.mobileNumber,
                    password = snapshot.password,
                    confirmPassword = snapshot.confirmPassword,
                    role = snapshot.selectedRole
                )
            ) {
                is Resource.Success -> {
                    val createdUser = result.data
                    val successText = if (createdUser.role == UserRole.ADMIN && !createdUser.adminId.isNullOrBlank()) {
                        "Admin account created! Your Admin ID is ${createdUser.adminId}. Please sign in."
                    } else {
                        "Account created successfully! Please sign in."
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = null,
                            name = "",
                            mobileNumber = "",
                            email = createdUser.email,
                            password = "",
                            confirmPassword = "",
                            errorMessage = null,
                            successMessage = successText,
                            registrationCompleted = true
                        )
                    }
                }

                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update {
                AuthUiState(
                    isFirebaseConfigured = firebaseConfigChecker.isConfigured(),
                    isCheckingSession = false
                )
            }
        }
    }
}
