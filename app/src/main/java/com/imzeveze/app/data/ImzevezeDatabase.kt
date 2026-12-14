package com.imzeveze.app.data

import android.content.Context
import androidx.room.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromConditions(value: List<TriggerCondition>): String = gson.toJson(value)

    @TypeConverter
    fun toConditions(value: String): List<TriggerCondition> {
        val type = object : TypeToken<List<TriggerCondition>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromChecklist(value: List<ChecklistItem>): String = gson.toJson(value)

    @TypeConverter
    fun toChecklist(value: String): List<ChecklistItem> {
        val type = object : TypeToken<List<ChecklistItem>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromLogic(value: LogicOperator): String = value.name

    @TypeConverter
    fun toLogic(value: String): LogicOperator = runCatching { LogicOperator.valueOf(value) }.getOrDefault(LogicOperator.AND)

    @TypeConverter
    fun fromStatus(value: RuleStatus): String = value.name

    @TypeConverter
    fun toStatus(value: String): RuleStatus = runCatching { RuleStatus.valueOf(value) }.getOrDefault(RuleStatus.ACTIVE)
}

@Dao
interface RuleDao {
    @Query("SELECT * FROM rules ORDER BY createdAt DESC")
    fun observeAllRules(): Flow<List<ImzevezeRule>>

    @Query("SELECT * FROM rules WHERE enabled = 1 AND status != 'HISTORY'")
    suspend fun getActiveAndLockedRules(): List<ImzevezeRule>

    @Query("SELECT * FROM rules WHERE id = :id LIMIT 1")
    suspend fun getRuleById(id: String): ImzevezeRule?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: ImzevezeRule)

    @Delete
    suspend fun delete(rule: ImzevezeRule)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 100")
    fun observeRecentLogs(): Flow<List<ActivityLogEntry>>

    @Insert
    suspend fun insert(entry: ActivityLogEntry)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAll()
}

@Database(
    entities = [ImzevezeRule::class, ActivityLogEntry::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ImzevezeDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao
    abstract fun activityLogDao(): ActivityLogDao

    companion object {
        @Volatile private var INSTANCE: ImzevezeDatabase? = null

        fun getInstance(context: Context): ImzevezeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ImzevezeDatabase::class.java,
                    "imzeveze_planet_express.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
