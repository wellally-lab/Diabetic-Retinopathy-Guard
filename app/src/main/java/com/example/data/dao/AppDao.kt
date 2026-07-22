package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.DailyRecord
import com.example.data.entity.MedicationReminder
import com.example.data.entity.VisionSelfTest
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- DailyRecord ---
    @Query("SELECT * FROM daily_records ORDER BY recordTimestamp DESC")
    fun getAllDailyRecordsFlow(): Flow<List<DailyRecord>>

    @Query("SELECT * FROM daily_records WHERE dateString = :dateStr LIMIT 1")
    suspend fun getDailyRecordByDate(dateStr: String): DailyRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDailyRecord(record: DailyRecord): Long

    @Delete
    suspend fun deleteDailyRecord(record: DailyRecord)

    // --- VisionSelfTest ---
    @Query("SELECT * FROM vision_self_tests ORDER BY testTimestamp DESC")
    fun getAllVisionTestsFlow(): Flow<List<VisionSelfTest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisionTest(test: VisionSelfTest): Long

    @Delete
    suspend fun deleteVisionTest(test: VisionSelfTest)

    // --- MedicationReminder ---
    @Query("SELECT * FROM medication_reminders ORDER BY reminderTime ASC")
    fun getAllRemindersFlow(): Flow<List<MedicationReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: MedicationReminder): Long

    @Query("UPDATE medication_reminders SET isTakenToday = :taken WHERE id = :id")
    suspend fun updateReminderTakenStatus(id: Long, taken: Boolean)

    @Query("UPDATE medication_reminders SET isTakenToday = 0")
    suspend fun resetAllRemindersTakenStatus()

    @Delete
    suspend fun deleteReminder(reminder: MedicationReminder)
}
