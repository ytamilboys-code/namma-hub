package com.nammahub.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nammahub.app.BuildConfig
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.FeatureTile
import com.nammahub.app.ui.GradientTopBar
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.Screen
import com.nammahub.app.ui.SectionTitle
import com.nammahub.app.ui.ToolCatalog
import com.nammahub.app.ui.ToolDef
import com.nammahub.app.ui.ToolGroup
import com.nammahub.app.ui.tr

@Composable
fun ToolsHubScreen(user: LocalUser, navigator: AppNavigator) {
    var query by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf("all") }
    val results = remember(query, group) {
        ToolCatalog.search(query).filter { group == "all" || it.group.name.lowercase() == group }
    }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = tr("All tools", "அனைத்து கருவிகள்"),
            subtitle = tr("30 working tools · offline-first", "30 வேலை செய்யும் கருவிகள் · இணையம் இல்லாமல்")
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Column {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(tr("Search all tools", "அனைத்து கருவிகளையும் தேடு")) },
                        leadingIcon = { Text("🔎") },
                        trailingIcon = if (query.isNotEmpty()) {
                            { Text("✕", modifier = Modifier.clickableClear { query = "" }.padding(12.dp)) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            ToolGroupChip(
                                label = tr("All", "அனைத்தும்"),
                                selected = group == "all",
                                onClick = { group = "all" }
                            )
                        }
                        items(ToolGroup.entries.size) { index ->
                            val entry = ToolGroup.entries[index]
                            ToolGroupChip(
                                label = tr(entry.en, entry.ta),
                                selected = group == entry.name.lowercase(),
                                onClick = { group = entry.name.lowercase() }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        tr("${results.size} tools shown", "${results.size} கருவிகள்"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (results.isEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    InfoBanner(tr("No tool matches that search.", "அந்தத் தேடலுக்கு கருவி இல்லை."), emoji = "🔎")
                }
            }
            items(results, key = { it.id }) { tool ->
                FeatureTile(
                    emoji = tool.emoji,
                    titleEn = tool.titleEn,
                    titleTa = tool.titleTa,
                    subtitleEn = tool.descEn,
                    subtitleTa = tool.descTa,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { navigator.go(Screen.Tool(tool.id)) }
                )
            }
        }
    }
}

private fun Modifier.clickableClear(action: () -> Unit): Modifier =
    this.then(Modifier.clickable { action() })

@Composable
private fun ToolGroupChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/** Shared top bar + scroll area for a working tool. */
@Composable
fun ToolScaffold(
    tool: ToolDef,
    navigator: AppNavigator,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = tr(tool.titleEn, tool.titleTa),
            subtitle = tr(tool.descEn, tool.descTa),
            onBack = { navigator.back() },
            actions = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f)
                ) {
                    Text(
                        if (tool.offline) tr("Offline ✓", "இணையம் தேவையில்லை ✓") else tr("Online", "இணையம்"),
                        color = androidx.compose.ui.graphics.Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) { content() }
    }
}

@Composable
fun ToolHostScreen(toolId: String, user: LocalUser, navigator: AppNavigator) {
    val tool = ToolCatalog.byId(toolId)
    if (tool == null) {
        Column(Modifier.fillMaxSize()) {
            GradientTopBar(title = tr("Tool", "கருவி"), onBack = { navigator.back() })
            InfoBanner(tr("This tool is not available.", "இந்தக் கருவி கிடைக்கவில்லை."), emoji = "⚠️")
        }
        return
    }
    when (toolId) {
        "calculator" -> CalculatorTool(tool, navigator)
        "scientific" -> ScientificCalculatorTool(tool, navigator)
        "age" -> AgeCalculatorTool(tool, navigator)
        "date" -> DateCalculatorTool(tool, navigator)
        "percentage" -> PercentageTool(tool, navigator)
        "unit" -> GeneralUnitTool(tool, navigator)
        "length" -> SimpleUnitTool(tool, navigator, com.nammahub.app.core.Units.length)
        "weight" -> SimpleUnitTool(tool, navigator, com.nammahub.app.core.Units.weight)
        "temperature" -> TemperatureTool(tool, navigator)
        "area" -> SimpleUnitTool(tool, navigator, com.nammahub.app.core.Units.area)
        "land" -> LandTool(tool, navigator)
        "cent" -> CentTool(tool, navigator)
        "acre" -> AcreTool(tool, navigator)
        "ground" -> GroundTool(tool, navigator)
        "currency" -> CurrencyTool(tool, navigator)
        "emi" -> EmiTool(tool, navigator)
        "simple" -> SimpleInterestTool(tool, navigator)
        "compound" -> CompoundInterestTool(tool, navigator)
        "gst" -> GstTool(tool, navigator)
        "discount" -> DiscountTool(tool, navigator)
        "qr-generator" -> QrGeneratorTool(tool, navigator)
        "qr-scanner" -> ScannerTool(tool, navigator, barcodeOnly = false)
        "barcode-scanner" -> ScannerTool(tool, navigator, barcodeOnly = true)
        "pdf-viewer" -> PdfViewerTool(tool, navigator)
        "pdf-tools" -> PdfToolsTool(tool, navigator)
        "image-compressor" -> ImageCompressorTool(tool, navigator)
        "notes" -> NotesScreen(user, navigator)
        "todo" -> TasksScreen(user, navigator)
        "stopwatch" -> StopwatchTool(tool, navigator)
        "timer" -> TimerTool(tool, navigator)
        else -> Column(Modifier.fillMaxSize()) {
            GradientTopBar(title = tr(tool.titleEn, tool.titleTa), onBack = { navigator.back() })
            InfoBanner(tr("This tool is being prepared.", "இந்தக் கருவி தயாராகிறது."), emoji = "🛠️")
        }
    }
}
