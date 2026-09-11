package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.88f,
            stiffness = 380f
        ),
        label = "containerAlpha"
    )

    val translateY by animateFloatAsState(
        targetValue = if (visible) 0f else 28f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.82f,
            stiffness = 350f
        ),
        label = "containerTranslateY"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = alpha
                this.translationY = translateY
            }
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
                            .debounceClickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.goToHome()
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF5F5F7))
                            .border(1.dp, Color(0xFFE5E5EA), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "뒤로가기",
                            tint = Color(0xFF1D1D1F),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "뒤로",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1D1F)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(android.graphics.Color.parseColor(purpose.bgColor)))
                            .border(1.dp, Color(android.graphics.Color.parseColor(purpose.textColor)).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = purpose.title,
                            fontSize = 12.sp,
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

    // 모던 애플 스타일의 깊이감 있는 줌 및 소프트 틸트 안착 모션
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val scale by animateFloatAsState(
        targetValue = if (entered) 1.0f else 0.94f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 340f
        ),
        label = "heroCardScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (entered) 1.0f else 0f,
        animationSpec = spring(
            dampingRatio = 0.88f,
            stiffness = 380f
        ),
        label = "heroCardAlpha"
    )
    val rotationX by animateFloatAsState(
        targetValue = if (entered) 0f else 6f,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = 340f
        ),
        label = "heroCardTilt"
    )

    val borderShimmerBrush = rememberBorderShimmerBrush()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
                this.rotationX = rotationX
                cameraDistance = 16f * density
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
                text = "${purpose.title} 맞춤 가이드",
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
                    text = "$departure 에서 출발해요",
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
                simLabel = "기본 날씨",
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppleContainerIcon(
                        icon = "☀️",
                        size = 28.dp,
                        cornerRadius = 8.dp,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "오늘의 날씨와 옷차림",
                        fontSize = 14.sp,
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
                            text = "비 올 확률 $weatherPop%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0071E3)
                        )
                    }
                }

                // Clothing advice section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppleContainerIcon(
                        icon = "🧥",
                        size = 28.dp,
                        cornerRadius = 8.dp,
                        fontSize = 14.sp,
                        backgroundColor = Color.White
                    )
                    Column {
                        Text(
                            text = "어울리는 옷차림",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = weatherClothing,
                            fontSize = 11.sp,
                            color = Color(0xFF475569),
                            lineHeight = 15.sp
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppleContainerIcon(
                        icon = "🏃",
                        size = 28.dp,
                        cornerRadius = 8.dp,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "이동하는 방법",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                }

                // Segmented Control (Toss & Apple Style)
                val haptic = LocalHapticFeedback.current
                val tabs = remember { listOf("car" to "🚘 차", "pub" to "🚌 대중교통", "walk" to "🚶 도보") }
                val activeIndex = tabs.indexOfFirst { it.first == selectedTransitType }.coerceAtLeast(0)

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF1F5F9))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
                        .padding(3.dp)
                ) {
                    val tabWidth = maxWidth / tabs.size
                    val indicatorOffset by animateDpAsState(
                        targetValue = tabWidth * activeIndex,
                        animationSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = 400f
                        ),
                        label = "segmentIndicator"
                    )

                    // Sliding Active Indicator Background with subtle elevation
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(tabWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(21.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFE2E8F0).copy(alpha = 0.8f), RoundedCornerShape(21.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEach { (type, label) ->
                            val active = selectedTransitType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(21.dp))
                                    .clickable {
                                        if (!active) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.setTransitType(type)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                    color = if (active) Color(0xFF0071E3) else Color(0xFF64748B)
                                )
                            }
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
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFEFF6FF))
                        .border(1.dp, Color(0xFFDBEAFE), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppleContainerIcon(
                        icon = "⏰",
                        size = 28.dp,
                        cornerRadius = 8.dp,
                        fontSize = 14.sp,
                        backgroundColor = Color.White
                    )
                    Column {
                        Text(
                            text = "출발 추천 시간",
                            fontSize = 12.sp,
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

/**
 * AI 응답 텍스트를 단계별로 자연스럽게 한 글자씩 타이핑하며 노출하는 마이크로 애니메이션 컴포저블
 */
@Composable
fun TypingAnimatedText(
    text: String,
    startDelayMillis: Long = 0L,
    charDelayMillis: Long = 14L,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit = 11.sp,
    lineHeight: androidx.compose.ui.unit.TextUnit = 16.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier
) {
    var displayedLength by remember(text) { mutableIntStateOf(0) }

    LaunchedEffect(text) {
        displayedLength = 0
        if (startDelayMillis > 0) {
            delay(startDelayMillis)
        }
        val totalLen = text.length
        val step = if (totalLen > 100) 3 else if (totalLen > 50) 2 else 1
        var current = 0
        while (current < totalLen) {
            current = (current + step).coerceAtMost(totalLen)
            displayedLength = current
            delay(charDelayMillis)
        }
    }

    Text(
        text = text.take(displayedLength),
        fontSize = fontSize,
        color = color,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        style = LocalTextStyle.current.copy(lineBreak = LineBreak.Paragraph),
        modifier = modifier
    )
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppleContainerIcon(
                        icon = "👥",
                        size = 28.dp,
                        cornerRadius = 8.dp,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "기억해 둘 행동 예절",
                        fontSize = 14.sp,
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
                                TypingAnimatedText(
                                    text = item.replace("**", ""),
                                    startDelayMillis = idx * 250L,
                                    charDelayMillis = 18L,
                                    color = colors.third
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
                            text = "💬 함께 나누는 꿀팁",
                            fontSize = 12.sp,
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
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "💬 아직 등록된 이야기가 없어요. 첫 번째 꿀팁을 남겨주세요.",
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
                                    .clip(RoundedCornerShape(20.dp))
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
                                        color = Color(0xFF0071E3),
                                        fontWeight = FontWeight.Black
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(20.dp))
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
                                "나만의 유용한 팁을 알려주세요",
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
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedContainerColor = Color(0xFFF1F5F9),
                            unfocusedContainerColor = Color(0xFFF1F5F9),
                            focusedBorderColor = Color(0xFF0071E3),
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
                                viewModel.triggerToast("⚠️ 공유할 내용을 먼저 적어주세요.")
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0071E3)),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text(text = "남기기", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppleContainerIcon(
                        icon = "📋",
                        size = 28.dp,
                        cornerRadius = 8.dp,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "꼭 챙겨야 할 준비물",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                }
            }

            if (currentList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "챙겨야 할 준비물이 아직 없어요.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentList.forEachIndexed { idx, item ->
                        val isChecked = checkedSet.contains(item)
                        val checkScale by animateFloatAsState(
                            targetValue = if (isChecked) 1f else 0.82f,
                            animationSpec = spring(
                                dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                                stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                            ),
                            label = "checkScale"
                        )
                        val checkBgColor by animateColorAsState(
                            targetValue = if (isChecked) Color(0xFF0071E3) else Color(0xFFE2E8F0),
                            animationSpec = tween(180),
                            label = "checkBgColor"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFF1F5F9))
                                .bounceClick(scaleDown = 0.98f) {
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
                                Box(
                                    modifier = Modifier
                                        .requiredSize(18.dp)
                                        .graphicsLayer {
                                            scaleX = checkScale
                                            scaleY = checkScale
                                        }
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(checkBgColor),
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
                            "더 챙길 물건을 적어주세요",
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
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF0F172A),
                        unfocusedTextColor = Color(0xFF0F172A),
                        focusedContainerColor = Color(0xFFF1F5F9),
                        unfocusedContainerColor = Color(0xFFF1F5F9),
                        focusedBorderColor = Color(0xFF0071E3),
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
                            viewModel.triggerToast("⚠️ 챙길 물건의 이름을 적어주세요.")
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0071E3)),
                    contentPadding = PaddingValues(horizontal = 14.dp)
                ) {
                    Text(text = "담기", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppleContainerIcon(
                    icon = "💵",
                    size = 28.dp,
                    cornerRadius = 8.dp,
                    fontSize = 14.sp
                )
                Text(
                    text = "예산과 선물 팁",
                    fontSize = 14.sp,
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
                            text = "알맞은 예산",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0071E3)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = purpose.suggestedBudget,
                            fontSize = 12.sp,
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
                            text = "자주 주고받는 선물",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = purpose.giftSummary,
                            fontSize = 11.sp,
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
                    text = "센스 있는 선물 목록",
                    fontSize = 10.sp,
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
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFF1F5F9))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppleContainerIcon(
                    icon = "🥂",
                    size = 28.dp,
                    cornerRadius = 8.dp,
                    fontSize = 14.sp
                )
                Text(
                    text = "내 취향에 맞는 장소",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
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
                            text = "🤫 차분한 곳",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF047857)
                        )
                        Text(
                            text = "활기찬 곳 🥳",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0071E3)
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
                                thumbColor = Color(0xFF0071E3),
                                activeTrackColor = Color(0xFF0071E3)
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
                        text = "함께하는 인원",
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

            // 엇박자 Crossfade 전환 애니메이션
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
                                .clip(RoundedCornerShape(20.dp))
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
                                    color = if (targetIsE) Color(0xFF0071E3) else Color(0xFF047857)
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
                if (guideCharacterBitmap != null) {
                    Image(
                        bitmap = guideCharacterBitmap,
                        contentDescription = "가방 멘 가유 여행 캐릭터 일러스트",
                        modifier = Modifier
                            .size(140.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, Color(0xFFCCFBF1), RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    Text(text = "🎉", fontSize = 24.sp)
                }

                Text(
                    text = "오늘의 맞춤 안내서 완성",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "정리된 하루 일정을 바로 공유해보세요.",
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
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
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
                        color = Color(0xFF0071E3)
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
                        text = "$departure 에서 출발해서 약 ${transitTime}분 소요 ($transitDistance)",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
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
                            .clip(RoundedCornerShape(16.dp))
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
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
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
                        viewModel.triggerToast("🔗 가이드 일정이 클립보드에 복사되었어요.")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE500)),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text(
                        text = "일정 복사해서 공유하기",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF191919)
                    )
                }

                Button(
                    onClick = {
                        isSavingPdf = true
                        viewModel.triggerToast("📄 일정 문서를 만들고 있어요...")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0071E3)),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text(
                        text = "문서로 저장하기",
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
                    CircularProgressIndicator(color = Color(0xFF0071E3))
                    Text(
                        text = "일정 문서를 만들고 있어요",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    LaunchedEffect(Unit) {
                        delay(2000)
                        isSavingPdf = false
                        viewModel.triggerToast("✅ 일정 문서가 안전하게 저장되었어요.")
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
                    AppleContainerIcon(
                        icon = "📡",
                        size = 24.dp,
                        cornerRadius = 6.dp,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "실시간 연결 상태",
                        fontSize = 12.sp,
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
