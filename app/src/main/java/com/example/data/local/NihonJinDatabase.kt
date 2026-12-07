package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "unit_progress")
data class UnitProgressEntity(
    @PrimaryKey val unitKey: String, // e.g. "N5-1"
    val level: String,
    val unitNumber: Int,
    val bestScorePct: Int,
    val completed: Boolean
)

@Entity(tableName = "item_stats")
data class ItemStatEntity(
    @PrimaryKey val itemKey: String,
    val attempts: Int = 0,
    val correct: Int = 0,
    val wrongWeight: Double = 0.0,
    val streak: Int = 0,
    val ease: Double = 2.5,
    val intervalDays: Int = 0,
    val dueDate: String
)

@Entity(tableName = "daily_stats")
data class DailyStatEntity(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val attempts: Int = 0,
    val correct: Int = 0
)

@Entity(tableName = "mock_results")
data class MockResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val level: String,
    val section: String,
    val correct: Int,
    val total: Int
)

@Entity(tableName = "custom_questions")
data class CustomQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val level: String,
    val section: String,
    val question: String,
    val answer: String,
    val distractor1: String,
    val distractor2: String,
    val distractor3: String
)

@Dao
interface NihonJinDao {
    @Query("SELECT * FROM unit_progress")
    fun observeUnitProgress(): Flow<List<UnitProgressEntity>>

    @Query("SELECT * FROM unit_progress WHERE unitKey = :unitKey")
    suspend fun getUnitProgress(unitKey: String): UnitProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUnitProgress(entity: UnitProgressEntity)

    @Query("SELECT * FROM item_stats")
    fun observeItemStats(): Flow<List<ItemStatEntity>>

    @Query("SELECT * FROM item_stats")
    suspend fun getAllItemStats(): List<ItemStatEntity>

    @Query("SELECT * FROM item_stats WHERE itemKey = :key")
    suspend fun getItemStat(key: String): ItemStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItemStat(entity: ItemStatEntity)

    @Query("SELECT * FROM daily_stats ORDER BY date ASC")
    fun observeDailyStats(): Flow<List<DailyStatEntity>>

    @Query("SELECT * FROM daily_stats WHERE date = :date")
    suspend fun getDailyStat(date: String): DailyStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStat(entity: DailyStatEntity)

    @Query("SELECT * FROM mock_results ORDER BY id DESC LIMIT 30")
    fun observeMockResults(): Flow<List<MockResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockResult(entity: MockResultEntity)

    @Query("SELECT * FROM custom_questions ORDER BY id DESC")
    fun observeCustomQuestions(): Flow<List<CustomQuestionEntity>>

    @Query("SELECT * FROM custom_questions")
    suspend fun getAllCustomQuestions(): List<CustomQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuestion(entity: CustomQuestionEntity)

    @Query("DELETE FROM custom_questions WHERE id = :id")
    suspend fun deleteCustomQuestion(id: Long)
}

@Database(
    entities = [
        UnitProgressEntity::class,
        ItemStatEntity::class,
        DailyStatEntity::class,
        MockResultEntity::class,
        CustomQuestionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NihonJinDatabase : RoomDatabase() {
    abstract fun dao(): NihonJinDao

    companion object {
        @Volatile
        private var INSTANCE: NihonJinDatabase? = null

        fun getInstance(context: Context): NihonJinDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NihonJinDatabase::class.java,
                    "nihonjin_study.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
