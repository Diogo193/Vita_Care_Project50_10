package pt.upca.vita_care_project5010.data.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

enum class ReminderStatus {
    SCHEDULED,
    POSTPONED,
    TAKEN
}

@Entity(tableName = "user_meds")
data class UserMed(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicationId: String,
    val name: String,
    val ingredients: List<String>,
    val quantityPerDose: String = "1 comprimido",
    val daysOfWeek: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val hour: Int,
    val minute: Int,
    val alarmRequestCode: Int,
    val reminderStatus: ReminderStatus = ReminderStatus.SCHEDULED,
    val postponedUntilAt: Long? = null,
    val lastTakenAt: Long? = null
)

@Dao
interface UserMedDao {
    @Query("SELECT * FROM user_meds ORDER BY hour ASC, minute ASC")
    fun getAll(): Flow<List<UserMed>>

    @Query("SELECT * FROM user_meds WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UserMed?

    @Query("SELECT * FROM user_meds WHERE medicationId = :medicationId")
    suspend fun getByMedicationId(medicationId: String): List<UserMed>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(userMed: UserMed): Long

    @Update
    suspend fun update(userMed: UserMed)

    @Delete
    suspend fun delete(userMed: UserMed)

    @Query("DELETE FROM user_meds WHERE id = :id")
    suspend fun deleteById(id: Long)
}
