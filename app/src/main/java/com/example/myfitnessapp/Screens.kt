package com.example.myfitnessapp

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// --- RENK PALETİ ---
val DarkBackground = Color(0xFF121212)
val CardBackground = Color(0xFF1E1E1E)
val NeonBlue = Color(0xFF00E5FF)
val NeonGreen = Color(0xFF00E676)
val NeonPurple = Color(0xFFD500F9)
val InputFieldColor = Color(0xFF2C2C2C)

@Composable
fun HomeScreen(
    goals: DailyGoals,
    currentSteps: Int,
    currentWater: Int,
    weeklyStepsData: List<Float>,
    weeklyWaterData: List<Float>,
    onSetGoals: (Int, Int) -> Unit,
    onAddWater: (Int) -> Unit,
    onAddSteps: (Int) -> Unit
) {
    var showWaterDialog by remember { mutableStateOf(false) }
    var showStepDialog by remember { mutableStateOf(false) }
    var showSetupDialog by remember { mutableStateOf(goals.stepGoal == 0) }
    var selectedTab by remember { mutableStateOf(0) }

    // Ekranı kaydırmak için gereken durum değişkeni
    val scrollState = rememberScrollState()

    LaunchedEffect(goals) {
        if (goals.stepGoal == 0) showSetupDialog = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState), // <-- YAN ÇEVİRİNCE KAYDIRMA ÖZELLİĞİ
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Merhaba Şampiyon,", color = Color.Gray, fontSize = 14.sp)
                    Text("İstatistikler", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = { showSetupDialog = true },
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Ayarlar", tint = Color.White)
                }
            }

            // TAB SEÇİCİ
            NeonTabSelector(
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (selectedTab == 0) {
                // GÜNLÜK GÖRÜNÜM
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    NeonTrackerCard(
                        title = "Su Tüketimi",
                        current = currentWater,
                        max = if (goals.waterGoal == 0) 2500 else goals.waterGoal,
                        unit = "ml",
                        mainColor = NeonBlue,
                        icon = Icons.Default.WaterDrop,
                        onClick = { showWaterDialog = true }
                    )

                    NeonTrackerCard(
                        title = "Adım Sayısı",
                        current = currentSteps,
                        max = if (goals.stepGoal == 0) 10000 else goals.stepGoal,
                        unit = "adım",
                        mainColor = NeonGreen,
                        icon = Icons.Default.DirectionsWalk,
                        onClick = { showStepDialog = true }
                    )
                }
            } else {
                // HAFTALIK / AYLIK GÖRÜNÜM
                val isWeekly = selectedTab == 1

                val activeStepsData: List<Float>
                val activeWaterData: List<Float>
                val activeLabels: List<String>

                if (isWeekly) {
                    activeStepsData = weeklyStepsData
                    activeWaterData = weeklyWaterData
                    activeLabels = getDayLabelsForLast7Days()
                } else {
                    // AYLIK MOD (Düzeltilmiş Hesaplama)
                    val calendar = Calendar.getInstance()
                    val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

                    // Gün aralığına göre hafta hesabı
                    val weekIndex = ((dayOfMonth - 1) / 7).coerceIn(0, 3)

                    val mSteps = MutableList(4) { 0f }
                    val mWater = MutableList(4) { 0f }

                    mSteps[weekIndex] = currentSteps.toFloat()
                    mWater[weekIndex] = currentWater.toFloat()

                    activeStepsData = mSteps
                    activeWaterData = mWater
                    activeLabels = listOf("1.H", "2.H", "3.H", "4.H")
                }

                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    NeonChartCard(
                        title = if (isWeekly) "Son 7 Gün Adım" else "Aylık Adım Özeti",
                        data = activeStepsData,
                        labels = activeLabels,
                        goal = goals.stepGoal.toFloat(),
                        color = NeonGreen,
                        icon = Icons.Default.Timeline
                    )

                    NeonChartCard(
                        title = if (isWeekly) "Son 7 Gün Su" else "Aylık Su Özeti",
                        data = activeWaterData,
                        labels = activeLabels,
                        goal = goals.waterGoal.toFloat(),
                        color = NeonBlue,
                        icon = Icons.Default.BarChart
                    )
                }
            }

            // Alt kısımda biraz boşluk bırak (Scroll yapınca rahat görünsün)
            Spacer(modifier = Modifier.height(50.dp))
        }
    }

    // --- DIALOGLAR ---
    if (showSetupDialog) {
        val titleText = if (goals.stepGoal == 0) "HEDEFLERİNİ BELİRLE" else "HEDEFİNİ DEĞİŞTİR"
        val buttonText = if (goals.stepGoal == 0) "BAŞLA" else "GÜNCELLE"
        GoalSettingDialog(
            title = titleText,
            btnText = buttonText,
            initialSteps = if (goals.stepGoal == 0) "" else goals.stepGoal.toString(),
            initialWater = if (goals.waterGoal == 0) "" else goals.waterGoal.toString(),
            onDismiss = { if (goals.stepGoal != 0) showSetupDialog = false },
            onConfirm = { s, w -> onSetGoals(s, w); showSetupDialog = false }
        )
    }
    if (showWaterDialog) {
        StylishInputDialog(
            title = "Su Ekle", suffix = "ml", initialValue = "200", icon = Icons.Default.WaterDrop,
            mainColor = NeonBlue, onDismiss = { showWaterDialog = false }, onConfirm = { onAddWater(it) }
        )
    }
    if (showStepDialog) {
        StylishInputDialog(
            title = "Adım Ekle", suffix = "adım", initialValue = "1000", icon = Icons.Default.DirectionsWalk,
            mainColor = NeonGreen, onDismiss = { showStepDialog = false }, onConfirm = { onAddSteps(it) }
        )
    }
}

// --- YARDIMCI FONKSİYONLAR ---
fun getDayLabelsForLast7Days(): List<String> {
    val labels = mutableListOf<String>()
    val calendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("EEE", Locale("tr"))
    for (i in 0..6) {
        labels.add(0, dateFormat.format(calendar.time))
        calendar.add(Calendar.DAY_OF_YEAR, -1)
    }
    return labels
}

// --- GÖRSEL BİLEŞENLER ---

@Composable
fun NeonTabSelector(selectedIndex: Int, onTabSelected: (Int) -> Unit) {
    val tabs = listOf("Günlük", "Haftalık", "Aylık")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        tabs.forEachIndexed { index, text ->
            val isSelected = selectedIndex == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) NeonPurple else Color.Transparent)
                    .clickable { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = if (isSelected) Color.White else Color.Gray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun NeonChartCard(
    title: String,
    data: List<Float>,
    labels: List<String>,
    goal: Float,
    color: Color,
    icon: ImageVector
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardBackground.copy(alpha = 0.9f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text("Hedef: ${goal.toInt()}", color = Color.Gray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Box(modifier = Modifier.fillMaxSize().padding(bottom = 20.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxDataValue = data.maxOrNull() ?: 0f
                    val chartMax = maxOf(goal, maxDataValue) * 1.2f
                    val safeChartMax = if (chartMax == 0f) 1f else chartMax

                    val barWidth = size.width / (data.size * 2f)
                    val spacing = size.width / data.size

                    val goalY = size.height - (goal / safeChartMax * size.height)

                    drawLine(
                        color = Color.White.copy(alpha = 0.5f),
                        start = Offset(0f, goalY),
                        end = Offset(size.width, goalY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    data.forEachIndexed { index, value ->
                        val barHeight = (value / safeChartMax) * size.height
                        val x = (index * spacing) + (spacing / 2) - (barWidth / 2)
                        val y = size.height - barHeight
                        val barColor = if (value >= goal) color else color.copy(alpha = 0.5f)

                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxSize().offset(y = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    labels.forEach { label ->
                        Text(text = label, color = Color.Gray, fontSize = 10.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun NeonTrackerCard(title: String, current: Int, max: Int, unit: String, mainColor: Color, icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .shadow(15.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(CardBackground.copy(alpha = 0.9f))
            .border(1.dp, mainColor.copy(alpha = 0.3f), RoundedCornerShape(32.dp))
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.size(150.dp).align(Alignment.TopEnd).offset(x = 30.dp, y = (-30).dp).background(mainColor.copy(alpha = 0.15f), CircleShape))
        Column(modifier = Modifier.padding(24.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = mainColor.copy(alpha = 0.2f), modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = mainColor) }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "$current", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = "Hedef: $max $unit", color = Color.Gray, fontSize = 14.sp)
                }
                NeonProgressBar(percentage = (current.toFloat() / max.toFloat()).coerceIn(0f, 1f), color = mainColor, radius = 45.dp)
            }
            Column {
                Text(text = "${((current.toFloat() / max.toFloat()) * 100).toInt()}% Tamamlandı", color = mainColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = { (current.toFloat() / max.toFloat()).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(10.dp)), color = mainColor, trackColor = Color.White.copy(alpha = 0.1f))
            }
        }
    }
}

@Composable
fun NeonProgressBar(percentage: Float, color: Color, radius: Dp) {
    val animatedPercentage = animateFloatAsState(targetValue = percentage, animationSpec = tween(1000), label = "")
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(radius * 2f)) {
        Canvas(modifier = Modifier.size(radius * 2f)) {
            drawArc(color = color.copy(alpha = 0.2f), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
            drawArc(color = color, startAngle = -90f, sweepAngle = 360 * animatedPercentage.value, useCenter = false, style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

@Composable
fun GoalSettingDialog(title: String, btnText: String, initialSteps: String, initialWater: String, onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit) {
    var steps by remember { mutableStateOf(initialSteps) }
    var water by remember { mutableStateOf(initialWater) }
    Dialog(onDismissRequest = onDismiss) {
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(CardBackground).border(1.5.dp, NeonPurple.copy(alpha = 0.5f), RoundedCornerShape(24.dp))) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(24.dp))

                // SU ÜSTTE
                NeonInputField(value = water, onValueChange = { water = it }, label = "Günlük Su Hedefi (ml)", icon = Icons.Default.WaterDrop, activeColor = NeonBlue)
                Spacer(modifier = Modifier.height(16.dp))

                // ADIM ALTTA
                NeonInputField(value = steps, onValueChange = { steps = it }, label = "Günlük Adım Hedefi", icon = Icons.Default.DirectionsWalk, activeColor = NeonGreen)
                Spacer(modifier = Modifier.height(32.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if(initialSteps.isNotEmpty()) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(50.dp), border = BorderStroke(1.dp, Color.Gray), shape = RoundedCornerShape(12.dp)) { Text("İPTAL", color = Color.Gray) }
                    }
                    Button(onClick = { val s = steps.toIntOrNull(); val w = water.toIntOrNull(); if (s != null && w != null) onConfirm(s, w) }, modifier = Modifier.weight(1f).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = NeonPurple), shape = RoundedCornerShape(12.dp), enabled = steps.isNotEmpty() && water.isNotEmpty()) { Text(btnText, color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun StylishInputDialog(title: String, suffix: String, initialValue: String, icon: ImageVector, mainColor: Color, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var text by remember { mutableStateOf(initialValue) }
    Dialog(onDismissRequest = onDismiss) {
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(CardBackground).border(1.5.dp, mainColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp))) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, null, tint = mainColor, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(24.dp))
                NeonInputField(value = text, onValueChange = { if (it.all { c -> c.isDigit() }) text = it }, label = "Miktar ($suffix)", icon = Icons.Default.Add, activeColor = mainColor)
                Spacer(modifier = Modifier.height(32.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(50.dp), border = BorderStroke(1.dp, Color.Gray), shape = RoundedCornerShape(12.dp)) { Text("VAZGEÇ", color = Color.Gray) }
                    Button(onClick = { text.toIntOrNull()?.let { onConfirm(it) }; onDismiss() }, modifier = Modifier.weight(1f).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = mainColor), shape = RoundedCornerShape(12.dp)) { Text("EKLE", color = Color.Black, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun NeonInputField(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector, activeColor: Color) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) }, leadingIcon = { Icon(icon, null, tint = activeColor) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = InputFieldColor, unfocusedContainerColor = InputFieldColor, focusedBorderColor = activeColor, unfocusedBorderColor = Color.Transparent, focusedLabelColor = activeColor, unfocusedLabelColor = Color.Gray, cursorColor = activeColor),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true
    )
}