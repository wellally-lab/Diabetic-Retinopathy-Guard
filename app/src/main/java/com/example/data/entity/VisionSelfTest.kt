package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vision_self_tests")
data class VisionSelfTest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val testTimestamp: Long,
    val dateString: String,
    val eyeSide: String, // "左眼" 或 "右眼"
    val hasDistortion: Boolean = false,
    val hasMissingArea: Boolean = false,
    val notes: String = "",
    val drawingLinesJson: String = "[]" // JSON string representing drawn strokes on Amsler grid
)
