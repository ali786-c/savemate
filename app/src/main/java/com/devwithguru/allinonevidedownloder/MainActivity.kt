package com.devwithguru.allinonevidedownloder

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devwithguru.allinonevidedownloder.screens.*
import com.devwithguru.allinonevidedownloder.ui.theme.AllinonevidedownloderTheme
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState

val LocalCustomToast = staticCompositionLocalOf<(String) -> Unit> {
    { _ -> }
}

interface ThemeController {
    val isDark: Boolean
    val themeMode: ThemeMode
    fun setThemeMode(mode: ThemeMode)
}

val LocalThemeController = staticCompositionLocalOf<ThemeController> {
    error("No ThemeController provided")
}

val LocalSettingsManager = staticCompositionLocalOf<SettingsManager> {
    error("No SettingsManager provided")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Force white status bar icons (dark style) so they show on any background
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        handleShareIntent(intent)
        setContent {
            val context = LocalContext.current
            val settingsManager = remember { SettingsManager(context) }
            var currentThemeMode by remember { mutableStateOf(settingsManager.themeMode) }
            val systemIsDark = androidx.compose.foundation.isSystemInDarkTheme()

            val isDarkTheme = when (currentThemeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM_DEFAULT -> systemIsDark
            }

            val themeController = remember(currentThemeMode, systemIsDark) {
                object : ThemeController {
                    override val isDark: Boolean get() = isDarkTheme
                    override val themeMode: ThemeMode get() = currentThemeMode
                    override fun setThemeMode(mode: ThemeMode) {
                        settingsManager.themeMode = mode
                        currentThemeMode = mode
                    }
                }
            }

            CompositionLocalProvider(
                LocalThemeController provides themeController,
                LocalSettingsManager provides settingsManager
            ) {
                AllinonevidedownloderTheme(darkTheme = isDarkTheme) {
                    VortexApp()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
            val extractedUrl = extractUrl(sharedText)
            if (extractedUrl.isNotEmpty()) {
                sharedUrlToPaste = extractedUrl
            }
        }
    }

    private fun extractUrl(text: String): String {
        val pattern = java.util.regex.Pattern.compile(
            "https?://[a-zA-Z0-9.\\-_]+(?:/[a-zA-Z0-9.\\-_/?#&=]*)?",
            java.util.regex.Pattern.CASE_INSENSITIVE
        )
        val matcher = pattern.matcher(text)
        if (matcher.find()) {
            return matcher.group(0) ?: ""
        }
        return ""
    }

    companion object {
        var sharedUrlToPaste by mutableStateOf<String?>(null)
    }
}

private val screenIconMap: Map<String, Triple<ImageVector, ImageVector, String>> = mapOf(
    Screen.Home.route      to Triple(Icons.Filled.Home,           Icons.Outlined.Home,         "Home"),
    Screen.Downloads.route to Triple(Icons.Outlined.FileDownload,  Icons.Outlined.FileDownload,  "Downloads"),
    Screen.Settings.route  to Triple(Icons.Outlined.Settings,      Icons.Outlined.Settings,      "Settings")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VortexApp() {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope       = rememberCoroutineScope()

    // Switch to Home screen if a link is shared from another app
    LaunchedEffect(MainActivity.sharedUrlToPaste) {
        if (MainActivity.sharedUrlToPaste != null) {
            pagerState.animateScrollToPage(0)
        }
    }

    // ── Single navigation function used by both bottom bar and drawer ──
    val navigateTo: (Screen) -> Unit = { screen ->
        screen.tabIndex?.let { tabIndex ->
            scope.launch {
                pagerState.scrollToPage(tabIndex)
            }
        }
        scope.launch { drawerState.close() }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val showToast: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }

    CompositionLocalProvider(LocalCustomToast provides showToast) {
        ModalNavigationDrawer(
            drawerState     = drawerState,
            gesturesEnabled = drawerState.isOpen,
            drawerContent   = {
                MenuDrawerContent(
                    onClose    = { scope.launch { drawerState.close() } },
                    onNavigate = { screen -> navigateTo(screen) }
                )
            }
        ) {
            Scaffold(
                modifier       = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = Color(0xFF222831),
                            contentColor = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = 0.dp
                        )
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 86.dp + innerPadding.calculateBottomPadding())
                    ) { page ->
                        when (page) {
                            0 -> HomeScreen(onOpenMenu = { scope.launch { drawerState.open() } })
                            1 -> DownloadsScreen()
                            2 -> SettingsScreen()
                        }
                    }

                    CustomFloatingNavigationBar(
                        currentTab = pagerState.targetPage,
                        onTabSelected = { tabIndex ->
                            scope.launch {
                                pagerState.scrollToPage(tabIndex)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CustomFloatingNavigationBar(
    currentTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeController.current.isDark
    val screens = listOf(
        Triple(Screen.Home.tabIndex!!, screenIconMap[Screen.Home.route]!!, "Home"),
        Triple(Screen.Downloads.tabIndex!!, screenIconMap[Screen.Downloads.route]!!, "Download"),
        Triple(Screen.Settings.tabIndex!!, screenIconMap[Screen.Settings.route]!!, "Setting")
    )

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF1E1E22).copy(alpha = 0.95f) else Color(0xFFF1F3F5).copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
            .border(
                width = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f),
                shape = RoundedCornerShape(32.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            screens.forEach { (tabIndex, icons, label) ->
                val isSelected = currentTab == tabIndex

                val backgroundColor by animateColorAsState(
                    targetValue = if (isSelected) Color(0xFFEC1C63) else Color(0xFFEC1C63).copy(alpha = 0f),
                    animationSpec = tween(300),
                    label = "nav_item_bg"
                )

                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) Color.White else Color.Gray,
                    animationSpec = tween(300),
                    label = "nav_item_tint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onTabSelected(tabIndex)
                        }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 56.dp, height = 32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(backgroundColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) icons.first else icons.second,
                            contentDescription = label,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = fadeIn(animationSpec = tween(300)) + expandVertically(animationSpec = tween(300)),
                        exit = fadeOut(animationSpec = tween(300)) + shrinkVertically(animationSpec = tween(300))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                color = Color(0xFFEC1C63),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val id            : Int,
    val label         : String,
    val selectedIcon  : ImageVector,
    val unselectedIcon: ImageVector
)