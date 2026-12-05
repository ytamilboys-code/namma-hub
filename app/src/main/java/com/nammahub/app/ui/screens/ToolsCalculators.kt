package com.nammahub.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammahub.app.NammaHubApp
import com.nammahub.app.core.DateCalc
import com.nammahub.app.core.ExpressionEvaluator
import com.nammahub.app.core.Finance
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.core.Units
import com.nammahub.app.core.UnitDef
import com.nammahub.app.core.formatDecimal
import com.nammahub.app.core.formatMoney
import com.nammahub.app.core.roundTo
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.HubCard
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.LabelValueRow
import com.nammahub.app.ui.NumericField
import com.nammahub.app.ui.PrimaryButton
import com.nammahub.app.ui.SecondaryButton
import com.nammahub.app.ui.SimpleDropdown
import com.nammahub.app.ui.ToolDef
import com.nammahub.app.ui.tr
import kotlinx.coroutines.launch

// ------------------------------------------------------------------ basic calculator

@Composable
fun CalculatorTool(tool: ToolDef, navigator: AppNavigator) {
    var expression by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val history = remember { mutableStateListOf<String>() }
    val checkMessage = tr("Check the expression.", "கணக்கைச் சரிபார்க்கவும்.")

    fun evaluate() {
        if (expression.isBlank()) return
        try {
            val normalized = expression.replace("×", "*").replace("÷", "/").replace("−", "-")
            val value = ExpressionEvaluator().evaluate(normalized)
            val text = formatDecimal(value, 8)
            result = text
            error = null
            history.add(0, "$expression = $text")
            if (history.size > 12) history.removeAt(history.lastIndex)
        } catch (t: Throwable) {
            error = checkMessage
            result = ""
        }
    }

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                Text(
                    if (expression.isBlank()) "0" else expression,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                Text(
                    if (result.isBlank()) " " else "= $result",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val rows = listOf(
            listOf("C", "(", ")", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "⌫", "=")
        )
        rows.forEach { rowKeys ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowKeys.forEach { key ->
                    val isOperator = key in listOf("÷", "×", "−", "+", "=")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            key == "=" -> MaterialTheme.colorScheme.primary
                            isOperator -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clickable {
                                when (key) {
                                    "C" -> {
                                        expression = ""
                                        result = ""
                                        error = null
                                    }
                                    "⌫" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                    "=" -> evaluate()
                                    else -> {
                                        expression += key
                                        error = null
                                    }
                                }
                            }
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 15.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                key,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (key == "=") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (history.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(tr("History", "வரலாறு"), style = MaterialTheme.typography.titleSmall)
            history.forEach { entry ->
                Text(
                    entry,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
        InfoBanner(
            tr(
                "This calculator evaluates your expression locally. No data leaves the device.",
                "இந்தக் கணக்கிடு உங்கள் கணக்கை இந்த சாதனத்திலேயே மதிப்பிடும். தரவு வெளியே செல்லாது."
            ),
            emoji = "🔒"
        )
    }
}

// ------------------------------------------------------------------ scientific calculator

@Composable
fun ScientificCalculatorTool(tool: ToolDef, navigator: AppNavigator) {
    var expression by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }
    var degrees by rememberSaveable { mutableStateOf(true) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val history = remember { mutableStateListOf<String>() }
    val checkMessage = tr("Check the expression and brackets.", "கணக்கையும் அடைப்புக்குறிகளையும் சரிபார்க்கவும்.")

    fun evaluate() {
        if (expression.isBlank()) return
        try {
            val normalized = expression.replace("×", "*").replace("÷", "/").replace("−", "-")
            val value = ExpressionEvaluator(degrees).evaluate(normalized)
            val text = formatDecimal(value, 10)
            result = text
            error = null
            history.add(0, "$expression = $text")
            if (history.size > 12) history.removeAt(history.lastIndex)
        } catch (t: Throwable) {
            error = checkMessage
            result = ""
        }
    }

    ToolScaffold(tool, navigator) {
        InfoBanner(
            tr(
                "Functions: sqrt, sin, cos, tan, log, ln, abs, round, floor, ceil; constants pi and e; operators + − × ÷ ^ !.",
                "செயல்பாடுகள்: sqrt, sin, cos, tan, log, ln, abs, round, floor, ceil; மாறிலிகள் pi, e; குறியீடுகள் + − × ÷ ^ !."
            ),
            emoji = "📐"
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = expression,
            onValueChange = {
                expression = it
                error = null
            },
            label = { Text(tr("Expression", "கணக்கு")) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.titleLarge,
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (degrees) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clickable { degrees = !degrees }
            ) {
                Text(
                    if (degrees) tr("Degrees", "டிகிரி") else tr("Radians", "ரேடியன்"),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    color = if (degrees) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                if (result.isBlank()) "" else "= $result",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(10.dp))
        val keys = listOf(
            listOf("sin(", "cos(", "tan(", "sqrt("),
            listOf("log(", "ln(", "abs(", "^"),
            listOf("pi", "e", "!", "("),
            listOf("7", "8", "9", ")"),
            listOf("4", "5", "6", "÷"),
            listOf("1", "2", "3", "×"),
            listOf("0", ".", "−", "+")
        )
        keys.forEach { rowKeys ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowKeys.forEach { key ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable {
                                expression += key
                                error = null
                            }
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 13.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) { Text(key, style = MaterialTheme.typography.titleSmall) }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { expression = expression.dropLast(1) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) { Text("⌫") }
            OutlinedButton(
                onClick = {
                    expression = ""
                    result = ""
                    error = null
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) { Text("C") }
            PrimaryButton(
                text = "=",
                modifier = Modifier.weight(1f),
                onClick = { evaluate() }
            )
        }
        if (history.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(tr("History", "வரலாறு"), style = MaterialTheme.typography.titleSmall)
            history.forEach {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ------------------------------------------------------------------ age calculator

@Composable
fun AgeCalculatorTool(tool: ToolDef, navigator: AppNavigator) {
    var birth by rememberSaveable { mutableStateOf<Long?>(null) }
    var showPicker by remember { mutableStateOf(false) }

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                Text(tr("Date of birth", "பிறந்த தேதி"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                SecondaryButton(
                    text = birth?.let { DateCalc.displayDate(it) } ?: tr("Choose birth date", "பிறந்த தேதியைத் தேர்ந்தெடு"),
                    onClick = { showPicker = true }
                )
                Spacer(Modifier.height(12.dp))
                val selected = birth
                if (selected != null) {
                    if (selected > System.currentTimeMillis()) {
                        InfoBanner(tr("The birth date cannot be in the future.", "பிறந்த தேதி எதிர்காலத்தில் இருக்க முடியாது."), emoji = "⚠️")
                    } else {
                        val age = remember(selected) { DateCalc.age(selected) }
                        Text(
                            tr("${age.years} years, ${age.months} months, ${age.days} days", "${age.years} ஆண்டுகள், ${age.months} மாதங்கள், ${age.days} நாட்கள்"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(10.dp))
                        LabelValueRow(tr("Total days lived", "மொத்த நாட்கள்"), "${age.totalDays}")
                        LabelValueRow(tr("Total weeks", "மொத்த வாரங்கள்"), "${age.totalDays / 7}")
                        LabelValueRow(tr("Total months (approx.)", "மொத்த மாதங்கள் (தோராயம்)"), "${age.years * 12 + age.months}")
                        LabelValueRow(tr("Next birthday", "அடுத்த பிறந்தநாள்"), DateCalc.displayDate(age.nextBirthday))
                        LabelValueRow(
                            if (age.daysToNextBirthday == 0L) tr("Birthday", "பிறந்தநாள்") else tr("Days to next birthday", "அடுத்த பிறந்தநாளுக்கு நாட்கள்"),
                            if (age.daysToNextBirthday == 0L) tr("Today! 🎉", "இன்று! 🎉") else "${age.daysToNextBirthday}"
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        InfoBanner(
            tr("Calculated on this device using the UTC calendar day.", "UTC நாட்காட்டி நாளின்படி இந்த சாதனத்தில் கணக்கிடப்படுகிறது."),
            emoji = "🎂"
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                birth = null
                showPicker = false
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(tr("Clear", "அழி")) }
    }

    if (showPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = birth ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    birth = state.selectedDateMillis
                    showPicker = false
                }) { Text(tr("Select", "தேர்ந்தெடு")) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(tr("Cancel", "ரத்து")) }
            }
        ) { DatePicker(state = state) }
    }
}

// ------------------------------------------------------------------ date calculator

@Composable
fun DateCalculatorTool(tool: ToolDef, navigator: AppNavigator) {
    var start by rememberSaveable { mutableStateOf(DateCalc.dayStart(System.currentTimeMillis())) }
    var end by rememberSaveable { mutableStateOf(DateCalc.dayStart(System.currentTimeMillis())) }
    var offsetDays by rememberSaveable { mutableStateOf("30") }
    var showStart by remember { mutableStateOf(false) }
    var showEnd by remember { mutableStateOf(false) }

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                Text(tr("Difference between dates", "தேதிகளுக்கு இடையே வித்தியாசம்"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = tr("Start: ", "தொடக்கம்: ") + DateCalc.displayDate(start),
                        modifier = Modifier.weight(1f),
                        onClick = { showStart = true }
                    )
                    SecondaryButton(
                        text = tr("End: ", "முடிவு: ") + DateCalc.displayDate(end),
                        modifier = Modifier.weight(1f),
                        onClick = { showEnd = true }
                    )
                }
                Spacer(Modifier.height(10.dp))
                val days = DateCalc.daysBetween(start, end)
                val absDays = kotlin.math.abs(days)
                Text(
                    tr("$absDays days", "$absDays நாட்கள்"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                LabelValueRow(tr("Weeks", "வாரங்கள்"), "${absDays / 7} " + tr("weeks", "வாரங்கள்") + " ${absDays % 7} " + tr("days", "நாட்கள்"))
                LabelValueRow(tr("Approx. months", "தோராய மாதங்கள்"), formatDecimal(absDays / 30.44, 1))
                LabelValueRow(tr("Approx. years", "தோராய ஆண்டுகள்"), formatDecimal(absDays / 365.25, 2))
                if (days < 0) {
                    Text(tr("The end date is before the start date.", "முடிவு தேதி தொடக்கத்திற்கு முன் உள்ளது."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard {
            Column {
                Text(tr("Add or subtract days", "நாட்களைச் சேர் அல்லது கழி"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                NumericField(
                    value = offsetDays,
                    onValueChange = { offsetDays = it.filter { c -> c.isDigit() || c == '-' } },
                    label = tr("Days (negative to subtract)", "நாட்கள் (கழிக்க எதிர்மறை)"),
                    decimal = false
                )
                Spacer(Modifier.height(8.dp))
                val offset = offsetDays.toIntOrNull() ?: 0
                LabelValueRow(tr("From your end date", "உங்கள் முடிவு தேதியிலிருந்து"), DateCalc.displayDate(DateCalc.addDays(end, offset)))
                LabelValueRow(tr("From today", "இன்றிலிருந்து"), DateCalc.displayDate(DateCalc.addDays(DateCalc.dayStart(System.currentTimeMillis()), offset)))
            }
        }
    }

    if (showStart) {
        val state = rememberDatePickerState(initialSelectedDateMillis = start)
        DatePickerDialog(
            onDismissRequest = { showStart = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { start = DateCalc.dayStart(it) }
                    showStart = false
                }) { Text(tr("Select", "தேர்ந்தெடு")) }
            },
            dismissButton = { TextButton(onClick = { showStart = false }) { Text(tr("Cancel", "ரத்து")) } }
        ) { DatePicker(state = state) }
    }
    if (showEnd) {
        val state = rememberDatePickerState(initialSelectedDateMillis = end)
        DatePickerDialog(
            onDismissRequest = { showEnd = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { end = DateCalc.dayStart(it) }
                    showEnd = false
                }) { Text(tr("Select", "தேர்ந்தெடு")) }
            },
            dismissButton = { TextButton(onClick = { showEnd = false }) { Text(tr("Cancel", "ரத்து")) } }
        ) { DatePicker(state = state) }
    }
}

// ------------------------------------------------------------------ percentage

@Composable
fun PercentageTool(tool: ToolDef, navigator: AppNavigator) {
    var x by rememberSaveable { mutableStateOf("") }
    var y by rememberSaveable { mutableStateOf("") }
    val xv = x.toDoubleOrNull()
    val yv = y.toDoubleOrNull()

    ToolScaffold(tool, navigator) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumericField(value = x, onValueChange = { x = it }, label = tr("Value X", "மதிப்பு X"), modifier = Modifier.weight(1f))
            NumericField(value = y, onValueChange = { y = it }, label = tr("Value Y", "மதிப்பு Y"), modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        HubCard {
            Column {
                ResultLine(
                    tr("X% of Y", "Y-இன் X%"),
                    if (xv != null && yv != null) formatDecimal(xv * yv / 100.0) else "—"
                )
                ResultLine(
                    tr("X is what % of Y", "X, Y-இன் எத்தனை %"),
                    if (xv != null && yv != null && yv != 0.0) formatDecimal(xv / yv * 100.0) + " %" else "—"
                )
                ResultLine(
                    tr("Change from X to Y", "X-இல் இருந்து Y மாற்றம்"),
                    if (xv != null && yv != null && xv != 0.0) formatDecimal((yv - xv) / xv * 100.0) + " %" else "—"
                )
                ResultLine(
                    tr("Y increased by X%", "Y-ஐ X% அதிகரித்தால்"),
                    if (xv != null && yv != null) formatDecimal(yv * (1 + xv / 100.0)) else "—"
                )
                ResultLine(
                    tr("Y decreased by X%", "Y-ஐ X% குறைத்தால்"),
                    if (xv != null && yv != null) formatDecimal(yv * (1 - xv / 100.0)) else "—"
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        InfoBanner(tr("Division by zero is shown as — instead of a wrong number.", "பூஜ்யத்தால் வகுத்தல் — எனக் காட்டப்படும்."), emoji = "％")
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}

// ------------------------------------------------------------------ unit converters

@Composable
fun SimpleUnitTool(tool: ToolDef, navigator: AppNavigator, units: List<UnitDef>) {
    var value by rememberSaveable { mutableStateOf("1") }
    var fromId by rememberSaveable { mutableStateOf(units.first().id) }
    var toId by rememberSaveable { mutableStateOf(units.getOrElse(1) { units.first() }.id) }
    val language = LocalLanguage.current
    val from = units.firstOrNull { it.id == fromId } ?: units.first()
    val to = units.firstOrNull { it.id == toId } ?: units.last()
    val input = value.toDoubleOrNull()

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                NumericField(value = value, onValueChange = { value = it }, label = tr("Value", "மதிப்பு"))
                Spacer(Modifier.height(10.dp))
                Text(tr("From", "இதிலிருந்து"), style = MaterialTheme.typography.labelLarge)
                SimpleDropdown(
                    items = units,
                    selected = from,
                    label = { language.let { l -> if (l.code == "ta") it.ta else it.en } },
                    onSelect = { fromId = it.id }
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(
                        onClick = {
                            val oldFrom = fromId
                            fromId = toId
                            toId = oldFrom
                        },
                        shape = RoundedCornerShape(50)
                    ) { Text("⇅ " + tr("Swap", "மாற்று")) }
                    Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Text(tr("To", "இதற்கு"), style = MaterialTheme.typography.labelLarge)
                SimpleDropdown(
                    items = units,
                    selected = to,
                    label = { language.let { l -> if (l.code == "ta") it.ta else it.en } },
                    onSelect = { toId = it.id }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                Text(tr("Result", "முடிவு"), style = MaterialTheme.typography.labelLarge)
                Text(
                    if (input == null) "—" else formatDecimal(Units.convert(input, from, to), 8),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    if (input == null) "" else "${formatDecimal(input, 6)} ${if (language.code == "ta") from.ta else from.en} = ${formatDecimal(Units.convert(input, from, to), 8)} ${if (language.code == "ta") to.ta else to.en}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        InfoBanner(tr("All conversions use exact standard factors and work offline.", "அனைத்து மாற்றங்களும் துல்லியமான நிலையான காரணிகளைப் பயன்படுத்துகின்றன; இணையம் தேவையில்லை."), emoji = "📏")
    }
}

@Composable
fun GeneralUnitTool(tool: ToolDef, navigator: AppNavigator) {
    var category by rememberSaveable { mutableStateOf("length") }
    val categories = listOf(
        Triple("length", "Length", "நீளம்"),
        Triple("weight", "Weight", "எடை"),
        Triple("area", "Area", "பரப்பளவு"),
        Triple("land", "Land", "நிலம்")
    )
    val language = LocalLanguage.current
    val units = when (category) {
        "length" -> Units.length
        "weight" -> Units.weight
        "area" -> Units.area
        else -> Units.land
    }
    var value by rememberSaveable { mutableStateOf("1") }
    var fromId by rememberSaveable { mutableStateOf(units.first().id) }
    var toId by rememberSaveable { mutableStateOf(units.getOrElse(1) { units.first() }.id) }
    val activeFrom = units.firstOrNull { it.id == fromId } ?: units.first()
    val activeTo = units.firstOrNull { it.id == toId } ?: units.getOrElse(1) { units.first() }
    val input = value.toDoubleOrNull()

    ToolScaffold(tool, navigator) {
        SimpleDropdown(
            items = categories,
            selected = categories.first { it.first == category },
            label = { if (language.code == "ta") it.third else it.second },
            onSelect = {
                category = it.first
                val list = when (it.first) {
                    "length" -> Units.length
                    "weight" -> Units.weight
                    "area" -> Units.area
                    else -> Units.land
                }
                fromId = list.first().id
                toId = list.getOrElse(1) { list.first() }.id
            }
        )
        Spacer(Modifier.height(10.dp))
        HubCard {
            Column {
                NumericField(value = value, onValueChange = { value = it }, label = tr("Value", "மதிப்பு"))
                Spacer(Modifier.height(10.dp))
                SimpleDropdown(
                    items = units,
                    selected = activeFrom,
                    label = { if (language.code == "ta") it.ta else it.en },
                    onSelect = { fromId = it.id }
                )
                Spacer(Modifier.height(8.dp))
                SimpleDropdown(
                    items = units,
                    selected = activeTo,
                    label = { if (language.code == "ta") it.ta else it.en },
                    onSelect = { toId = it.id }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                Text(tr("Result", "முடிவு"), style = MaterialTheme.typography.labelLarge)
                Text(
                    if (input == null) "—" else formatDecimal(Units.convert(input, activeFrom, activeTo), 8),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun TemperatureTool(tool: ToolDef, navigator: AppNavigator) {
    var value by rememberSaveable { mutableStateOf("30") }
    var from by rememberSaveable { mutableStateOf("C") }
    var to by rememberSaveable { mutableStateOf("F") }
    val units = listOf("C" to "Celsius (°C)", "F" to "Fahrenheit (°F)", "K" to "Kelvin (K)")
    val input = value.toDoubleOrNull()

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                NumericField(value = value, onValueChange = { value = it }, label = tr("Temperature", "வெப்பநிலை"))
                Spacer(Modifier.height(10.dp))
                Text(tr("From", "இதிலிருந்து"), style = MaterialTheme.typography.labelLarge)
                SimpleDropdown(
                    items = units,
                    selected = units.first { it.first == from },
                    label = { it.second },
                    onSelect = { from = it.first }
                )
                Spacer(Modifier.height(8.dp))
                Text(tr("To", "இதற்கு"), style = MaterialTheme.typography.labelLarge)
                SimpleDropdown(
                    items = units,
                    selected = units.first { it.first == to },
                    label = { it.second },
                    onSelect = { to = it.first }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                Text(
                    if (input == null) "—" else formatDecimal(Units.temperature(input, from, to), 4) + " °" + if (to == "K") "K" else to,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        LabelValueRow("0 °C", "32 °F / 273.15 K")
        LabelValueRow("100 °C", "212 °F / 373.15 K")
        LabelValueRow("-40 °C", "-40 °F")
    }
}

@Composable
fun LandTool(tool: ToolDef, navigator: AppNavigator) {
    SimpleUnitTool(tool, navigator, Units.land)
}

@Composable
fun CentTool(tool: ToolDef, navigator: AppNavigator) {
    var value by rememberSaveable { mutableStateOf("1") }
    val cent = value.toDoubleOrNull()
    ToolScaffold(tool, navigator) {
        NumericField(value = value, onValueChange = { value = it }, label = tr("Cents", "சென்ட்"))
        Spacer(Modifier.height(12.dp))
        HubCard {
            Column {
                ResultLine(tr("Square feet", "சதுர அடி"), cent?.let { formatDecimal(Units.centToSqft(it)) } ?: "—")
                ResultLine(tr("Ground", "கிரவுண்ட்"), cent?.let { formatDecimal(it * 435.6 / 2400.0) } ?: "—")
                ResultLine(tr("Acres", "ஏக்கர்"), cent?.let { formatDecimal(it / 100.0) } ?: "—")
                ResultLine(tr("Square metres", "சதுர மீட்டர்"), cent?.let { formatDecimal(Units.centToSqft(it) / 10.7639104167) } ?: "—")
            }
        }
        Spacer(Modifier.height(10.dp))
        InfoBanner(tr("1 cent = 435.6 sq ft. 1 acre = 100 cent.", "1 சென்ட் = 435.6 சதுர அடி. 1 ஏக்கர் = 100 சென்ட்."), emoji = "📐")
    }
}

@Composable
fun AcreTool(tool: ToolDef, navigator: AppNavigator) {
    var value by rememberSaveable { mutableStateOf("1") }
    val acre = value.toDoubleOrNull()
    ToolScaffold(tool, navigator) {
        NumericField(value = value, onValueChange = { value = it }, label = tr("Acres", "ஏக்கர்"))
        Spacer(Modifier.height(12.dp))
        HubCard {
            Column {
                ResultLine(tr("Cents", "சென்ட்"), acre?.let { formatDecimal(Units.acreToCent(it)) } ?: "—")
                ResultLine(tr("Square feet", "சதுர அடி"), acre?.let { formatDecimal(it * 43560.0) } ?: "—")
                ResultLine(tr("Ground", "கிரவுண்ட்"), acre?.let { formatDecimal(it * 43560.0 / 2400.0) } ?: "—")
                ResultLine(tr("Hectares", "ஹெக்டேர்"), acre?.let { formatDecimal(it * 0.40468564224) } ?: "—")
            }
        }
        Spacer(Modifier.height(10.dp))
        InfoBanner(tr("1 acre = 100 cent = 43,560 sq ft.", "1 ஏக்கர் = 100 சென்ட் = 43,560 சதுர அடி."), emoji = "🌾")
    }
}

@Composable
fun GroundTool(tool: ToolDef, navigator: AppNavigator) {
    var value by rememberSaveable { mutableStateOf("1") }
    val ground = value.toDoubleOrNull()
    ToolScaffold(tool, navigator) {
        NumericField(value = value, onValueChange = { value = it }, label = tr("Ground", "கிரவுண்ட்"))
        Spacer(Modifier.height(12.dp))
        HubCard {
            Column {
                ResultLine(tr("Square feet", "சதுர அடி"), ground?.let { formatDecimal(Units.groundToSqft(it)) } ?: "—")
                ResultLine(tr("Cents", "சென்ட்"), ground?.let { formatDecimal(it * 2400.0 / 435.6) } ?: "—")
                ResultLine(tr("Acres", "ஏக்கர்"), ground?.let { formatDecimal(it * 2400.0 / 43560.0) } ?: "—")
                ResultLine(tr("Square metres", "சதுர மீட்டர்"), ground?.let { formatDecimal(it * 2400.0 / 10.7639104167) } ?: "—")
            }
        }
        Spacer(Modifier.height(10.dp))
        InfoBanner(tr("1 ground = 2,400 sq ft.", "1 கிரவுண்ட் = 2,400 சதுர அடி."), emoji = "🧱")
    }
}

// ------------------------------------------------------------------ currency

private val defaultRates = linkedMapOf(
    "INR" to 1.0,
    "USD" to 83.5,
    "EUR" to 90.2,
    "GBP" to 105.4,
    "AED" to 22.7,
    "SGD" to 62.0,
    "MYR" to 17.8,
    "LKR" to 0.28
)

@Composable
fun CurrencyTool(tool: ToolDef, navigator: AppNavigator) {
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val rates = remember { mutableStateMapOf<String, String>().apply { defaultRates.forEach { (k, v) -> put(k, v.toString()) } } }
    var amount by rememberSaveable { mutableStateOf("100") }
    var from by rememberSaveable { mutableStateOf("USD") }
    var to by rememberSaveable { mutableStateOf("INR") }
    var showRates by rememberSaveable { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    val codes = rates.keys.toList().sorted()
    val language = LocalLanguage.current

    fun saveRates() {
        scope.launch {
            graph.db.settings().put(
                com.nammahub.app.data.db.AppSetting(
                    "currency_rates",
                    rates.entries.joinToString(";") { "${it.key}=${it.value}" }
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        val stored = graph.db.settings().get("currency_rates")
        if (!stored.isNullOrBlank()) {
            stored.split(";").forEach { pair ->
                val parts = pair.split("=")
                if (parts.size == 2) {
                    rates[parts[0]] = parts[1]
                }
            }
        }
        loaded = true
    }

    fun rateOf(code: String): Double = rates[code]?.toDoubleOrNull()?.takeIf { it > 0 } ?: defaultRates[code] ?: 1.0

    ToolScaffold(tool, navigator) {
        InfoBanner(
            tr(
                "Rates are entered manually by you and stored on this device. There is no live market feed.",
                "விகிதங்களை நீங்களே கைமுறையாக உள்ளிடுகிறீர்கள்; இந்த சாதனத்தில் சேமிக்கப்படும். நேரடி சந்தை தகவல் இல்லை."
            ),
            emoji = "💱"
        )
        Spacer(Modifier.height(10.dp))
        NumericField(value = amount, onValueChange = { amount = it }, label = tr("Amount", "தொகை"))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(tr("From", "இதிலிருந்து"), style = MaterialTheme.typography.labelLarge)
                SimpleDropdown(items = codes, selected = from, label = { it }, onSelect = { from = it })
            }
            Column(Modifier.weight(1f)) {
                Text(tr("To", "இதற்கு"), style = MaterialTheme.typography.labelLarge)
                SimpleDropdown(items = codes, selected = to, label = { it }, onSelect = { to = it })
            }
        }
        Spacer(Modifier.height(12.dp))
        val input = amount.toDoubleOrNull()
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                Text(
                    if (input == null) "—" else formatDecimal(input * rateOf(from) / rateOf(to), 4) + " $to",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "1 $from = ${formatDecimal(rateOf(from) / rateOf(to), 6)} $to",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = if (showRates) tr("Hide manual rates", "கைமுறை விகிதங்களை மறை") else tr("Edit manual rates (INR base)", "கைமுறை விகிதங்களைத் திருத்து (INR அடிப்படை)"),
            onClick = { showRates = !showRates }
        )
        if (showRates) {
            Spacer(Modifier.height(10.dp))
            HubCard {
                Column {
                    Text(
                        tr("How many INR is 1 unit of each currency?", "ஒவ்வொரு நாணயத்தின் 1 அலகு எத்தனை INR?"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    codes.forEach { code ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                            Text(code, modifier = Modifier.width(52.dp), style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(
                                value = rates[code] ?: "",
                                onValueChange = {
                                    val filtered = it.filter { c -> c.isDigit() || c == '.' }
                                    rates[code] = filtered
                                    saveRates()
                                },
                                label = { Text("INR") },
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            defaultRates.forEach { (k, v) -> rates[k] = v.toString() }
                            saveRates()
                        }
                    ) { Text(tr("Restore default sample rates", "இயல்பு மாதிரி விகிதங்களை மீட்டமை")) }
                }
            }
        }
        if (!loaded) Text(tr("Loading saved rates…", "சேமித்த விகிதங்கள் ஏற்றப்படுகின்றன…"), style = MaterialTheme.typography.labelSmall)
    }
}

// ------------------------------------------------------------------ finance

@Composable
fun EmiTool(tool: ToolDef, navigator: AppNavigator) {
    var principal by rememberSaveable { mutableStateOf("500000") }
    var rate by rememberSaveable { mutableStateOf("9.5") }
    var months by rememberSaveable { mutableStateOf("60") }
    val p = principal.toDoubleOrNull()
    val r = rate.toDoubleOrNull()
    val m = months.toIntOrNull()
    val result = remember(p, r, m) {
        if (p != null && r != null && m != null && p > 0 && m > 0 && r >= 0) {
            runCatching { Finance.emiResult(p, r, m) }.getOrNull()
        } else null
    }

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                NumericField(value = principal, onValueChange = { principal = it }, label = tr("Loan amount (₹)", "கடன் தொகை (₹)"))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField(value = rate, onValueChange = { rate = it }, label = tr("Annual interest %", "ஆண்டு வட்டி %"), modifier = Modifier.weight(1f))
                    NumericField(value = months, onValueChange = { months = it }, label = tr("Months", "மாதங்கள்"), decimal = false, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(12, 24, 36, 60, 120, 240).forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { months = preset.toString() }
                        ) {
                            Text("$preset", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                Text(tr("Monthly EMI", "மாதாந்திர EMI"), style = MaterialTheme.typography.labelLarge)
                Text(
                    result?.let { formatMoney(it.emi) } ?: "—",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                LabelValueRow(tr("Principal", "அசல்"), result?.let { formatMoney(it.principal) } ?: "—")
                LabelValueRow(tr("Total interest", "மொத்த வட்டி"), result?.let { formatMoney(it.totalInterest) } ?: "—")
                LabelValueRow(tr("Total payment", "மொத்த செலுத்துதல்"), result?.let { formatMoney(it.totalPayment) } ?: "—")
            }
        }
        Spacer(Modifier.height(10.dp))
        InfoBanner(
            tr("Indicative calculation with a fixed rate. Bank fees and floating rates are not included.", "நிலையான விகிதத்துடன் கணக்கிடப்பட்ட தோராய மதிப்பு. வங்கிக் கட்டணங்களும் மாறும் விகிதங்களும் சேர்க்கப்படவில்லை."),
            emoji = "🏦"
        )
    }
}

@Composable
fun SimpleInterestTool(tool: ToolDef, navigator: AppNavigator) {
    var principal by rememberSaveable { mutableStateOf("10000") }
    var rate by rememberSaveable { mutableStateOf("8") }
    var years by rememberSaveable { mutableStateOf("3") }
    val p = principal.toDoubleOrNull()
    val r = rate.toDoubleOrNull()
    val t = years.toDoubleOrNull()
    val interest = if (p != null && r != null && t != null && p >= 0 && r >= 0 && t >= 0) Finance.simpleInterest(p, r, t) else null

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                NumericField(value = principal, onValueChange = { principal = it }, label = tr("Principal (₹)", "அசல் (₹)"))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField(value = rate, onValueChange = { rate = it }, label = tr("Rate % per year", "ஆண்டு வட்டி %"), modifier = Modifier.weight(1f))
                    NumericField(value = years, onValueChange = { years = it }, label = tr("Years", "ஆண்டுகள்"), modifier = Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                LabelValueRow(tr("Simple interest", "தனி வட்டி"), interest?.let { formatMoney(it) } ?: "—")
                LabelValueRow(tr("Total amount", "மொத்த தொகை"), if (interest != null && p != null) formatMoney(p + interest) else "—")
                Spacer(Modifier.height(4.dp))
                Text(
                    tr("Formula: P × R × T ÷ 100", "சூத்திரம்: P × R × T ÷ 100"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CompoundInterestTool(tool: ToolDef, navigator: AppNavigator) {
    var principal by rememberSaveable { mutableStateOf("10000") }
    var rate by rememberSaveable { mutableStateOf("8") }
    var years by rememberSaveable { mutableStateOf("5") }
    var frequency by rememberSaveable { mutableIntStateOf(1) }
    val frequencies = listOf(1 to tr("Yearly", "ஆண்டு"), 2 to tr("Half-yearly", "அரை ஆண்டு"), 4 to tr("Quarterly", "காலாண்டு"), 12 to tr("Monthly", "மாதம்"))
    val p = principal.toDoubleOrNull()
    val r = rate.toDoubleOrNull()
    val t = years.toDoubleOrNull()
    val interest = if (p != null && r != null && t != null && p >= 0 && r >= 0 && t >= 0) {
        runCatching { Finance.compoundInterest(p, r, t, frequency) }.getOrNull()
    } else null

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                NumericField(value = principal, onValueChange = { principal = it }, label = tr("Principal (₹)", "அசல் (₹)"))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericField(value = rate, onValueChange = { rate = it }, label = tr("Rate % per year", "ஆண்டு வட்டி %"), modifier = Modifier.weight(1f))
                    NumericField(value = years, onValueChange = { years = it }, label = tr("Years", "ஆண்டுகள்"), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Text(tr("Compounding frequency", "கூட்டு அதிர்வெண்"), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    frequencies.forEach { (value, label) ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (frequency == value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { frequency = value }
                        ) {
                            Text(
                                label,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                color = if (frequency == value) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                LabelValueRow(tr("Compound interest", "கூட்டு வட்டி"), interest?.let { formatMoney(it) } ?: "—")
                LabelValueRow(tr("Maturity amount", "முதிர்வு தொகை"), if (interest != null && p != null) formatMoney(p + interest) else "—")
                Spacer(Modifier.height(4.dp))
                Text(
                    tr(
                        "Formula: P × (1 + R ÷ n)^(nT) − P",
                        "சூத்திரம்: P × (1 + R ÷ n)^(nT) − P"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun GstTool(tool: ToolDef, navigator: AppNavigator) {
    var amount by rememberSaveable { mutableStateOf("1000") }
    var rate by rememberSaveable { mutableStateOf("18") }
    var inclusive by rememberSaveable { mutableStateOf(false) }
    val a = amount.toDoubleOrNull()
    val r = rate.toDoubleOrNull()
    val gst = if (a != null && r != null && a >= 0 && r >= 0) Finance.gst(a, r, inclusive) else null

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                NumericField(value = amount, onValueChange = { amount = it }, label = tr("Amount (₹)", "தொகை (₹)"))
                Spacer(Modifier.height(8.dp))
                NumericField(value = rate, onValueChange = { rate = it }, label = tr("GST rate %", "GST விகிதம் %"))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 12, 18, 28).forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (rate == preset.toString()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { rate = preset.toString() }
                        ) {
                            Text(
                                "$preset%",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                color = if (rate == preset.toString()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Checkbox(checked = inclusive, onCheckedChange = { inclusive = it })
                    Text(tr("Amount already includes GST", "தொகையில் GST ஏற்கனவே அடங்கும்"), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                LabelValueRow(tr("Base amount", "அடிப்படை தொகை"), gst?.let { formatMoney(it.first) } ?: "—")
                LabelValueRow(tr("GST", "GST"), gst?.let { formatMoney(it.second) } ?: "—")
                LabelValueRow(tr("Total", "மொத்தம்"), gst?.let { formatMoney(it.first + it.second) } ?: "—")
            }
        }
    }
}

@Composable
fun DiscountTool(tool: ToolDef, navigator: AppNavigator) {
    var price by rememberSaveable { mutableStateOf("1000") }
    var discount by rememberSaveable { mutableStateOf("20") }
    val p = price.toDoubleOrNull()
    val d = discount.toDoubleOrNull()
    val result = if (p != null && d != null && p >= 0 && d in 0.0..100.0) Finance.discount(p, d) else null

    ToolScaffold(tool, navigator) {
        HubCard {
            Column {
                NumericField(value = price, onValueChange = { price = it }, label = tr("Original price (₹)", "அசல் விலை (₹)"))
                Spacer(Modifier.height(8.dp))
                NumericField(value = discount, onValueChange = { discount = it }, label = tr("Discount %", "தள்ளுபடி %"))
            }
        }
        Spacer(Modifier.height(12.dp))
        HubCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
            Column {
                Text(tr("Final price", "இறுதி விலை"), style = MaterialTheme.typography.labelLarge)
                Text(
                    result?.let { formatMoney(it.first) } ?: "—",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                LabelValueRow(tr("You save", "நீங்கள் சேமிப்பது"), result?.let { formatMoney(it.second) } ?: "—")
                if (p != null && d != null && (d < 0 || d > 100)) {
                    Text(tr("Discount must be between 0 and 100.", "தள்ளுபடி 0 முதல் 100 வரை இருக்க வேண்டும்."), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
