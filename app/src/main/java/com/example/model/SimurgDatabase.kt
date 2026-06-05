package com.example.model

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "simurg_reports")
data class SimurgReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "sector") val sector: String,
    @ColumnInfo(name = "age") val age: Int,
    @ColumnInfo(name = "revenue") val revenue: Long,
    @ColumnInfo(name = "employees") val employees: Int,
    @ColumnInfo(name = "requested_credit") val requestedCredit: Long,
    @ColumnInfo(name = "existing_debt") val existingDebt: Long,
    @ColumnInfo(name = "score") val score: Int,
    @ColumnInfo(name = "grade") val grade: String,
    @ColumnInfo(name = "status") val status: String,
    @ColumnInfo(name = "summary") val summary: String,
    @ColumnInfo(name = "hash") val hash: String,
    @ColumnInfo(name = "block_number") val blockNumber: Int,
    @ColumnInfo(name = "strengths_json") val strengthsJson: String,
    @ColumnInfo(name = "risks_json") val risksJson: String,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
) {
    fun getStrengthsList(): List<String> {
        return if (strengthsJson.isEmpty()) emptyList() else strengthsJson.split("||")
    }

    fun getRisksList(): List<String> {
        return if (risksJson.isEmpty()) emptyList() else risksJson.split("||")
    }
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM simurg_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<SimurgReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: SimurgReport)

    @Query("DELETE FROM simurg_reports")
    suspend fun clearAll()
}

@Database(entities = [SimurgReport::class], version = 1, exportSchema = false)
abstract class SimurgDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao

    companion object {
        @Volatile
        private var INSTANCE: SimurgDatabase? = null

        fun getDatabase(context: Context): SimurgDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SimurgDatabase::class.java,
                    "simurg_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
