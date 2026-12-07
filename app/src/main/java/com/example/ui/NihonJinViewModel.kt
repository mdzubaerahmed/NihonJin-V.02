package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AssetDatasetLoader
import com.example.data.NihonJinRepository
import com.example.data.local.CustomQuestionEntity
import com.example.data.local.DailyStatEntity
import com.example.data.local.ItemStatEntity
import com.example.data.local.MockResultEntity
import com.example.data.local.NihonJinDatabase
import com.example.data.local.UnitProgressEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefs
import com.example.data.model.AppLanguage
import com.example.data.model.StudyDataset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DatasetUiState {
    data object Loading : DatasetUiState
    data class Ready(val dataset: StudyDataset) : DatasetUiState
    data class Error(val message: String) : DatasetUiState
}

class NihonJinViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NihonJinRepository(
        loader = AssetDatasetLoader(application),
        dao = NihonJinDatabase.getInstance(application).dao(),
        prefsRepo = UserPreferencesRepository(application)
    )

    private val _datasetState = MutableStateFlow<DatasetUiState>(DatasetUiState.Loading)
    val datasetState: StateFlow<DatasetUiState> = _datasetState.asStateFlow()

    val userPrefs: StateFlow<UserPrefs> = repository.userPrefs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserPrefs()
    )

    val unitProgress: StateFlow<Map<String, UnitProgressEntity>> = repository.unitProgressMap.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyMap()
    )

    val itemStats: StateFlow<Map<String, ItemStatEntity>> = repository.itemStatsMap.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyMap()
    )

    val dailyStats: StateFlow<List<DailyStatEntity>> = repository.dailyStats.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val mockResults: StateFlow<List<MockResultEntity>> = repository.mockResults.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val customQuestions: StateFlow<List<CustomQuestionEntity>> = repository.customQuestions.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    init {
        viewModelScope.launch {
            repository.ensureStartDate()
            try {
                val data = repository.loadDataset()
                _datasetState.value = DatasetUiState.Ready(data)
            } catch (e: Exception) {
                _datasetState.value = DatasetUiState.Error(e.message ?: "Failed to load study data")
            }
        }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { repository.setUserName(name) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun toggleTheme() {
        viewModelScope.launch { repository.setDarkTheme(!userPrefs.value.isDarkTheme) }
    }

    fun recordAnswer(itemKey: String?, isCorrect: Boolean) {
        viewModelScope.launch { repository.recordAnswer(itemKey, isCorrect) }
    }

    fun completeUnit(level: String, unitNumber: Int, scorePct: Int) {
        viewModelScope.launch { repository.recordUnitCompletion(level, unitNumber, scorePct) }
    }

    fun saveMockResult(level: String, section: String, correct: Int, total: Int) {
        viewModelScope.launch { repository.recordMockResult(level, section, correct, total) }
    }

    fun addCustomQuestion(
        level: String,
        section: String,
        question: String,
        answer: String,
        d1: String,
        d2: String,
        d3: String
    ) {
        viewModelScope.launch {
            repository.addCustomQuestion(level, section, question, answer, d1, d2, d3)
        }
    }

    fun deleteCustomQuestion(id: Long) {
        viewModelScope.launch { repository.deleteCustomQuestion(id) }
    }
}
