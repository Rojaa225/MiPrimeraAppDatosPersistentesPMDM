package com.example.miprimeraappdatospersistentes_animedex.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miprimeraappdatospersistentes_animedex.data.local.dao.AnimeDao
import com.example.miprimeraappdatospersistentes_animedex.data.local.dao.AnimeWithGenres
import com.example.miprimeraappdatospersistentes_animedex.data.local.dao.CharacterWithVoice
import com.example.miprimeraappdatospersistentes_animedex.data.local.entity.CompanyEntity
import kotlinx.coroutines.flow.*

class DetailViewModel(
    private val animeId: Int,
    private val dao: AnimeDao
) : ViewModel() {
    val animeDetail: StateFlow<AnimeWithGenres?> = dao.detail(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val characters: StateFlow<List<CharacterWithVoice>> = dao.charactersWithVoice(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val studio: StateFlow<CompanyEntity?> = dao.studioForAnime(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
