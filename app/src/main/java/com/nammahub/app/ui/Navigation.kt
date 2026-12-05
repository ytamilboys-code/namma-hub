package com.nammahub.app.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf

/** All destinations. A small hand-written navigator keeps routing explicit and offline. */
sealed interface Screen {
    data object Splash : Screen
    data object Home : Screen
    data object Tools : Screen
    data class Tool(val id: String) : Screen
    data object Learn : Screen
    data class Quiz(val category: String?) : Screen
    data object Facts : Screen
    data object Rewards : Screen
    data object Entertainment : Screen
    data object Gallery : Screen
    data object Services : Screen
    data class BusinessDetail(val id: String) : Screen
    data object Community : Screen
    data object Productivity : Screen
    data object Notes : Screen
    data class NoteEditor(val noteId: Long) : Screen
    data object Tasks : Screen
    data class TaskEditor(val taskId: Long, val planner: Boolean = false) : Screen
    data object Planner : Screen
    data object Expenses : Screen
    data object Shopping : Screen
    data object Favorites : Screen
    data object History : Screen
    data object Profile : Screen
    data object EditProfile : Screen
    data object Settings : Screen
    data object Notifications : Screen
    data object About : Screen
    data class Legal(val kind: String) : Screen
    data object Feedback : Screen
}

@Stable
class AppNavigator(initial: Screen = Screen.Home) {
    val stack = mutableStateListOf(initial)
    val current: Screen get() = stack.last()
    val canGoBack: Boolean get() = stack.size > 1

    fun go(screen: Screen) {
        stack.add(screen)
    }

    fun back(): Boolean {
        if (stack.size <= 1) return false
        stack.removeAt(stack.lastIndex)
        return true
    }

    fun tab(screen: Screen) {
        stack.clear()
        stack.add(screen)
    }

    fun replace(screen: Screen) {
        if (stack.isEmpty()) stack.add(screen) else stack[stack.lastIndex] = screen
    }
}

enum class ToolGroup(val en: String, val ta: String) {
    EVERYDAY("Everyday", "தினசரி"),
    CONVERTERS("Converters", "மாற்றிகள்"),
    FINANCE("Finance", "நிதி"),
    FILES("Files & QR", "கோப்பு & QR"),
    PRODUCTIVITY("Focus", "கவனம்")
}

data class ToolDef(
    val id: String,
    val emoji: String,
    val titleEn: String,
    val titleTa: String,
    val descEn: String,
    val descTa: String,
    val group: ToolGroup,
    val offline: Boolean = true
)

object ToolCatalog {
    val all = listOf(
        ToolDef("calculator", "🧮", "Calculator", "கணக்கிடு", "Basic arithmetic with expression history", "அடிப்படை கணக்கீடு", ToolGroup.EVERYDAY),
        ToolDef("scientific", "📐", "Scientific Calculator", "அறிவியல் கணக்கிடு", "Powers, roots, trigonometry and logs", "அடுக்கு, மூலம், முக்கோணவியல்", ToolGroup.EVERYDAY),
        ToolDef("age", "🎂", "Age Calculator", "வயது கணக்கிடு", "Exact age, total days and next birthday", "துல்லிய வயது, நாட்கள், அடுத்த பிறந்தநாள்", ToolGroup.EVERYDAY),
        ToolDef("date", "📅", "Date Calculator", "தேதி கணக்கிடு", "Days between dates and date arithmetic", "தேதிகளுக்கு இடையே நாட்கள்", ToolGroup.EVERYDAY),
        ToolDef("percentage", "％", "Percentage Calculator", "சதவீத கணக்கிடு", "Percent of, change and increase/decrease", "சதவீதம், மாற்றம்", ToolGroup.EVERYDAY),
        ToolDef("unit", "🔄", "Unit Converter", "அலகு மாற்றி", "Length, weight, area and temperature", "நீளம், எடை, பரப்பு, வெப்பநிலை", ToolGroup.CONVERTERS),
        ToolDef("length", "📏", "Length Converter", "நீள மாற்றி", "mm, cm, m, km, inch, foot, mile", "மி.மீ முதல் மைல் வரை", ToolGroup.CONVERTERS),
        ToolDef("weight", "⚖️", "Weight Converter", "எடை மாற்றி", "mg, g, kg, tonne, ounce, pound", "மி.கி முதல் பவுண்டு வரை", ToolGroup.CONVERTERS),
        ToolDef("temperature", "🌡️", "Temperature Converter", "வெப்பநிலை மாற்றி", "Celsius, Fahrenheit and Kelvin", "செல்சியஸ், பாரன்ஹீட், கெல்வின்", ToolGroup.CONVERTERS),
        ToolDef("area", "⬜", "Area Converter", "பரப்பளவு மாற்றி", "Sq ft, sq m, sq yard, acre, hectare", "சதுர அடி முதல் ஹெக்டேர் வரை", ToolGroup.CONVERTERS),
        ToolDef("land", "🏞️", "Land Calculator", "நில அளவு கணக்கிடு", "Tamil Nadu land units in one place", "தமிழ்நாடு நில அலகுகள்", ToolGroup.CONVERTERS),
        ToolDef("cent", "📐", "Cent to Sq Ft", "சென்ட் → சதுர அடி", "1 cent = 435.6 square feet", "1 சென்ட் = 435.6 சதுர அடி", ToolGroup.CONVERTERS),
        ToolDef("acre", "🌾", "Acre to Cent", "ஏக்கர் → சென்ட்", "1 acre = 100 cent", "1 ஏக்கர் = 100 சென்ட்", ToolGroup.CONVERTERS),
        ToolDef("ground", "🧱", "Ground Converter", "கிரவுண்ட் மாற்றி", "1 ground = 2,400 square feet", "1 கிரவுண்ட் = 2,400 சதுர அடி", ToolGroup.CONVERTERS),
        ToolDef("currency", "💱", "Currency Calculator", "நாணய மாற்றி", "Convert with rates you enter yourself", "நீங்கள் உள்ளிடும் விகிதங்களுடன்", ToolGroup.CONVERTERS),
        ToolDef("emi", "🏦", "EMI Calculator", "EMI கணக்கிடு", "Monthly EMI, interest and total payment", "மாத EMI, வட்டி, மொத்தம்", ToolGroup.FINANCE),
        ToolDef("simple", "📈", "Simple Interest", "தனி வட்டி", "Principal, rate and time", "அசல், விகிதம், காலம்", ToolGroup.FINANCE),
        ToolDef("compound", "📊", "Compound Interest", "கூட்டு வட்டி", "Compounding per year, quarter or month", "ஆண்டு, காலாண்டு, மாதம்", ToolGroup.FINANCE),
        ToolDef("gst", "🧾", "GST Calculator", "GST கணக்கிடு", "Add or remove GST at any rate", "GST சேர் அல்லது நீக்கு", ToolGroup.FINANCE),
        ToolDef("discount", "🏷️", "Discount Calculator", "தள்ளுபடி கணக்கிடு", "Final price and money saved", "இறுதி விலை மற்றும் சேமிப்பு", ToolGroup.FINANCE),
        ToolDef("qr-generator", "🔳", "QR Code Generator", "QR குறியீடு உருவாக்கு", "Create and share QR codes offline", "இணையம் இல்லாமல் QR உருவாக்கு", ToolGroup.FILES),
        ToolDef("qr-scanner", "📷", "QR Code Scanner", "QR குறியீடு ஸ்கேன்", "Scan QR codes with the camera", "கேமராவால் QR ஸ்கேன்", ToolGroup.FILES),
        ToolDef("barcode-scanner", "🏷️", "Barcode Scanner", "பார்கோடு ஸ்கேன்", "Read product barcodes offline", "தயாரிப்பு பார்கோடு படிக்க", ToolGroup.FILES),
        ToolDef("pdf-viewer", "📄", "PDF Viewer", "PDF பார்வை", "Open local PDFs and read page by page", "உள்ளூர் PDF பக்க வாரியாக", ToolGroup.FILES),
        ToolDef("pdf-tools", "🖨️", "PDF Tools", "PDF கருவிகள்", "Render PDF pages to images and share", "PDF பக்கத்தை படமாக மாற்று", ToolGroup.FILES),
        ToolDef("image-compressor", "🖼️", "Image Compressor", "படம் சுருக்கு", "Reduce image size while keeping quality", "தரத்துடன் பட அளவைக் குறை", ToolGroup.FILES),
        ToolDef("notes", "📝", "Notes", "குறிப்புகள்", "Write, pin, archive and search notes", "எழுது, பொருத்து, காப்பகம்", ToolGroup.PRODUCTIVITY),
        ToolDef("todo", "✅", "To-do List", "செயல்பட்டியல்", "Tasks with due dates and reminders", "காலக்கெடு மற்றும் நினைவூட்டல்", ToolGroup.PRODUCTIVITY),
        ToolDef("stopwatch", "⏱️", "Stopwatch", "ஸ்டாப்வாட்ச்", "Precise timing with lap records", "துல்லிய நேரம், லேப் பதிவு", ToolGroup.PRODUCTIVITY),
        ToolDef("timer", "⏳", "Timer", "டைமர்", "Countdown timer with an alert", "எண்ணிக்கை நேரம், அறிவிப்பு", ToolGroup.PRODUCTIVITY)
    )

    fun byId(id: String): ToolDef? = all.firstOrNull { it.id == id }

    fun search(query: String): List<ToolDef> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter {
            it.titleEn.lowercase().contains(q) || it.titleTa.contains(q) ||
                it.descEn.lowercase().contains(q) || it.descTa.contains(q)
        }
    }
}
