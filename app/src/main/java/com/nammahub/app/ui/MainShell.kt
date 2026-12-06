package com.nammahub.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.nammahub.app.NammaHubApp
import com.nammahub.app.privacy.ConsentManager
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.data.prefs.AppSettings
import com.nammahub.app.ui.ads.AppOpenAdController
import com.nammahub.app.ui.ads.BannerAd
import com.nammahub.app.ui.ads.InterstitialController
import com.nammahub.app.ui.ads.adRequestsEnabled
import com.nammahub.app.ui.ads.findActivity
import com.nammahub.app.ui.screens.AboutScreen
import com.nammahub.app.ui.screens.BusinessDetailScreen
import com.nammahub.app.ui.screens.CommunityScreen
import com.nammahub.app.ui.screens.EditProfileScreen
import com.nammahub.app.ui.screens.EntertainmentScreen
import com.nammahub.app.ui.screens.ExpensesScreen
import com.nammahub.app.ui.screens.FactsScreen
import com.nammahub.app.ui.screens.FavoritesScreen
import com.nammahub.app.ui.screens.FeedbackScreen
import com.nammahub.app.ui.screens.GalleryScreen
import com.nammahub.app.ui.screens.HistoryScreen
import com.nammahub.app.ui.screens.HomeScreen
import com.nammahub.app.ui.screens.LearnHubScreen
import com.nammahub.app.ui.screens.LegalScreen
import com.nammahub.app.ui.screens.NoteEditorScreen
import com.nammahub.app.ui.screens.NotesScreen
import com.nammahub.app.ui.screens.NotificationsScreen
import com.nammahub.app.ui.screens.PlannerScreen
import com.nammahub.app.ui.screens.ProductivityScreen
import com.nammahub.app.ui.screens.ProfileScreen
import com.nammahub.app.ui.screens.QuizScreen
import com.nammahub.app.ui.screens.RewardsScreen
import com.nammahub.app.ui.screens.ServicesScreen
import com.nammahub.app.ui.screens.SettingsScreen
import com.nammahub.app.ui.screens.ShoppingScreen
import com.nammahub.app.ui.screens.TaskEditorScreen
import com.nammahub.app.ui.screens.TasksScreen
import com.nammahub.app.ui.screens.ToolHostScreen
import com.nammahub.app.ui.screens.ToolsHubScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class Tab(val screen: Screen, val emoji: String, val en: String, val ta: String)

private val tabs = listOf(
    Tab(Screen.Home, "🏠", "Home", "முகப்பு"),
    Tab(Screen.Tools, "🧰", "Tools", "கருவிகள்"),
    Tab(Screen.Learn, "📚", "Learn", "கற்க"),
    Tab(Screen.Rewards, "⭐", "Rewards", "வெகுமதிகள்"),
    Tab(Screen.Profile, "👤", "Profile", "சுயவிவரம்")
)

@Composable
fun MainShell(
    user: LocalUser,
    settings: AppSettings,
    onLogout: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onWipeEverything: () -> Unit,
    onProfileUpdated: () -> Unit
) {
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val navigator = remember { AppNavigator() }
    val interstitial = remember { InterstitialController() }
    var appOpenAttempted by remember { mutableStateOf(false) }
    val screen = navigator.current
    val isTabRoot = tabs.any { it.screen == screen }

    BackHandler(enabled = navigator.canGoBack) { navigator.back() }

    val umpCanRequestAds = ConsentManager.canRequestAds
    LaunchedEffect(settings.adsConsent, umpCanRequestAds) {
        val adsAllowed = adRequestsEnabled(settings.adsConsent == "allowed")
        if (adsAllowed) {
            interstitial.preload(context, settings.adsConsent == "allowed")
            AppOpenAdController.preload(context, settings.adsConsent == "allowed")
        }
        delay(500)
        val now = System.currentTimeMillis()
        val eligible = !appOpenAttempted &&
            adRequestsEnabled(settings.adsConsent == "allowed") &&
            now - settings.openAdLastShown > 4L * 60 * 60 * 1000
        if (eligible) {
            appOpenAttempted = true
            val activity = context.findActivity()
            if (activity != null) {
                AppOpenAdController.showIfReady(activity, settings.adsConsent == "allowed")
                graph.settings.setOpenAdLast(now)
            }
        }
    }

    LaunchedEffect(screen) {
        if (screen is Screen.Tool) {
            val def = ToolCatalog.byId(screen.id)
            if (def != null) {
                graph.activity.record(user.id, def.id, def.titleEn, def.titleTa)
            }
            val count = graph.settings.bumpToolOpenCount()
            if (count % 4 == 0 && adRequestsEnabled(settings.adsConsent == "allowed")) {
                val activity = context.findActivity()
                if (activity != null) interstitial.showIfReady(activity, settings.adsConsent == "allowed")
            }
        } else {
            when (screen) {
                Screen.Entertainment -> graph.activity.record(user.id, "entertainment", "Entertainment", "பொழுதுபோக்கு")
                Screen.Services -> graph.activity.record(user.id, "services", "Local services", "உள்ளூர் சேவைகள்")
                Screen.Community -> graph.activity.record(user.id, "community", "Community", "சமூகம்")
                Screen.Productivity -> graph.activity.record(user.id, "productivity", "Productivity", "உற்பத்தித்திறன்")
                Screen.Gallery -> graph.activity.record(user.id, "gallery", "Gallery", "படத்தொகுப்பு")
                else -> Unit
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            when (screen) {
                is Screen.Home -> HomeScreen(user, navigator)
                is Screen.Tools -> ToolsHubScreen(user, navigator)
                is Screen.Tool -> ToolHostScreen(screen.id, user, navigator)
                is Screen.Learn -> LearnHubScreen(user, navigator)
                is Screen.Quiz -> QuizScreen(user, navigator, screen.category)
                is Screen.Facts -> FactsScreen(navigator)
                is Screen.Rewards -> RewardsScreen(user, navigator, settings.adsConsent)
                is Screen.Entertainment -> EntertainmentScreen(user, navigator)
                is Screen.Gallery -> GalleryScreen(user, navigator)
                is Screen.Services -> ServicesScreen(user, navigator)
                is Screen.BusinessDetail -> BusinessDetailScreen(user, navigator, screen.id)
                is Screen.Community -> CommunityScreen(user, navigator)
                is Screen.Feedback -> FeedbackScreen(user, navigator)
                is Screen.Productivity -> ProductivityScreen(user, navigator)
                is Screen.Notes -> NotesScreen(user, navigator)
                is Screen.NoteEditor -> NoteEditorScreen(user, navigator, screen.noteId)
                is Screen.Tasks -> TasksScreen(user, navigator)
                is Screen.Planner -> PlannerScreen(user, navigator)
                is Screen.TaskEditor -> TaskEditorScreen(user, navigator, screen.taskId, screen.planner)
                is Screen.Expenses -> ExpensesScreen(user, navigator)
                is Screen.Shopping -> ShoppingScreen(user, navigator)
                is Screen.Favorites -> FavoritesScreen(user, navigator)
                is Screen.History -> HistoryScreen(user, navigator)
                is Screen.Profile -> ProfileScreen(
                    user = user,
                    settings = settings,
                    navigator = navigator,
                    onLogout = onLogout,
                    onLanguageChange = onLanguageChange,
                    onThemeChange = onThemeChange,
                    onWipeEverything = onWipeEverything,
                    onProfileUpdated = onProfileUpdated
                )
                is Screen.EditProfile -> EditProfileScreen(user, navigator, onProfileUpdated)
                is Screen.Settings -> SettingsScreen(
                    user = user,
                    settings = settings,
                    navigator = navigator,
                    onLanguageChange = onLanguageChange,
                    onThemeChange = onThemeChange,
                    onWipeEverything = onWipeEverything,
                    onShowPrivacyOptions = { activity -> ConsentManager.showPrivacyOptions(activity) }
                )
                is Screen.Notifications -> NotificationsScreen(navigator)
                is Screen.About -> AboutScreen(navigator)
                is Screen.Legal -> LegalScreen(navigator, screen.kind)
                is Screen.Splash -> HomeScreen(user, navigator)
            }
        }
        if (isTabRoot) {
            BannerAd(enabled = settings.adsConsent == "allowed" && umpCanRequestAds)
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                tabs.forEach { tab ->
                    val selected = tab.screen == screen
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (!selected) navigator.tab(tab.screen)
                        },
                        icon = { Text(tab.emoji, fontSize = 20.sp) },
                        label = {
                            Text(
                                tr(tab.en, tab.ta),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    }

    // Keep the next interstitial warming while the user works.
    LaunchedEffect(screen) {
        if (screen is Screen.Tool && adRequestsEnabled(settings.adsConsent == "allowed")) {
            scope.launch { interstitial.preload(context, settings.adsConsent == "allowed") }
        }
    }
}
