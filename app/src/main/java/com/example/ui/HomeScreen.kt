package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GuideUViewModel

/**
 * 출발지 및 목적지 검색 필드와 목적 선택 카드 격자가 들어있어
 * 사용자가 가이드 서비스를 의뢰하는 진입 시나리오 메인 홈 화면 컴포저블입니다.
 * 모서리 곡률이 24dp로 시원하게 키워지고 여백 중심의 토스/배민 디자인 규격을 따릅니다.
 */
@Composable
fun HomeScreen(viewModel: GuideUViewModel) {
    val departure by viewModel.departure.collectAsState()
    val destination by viewModel.destination.collectAsState()
    val isLocating by viewModel.isLocating.collectAsState()
    val departureSuggestions by viewModel.departureSuggestions.collectAsState()
    val destinationSuggestions by viewModel.destinationSuggestions.collectAsState()
    val isSearchingDeparture by viewModel.isSearchingDeparture.collectAsState()
    val isSearchingDestination by viewModel.isSearchingDestination.collectAsState()

    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) {
                focusManager.clearFocus()
            }
            .imePadding() // 키보드 노출 시 높이 자동 조절 및 밀어올림
            .verticalScroll(rememberScrollState())
            .padding(20.dp), // 여백을 대담하게 늘림 (토스스타일)
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcoming Banner Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFF8FAFC), Color(0xFFEFF6FF)) // 플랫한 라이트 그라데이션
                    )
                )
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = "✨ 오늘의 나침반",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0284C7)
                    )
                }

                Text(
                    text = "어디로 떠나시나요?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )

                Text(
                    text = "맞춤 매너와 안전한 동선을 정리했어요.",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 16.sp,
                    style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph)
                )
            }
        }

        // Location Inputs Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // 그림자 최소화로 플랫한 토스 감성
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Departure input
                Column {
                    Text(
                        text = "출발지",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = departure,
                        onValueChange = { viewModel.setDeparture(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_departure"),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF0F172A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        trailingIcon = {
                            if (isLocating || isSearchingDeparture) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF0284C7)
                                )
                            } else if (departure.isNotEmpty()) {
                                IconButton(onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.setDeparture("")
                                }) {
                                    Text(text = "✕", fontSize = 14.sp, color = Color.Gray)
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.fetchCurrentGPS()
                                    },
                                    modifier = Modifier.testTag("gps_button")
                                ) {
                                    Text(text = "📍", fontSize = 16.sp)
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp), // 배민 스타일 둥글둥글한 라운딩
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = Color(0xFF0284C7),
                            unfocusedBorderColor = Color(0xFFEFF6FF)
                        ),
                        singleLine = true
                    )

                    if (departureSuggestions.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp))
                        ) {
                            Column {
                                departureSuggestions.forEach { suggestion ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.selectDepartureSuggestion(suggestion)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(text = "📍", fontSize = 11.sp)
                                        Text(
                                            text = suggestion,
                                            fontSize = 11.sp,
                                            color = Color(0xFF334155),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    if (suggestion != departureSuggestions.last()) {
                                        HorizontalDivider(color = Color(0xFFF1F5F9))
                                    }
                                }
                            }
                        }
                    }
                }

                // Destination input
                Column {
                    Text(
                        text = "도착지",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = destination,
                        onValueChange = { viewModel.setDestination(it) },
                        placeholder = {
                            Text(
                                "도착하는 곳 검색",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_destination"),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF0F172A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        trailingIcon = {
                            if (isSearchingDestination) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF0284C7)
                                )
                            } else if (destination.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setDestination("") }) {
                                    Text(text = "✕", fontSize = 14.sp, color = Color.Gray)
                                }
                            } else {
                                Text(text = "🔍", fontSize = 14.sp)
                            }
                        },
                        shape = RoundedCornerShape(24.dp), // 배민 스타일 둥글둥글한 라운딩
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = Color(0xFF0284C7),
                            unfocusedBorderColor = Color(0xFFEFF6FF)
                        ),
                        singleLine = true
                    )

                    if (destinationSuggestions.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp))
                        ) {
                            Column {
                                destinationSuggestions.forEach { suggestion ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectDestinationSuggestion(suggestion) }
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(text = "🏁", fontSize = 11.sp)
                                        Text(
                                            text = suggestion,
                                            fontSize = 11.sp,
                                            color = Color(0xFF334155),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    if (suggestion != destinationSuggestions.last()) {
                                        HorizontalDivider(color = Color(0xFFF1F5F9))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Purpose Selection Title
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "🎯", fontSize = 16.sp)
                Text(
                    text = "방문 목적",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
            }
        }

        // Grid of 8 purposes
        PurposeGrid(viewModel = viewModel)
    }
}

@Composable
fun PurposeGrid(viewModel: GuideUViewModel) {
    val items = viewModel.purposes.values.toList()
    val haptic = LocalHapticFeedback.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (i in items.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Item 1
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1.25f)
                        .clip(RoundedCornerShape(24.dp)) // 배민 감성 24dp 라운딩
                        .background(Color(android.graphics.Color.parseColor(items[i].bgColor)))
                        .border(
                            1.dp,
                            Color(android.graphics.Color.parseColor(items[i].textColor)).copy(alpha = 0.12f),
                            RoundedCornerShape(24.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.selectPurpose(items[i].id)
                        }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = items[i].emoji, fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = items[i].title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(android.graphics.Color.parseColor(items[i].textColor))
                        )
                    }
                }

                // Item 2
                if (i + 1 < items.size) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.25f)
                            .clip(RoundedCornerShape(24.dp)) // 배민 감성 24dp 라운딩
                        .background(Color(android.graphics.Color.parseColor(items[i + 1].bgColor)))
                        .border(
                            1.dp,
                            Color(android.graphics.Color.parseColor(items[i + 1].textColor)).copy(alpha = 0.12f),
                            RoundedCornerShape(24.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.selectPurpose(items[i + 1].id)
                        }
                        .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = items[i + 1].emoji, fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = items[i + 1].title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(android.graphics.Color.parseColor(items[i + 1].textColor))
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
