package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.entity.DailyRecord
import com.example.data.entity.MedicationReminder
import com.example.data.entity.VisionSelfTest
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.appDao()

    val dailyRecords: StateFlow<List<DailyRecord>> = dao.getAllDailyRecordsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visionTests: StateFlow<List<VisionSelfTest>> = dao.getAllVisionTestsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<MedicationReminder>> = dao.getAllRemindersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val records = dao.getAllDailyRecordsFlow().first()
            if (records.isEmpty()) {
                seedInitialData()
            }
        }
    }

    private suspend fun seedInitialData() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()

        // Insert default reminders
        dao.insertReminder(MedicationReminder(medicineName = "玻璃酸钠滴眼液", dosage = "每次1滴 (润滑护眼)", reminderType = "眼药水", reminderTime = "08:30", isActive = true, isTakenToday = true))
        dao.insertReminder(MedicationReminder(medicineName = "卵磷脂络合碘片", dosage = "每次2片 (促进渗出吸收)", reminderType = "口服药", reminderTime = "12:30", isActive = true, isTakenToday = false))
        dao.insertReminder(MedicationReminder(medicineName = "康柏西普抗VEGF复查", dosage = "眼底检查与OCT扫盲", reminderType = "复查", reminderTime = "15:00", isActive = true, isTakenToday = false))
        dao.insertReminder(MedicationReminder(medicineName = "降糖眼药水/妥布霉素", dosage = "每次1滴 (注后防感染)", reminderType = "眼药水", reminderTime = "20:00", isActive = true, isTakenToday = false))

        // Insert 7 days of daily records
        for (i in 6 downTo 0) {
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val timestamp = cal.timeInMillis
            val dateStr = sdf.format(cal.time)

            val fasting = when (i) {
                0 -> 7.2f
                1 -> 15.6f // High glucose demonstration
                2 -> 8.4f
                3 -> 6.8f
                4 -> 12.1f
                5 -> 7.5f
                else -> 6.5f
            }
            val post = fasting + 2.5f

            val floaters = (i == 1 || i == 4)
            val blur = (i == 1)
            val flash = (i == 2)

            dao.insertOrUpdateDailyRecord(
                DailyRecord(
                    recordTimestamp = timestamp,
                    dateString = dateStr,
                    fastingGlucose = fasting,
                    postprandialGlucose = post,
                    systolicBp = 135 - i,
                    diastolicBp = 82,
                    hasFloaters = floaters,
                    hasFlashingLights = flash,
                    isVisionBlurred = blur,
                    hasShadow = (i == 1),
                    notes = if (i == 1) "今日血糖略高，眼前飞蚊明显增多" else "眼底感觉稳定"
                )
            )
        }

        // Insert sample vision tests
        dao.insertVisionTest(
            VisionSelfTest(
                testTimestamp = System.currentTimeMillis() - 86400000L * 2,
                dateString = sdf.format(Date(System.currentTimeMillis() - 86400000L * 2)),
                eyeSide = "左眼",
                hasDistortion = false,
                notes = "方格线条清晰笔直"
            )
        )
        dao.insertVisionTest(
            VisionSelfTest(
                testTimestamp = System.currentTimeMillis() - 86400000L * 4,
                dateString = sdf.format(Date(System.currentTimeMillis() - 86400000L * 4)),
                eyeSide = "右眼",
                hasDistortion = true,
                hasMissingArea = true,
                notes = "右上角线条略有波浪感，已标注",
                drawingLinesJson = "[[{\"first\":400.0,\"second\":300.0},{\"first\":450.0,\"second\":320.0},{\"first\":480.0,\"second\":360.0}]]"
            )
        )
    }

    fun recordGlucoseAndSymptoms(
        fasting: Float?,
        postprandial: Float?,
        systolic: Int?,
        diastolic: Int?,
        hasFloaters: Boolean,
        hasFlash: Boolean,
        hasBlur: Boolean,
        hasShadow: Boolean,
        notes: String
    ) {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = sdf.format(Date())
            val now = System.currentTimeMillis()

            val existing = dao.getDailyRecordByDate(todayStr)
            val newRecord = DailyRecord(
                id = existing?.id ?: 0L,
                recordTimestamp = now,
                dateString = todayStr,
                fastingGlucose = fasting ?: existing?.fastingGlucose,
                postprandialGlucose = postprandial ?: existing?.postprandialGlucose,
                systolicBp = systolic ?: existing?.systolicBp,
                diastolicBp = diastolic ?: existing?.diastolicBp,
                hasFloaters = hasFloaters,
                hasFlashingLights = hasFlash,
                isVisionBlurred = hasBlur,
                hasShadow = hasShadow,
                notes = notes.ifEmpty { existing?.notes ?: "" }
            )
            dao.insertOrUpdateDailyRecord(newRecord)
        }
    }

    fun addVisionSelfTest(eyeSide: String, hasDistortion: Boolean, hasMissing: Boolean, notes: String, drawingJson: String) {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val now = System.currentTimeMillis()
            dao.insertVisionTest(
                VisionSelfTest(
                    testTimestamp = now,
                    dateString = sdf.format(Date(now)),
                    eyeSide = eyeSide,
                    hasDistortion = hasDistortion,
                    hasMissingArea = hasMissing,
                    notes = notes,
                    drawingLinesJson = drawingJson
                )
            )
        }
    }

    fun toggleReminderTaken(reminder: MedicationReminder) {
        viewModelScope.launch {
            dao.updateReminderTakenStatus(reminder.id, !reminder.isTakenToday)
        }
    }

    fun addNewReminder(name: String, dosage: String, type: String, time: String) {
        viewModelScope.launch {
            dao.insertReminder(
                MedicationReminder(
                    medicineName = name,
                    dosage = dosage,
                    reminderType = type,
                    reminderTime = time,
                    isActive = true,
                    isTakenToday = false
                )
            )
        }
    }

    fun deleteReminder(reminder: MedicationReminder) {
        viewModelScope.launch {
            dao.deleteReminder(reminder)
        }
    }

    fun deleteRecord(record: DailyRecord) {
        viewModelScope.launch {
            dao.deleteDailyRecord(record)
        }
    }

    fun deleteVisionTest(test: VisionSelfTest) {
        viewModelScope.launch {
            dao.deleteVisionTest(test)
        }
    }
}
