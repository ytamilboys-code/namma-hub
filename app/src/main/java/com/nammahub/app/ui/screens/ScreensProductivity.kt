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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammahub.app.NammaHubApp
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.core.DateCalc
import com.nammahub.app.core.Language
import com.nammahub.app.core.formatMoney
import com.nammahub.app.data.db.ExpenseRecord
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.data.db.Note
import com.nammahub.app.data.db.ShoppingItem
import com.nammahub.app.data.db.Task
import com.nammahub.app.ui.pick
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.EmptyState
import com.nammahub.app.ui.GradientTopBar
import com.nammahub.app.ui.HubCard
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.NumericField
import com.nammahub.app.ui.PrimaryButton
import com.nammahub.app.ui.Screen
import com.nammahub.app.ui.SectionTitle
import com.nammahub.app.ui.rememberToast
import com.nammahub.app.ui.tr
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun ProductivityScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    Column(Modifier.fillMaxSize()) {
        GradientTopBar(title = language.pick("Productivity", "உற்பத்தித்திறன்"))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { HubCard(onClick = { navigator.go(Screen.Notes) }) { Text(language.pick("📝  Notes", "📝  குறிப்புகள்")) } }
            item { HubCard(onClick = { navigator.go(Screen.Tasks) }) { Text(language.pick("✅  Tasks", "✅  பணிகள்")) } }
            item { HubCard(onClick = { navigator.go(Screen.Planner) }) { Text(language.pick("📅  Planner", "📅  திட்டமிடல்")) } }
            item { HubCard(onClick = { navigator.go(Screen.Expenses) }) { Text(language.pick("💰  Expenses", "💰  செலவுகள்")) } }
            item { HubCard(onClick = { navigator.go(Screen.Shopping) }) { Text(language.pick("🛒  Shopping list", "🛒  கடைப்பட்டியல்")) } }
        }
    }
}

// ---------------------------------------------------------------------------- notes

@Composable
fun NotesScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val notes by graph.notes.observe(user.id).collectAsState(initial = emptyList<Note>())
    var query by rememberSaveable { mutableStateOf("") }
    var showArchived by rememberSaveable { mutableStateOf(false) }
    val archived by graph.notes.observeArchived(user.id).collectAsState(initial = emptyList<Note>())
    val list = (if (showArchived) archived else notes).filter {
        query.isBlank() || it.title.contains(query, true) || it.body.contains(query, true)
    }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("My notes", "எனது குறிப்புகள்"),
            subtitle = language.pick("${notes.size} active · saved on this device", "${notes.size} செயலில் · இந்த சாதனத்தில்"),
            onBack = { navigator.back() },
            actions = {
                TextButton(onClick = { showArchived = !showArchived }) {
                    Text(if (showArchived) language.pick("Active", "செயலில்") else language.pick("Archive", "காப்பகம்"), color = Color.White)
                }
            }
        )
        Column(Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(language.pick("Search notes", "குறிப்புகளைத் தேடு")) },
                leadingIcon = { Text("🔎") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            PrimaryButton(text = language.pick("+ New note", "+ புதிய குறிப்பு"), onClick = { navigator.go(Screen.NoteEditor(0L)) })
            Spacer(Modifier.height(8.dp))
        }
        if (list.isEmpty()) {
            EmptyState("📝", "No notes here", "இங்கே குறிப்புகள் இல்லை", "Tap New note to write your first note.", "முதல் குறிப்பை எழுத 'புதிய குறிப்பு' தட்டுங்கள்.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.id }) { note ->
                    HubCard(onClick = { navigator.go(Screen.NoteEditor(note.id)) }) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (note.pinned) Text("📌", fontSize = 14.sp)
                                Text(
                                    note.title.ifBlank { language.pick("Untitled", "தலைப்பில்லா") },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(DateCalc.displayDate(note.updatedAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (note.body.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(note.body, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row {
                                TextButton(onClick = { scope.launch { graph.notes.togglePin(note) } }) {
                                    Text(if (note.pinned) language.pick("Unpin", "அடக்கு") else language.pick("Pin", "பொருத்து"))
                                }
                                TextButton(onClick = { scope.launch { graph.notes.setArchived(note.id, !note.archived) } }) {
                                    Text(if (note.archived) language.pick("Restore", "மீட்டமை") else language.pick("Archive", "காப்பகம்"))
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { scope.launch { graph.notes.delete(note.id) } }) { Text(language.pick("Delete", "நீக்கு"), color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteEditorScreen(user: LocalUser, navigator: AppNavigator, noteId: Long) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    var title by rememberSaveable(noteId) { mutableStateOf("") }
    var body by rememberSaveable(noteId) { mutableStateOf("") }
    var pinned by rememberSaveable(noteId) { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(noteId == 0L) }

    LaunchedEffect(noteId) {
        if (noteId != 0L) {
            graph.notes.byId(noteId)?.let {
                title = it.title
                body = it.body
                pinned = it.pinned
            }
        }
        loaded = true
    }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = if (noteId == 0L) language.pick("New note", "புதிய குறிப்பு") else language.pick("Edit note", "குறிப்பைத் திருத்து"),
            onBack = { navigator.back() },
            actions = {
                TextButton(onClick = { pinned = !pinned }) { Text(if (pinned) "📌" else "📍", color = Color.White) }
            }
        )
        if (!loaded) {
            Text(language.pick("Loading…", "ஏற்றுகிறது…"), modifier = Modifier.padding(16.dp))
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(language.pick("Title", "தலைப்பு")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(language.pick("Write something…", "ஏதாவது எழுதுங்கள்…")) },
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = language.pick("Save note", "குறிப்பைச் சேமி"),
                    enabled = title.isNotBlank() || body.isNotBlank(),
                    onClick = {
                        scope.launch {
                            graph.notes.save(
                                Note(
                                    id = noteId,
                                    userId = user.id,
                                    title = title.trim(),
                                    body = body.trim(),
                                    pinned = pinned
                                )
                            )
                            toast(language.pick("Note saved", "குறிப்பு சேமிக்கப்பட்டது"))
                            navigator.back()
                        }
                    }
                )
                if (noteId != 0L) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = {
                        scope.launch {
                            graph.notes.delete(noteId)
                            navigator.back()
                        }
                    }) { Text(language.pick("Delete this note", "இந்தக் குறிப்பை நீக்கு"), color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------- tasks

private val taskCategories = listOf("task", "planner")
private val priorities = listOf("normal", "high", "low")

@Composable
fun TasksScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val tasks by graph.tasks.observe(user.id).collectAsState(initial = emptyList<Task>())
    var showDone by rememberSaveable { mutableStateOf(true) }
    val visible = tasks.filter { showDone || !it.done }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Tasks", "பணிகள்"),
            subtitle = language.pick("${tasks.count { !it.done }} pending", "${tasks.count { !it.done }} மீதம்"),
            onBack = { navigator.back() },
            actions = {
                TextButton(onClick = { showDone = !showDone }) {
                    Text(if (showDone) language.pick("Hide done", "முடிந்தவை மறை") else language.pick("Show done", "முடிந்தவை காட்டு"), color = Color.White)
                }
            }
        )
        Column(Modifier.padding(16.dp)) {
            PrimaryButton(text = language.pick("+ New task", "+ புதிய பணி"), onClick = { navigator.go(Screen.TaskEditor(0L)) })
            Spacer(Modifier.height(8.dp))
        }
        if (visible.isEmpty()) {
            EmptyState("✅", "No tasks", "பணிகள் இல்லை", "Add a task with an optional reminder.", "விருப்ப நினைவூட்டலுடன் பணியைச் சேர்க்கவும்.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visible, key = { it.id }) { task ->
                    HubCard {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (task.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { scope.launch { graph.tasks.setDone(task, !task.done) } }
                                ) {
                                    Text(
                                        if (task.done) "✓" else "○",
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        color = if (task.done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f).clickable { navigator.go(Screen.TaskEditor(task.id)) }) {
                                    Text(
                                        task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        textDecoration = if (task.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                    )
                                    val meta = buildList {
                                        task.dueAt?.let { add(language.pick("Due ", "காலக்கெடு ") + DateCalc.displayDate(it)) }
                                        task.reminderAt?.let { add("🔔 " + DateCalc.displayDateTime(it)) }
                                        if (task.priority != "normal") add(task.priority)
                                    }.joinToString(" · ")
                                    if (meta.isNotBlank()) {
                                        Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                TextButton(onClick = { scope.launch { graph.tasks.delete(task) } }) { Text("✕", color = MaterialTheme.colorScheme.error) }
                            }
                            if (task.notes.isNotBlank()) {
                                Text(task.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 42.dp, top = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlannerScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val now = System.currentTimeMillis()
    val start = DateCalc.dayStart(now)
    val end = start + 24L * 60 * 60 * 1000 - 1
    val tasks by graph.tasks.observeBetween(user.id, start, end).collectAsState(initial = emptyList<Task>())

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Daily planner", "தினசரி திட்டம்"),
            subtitle = DateCalc.displayDate(now),
            onBack = { navigator.back() }
        )
        Column(Modifier.padding(16.dp)) {
            PrimaryButton(text = language.pick("+ Plan something today", "+ இன்றைக்கு திட்டமிடு"), onClick = { navigator.go(Screen.TaskEditor(0L, planner = true)) })
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("☀️", fontSize = 22.sp)
                Spacer(Modifier.width(8.dp))
                Text(language.pick("${tasks.size} planned · ${tasks.count { it.done }} done", "${tasks.size} திட்டம் · ${tasks.count { it.done }} முடிந்தது"), style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))
        }
        if (tasks.isEmpty()) {
            EmptyState("📅", "Nothing planned", "இன்று திட்டம் இல்லை", "Use the button above to add a task for today.", "இன்றைக்கு பணி சேர்க்க மேலே உள்ள பொத்தானைப் பயன்படுத்துங்கள்.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    HubCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (task.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { scope.launch { graph.tasks.setDone(task, !task.done) } }
                            ) {
                                Text(
                                    if (task.done) "✓" else "○",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    color = if (task.done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                task.title,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                                textDecoration = if (task.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                            )
                            Text(task.priority, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskEditorScreen(user: LocalUser, navigator: AppNavigator, taskId: Long, planner: Boolean = false) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    var title by rememberSaveable(taskId) { mutableStateOf("") }
    var notes by rememberSaveable(taskId) { mutableStateOf("") }
    var dueAt by rememberSaveable(taskId) { mutableStateOf<Long?>(null) }
    var reminderAt by rememberSaveable(taskId) { mutableStateOf<Long?>(null) }
    var priority by rememberSaveable(taskId) { mutableStateOf("normal") }
    var done by rememberSaveable(taskId) { mutableStateOf(false) }
    var category by rememberSaveable(taskId) { mutableStateOf(if (planner) "planner" else "task") }
    var loaded by remember { mutableStateOf(taskId == 0L) }
    var showDuePicker by remember { mutableStateOf(false) }
    var showReminderPicker by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) {
        if (planner) dueAt = DateCalc.dayStart(System.currentTimeMillis())
        if (taskId != 0L) {
            graph.tasks.byId(taskId)?.let {
                title = it.title
                notes = it.notes
                dueAt = it.dueAt
                reminderAt = it.reminderAt
                priority = it.priority
                done = it.done
                category = it.category
            }
        }
        loaded = true
    }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = if (taskId == 0L) language.pick("New task", "புதிய பணி") else language.pick("Edit task", "பணியைத் திருத்து"),
            onBack = { navigator.back() }
        )
        if (!loaded) {
            Text(language.pick("Loading…", "ஏற்றுகிறது…"), modifier = Modifier.padding(16.dp))
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text(language.pick("Task title", "பணி தலைப்பு")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(language.pick("Notes (optional)", "குறிப்புகள் (விருப்பம்)")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(language.pick("Priority", "முன்னுரிமை"), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    priorities.forEach { value ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (priority == value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { priority = value }
                        ) {
                            Text(
                                value.replaceFirstChar { it.uppercase() },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                color = if (priority == value) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                HubCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(language.pick("Due date", "காலக்கெடு"), modifier = Modifier.weight(1f))
                            TextButton(onClick = { showDuePicker = true }) {
                                Text(dueAt?.let { DateCalc.displayDate(it) } ?: language.pick("Choose", "தேர்ந்தெடு"))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(language.pick("Reminder", "நினைவூட்டல்"), modifier = Modifier.weight(1f))
                            TextButton(onClick = { showReminderPicker = true }) {
                                Text(reminderAt?.let { DateCalc.displayDateTime(it) } ?: language.pick("Choose", "தேர்ந்தெடு"))
                            }
                        }
                        if (dueAt != null || reminderAt != null) {
                            TextButton(onClick = { dueAt = null; reminderAt = null }) { Text(language.pick("Clear dates", "தேதிகளை அழி")) }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = language.pick("Save task", "பணியைச் சேமி"),
                    enabled = title.isNotBlank(),
                    onClick = {
                        scope.launch {
                            graph.tasks.save(
                                Task(
                                    id = taskId,
                                    userId = user.id,
                                    title = title.trim(),
                                    notes = notes.trim(),
                                    dueAt = dueAt,
                                    reminderAt = reminderAt,
                                    done = done,
                                    priority = priority,
                                    category = category
                                )
                            )
                            toast(language.pick("Task saved", "பணி சேமிக்கப்பட்டது"))
                            navigator.back()
                        }
                    }
                )
                if (taskId != 0L) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = {
                        scope.launch {
                            graph.tasks.byId(taskId)?.let { graph.tasks.delete(it) }
                            navigator.back()
                        }
                    }) { Text(language.pick("Delete this task", "இந்தப் பணியை நீக்கு"), color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }

    if (showDuePicker) {
        DatePickerSheet(
            initial = dueAt,
            onDismiss = { showDuePicker = false },
            onPick = { picked ->
                dueAt = picked
                showDuePicker = false
            }
        )
    }
    if (showReminderPicker) {
        DatePickerSheet(
            initial = reminderAt ?: dueAt,
            onDismiss = { showReminderPicker = false },
            onPick = { picked ->
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = picked
                    set(Calendar.HOUR_OF_DAY, 9)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                }
                reminderAt = calendar.timeInMillis
                showReminderPicker = false
            }
        )
    }
}

@Composable
private fun DatePickerSheet(initial: Long?, onDismiss: () -> Unit, onPick: (Long) -> Unit) {
    val language = LocalLanguage.current
    val state = rememberDatePickerState(initialSelectedDateMillis = initial)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let(onPick) },
                enabled = state.selectedDateMillis != null
            ) { Text(language.pick("Select", "தேர்ந்தெடு")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(language.pick("Cancel", "ரத்து")) } }
    ) {
        DatePicker(state = state)
    }
}

// ---------------------------------------------------------------------------- expenses

@Composable
fun ExpensesScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val toast = rememberToast()
    val expenses by graph.expenses.observe(user.id).collectAsState(initial = emptyList<ExpenseRecord>())
    val monthPrefix = DateCalc.dayKey().take(7)
    val monthTotal by graph.expenses.observeMonthTotal(user.id, monthPrefix).collectAsState(initial = 0.0)
    val todayTotal by produceTodayTotal(user.id)
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("food") }
    var note by rememberSaveable { mutableStateOf("") }
    val categories = listOf("food", "travel", "bills", "shopping", "health", "other")

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Expense tracker", "செலவு கண்காணிப்பு"),
            subtitle = language.pick("Saved only on this device", "இந்த சாதனத்தில் மட்டும்"),
            onBack = { navigator.back() }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubCard(modifier = Modifier.weight(1f)) {
                        Column {
                            Text(formatMoney(monthTotal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(language.pick("This month", "இந்த மாதம்"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HubCard(modifier = Modifier.weight(1f)) {
                        Column {
                            Text(formatMoney(todayTotal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(language.pick("Today", "இன்று"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                HubCard {
                    Column {
                        Text(language.pick("Add an expense", "செலவைச் சேர்"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        NumericField(value = amount, onValueChange = { amount = it }, label = language.pick("Amount (₹)", "தொகை (₹)"))
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { value ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (value == category) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { category = value }
                                ) {
                                    Text(
                                        value.replaceFirstChar { it.uppercase() },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        color = if (value == category) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(80) },
                            label = { Text(language.pick("Note (optional)", "குறிப்பு (விருப்பம்)")) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(
                            text = language.pick("Add expense", "செலவைச் சேர்"),
                            enabled = amount.toDoubleOrNull() != null && amount.toDouble() > 0,
                            onClick = {
                                val value = amount.toDoubleOrNull() ?: return@PrimaryButton
                                scope.launch {
                                    graph.expenses.add(
                                        ExpenseRecord(
                                            userId = user.id,
                                            amount = value,
                                            category = category,
                                            note = note.trim(),
                                            dayKey = DateCalc.dayKey()
                                        )
                                    )
                                    amount = ""
                                    note = ""
                                    toast(language.pick("Expense added", "செலவு சேர்க்கப்பட்டது"))
                                }
                            }
                        )
                    }
                }
            }
            if (expenses.isEmpty()) {
                item { EmptyState("💰", "No expenses yet", "இன்னும் செலவுகள் இல்லை") }
            } else {
                item { SectionTitle(language.pick("Recent expenses", "சமீபத்திய செலவுகள்")) }
                items(expenses, key = { it.id }) { expense ->
                    HubCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                when (expense.category) {
                                    "food" -> "🍛"
                                    "travel" -> "🚌"
                                    "bills" -> "💡"
                                    "shopping" -> "🛍️"
                                    "health" -> "💊"
                                    else -> "🧾"
                                },
                                fontSize = 22.sp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(formatMoney(expense.amount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${expense.category.replaceFirstChar { it.uppercase() }}${if (expense.note.isBlank()) "" else " · ${expense.note}"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(DateCalc.displayDate(expense.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            TextButton(onClick = { scope.launch { graph.expenses.delete(expense.id) } }) { Text("✕", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
            item {
                InfoBanner(language.pick("Expense data is stored locally and is included in the JSON backup export.", "செலவு தரவு இந்த சாதனத்தில் சேமிக்கப்படும்; JSON காப்புப்பிரதியில் அடங்கும்."), emoji = "🔒")
            }
        }
    }
}

@Composable
private fun produceTodayTotal(userId: Long): androidx.compose.runtime.State<Double> {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    return androidx.compose.runtime.produceState(initialValue = 0.0, userId, DateCalc.dayKey()) {
        value = graph.expenses.totalOnDay(userId, DateCalc.dayKey())
    }
}

// ---------------------------------------------------------------------------- shopping

@Composable
fun ShoppingScreen(user: LocalUser, navigator: AppNavigator) {
    val language = LocalLanguage.current
    val context = LocalContext.current
    val graph = (context.applicationContext as NammaHubApp).graph
    val scope = rememberCoroutineScope()
    val items by graph.shopping.observe(user.id).collectAsState(initial = emptyList<ShoppingItem>())
    var name by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Shopping list", "கடை பட்டியல்"),
            subtitle = language.pick("${items.count { !it.bought }} to buy", "${items.count { !it.bought }} வாங்க வேண்டும்"),
            onBack = { navigator.back() },
            actions = {
                if (items.any { it.bought }) {
                    TextButton(onClick = { scope.launch { graph.shopping.clearBought() } }) {
                        Text(language.pick("Clear bought", "வாங்கியவை அழி"), color = Color.White)
                    }
                }
            }
        )
        Column(Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                placeholder = { Text(language.pick("Item name", "பொருள் பெயர்")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it.take(20) },
                placeholder = { Text(language.pick("Quantity (optional)", "அளவு (விருப்பம்)")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = language.pick("Add item", "பொருளைச் சேர்"),
                enabled = name.isNotBlank(),
                onClick = {
                    scope.launch {
                        graph.shopping.add(ShoppingItem(userId = user.id, name = name.trim(), quantity = quantity.trim()))
                        name = ""
                        quantity = ""
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
        }
        if (items.isEmpty()) {
            EmptyState("🛒", "Shopping list is empty", "கடை பட்டியல் காலியாக உள்ளது")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    HubCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (item.bought) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { scope.launch { graph.shopping.setBought(item.id, !item.bought) } }
                            ) {
                                Text(
                                    if (item.bought) "✓" else "○",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    color = if (item.bought) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textDecoration = if (item.bought) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                )
                                if (item.quantity.isNotBlank()) {
                                    Text(item.quantity, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            TextButton(onClick = { scope.launch { graph.shopping.delete(item.id) } }) { Text("✕", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }
}
