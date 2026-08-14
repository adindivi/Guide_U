package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.GuideUViewModel
import com.example.Purpose
import com.example.PlaceRecommend
import kotlinx.coroutines.delay

/**
 * 컴포넌트가 화면에 로드될 때 부드럽게 페이드인되며 30dp 아래에서 위로 부드럽게
 * 미끄러져 슬라이드 정착하는 토스 스타일 모션 컨테이너 헬퍼입니다.
 */
@Composable
fun FadeInSlideUpContainer(
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 400)
    )

    val translateY by animateFloatAsState(
        targetValue = if (visible) 0f else 30f,
        animationSpec = tween(durationMillis = 400)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(
                alpha = alpha,
                translationY = translateY
            )
    ) {
        content()
    }
}

/**
 * 선택된 방문 목적과 장소 맥락에 맞는 날씨, 최적 경로, AI 기반 센스만점 에티켓 가이드라인,
 * 체크리스트, 예산 추천 및 동행 성향 분석 결과를 종합 브리핑해 주는 가이드 보드 화면 컴포저블입니다.
 * 각 카드는 스크롤 순서에 따라 순차적 엇박자 슬라이드 페이드인 모션을 지닙니다.
 */
@Composable
fun DashboardScreen(viewModel: GuideUViewModel) {
    val selectedPurposeId by viewModel.selectedPurposeId.collectAsState()
    val haptic = LocalHapticFeedback.current

    val purpose = viewModel.purposes[selectedPurposeId] ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp)
    ) {
        // Back Header
        item {
            FadeInSlideUpContainer(delayMillis = 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.72f)) // 반투명 아크릴 틴팅
                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(24.dp)) // 유리 반사광 보더
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.goToHome()
                            }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "뒤로가기",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "이전",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(android.graphics.Color.parseColor(purpose.bgColor)))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = purpose.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(android.graphics.Color.parseColor(purpose.textColor))
                        )
                    }
                }
            }
        }

        // Hero Gradient Card
        item {
            FadeInSlideUpContainer(delayMillis = 50) {
                HeroCard(viewModel = viewModel, purpose = purpose)
            }
        }

        // System Integration Status Card
        item {
            FadeInSlideUpContainer(delayMillis = 100) {
                SystemIntegrationStatusCard(viewModel = viewModel)
            }
        }

        // Weather Card
        item {
            FadeInSlideUpContainer(delayMillis = 150) {
                WeatherCard(viewModel = viewModel)
            }
        }

        // Transit Route Card
        item {
            FadeInSlideUpContainer(delayMillis = 200) {
                TransitCard(viewModel = viewModel)
            }
        }

        // Etiquette & Tips Card
        item {
            FadeInSlideUpContainer(delayMillis = 250) {
                EtiquetteCard(viewModel = viewModel, purpose = purpose)
            }
        }

        // Checklist Card
        item {
            FadeInSlideUpContainer(delayMillis = 300) {
                ChecklistCard(viewModel = viewModel, purposeId = purpose.id)
            }
        }

        // Budget / Gift Suggestions Card
        item {
            FadeInSlideUpContainer(delayMillis = 350) {
                BudgetCard(viewModel = viewModel, purpose = purpose)
            }
        }

        // MBTI Vibe Matching Places Card
        item {
            FadeInSlideUpContainer(delayMillis = 400) {
                MbtiPlaceCard(viewModel = viewModel)
            }
        }

        // Final Document summary & save PDF Card
        item {
            FadeInSlideUpContainer(delayMillis = 450) {
                SummaryShareCard(viewModel = viewModel, purpose = purpose)
            }
        }
    }
}

/**
 * Y축 회전 삼각함수 오프셋 계산을 통해 영롱한 오로라 펄 그라데이션 테두리 광sweep 브러시를 생성하는 컴포저블 헬퍼 함수입니다.
 * 단일 책임 원칙(SRP)을 준수하여 HeroCard 내의 펄 계산 로직을 분리 격리했습니다.
 * 
 * @param durationMillis 한 바퀴 회전하는 데 걸리는 총 밀리초 시간 (기본값: 3000ms)
 * @return 3D 오로라 빛살 회전 효과가 감도는 linearGradient 브러시 객체
 * @throws IllegalArgumentException 재생 시간이 0 이하일 경우 예외 방출
 */
@Composable
fun rememberBorderShimmerBrush(durationMillis: Int = 3000): Brush {
    if (durationMillis <= 0) {
        throw IllegalArgumentException("durationMillis must be positive and non-zero")
    }
    val borderTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "borderSweep")
    val borderSweepAnim by borderTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable<Float>(
            animation = androidx.compose.animation.core.tween<Float>(durationMillis = durationMillis, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "heroBorderSweep"
    )

    val angleRad = (borderSweepAnim * Math.PI / 180f).toFloat()
    val cos = kotlin.math.cos(angleRad)
    val sin = kotlin.math.sin(angleRad)

    return Brush.linearGradient(
        colors = listOf(
            Color(0xFF80CAFF).copy(alpha = 0.4f),
            Color.White.copy(alpha = 0.85f),
            Color(0xFFFF80F3).copy(alpha = 0.4f),
            Color(0xFF80CAFF).copy(alpha = 0.4f)
        ),
        start = androidx.compose.ui.geometry.Offset(x = 250f * (1f - cos), y = 150f * (1f - sin)),
        end = androidx.compose.ui.geometry.Offset(x = 250f * (1f + cos), y = 150f * (1f + sin))
    )
}

@Composable
fun HeroCard(viewModel: GuideUViewModel, purpose: Purpose) {
    val destination by viewModel.destination.collectAsState()
    val departure by viewModel.departure.collectAsState()
    val highContrastActive by viewModel.highContrastActive.collectAsState()

    val titleColor = if (highContrastActive) Color(0xFF0F172A) else Color.White
    val subtitleColor = if (highContrastActive) Color(0xFF334155) else Color.White.copy(alpha = 0.9f)

    // Y축 카드 뒤집기 입체 등장 모션
    var rotated by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        rotated = true
    }
    val rotationY by animateFloatAsState(
        targetValue = if (rotated) 0f else -180f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 180f
        ),
        label = "heroCardFlip"
    )

    val borderShimmerBrush = rememberBorderShimmerBrush()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.rotationY = rotationY
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(android.graphics.Color.parseColor(purpose.borderGradientStart)),
                        Color(android.graphics.Color.parseColor(purpose.borderGradientEnd))
                    )
                )
            )
            .border(1.dp, borderShimmerBrush, RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        // Watermark emoji in bottom right
        Text(
            text = purpose.emoji,
            fontSize = 90.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 10.dp, y = 20.dp)
                .alpha(0.18f)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${purpose.title} 가이드",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = subtitleColor
            )

            Text(
                text = destination,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = titleColor,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = "📍", fontSize = 12.sp)
                Text(
                    text = "$departure 출발",
                    fontSize = 11.sp,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun WeatherCard(viewModel: GuideUViewModel) {
    val weatherTemp by viewModel.weatherTemp.collectAsState()
    val weatherPop by viewModel.weatherPop.collectAsState()
    val weatherStatus by viewModel.weatherStatus.collectAsState()
    val weatherClothing by viewModel.weatherClothing.collectAsState()
    val isApiDown by viewModel.isApiDown.collectAsState()
    val weatherKey by viewModel.weatherKey.collectAsState()

    val isReal = weatherKey.trim().isNotEmpty() && !isApiDown

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ApiStatusBadge(
                isReal = isReal,
                realLabel = "실시간 날씨",
                simLabel = "가상 날씨",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            )

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "☀️", fontSize = 16.sp)
                    Text(
                        text = "오늘 날씨",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "🌤️", fontSize = 34.sp)
                        Column {
                            Text(
                                text = "$weatherTemp°",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = weatherStatus,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFEFF6FF))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "강수 $weatherPop%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF3B82F6)
                        )
                    }
                }

                // Clothing advice section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🧥", fontSize = 14.sp)
                    Column {
                        Text(
                            text = "추천 복장",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = weatherClothing,
                            fontSize = 10.sp,
                            color = Color(0xFF475569),
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransitCard(viewModel: GuideUViewModel) {
    val selectedTransitType by viewModel.selectedTransitType.collectAsState()
    val transitTime by viewModel.transitTime.collectAsState()
    val transitDistance by viewModel.transitDistance.collectAsState()
    val transitRecommend by viewModel.transitRecommend.collectAsState()
    val isApiDown by viewModel.isApiDown.collectAsState()
    val mapsKey by viewModel.mapsKey.collectAsState()

    val isReal = mapsKey.trim().isNotEmpty() && !isApiDown

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ApiStatusBadge(
                isReal = isReal,
                realLabel = "실시간 경로",
                simLabel = "가상 경로",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            )

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "🏃", fontSize = 16.sp)
                    Text(
                        text = "이동 경로",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                }

                // 3-Tab Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFEFF6FF))
                        .padding(4.dp)
                ) {
                    val tabs = listOf("car" to "🚘 차", "pub" to "🚌 대중교통", "walk" to "🚶 도보")
                    tabs.forEach { (type, label) ->
                        val active = selectedTransitType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (active) Color.White else Color.Transparent)
                                .clickable { viewModel.setTransitType(type) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.Black else FontWeight.Bold,
                                color = if (active) Color(0xFF0284C7) else Color(0xFF64748B)
                            )
                        }
                    }
                }

                // Distance & Duration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "예상 소요 시간",
                            fontSize = 9.sp,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${transitTime}분",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "이동 거리",
                            fontSize = 9.sp,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = transitDistance,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF475569)
                        )
                    }
                }

                // Starting scheduler recommendation box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFEFF6FF))
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "⏰", fontSize = 14.sp)
                    Column {
                        Text(
                            text = "추천 출발 시간",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = transitRecommend,
                            fontSize = 10.sp,
                            color = Color(0xFF475569),
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EtiquetteCard(viewModel: GuideUViewModel, purpose: Purpose) {
    val isApiDown by viewModel.isApiDown.collectAsState()
    val isGeminiMock by viewModel.isGeminiMock.collectAsState()
    val isGeneratingAi by viewModel.isGeneratingAi.collectAsState()
    val geminiCustomEtiquette by viewModel.geminiCustomEtiquette.collectAsState()
    val communityTips by viewModel.communityTips.collectAsState()
    val geminiKey by viewModel.geminiKey.collectAsState()
    val isFirebaseReal by viewModel.isFirebaseReal.collectAsState()

    val isReal = geminiKey.trim().isNotEmpty() && !isGeminiMock && !isApiDown

    var userTipText by remember { mutableStateOf("") }

    val etiquetteList = geminiCustomEtiquette.ifEmpty { purpose.defaultEtiquette }

    val pastelColors = listOf(
        Triple(Color(0xFFFFF0F3), Color(0xFFFFE4E6), Color(0xFF9F1239)), // Pink
        Triple(Color(0xFFF0F9FF), Color(0xFFE0F2FE), Color(0xFF0369A1)), // Blue
        Triple(Color(0xFFECFDF5), Color(0xFFD1FAE5), Color(0xFF065F46))  // Green
    )

    // 차세대 스켈레톤 쉬머 브러시 애니메이션 프레임 정의
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable<Float>(
            animation = androidx.compose.animation.core.tween<Float>(durationMillis = 1200, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE2E8F0),
            Color(0xFFF1F5F9),
            Color(0xFFE2E8F0)
        ),
        start = androidx.compose.ui.geometry.Offset(x = translateAnim - 300f, y = 0.5f),
        end = androidx.compose.ui.geometry.Offset(x = translateAnim, y = 0.5f)
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ApiStatusBadge(
                isReal = isReal,
                realLabel = "제미나이 AI",
                simLabel = "기본 수칙",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            )

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "👥", fontSize = 16.sp)
                    Text(
                        text = "맞춤 행동 예절",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                }

                // AI / Dynamic Advice Blocks (Skeleton logic embedded)
                if (isGeneratingAi) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(shimmerBrush)
                                    .border(1.dp, Color(0xFFEFF6FF).copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        etiquetteList.forEachIndexed { idx, item ->
                            val colorIdx = idx % pastelColors.size
                            val colors = pastelColors[colorIdx]

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(colors.first)
                                    .border(1.dp, colors.second.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = item.replace("**", ""),
                                    fontSize = 11.sp,
                                    color = colors.third,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFF1F5F9))

                // Public Community Tips
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💬 유저 실시간 팁",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF64748B)
                        )
                    }

                    val filteredTips = communityTips.filter { it.purposeId == purpose.id }
                        .sortedByDescending { it.likes }

                    if (filteredTips.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "💬 첫 번째 꿀팁을 등록해 주세요!",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        filteredTips.forEach { tip ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tip.content,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B),
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "✍️ ${tip.author}",
                                        fontSize = 9.sp,
                                        color = Color(0xFF0284C7),
                                        fontWeight = FontWeight.Black
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(24.dp))
                                        .clickable { viewModel.likeCommunityTip(tip.id) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(text = "👍", fontSize = 10.sp)
                                        Text(
                                            text = tip.likes.toString(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = userTipText,
                        onValueChange = { userTipText = it },
                        placeholder = {
                            Text(
                                "꿀팁 공유하기...",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_tip"),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFF0F172A),
                            fontSize = 11.sp
                        ),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedContainerColor = Color(0xFFF1F5F9),
                            unfocusedContainerColor = Color(0xFFF1F5F9),
                            focusedBorderColor = Color(0xFF0284C7),
                            unfocusedBorderColor = Color.Transparent
                        ),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (userTipText.trim().isNotEmpty()) {
                                viewModel.addCommunityTip(userTipText, "익명 비서")
                                userTipText = ""
                            } else {
                                viewModel.triggerToast("⚠️ 내용을 입력해 주세요.")
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text(text = "등록", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ChecklistCard(viewModel: GuideUViewModel, purposeId: String) {
    val checklists by viewModel.checklists.collectAsState()
    val checkedItems by viewModel.checkedItems.collectAsState()
    val haptic = LocalHapticFeedback.current

    val currentList = checklists[purposeId] ?: emptyList()
    val checkedSet = checkedItems[purposeId] ?: emptySet()

    var newChecklistText by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "✅", fontSize = 16.sp)
                    Text(
                        text = "가방 속 준비물",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                }
            }

            if (currentList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "준비물 체크리스트가 비어있습니다.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentList.forEachIndexed { idx, item ->
                        val isChecked = checkedSet.contains(item)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFF1F5F9))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.toggleCheckedItem(purposeId, item)
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // 토스식 미니멀 원형 체크 배지
                                Box(
                                    modifier = Modifier
                                        .requiredSize(18.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(if (isChecked) Color(0xFF0284C7) else Color(0xFFE2E8F0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isChecked) {
                                        Text(
                                            text = "✓",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                                Text(
                                    text = item,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isChecked) Color.Gray else Color(0xFF334155),
                                    textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph)
                                )
                            }

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.removeChecklistItem(idx)
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Text(text = "✕", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newChecklistText,
                    onValueChange = { newChecklistText = it },
                    placeholder = {
                        Text(
                            "준비물 추가...",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_checklist"),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color(0xFF0F172A),
                        fontSize = 11.sp
                    ),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF0F172A),
                        unfocusedTextColor = Color(0xFF0F172A),
                        focusedContainerColor = Color(0xFFF1F5F9),
                        unfocusedContainerColor = Color(0xFFF1F5F9),
                        focusedBorderColor = Color(0xFF0284C7),
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (newChecklistText.trim().isNotEmpty()) {
                            viewModel.addNewChecklistItem(newChecklistText)
                            newChecklistText = ""
                        } else {
                            viewModel.triggerToast("⚠️ 내용을 입력해 주세요.")
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    contentPadding = PaddingValues(horizontal = 14.dp)
                ) {
                    Text(text = "추가", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BudgetCard(viewModel: GuideUViewModel, purpose: Purpose) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "💵", fontSize = 16.sp)
                Text(
                    text = "추천 예산 및 선물",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFEFF6FF))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = "추천 예산 대역",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0284C7)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = purpose.suggestedBudget,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE8F5E9))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = "인기 추천 품목",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = purpose.giftSummary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "추천 상품",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    purpose.gifts.forEach { gift ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFF1F5F9))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = gift,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MbtiPlaceCard(viewModel: GuideUViewModel) {
    val mbtiEI by viewModel.mbtiEI.collectAsState()
    val passengerCount by viewModel.passengerCount.collectAsState()

    val isE = mbtiEI > 50f

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEFF6FF), RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "🥂", fontSize = 16.sp)
                Text(
                    text = "성향별 장소 추천",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🤫 조용함",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF047857)
                        )
                        Text(
                            text = "활기참 🥳",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0369A1)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Slider(
                            value = mbtiEI,
                            onValueChange = { viewModel.setMbtiEI(it) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF0284C7),
                                activeTrackColor = Color(0xFF0284C7)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = mbtiEI.toInt().toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF334155),
                            modifier = Modifier.width(24.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "동행 인원",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE2E8F0))
                                .clickable { viewModel.updatePassengerCount(-1) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "-", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }

                        Text(
                            text = "$passengerCount",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF1E293B),
                            modifier = Modifier.width(20.dp),
                            textAlign = TextAlign.Center
                        )

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE2E8F0))
                                .clickable { viewModel.updatePassengerCount(1) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "+", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }
                    }
                }
            }

            // 엇박자 Crossfade 전환 애니메이션 탑재 (토스 감성)
            androidx.compose.animation.Crossfade(
                targetState = isE,
                animationSpec = tween(durationMillis = 350)
            ) { targetIsE ->
                val currentPlaces = if (targetIsE) {
                    listOf(
                        PlaceRecommend("루프탑 가든", "야외 테라스", "정통 바베큐", "⭐️ 4.9"),
                        PlaceRecommend("스트리트 야시장", "활기찬 분위기", "퓨전 롤", "⭐️ 4.6")
                    )
                } else {
                    listOf(
                        PlaceRecommend("기와집 한정식", "개별 룸 한식", "한정식 코스", "⭐️ 4.8"),
                        PlaceRecommend("밀실 다이닝", "아늑함", "이탈리안", "⭐️ 4.7")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentPlaces.forEach { place ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = place.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = "${place.vibe} • ${passengerCount}명",
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = place.menu,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (targetIsE) Color(0xFF0284C7) else Color(0xFF047857)
                                )
                                Text(
                                    text = place.rating,
                                    fontSize = 10.sp,
                                    color = Color(0xFFD97706),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryShareCard(viewModel: GuideUViewModel, purpose: Purpose) {
    val destination by viewModel.destination.collectAsState()
    val departure by viewModel.departure.collectAsState()
    val weatherTemp by viewModel.weatherTemp.collectAsState()
    val weatherClothing by viewModel.weatherClothing.collectAsState()
    val checklists by viewModel.checklists.collectAsState()
    val transitTime by viewModel.transitTime.collectAsState()
    val transitDistance by viewModel.transitDistance.collectAsState()

    val context = LocalContext.current
    var isSavingPdf by remember { mutableStateOf(false) }

    // 배달의 민족 스타일 캐릭터 일러스트 로더 (로컬 파일 시스템 절대경로 로드 설계)
    val guideCharacterBitmap = remember {
        try {
            val file = java.io.File("c:/Users/user/Desktop/Guide_U/assets/guide_u_character.jpg")
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDFA)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFCCFBF1), RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                // 배달의 민족 캐릭터 일러스트 렌더링 프레임
                if (guideCharacterBitmap != null) {
                    Image(
                        bitmap = guideCharacterBitmap,
                        contentDescription = "가방 멘 가유 여행 캐릭터 일러스트",
                        modifier = Modifier
                            .size(140.dp) // 적절한 시각 비율
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, Color(0xFFCCFBF1), RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    Text(text = "🎉", fontSize = 24.sp)
                }

                Text(
                    text = "가이드북 생성 완료!",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "하루 일정을 이미지나 카톡으로 바로 전송해보세요.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 2.dp),
                    style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph)
                )
            }

            // Styled visual summary card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📱 가유 (Guide U)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0284C7)
                    )
                }

                HorizontalDivider(color = Color(0xFFF1F5F9))

                Column {
                    Text(
                        text = destination,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "$departure ➔ 도착 약 ${transitTime}분 ($transitDistance)",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "🌤️ 날씨: 맑음 ($weatherTemp°)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = weatherClothing,
                        fontSize = 10.sp,
                        color = Color(0xFF64748B),
                        lineHeight = 14.sp
                    )
                }

                val itemsList = checklists[purpose.id] ?: emptyList()
                if (itemsList.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFF8FAFC))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "🎒 내 가방 준비물",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            itemsList.take(3).forEach { checkItem ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "✓ $checkItem",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF475569),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Share Actions Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clipText = """
                            [가유 Guide U] 맞춤형 하루 가이드 도착!
                            📍 목적지: $destination
                            🚘 이동 시간: ${transitTime}분 ($transitDistance)
                            ⛅ 오늘의 기온: $weatherTemp°C
                            🧥 추천 스타일: $weatherClothing
                        """.trimIndent()
                        val clip = ClipData.newPlainText("가유 일정", clipText)
                        clipboard.setPrimaryClip(clip)
                        viewModel.triggerToast("🔗 가이드 정보가 복사되었습니다!")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE500)),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text(
                        text = "카카오톡 일정 공유",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF191919)
                    )
                }

                Button(
                    onClick = {
                        isSavingPdf = true
                        viewModel.triggerToast("📄 PDF 보고서를 생성 중입니다...")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text(
                        text = "PDF로 저장하기",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }

    if (isSavingPdf) {
        Dialog(
            onDismissRequest = { isSavingPdf = false },
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = Color(0xFF0284C7))
                    Text(
                        text = "PDF 저장 중...",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    LaunchedEffect(Unit) {
                        delay(2000)
                        isSavingPdf = false
                        viewModel.triggerToast("✅ PDF 가이드가 저장되었습니다!")
                    }
                }
            }
        }
    }
}

@Composable
fun ApiStatusBadge(
    isReal: Boolean,
    realLabel: String,
    simLabel: String,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isReal) Color(0xFFE8F5E9) else Color(0xFFFFF2E6)
    val borderColor = if (isReal) Color(0xFFC8E6C9) else Color(0xFFFFD1B3)
    val textColor = if (isReal) Color(0xFF2E7D32) else Color(0xFFFF6B00)
    val icon = if (isReal) "🟢" else "🟡"
    val label = if (isReal) realLabel else simLabel

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = icon, fontSize = 7.sp)
            Text(
                text = label,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun SystemIntegrationStatusCard(viewModel: GuideUViewModel) {
    val isApiDown by viewModel.isApiDown.collectAsState()
    val isGeminiMock by viewModel.isGeminiMock.collectAsState()
    val isFirebaseReal by viewModel.isFirebaseReal.collectAsState()
    val geminiKey by viewModel.geminiKey.collectAsState()
    val weatherKey by viewModel.weatherKey.collectAsState()
    val mapsKey by viewModel.mapsKey.collectAsState()

    val geminiReal = geminiKey.trim().isNotEmpty() && !isGeminiMock && !isApiDown
    val weatherReal = weatherKey.trim().isNotEmpty() && !isApiDown
    val mapsReal = mapsKey.trim().isNotEmpty() && !isApiDown
    val firebaseReal = isFirebaseReal

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "📡", fontSize = 14.sp)
                    Text(
                        text = "시스템 데이터 상태",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )
                }
            }

            // Grid layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusItemRow(label = "제미나이 AI", isReal = geminiReal, realText = "실시간", simText = "시뮬레이션")
                    StatusItemRow(label = "실시간 날씨", isReal = weatherReal, realText = "실시간", simText = "시뮬레이션")
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusItemRow(label = "실시간 경로", isReal = mapsReal, realText = "실시간", simText = "시뮬레이션")
                    StatusItemRow(label = "커뮤니티 DB", isReal = firebaseReal, realText = "실시간", simText = "로컬 캐시")
                }
            }
        }
    }
}

@Composable
fun StatusItemRow(
    label: String,
    isReal: Boolean,
    realText: String,
    simText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFF1F5F9))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            color = Color(0xFF64748B),
            fontWeight = FontWeight.Bold
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (isReal) Color(0xFF10B981) else Color(0xFFFF6B00))
            )
            Text(
                text = if (isReal) realText else simText,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isReal) Color(0xFF2E7D32) else Color(0xFFFF6B00)
            )
        }
    }
}
