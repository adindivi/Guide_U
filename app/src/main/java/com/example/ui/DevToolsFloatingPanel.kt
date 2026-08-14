package com.example.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GuideUViewModel

/**
 * 원형의 설정 버튼(FAB)이 터치 시 다크 테마의 개발자 시뮬레이터 패널로 스르륵 모양과 크기가 모핑(Morphing)되는
 * 프리미엄 UI 컴포저블 위젯입니다. graphicsLayer 최적화와 spring 보간을 통해 프레임 드랍 없이 쾌적하게 구동됩니다.
 */
@Composable
fun DevToolsFloatingPanel(viewModel: GuideUViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    val isApiDown by viewModel.isApiDown.collectAsState()
    val isGeminiMock by viewModel.isGeminiMock.collectAsState()

    // 1. 스프링(Spring) 보간 및 가속용 속성 정의 (모핑의 쫀득하고 자연스러운 맛 연출)
    val width by animateDpAsState(
        targetValue = if (expanded) 285.dp else 48.dp,
        animationSpec = spring(
            dampingRatio = 0.78f, // 오버슈팅이 적절한 쫀득한 바운스
            stiffness = 350f      // 속도감 있는 모션
        )
    )
    val height by animateDpAsState(
        targetValue = if (expanded) 430.dp else 48.dp,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 350f
        )
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 200)
    )
    val gearAlpha by animateFloatAsState(
        targetValue = if (expanded) 0f else 1f,
        animationSpec = tween(durationMillis = 150)
    )
    val gearRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 350)
    )

    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .graphicsLayer {
                // GPU 하드웨어 렌더링 가속을 강제하여 CPU 레이아웃 측정 병목 방지
                clip = true
                shape = RoundedCornerShape(24.dp)
                shadowElevation = 8.dp.toPx()
            }
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp))
            .clickable(
                enabled = !expanded,
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                expanded = true
            }
            .testTag("dev_tools_button")
    ) {
        // A. 닫혀 있을 때 노출되는 톱니바퀴 기어 아이콘 (회전하면서 자연스럽게 페이드아웃)
        if (gearAlpha > 0.05f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { 
                        alpha = gearAlpha
                        rotationZ = gearRotation
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "개발자 도구",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // B. 열려 있을 때 서서히 페이드인되는 시뮬레이터 내부 옵션 목록
        if (contentAlpha > 0.05f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = contentAlpha }
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🛠️ 개발자 시뮬레이터",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF38BDF8)
                    )
                    
                    // 패널 닫기 (다시 원형 버튼으로 모핑 수축 유도)
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            expanded = false
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Text(
                            text = "✕",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFF1E293B))

                // 1. Contrast Check
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1E293B))
                        .clickable { viewModel.triggerContrastCheck() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔍 1. 명도 대비 검증",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF065F46))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = "검증", fontSize = 8.sp, color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                    }
                }

                // 2. Dummy Data Inject
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1E293B))
                        .clickable {
                            viewModel.injectDummyData()
                            expanded = false
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚡ 2. 모의 데이터 주입",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF1E3A8A))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = "주입", fontSize = 8.sp, color = Color(0xFF60A5FA), fontWeight = FontWeight.Bold)
                    }
                }

                // 3. API Outage Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isApiDown) Color(0xFF451A1A) else Color(0xFF1E293B))
                        .clickable { viewModel.toggleApiDown() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💥 3. API 장애 모의",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isApiDown) Color(0xFFFCA5A5) else Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isApiDown) Color(0xFF991B1B) else Color(0xFF334155))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isApiDown) "🔴 장애 활성" else "🟢 정상",
                            fontSize = 8.sp,
                            color = if (isApiDown) Color.White else Color.Gray,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // 4. Gemini Mock Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isGeminiMock) Color(0xFF3F2B11) else Color(0xFF1E293B))
                        .clickable { viewModel.toggleGeminiMock() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🧠 4. 제미나이 조언 고정",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGeminiMock) Color(0xFFFCD34D) else Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isGeminiMock) Color(0xFF78350F) else Color(0xFF334155))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isGeminiMock) "🟠 고정 활성" else "🟢 해제",
                            fontSize = 8.sp,
                            color = if (isGeminiMock) Color.White else Color.Gray,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // 5. Clear session
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x2FEF4444))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                        .clickable { viewModel.resetFirebaseSession() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔑 5. 세션 로그아웃 초기화",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFCA5A5)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF991B1B))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = "초기화", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
