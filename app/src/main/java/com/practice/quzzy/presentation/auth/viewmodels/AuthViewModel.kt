package com.practice.quzzy.presentation.auth.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practice.quzzy.core.common.AppPreferences
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.core.firebase.FirebaseConfigChecker
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.domain.repository.AuthRepository
import com.practice.quzzy.domain.usecase.auth.ChangePasswordUseCase
import com.practice.quzzy.domain.usecase.auth.ContinueWithGoogleUseCase
import com.practice.quzzy.domain.usecase.auth.CreatePasswordUseCase
import com.practice.quzzy.domain.usecase.auth.DeleteAccountUseCase
import com.practice.quzzy.domain.usecase.auth.LoginUseCase
import com.practice.quzzy.domain.usecase.auth.LogoutUseCase
import com.practice.quzzy.domain.usecase.auth.ObserveCurrentUserUseCase
import com.practice.quzzy.domain.usecase.auth.RegisterUserUseCase
import com.practice.quzzy.domain.usecase.auth.SendPasswordResetEmailUseCase
import com.practice.quzzy.domain.usecase.auth.UpdateProfilePhotoUseCase
import com.practice.quzzy.domain.usecase.auth.UpdateProfileUseCase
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
    private val continueWithGoogleUseCase: ContinueWithGoogleUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val updateProfilePhotoUseCase: UpdateProfilePhotoUseCase,
    private val sendPasswordResetEmailUseCase: SendPasswordResetEmailUseCase,
    private val createPasswordUseCase: CreatePasswordUseCase,
    private val changePasswordUseCase: ChangePasswordUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val authRepository: AuthRepository,
    private val appPreferences: AppPreferences,
    private val firebaseConfigChecker: FirebaseConfigChecker
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isFirebaseConfigured = firebaseConfigChecker.isConfigured())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeSession()
        observePendingPasswordSetup()
    }

    private fun observePendingPasswordSetup() {
        viewModelScope.launch {
            appPreferences.pendingPasswordSetupUid.collect { pendingUid ->
                _uiState.update { state ->
                    val needs = !pendingUid.isNullOrBlank() && state.currentUser?.id == pendingUid
                    state.copy(pendingPasswordSetup = needs)
                }
            }
        }
    }

    private fun observeSession() {
        viewModelScope.launch {
            observeCurrentUserUseCase().collect { user ->
                val hasPassword = if (user != null) authRepository.hasPasswordProvider() else true
                val pendingUid = appPreferences.pendingPasswordSetupUid.value
                _uiState.update { state ->
                    state.copy(
                        currentUser = user,
                        hasPasswordProvider = hasPassword,
                        pendingPasswordSetup = user != null && pendingUid == user.id,
                        isCheckingSession = false
                    )
                }
            }
        }
    }

    fun refreshPasswordProviderStatus() {
        viewModelScope.launch {
            val hasPassword = authRepository.hasPasswordProvider()
            _uiState.update { it.copy(hasPasswordProvider = hasPassword) }
        }
    }

    fun skipCreatePasswordSetup() {
        appPreferences.setPendingPasswordSetupUid(null)
        _uiState.update { it.copy(pendingPasswordSetup = false, profileError = null) }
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

    fun clearMessagesForBackToLogin() {
        _uiState.update {
            it.copy(
                password = "",
                confirmPassword = "",
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun clearProfileFeedback() {
        _uiState.update { it.copy(profileFeedback = null, profileError = null) }
    }

    fun consumeRegistrationCompleted() {
        _uiState.update { it.copy(registrationCompleted = false) }
    }

    fun resetForgotPasswordState() {
        _uiState.update { it.copy(resetEmailSent = false, errorMessage = null, successMessage = null) }
    }

    fun sendForgotPasswordEmail(email: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null, resetEmailSent = false)
            }
            when (val result = sendPasswordResetEmailUseCase(email)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        email = email.trim(),
                        resetEmailSent = true,
                        successMessage = "Password reset link sent to ${email.trim()}. Please check your inbox and Spam/Junk folder."
                    )
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message, resetEmailSent = false)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun createPassword(newPassword: String, confirmPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isUpdatingProfile = true, profileError = null, profileFeedback = null)
            }
            when (val result = createPasswordUseCase(newPassword, confirmPassword)) {
                is Resource.Success -> {
                    appPreferences.setPendingPasswordSetupUid(null)
                    _uiState.update {
                        it.copy(
                            isUpdatingProfile = false,
                            hasPasswordProvider = true,
                            pendingPasswordSetup = false,
                            profileFeedback = "Password created! You can now sign in with email & password too."
                        )
                    }
                    onSuccess()
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isUpdatingProfile = false, profileError = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isUpdatingProfile = true, profileError = null, profileFeedback = null)
            }
            when (val result = changePasswordUseCase(currentPassword, newPassword, confirmPassword)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingProfile = false,
                            profileFeedback = "Password changed successfully!"
                        )
                    }
                    onSuccess()
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isUpdatingProfile = false, profileError = result.message)
                }

                Resource.Loading -> Unit
            }
        }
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

    fun continueWithGoogle(idToken: String) {
        val selectedRole = _uiState.value.selectedRole
        viewModelScope.launch {
            _uiState.update {
                it.copy(isGoogleLoading = true, errorMessage = null, successMessage = null)
            }
            when (val result = continueWithGoogleUseCase(idToken, selectedRole)) {
                is Resource.Success -> {
                    val user = result.data
                    val hasPassword = authRepository.hasPasswordProvider()
                    val pendingUid = appPreferences.pendingPasswordSetupUid.value
                    _uiState.update {
                        it.copy(
                            isGoogleLoading = false,
                            currentUser = user,
                            hasPasswordProvider = hasPassword,
                            pendingPasswordSetup = pendingUid == user.id,
                            password = "",
                            confirmPassword = "",
                            errorMessage = null,
                            successMessage = null
                        )
                    }
                }

                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isGoogleLoading = false, errorMessage = result.message)
                    }
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun onGoogleAuthError(message: String) {
        _uiState.update { it.copy(isGoogleLoading = false, errorMessage = message) }
    }

    fun updateProfile(name: String, mobileNumber: String, onSuccess: () -> Unit) {
        val userId = _uiState.value.currentUser?.id.orEmpty()
        viewModelScope.launch {
            _uiState.update {
                it.copy(isUpdatingProfile = true, profileError = null, profileFeedback = null)
            }
            when (val result = updateProfileUseCase(userId, name, mobileNumber)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingProfile = false,
                            currentUser = result.data,
                            profileFeedback = "Profile updated!",
                            profileError = null
                        )
                    }
                    onSuccess()
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isUpdatingProfile = false, profileError = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun updateProfilePhoto(photoBase64: String?) {
        val userId = _uiState.value.currentUser?.id.orEmpty()
        viewModelScope.launch {
            _uiState.update {
                it.copy(isUpdatingProfile = true, profileError = null, profileFeedback = null)
            }
            when (val result = updateProfilePhotoUseCase(userId, photoBase64)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isUpdatingProfile = false,
                        currentUser = result.data,
                        profileFeedback = if (photoBase64 != null) {
                            "Profile photo updated!"
                        } else {
                            "Profile photo removed."
                        }
                    )
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isUpdatingProfile = false, profileError = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun sendPasswordResetEmail(onSuccess: () -> Unit) {
        val email = _uiState.value.currentUser?.email.orEmpty()
        viewModelScope.launch {
            _uiState.update {
                it.copy(isUpdatingProfile = true, profileError = null, profileFeedback = null)
            }
            when (val result = sendPasswordResetEmailUseCase(email)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingProfile = false,
                            profileFeedback = "Password reset link sent to $email."
                        )
                    }
                    onSuccess()
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isUpdatingProfile = false, profileError = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun deleteAccount(password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isUpdatingProfile = true, profileError = null, profileFeedback = null)
            }
            when (val result = deleteAccountUseCase(password)) {
                is Resource.Success -> {
                    _uiState.update {
                        AuthUiState(
                            isFirebaseConfigured = firebaseConfigChecker.isConfigured(),
                            isCheckingSession = false,
                            successMessage = "Your account and data have been permanently deleted."
                        )
                    }
                    onSuccess()
                }

                is Resource.Error -> _uiState.update {
                    it.copy(isUpdatingProfile = false, profileError = result.message)
                }

                Resource.Loading -> Unit
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            appPreferences.setPendingPasswordSetupUid(null)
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
