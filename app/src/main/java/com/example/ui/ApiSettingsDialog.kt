package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) {
                    focusManager.clearFocus()
                }
                .imePadding() // 키보드 연동 화면 자동 스케일
                .clip(RoundedCornerShape(28.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(28.dp)),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Dialog header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🔐 사용자 프로필 & API 설정",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "모바일 가이드 서비스용 연동 관리",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "닫기",
                            tint = Color.Gray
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
                            text = "🔑 API 키 입력",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "keys") Color(0xFF0284C7) else Color(0xFF64748B)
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
                            text = "📡 API 실시간 진단테스트",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "diagnosis") Color(0xFF0284C7) else Color(0xFF64748B)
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
                                text = "💡 서비스 연동을 위한 전용 API 키를 입력하세요. 입력하신 비밀번호는 기기에 안전하게 로컬 저장됩니다.",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )

                            // 1. Gemini
                            ApiKeyInputField(
                                title = "실시간 맞춤 정보 API Key",
                                subtitle = "행동 매너 분석 및 개인 가이드북 생성용",
                                value = geminiKey,
                                onValueChange = { viewModel.saveGeminiKey(it) },
                                placeholder = "스마트 요약 서비스용 Key 입력"
                            )

                            // 2. OpenWeather
                            ApiKeyInputField(
                                title = "날씨 (Weather) API Key",
                                subtitle = "정밀 기상 상태 및 실시간 온도 연동용",
                                value = weatherKey,
                                onValueChange = { viewModel.saveWeatherKey(it) },
                                placeholder = "OpenWeatherMap API Key"
                            )

                            // 3. Maps
                            ApiKeyInputField(
                                title = "지도 (Maps) API Key",
                                subtitle = "경로 검색 및 카카오맵 이동시간 수집용",
                                value = mapsKey,
                                onValueChange = { viewModel.saveMapsKey(it) },
                                placeholder = "Kakao Developers / Naver Maps SDK Key"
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
                                text = "📡 실시간 API 통신 감도 및 정상 동작 검증을 위한 진단 테스트 패널입니다.",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )

                            // Diagnosis Row 1: Gemini
                            DiagnosisResultRow(
                                name = "실시간 맞춤 정보 에이전트",
                                status = geminiDiagnosis,
                                onTestClick = { viewModel.runDiagnosis("gemini") }
                            )

                            // Diagnosis Row 2: Weather
                            DiagnosisResultRow(
                                name = "OpenWeather 기상 API",
                                status = weatherDiagnosis,
                                onTestClick = { viewModel.runDiagnosis("weather") }
                            )

                            // Diagnosis Row 3: Maps
                            DiagnosisResultRow(
                                name = "카카오/네이버 지도 SDK",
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(24.dp)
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
            placeholder = { Text(placeholder, fontSize = 11.sp, color = Color.LightGray) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color(0xFF0F172A),
                fontSize = 11.sp
            ),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF0F172A),
                unfocusedTextColor = Color(0xFF0F172A),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF0284C7),
                unfocusedBorderColor = Color(0xFFE2E8F0)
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
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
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
                    Text(text = "진단 대기", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                }
                is DiagnosticStatus.Testing -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(10.dp), strokeWidth = 1.dp, color = Color(0xFF0284C7))
                        Text(text = "진단 중... 📡", fontSize = 10.sp, color = Color(0xFF0284C7), fontWeight = FontWeight.Bold)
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
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
            modifier = Modifier.height(28.dp)
        ) {
            Text(text = "진단테스트", fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}
