package com.beberes.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.beberes.app.data.AppDatabase
import com.beberes.app.data.FolderStat
import com.beberes.app.data.MediaScanner
import com.beberes.app.data.TypeStat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeState(
    val scanning: Boolean = false,
    val types: List<TypeStat> = emptyList(),
    val folders: List<FolderStat> = emptyList(),
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).mediaDao()
    private val scanner = MediaScanner(app)

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init { refresh() }

    private fun refresh() = viewModelScope.launch {
        _state.value = _state.value.copy(types = dao.typeStats(), folders = dao.topFolders(10))
    }

    fun scan() = viewModelScope.launch {
        _state.value = _state.value.copy(scanning = true)
        dao.replaceAll(scanner.scan())
        _state.value = HomeState(false, dao.typeStats(), dao.topFolders(10))
    }
}
