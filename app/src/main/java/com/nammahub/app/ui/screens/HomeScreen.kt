package com.nammahub.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammahub.app.NammaHubApp
import com.nammahub.app.core.BrandCyan
import com.nammahub.app.core.BrandGradient
import com.nammahub.app.core.BrandPurple
import com.nammahub.app.core.CommonStrings
import com.nammahub.app.core.DateCalc
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.core.Language
import com.nammahub.app.core.formatMoney
import com.nammahub.app.data.ContentLibrary
import com.nammahub.app.data.db.ActivityLog
import com.nammahub.app.data.db.DailyCheckIn
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.data.db.WalletPoints
import com.nammahub.app.ui.pick
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.FeatureTile
import com.nammahub.app.ui.HubCard
import com.nammahub.app.ui.HubLogo
import com.nammahub.app.ui.PointsPill
import com.nammahub.app.ui.Screen
import com.nammahub.app.ui.SectionTitle
import com.nammahub.app.ui.ToolCatalog
import com.nammahub.app.ui.ToolDef
import com.nammahub.app.ui.rememberToast
import com.nammahub.app.ui.tr
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun HomeScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    val wallet by graph.rewards.observeWallet(user.id).collectAsState(initial = WalletPoints(user.id))
    val checkIns by graph.rewards.observeCheckIns(user.id).collectAsState(initial = emptyList<DailyCheckIn>())
    val unread by graph.notifications.observeUnread().collectAsState(initial = 0)
    val activity by graph.activity.observe(user.id).collectAsState(initial = emptyList<ActivityLog>())
    var query by rememberSaveable { mutableStateOf("") }
    var checkInBusy by remember { mutableStateOf(false) }
    var quoteIndex by rememberSaveable { mutableIntStateOf(0) }

    val today = DateCalc.dayKey()
    val latestCheckIn = checkIns.firstOrNull()
    val checkedInToday = latestCheckIn?.dayKey == today
    val streak = latestCheckIn?.streak ?: 0
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> language.pick("Good morning", "காலை வணக்கம்")
        in 12..16 -> language.pick("Good afternoon", "மதிய வணக்கம்")
        in 17..20 -> language.pick("Good evening", "மாலை வணக்கம்")
        else -> language.pick("Welcome", "வணக்கம்")
    }
    val quote = ContentLibrary.quotes[quoteIndex % ContentLibrary.quotes.size]
    val searchResults = remember(query) { ToolCatalog.search(query) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandGradient)
                    .statusBarsPadding()
            ) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HubLogo(modifier = Modifier.size(42.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                CommonStrings.APP_NAME,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                language.pick("Everything you need", "உங்களுக்குத் தேவையான அனைத்தும்"),
                                color = Color.White.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable { navigator.go(Screen.Notifications) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔔", fontSize = 18.sp)
                            if (unread > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFEF4444),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                ) {
                                    Text(
                                        if (unread > 9) "9+" else "$unread",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable { navigator.tab(Screen.Profile) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                user.displayName.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "$greeting, ${user.displayName} 👋",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        if (user.isGuest) language.pick("Guest mode · saved on this device", "விருந்தினர் பயன்முறை · இந்த சாதனத்தில்")
                        else language.pick("Your local profile · saved on this device", "உங்கள் உள்ளூர் சுயவிவரம் · இந்த சாதனத்தில்"),
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PointsPill(wallet.balance)
                        Spacer(Modifier.width(8.dp))
                        Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.18f)) {
                            Text(
                                "🔥 ${language.pick("Streak", "தொடர்")} $streak",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { navigator.tab(Screen.Rewards) }) {
                            Text(language.pick("Wallet →", "பணப்பெட்டி →"), color = BrandCyan)
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            language.pick("Search tools, e.g. EMI, QR, age…", "கருவிகளைத் தேடு, எ.கா. EMI, QR, வயது…"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Text("🔎") },
                    trailingIcon = if (query.isNotEmpty()) {
                        { Text("✕", modifier = Modifier.clickable { query = "" }.padding(12.dp)) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
                if (query.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    HubCard {
                        Column {
                            if (searchResults.isEmpty()) {
                                Text(
                                    language.pick("No tool matches that search.", "அந்தத் தேடலுக்கு கருவி இல்லை."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            searchResults.take(6).forEach { tool ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            query = ""
                                            navigator.go(Screen.Tool(tool.id))
                                        }
                                        .padding(vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(tool.emoji, fontSize = 20.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(language.pick(tool.titleEn, tool.titleTa), style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.weight(1f))
                                    Text("→", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                HubCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎁", fontSize = 26.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (checkedInToday) language.pick("Checked in today", "இன்று வருகை பதிவு செய்யப்பட்டது")
                                    else language.pick("Daily check-in", "தினசரி வருகை"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    language.pick(
                                        "Streak $streak · earn 10 + 5 per streak day (max 45)",
                                        "தொடர் $streak · நாள் ஒன்றுக்கு 10 + 5 புள்ளிகள் (அதிகபட்சம் 45)"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (checkedInToday) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !checkedInToday && !checkInBusy) {
                                    if (!checkedInToday && !checkInBusy) {
                                        checkInBusy = true
                                        val doneMessage = language.pick(
                                            "Already checked in today",
                                            "இன்று ஏற்கனவே வருகை பதிவு"
                                        )
                                        scope.launch {
                                            val result = graph.rewards.checkIn(user.id)
                                            checkInBusy = false
                                            toast(
                                                if (result.awarded)
                                                    language.pick("+${result.points} points · streak ${result.streak}", "+${result.points} புள்ளிகள் · தொடர் ${result.streak}")
                                                else doneMessage
                                            )
                                        }
                                    }
                                }
                        ) {
                            Text(
                                if (checkedInToday) language.pick("✓ Come back tomorrow", "✓ நாளை மீண்டும் வாருங்கள்")
                                else language.pick("Claim today's check-in", "இன்றைய வருகையைப் பெறு"),
                                modifier = Modifier.padding(vertical = 11.dp),
                                color = if (checkedInToday) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.titleSmall,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(18.dp))
                SectionTitle(language.pick("Quick actions", "விரைவு செயல்கள்"))
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val quick = listOf(
                        Triple("📝", "Notes", "குறிப்புகள்") to Screen.Notes,
                        Triple("✅", "Tasks", "பணிகள்") to Screen.Tasks,
                        Triple("🧮", "Calculator", "கணக்கீடு") to Screen.Tool("calculator"),
                        Triple("🎯", "Quiz", "வினாடி வினா") to Screen.Quiz(null),
                        Triple("💰", "Expenses", "செலவுகள்") to Screen.Expenses,
                        Triple("🛒", "Shopping", "கடை பட்டியல்") to Screen.Shopping,
                        Triple("📅", "Planner", "திட்டம்") to Screen.Planner,
                        Triple("🏪", "Services", "சேவைகள்") to Screen.Services
                    )
                    items(quick) { pair ->
                        val (label, destination) = pair
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .width(92.dp)
                                .clickable { navigator.go(destination) }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(label.first, fontSize = 24.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    language.pick(label.second, label.third),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(language.pick("Quote of the day", "இன்றைய மேற்கோள்"), modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        quoteIndex = (quoteIndex + ContentLibrary.quotes.size - 1) % ContentLibrary.quotes.size
                    }) { Text("‹") }
                    TextButton(onClick = { quoteIndex = (quoteIndex + 1) % ContentLibrary.quotes.size }) { Text("›") }
                }
                HubCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)) {
                    Column {
                        Text(
                            "“${LocalLanguage.current.let { if (it.code == "ta") quote.ta else quote.en }}”",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "— ${LocalLanguage.current.let { if (it.code == "ta") quote.authorTa else quote.authorEn }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = { navigator.go(Screen.Entertainment) },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) { Text(language.pick("More quotes & gallery →", "மேலும் மேற்கோள்கள் & படங்கள் →")) }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(language.pick("Popular tools", "பிரபல கருவிகள்"), modifier = Modifier.weight(1f))
                    TextButton(onClick = { navigator.tab(Screen.Tools) }) { Text(language.pick("All 30 →", "அனைத்தும் 30 →")) }
                }
                Spacer(Modifier.height(6.dp))
                val popular = ToolCatalog.all.take(8)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    popular.chunked(2).forEach { rowTools ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowTools.forEach { tool ->
                                FeatureTile(
                                    emoji = tool.emoji,
                                    titleEn = tool.titleEn,
                                    titleTa = tool.titleTa,
                                    subtitleEn = tool.descEn,
                                    subtitleTa = tool.descTa,
                                    modifier = Modifier.weight(1f),
                                    onClick = { navigator.go(Screen.Tool(tool.id)) }
                                )
                            }
                            if (rowTools.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(18.dp))
                SectionTitle(language.pick("Explore NAMMA HUB", "நம்ம ஹப்பை ஆராயுங்கள்"))
                Spacer(Modifier.height(8.dp))
                val modules = listOf(
                    Triple("📚", "Learning & Quiz", "கற்றல் & வினாடி வினா") to Screen.Learn,
                    Triple("🎬", "Entertainment", "பொழுதுபோக்கு") to Screen.Entertainment,
                    Triple("🏪", "Local Services", "உள்ளூர் சேவைகள்") to Screen.Services,
                    Triple("👥", "Community", "சமூகம்") to Screen.Community,
                    Triple("📋", "Productivity", "உற்பத்தித்திறன்") to Screen.Productivity,
                    Triple("🎁", "Rewards Hub", "வெகுமதி மையம்") to Screen.Rewards
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    modules.chunked(2).forEach { rowModules ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowModules.forEach { pair ->
                                val (label, destination) = pair
                                FeatureTile(
                                    emoji = label.first,
                                    titleEn = label.second,
                                    titleTa = label.third,
                                    modifier = Modifier.weight(1f),
                                    onClick = { navigator.go(destination) }
                                )
                            }
                            if (rowModules.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(18.dp))
                SectionTitle(language.pick("Announcements", "அறிவிப்புகள்"))
                Spacer(Modifier.height(8.dp))
                ContentLibrary.announcements.take(2).forEach { (_, title, body) ->
                    HubCard(modifier = Modifier.padding(bottom = 10.dp)) {
                        Column {
                            Text(
                                language.pick(title.first, title.second),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                language.pick(body.first, body.second),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (activity.isNotEmpty()) {
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    Spacer(Modifier.height(8.dp))
                    SectionTitle(language.pick("Recently used", "சமீபத்தில் பயன்படுத்தியவை"))
                    Spacer(Modifier.height(8.dp))
                    HubCard {
                        Column {
                            activity.take(4).forEach { entry ->
                                Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("🕘", fontSize = 14.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        language.pick(entry.titleEn, entry.titleTa),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        DateCalc.displayDate(entry.at),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TextButton(onClick = { navigator.go(Screen.History) }) {
                                Text(language.pick("View all history", "அனைத்து வரலாற்றையும் பார்க்க"))
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(10.dp))
                Text(
                    language.pick(
                        "Points are non-cash in-app rewards stored on this device. They cannot be withdrawn.",
                        "புள்ளிகள் பணமல்ல; இந்த சாதனத்தில் சேமிக்கப்படும் ஆப் வெகுமதிகள். பணமாக எடுக்க முடியாது."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
