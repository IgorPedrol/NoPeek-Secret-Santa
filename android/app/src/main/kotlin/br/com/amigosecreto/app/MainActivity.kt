package br.com.amigosecreto.app

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.amigosecreto.app.ui.screens.DrawDeliveryQueueScreen
import br.com.amigosecreto.app.ui.screens.DrawSetupScreen
import br.com.amigosecreto.app.ui.screens.ExclusionsScreen
import br.com.amigosecreto.app.ui.screens.HowItWorksScreen
import br.com.amigosecreto.app.ui.screens.SplashScreen
import br.com.amigosecreto.app.ui.theme.AmigoSecretoTheme
import br.com.amigosecreto.app.ui.viewmodel.DrawStep
import br.com.amigosecreto.app.ui.viewmodel.DrawViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = (application as AmigoSecretoApp).container
        // Warm-up silencioso: acorda o back-end no Render enquanto o usuário escolhe os contatos
        lifecycleScope.launch {
            container.drawRepository.warmUpServer(BuildConfig.DEFAULT_API_BASE_URL)
        }
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val initialOnboardingSeen = prefs.getBoolean(KEY_ONBOARDING_SEEN, false)
        val savedThemePref = prefs.getString(KEY_THEME_MODE, THEME_SYSTEM) ?: THEME_SYSTEM

        setContent {
            val systemDark = isSystemInDarkTheme()
            var themeMode by remember { mutableStateOf(savedThemePref) }
            val isDark = when (themeMode) {
                THEME_DARK -> true
                THEME_LIGHT -> false
                else -> systemDark
            }

            val toggleTheme = {
                val nextMode = if (isDark) THEME_LIGHT else THEME_DARK
                themeMode = nextMode
                prefs.edit().putString(KEY_THEME_MODE, nextMode).apply()
            }

            var showSplash by remember { mutableStateOf(true) }
            var showFirstLaunchGuide by remember { mutableStateOf(!initialOnboardingSeen) }
            var showHelpScreen by remember { mutableStateOf(false) }

            val hasDarkTopHeader = showSplash || (!showFirstLaunchGuide && !showHelpScreen)

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (hasDarkTopHeader || isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark || showSplash) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            AmigoSecretoTheme(darkTheme = isDark) {
                when {
                    showSplash -> SplashScreen(onFinished = { showSplash = false })

                    showFirstLaunchGuide -> HowItWorksScreen(
                        isFirstLaunch = true,
                        isDark = isDark,
                        onToggleTheme = toggleTheme,
                        onContinue = {
                            prefs.edit().putBoolean(KEY_ONBOARDING_SEEN, true).apply()
                            showFirstLaunchGuide = false
                        }
                    )

                    showHelpScreen -> HowItWorksScreen(
                        isFirstLaunch = false,
                        isDark = isDark,
                        onToggleTheme = toggleTheme,
                        onContinue = { showHelpScreen = false }
                    )

                    else -> {
                        val viewModel: DrawViewModel = viewModel(
                            factory = DrawViewModel.provideFactory(
                                contactsRepository = container.contactsRepository,
                                drawRepository = container.drawRepository,
                                organizerProfileStore = container.organizerProfileStore
                            )
                        )

                        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                        AnimatedContent(
                            targetState = uiState.currentStep,
                            label = "step-transition"
                        ) { step ->
                            when (step) {
                                DrawStep.SETUP -> DrawSetupScreen(
                                    uiState = uiState,
                                    isDark = isDark,
                                    onToggleTheme = toggleTheme,
                                    onEventNameChange = viewModel::onEventNameChange,
                                    onSuggestedBudgetChange = viewModel::onSuggestedBudgetChange,
                                    onSearchQueryChange = viewModel::onSearchQueryChange,
                                    onPermissionResult = viewModel::onContactsPermissionResult,
                                    onToggleContact = viewModel::toggleContact,
                                    onAddManualParticipant = viewModel::addManualParticipant,
                                    onQuickIncludeSelf = viewModel::includeSelfQuick,
                                    onIncludeSelfManually = viewModel::includeSelfManually,
                                    onRenameParticipant = viewModel::renameParticipant,
                                    onRemoveParticipant = viewModel::removeParticipant,
                                    onProceedToExclusions = viewModel::goToExclusionsStep,
                                    onOpenHowItWorks = { showHelpScreen = true },
                                    onClearError = viewModel::clearError
                                )

                                DrawStep.EXCLUSIONS -> ExclusionsScreen(
                                    uiState = uiState,
                                    isDark = isDark,
                                    onToggleTheme = toggleTheme,
                                    onBack = viewModel::backToSetupStep,
                                    onAddExclusion = viewModel::addMutualExclusion,
                                    onRemoveExclusion = viewModel::removeMutualExclusion,
                                    onDispatchDraw = viewModel::dispatchDraw,
                                    onOpenHowItWorks = { showHelpScreen = true },
                                    onClearError = viewModel::clearError
                                )

                                DrawStep.DELIVERY_QUEUE -> {
                                    val preparedDraw = uiState.preparedDraw
                                    if (preparedDraw != null) {
                                        DrawDeliveryQueueScreen(
                                            preparedDraw = preparedDraw,
                                            isDark = isDark,
                                            onToggleTheme = toggleTheme,
                                            onOpenWhatsApp = viewModel::onOpenWhatsAppForInvite,
                                            onResumeFromWhatsApp = viewModel::onResumeFromWhatsApp,
                                            onToggleSent = viewModel::toggleInviteSent,
                                            onStartNewDraw = viewModel::startNewDraw
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val PREFS_NAME = "nopeek_prefs"
        const val KEY_ONBOARDING_SEEN = "onboarding_completed"
        const val KEY_THEME_MODE = "theme_mode"
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
    }
}
