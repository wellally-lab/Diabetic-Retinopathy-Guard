package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AmslerGridScreen
import com.example.ui.AppViewModel
import com.example.ui.DoctorReportScreen
import com.example.ui.HomeScreen
import com.example.ui.RemindersScreen
import com.example.ui.theme.CharcoalGrey
import com.example.ui.theme.CharcoalGreySecondary
import com.example.ui.theme.LakeBlue
import com.example.ui.theme.LakeBlueDark
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: AppViewModel = viewModel()) {
    val haptic = LocalHapticFeedback.current
    var currentTab by remember { mutableStateOf("home") }

    val dailyRecords by viewModel.dailyRecords.collectAsStateWithLifecycle()
    val visionTests by viewModel.visionTests.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFFBFBF9),
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == "home",
                    onClick = {
                        if (currentTab != "home") {
                            currentTab = "home"
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "首页日记") },
                    label = { Text("首页", fontWeight = if (currentTab == "home") FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = LakeBlueDark, selectedTextColor = LakeBlueDark, indicatorColor = Color(0xFFE5F0F5), unselectedIconColor = CharcoalGreySecondary, unselectedTextColor = CharcoalGreySecondary)
                )

                NavigationBarItem(
                    selected = currentTab == "amsler",
                    onClick = {
                        if (currentTab != "amsler") {
                            currentTab = "amsler"
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                    icon = { Icon(Icons.Default.Visibility, contentDescription = "眼底网格") },
                    label = { Text("自测方格", fontWeight = if (currentTab == "amsler") FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = LakeBlueDark, selectedTextColor = LakeBlueDark, indicatorColor = Color(0xFFE5F0F5), unselectedIconColor = CharcoalGreySecondary, unselectedTextColor = CharcoalGreySecondary)
                )

                NavigationBarItem(
                    selected = currentTab == "reminders",
                    onClick = {
                        if (currentTab != "reminders") {
                            currentTab = "reminders"
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                    icon = { Icon(Icons.Default.Alarm, contentDescription = "护眼闹钟") },
                    label = { Text("提醒时钟", fontWeight = if (currentTab == "reminders") FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = LakeBlueDark, selectedTextColor = LakeBlueDark, indicatorColor = Color(0xFFE5F0F5), unselectedIconColor = CharcoalGreySecondary, unselectedTextColor = CharcoalGreySecondary)
                )

                NavigationBarItem(
                    selected = currentTab == "report",
                    onClick = {
                        if (currentTab != "report") {
                            currentTab = "report"
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = "专属报告") },
                    label = { Text("专属报告", fontWeight = if (currentTab == "report") FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = LakeBlueDark, selectedTextColor = LakeBlueDark, indicatorColor = Color(0xFFE5F0F5), unselectedIconColor = CharcoalGreySecondary, unselectedTextColor = CharcoalGreySecondary)
                )
            }
        }
    ) { innerPadding ->
        Modifier.padding(innerPadding)
        when (currentTab) {
            "home" -> {
                HomeScreen(
                    dailyRecords = dailyRecords,
                    reminders = reminders,
                    onNavigateToAmsler = { currentTab = "amsler" },
                    onSaveRecord = { fasting, post, sys, dia, floaters, flash, blur, shadow, notes ->
                        viewModel.recordGlucoseAndSymptoms(fasting, post, sys, dia, floaters, flash, blur, shadow, notes)
                    },
                    onToggleReminder = { reminder ->
                        viewModel.toggleReminderTaken(reminder)
                    },
                    onDeleteRecord = { record ->
                        viewModel.deleteRecord(record)
                    }
                )
            }
            "amsler" -> {
                AmslerGridScreen(
                    visionTests = visionTests,
                    onSaveTest = { eyeSide, hasDistortion, hasMissing, notes, drawingJson ->
                        viewModel.addVisionSelfTest(eyeSide, hasDistortion, hasMissing, notes, drawingJson)
                    },
                    onDeleteTest = { test ->
                        viewModel.deleteVisionTest(test)
                    }
                )
            }
            "reminders" -> {
                RemindersScreen(
                    reminders = reminders,
                    onToggleTaken = { reminder ->
                        viewModel.toggleReminderTaken(reminder)
                    },
                    onAddReminder = { name, dosage, type, time ->
                        viewModel.addNewReminder(name, dosage, type, time)
                    },
                    onDeleteReminder = { reminder ->
                        viewModel.deleteReminder(reminder)
                    }
                )
            }
            "report" -> {
                DoctorReportScreen(
                    dailyRecords = dailyRecords,
                    visionTests = visionTests
                )
            }
        }
    }
}
