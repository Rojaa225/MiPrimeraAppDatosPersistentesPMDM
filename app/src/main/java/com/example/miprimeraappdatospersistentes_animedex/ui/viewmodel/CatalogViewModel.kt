package com.example.miprimeraappdatospersistentes_animedex.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miprimeraappdatospersistentes_animedex.data.local.dao.AnimeDao
import com.example.miprimeraappdatospersistentes_animedex.data.local.entity.AnimeEntity
import com.example.miprimeraappdatospersistentes_animedex.data.repository.SettingsRepository
import com.example.miprimeraappdatospersistentes_animedex.data.repository.SortOrder
import com.example.miprimeraappdatospersistentes_animedex.data.repository.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CatalogViewModel(
    private val dao: AnimeDao,
    private val settingsRepo: SettingsRepository
) : ViewModel() {
    val query = MutableStateFlow("")
    val showFavoritesOnly = MutableStateFlow(false)

    val settings: StateFlow<UserSettings> = settingsRepo.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserSettings(SortOrder.RANK, 0f, false, emptySet())
    )

    val animes: StateFlow<List<AnimeEntity>> = combine(
        query.debounce(300),
        settingsRepo.settings
    ) { text, userSettings ->
        Pair(text, userSettings)
    }.flatMapLatest { (text, userSettings) ->
        dao.search(text, userSettings.minScore.toDouble(), userSettings.sort.name)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredAnimes: StateFlow<List<AnimeEntity>> = combine(
        animes,
        settingsRepo.settings,
        showFavoritesOnly
    ) { animeList, userSettings, onlyFavs ->
        if (onlyFavs) {
            animeList.filter { it.animeId in userSettings.favorites }
        } else {
            animeList
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setSort(sort: SortOrder) {
        viewModelScope.launch { settingsRepo.setSort(sort) }
    }

    fun setMinScore(score: Float) {
        viewModelScope.launch { settingsRepo.setMinScore(score) }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { settingsRepo.setDarkTheme(dark) }
    }

    fun toggleFavorite(id: Int) {
        viewModelScope.launch { settingsRepo.toggleFavorite(id) }
    }
}
