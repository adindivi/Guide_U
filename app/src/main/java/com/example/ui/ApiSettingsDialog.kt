package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.DiagnosticStatus
import com.example.GuideUViewModel

/**
 * 각종 연동용 API Key 값을 등록 관리하고 연결 무결성을 검증하기 위해
 * 진단 테스트(Diagnosis Test)를 수행하는 세팅 팝업창 다이얼로그 컴포저블입니다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiSettingsDialog(
    viewModel: GuideUViewModel,
    onDismiss: () -> Unit
) {
    val geminiKey by viewModel.geminiKey.collectAsState()
    val weatherKey by viewModel.weatherKey.collectAsState()
    val mapsKey by viewModel.mapsKey.collectAsState()

    val geminiDiagnosis by viewModel.geminiDiagnosis.collectAsState()
    val weatherDiagnosis by viewModel.weatherDiagnosis.collectAsState()
    val mapsDiagnosis by viewModel.mapsDiagnosis.collectAsState()

    var activeTab by remember { mutableStateOf("keys") }

    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .graphicsLayer {
                    translationY = offsetY.value
                    alpha = (1f - (offsetY.value / 1000f)).coerceIn(0.2f, 1f)
                }
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) {
                    focusManager.clearFocus()
                }
                .imePadding()
                .clip(RoundedCornerShape(28.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(28.dp)),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top drag grab handle (Swipe-to-Dismiss trigger)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (offsetY.value > 220f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        coroutineScope.launch {
                                            offsetY.animateTo(1000f, tween(160))
                                            onDismiss()
                                        }
                                    } else {
                                        coroutineScope.launch {
                                            offsetY.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 400f))
                                        }
                                    }
                                },
                                onDragCancel = {
                                    coroutineScope.launch { offsetY.animateTo(0f) }
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val next = (offsetY.value + dragAmount).coerceAtLeast(0f)
                                    coroutineScope.launch { offsetY.snapTo(next) }
                                }
                            )
                        }
                        .padding(top = 10.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xFFCBD5E1))
                    )
                }

                // Dialog header (Also draggable to swipe dismiss)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (offsetY.value > 220f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        coroutineScope.launch {
                                            offsetY.animateTo(1000f, tween(160))
                                            onDismiss()
                                        }
                                    } else {
                                        coroutineScope.launch {
                                            offsetY.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 400f))
                                        }
                                    }
                                },
                                onDragCancel = {
                                    coroutineScope.launch { offsetY.animateTo(0f) }
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val next = (offsetY.value + dragAmount).coerceAtLeast(0f)
                                    coroutineScope.launch { offsetY.snapTo(next) }
                                }
                            )
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppleContainerIcon(
                            icon = "⚙️",
                            size = 36.dp,
                            cornerRadius = 10.dp,
                            fontSize = 18.sp
                        )
                        Column {
                            Text(
                                text = "연결 설정과 상태 점검",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "원활한 길 안내를 위한 설정을 관리해요",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        AppleContainerIcon(
                            icon = "✕",
                            size = 28.dp,
                            cornerRadius = 8.dp,
                            fontSize = 12.sp,
                            backgroundColor = Color(0xFFF5F5F7)
                        )
                    }
                }

                // Mini Tabs inside settings (Rounded to 24dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (activeTab == "keys") Color.White else Color.Transparent)
                            .clickable { activeTab = "keys" }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔑 연결 열쇠",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "keys") Color(0xFF0071E3) else Color(0xFF64748B)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (activeTab == "diagnosis") Color.White else Color.Transparent)
                            .clickable { activeTab = "diagnosis" }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📡 연결 상태 점검",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "diagnosis") Color(0xFF0071E3) else Color(0xFF64748B)
                        )
                    }
                }

                // Dialog Content Body
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp)
                ) {
                    if (activeTab == "keys") {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "💡 필요한 기능의 연결 키를 입력해주세요. 입력하신 내용은 기기에 안전하게 보관돼요.",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                lineHeight = 15.sp
                            )

                            // 1. Gemini
                            ApiKeyInputField(
                                title = "맞춤 안내 AI 연결 키",
                                subtitle = "상황별 매너 분석과 개인 맞춤 가이드를 생성해요",
                                value = geminiKey,
                                onValueChange = { viewModel.saveGeminiKey(it) },
                                placeholder = "Gemini API 키를 입력해주세요"
                            )

                            // 2. OpenWeather
                            ApiKeyInputField(
                                title = "실시간 날씨 연결 키",
                                subtitle = "현지 기온과 강수 확률을 불러와요",
                                value = weatherKey,
                                onValueChange = { viewModel.saveWeatherKey(it) },
                                placeholder = "OpenWeather API 키를 입력해주세요"
                            )

                            // 3. Maps
                            ApiKeyInputField(
                                title = "지도 및 경로 연결 키",
                                subtitle = "정확한 이동 시간과 거리를 계산해요",
                                value = mapsKey,
                                onValueChange = { viewModel.saveMapsKey(it) },
                                placeholder = "Kakao 또는 Naver Maps 키를 입력해주세요"
                            )
                        }
                    } else {
                        // Diagnostic Tab
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "📡 실시간 통신이 잘 이루어지는지 한눈에 점검해보세요.",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                lineHeight = 15.sp
                            )

                            // Diagnosis Row 1: Gemini
                            DiagnosisResultRow(
                                name = "맞춤 안내 AI 연결",
                                status = geminiDiagnosis,
                                onTestClick = { viewModel.runDiagnosis("gemini") }
                            )

                            // Diagnosis Row 2: Weather
                            DiagnosisResultRow(
                                name = "실시간 날씨 서비스",
                                status = weatherDiagnosis,
                                onTestClick = { viewModel.runDiagnosis("weather") }
                            )

                            // Diagnosis Row 3: Maps
                            DiagnosisResultRow(
                                name = "지도 및 경로 서비스",
                                status = mapsDiagnosis,
                                onTestClick = { viewModel.runDiagnosis("maps") }
                            )
                        }
                    }
                }

                // Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0071E3)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(text = "닫기", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ApiKeyInputField(
    title: String,
    subtitle: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    var showPassword by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
        )
        Text(
            text = subtitle,
            fontSize = 9.sp,
            color = Color.Gray
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 11.sp, color = Color(0xFF94A3B8)) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color.Black,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF0071E3),
                unfocusedBorderColor = Color(0xFFCBD5E1)
            ),
            singleLine = true,
            visualTransformation = if (showPassword) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "비밀번호 표시 전환",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        )
    }
}

@Composable
fun DiagnosisResultRow(
    name: String,
    status: DiagnosticStatus,
    onTestClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Diagnostic Status Text
            when (status) {
                is DiagnosticStatus.Idle -> {
                    Text(text = "점검 대기", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                }
                is DiagnosticStatus.Testing -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(10.dp), strokeWidth = 1.dp, color = Color(0xFF0071E3))
                        Text(text = "연결 확인 중... 📡", fontSize = 10.sp, color = Color(0xFF0071E3), fontWeight = FontWeight.Bold)
                    }
                }
                is DiagnosticStatus.Success -> {
                    Text(
                        text = status.message,
                        fontSize = 10.sp,
                        color = Color(0xFF059669),
                        fontWeight = FontWeight.Bold
                    )
                }
                is DiagnosticStatus.Error -> {
                    Text(
                        text = status.message,
                        fontSize = 10.sp,
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold,
                        lineHeight = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onTestClick,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0071E3)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            modifier = Modifier.height(30.dp)
        ) {
            Text(text = "점검하기", fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}
