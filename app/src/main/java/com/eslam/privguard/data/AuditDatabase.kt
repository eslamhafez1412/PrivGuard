package com.eslam.privguard.data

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

@Entity(tableName = "audit_history")
data class AuditedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val riskScore: Int,
    val permissionsSnapshot: String, // الصلاحيات مفصولة بفاصلة
    val lastScannedTime: Long,
    val isNewAlert: Boolean = false // لتحديد التطبيقات المثبتة حديثاً
)

@Dao
interface AuditDao {
    @Query("SELECT * FROM audit_history ORDER BY riskScore DESC")
    fun getAllAuditedApps(): Flow<List<AuditedAppEntity>>

    @Query("SELECT * FROM audit_history WHERE packageName = :pkgName LIMIT 1")
    suspend fun getAppByPackage(pkgName: String): AuditedAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(app: AuditedAppEntity)

    @Query("UPDATE audit_history SET isNewAlert = 0 WHERE packageName = :pkgName")
    suspend fun dismissAlert(pkgName: String)
}

@Database(entities = [AuditedAppEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun auditDao(): AuditDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "privacy_auditor_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
