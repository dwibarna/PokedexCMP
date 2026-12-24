package com.labs.pokedex_cmp.presentation.main.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.labs.pokedex_cmp.domain.model.Pokemon
import com.labs.pokedex_cmp.domain.usecase.pokemon.GetPokemonListUseCase
import com.labs.pokedex_cmp.domain.usecase.pokemon.LoadPagePokemonUseCase
import com.labs.pokedex_cmp.domain.usecase.pokemon.SearchPokemonUseCase
import com.labs.pokedex_cmp.domain.util.AppError
import com.labs.pokedex_cmp.domain.util.AppResult
import com.labs.pokedex_cmp.domain.util.toDisplayMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getPokemonListUseCase: GetPokemonListUseCase,
    private val loadPagePokemonUseCase: LoadPagePokemonUseCase,
    private val searchPokemonUseCase: SearchPokemonUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private var searchJob: Job? = null
    private var isLoadPage = false

    init {
        getListPokemon()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.ClearSearch -> clearSearch()
            HomeEvent.LoadMore -> {
                val stateValue = _state.value
                if (stateValue.isSearching.not() && stateValue.hasMore && stateValue.isLoadingMore.not() && stateValue.isLoading.not())
                    loadPage(isInitial = stateValue.pokemonList.isEmpty())
            }

            HomeEvent.Retry -> {
                val stateValue = _state.value
                if (stateValue.isSearching)
                    submitSearch()
                else
                    loadPage(isInitial = stateValue.pokemonList.isEmpty())
            }

            is HomeEvent.SearchQuery -> {
                _state.update { it.copy(searchQuery = event.query) }
                if (event.query.isBlank())
                    clearSearch()
            }

            HomeEvent.Search -> submitSearch()
        }
    }

    private fun submitSearch() {
        val query = _state.value.searchQuery.trim()
        if (query.isBlank()) {
            clearSearch()
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = searchPokemonUseCase(query)) {
                is AppResult.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        searchList = result.data,
                        errorMessage = null
                    )
                }

                is AppResult.Error -> _state.update {
                    it.copy(
                        isLoading = false,
                        searchList = emptyList(),
                        errorMessage = result.error.toDisplayMessage()
                    )
                }
            }
        }
    }

    private fun clearSearch() {
        searchJob?.cancel()
        _state.update {
            it.copy(
                searchQuery = "",
                searchList = emptyList(),
                isLoading = false,
                errorMessage = null
            )
        }
    }

    private fun getListPokemon() {
        viewModelScope.launch {
            getPokemonListUseCase().collect { list ->
                _state.update { it.copy(pokemonList = list) }
                if (isLoadPage.not() && list.isEmpty()) {
                    isLoadPage = true
                    loadPage(true)
                } else
                    isLoadPage = true
            }
        }
    }

    private fun loadPage(isInitial: Boolean) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = isInitial,
                    isLoadingMore = isInitial.not(),
                    errorMessage = null
                )
            }
            when (val result = loadPagePokemonUseCase()) {
                is AppResult.Error -> _state.update {
                    val hasCache =
                        (result.error == AppError.NoInternet || result.error == AppError.Timeout) &&
                                it.pokemonList.isNotEmpty()
                    it.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        isOffline = hasCache,
                        errorMessage = if (hasCache) null else result.error.toDisplayMessage()
                    )
                }

                is AppResult.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        hasMore = result.data,
                        isOffline = false,
                        errorMessage = null
                    )
                }
            }
        }
    }
}

data class HomeState(
    val pokemonList: List<Pokemon> = emptyList(),
    val searchQuery: String = "",
    val searchList: List<Pokemon> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val isOffline: Boolean = false,
    val errorMessage: String? = null
) {
    val isSearching: Boolean get() = searchQuery.isNotBlank()
    val visibleList: List<Pokemon>
        get() = if (isSearching) searchList else pokemonList
}

sealed interface HomeEvent {
    data object LoadMore : HomeEvent
    data class SearchQuery(val query: String) : HomeEvent
    data object Search : HomeEvent
    data object ClearSearch : HomeEvent
    data object Retry : HomeEvent
}