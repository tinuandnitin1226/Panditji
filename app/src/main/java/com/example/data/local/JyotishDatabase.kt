package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "birth_profiles")
data class BirthProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val birthDateIso: String,   // yyyy-MM-dd
    val birthTime24: String,    // HH:mm
    val birthCity: String,
    val timezoneLabel: String,
    val targetRole: String,
    val experienceLevel: String,
    val isDemoDefault: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_timings")
data class SavedTimingEntity(
    @PrimaryKey val slotId: String,
    val category: String,       // "INTERVIEW" or "HR"
    val title: String,
    val dateLabel: String,
    val timeRange: String,
    val score: Int,
    val qualityName: String,
    val rulerLabel: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface BirthProfileDao {
    @Query("SELECT * FROM birth_profiles WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<BirthProfileEntity?>

    @Query("SELECT * FROM birth_profiles WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): BirthProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: BirthProfileEntity)
}

@Dao
interface SavedTimingDao {
    @Query("SELECT * FROM saved_timings ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<SavedTimingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(item: SavedTimingEntity)

    @Query("DELETE FROM saved_timings WHERE slotId = :slotId")
    suspend fun deleteById(slotId: String)
}

@Database(
    entities = [BirthProfileEntity::class, SavedTimingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class JyotishDatabase : RoomDatabase() {
    abstract fun birthProfileDao(): BirthProfileDao
    abstract fun savedTimingDao(): SavedTimingDao

    companion object {
        @Volatile
        private var INSTANCE: JyotishDatabase? = null

        fun getInstance(context: Context): JyotishDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JyotishDatabase::class.java,
                    "career_jyotish_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class ThemePreferenceStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("career_jyotish_prefs", Context.MODE_PRIVATE)

    fun loadThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, ThemeMode.DARK.name)
        return ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.DARK
    }

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
