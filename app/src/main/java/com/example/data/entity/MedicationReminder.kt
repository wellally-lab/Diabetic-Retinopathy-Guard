package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_reminders")
data class MedicationReminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicineName: String,
    val dosage: String,
    val reminderType: String, // "眼药水" 或 "口服药" 或 "复查"
    val reminderTime: String, // e.g. "08:30"
    val isActive: Boolean = true,
    val isTakenToday: Boolean = false
)
