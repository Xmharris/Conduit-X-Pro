package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val location: String = "",
    val defaultConduitType: String = "EMT",
    val defaultConduitSize: String = "3/4\"",
    val notes: String = "",
    val createdTimestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "saved_bends",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class SavedBendEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val bendType: String,
    val conduitType: String,
    val conduitSize: String,
    val angleDegrees: Double,
    val riseOrDepth: Double,
    val distanceToObstacle: Double,
    val mark1: Double,
    val mark2: Double,
    val mark3: Double = 0.0,
    val mark4: Double = 0.0,
    val shrink: Double,
    val takeUp: Double = 0.0,
    val multiplier: Double = 0.0,
    val notes: String = "",
    val createdTimestamp: Long = System.currentTimeMillis()
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY createdTimestamp DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)
}

@Dao
interface SavedBendDao {
    @Query("SELECT * FROM saved_bends WHERE projectId = :projectId ORDER BY createdTimestamp ASC")
    fun getBendsForProject(projectId: Long): Flow<List<SavedBendEntity>>

    @Query("SELECT * FROM saved_bends ORDER BY createdTimestamp DESC LIMIT 50")
    fun getRecentBends(): Flow<List<SavedBendEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBend(bend: SavedBendEntity): Long

    @Delete
    suspend fun deleteBend(bend: SavedBendEntity)

    @Query("DELETE FROM saved_bends WHERE projectId = :projectId")
    suspend fun deleteBendsForProject(projectId: Long)
}

@Database(
    entities = [ProjectEntity::class, SavedBendEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun savedBendDao(): SavedBendDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "conduit_pro.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
