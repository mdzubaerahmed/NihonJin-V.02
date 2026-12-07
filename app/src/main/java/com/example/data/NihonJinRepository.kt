package com.example.data

import com.example.data.local.CustomQuestionEntity
import com.example.data.local.DailyStatEntity
import com.example.data.local.ItemStatEntity
import com.example.data.local.MockResultEntity
import com.example.data.local.NihonJinDao
import com.example.data.local.UnitProgressEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefs
import com.example.data.local.todayIsoDate
import com.example.data.model.AppLanguage
import com.example.data.model.StudyDataset
import com.example.domain.SrsQuizEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NihonJinRepository(
    private val loader: AssetDatasetLoader,
    private val dao: NihonJinDao,
    private val prefsRepo: UserPreferencesRepository
) {
    suspend fun loadDataset(): StudyDataset = loader.load()

    val userPrefs: Flow<UserPrefs> = prefsRepo.userPrefs

    val unitProgressMap: Flow<Map<String, UnitProgressEntity>> =
        dao.observeUnitProgress().map { list -> list.associateBy { it.unitKey } }

    val itemStatsMap: Flow<Map<String, ItemStatEntity>> =
        dao.observeItemStats().map { list -> list.associateBy { it.itemKey } }

    val dailyStats: Flow<List<DailyStatEntity>> = dao.observeDailyStats()

    val mockResults: Flow<List<MockResultEntity>> = dao.observeMockResults()

    val customQuestions: Flow<List<CustomQuestionEntity>> = dao.observeCustomQuestions()

    suspend fun ensureStartDate() = prefsRepo.ensureStartDate()
    suspend fun setUserName(name: String) = prefsRepo.setUserName(name)
    suspend fun setLanguage(language: AppLanguage) = prefsRepo.setLanguage(language)
    suspend fun setDarkTheme(isDark: Boolean) = prefsRepo.setDarkTheme(isDark)

    suspend fun recordAnswer(itemKey: String?, isCorrect: Boolean) {
        val today = todayIsoDate()
        val daily = dao.getDailyStat(today) ?: DailyStatEntity(date = today)
        dao.upsertDailyStat(
            daily.copy(
                attempts = daily.attempts + 1,
                correct = daily.correct + if (isCorrect) 1 else 0
            )
        )
        if (!itemKey.isNullOrBlank()) {
            val existing = dao.getItemStat(itemKey)
            val updated = SrsQuizEngine.updateStat(existing, itemKey, isCorrect, today)
            dao.upsertItemStat(updated)
        }
    }

    suspend fun recordUnitCompletion(level: String, unitNumber: Int, scorePct: Int) {
        val key = "$level-$unitNumber"
        val prev = dao.getUnitProgress(key)
        val completed = (prev?.completed == true) || scorePct >= 90
        val best = maxOf(prev?.bestScorePct ?: 0, scorePct)
        dao.upsertUnitProgress(
            UnitProgressEntity(
                unitKey = key,
                level = level,
                unitNumber = unitNumber,
                bestScorePct = best,
                completed = completed
            )
        )
    }

    suspend fun recordMockResult(level: String, section: String, correct: Int, total: Int) {
        dao.insertMockResult(
            MockResultEntity(
                date = todayIsoDate(),
                level = level,
                section = section,
                correct = correct,
                total = total
            )
        )
    }

    suspend fun addCustomQuestion(
        level: String,
        section: String,
        question: String,
        answer: String,
        d1: String,
        d2: String,
        d3: String
    ) {
        dao.insertCustomQuestion(
            CustomQuestionEntity(
                level = level,
                section = section,
                question = question.trim(),
                answer = answer.trim(),
                distractor1 = d1.trim(),
                distractor2 = d2.trim(),
                distractor3 = d3.trim()
            )
        )
    }

    suspend fun deleteCustomQuestion(id: Long) {
        dao.deleteCustomQuestion(id)
    }
}
