package com.example.dogbreeds.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dogbreeds.data.BreedRepository
import com.example.dogbreeds.data.local.BreedEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class BreedListUiState(
    val breeds: List<BreedEntity> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

class DogViewModel(private val repository: BreedRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(false)
    private val _isRefreshing = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val listUiState: StateFlow<BreedListUiState> = combine(
        repository.getBreedsStream(),
        _searchQuery,
        _isLoading,
        _isRefreshing,
        _error
    ) { breeds, query, loading, refreshing, error ->
        val filtered = if (query.isBlank()) breeds
        else breeds.filter { it.name.contains(query, ignoreCase = true) }

        BreedListUiState(
            breeds = filtered,
            searchQuery = query,
            isLoading = loading && breeds.isEmpty(),
            isRefreshing = refreshing,
            errorMessage = if (breeds.isEmpty()) error else null
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BreedListUiState(isLoading = true))

    val favoritesState: StateFlow<List<BreedEntity>> = repository.getFavoritesStream()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadBreeds(isPullToRefresh = false)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun loadBreeds(isPullToRefresh: Boolean = true) {
        viewModelScope.launch {
            if (isPullToRefresh) _isRefreshing.value = true else _isLoading.value = true
            _error.value = null

            val result = repository.refreshBreeds()
            result.onFailure { throwable ->
                val url = (throwable as? retrofit2.HttpException)?.response()?.raw()?.request?.url
                _error.value = "Ошибка: ${throwable.message}\nURL: $url"
            }

            _isRefreshing.value = false
            _isLoading.value = false
        }
    }

    fun observeBreedDetails(breedId: Int): Flow<BreedEntity?> =
        repository.getBreedByIdStream(breedId)

    suspend fun loadGallery(breedId: Int, fallbackUrl: String): List<String> =
        repository.getBreedGallery(breedId, fallbackUrl)

    fun toggleFavorite(breed: BreedEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(breed)
        }
    }

    companion object {
        fun provideFactory(repository: BreedRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    DogViewModel(repository) as T
            }
    }
}
