package com.labs.pokedex_cmp.presentation.main.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.labs.pokedex_cmp.domain.model.User
import com.labs.pokedex_cmp.domain.usecase.auth.LogoutUseCase
import com.labs.pokedex_cmp.domain.usecase.auth.ObserveCurrentUserUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
): ViewModel() {

    val currentUser: StateFlow<User?> = observeCurrentUserUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
        }
    }
}


