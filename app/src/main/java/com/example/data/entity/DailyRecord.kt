package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_records")
data class DailyRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recordTimestamp: Long,
    val dateString: String, // e.g. "2026-06-26"
    val fastingGlucose: Float? = null,
    val postprandialGlucose: Float? = null,
    val systolicBp: Int? = null,
    val diastolicBp: Int? = null,
    val hasFloaters: Boolean = false,       // 飞蚊症频发
    val hasFlashingLights: Boolean = false, // 闪光感
    val isVisionBlurred: Boolean = false,   // 视物模糊加重
    val hasShadow: Boolean = false,         // 黑影遮挡
    val notes: String = ""
)
