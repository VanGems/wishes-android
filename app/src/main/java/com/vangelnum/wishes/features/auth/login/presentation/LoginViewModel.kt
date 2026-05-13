package com.vangelnum.wishes.features.auth.login.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.data.UiState.Idle
import com.vangelnum.wishes.core.utils.ErrorParser
import com.vangelnum.wishes.features.auth.core.model.AuthResponse
import com.vangelnum.wishes.features.auth.login.domain.repository.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val errorParser: ErrorParser,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _loginUiState = MutableStateFlow<UiState<AuthResponse>>(UiState.Loading())
    val loginUiState = _loginUiState.asStateFlow()

    init {
        onEvent(LoginEvent.OnEnterApp)
    }

    fun onEvent(event: LoginEvent) {
        when (event) {
            LoginEvent.OnBackToEmptyState -> backToEmptyState()
            is LoginEvent.OnLoginUser -> loginWithCredentials(event.email, event.password)
            LoginEvent.OnExit -> performLogout()
            LoginEvent.OnExitAllDevices -> performLogoutAll()
            LoginEvent.OnEnterApp -> viewModelScope.launch { attemptAutoLogin() }
            LoginEvent.OnRefreshUser -> refreshUser()
        }
    }

    private fun refreshUser() {
        viewModelScope.launch {
            if (!loginRepository.hasStoredSession()) return@launch
            loginRepository.refreshUserData()
                .catch { /* ignored — keep current state */ }
                .collect { _loginUiState.value = UiState.Success(it) }
        }
    }

    private suspend fun attemptAutoLogin() {
        if (!loginRepository.hasStoredSession()) {
            _loginUiState.value = Idle()
            return
        }
        loginRepository.refreshUserData()
            .onStart { _loginUiState.value = UiState.Loading() }
            .catch {
                _loginUiState.value = Idle()
            }
            .collect { _loginUiState.value = UiState.Success(it) }
    }

    private fun loginWithCredentials(email: String, password: String) {
        viewModelScope.launch {
            loginRepository.login(email, password)
                .onStart { _loginUiState.value = UiState.Loading() }
                .catch { error ->
                    val message = if (error is HttpException && error.code() == 401) {
                        context.getString(R.string.error_invalid_credentials)
                    } else {
                        errorParser.parseError(error as? Exception ?: Exception(error))
                    }
                    _loginUiState.value = UiState.Error(message)
                }
                .collect { authResponse ->
                    _loginUiState.value = UiState.Success(authResponse)
                }
        }
    }

    private fun performLogout() {
        _loginUiState.value = Idle()
        viewModelScope.launch { loginRepository.logout() }
    }

    private fun performLogoutAll() {
        _loginUiState.value = Idle()
        viewModelScope.launch { loginRepository.logoutAll() }
    }

    private fun backToEmptyState() {
        _loginUiState.value = Idle()
    }
}
