package com.nammahub.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.nammahub.app.NammaHubApp
import com.nammahub.app.core.Language
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.core.NammaHubTheme
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.data.prefs.AppSettings
import com.nammahub.app.ui.auth.ForgotPinScreen
import com.nammahub.app.ui.auth.LockScreen
import com.nammahub.app.ui.auth.LoginScreen
import com.nammahub.app.ui.auth.RegisterScreen
import com.nammahub.app.ui.auth.SplashScreen
import com.nammahub.app.ui.auth.WelcomeScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class AuthRoute { WELCOME, REGISTER, LOGIN }

@Composable
fun RootApp() {
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()

    val settings by produceState<AppSettings?>(initialValue = null) {
        graph.settings.flow.collect { value = it }
    }
    var storedUser by remember { mutableStateOf<LocalUser?>(null) }
    var userLoaded by remember { mutableStateOf(false) }
    var minSplash by remember { mutableStateOf(false) }
    var unlocked by rememberSaveable { mutableStateOf(false) }
    var showForgot by rememberSaveable { mutableStateOf(false) }
    var authRoute by rememberSaveable { mutableStateOf(AuthRoute.WELCOME) }

    LaunchedEffect(Unit) {
        graph.seed.ensureSeeded()
        storedUser = graph.users.first()
        userLoaded = true
        delay(650)
        minSplash = true
    }

    val language = Language.from(settings?.language)
    val themeMode = settings?.themeMode ?: "system"
    val activeUser = storedUser?.takeIf { settings?.activeUserId == it.id }

    suspend fun reloadUser() {
        storedUser = graph.users.first()
        userLoaded = true
    }

    suspend fun activate(userId: Long) {
        graph.settings.setActiveUser(userId)
        reloadUser()
        unlocked = true
        showForgot = false
    }

    suspend fun wipeEverything() {
        withContext(Dispatchers.IO) {
            graph.db.clearAllTables()
            File(context.filesDir, "avatars").deleteRecursively()
            File(context.cacheDir, "backups").deleteRecursively()
            graph.settings.clearAll()
        }
        storedUser = null
        userLoaded = true
        unlocked = false
        showForgot = false
        authRoute = AuthRoute.WELCOME
    }

    NammaHubTheme(themeMode = themeMode) {
        androidx.compose.runtime.CompositionLocalProvider(LocalLanguage provides language) {
            when {
                settings == null || !userLoaded || !minSplash -> SplashScreen()

                activeUser == null -> when (authRoute) {
                    AuthRoute.WELCOME -> WelcomeScreen(
                        hasProfile = storedUser != null,
                        onRegister = { authRoute = AuthRoute.REGISTER },
                        onLogin = { authRoute = AuthRoute.LOGIN },
                        onGuest = {
                            scope.launch {
                                val outcome = graph.users.createGuest()
                                if (outcome.userId != null) activate(outcome.userId)
                            }
                        },
                        onToggleLanguage = {
                            scope.launch {
                                graph.settings.setLanguage(if (language == Language.TA) "en" else "ta")
                            }
                        }
                    )

                    AuthRoute.REGISTER -> RegisterScreen(
                        onBack = { authRoute = AuthRoute.WELCOME },
                        onSubmit = { name, phone, pin, question, answer ->
                            graph.users.register(name, phone, pin, question, answer)
                        },
                        onSuccess = { id -> scope.launch { activate(id) } }
                    )

                    AuthRoute.LOGIN -> LoginScreen(
                        maskedPhone = graph.users.maskedPhone(
                            storedUser?.let { graph.secureStore.decrypt(it.phoneEncrypted) }
                        ),
                        onBack = { authRoute = AuthRoute.WELCOME },
                        onSubmit = { phone, pin -> graph.users.loginWithPhone(phone, pin) },
                        onSuccess = { id -> scope.launch { activate(id) } }
                    )
                }

                activeUser.hasPin && !unlocked -> {
                    if (showForgot) {
                        ForgotPinScreen(
                            user = activeUser,
                            maskedPhone = graph.users.maskedPhone(
                                graph.secureStore.decrypt(activeUser.phoneEncrypted)
                            ),
                            onBack = { showForgot = false },
                            verifyAnswer = { answer -> graph.users.verifySecurityAnswer(activeUser.id, answer) },
                            setNewPin = { pin -> graph.users.resetPin(activeUser.id, pin).userId != null },
                            onSuccess = {
                                unlocked = true
                                showForgot = false
                            },
                            onResetProfile = { scope.launch { wipeEverything() } }
                        )
                    } else {
                        LockScreen(
                            user = activeUser,
                            maskedPhone = graph.users.maskedPhone(
                                graph.secureStore.decrypt(activeUser.phoneEncrypted)
                            ),
                            onUnlock = { pin -> graph.users.unlockWithPin(activeUser.id, pin) },
                            onVerified = { unlocked = true },
                            onForgotPin = { showForgot = true }
                        )
                    }
                }

                else -> MainShell(
                    user = activeUser,
                    settings = settings!!,
                    onLogout = {
                        scope.launch {
                            graph.settings.clearSession()
                            unlocked = false
                            userLoaded = true
                            authRoute = AuthRoute.WELCOME
                        }
                    },
                    onLanguageChange = { code -> scope.launch { graph.settings.setLanguage(code) } },
                    onThemeChange = { mode -> scope.launch { graph.settings.setTheme(mode) } },
                    onWipeEverything = { scope.launch { wipeEverything() } },
                    onProfileUpdated = { scope.launch { reloadUser() } }
                )
            }
        }
    }
}
