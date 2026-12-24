package com.labs.pokedex_cmp.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.labs.pokedex_cmp.domain.usecase.auth.RegisterUseCase
import com.labs.pokedex_cmp.domain.util.AppResult
import com.labs.pokedex_cmp.domain.util.toDisplayMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.FullNameChanged -> _state.update {
                it.copy(fullName = event.value, errorMessage = null)
            }

            is RegisterEvent.UsernameChanged -> _state.update {
                it.copy(username = event.value, errorMessage = null)
            }

            is RegisterEvent.EmailChanged -> _state.update {
                it.copy(email = event.value, errorMessage = null)
            }

            is RegisterEvent.PasswordChanged -> _state.update {
                it.copy(password = event.value, errorMessage = null)
            }

            is RegisterEvent.ConfirmPasswordChanged -> _state.update {
                it.copy(confirmPassword = event.value, errorMessage = null)
            }

            RegisterEvent.TogglePasswordVisibility -> _state.update {
                it.copy(isPasswordVisible = !it.isPasswordVisible)
            }

            RegisterEvent.ToggleConfirmPasswordVisibility -> _state.update {
                it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible)
            }

            RegisterEvent.ResetSuccess -> _state.update { it.copy(isSuccess = false) }
            RegisterEvent.Submit -> submitRegister()
        }
    }

    private fun submitRegister() {
        val current = _state.value
        if (current.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val result = registerUseCase(
                fullName = current.fullName,
                username = current.username,
                email = current.email,
                password = current.password,
                confirmPassword = current.confirmPassword
            )
            when (result) {
                is AppResult.Success -> _state.update {
                    it.copy(isLoading = false, isSuccess = true)
                }

                is AppResult.Error -> _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.error.toDisplayMessage()
                    )
                }
            }
        }
    }
}


data class RegisterState(
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

sealed interface RegisterEvent {
    data class FullNameChanged(val value: String) : RegisterEvent
    data class UsernameChanged(val value: String) : RegisterEvent
    data class EmailChanged(val value: String) : RegisterEvent
    data class PasswordChanged(val value: String) : RegisterEvent
    data class ConfirmPasswordChanged(val value: String) : RegisterEvent
    data object TogglePasswordVisibility : RegisterEvent
    data object ToggleConfirmPasswordVisibility : RegisterEvent
    data object Submit : RegisterEvent
    data object ResetSuccess : RegisterEvent
}