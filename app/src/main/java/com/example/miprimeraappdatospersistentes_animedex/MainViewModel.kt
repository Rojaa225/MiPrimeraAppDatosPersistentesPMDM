package com.example.miprimeraappdatospersistentes_animedex

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.miprimeraappdatospersistentes_animedex.data.local.database.AnimeDatabase
import com.example.miprimeraappdatospersistentes_animedex.data.local.entity.AnimeEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = Room.databaseBuilder(
        application,
        AnimeDatabase::class.java,
        "anime.db"
    ).createFromAsset("databases/anime.db").build()

    private val dao = database.animeDao()

    val topAnimeList: StateFlow<List<AnimeEntity>> = dao.topAnime(50)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
