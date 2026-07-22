package com.example.ui

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalPrintshop
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.DailyRecord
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
fun DoctorReportScreen(
    dailyRecords: List<DailyRecord>,
    visionTests: List<VisionSelfTest>
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var selectedDays by remember { mutableIntStateOf(7) }

    val filteredRecords = remember(dailyRecords, selectedDays) {
        dailyRecords.take(selectedDays).reversed()
    }

    val avgGlucose = remember(filteredRecords) {
        val valid = filteredRecords.mapNotNull { it.fastingGlucose }
        if (valid.isEmpty()) 0f else valid.average().toFloat()
    }

    val maxGlucose = remember(filteredRecords) {
        filteredRecords.mapNotNull { it.fastingGlucose }.maxOrNull() ?: 0f
    }

    val floaterCount = remember(filteredRecords) { filteredRecords.count { it.hasFloaters } }
    val flashCount = remember(filteredRecords) { filteredRecords.count { it.hasFlashingLights } }
    val blurCount = remember(filteredRecords) { filteredRecords.count { it.isVisionBlurred } }

    val latestVisionTest = visionTests.firstOrNull()

    Box(modifier = Modifier.fillMaxSize().background(CreamWhite)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "门诊专属沟通报告 · 离线PDF",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalGrey
                )
                Text(
                    text = "超大字号排版，一键递给内分泌科与眼科医生",
                    fontSize = 15.sp,
                    color = CharcoalGreySecondary
                )
            }

            // Time Range Filters
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(7 to "最近7天", 14 to "最近14天", 30 to "最近30天").forEach { (days, label) ->
                        val isSel = selectedDays == days
                        Surface(
                            onClick = { selectedDays = days; haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) LakeBlue else Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) LakeBlue else Color(0xFFCCCCCC)),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, fontWeight = FontWeight.Bold, color = if (isSel) Color.White else CharcoalGrey, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }

            // The Report Paper Sheet
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFDDE0E5)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("明眸控糖 · 患者居家监测日志", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = LakeBlueDark)
                                Text("统计区间：最近${selectedDays}天纪录", fontSize = 14.sp, color = CharcoalGreySecondary)
                            }
                            Surface(color = Color(0xFFE8F3F8), shape = RoundedCornerShape(6.dp)) {
                                Text("本地出具", color = LakeBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }

                        HorizontalDivider(color = Color(0xFFE8EAEF))

                        // Big Summary Stats
                        Text("一、内分泌空腹血糖概况：", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(
                                modifier = Modifier.weight(1f).background(Color(0xFFF6F8FA), RoundedCornerShape(12.dp)).padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("区间均值", fontSize = 14.sp, color = CharcoalGreySecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(String.format("%.1f", avgGlucose), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = if (avgGlucose > 7.5f) MutedTerracotta else LakeBlueDark)
                                Text("mmol/L", fontSize = 12.sp, color = CharcoalGreySecondary)
                            }

                            Column(
                                modifier = Modifier.weight(1f).background(Color(0xFFF6F8FA), RoundedCornerShape(12.dp)).padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("区间最高峰值", fontSize = 14.sp, color = CharcoalGreySecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(String.format("%.1f", maxGlucose), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = if (maxGlucose > 10f) MutedTerracotta else LakeBlueDark)
                                Text("mmol/L", fontSize = 12.sp, color = CharcoalGreySecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("二、近期的血糖趋势图 (灰色带为正常参考线)：", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)

                        // Glucose Trend Chart Compose Canvas
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Color(0xFFFCFCFD), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFEAECF0), RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            if (filteredRecords.isEmpty() || filteredRecords.none { it.fastingGlucose != null }) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("该区间内暂无血糖数值纪录", color = CharcoalGreySecondary)
                                }
                            } else {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val validPoints = filteredRecords.mapNotNull { rec ->
                                        rec.fastingGlucose?.let { rec.dateString.takeLast(5) to it }
                                    }
                                    if (validPoints.isNotEmpty()) {
                                        val w = size.width
                                        val h = size.height
                                        val maxVal = 20f // scale top
                                        val minVal = 0f

                                        // Draw Normal Glucose Shaded Zone (3.9 ~ 6.1)
                                        val topY = h - (6.1f / maxVal) * h
                                        val bottomY = h - (3.9f / maxVal) * h
                                        drawRect(
                                            color = Color(0xFFE4E7EC),
                                            topLeft = Offset(0f, topY),
                                            size = Size(w, bottomY - topY)
                                        )

                                        // Draw safe range line labels
                                        val stepX = if (validPoints.size == 1) w / 2f else w / (validPoints.size - 1)
                                        val linePath = Path()

                                        validPoints.forEachIndexed { idx, (_, glu) ->
                                            val x = idx * stepX
                                            val y = h - (glu.coerceIn(0f, maxVal) / maxVal) * h
                                            if (idx == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                                        }

                                        drawPath(
                                            path = linePath,
                                            color = LakeBlue,
                                            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                        )

                                        validPoints.forEachIndexed { idx, (_, glu) ->
                                            val x = idx * stepX
                                            val y = h - (glu.coerceIn(0f, maxVal) / maxVal) * h
                                            val isHigh = glu > 10.0f
                                            drawCircle(
                                                color = if (isHigh) MutedTerracotta else LakeBlueDark,
                                                radius = if (isHigh) 10f else 7f,
                                                center = Offset(x, y)
                                            )
                                            drawCircle(
                                                color = Color.White,
                                                radius = 4f,
                                                center = Offset(x, y)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = Color(0xFFE8EAEF))

                        // Eye Symptoms Summary
                        Text("三、糖网眼部主观症状统计：", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🦟 飞蚊症记录次数", fontSize = 16.sp, color = CharcoalGrey)
                            Text("${floaterCount}次", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (floaterCount > 0) MutedTerracotta else LakeBlueDark)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("⚡ 闭眼闪光感次数", fontSize = 16.sp, color = CharcoalGrey)
                            Text("${flashCount}次", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (flashCount > 0) MutedTerracotta else LakeBlueDark)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("👓 直线发雾模糊次数", fontSize = 16.sp, color = CharcoalGrey)
                            Text("${blurCount}次", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (blurCount > 0) MutedTerracotta else LakeBlueDark)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("四、阿姆斯勒网格自测最新结论：", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CharcoalGrey)
                        if (latestVisionTest == null) {
                            Text("近期未做网格测试", color = CharcoalGreySecondary)
                        } else {
                            Surface(
                                color = if (latestVisionTest.hasDistortion || latestVisionTest.hasMissingArea) TerracottaLight else LakeBlueLight,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("检查日期：${latestVisionTest.dateString} (${latestVisionTest.eyeSide})", fontWeight = FontWeight.Bold, color = CharcoalGrey)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("自测情况：${latestVisionTest.notes}", color = if (latestVisionTest.hasDistortion) MutedTerracotta else LakeBlueDark, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Export & Share Action Buttons
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, LakeBlue)
                    ) {
                        Icon(Icons.Default.LocalPrintshop, contentDescription = null, tint = LakeBlue)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("打印/PDF", color = LakeBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val summaryText = buildString {
                                appendLine("【明眸控糖 · 患者居家监测报告】")
                                appendLine("统计天数：最近${selectedDays}天")
                                appendLine("区间平均空腹血糖：${String.format("%.1f", avgGlucose)} mmol/L")
                                appendLine("区间最高峰值血糖：${String.format("%.1f", maxGlucose)} mmol/L")
                                appendLine("眼部自觉异常记录：飞蚊症(${floaterCount}次), 闪光感(${flashCount}次), 视力发雾(${blurCount}次)")
                                latestVisionTest?.let {
                                    appendLine("最新网格自测：${it.dateString} (${it.eyeSide}) - ${it.notes}")
                                }
                                appendLine("——由明眸控糖APP纯本地离线生成")
                            }

                            val sendIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, summaryText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "将报告发送给医生")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.weight(1.8f).height(54.dp).testTag("share_report_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = LakeBlue),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("分享报告给医生", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}
