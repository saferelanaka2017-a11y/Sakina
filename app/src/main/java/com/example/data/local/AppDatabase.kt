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

@Entity(tableName = "favorite_ayahs")
data class FavoriteAyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val numberInSurah: Int,
    val text: String,
    val tafsir: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val label: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_duas")
data class CustomDuaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_state")
data class ReadingStateEntity(
    @PrimaryKey val id: Int = 1,
    val lastSurahNumber: Int = 1,
    val lastSurahName: String = "الفاتحة",
    val lastAyahNumber: Int = 1,
    val lastPage: Int = 1,
    val khatmaStartPage: Int = 1,
    val khatmaEndPage: Int = 21,
    val khatmaCompletedPages: Int = 1,
    val preferredTafsirId: String = "ar.muyassar",
    val preferredReciterId: String = "alafasy",
    val fontSizeSp: Float = 24f,
    val dailySalawatReminder: Boolean = true,
    val morningAdhkarReminder: Boolean = true,
    val eveningAdhkarReminder: Boolean = true,
    val dailyWirdReminder: Boolean = true,
    val morningTime: String = "06:30",
    val eveningTime: String = "18:00",
    val wirdTime: String = "21:00",
    val cardSignature: String = "",
    val selectedIconIndex: Int = 0,
    val nightModeReader: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbeeh_state")
data class TasbeehEntity(
    @PrimaryKey val dhikrId: Int,
    val title: String,
    val count: Int = 0,
    val target: Int = 33,
    val totalLifetime: Int = 0
)

@Entity(tableName = "cached_ayahs", primaryKeys = ["surahNumber", "numberInSurah"])
data class CachedAyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val text: String,
    val page: Int,
    val juz: Int,
    val tafsirMuyassar: String = ""
)

@Entity(tableName = "cached_tafsir", primaryKeys = ["surahNumber", "numberInSurah", "editionId"])
data class CachedTafsirEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val editionId: String,
    val text: String
)

@Entity(tableName = "hifz_progress")
data class HifzProgressEntity(
    @PrimaryKey val surahNumber: Int,
    val memorizedAyahs: Int = 0,
    val totalAyahs: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface MushafDao {
    @Query("SELECT * FROM favorite_ayahs ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteAyahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(item: FavoriteAyahEntity)

    @Query("DELETE FROM favorite_ayahs WHERE globalNumber = :globalNumber")
    suspend fun deleteFavorite(globalNumber: Int)

    @Query("SELECT * FROM reading_state WHERE id = 1")
    fun observeReadingState(): Flow<ReadingStateEntity?>

    @Query("SELECT * FROM reading_state WHERE id = 1")
    suspend fun getReadingStateOnce(): ReadingStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReadingState(state: ReadingStateEntity)

    @Query("SELECT * FROM tasbeeh_state ORDER BY dhikrId ASC")
    fun observeTasbeehList(): Flow<List<TasbeehEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTasbeeh(entity: TasbeehEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTasbeehDefaults(items: List<TasbeehEntity>)

    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getCachedSurahAyahs(surahNumber: Int): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheSurahAyahs(ayahs: List<CachedAyahEntity>)

    @Query("SELECT * FROM cached_ayahs")
    suspend fun getAllCachedAyahs(): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_tafsir WHERE surahNumber = :surahNumber AND editionId = :editionId ORDER BY numberInSurah ASC")
    suspend fun getCachedTafsir(surahNumber: Int, editionId: String): List<CachedTafsirEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheTafsirList(list: List<CachedTafsirEntity>)

    @Query("SELECT * FROM hifz_progress")
    fun observeHifzProgress(): Flow<List<HifzProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHifzProgress(entity: HifzProgressEntity)

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Int)

    @Query("SELECT * FROM custom_duas ORDER BY createdAt DESC")
    fun observeCustomDuas(): Flow<List<CustomDuaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomDua(dua: CustomDuaEntity)

    @Query("DELETE FROM custom_duas WHERE id = :id")
    suspend fun deleteCustomDua(id: Int)
}

@Database(
    entities = [
        FavoriteAyahEntity::class,
        ReadingStateEntity::class,
        TasbeehEntity::class,
        CachedAyahEntity::class,
        CachedTafsirEntity::class,
        HifzProgressEntity::class,
        BookmarkEntity::class,
        CustomDuaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mushafDao(): MushafDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "el_mushaf.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
