package com.example.ui

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer

/**
 * 다중 연속 클릭(버튼 연타 및 중복 요청)을 방지하고
 * 터치 충돌을 방지하는 안전한 디바운스 클릭 확장 함수입니다.
 *
 * @param debounceIntervalMillis 클릭 간 최소 허용 대기 밀리초 (기본값: 500ms)
 * @param enabled 클릭 가능 여부
 * @param interactionSource 터치 상호작용 소스
 * @param onClick 클릭 발생 시 실행할 람다 함수
 */
fun Modifier.debounceClickable(
    debounceIntervalMillis: Long = 500L,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    onClick: () -> Unit
): Modifier = composed {
    var lastClickTime by remember { mutableLongStateOf(0L) }
    val actualSource = interactionSource ?: remember { MutableInteractionSource() }

    this.clickable(
        enabled = enabled,
        interactionSource = actualSource,
        indication = null
    ) {
        val currentTime = SystemClock.uptimeMillis()
        if (currentTime - lastClickTime >= debounceIntervalMillis) {
            lastClickTime = currentTime
            onClick()
        }
    }
}

/**
 * 터치 시 부드럽게 축소(0.95f)되었다가 손을 뗄 때 경쾌하게 튕겨 복귀하는
 * 토스·애플 스타일의 스프링 바운스 클릭 확장 함수입니다.
 */
fun Modifier.bounceClick(
    scaleDown: Float = 0.95f,
    enabled: Boolean = true,
    debounceIntervalMillis: Long = 450L,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) scaleDown else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounceScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .debounceClickable(
            debounceIntervalMillis = debounceIntervalMillis,
            enabled = enabled,
            interactionSource = interactionSource,
            onClick = onClick
        )
}

/**
 * 애플 레퍼런스 디자인 시스템 규격을 준수하는 컨테이너형 아이콘 컴포저블입니다.
 * 18dp 곡률, Apple Fog Canvas(#F5F5F7), 시그니처 액션 블루(#0071E3) 틴트를 지원합니다.
 */
@Composable
fun AppleContainerIcon(
    icon: String,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    cornerRadius: Dp = 10.dp,
    fontSize: TextUnit = 16.sp,
    isActive: Boolean = false,
    backgroundColor: Color = Color(0xFFF5F5F7),
    borderColor: Color = Color(0xFFE5E5EA),
    activeContainerColor: Color = Color(0xFF0071E3).copy(alpha = 0.12f),
    activeBorderColor: Color = Color(0xFF0071E3).copy(alpha = 0.35f)
) {
    val bg = if (isActive) activeContainerColor else backgroundColor
    val border = if (isActive) activeBorderColor else borderColor

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg)
            .border(
                1.dp,
                border,
                RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = icon,
            fontSize = fontSize
        )
    }
}
