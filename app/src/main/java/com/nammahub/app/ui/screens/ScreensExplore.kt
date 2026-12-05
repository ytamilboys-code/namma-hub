package com.nammahub.app.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.nammahub.app.NammaHubApp
import com.nammahub.app.core.BrandGradient
import com.nammahub.app.core.DateCalc
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.core.Language
import com.nammahub.app.data.ContentLibrary
import com.nammahub.app.data.db.ActivityLog
import com.nammahub.app.data.db.Favorite
import com.nammahub.app.data.db.LocalBusinessListing
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.ui.pick
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.EmptyState
import com.nammahub.app.ui.GradientTopBar
import com.nammahub.app.ui.HubCard
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.Screen
import com.nammahub.app.ui.SectionTitle
import com.nammahub.app.ui.rememberToast
import com.nammahub.app.ui.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EntertainmentScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    val tamil = LocalLanguage.current.code == "ta"
    var quoteIndex by rememberSaveable { mutableStateOf(0) }
    val quote = ContentLibrary.quotes[quoteIndex % ContentLibrary.quotes.size]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { GradientTopBar(title = language.pick("Entertainment", "பொழுதுபோக்கு"), subtitle = language.pick("Quotes, facts and gallery", "மேற்கோள்கள், தகவல்கள், படங்கள்")) }
        item {
            Column(Modifier.padding(16.dp)) {
                HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Column {
                        Text(language.pick("Quote of the day", "இன்றைய மேற்கோள்"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "“${if (tamil) quote.ta else quote.en}”",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("— ${if (tamil) quote.authorTa else quote.authorEn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = { quoteIndex = (quoteIndex + ContentLibrary.quotes.size - 1) % ContentLibrary.quotes.size }) { Text("‹ " + language.pick("Prev", "முன்")) }
                            TextButton(onClick = { quoteIndex = (quoteIndex + 1) % ContentLibrary.quotes.size }) { Text(language.pick("Next", "அடுத்து") + " ›") }
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = {
                                val text = "${if (tamil) quote.ta else quote.en}\n— NAMMA HUB"
                                val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
                                context.startActivity(Intent.createChooser(send, "Share"))
                            }) { Text(language.pick("Share", "பகிர்")) }
                            TextButton(onClick = {
                                scope.launch {
                                    graph.favorites.toggle(user.id, "quote", quote.id, quote.en, quote.ta, quote.ta)
                                    toast(language.pick("Saved to favourites", "பிடித்தவையில் சேமிக்கப்பட்டது"))
                                }
                            }) { Text("⭐") }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                InfoBanner(
                    language.pick(
                        "Online short-video feeds need a licensed source and will be added later. This screen is fully offline.",
                        "ஆன்லைன் குறு வீடியோ ஊட்டத்திற்கு உரிமம் பெற்ற மூலம் தேவை; பின்னர் சேர்க்கப்படும். இந்தத் திரை முழுவதும் இணையமின்றி வேலை செய்யும்."
                    ),
                    emoji = "🎬"
                )
                Spacer(Modifier.height(14.dp))
                SectionTitle(language.pick("Gallery", "படத்தொகுப்பு"))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GalleryPreview("g01", Modifier.weight(1f))
                    GalleryPreview("g03", Modifier.weight(1f))
                    GalleryPreview("g05", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { navigator.go(Screen.Gallery) }) { Text(language.pick("Open full gallery →", "முழு தொகுப்பைத் திற →")) }
                Spacer(Modifier.height(16.dp))
                SectionTitle(language.pick("All quotes", "அனைத்து மேற்கோள்கள்"))
                Spacer(Modifier.height(8.dp))
                ContentLibrary.quotes.take(8).forEach { q ->
                    HubCard(modifier = Modifier.padding(bottom = 8.dp)) {
                        Column {
                            Text("“${if (tamil) q.ta else q.en}”", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        graph.favorites.toggle(user.id, "quote", q.id, q.en, q.ta, q.ta)
                                        toast(language.pick("Saved to favourites", "பிடித்தவையில் சேமிக்கப்பட்டது"))
                                    }
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("⭐ " + language.pick("Save", "சேமி")) }
                        }
                    }
                }
                TextButton(onClick = { navigator.go(Screen.Favorites) }) { Text(language.pick("My favourites →", "எனது பிடித்தவை →")) }
            }
        }
    }
}

@Composable
private fun GalleryPreview(assetId: String, modifier: Modifier = Modifier) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val item = ContentLibrary.gallery.firstOrNull { it.id == assetId }
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, assetId) {
        value = withContext(Dispatchers.IO) {
            item?.let { runCatching { BitmapFactory.decodeStream(context.assets.open(it.asset))?.asImageBitmap() }.getOrNull() }
        }
    }
    Box(
        modifier
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        bitmap?.let {
            Image(it, contentDescription = item?.titleEn, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Composable
fun GalleryScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    val tamil = LocalLanguage.current.code == "ta"
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
            Column {
                GradientTopBar(title = language.pick("Gallery", "படத்தொகுப்பு"), subtitle = language.pick("Original artwork bundled offline", "இணையமின்றி உள்ள அசல் ஓவியங்கள்"), onBack = { navigator.back() })
                Spacer(Modifier.height(6.dp))
            }
        }
        items(ContentLibrary.gallery, key = { it.id }) { item ->
            val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, item.asset) {
                value = withContext(Dispatchers.IO) {
                    runCatching { BitmapFactory.decodeStream(context.assets.open(item.asset))?.asImageBitmap() }.getOrNull()
                }
            }
            HubCard {
                Column {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        bitmap?.let {
                            Image(it, contentDescription = item.titleEn, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(language.pick(item.titleEn, item.titleTa), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(language.pick(item.subtitleEn, item.subtitleTa), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row {
                        TextButton(onClick = {
                            scope.launch {
                                graph.favorites.toggle(user.id, "gallery", item.id, item.titleEn, item.titleTa, item.asset)
                                toast(language.pick("Saved to favourites", "பிடித்தவையில் சேமிக்கப்பட்டது"))
                            }
                        }) { Text("⭐") }
                        TextButton(onClick = {
                            scope.launch {
                                val done = graph.rewards.claimTaskOnce(user.id, "share-gallery-${item.id}", 5, "Shared ${item.titleEn}", "பகிர்ந்தார் ${item.titleTa}")
                                toast(if (done) language.pick("+5 points for sharing", "பகிர்வுக்கு +5 புள்ளிகள்") else language.pick("Already shared", "ஏற்கனவே பகிரப்பட்டது"))
                            }
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${if (tamil) item.titleTa else item.titleEn} — NAMMA HUB")
                            }
                            context.startActivity(Intent.createChooser(send, "Share"))
                        }) { Text(language.pick("Share", "பகிர்")) }
                    }
                }
            }
        }
    }
}

@Composable
fun ServicesScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val tamil = LocalLanguage.current.code == "ta"
    val listings by graph.businesses.observe().collectAsState(initial = emptyList<LocalBusinessListing>())
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("all") }
    val categories = listOf(
        "all" to language.pick("All", "அனைத்தும்"),
        "public" to language.pick("Emergency", "அவசரம்"),
        "service" to language.pick("Services", "சேவைகள்"),
        "shop" to language.pick("Shops", "கடைகள்"),
        "education" to language.pick("Education", "கல்வி"),
        "job" to language.pick("Jobs", "வேலை")
    )
    val filtered = listings.filter { listing ->
        (category == "all" || listing.category == category) &&
            (query.isBlank() || listing.nameEn.contains(query, true) || listing.nameTa.contains(query) ||
                listing.areaEn.contains(query, true) || listing.areaTa.contains(query))
    }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Local services", "உள்ளூர் சேவைகள்"),
            subtitle = language.pick("Sample directory stored on this device", "இந்த சாதனத்தில் உள்ள மாதிரி அடைவு"),
            onBack = { navigator.back() }
        )
        Column(Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(language.pick("Search name or area", "பெயர் அல்லது பகுதி தேடு")) },
                leadingIcon = { Text("🔎") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { (id, label) ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (id == category) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { category = id }
                    ) {
                        Text(
                            label,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            color = if (id == category) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item { EmptyState("🏪", "No listing found", "இடுகை கிடைக்கவில்லை") }
            }
            items(filtered, key = { it.id }) { listing ->
                HubCard(onClick = { navigator.go(Screen.BusinessDetail(listing.id)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            when (listing.category) {
                                "public" -> "🚨"
                                "education" -> "🎓"
                                "job" -> "💼"
                                "shop" -> "🛍️"
                                else -> "🛠️"
                            },
                            fontSize = 26.sp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(language.pick(listing.nameEn, listing.nameTa), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${language.pick(listing.areaEn, listing.areaTa)} · ${listing.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("→", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                InfoBanner(
                    language.pick(
                        "This is a small sample directory, not a live listing. Always verify a number before calling.",
                        "இது சிறிய மாதிரி அடைவு; நேரடி பட்டியல் அல்ல. அழைக்கும் முன் எண்ணைச் சரிபார்க்கவும்."
                    ),
                    emoji = "ℹ️"
                )
            }
        }
    }
}

@Composable
fun BusinessDetailScreen(user: LocalUser, navigator: AppNavigator, id: String) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    var listing by remember { mutableStateOf<LocalBusinessListing?>(null) }
    var isFavorite by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(id) {
        listing = graph.businesses.byId(id)
        isFavorite = graph.favorites.isFavorite(user.id, "business", id)
    }
    val item = listing

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = item?.let { language.pick(it.nameEn, it.nameTa) } ?: language.pick("Listing", "இடுகை"),
            subtitle = item?.let { language.pick(it.areaEn, it.areaTa) },
            onBack = { navigator.back() }
        )
        if (item == null) {
            EmptyState("🔎", "Listing not found", "இடுகை கிடைக்கவில்லை")
        } else {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                HubCard {
                    Column {
                        Text(language.pick(item.nameEn, item.nameTa), style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(item.phone, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        if (item.openHours.isNotBlank()) Text(item.openHours, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Text(language.pick(item.addressEn, item.addressTa), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(language.pick(item.descriptionEn, item.descriptionTa), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        if (item.isSample) {
                            Text(language.pick("Sample entry", "மாதிரி பதிவு"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f).clickable {
                            runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.phone}"))) }
                        }
                    ) {
                        Text("📞 " + language.pick("Call", "அழை"), color = MaterialTheme.colorScheme.onPrimary, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f).clickable {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${item.nameEn} · ${item.phone} · ${item.addressEn} — NAMMA HUB")
                            }
                            context.startActivity(Intent.createChooser(send, "Share"))
                        }
                    ) {
                        Text("↗ " + language.pick("Share", "பகிர்"), textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = {
                    scope.launch {
                        isFavorite = graph.favorites.toggle(user.id, "business", item.id, item.nameEn, item.nameTa, item.phone)
                        toast(if (isFavorite) language.pick("Added to favourites", "பிடித்தவையில் சேர்க்கப்பட்டது") else language.pick("Removed", "நீக்கப்பட்டது"))
                    }
                }) { Text(if (isFavorite) "⭐ " + language.pick("Saved", "சேமிக்கப்பட்டது") else "☆ " + language.pick("Save", "சேமி")) }
                Spacer(Modifier.height(8.dp))
                InfoBanner(
                    language.pick("Emergency numbers are free public helplines. Business entries are samples for this demo.", "அவசர எண்கள் இலவச அரசு உதவி எண்கள். வணிகப் பதிவுகள் இந்த டெமோவிற்கான மாதிரிகள்."),
                    emoji = "ℹ️"
                )
            }
        }
    }
}

@Composable
fun CommunityScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    data class Faq(val qEn: String, val qTa: String, val aEn: String, val aTa: String)
    val faqs = listOf(
        Faq("Is NAMMA HUB free?", "நம்ம ஹப் இலவசமா?", "Yes. All tools and learning content are free. Ads use Google test units in this build.", "ஆம். அனைத்து கருவிகளும் கற்றலும் இலவசம். இந்த பதிப்பில் Google சோதனை விளம்பரங்கள்."),
        Faq("Where is my data stored?", "எனது தரவு எங்கே சேமிக்கப்படுகிறது?", "Only on this device, in the app's private storage. There is no cloud account.", "இந்த சாதனத்தில், ஆப்பின் தனிப்பட்ட சேமிப்பகத்தில் மட்டும். கிளவுட் கணக்கு இல்லை."),
        Faq("Can I withdraw reward points?", "வெகுமதி புள்ளிகளை எடுக்க முடியுமா?", "No. Points are non-cash in-app rewards with no money value.", "முடியாது. புள்ளிகள் பணமல்லாத ஆப் வெகுமதிகள்; பண மதிப்பு இல்லை."),
        Faq("Will community chat be added?", "சமூக அரட்டை சேர்க்கப்படுமா?", "Live chat and public profiles need a backend and are future features, clearly marked.", "நேரடி அரட்டை மற்றும் பொது சுயவிவரங்களுக்கு பின்தளம் தேவை; அவை எதிர்கால அம்சங்கள்.")
    )
    var openFaq by rememberSaveable { mutableStateOf(-1) }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(title = language.pick("Community", "சமூகம்"), subtitle = language.pick("Guidelines, support and feedback", "வழிகாட்டல், ஆதரவு, கருத்து"), onBack = { navigator.back() })
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                HubCard {
                    Column {
                        Text(language.pick("Community guidelines", "சமூக வழிகாட்டல்"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        listOf(
                            language.pick("Be respectful; no abuse, hate or harassment.", "மரியாதையாக இருங்கள்; துஷ்பிரயோகம், வெறுப்பு, தொல்லை கூடாது."),
                            language.pick("Do not share others' personal information.", "மற்றவர்களின் தனிப்பட்ட தகவலைப் பகிர வேண்டாம்."),
                            language.pick("Report spam or harmful content to support.", "ஸ்பேம் அல்லது தீங்கான உள்ளடக்கத்தை ஆதரவுக்கு தெரிவிக்கவும்."),
                            language.pick("Suggestions are stored locally until you share them.", "ஆலோசனைகள் நீங்கள் பகிரும் வரை இந்த சாதனத்தில் சேமிக்கப்படும்.")
                        ).forEach { line ->
                            Row(Modifier.padding(vertical = 3.dp)) {
                                Text("•", color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(line, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            item {
                InfoBanner(
                    language.pick("Live chat, public profiles and online posting are future features and are not active in this offline build.", "நேரடி அரட்டை, பொது சுயவிவரங்கள், ஆன்லைன் பதிவு எதிர்கால அம்சங்கள்; இந்த ஆஃப்லைன் பதிப்பில் இல்லை."),
                    emoji = "🔒"
                )
            }
            items(faqs.size) { index ->
                val faq = faqs[index]
                HubCard(onClick = { openFaq = if (openFaq == index) -1 else index }) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(language.pick(faq.qEn, faq.qTa), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text(if (openFaq == index) "−" else "+", color = MaterialTheme.colorScheme.primary)
                        }
                        if (openFaq == index) {
                            Spacer(Modifier.height(6.dp))
                            Text(language.pick(faq.aEn, faq.aTa), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                HubCard(onClick = { navigator.go(Screen.Feedback) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💬", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(language.pick("Send feedback or report a problem", "கருத்து அல்லது சிக்கலைத் தெரிவி"), style = MaterialTheme.typography.titleSmall)
                            Text(language.pick("Saved locally on this device", "இந்த சாதனத்தில் சேமிக்கப்படும்"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("→", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                HubCard(onClick = { navigator.go(Screen.Favorites) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(language.pick("My favourites", "எனது பிடித்தவை"), modifier = Modifier.weight(1f))
                        Text("→", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                val context = LocalContext.current
                HubCard(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "NAMMA HUB — Everything You Need in One App. Local tools, learning and rewards."
                        )
                    }
                    context.startActivity(Intent.createChooser(send, "Share"))
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📤", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(language.pick("Share this app", "இந்த ஆப்பைப் பகிர்"), modifier = Modifier.weight(1f))
                        Text("→", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                TextButton(onClick = { navigator.go(Screen.About) }) { Text(language.pick("About NAMMA HUB →", "நம்ம ஹப் பற்றி →")) }
            }
        }
    }
}

@Composable
fun FavoritesScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val favorites by graph.favorites.observe(user.id).collectAsState(initial = emptyList<Favorite>())

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(title = language.pick("Favourites", "பிடித்தவை"), subtitle = language.pick("${favorites.size} saved items", "${favorites.size} சேமித்தவை"), onBack = { navigator.back() })
        if (favorites.isEmpty()) {
            EmptyState("⭐", "Nothing saved yet", "இன்னும் எதுவும் சேமிக்கப்படவில்லை", "Save quotes, businesses or gallery items here.", "மேற்கோள், வணிகம் அல்லது படங்களை இங்கே சேமிக்கலாம்.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favorites, key = { it.id }) { favorite ->
                    HubCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                when (favorite.type) {
                                    "quote" -> "💬"
                                    "gallery" -> "🖼️"
                                    "business" -> "🏪"
                                    else -> "⭐"
                                },
                                fontSize = 22.sp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(language.pick(favorite.titleEn, favorite.titleTa), style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(favorite.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { scope.launch { graph.favorites.remove(favorite.id) } }) { Text(language.pick("Remove", "நீக்கு")) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val activity by graph.activity.observe(user.id).collectAsState(initial = emptyList<ActivityLog>())

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(title = language.pick("History", "வரலாறு"), subtitle = language.pick("Recently used features", "சமீபத்தில் பயன்படுத்தியவை"), onBack = { navigator.back() }) {
            if (activity.isNotEmpty()) {
                TextButton(onClick = { scope.launch { graph.activity.clear(user.id) } }) {
                    Text(language.pick("Clear", "அழி"), color = Color.White)
                }
            }
        }
        if (activity.isEmpty()) {
            EmptyState("🕘", "No history yet", "இன்னும் வரலாறு இல்லை", "Features you open will appear here.", "நீங்கள் திறக்கும் அம்சங்கள் இங்கே தோன்றும்.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(activity, key = { it.id }) { entry ->
                    HubCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🕘", fontSize = 16.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(language.pick(entry.titleEn, entry.titleTa), style = MaterialTheme.typography.bodyMedium)
                                Text(DateCalc.displayDateTime(entry.at), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
