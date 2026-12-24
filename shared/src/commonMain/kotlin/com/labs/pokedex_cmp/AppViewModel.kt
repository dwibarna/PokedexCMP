package com.labs.pokedex_cmp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.labs.pokedex_cmp.domain.model.User
import com.labs.pokedex_cmp.domain.usecase.auth.ObserveCurrentUserUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class AppViewModel(
    observeCurrentUserUseCase: ObserveCurrentUserUseCase
) : ViewModel() {
    val state: StateFlow<AppState> = observeCurrentUserUseCase()
        .map { user ->
            if (user != null)
                AppState.Login(user)
            else
                AppState.LogOut
        }
        .stateIn(
            scope = viewModelScope,
            initialValue = AppState.Loading,
            started = SharingStarted.WhileSubscribed(5000)
        )
}

sealed interface AppState {
    data object Loading : AppState
    data object LogOut : AppState
    data class Login(val user: User) : AppState
}