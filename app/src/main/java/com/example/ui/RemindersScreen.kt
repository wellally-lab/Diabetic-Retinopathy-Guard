package com.example.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.MedicationReminder
import com.example.ui.theme.CharcoalGrey
import com.example.ui.theme.CharcoalGreySecondary
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.LakeBlue
import com.example.ui.theme.LakeBlueDark
import com.example.ui.theme.LakeBlueLight
import com.example.ui.theme.MutedTerracotta
import com.example.ui.theme.TerracottaLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    reminders: List<MedicationReminder>,
    onToggleTaken: (MedicationReminder) -> Unit,
    onAddReminder: (String, String, String, String) -> Unit,
    onDeleteReminder: (MedicationReminder) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var showAddSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(CreamWhite)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "本地护眼时钟 · 纯离线",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalGrey
                        )
                        Text(
                            text = "每日眼药水与定期复诊打卡",
                            fontSize = 15.sp,
                            color = CharcoalGreySecondary
                        )
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showAddSheet = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LakeBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("add_reminder_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("新增提醒", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LakeBlueLight),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Alarm, contentDescription = null, tint = LakeBlue, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "提示：本时钟仅在手机本地运行，不会向云端上传任何用药隐私，请放心开启系统本地推送。",
                            fontSize = 14.sp,
                            color = LakeBlueDark,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            if (reminders.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Text("暂无提醒闹钟，点击右上角【新增提醒】创建", fontSize = 16.sp, color = CharcoalGreySecondary, textAlign = TextAlign.Center)
                    }
                }
            } else {
                items(reminders, key = { it.id }) { reminder ->
                    val isTaken = reminder.isTakenToday
                    val tagColor = when (reminder.reminderType) {
                        "眼药水" -> LakeBlue
                        "复查" -> MutedTerracotta
                        else -> CharcoalGrey
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isTaken) Color(0xFFF2F4F7) else Color.White
                        ),
                        border = if (!isTaken) androidx.compose.foundation.BorderStroke(1.5.dp, LakeBlue) else null,
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isTaken) 0.dp else 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                // Big Status Toggle Button
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleTaken(reminder)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isTaken) Color(0xFF10A37F) else LakeBlueLight,
                                    border = if (!isTaken) androidx.compose.foundation.BorderStroke(1.5.dp, LakeBlue) else null,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (isTaken) {
                                            Icon(Icons.Default.Check, contentDescription = "已用药", tint = Color.White, modifier = Modifier.size(32.dp))
                                        } else {
                                            Text("未滴", color = LakeBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = tagColor, shape = RoundedCornerShape(6.dp)) {
                                            Text(reminder.reminderType, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(reminder.reminderTime, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = if (isTaken) CharcoalGreySecondary else LakeBlueDark)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = reminder.medicineName,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isTaken) CharcoalGreySecondary else CharcoalGrey
                                    )
                                    Text(
                                        text = "用量：${reminder.dosage}",
                                        fontSize = 15.sp,
                                        color = CharcoalGreySecondary
                                    )
                                }
                            }

                            IconButton(onClick = { onDeleteReminder(reminder) }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "删除闹钟", tint = CharcoalGreySecondary)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CreamWhite
        ) {
            AddReminderContent(
                onSave = { name, dosage, type, time ->
                    onAddReminder(name, dosage, type, time)
                    showAddSheet = false
                },
                onCancel = { showAddSheet = false }
            )
        }
    }
}

@Composable
fun AddReminderContent(
    onSave: (String, String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    var medicineName by remember { mutableStateOf("玻璃酸钠滴眼液") }
    var dosage by remember { mutableStateOf("每次1滴 (润滑护眼)") }
    var selectedType by remember { mutableStateOf("眼药水") }
    var timeString by remember { mutableStateOf("09:00") }

    val commonDrops = listOf("玻璃酸钠滴眼液", "卵磷脂络合碘片", "康柏西普复查倒计时", "妥布霉素滴眼液", "聚乙二醇滴眼液")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("添加本地护眼与复查闹钟", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

        // Type Selectors
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("眼药水", "口服药", "复查").forEach { type ->
                val isSel = selectedType == type
                Surface(
                    onClick = { selectedType = type; haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSel) LakeBlue else Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) LakeBlue else Color(0xFFCCCCCC)),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(type, fontWeight = FontWeight.Bold, color = if (isSel) Color.White else CharcoalGrey, fontSize = 15.sp)
                    }
                }
            }
        }

        OutlinedTextField(
            value = medicineName,
            onValueChange = { medicineName = it },
            label = { Text("项目名称") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Quick Tags
        Text("快速选填项目：", fontSize = 14.sp, color = CharcoalGreySecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            commonDrops.take(3).forEach { drop ->
                Surface(
                    onClick = { medicineName = drop; haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                    shape = RoundedCornerShape(8.dp),
                    color = LakeBlueLight
                ) {
                    Text(drop.take(6) + "...", color = LakeBlueDark, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                }
            }
        }

        OutlinedTextField(
            value = dosage,
            onValueChange = { dosage = it },
            label = { Text("用量说明 / 备注") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = timeString,
            onValueChange = { timeString = it },
            label = { Text("提醒时间 (格式如 08:30 或 14:00)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E4E8), contentColor = CharcoalGrey),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("取消", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (medicineName.isNotBlank() && timeString.isNotBlank()) {
                        onSave(medicineName, dosage, selectedType, timeString)
                    }
                },
                modifier = Modifier.weight(2f).height(50.dp).testTag("save_reminder_button"),
                colors = ButtonDefaults.buttonColors(containerColor = LakeBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("保存闹钟", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
