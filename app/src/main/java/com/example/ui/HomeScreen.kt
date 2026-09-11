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
import androidx.compose.ui.text.style.TextOverflow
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppleContainerIcon(
                        icon = "✨",
                        size = 24.dp,
                        cornerRadius = 7.dp,
                        fontSize = 12.sp,
                        backgroundColor = Color.White,
                        borderColor = Color(0xFFE2E8F0)
                    )
                    Text(
                        text = "가유 나침반",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0071E3) // Apple Action Blue
                    )
                }

                Text(
                    text = "오늘 어디로 향하시나요",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )

                Text(
                    text = "소중한 일정에 꼭 맞는 예절과 이동 경로를 정리해 드릴게요.",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 17.sp,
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        AppleContainerIcon(
                            icon = "📍",
                            size = 20.dp,
                            cornerRadius = 6.dp,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "출발하는 곳",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E293B)
                        )
                    }
                    OutlinedTextField(
                        value = departure,
                        onValueChange = { viewModel.setDeparture(it) },
                        placeholder = {
                            Text(
                                "출발할 장소를 입력해주세요",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_departure"),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        trailingIcon = {
                            if (isLocating || isSearchingDeparture) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF0071E3)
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
                                    AppleContainerIcon(
                                        icon = "📍",
                                        size = 28.dp,
                                        cornerRadius = 8.dp,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = Color(0xFF0071E3),
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        singleLine = true
                    )

                    androidx.compose.animation.AnimatedVisibility(
                        visible = departureSuggestions.isNotEmpty(),
                        enter = androidx.compose.animation.expandVertically(
                            animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 420f)
                        ) + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(180)),
                        exit = androidx.compose.animation.shrinkVertically(
                            animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 420f)
                        ) + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(150))
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                        ) {
                            Column {
                                departureSuggestions.forEach { place ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.selectDepartureSuggestion(place)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        AppleContainerIcon(
                                            icon = "📍",
                                            size = 32.dp,
                                            cornerRadius = 10.dp,
                                            fontSize = 15.sp
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = place.name,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F172A),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (place.category.isNotEmpty()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .background(Color(0xFFEFF6FF), RoundedCornerShape(6.dp))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = place.category,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color(0xFF0071E3)
                                                        )
                                                    }
                                                }
                                            }
                                            if (place.displayAddress.isNotEmpty()) {
                                                Text(
                                                    text = place.displayAddress,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF64748B),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (place != departureSuggestions.last()) {
                                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Destination input
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        AppleContainerIcon(
                            icon = "🏁",
                            size = 20.dp,
                            cornerRadius = 6.dp,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "도착하는 곳",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E293B)
                        )
                    }
                    OutlinedTextField(
                        value = destination,
                        onValueChange = { viewModel.setDestination(it) },
                        placeholder = {
                            Text(
                                "도착할 장소를 입력해주세요",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_destination"),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        trailingIcon = {
                            if (isSearchingDestination) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF0071E3)
                                )
                            } else if (destination.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setDestination("") }) {
                                    Text(text = "✕", fontSize = 14.sp, color = Color.Gray)
                                }
                            } else {
                                AppleContainerIcon(
                                    icon = "🔍",
                                    size = 28.dp,
                                    cornerRadius = 8.dp,
                                    fontSize = 13.sp
                                )
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = Color(0xFF0071E3),
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        singleLine = true
                    )

                    androidx.compose.animation.AnimatedVisibility(
                        visible = destinationSuggestions.isNotEmpty(),
                        enter = androidx.compose.animation.expandVertically(
                            animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 420f)
                        ) + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(180)),
                        exit = androidx.compose.animation.shrinkVertically(
                            animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 420f)
                        ) + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(150))
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                        ) {
                            Column {
                                destinationSuggestions.forEach { place ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.selectDestinationSuggestion(place)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        AppleContainerIcon(
                                            icon = "🏁",
                                            size = 32.dp,
                                            cornerRadius = 10.dp,
                                            fontSize = 15.sp
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = place.name,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F172A),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (place.category.isNotEmpty()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .background(Color(0xFFEFF6FF), RoundedCornerShape(6.dp))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = place.category,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color(0xFF0071E3)
                                                        )
                                                    }
                                                }
                                            }
                                            if (place.displayAddress.isNotEmpty()) {
                                                Text(
                                                    text = place.displayAddress,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF64748B),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (place != destinationSuggestions.last()) {
                                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppleContainerIcon(
                    icon = "🎯",
                    size = 28.dp,
                    cornerRadius = 8.dp,
                    fontSize = 14.sp
                )
                Text(
                    text = "어떤 일정으로 가시나요",
                    fontSize = 15.sp,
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
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(android.graphics.Color.parseColor(items[i].bgColor)))
                        .border(
                            1.dp,
                            Color(android.graphics.Color.parseColor(items[i].textColor)).copy(alpha = 0.12f),
                            RoundedCornerShape(20.dp)
                        )
                        .bounceClick {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.selectPurpose(items[i].id)
                        }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AppleContainerIcon(
                            icon = items[i].emoji,
                            size = 46.dp,
                            cornerRadius = 14.dp,
                            fontSize = 24.sp,
                            backgroundColor = Color.White.copy(alpha = 0.85f),
                            borderColor = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = items[i].title,
                            fontSize = 13.sp,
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
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(android.graphics.Color.parseColor(items[i + 1].bgColor)))
                            .border(
                                1.dp,
                                Color(android.graphics.Color.parseColor(items[i + 1].textColor)).copy(alpha = 0.12f),
                                RoundedCornerShape(20.dp)
                            )
                            .bounceClick {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.selectPurpose(items[i + 1].id)
                            }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AppleContainerIcon(
                                icon = items[i + 1].emoji,
                                size = 46.dp,
                                cornerRadius = 14.dp,
                                fontSize = 24.sp,
                                backgroundColor = Color.White.copy(alpha = 0.85f),
                                borderColor = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = items[i + 1].title,
                                fontSize = 13.sp,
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
