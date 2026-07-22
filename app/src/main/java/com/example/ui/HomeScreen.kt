package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.entity.DailyRecord
import com.example.data.entity.MedicationReminder
import com.example.ui.theme.CharcoalGrey
import com.example.ui.theme.CharcoalGreySecondary
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.LakeBlue
import com.example.ui.theme.LakeBlueDark
import com.example.ui.theme.LakeBlueLight
import com.example.ui.theme.MutedTerracotta
import com.example.ui.theme.TerracottaLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    dailyRecords: List<DailyRecord>,
    reminders: List<MedicationReminder>,
    onNavigateToAmsler: () -> Unit,
    onSaveRecord: (Float, Float, Int, Int, Boolean, Boolean, Boolean, Boolean, String) -> Unit,
    onToggleReminder: (MedicationReminder) -> Unit,
    onDeleteRecord: (DailyRecord) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var showLogSheet by remember { mutableStateOf(false) }

    val nextReminder = reminders.firstOrNull { it.isActive && !it.isTakenToday }
    val todayRecord = remember(dailyRecords) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        dailyRecords.firstOrNull { it.dateString == todayStr }
    }

    Box(modifier = Modifier.fillMaxSize().background(CreamWhite)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                // Top Header & Greeting
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "早上好，糖友",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalGrey
                        )
                        Text(
                            text = SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE).format(Date()),
                            fontSize = 16.sp,
                            color = CharcoalGreySecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LakeBlueLight,
                        modifier = Modifier.clickable { showLogSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = LakeBlue, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("快速打卡", color = LakeBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }

            // Hero Banner Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner_1782461956465),
                            contentDescription = "明眸控糖医疗插画",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x881D485E))
                                .padding(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = "明眸控糖 · 本地双效管理",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "稳住血糖指标，呵护眼底视力。离线存储，隐私安全。",
                                    color = Color(0xFFE5F0F5),
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // Next Eye Drop Reminder Banner (if any)
            if (nextReminder != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LakeBlueLight),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, LakeBlue)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = "滴药提醒",
                                tint = LakeBlue,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "今日用药提醒 (${nextReminder.reminderTime})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = LakeBlueDark
                                )
                                Text(
                                    text = "${nextReminder.medicineName} - ${nextReminder.dosage}",
                                    fontSize = 15.sp,
                                    color = CharcoalGrey
                                )
                            }
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleReminder(nextReminder)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LakeBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("打卡滴药", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Dual Action Big Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Action 1: Record Glucose & Symptoms
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp)
                            .testTag("log_daily_button")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showLogSheet = true
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = LakeBlue),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0x33FFFFFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            Column {
                                Text("记录双效日记", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text(if (todayRecord != null) "今日已记，可修改" else "记录血糖与飞蚊感", color = Color(0xFFCFE5F0), fontSize = 13.sp)
                            }
                        }
                    }

                    // Action 2: Amsler Grid Test
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp)
                            .testTag("start_amsler_button")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNavigateToAmsler()
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CharcoalGrey),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0x33FFFFFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            Column {
                                Text("阿姆斯勒自测", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text("单眼查方格扭曲", color = Color(0xFFCCCCCC), fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Recent Daily Records Header
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("近期双效日记", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)
                    Text("共${dailyRecords.size}条记录", fontSize = 14.sp, color = CharcoalGreySecondary)
                }
            }

            // Daily Records Feed
            if (dailyRecords.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("暂无日记记录，点击上方【记录双效日记】开始", fontSize = 16.sp, color = CharcoalGreySecondary, textAlign = TextAlign.Center)
                    }
                }
            } else {
                items(dailyRecords, key = { it.id }) { record ->
                    val isAbnormalGlucose = (record.fastingGlucose ?: 0f) > 10.0f || (record.postprandialGlucose ?: 0f) > 12.0f
                    val hasSymptoms = record.hasFloaters || record.hasFlashingLights || record.isVisionBlurred || record.hasShadow

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isAbnormalGlucose || hasSymptoms) TerracottaLight else Color.White
                        ),
                        border = if (isAbnormalGlucose || hasSymptoms) androidx.compose.foundation.BorderStroke(1.dp, MutedTerracotta) else null,
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = record.dateString,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = CharcoalGrey
                                    )
                                    if (isAbnormalGlucose || hasSymptoms) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(color = MutedTerracotta, shape = RoundedCornerShape(6.dp)) {
                                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("需关注", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                IconButton(onClick = { onDeleteRecord(record) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "删除记录", tint = CharcoalGreySecondary)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Glucose Stats
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                record.fastingGlucose?.let { fasting ->
                                    val isHigh = fasting > 7.0f
                                    Column(modifier = Modifier.weight(1f).background(Color(0xFFF5F6F8), RoundedCornerShape(10.dp)).padding(12.dp)) {
                                        Text("空腹血糖", fontSize = 13.sp, color = CharcoalGreySecondary)
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = String.format("%.1f", fasting),
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isHigh) MutedTerracotta else LakeBlueDark
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("mmol/L", fontSize = 12.sp, color = CharcoalGreySecondary, modifier = Modifier.padding(bottom = 3.dp))
                                        }
                                    }
                                }

                                record.postprandialGlucose?.let { post ->
                                    val isHigh = post > 10.0f
                                    Column(modifier = Modifier.weight(1f).background(Color(0xFFF5F6F8), RoundedCornerShape(10.dp)).padding(12.dp)) {
                                        Text("餐后血糖", fontSize = 13.sp, color = CharcoalGreySecondary)
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = String.format("%.1f", post),
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isHigh) MutedTerracotta else LakeBlueDark
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("mmol/L", fontSize = 12.sp, color = CharcoalGreySecondary, modifier = Modifier.padding(bottom = 3.dp))
                                        }
                                    }
                                }
                            }

                            // Eye Symptoms Tags
                            if (hasSymptoms) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("今日眼部自我感觉：", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (record.hasFloaters) SymptomTag("🦟 飞蚊症频发", MutedTerracotta)
                                    if (record.hasFlashingLights) SymptomTag("⚡ 闪光感", MutedTerracotta)
                                    if (record.isVisionBlurred) SymptomTag("👓 视物模糊", MutedTerracotta)
                                    if (record.hasShadow) SymptomTag("⬛ 黑影遮挡", MutedTerracotta)
                                }
                            } else {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LakeBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("眼部无飞蚊或闪光黑影感，状态平稳", fontSize = 14.sp, color = LakeBlueDark)
                                }
                            }

                            if (record.notes.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("备注：${record.notes}", fontSize = 14.sp, color = CharcoalGreySecondary)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    // Modal Bottom Sheet for Recording
    if (showLogSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLogSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CreamWhite
        ) {
            RecordDialogContent(
                initialRecord = todayRecord,
                onSave = { fasting, post, sys, dia, floaters, flash, blur, shadow, notes ->
                    onSaveRecord(fasting, post, sys, dia, floaters, flash, blur, shadow, notes)
                    showLogSheet = false
                },
                onCancel = { showLogSheet = false }
            )
        }
    }
}

@Composable
fun SymptomTag(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun RecordDialogContent(
    initialRecord: DailyRecord?,
    onSave: (Float, Float, Int, Int, Boolean, Boolean, Boolean, Boolean, String) -> Unit,
    onCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    var fastingGlucose by remember { mutableFloatStateOf(initialRecord?.fastingGlucose ?: 6.5f) }
    var postprandialGlucose by remember { mutableFloatStateOf(initialRecord?.postprandialGlucose ?: fastingGlucose + 2.0f) }
    var systolicBp by remember { mutableStateOf(initialRecord?.systolicBp ?: 128) }
    var diastolicBp by remember { mutableStateOf(initialRecord?.diastolicBp ?: 80) }

    var hasFloaters by remember { mutableStateOf(initialRecord?.hasFloaters ?: false) }
    var hasFlash by remember { mutableStateOf(initialRecord?.hasFlashingLights ?: false) }
    var hasBlur by remember { mutableStateOf(initialRecord?.isVisionBlurred ?: false) }
    var hasShadow by remember { mutableStateOf(initialRecord?.hasShadow ?: false) }
    var notes by remember { mutableStateOf(initialRecord?.notes ?: "") }

    val isDangerFasting = fastingGlucose > 15.0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = if (initialRecord != null) "修改今日双效指标" else "记录今日双效指标",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = CharcoalGrey,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        HorizontalDivider(color = Color(0xFFE0E2E5))

        // Section 1: Endocrine / Blood Glucose (Tactile Slider)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("空腹血糖数值", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)
                Text(
                    text = String.format("%.1f mmol/L", fastingGlucose),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDangerFasting) MutedTerracotta else LakeBlue
                )
            }
            if (isDangerFasting) {
                Text("⚠️ 注意：血糖高于15.0 mmol/L，微血管破裂及飞蚊症风险显著加剧！", fontSize = 14.sp, color = MutedTerracotta, fontWeight = FontWeight.Bold)
            }
            Slider(
                value = fastingGlucose,
                onValueChange = {
                    val prevInt = fastingGlucose.toInt()
                    fastingGlucose = it
                    if (it.toInt() != prevInt) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                },
                valueRange = 3.0f..25.0f,
                steps = 220,
                colors = SliderDefaults.colors(
                    thumbColor = if (isDangerFasting) MutedTerracotta else LakeBlue,
                    activeTrackColor = if (isDangerFasting) MutedTerracotta else LakeBlue
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("餐后两小时血糖", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)
                Text(
                    text = String.format("%.1f mmol/L", postprandialGlucose),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (postprandialGlucose > 15f) MutedTerracotta else LakeBlueDark
                )
            }
            Slider(
                value = postprandialGlucose,
                onValueChange = { postprandialGlucose = it },
                valueRange = 3.0f..30.0f,
                colors = SliderDefaults.colors(thumbColor = LakeBlueDark, activeTrackColor = LakeBlueDark)
            )
        }

        HorizontalDivider(color = Color(0xFFE0E2E5))

        // Section 2: Diabetic Retinopathy Eye Symptoms (Big Checkboxes)
        Text("今日眼部感觉如何？(可多选)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BigSymptomCheckbox("🦟 眼前小黑蚊/黑点增多 (飞蚊症)", hasFloaters) { hasFloaters = it; haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
            BigSymptomCheckbox("⚡ 闭眼或转眼时有闪光感", hasFlash) { hasFlash = it; haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
            BigSymptomCheckbox("👓 看文字或直线发雾、模糊", hasBlur) { hasBlur = it; haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
            BigSymptomCheckbox("⬛ 视野中出现固定黑影遮挡", hasShadow) { hasShadow = it; haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("补充文字备注 (如：刚测完OCT / 滴了眼药水)") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E4E8), contentColor = CharcoalGrey),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("取消", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(fastingGlucose, postprandialGlucose, systolicBp, diastolicBp, hasFloaters, hasFlash, hasBlur, hasShadow, notes)
                },
                modifier = Modifier.weight(2f).height(54.dp).testTag("confirm_save_button"),
                colors = ButtonDefaults.buttonColors(containerColor = LakeBlue),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("保存本地日记", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BigSymptomCheckbox(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        shape = RoundedCornerShape(14.dp),
        color = if (checked) TerracottaLight else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, if (checked) MutedTerracotta else Color(0xFFD0D4D9)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(checkedColor = MutedTerracotta)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
                color = if (checked) MutedTerracotta else CharcoalGrey
            )
        }
    }
}
