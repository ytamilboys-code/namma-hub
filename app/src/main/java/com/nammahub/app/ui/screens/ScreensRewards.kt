package com.nammahub.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammahub.app.NammaHubApp
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.core.Language
import com.nammahub.app.core.BrandCyan
import com.nammahub.app.core.BrandGradient
import com.nammahub.app.core.DateCalc
import com.nammahub.app.core.PointsRules
import com.nammahub.app.data.db.DailyCheckIn
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.data.db.RewardTransaction
import com.nammahub.app.data.db.WalletPoints
import com.nammahub.app.ui.pick
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.HubCard
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.Screen
import com.nammahub.app.ui.SectionTitle
import com.nammahub.app.ui.ads.RewardedAdHolder
import com.nammahub.app.ui.ads.RewardedAdTestNotice
import com.nammahub.app.ui.ads.findActivity
import com.nammahub.app.ui.rememberToast
import com.nammahub.app.ui.tr
import kotlinx.coroutines.launch

@Composable
fun RewardsScreen(user: LocalUser, navigator: AppNavigator, adsConsent: String) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    val wallet by graph.rewards.observeWallet(user.id).collectAsState(initial = WalletPoints(user.id))
    val transactions by graph.rewards.observeTransactions(user.id).collectAsState(initial = emptyList<RewardTransaction>())
    val checkIns by graph.rewards.observeCheckIns(user.id).collectAsState(initial = emptyList<DailyCheckIn>())
    val holder = remember { RewardedAdHolder() }
    var busy by remember { mutableStateOf(false) }
    var adAvailable by remember { mutableStateOf(false) }

    val today = DateCalc.dayKey()
    val checkedInToday = checkIns.firstOrNull()?.dayKey == today
    val streak = checkIns.firstOrNull()?.streak ?: 0

    LaunchedEffect(adsConsent) { holder.load(context, adsConsent == "allowed") }
    LaunchedEffect(wallet.balance, transactions.size) {
        adAvailable = graph.rewards.canWatchRewardedAd(user.id)
    }

    val alreadyText = language.pick("Already checked in today", "இன்று ஏற்கனவே வருகை பதிவு")
    val adWonText = language.pick("+${PointsRules.AD_REWARD_POINTS} points added", "+${PointsRules.AD_REWARD_POINTS} புள்ளிகள் சேர்க்கப்பட்டது")
    val adLimitText = language.pick("Rewarded ad limit reached. Try again later.", "வெகுமதி விளம்பர வரம்பு முடிந்தது. பின்னர் முயற்சிக்கவும்.")
    val adFailText = language.pick("Test ad is not ready. Check your connection and retry.", "சோதனை விளம்பரம் தயாராக இல்லை. இணைப்பைச் சரிபார்த்து மீண்டும் முயலவும்.")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth().background(BrandGradient)) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
                    Text(language.pick("Rewards & Wallet", "வெகுமதிகள் & பணப்பெட்டி"), color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        language.pick("Non-cash points saved on this device", "பணமல்லாத புள்ளிகள் இந்த சாதனத்தில்"),
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("⭐ ${wallet.balance}", color = Color.White, style = MaterialTheme.typography.displaySmall)
                            Text(language.pick("Available points", "இருப்பு புள்ளிகள்"), color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("🔥 $streak", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                            Text(language.pick("Day streak", "நாள் தொடர்"), color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        title = language.pick("Earned", "சம்பாதித்தது"),
                        value = "${wallet.lifetimeEarned}",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = language.pick("Spent", "செலவு"),
                        value = "${wallet.lifetimeSpent}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
                HubCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎁", fontSize = 28.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (checkedInToday) language.pick("Checked in today", "இன்று வருகை பதிவு") else language.pick("Daily check-in", "தினசரி வருகை"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    language.pick("Earn 10 points plus 5 per streak day (max 45).", "தினம் 10 புள்ளிகள் + தொடர் நாளுக்கு 5 (அதிகபட்சம் 45)."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (checkedInToday) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth().clickable(enabled = !checkedInToday && !busy) {
                                if (!checkedInToday && !busy) {
                                    busy = true
                                    scope.launch {
                                        val outcome = graph.rewards.checkIn(user.id)
                                        busy = false
                                        toast(
                                            if (outcome.awarded)
                                                language.pick("+${outcome.points} points · streak ${outcome.streak}", "+${outcome.points} புள்ளிகள் · தொடர் ${outcome.streak}")
                                            else alreadyText
                                        )
                                    }
                                }
                            }
                        ) {
                            Text(
                                if (checkedInToday) language.pick("✓ Come back tomorrow", "✓ நாளை மீண்டும் வாருங்கள்") else language.pick("Claim today's points", "இன்றைய புள்ளிகளைப் பெறு"),
                                modifier = Modifier.padding(vertical = 11.dp),
                                color = if (checkedInToday) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                HubCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎬", fontSize = 28.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(language.pick("Rewarded test ad", "வெகுமதி சோதனை விளம்பரம்"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    language.pick("Earn ${PointsRules.AD_REWARD_POINTS} points once every ${PointsRules.AD_MIN_INTERVAL_MS / 60000} minutes, max ${PointsRules.AD_DAILY_LIMIT} per day.", "${PointsRules.AD_MIN_INTERVAL_MS / 60000} நிமிடத்திற்கு ஒரு முறை ${PointsRules.AD_REWARD_POINTS} புள்ளிகள், நாளுக்கு ${PointsRules.AD_DAILY_LIMIT} வரை."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.fillMaxWidth().clickable(enabled = adAvailable) {
                                val activity = context.findActivity()
                                if (activity == null) {
                                    toast(adFailText)
                                } else {
                                    holder.show(
                                        activity = activity,
                                        consentAllowed = adsConsent == "allowed",
                                        onReward = {
                                            scope.launch {
                                                val earned = graph.rewards.adReward(user.id)
                                                toast(if (earned > 0) adWonText else adLimitText)
                                            }
                                        },
                                        onDismiss = { holder.load(context, adsConsent == "allowed") },
                                        onFailure = { toast(adFailText) }
                                    )
                                }
                            }
                        ) {
                            Text(
                                if (adAvailable) language.pick("Watch test ad", "சோதனை விளம்பரம் பார்") else language.pick("Not available right now", "இப்போது கிடைக்கவில்லை"),
                                modifier = Modifier.padding(vertical = 11.dp),
                                color = MaterialTheme.colorScheme.onSecondary,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        RewardedAdTestNotice()
                    }
                }
                Spacer(Modifier.height(16.dp))
                SectionTitle(language.pick("Points activity", "புள்ளிகள் செயல்பாடு"))
                Spacer(Modifier.height(8.dp))
                if (transactions.isEmpty()) {
                    HubCard {
                        Text(
                            language.pick("No points activity yet. Check in or finish a quiz to start.", "இன்னும் புள்ளிகள் இல்லை. வருகை பதிவு செய்யுங்கள் அல்லது வினாடி வினா முடியுங்கள்."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    HubCard {
                        Column {
                            transactions.take(20).forEach { tx ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (tx.points >= 0) "➕" else "➖", fontSize = 14.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(language.pick(tx.titleEn, tx.titleTa), style = MaterialTheme.typography.bodySmall)
                                        Text(DateCalc.displayDate(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        if (tx.points >= 0) "+${tx.points}" else "${tx.points}",
                                        color = if (tx.points >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                HubCard(onClick = { navigator.go(Screen.Quiz(null)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🎯", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(language.pick("Earn more with a daily quiz", "தினசரி வினாடி வினாவில் மேலும் சம்பாதிக்கவும்"), modifier = Modifier.weight(1f))
                        Text("→", color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(14.dp))
                InfoBanner(
                    language.pick(
                        "Rules: points are in-app rewards only, not money. They cannot be withdrawn or transferred. Daily limits and duplicate checks apply. Local points are not server-verified.",
                        "விதிகள்: புள்ளிகள் ஆப் வெகுமதிகள் மட்டுமே, பணமல்ல. எடுக்கவோ மாற்றவோ முடியாது. தினசரி வரம்புகள் மற்றும் நகல் தடுப்பு உண்டு. உள்ளூர் புள்ளிகள் சர்வர் சரிபார்ப்பு அல்ல."
                    ),
                    emoji = "📜"
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    language.pick("Reward limits: check-in 1/day, quiz rewards ${PointsRules.QUIZ_DAILY_LIMIT}/day, rewarded ads ${PointsRules.AD_DAILY_LIMIT}/day.", "வரம்புகள்: வருகை 1/நாள், வினாடி வினா ${PointsRules.QUIZ_DAILY_LIMIT}/நாள், விளம்பரம் ${PointsRules.AD_DAILY_LIMIT}/நாள்."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { navigator.go(Screen.History) }) {
                    Text(language.pick("View full history →", "முழு வரலாற்றைப் பார்க்க →"))
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    val language = LocalLanguage.current
    HubCard(modifier = modifier) {
        Column {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
