package com.example.data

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
import com.example.model.WatchfaceConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Entity(tableName = "watchfaces")
data class WatchfaceEntity(
  @PrimaryKey val id: String,
  val name: String,
  val category: String,
  val isFavorite: Boolean,
  val isBuiltIn: Boolean,
  val updatedAt: Long,
  val configJson: String,
)

@Dao
interface WatchfaceDao {
  @Query("SELECT * FROM watchfaces ORDER BY isFavorite DESC, isBuiltIn ASC, updatedAt DESC")
  fun observeAll(): Flow<List<WatchfaceEntity>>

  @Query("SELECT * FROM watchfaces WHERE isBuiltIn = 1")
  suspend fun getBuiltInRows(): List<WatchfaceEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: WatchfaceEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(entities: List<WatchfaceEntity>)

  @Query("DELETE FROM watchfaces WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM watchfaces WHERE isBuiltIn = 1 AND id NOT IN (:validIds)")
  suspend fun deleteObsoleteBuiltIns(validIds: List<String>)
}

@Database(entities = [WatchfaceEntity::class], version = 1, exportSchema = false)
abstract class WatchfaceDatabase : RoomDatabase() {
  abstract fun watchfaceDao(): WatchfaceDao

  companion object {
    @Volatile private var instance: WatchfaceDatabase? = null

    fun getInstance(context: Context): WatchfaceDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                WatchfaceDatabase::class.java,
                "watch_studio_db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}

class WatchfaceRepository(
  private val dao: WatchfaceDao,
) {
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val adapter = moshi.adapter(WatchfaceConfig::class.java)

  val watchfaces: Flow<List<WatchfaceConfig>> =
    dao.observeAll()
      .map { rows ->
        rows.mapNotNull { row ->
          runCatching { adapter.fromJson(row.configJson) }
            .getOrNull()
            ?.copy(isFavorite = row.isFavorite)
        }
      }
      .flowOn(Dispatchers.Default)

  suspend fun ensureSeeded(defaults: List<WatchfaceConfig>) {
    withContext(Dispatchers.Default) {
      val existingFavorites = dao.getBuiltInRows().associate { it.id to it.isFavorite }
      val validIds = defaults.map { it.id }
      if (validIds.isNotEmpty()) {
        dao.deleteObsoleteBuiltIns(validIds)
      }
      val synced =
        defaults.mapIndexed { idx, preset ->
          val fav = existingFavorites[preset.id] ?: preset.isFavorite
          preset.copy(
            isFavorite = fav,
            updatedAt = 1_000_000L - idx * 100L,
          ).toEntity()
        }
      dao.upsertAll(synced)
    }
  }

  suspend fun save(config: WatchfaceConfig) {
    val entity =
      withContext(Dispatchers.Default) {
        config.copy(updatedAt = System.currentTimeMillis()).toEntity()
      }
    dao.upsert(entity)
  }

  suspend fun delete(id: String) {
    dao.deleteById(id)
  }

  suspend fun toggleFavorite(config: WatchfaceConfig) {
    val entity =
      withContext(Dispatchers.Default) {
        config.copy(isFavorite = !config.isFavorite).toEntity()
      }
    dao.upsert(entity)
  }

  private fun WatchfaceConfig.toEntity(): WatchfaceEntity =
    WatchfaceEntity(
      id = id,
      name = name,
      category = category.name,
      isFavorite = isFavorite,
      isBuiltIn = isBuiltIn,
      updatedAt = updatedAt,
      configJson = adapter.toJson(this),
    )
}
