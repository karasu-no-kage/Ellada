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

@Entity(tableName = "study_progress")
data class StudyProgressEntity(
  @PrimaryKey val itemId: String,
  val sectionId: String,
  val isMastered: Boolean = false,
  val isBookmarked: Boolean = false,
  val timesCorrect: Int = 0,
  val timesWrong: Int = 0,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val modeLabel: String,
  val score: Int,
  val total: Int,
  val timestamp: Long = System.currentTimeMillis(),
)

@Dao
interface StudyDao {
  @Query("SELECT * FROM study_progress")
  fun observeAllProgress(): Flow<List<StudyProgressEntity>>

  @Query("SELECT * FROM study_progress WHERE itemId = :itemId LIMIT 1")
  suspend fun getProgress(itemId: String): StudyProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProgress(entity: StudyProgressEntity)

  @Query("DELETE FROM study_progress")
  suspend fun clearProgress()

  @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC LIMIT 20")
  fun observeRecentAttempts(): Flow<List<QuizAttemptEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAttempt(attempt: QuizAttemptEntity)
}

@Database(
  entities = [StudyProgressEntity::class, QuizAttemptEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class StudyDatabase : RoomDatabase() {
  abstract fun studyDao(): StudyDao

  companion object {
    @Volatile
    private var INSTANCE: StudyDatabase? = null

    fun getInstance(context: Context): StudyDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          StudyDatabase::class.java,
          "ellada_study.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
