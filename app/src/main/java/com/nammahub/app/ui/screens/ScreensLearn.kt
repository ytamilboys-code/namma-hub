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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.nammahub.app.core.BrandCyan
import com.nammahub.app.core.BrandGradient
import com.nammahub.app.core.DateCalc
import com.nammahub.app.data.ContentLibrary
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.data.db.QuizQuestion
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.GradientTopBar
import com.nammahub.app.ui.HubCard
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.Screen
import com.nammahub.app.ui.SectionTitle
import com.nammahub.app.ui.tr

private data class LearnCategory(val id: String, val emoji: String, val en: String, val ta: String)

private val learnCategories = listOf(
    LearnCategory("general", "🌏", "General Knowledge", "பொது அறிவு"),
    LearnCategory("tamil", "🪔", "Tamil GK", "தமிழ் அறிவு"),
    LearnCategory("english", "🔤", "English GK", "ஆங்கில அறிவு"),
    LearnCategory("science", "🔬", "Science", "அறிவியல்"),
    LearnCategory("technology", "💻", "Technology", "தொழில்நுட்பம்"),
    LearnCategory("history", "🏛️", "History", "வரலாறு"),
    LearnCategory("geography", "🗺️", "Geography", "புவியியல்"),
    LearnCategory("computer", "🖥️", "Computer", "கணினி")
)

@Composable
fun LearnHubScreen(user: LocalUser, navigator: AppNavigator) {
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val results by graph.quiz.observeResults(user.id).collectAsState(initial = emptyList())
    val best by graph.quiz.observeBestPercent(user.id).collectAsState(initial = 0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth().background(BrandGradient)) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
                    Text(tr("Learn & Quiz", "கற்க & வினாடி வினா"), color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        tr("Bundled lessons and quiz questions that work offline", "இணையம் இல்லாமல் வேலை செய்யும் பாடங்கள் மற்றும் வினாக்கள்"),
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatPill("🏆", tr("Best $best%", "சிறந்தது $best%"))
                        StatPill("📝", tr("${results.size} quizzes", "வினாடிகள் ${results.size}"))
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(16.dp))
                SectionTitle(tr("Choose a category", "வகையைத் தேர்ந்தெடு"))
                Spacer(Modifier.height(10.dp))
                learnCategories.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { category ->
                            HubCard(
                                modifier = Modifier.weight(1f),
                                onClick = { navigator.go(Screen.Quiz(category.id)) }
                            ) {
                                Column {
                                    Text(category.emoji, fontSize = 26.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        tr(category.en, category.ta),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        tr("10 questions", "10 வினாக்கள்"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                }
                HubCard(onClick = { navigator.go(Screen.Quiz(null)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🎯", fontSize = 26.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr("Daily mixed quiz", "தினசரி கலப்பு வினாடி வினா"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                tr("10 random questions from every category", "அனைத்து பிரிவுகளிலிருந்தும் 10 சீரற்ற வினாக்கள்"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("→", color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                HubCard(onClick = { navigator.go(Screen.Facts) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💡", fontSize = 26.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr("Educational facts", "கல்வி தகவல்கள்"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                tr("Science, history, geography and computer facts", "அறிவியல், வரலாறு, புவியியல், கணினி தகவல்கள்"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("→", color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(16.dp))
                InfoBanner(
                    tr(
                        "Quiz points are non-cash in-app rewards. Daily limits apply and points stay on this device.",
                        "வினாடி வினா புள்ளிகள் பணமல்ல. தினசரி வரம்புகள் உண்டு; புள்ளிகள் இந்த சாதனத்தில் மட்டும்."
                    ),
                    emoji = "ℹ️"
                )
                Spacer(Modifier.height(16.dp))
                if (results.isNotEmpty()) {
                    SectionTitle(tr("Recent scores", "சமீபத்திய மதிப்பெண்கள்"))
                    Spacer(Modifier.height(8.dp))
                    HubCard {
                        Column {
                            results.take(6).forEach { result ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        result.category.replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "${result.score}/${result.total}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        DateCalc.displayDate(result.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun StatPill(emoji: String, text: String) {
    Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.18f)) {
        Text(
            "$emoji $text",
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun QuizScreen(user: LocalUser, navigator: AppNavigator, category: String?) {
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val tamil = com.nammahub.app.core.LocalLanguage.current.code == "ta"
    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var rewardPoints by remember { mutableStateOf<Int?>(null) }
    var limitReached by remember { mutableStateOf(false) }

    LaunchedEffect(category) {
        questions = graph.quiz.questions(category)
        loading = false
    }
    LaunchedEffect(finished) {
        if (finished && questions.isNotEmpty() && rewardPoints == null) {
            val outcome = graph.quiz.submit(user.id, category ?: "mixed", score, questions.size)
            rewardPoints = outcome.points
            limitReached = outcome.dailyLimitReached
        }
    }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = tr("Quiz", "வினாடி வினா"),
            subtitle = if (category == null) tr("Mixed practice", "கலப்பு பயிற்சி") else category.replaceFirstChar { it.uppercase() },
            onBack = { navigator.back() }
        )
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            when {
                loading -> Text(tr("Loading questions…", "வினாக்கள் ஏற்றப்படுகிறது…"))
                questions.isEmpty() -> InfoBanner(tr("No questions found for this category.", "இந்த பிரிவில் வினாக்கள் இல்லை."), emoji = "⚠️")
                finished -> {
                    HubCard {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (score >= questions.size / 2) "🎉" else "📘", fontSize = 46.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(tr("You scored $score / ${questions.size}", "நீங்கள் $score / ${questions.size} பெற்றீர்கள்"), style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                when {
                                    rewardPoints != null && rewardPoints!! > 0 -> tr("+$rewardPoints points added to your wallet", "உங்கள் பணப்பெட்டியில் +$rewardPoints புள்ளிகள்")
                                    limitReached -> tr("Daily quiz reward limit reached. Play again tomorrow.", "தினசரி வினாடி வினா வெகுமதி வரம்பு முடிந்தது. நாளை மீண்டும் விளையாடுங்கள்.")
                                    else -> tr("No points this time. Keep practising!", "இந்த முறை புள்ளிகள் இல்லை. தொடர்ந்து பயிற்சி செய்யுங்கள்!")
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f).clickable {
                                        score = 0; index = 0; selected = null; finished = false; rewardPoints = null
                                        loading = true
                                    }
                                ) {
                                    Text(
                                        tr("Play again", "மீண்டும் விளையாடு"),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.weight(1f).clickable { navigator.back() }
                                ) {
                                    Text(
                                        tr("Done", "முடிந்தது"),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (rewardPoints != null) {
                        Spacer(Modifier.height(12.dp))
                        InfoBanner(
                            tr("Points are non-cash rewards stored locally. They cannot be withdrawn.", "புள்ளிகள் பணமல்ல; இந்த சாதனத்தில் மட்டும். பணமாக எடுக்க முடியாது."),
                            emoji = "⭐"
                        )
                    }
                }
                else -> {
                    val question = questions[index]
                    Text(
                        tr("Question ${index + 1} of ${questions.size}", "வினா ${index + 1} / ${questions.size}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier.fillMaxWidth().height(6.dp).background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(50)
                        )
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth((index + 1f) / questions.size)
                                .height(6.dp)
                                .background(BrandCyan, RoundedCornerShape(50))
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        if (tamil) question.questionTa else question.questionEn,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    val options = question.optionsFor(tamil)
                    options.forEachIndexed { optionIndex, option ->
                        val isSelected = selected == optionIndex
                        val isCorrect = optionIndex == question.correctIndex
                        val color = when {
                            selected == null -> MaterialTheme.colorScheme.surface
                            isCorrect -> Color(0xFFDCFCE7)
                            isSelected -> Color(0xFFFEE2E2)
                            else -> MaterialTheme.colorScheme.surface
                        }
                        HubCard(
                            modifier = Modifier.padding(bottom = 8.dp),
                            containerColor = color,
                            onClick = if (selected == null) {
                                {
                                    selected = optionIndex
                                    if (isCorrect) score++
                                }
                            } else null
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    listOf("A", "B", "C", "D").getOrElse(optionIndex) { "${optionIndex + 1}" },
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(option, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                    if (selected != null) {
                        Spacer(Modifier.height(4.dp))
                        InfoBanner(
                            if (tamil) question.explanationTa else question.explanationEn,
                            emoji = if (selected == question.correctIndex) "✅" else "💡"
                        )
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (index + 1 >= questions.size) finished = true
                                else {
                                    index++
                                    selected = null
                                }
                            }
                        ) {
                            Text(
                                if (index + 1 >= questions.size) tr("See result", "முடிவைப் பார்") else tr("Next question", "அடுத்த வினா"),
                                color = MaterialTheme.colorScheme.onPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 13.dp),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FactsScreen(navigator: AppNavigator) {
    var category by rememberSaveable { mutableStateOf("all") }
    val categories = listOf(
        "all" to tr("All", "அனைத்தும்"),
        "science" to tr("Science", "அறிவியல்"),
        "technology" to tr("Technology", "தொழில்நுட்பம்"),
        "history" to tr("History", "வரலாறு"),
        "geography" to tr("Geography", "புவியியல்"),
        "computer" to tr("Computer", "கணினி"),
        "general" to tr("General", "பொது")
    )
    val tamil = com.nammahub.app.core.LocalLanguage.current.code == "ta"
    val facts = ContentLibrary.facts.filter { category == "all" || it.category == category }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = tr("Educational facts", "கல்வி தகவல்கள்"),
            subtitle = tr("${ContentLibrary.facts.size} facts bundled offline", "${ContentLibrary.facts.size} தகவல்கள் இணையமின்றி"),
            onBack = { navigator.back() }
        )
        Column(Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(10.dp))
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
            Spacer(Modifier.height(6.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(facts) { fact ->
                HubCard {
                    Column {
                        Text(
                            fact.category.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(if (tamil) fact.ta else fact.en, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            item {
                TextButton(onClick = { navigator.go(Screen.Quiz(null)) }) {
                    Text(tr("Test yourself with a quiz →", "வினாடி வினாவில் சோதிக்க →"))
                }
            }
        }
    }
}
