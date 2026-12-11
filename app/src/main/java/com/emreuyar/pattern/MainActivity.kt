package com.emreuyar.pattern

import android.Manifest
import android.app.UiModeManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.emreuyar.pattern.domain.model.ThemeConfig
import com.emreuyar.pattern.ui.navigation.Destination
import com.emreuyar.pattern.ui.navigation.LocalNavActions
import com.emreuyar.pattern.ui.navigation.NavActions
import com.emreuyar.pattern.ui.navigation.NavHost
import com.emreuyar.pattern.ui.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // A restored page may not be the home page, so only a new launch waits for it.
        val isRestored = savedInstanceState != null
        splashScreen.setKeepOnScreenCondition {
            if (isRestored) viewModel.uiState.value == null else !viewModel.isContentReady
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            // Covered by the splash screen until the preferences are loaded.
            val (startDestination, themeConfig) = uiState ?: return@setContent

            val darkTheme = when (themeConfig) {
                ThemeConfig.FOLLOW_SYSTEM -> isSystemInDarkTheme()
                ThemeConfig.LIGHT -> false
                ThemeConfig.DARK -> true
            }

            LaunchedEffect(themeConfig) { applyToSystemUi(themeConfig) }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
                onDispose { }
            }

            AppTheme(darkTheme = darkTheme) {
                val backgroundColor = MaterialTheme.colorScheme.background.toArgb()
                LaunchedEffect(backgroundColor) { window.decorView.setBackgroundColor(backgroundColor) }

                MainContent(startDestination)
            }
        }
    }

    /** Lets the system draw the next splash screen in the theme of the app instead of its own. */
    private fun applyToSystemUi(themeConfig: ThemeConfig) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        getSystemService(UiModeManager::class.java).setApplicationNightMode(
            when (themeConfig) {
                ThemeConfig.FOLLOW_SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                ThemeConfig.LIGHT -> UiModeManager.MODE_NIGHT_NO
                ThemeConfig.DARK -> UiModeManager.MODE_NIGHT_YES
            }
        )
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    @Composable
    private fun MainContent(startDestination: Destination) {
        val context = LocalContext.current
        val navController = rememberNavController()
        val canAddHabit by viewModel.canAddHabit.collectAsStateWithLifecycle()
        val currentCanAddHabit by rememberUpdatedState(canAddHabit)
        val actions = remember(navController) { NavActions(navController) { currentCanAddHabit } }

        LaunchedEffect(navController) {
            val habitId = intent.getIntExtra("HABIT_ID", -1)
            if (habitId != -1) {
                intent.removeExtra("HABIT_ID")
                actions.navigateToDetail(habitId)
                // The home page may be covered before it has loaded.
                viewModel.onHomeReady()
            }
        }

        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { /* Handle result */ }

        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }

        CompositionLocalProvider(LocalNavActions provides actions) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { paddingValues ->
                NavHost(
                    navController = navController,
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    startDestination = startDestination,
                    onHomeReady = viewModel::onHomeReady,
                    onOnboardingFinish = {
                        viewModel.completeOnboarding()
                        actions.finishOnboarding()
                    }
                )
            }
        }
    }
}
