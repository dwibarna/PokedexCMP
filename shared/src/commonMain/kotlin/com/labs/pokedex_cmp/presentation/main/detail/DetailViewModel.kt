package com.labs.pokedex_cmp.presentation.main.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.labs.pokedex_cmp.domain.model.Pokemon
import com.labs.pokedex_cmp.domain.model.PokemonDetail
import com.labs.pokedex_cmp.domain.usecase.pokemon.GetPokemonDetailUseCase
import com.labs.pokedex_cmp.domain.util.AppResult
import com.labs.pokedex_cmp.domain.util.toDisplayMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    private val getPokemonDetailUseCase: GetPokemonDetailUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    fun onEvent(event: DetailEvent) {
        when (event) {
            is DetailEvent.LoadData -> fetchData(event.name)
            DetailEvent.Retry -> fetchData(_state.value.pokemonName)
        }
    }

    private fun fetchData(name: String) {
        if (name.isBlank()) return
        if (_state.value.detail?.name == name && _state.value.isLoading.not()) return

        viewModelScope.launch {
            _state.update {
                it.copy(
                    pokemonName = name,
                    isLoading = true,
                    errorMessage = null
                )
            }

            when (val data = getPokemonDetailUseCase(name)) {
                is AppResult.Error -> _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = data.error.toDisplayMessage()
                    )
                }

                is AppResult.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        detail = data.data
                    )
                }
            }
        }
    }
}

data class DetailState(
    val pokemonName: String = "",
    val detail: PokemonDetail? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface DetailEvent {
    data class LoadData(val name: String) : DetailEvent
    data object Retry : DetailEvent
}