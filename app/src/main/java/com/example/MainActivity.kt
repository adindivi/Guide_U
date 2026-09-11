package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

/**
 * 어플리케이션의 핵심 진입 액티비티입니다.
 * Edge-to-Edge 구성을 초기화하고 가유(Guide U)의 전체 테마와 메인 코디네이터 레이아웃을 로드합니다.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: GuideUViewModel = viewModel()
                val context = LocalContext.current
                viewModel.initPrefs(context)

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp) // 이중 패딩 방지
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(Color(0xFFF8FAFC)) // bg-slate-50
                    ) {
                        GuideUApp(viewModel)
                    }
                }
            }
        }
    }
}

/**
 * 전체 스크린 네비게이션 제어 및 전역 알림(Toast), API 세팅 모달,
 * 개발자 도구를 오버레이로 배치하고 조율하는 메인 컴포저블 라우터입니다.
 */
@Composable
fun GuideUApp(viewModel: GuideUViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    var showApiSettings by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Bar (com.example.ui.HeaderBar)
            HeaderBar(
                viewModel = viewModel,
                onProfileClick = { showApiSettings = true }
            )

            // Main Contents Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                androidx.compose.animation.AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        if (targetState == "dashboard") {
                            // Slide in from right (push)
                            (androidx.compose.animation.slideInHorizontally(
                                animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.86f, stiffness = 420f),
                                initialOffsetX = { fullWidth -> fullWidth }
                            ) + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(220)))
                            .togetherWith(
                                androidx.compose.animation.slideOutHorizontally(
                                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.86f, stiffness = 420f),
                                    targetOffsetX = { fullWidth -> -fullWidth / 3 }
                                ) + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(200))
                            )
                        } else {
                            // Slide in from left (pop/back)
                            (androidx.compose.animation.slideInHorizontally(
                                animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.86f, stiffness = 420f),
                                initialOffsetX = { fullWidth -> -fullWidth / 3 }
                            ) + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(220)))
                            .togetherWith(
                                androidx.compose.animation.slideOutHorizontally(
                                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.86f, stiffness = 420f),
                                    targetOffsetX = { fullWidth -> fullWidth }
                                ) + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(200))
                            )
                        }
                    },
                    label = "screenTransition"
                ) { screen ->
                    if (screen == "home") {
                        HomeScreen(viewModel = viewModel)
                    } else {
                        DashboardScreen(viewModel = viewModel)
                    }
                }
            }
        }

        // Developer Tools FAB (Bottom Right Overlay)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            DevToolsFloatingPanel(viewModel = viewModel)
        }

        // Settings / API Keys Input Dialog
        if (showApiSettings) {
            ApiSettingsDialog(
                viewModel = viewModel,
                onDismiss = { showApiSettings = false }
            )
        }

        // Global Toast Notification
        toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 24.dp, end = 24.dp)
            ) {
                ToastNotification(
                    message = msg,
                    onDismiss = { viewModel.clearToast() }
                )
            }
        }
    }
}
