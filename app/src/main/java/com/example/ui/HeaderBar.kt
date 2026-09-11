package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.GuideUViewModel
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

/**
 * 상단 타이틀 로고 영역 및 테스트 모드 상태 배지, 프로필 설정 다이얼로그 호출 버튼을 갖는 공통 헤더 바 컴포저블입니다.
 * 로고를 3초간 길게 누르면 관리자 인증 다이얼로그(비밀번호: 1234)가 활성화됩니다.
 */
@Composable
fun HeaderBar(
    viewModel: GuideUViewModel,
    onProfileClick: () -> Unit
) {
    val isApiDown by viewModel.isApiDown.collectAsState()
    val isGeminiMock by viewModel.isGeminiMock.collectAsState()
    val haptic = LocalHapticFeedback.current

    var showPasswordPrompt by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var isPasswordError by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(width = 1.dp, color = Color(0xFFF1F5F9))
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Top
                )
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo & Title with 3-second Long Press Admin Trigger
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .testTag("logo_button")
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        try {
                            withTimeout(3000L) {
                                waitForUpOrCancellation()
                            }
                            // 3초 미만 일반 클릭: 홈 화면으로 복귀
                            viewModel.goToHome()
                        } catch (e: TimeoutCancellationException) {
                            // 3초 이상 롱프레스 홀드: 관리자 세팅 비밀번호 모달 호출
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showPasswordPrompt = true
                            waitForUpOrCancellation()
                        }
                    }
                }
        ) {
            // Container-style Logo Icon (Apple & Toss Style)
            AppleContainerIcon(
                icon = "📱",
                size = 38.dp,
                cornerRadius = 12.dp,
                fontSize = 20.sp,
                backgroundColor = Color(0xFFF5F5F7),
                borderColor = Color(0xFFE5E5EA)
            )
            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "가유",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Guide U",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0071E3) // Apple Action Blue
                    )
                }
            }
        }

        // User Account Area
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isApiDown || isGeminiMock) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFFFEF3C7))
                        .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(99.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "⚠️ 준비 모드",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD97706)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Apple Container Icon for API settings button
            AppleContainerIcon(
                icon = "🔑",
                size = 38.dp,
                cornerRadius = 12.dp,
                fontSize = 16.sp,
                backgroundColor = Color(0xFFF5F5F7),
                borderColor = Color(0xFFE5E5EA),
                modifier = Modifier
                    .testTag("profile_button")
                    .debounceClickable { onProfileClick() }
            )
        }
    }

    // Administrator Password Authentication Modal (Triggered by 3s Logo Press)
    if (showPasswordPrompt) {
        Dialog(onDismissRequest = {
            showPasswordPrompt = false
            passwordInput = ""
            isPasswordError = false
        }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppleContainerIcon(
                        icon = "🔐",
                        size = 48.dp,
                        cornerRadius = 18.dp,
                        fontSize = 24.sp,
                        backgroundColor = Color(0xFFF5F5F7),
                        borderColor = Color(0xFFE5E5EA)
                    )

                    Text(
                        text = "관리자 화면 열기",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )

                    Text(
                        text = "관리자 번호 4자리를 입력해주세요.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            if (it.length <= 4) {
                                passwordInput = it
                                isPasswordError = false
                            }
                        },
                        placeholder = {
                            Text(
                                text = "숫자 4자리",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        singleLine = true,
                        isError = isPasswordError,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.Black,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        ),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color(0xFF0071E3),
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isPasswordError) {
                        Text(
                            text = "⚠️ 번호가 맞지 않아요. 다시 확인해주세요.",
                            fontSize = 11.sp,
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showPasswordPrompt = false
                                passwordInput = ""
                                isPasswordError = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("닫기", color = Color(0xFF64748B), fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                if (passwordInput == "1234") {
                                    showPasswordPrompt = false
                                    passwordInput = ""
                                    isPasswordError = false
                                    viewModel.triggerToast("✅ 관리자로 확인되었어요. 설정 화면을 열어드릴게요.")
                                    onProfileClick()
                                } else {
                                    isPasswordError = true
                                    viewModel.triggerToast("❌ 입력하신 번호가 맞지 않아요.")
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0071E3)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("들어가기", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
