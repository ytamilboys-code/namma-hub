package com.nammahub.app.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.nammahub.app.BuildConfig
import com.nammahub.app.NammaHubApp
import com.nammahub.app.privacy.ConsentManager
import com.nammahub.app.core.BrandCyan
import com.nammahub.app.core.BrandGradient
import com.nammahub.app.core.DateCalc
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.core.Language
import com.nammahub.app.core.formatMoney
import com.nammahub.app.data.db.AppNotification
import com.nammahub.app.data.db.FeedbackEntry
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.data.db.Note
import com.nammahub.app.data.db.Task
import com.nammahub.app.data.db.WalletPoints
import com.nammahub.app.data.prefs.AppSettings
import com.nammahub.app.ui.pick
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.ConfirmDialog
import com.nammahub.app.ui.EmptyState
import com.nammahub.app.ui.GradientTopBar
import com.nammahub.app.ui.HubCard
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.ads.findActivity
import com.nammahub.app.ui.Screen
import com.nammahub.app.ui.SectionTitle
import com.nammahub.app.ui.rememberToast
import com.nammahub.app.ui.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
private fun Avatar(user: LocalUser, size: Int = 72, onPick: (() -> Unit)? = null) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, user.avatarPath) {
        value = withContext(Dispatchers.IO) {
            user.avatarPath?.let { path ->
                runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
            }
        }
    }
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(BrandCyan.copy(alpha = 0.25f))
            .then(if (onPick != null) Modifier.clickable { onPick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(bitmap!!, contentDescription = user.displayName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text(user.displayName.take(1).uppercase(), fontSize = (size / 2).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ProfileRow(
    emoji: String,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    val language = LocalLanguage.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 20.sp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("→", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProfileScreen(
    user: LocalUser,
    settings: AppSettings,
    navigator: AppNavigator,
    onLogout: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onWipeEverything: () -> Unit,
    onProfileUpdated: () -> Unit
) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    val wallet by graph.rewards.observeWallet(user.id).collectAsState(initial = WalletPoints(user.id))
    val notes by graph.notes.observe(user.id).collectAsState(initial = emptyList<Note>())
    val tasks by graph.tasks.observe(user.id).collectAsState(initial = emptyList<Task>())
    var confirmReset by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) {
                    runCatching {
                        val dir = File(context.filesDir, "avatars").apply { mkdirs() }
                        val file = File(dir, "avatar-${user.id}.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(file).use { output -> input.copyTo(output) }
                        }
                        file.absolutePath
                    }.getOrNull()
                }
                if (path != null) {
                    graph.users.updateProfile(user.id, user.displayName, path)
                    onProfileUpdated()
                    toast(language.pick("Photo updated", "புகைப்படம் புதுப்பிக்கப்பட்டது"))
                } else {
                    toast(language.pick("Could not read that image", "அந்தப் படத்தைப் படிக்க முடியவில்லை"))
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth().background(BrandGradient)) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(user = user, size = 82, onPick = { picker.launch("image/*") })
                    Spacer(Modifier.height(10.dp))
                    Text(user.displayName, color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        if (user.isGuest) language.pick("Guest profile · local only", "விருந்தினர் சுயவிவரம் · உள்ளூர் மட்டும்")
                        else language.pick("Local profile · saved on this device", "உள்ளூர் சுயவிவரம் · இந்த சாதனத்தில்"),
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniStat("⭐", "${wallet.balance}", language.pick("Points", "புள்ளிகள்"))
                        MiniStat("📝", "${notes.size}", language.pick("Notes", "குறிப்புகள்"))
                        MiniStat("✅", "${tasks.count { !it.done }}", language.pick("Tasks", "பணிகள்"))
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(12.dp))
                HubCard {
                    Column {
                        ProfileRow("✏️", language.pick("Edit profile", "சுயவிவரத்தைத் திருத்து"), language.pick("Name and photo", "பெயர் மற்றும் புகைப்படம்")) { navigator.go(Screen.EditProfile) }
                        ProfileRow("⚙️", language.pick("Settings", "அமைப்புகள்"), language.pick("Language, theme, notifications", "மொழி, தீம், அறிவிப்புகள்")) { navigator.go(Screen.Settings) }
                        ProfileRow("🔔", language.pick("Notifications", "அறிவிப்புகள்"), language.pick("Local announcements", "உள்ளூர் அறிவிப்புகள்")) { navigator.go(Screen.Notifications) }
                        ProfileRow("⭐", language.pick("Favourites", "பிடித்தவை"), language.pick("Saved items", "சேமித்தவை")) { navigator.go(Screen.Favorites) }
                        ProfileRow("🕘", language.pick("History", "வரலாறு"), language.pick("Recently used", "சமீபத்தில் பயன்படுத்தியவை")) { navigator.go(Screen.History) }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HubCard {
                    Column {
                        ProfileRow("💬", language.pick("Feedback & support", "கருத்து & ஆதரவு"), language.pick("Saved locally", "இந்த சாதனத்தில்")) { navigator.go(Screen.Feedback) }
                        ProfileRow("🔐", language.pick("Privacy policy", "தனியுரிமைக் கொள்கை")) { navigator.go(Screen.Legal("privacy")) }
                        ProfileRow("📄", language.pick("Terms of use", "பயன்பாட்டு விதிகள்")) { navigator.go(Screen.Legal("terms")) }
                        ProfileRow("ℹ️", language.pick("About NAMMA HUB", "நம்ம ஹப் பற்றி"), "v${BuildConfig.VERSION_NAME}") { navigator.go(Screen.About) }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HubCard {
                    Column {
                        ProfileRow("🚪", language.pick("Log out", "வெளியேறு"), language.pick("Keeps your local data", "உள்ளூர் தரவு இருக்கும்")) { confirmLogout = true }
                        ProfileRow("🗑️", language.pick("Clear all local data", "உள்ளூர் தரவை அழி"), language.pick("Cannot be undone", "மீட்டெடுக்க முடியாது")) { confirmReset = true }
                    }
                }
                Spacer(Modifier.height(12.dp))
                InfoBanner(
                    language.pick(
                        "There is no online account. Leaving the app or uninstalling it removes access to this local profile.",
                        "ஆன்லைன் கணக்கு இல்லை. ஆப்பை விட்டு வெளியேறினாலோ நீக்கினாலோ இந்த உள்ளூர் சுயவிவரத்தை அணுக முடியாது."
                    ),
                    emoji = "🔒"
                )
            }
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = language.pick("Log out?", "வெளியேறவா?"),
            text = language.pick("You can log in again with your phone number and PIN. Local data stays on this device.", "உங்கள் மொபைல் எண் மற்றும் PIN மூலம் மீண்டும் உள்நுழையலாம். உள்ளூர் தரவு இந்த சாதனத்தில் இருக்கும்."),
            confirmLabel = language.pick("Log out", "வெளியேறு"),
            dismissLabel = language.pick("Cancel", "ரத்து"),
            onConfirm = { confirmLogout = false; onLogout() },
            onDismiss = { confirmLogout = false }
        )
    }
    if (confirmReset) {
        ConfirmDialog(
            title = language.pick("Delete everything?", "அனைத்தையும் அழிக்கவா?"),
            text = language.pick("This permanently deletes your local profile, notes, tasks, expenses, points and settings from this device. No cloud backup exists.", "இந்த சாதனத்திலிருந்து சுயவிவரம், குறிப்புகள், பணிகள், செலவுகள், புள்ளிகள், அமைப்புகள் நிரந்தரமாக அழிக்கப்படும். கிளவுட் காப்புப்பிரதி இல்லை."),
            confirmLabel = language.pick("Delete all", "அனைத்தையும் அழி"),
            dismissLabel = language.pick("Cancel", "ரத்து"),
            onConfirm = { confirmReset = false; onWipeEverything() },
            onDismiss = { confirmReset = false }
        )
    }
}

@Composable
private fun MiniStat(emoji: String, value: String, label: String) {
    val language = LocalLanguage.current
    Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.16f)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("$emoji $value", color = Color.White, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(4.dp))
            Text(label, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun EditProfileScreen(user: LocalUser, navigator: AppNavigator, onProfileUpdated: () -> Unit) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    var name by rememberSaveable { mutableStateOf(user.displayName) }
    var avatarPath by rememberSaveable { mutableStateOf(user.avatarPath) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) {
                    runCatching {
                        val dir = File(context.filesDir, "avatars").apply { mkdirs() }
                        val file = File(dir, "avatar-${user.id}.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(file).use { output -> input.copyTo(output) }
                        }
                        file.absolutePath
                    }.getOrNull()
                }
                if (path != null) {
                    avatarPath = path
                    toast(language.pick("Photo selected", "புகைப்படம் தேர்ந்தெடுக்கப்பட்டது"))
                } else {
                    toast(language.pick("Could not read that image", "அந்தப் படத்தைப் படிக்க முடியவில்லை"))
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(title = language.pick("Edit profile", "சுயவிவரத்தைத் திருத்து"), onBack = { navigator.back() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(user = user.copy(displayName = name, avatarPath = avatarPath), size = 96, onPick = { picker.launch("image/*") })
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { picker.launch("image/*") }) { Text(language.pick("Change photo", "புகைப்படத்தை மாற்று")) }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text(language.pick("Display name", "காட்சிப் பெயர்")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                language.pick("Your name and photo are stored only on this device.", "உங்கள் பெயரும் புகைப்படமும் இந்த சாதனத்தில் மட்டுமே சேமிக்கப்படும்."),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
            com.nammahub.app.ui.PrimaryButton(
                text = language.pick("Save changes", "மாற்றங்களைச் சேமி"),
                enabled = name.trim().length >= 2,
                onClick = {
                    scope.launch {
                        val ok = graph.users.updateProfile(user.id, name, avatarPath)
                        if (ok) {
                            onProfileUpdated()
                            toast(language.pick("Profile updated", "சுயவிவரம் புதுப்பிக்கப்பட்டது"))
                            navigator.back()
                        } else {
                            toast(language.pick("Name must be 2–40 characters", "பெயர் 2–40 எழுத்துகள் இருக்க வேண்டும்"))
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsScreen(
    user: LocalUser,
    settings: AppSettings,
    navigator: AppNavigator,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onWipeEverything: () -> Unit,
    onShowPrivacyOptions: (android.app.Activity) -> Unit
) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    var confirmReset by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(title = language.pick("Settings", "அமைப்புகள்"), onBack = { navigator.back() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            SectionTitle(language.pick("Language", "மொழி"))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(language.pick("English", "ஆங்கிலம்"), settings.language == "en") { onLanguageChange("en") }
                ChoiceChip(language.pick("தமிழ்", "தமிழ்"), settings.language == "ta") { onLanguageChange("ta") }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle(language.pick("Appearance", "தோற்றம்"))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(language.pick("System", "சாதனம்"), settings.themeMode == "system") { onThemeChange("system") }
                ChoiceChip(language.pick("Light", "ஒளி"), settings.themeMode == "light") { onThemeChange("light") }
                ChoiceChip(language.pick("Dark", "இருள்"), settings.themeMode == "dark") { onThemeChange("dark") }
            }
            Spacer(Modifier.height(16.dp))
            HubCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(language.pick("Notifications", "அறிவிப்புகள்"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            language.pick("Daily reminders and app notices", "தினசரி நினைவூட்டல் மற்றும் அறிவிப்புகள்"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch { graph.settings.setNotifications(enabled) }
                            toast(if (enabled) language.pick("Notifications on", "அறிவிப்புகள் இயக்கப்பட்டது") else language.pick("Notifications off", "அறிவிப்புகள் நிறுத்தப்பட்டது"))
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            HubCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(language.pick("Ad consent", "விளம்பர ஒப்புதல்"), style = MaterialTheme.typography.titleSmall)
                            Text(
                                language.pick("Debug test ads require opt-in. Release ads stay off until UMP, India disclosures, privacy URL and AdMob setup are confirmed.", "Debug சோதனை விளம்பரங்களுக்கு அனுமதி தேவை. UMP, இந்திய வெளிப்பாடுகள், தனியுரிமை URL மற்றும் AdMob அமைப்பு உறுதிப்படும் வரை Release விளம்பரங்கள் நிறுத்தப்பட்டுள்ளன."),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            when (settings.adsConsent) {
                                "allowed" -> language.pick("Allowed", "அனுமதி")
                                "declined" -> language.pick("Declined", "மறுக்கப்பட்டது")
                                else -> language.pick("Not set", "அமைக்கப்படவில்லை")
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChoiceChip(language.pick("Allow test ads", "சோதனை விளம்பரம் அனுமதி"), settings.adsConsent == "allowed") {
                            scope.launch { graph.settings.setAdsConsent("allowed") }
                        }
                        ChoiceChip(language.pick("No ads", "விளம்பரம் வேண்டாம்"), settings.adsConsent == "declined") {
                            scope.launch { graph.settings.setAdsConsent("declined") }
                        }
                    }
                }
            }
            if (ConsentManager.privacyOptionsRequired) {
                Spacer(Modifier.height(10.dp))
                HubCard {
                    TextButton(onClick = {
                        context.findActivity()?.let(onShowPrivacyOptions)
                    }) {
                        Text(language.pick("Privacy options", "தனியுரிமை விருப்பங்கள்"))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle(language.pick("Data", "தரவு"))
            Spacer(Modifier.height(8.dp))
            HubCard {
                Column {
                    ProfileRow("📤", language.pick("Export JSON backup", "JSON காப்புப்பிரதி ஏற்றுமதி"), language.pick("Share a local backup file", "உள்ளூர் காப்புப்பிரதியைப் பகிர்")) {
                        if (!exporting) {
                            exporting = true
                            scope.launch {
                                runCatching {
                                    val file = graph.export.writeBackup(user.id)
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(send, "NAMMA HUB backup"))
                                }.onFailure {
                                    toast(language.pick("Could not create backup", "காப்புப்பிரதி உருவாக்க முடியவில்லை"))
                                }
                                exporting = false
                            }
                        }
                    }
                    ProfileRow("🗑️", language.pick("Clear all local data", "உள்ளூர் தரவை அழி"), language.pick("Delete profile and all records", "சுயவிவரம் மற்றும் அனைத்து பதிவுகள்")) { confirmReset = true }
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle(language.pick("App", "ஆப்"))
            Spacer(Modifier.height(8.dp))
            HubCard {
                Column {
                    ProfileRow("ℹ️", language.pick("About NAMMA HUB", "நம்ம ஹப் பற்றி"), "v${BuildConfig.VERSION_NAME}") { navigator.go(Screen.About) }
                    ProfileRow("🔐", language.pick("Privacy policy", "தனியுரிமைக் கொள்கை")) { navigator.go(Screen.Legal("privacy")) }
                    ProfileRow("📄", language.pick("Terms of use", "பயன்பாட்டு விதிகள்")) { navigator.go(Screen.Legal("terms")) }
                }
            }
            Spacer(Modifier.height(12.dp))
            InfoBanner(
                language.pick("Settings are saved with Android DataStore on this device. No account or cloud sync is used.", "அமைப்புகள் இந்த சாதனத்தின் Android DataStore-ல் சேமிக்கப்படும். கணக்கு அல்லது கிளவுட் ஒத்திசைவு இல்லை."),
                emoji = "⚙️"
            )
        }
    }

    if (confirmReset) {
        ConfirmDialog(
            title = language.pick("Delete everything?", "அனைத்தையும் அழிக்கவா?"),
            text = language.pick("This permanently deletes your local profile, notes, tasks, expenses, points and settings. This cannot be undone.", "உள்ளூர் சுயவிவரம், குறிப்புகள், பணிகள், செலவுகள், புள்ளிகள், அமைப்புகள் நிரந்தரமாக அழிக்கப்படும். மீட்டெடுக்க முடியாது."),
            confirmLabel = language.pick("Delete all", "அனைத்தையும் அழி"),
            dismissLabel = language.pick("Cancel", "ரத்து"),
            onConfirm = { confirmReset = false; onWipeEverything() },
            onDismiss = { confirmReset = false }
        )
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val language = LocalLanguage.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun NotificationsScreen(navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val items by graph.notifications.observe().collectAsState(initial = emptyList<AppNotification>())

    LaunchedEffect(Unit) { graph.notifications.markAllRead() }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Notifications", "அறிவிப்புகள்"),
            subtitle = language.pick("${items.size} local messages", "${items.size} உள்ளூர் செய்திகள்"),
            onBack = { navigator.back() },
            actions = {
                if (items.isNotEmpty()) {
                    TextButton(onClick = { scope.launch { graph.notifications.clear() } }) {
                        Text(language.pick("Clear", "அழி"), color = Color.White)
                    }
                }
            }
        )
        if (items.isEmpty()) {
            EmptyState("🔔", "No notifications", "அறிவிப்புகள் இல்லை")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.id }) { notice ->
                    HubCard {
                        Column {
                            Text(language.pick(notice.titleEn, notice.titleTa), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(language.pick(notice.bodyEn, notice.bodyTa), style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(4.dp))
                            Text(DateCalc.displayDateTime(notice.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(navigator: AppNavigator) {
    val language = LocalLanguage.current
    Column(Modifier.fillMaxSize()) {
        GradientTopBar(title = language.pick("About", "பற்றி"), onBack = { navigator.back() })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(110.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("N", fontSize = 56.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("NAMMA HUB", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Text(
                language.pick("Everything You Need in One App.", "உங்களுக்குத் தேவையான அனைத்தும் ஒரே ஆப்பில்."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            HubCard {
                Column {
                    Text(language.pick("What works offline", "இணையமின்றி வேலை செய்பவை"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    listOf(
                        language.pick("30 utility tools, including calculators, converters, QR, PDF, image compressor, notes, tasks, stopwatch and timer.", "கணக்கீடு, மாற்றி, QR, PDF, படம் சுருக்கு, குறிப்பு, பணி, ஸ்டாப்வாட்ச், டைமர் உட்பட 30 கருவிகள்."),
                        language.pick("Learning content, 64 quiz questions and educational facts.", "கற்றல் உள்ளடக்கம், 64 வினாக்கள், கல்வி தகவல்கள்."),
                        language.pick("Local services sample directory, favourites and history.", "உள்ளூர் சேவை மாதிரி அடைவு, பிடித்தவை, வரலாறு."),
                        language.pick("Expense tracker, shopping list, planner and reminders.", "செலவு, கடைப்பட்டியல், தினசரி திட்டம், நினைவூட்டல்.")
                    ).forEach {
                        Row(Modifier.padding(vertical = 2.dp)) {
                            Text("•", color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            HubCard {
                Column {
                    Text(language.pick("Future functionality", "எதிர்கால அம்சங்கள்"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        language.pick("Online video feeds, cloud sync, public community chat and production reward verification are not enabled in this version. They are labelled clearly wherever mentioned.", "ஆன்லைன் வீடியோ, கிளவுட் ஒத்திசைவு, பொது சமூக அரட்டை, உற்பத்தி வெகுமதி சரிபார்ப்பு இந்த பதிப்பில் இல்லை. குறிப்பிடப்படும் இடங்களில் தெளிவாகக் குறிக்கப்பட்டுள்ளன."),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            InfoBanner(
                language.pick("Built with Kotlin, Jetpack Compose, Room and DataStore. Original artwork and content. Ad units are Google test ids only.", "Kotlin, Jetpack Compose, Room, DataStore மூலம் உருவாக்கப்பட்டது. அசல் ஓவியம் மற்றும் உள்ளடக்கம். விளம்பரங்கள் Google சோதனை ID மட்டும்."),
                emoji = "🛠️"
            )
        }
    }
}

@Composable
fun LegalScreen(navigator: AppNavigator, kind: String) {
    val language = LocalLanguage.current
    val isPrivacy = kind == "privacy"
    data class LegalSection(
        val titleEn: String,
        val titleTa: String,
        val bodyEn: String,
        val bodyTa: String
    )

    val sections = when {
        isPrivacy -> listOf(
            LegalSection(
                "Data we store",
                "நாங்கள் சேமிக்கும் தரவு",
                "Your display name, phone number (encrypted with the Android Keystore), salted PIN hash, notes, tasks, expenses, shopping list, favourites, points and settings are stored only in the app's private storage on this device.",
                "உங்கள் பெயர், தொலைபேசி எண் (Android Keystore மூலம் மறையாக்கம்), உப்பிட்ட PIN ஹாஷ், குறிப்புகள், பணிகள், செலவுகள், கடைப்பட்டியல், பிடித்தவை, புள்ளிகள், அமைப்புகள் இந்த சாதனத்தின் ஆப் தனிப்பட்ட சேமிப்பகத்தில் மட்டும்."
            ),
            LegalSection(
                "What we do not collect",
                "நாங்கள் சேகரிக்காதவை",
                "There is no account server, cloud sync, analytics SDK, Google Sign-In or OTP service. We do not sell data.",
                "கணக்கு சர்வர், கிளவுட் ஒத்திசைவு, பகுப்பாய்வு SDK, Google உள்நுழைவு அல்லது OTP சேவை இல்லை. தரவை விற்க மாட்டோம்."
            ),
            LegalSection(
                "Ads",
                "விளம்பரங்கள்",
                "Development uses Google's official test ads. Release ad requests are disabled until the owner configures Google UMP consent, privacy disclosures and a published privacy policy.",
                "மேம்பாட்டு பதிப்பு Google சோதனை விளம்பரங்களைப் பயன்படுத்துகிறது. Google UMP ஒப்புதல், தனியுரிமை வெளிப்பாடுகள் மற்றும் வெளியிடப்பட்ட தனியுரிமைக் கொள்கையை உரிமையாளர் அமைக்கும் வரை வெளியீட்டு விளம்பரக் கோரிக்கைகள் நிறுத்தப்பட்டுள்ளன."
            ),
            LegalSection(
                "Your control",
                "உங்கள் கட்டுப்பாடு",
                "You can export a JSON backup, clear all local data in Settings, or uninstall the app to remove its private storage. Deleting data cannot be undone.",
                "JSON காப்புப்பிரதி ஏற்றுமதி செய்யலாம், அமைப்புகளில் அனைத்து உள்ளூர் தரவையும் அழிக்கலாம், அல்லது ஆப்பை நீக்கி தனிப்பட்ட சேமிப்பகத்தை அழிக்கலாம். அழித்த தரவை மீட்டெடுக்க முடியாது."
            )
        )
        else -> listOf(
            LegalSection(
                "Local-only service",
                "உள்ளூர் மட்டும் சேவை",
                "NAMMA HUB is provided as-is for personal, lawful use. Features may change or be removed in later versions.",
                "நம்ம ஹப் தனிப்பட்ட, சட்டபூர்வ பயன்பாட்டிற்கு 'உள்ளபடி' வழங்கப்படுகிறது. அம்சங்கள் பின்னர் மாறலாம் அல்லது நீக்கப்படலாம்."
            ),
            LegalSection(
                "Reward points",
                "வெகுமதி புள்ளிகள்",
                "Points are non-cash in-app rewards. They have no money value, cannot be withdrawn, transferred or exchanged, and are stored locally without server verification. Daily limits and duplicate-prevention rules apply.",
                "புள்ளிகள் பணமல்லாத ஆப் வெகுமதிகள். பண மதிப்பு இல்லை; எடுக்க, மாற்ற, பரிமாற முடியாது; சர்வர் சரிபார்ப்பு இல்லாமல் உள்ளூரில் சேமிக்கப்படும். தினசரி வரம்புகள், நகல் தடுப்பு விதிகள் பொருந்தும்."
            ),
            LegalSection(
                "Advertising",
                "விளம்பரம்",
                "Test ads do not generate revenue. Any future production ads must follow Google Play and AdMob policies. No reward is guaranteed for viewing an ad.",
                "சோதனை விளம்பரங்கள் வருவாய் தராது. எதிர்கால உற்பத்தி விளம்பரங்கள் Google Play மற்றும் AdMob கொள்கைகளைப் பின்பற்ற வேண்டும். விளம்பரம் பார்த்தால் வெகுமதி உறுதி இல்லை."
            ),
            LegalSection(
                "Content",
                "உள்ளடக்கம்",
                "Learning content, facts, quotes and artwork are original or bundled with permission. Local business entries are samples, not live listings. Emergency numbers are public helplines; verify before use.",
                "கற்றல் உள்ளடக்கம், தகவல்கள், மேற்கோள்கள், ஓவியங்கள் அசல் அல்லது அனுமதியுடன். உள்ளூர் வணிகப் பதிவுகள் மாதிரிகள்; நேரடி பட்டியல் அல்ல. அவசர எண்கள் பொது உதவி எண்கள்; பயன்படுத்தும் முன் சரிபார்க்கவும்."
            ),
            LegalSection(
                "No warranty",
                "உத்தரவாதம் இல்லை",
                "Calculations and directory data are provided for convenience. Always verify important financial, legal or emergency information independently.",
                "கணக்கீடுகள் மற்றும் அடைவு தரவு வசதிக்காக மட்டும். முக்கியமான நிதி, சட்ட, அவசர தகவல்களைச் சுயமாகச் சரிபார்க்கவும்."
            )
        )
    }
    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = if (isPrivacy) language.pick("Privacy policy", "தனியுரிமைக் கொள்கை") else language.pick("Terms of use", "பயன்பாட்டு விதிகள்"),
            onBack = { navigator.back() }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                InfoBanner(
                    language.pick("Last updated: 5 December 2026 · Local offline build", "கடைசி புதுப்பிப்பு: 5 டிசம்பர் 2026 · உள்ளூர் ஆஃப்லைன் பதிப்பு"),
                    emoji = "📅"
                )
            }
            items(sections) { section ->
                HubCard {
                    Column {
                        Text(if (language.code == "ta") section.titleTa else section.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(if (language.code == "ta") section.bodyTa else section.bodyEn, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun FeedbackScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    val entries by graph.feedback.observe(user.id).collectAsState(initial = emptyList<FeedbackEntry>())
    var kind by rememberSaveable { mutableStateOf("suggestion") }
    var message by rememberSaveable { mutableStateOf("") }
    var contact by rememberSaveable { mutableStateOf("") }
    val kinds = listOf(
        "suggestion" to language.pick("Suggestion", "ஆலோசனை"),
        "problem" to language.pick("Report a problem", "சிக்கலைத் தெரிவி"),
        "support" to language.pick("Contact support", "ஆதரவைத் தொடர்புகொள்")
    )

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(title = language.pick("Feedback & support", "கருத்து & ஆதரவு"), onBack = { navigator.back() })
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                InfoBanner(
                    language.pick("This form saves your message on this device only. There is no online support server or email delivery in this version.", "இந்தப் படிவம் உங்கள் செய்தியை இந்த சாதனத்தில் மட்டும் சேமிக்கும். இந்த பதிப்பில் ஆன்லைன் ஆதரவு சேவையோ மின்னஞ்சல் அனுப்புதலோ இல்லை."),
                    emoji = "💬"
                )
            }
            item {
                HubCard {
                    Column {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            kinds.forEach { (id, label) ->
                                ChoiceChip(label, kind == id) { kind = id }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it.take(600) },
                            label = { Text(language.pick("Your message", "உங்கள் செய்தி")) },
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = contact,
                            onValueChange = { contact = it.take(60) },
                            label = { Text(language.pick("Contact (optional)", "தொடர்பு (விருப்பம்)")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        com.nammahub.app.ui.PrimaryButton(
                            text = language.pick("Save feedback", "கருத்தைச் சேமி"),
                            enabled = message.trim().length >= 3,
                            onClick = {
                                scope.launch {
                                    graph.feedback.submit(
                                        FeedbackEntry(
                                            userId = user.id,
                                            kind = kind,
                                            message = message.trim(),
                                            contact = contact.trim()
                                        )
                                    )
                                    message = ""
                                    contact = ""
                                    toast(language.pick("Saved on this device", "இந்த சாதனத்தில் சேமிக்கப்பட்டது"))
                                }
                            }
                        )
                    }
                }
            }
            if (entries.isNotEmpty()) {
                item { SectionTitle(language.pick("Your saved feedback", "சேமித்த கருத்துகள்")) }
                items(entries, key = { it.id }) { entry ->
                    HubCard {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(entry.kind.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                Text(DateCalc.displayDate(entry.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                TextButton(onClick = { scope.launch { graph.feedback.delete(entry.id) } }) { Text("✕", color = MaterialTheme.colorScheme.error) }
                            }
                            Text(entry.message, style = MaterialTheme.typography.bodySmall)
                            if (entry.contact.isNotBlank()) {
                                Text(entry.contact, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
