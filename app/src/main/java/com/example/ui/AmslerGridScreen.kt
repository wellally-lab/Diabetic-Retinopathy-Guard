package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.VisionSelfTest
import com.example.ui.theme.CharcoalGrey
import com.example.ui.theme.CharcoalGreySecondary
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.LakeBlue
import com.example.ui.theme.LakeBlueDark
import com.example.ui.theme.LakeBlueLight
import com.example.ui.theme.MutedTerracotta
import com.example.ui.theme.TerracottaLight

@Composable
fun AmslerGridScreen(
    visionTests: List<VisionSelfTest>,
    onSaveTest: (String, Boolean, Boolean, String, String) -> Unit,
    onDeleteTest: (VisionSelfTest) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    var selectedEye by remember { mutableStateOf("右眼") }
    var hasDistortion by remember { mutableStateOf(false) }
    var hasMissingArea by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    // List of drawn paths. Each path is a list of Offsets.
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Box(modifier = Modifier.fillMaxSize().background(CreamWhite)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "阿姆斯勒方格表 · 眼底病变自测",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalGrey
                )
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = LakeBlueLight),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = LakeBlue, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "操作指南：保持手机30cm距离，单眼遮挡注视中央白点。若网格出现扭曲、波浪感或黑影缺失，直接用手在屏幕上划圈标记。",
                            fontSize = 15.sp,
                            color = CharcoalGrey,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Eye selection
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    EyeSelectButton(
                        title = "左眼自测",
                        selected = selectedEye == "左眼",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedEye = "左眼"
                        strokes.clear()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }

                    EyeSelectButton(
                        title = "右眼自测",
                        selected = selectedEye == "右眼",
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedEye = "右眼"
                        strokes.clear()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                }
            }

            // Interactive Amsler Grid Canvas
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, LakeBlueDark)
                ) {
                    Column(modifier = Modifier.background(Color(0xFF1E2226)).padding(16.dp)) {
                        Text(
                            text = "正在测试：【$selectedEye】 (请遮住另一只眼注视中心点)",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF121518))
                                .pointerInput(selectedEye) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            currentStroke = listOf(offset)
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            currentStroke = currentStroke + change.position
                                            hasDistortion = true
                                            // Tactile feedback simulated while drawing
                                            if (currentStroke.size % 4 == 0) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        },
                                        onDragEnd = {
                                            if (currentStroke.isNotEmpty()) {
                                                strokes.add(currentStroke)
                                                currentStroke = emptyList()
                                            }
                                        },
                                        onDragCancel = {
                                            currentStroke = emptyList()
                                        }
                                    )
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val canvasWidth = size.width
                                val canvasHeight = size.height
                                val gridSpacing = canvasWidth / 16f

                                // Draw Grid Lines
                                for (i in 0..16) {
                                    val pos = i * gridSpacing
                                    val isCenter = (i == 8)
                                    val strokeW = if (isCenter) 2.5f else 1f
                                    val gridColor = if (isCenter) Color(0xFF5DB3D9) else Color(0xFF333A42)

                                    // Vertical
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(pos, 0f),
                                        end = Offset(pos, canvasHeight),
                                        strokeWidth = strokeW
                                    )
                                    // Horizontal
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(0f, pos),
                                        end = Offset(canvasWidth, pos),
                                        strokeWidth = strokeW
                                    )
                                }

                                // Draw Center Fixation Dot
                                drawCircle(
                                    color = Color.White,
                                    radius = 10f,
                                    center = Offset(canvasWidth / 2f, canvasHeight / 2f)
                                )
                                drawCircle(
                                    color = LakeBlue,
                                    radius = 5f,
                                    center = Offset(canvasWidth / 2f, canvasHeight / 2f)
                                )

                                // Draw completed strokes
                                val drawPath = Path()
                                strokes.forEach { strokeList ->
                                    if (strokeList.size > 1) {
                                        drawPath.reset()
                                        drawPath.moveTo(strokeList[0].x, strokeList[0].y)
                                        for (i in 1 until strokeList.size) {
                                            drawPath.lineTo(strokeList[i].x, strokeList[i].y)
                                        }
                                        drawPath(
                                            path = drawPath,
                                            color = MutedTerracotta,
                                            style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                        )
                                    }
                                }

                                // Draw current active stroke
                                if (currentStroke.size > 1) {
                                    drawPath.reset()
                                    drawPath.moveTo(currentStroke[0].x, currentStroke[0].y)
                                    for (i in 1 until currentStroke.size) {
                                        drawPath.lineTo(currentStroke[i].x, currentStroke[i].y)
                                    }
                                    drawPath(
                                        path = drawPath,
                                        color = Color(0xFFFF9E99),
                                        style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = if (strokes.isNotEmpty()) "已标记异常区域 (${strokes.size}处)" else "未标记，若感觉正常可直接保存",
                                color = if (strokes.isNotEmpty()) MutedTerracotta else Color(0xFFAAAAAA),
                                fontSize = 14.sp
                            )
                            if (strokes.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.clickable {
                                        strokes.clear()
                                        hasDistortion = false
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFFDFE2E5), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("重新圈画", color = Color(0xFFDFE2E5), fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Options & Save Button
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("测试结论勾选：", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Surface(
                                onClick = { hasDistortion = !hasDistortion; haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (hasDistortion) TerracottaLight else Color(0xFFF5F6F8),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (hasDistortion) MutedTerracotta else Color.Transparent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = hasDistortion, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = MutedTerracotta))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("线条扭曲波浪", fontSize = 15.sp, color = if (hasDistortion) MutedTerracotta else CharcoalGrey)
                                }
                            }

                            Surface(
                                onClick = { hasMissingArea = !hasMissingArea; haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (hasMissingArea) TerracottaLight else Color(0xFFF5F6F8),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (hasMissingArea) MutedTerracotta else Color.Transparent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = hasMissingArea, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = MutedTerracotta))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("黑影缺失区域", fontSize = 15.sp, color = if (hasMissingArea) MutedTerracotta else CharcoalGrey)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("自测感觉备注 (如：比上周略严重)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                // Convert simple stroke size summary or json representation
                                val jsonStr = if (strokes.isEmpty()) "[]" else "[{\"count\":${strokes.size}}]"
                                onSaveTest(selectedEye, hasDistortion, hasMissingArea, notes.ifEmpty { if (hasDistortion) "存在网格扭曲或波浪感" else "网格视物正常" }, jsonStr)
                                strokes.clear()
                                notes = ""
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_amsler_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = LakeBlue),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("保存本次自测记录", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // History Header
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("网格自测历史存档", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)
            }

            if (visionTests.isEmpty()) {
                item {
                    Text("暂无自测记录", fontSize = 15.sp, color = CharcoalGreySecondary, modifier = Modifier.padding(vertical = 16.dp))
                }
            } else {
                items(visionTests, key = { it.id }) { test ->
                    val isAbnormal = test.hasDistortion || test.hasMissingArea
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isAbnormal) TerracottaLight else Color.White),
                        border = if (isAbnormal) androidx.compose.foundation.BorderStroke(1.dp, MutedTerracotta) else null
                    ) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = if (test.eyeSide == "左眼") LakeBlue else LakeBlueDark,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(test.eyeSide, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(test.dateString, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = CharcoalGrey)
                                    if (isAbnormal) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = MutedTerracotta, modifier = Modifier.size(18.dp))
                                    } else {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LakeBlue, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = test.notes,
                                    fontSize = 15.sp,
                                    color = if (isAbnormal) MutedTerracotta else CharcoalGreySecondary,
                                    fontWeight = if (isAbnormal) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            IconButton(onClick = { onDeleteTest(test) }) {
                                Icon(Icons.Default.Delete, contentDescription = "删除记录", tint = CharcoalGreySecondary)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun EyeSelectButton(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) LakeBlue else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, if (selected) LakeBlue else Color(0xFFD0D4D9)),
        modifier = modifier.height(54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else CharcoalGrey
            )
        }
    }
}
