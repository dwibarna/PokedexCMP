package com.labs.pokedex_cmp.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.labs.pokedex_cmp.domain.usecase.auth.LoginUseCase
import com.labs.pokedex_cmp.domain.util.AppResult
import com.labs.pokedex_cmp.domain.util.toDisplayMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onEvent(loginEvent: LoginEvent) {
        when (loginEvent) {
            is LoginEvent.IdentifierChanged -> _state.update {
                it.copy(usernameOrEmail = loginEvent.value, errorMessage = null)
            }

            is LoginEvent.PasswordChanged -> _state.update {
                it.copy(password = loginEvent.value, errorMessage = null)
            }

            LoginEvent.Submit -> submitLogin()
            LoginEvent.TogglePasswordVisibility -> _state.update {
                it.copy(isPasswordVisible = it.isPasswordVisible.not())
            }
        }
    }

    private fun submitLogin() {
        val current = _state.value
        if (current.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = loginUseCase(current.usernameOrEmail, current.password)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                }

                is AppResult.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.toDisplayMessage()
                        )
                    }
                }
            }
        }
    }
}

data class LoginState(
    val usernameOrEmail: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface LoginEvent {
    data class IdentifierChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data object TogglePasswordVisibility : LoginEvent
    data object Submit : LoginEvent
}