package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StudyCatalog
import com.example.data.StudyRepository
import com.example.data.Subject
import com.example.data.ThemePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Ready(val catalog: StudyCatalog) : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudyRepository(application)
    private val themePrefs = ThemePreferences(application)

    private val _uiState = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    val savedDarkMode: StateFlow<Boolean?> = themePrefs.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        load()
    }

    fun load() {
        _uiState.value = CatalogUiState.Loading
        viewModelScope.launch {
            runCatching { repository.loadCatalog() }
                .onSuccess { _uiState.value = CatalogUiState.Ready(it) }
                .onFailure { _uiState.value = CatalogUiState.Error(it.localizedMessage ?: "تعذّر تحميل بيانات المواد") }
        }
    }

    fun getSubject(slug: String): Subject? {
        val state = _uiState.value
        return if (state is CatalogUiState.Ready) {
            state.catalog.subjects.find { it.slug == slug }
        } else {
            null
        }
    }

    suspend fun getCachedPdf(assetPath: String): File = repository.ensureCachedPdf(assetPath)

    fun toggleDarkMode(currentDark: Boolean) {
        viewModelScope.launch {
            themePrefs.setDarkMode(!currentDark)
        }
    }
}
