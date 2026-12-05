package com.nammahub.app.ui.auth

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammahub.app.core.BrandBlue
import com.nammahub.app.core.BrandCyan
import com.nammahub.app.core.BrandGradient
import com.nammahub.app.core.BrandPurple
import com.nammahub.app.core.Language
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.core.SecurityQuestions
import com.nammahub.app.core.text
import com.nammahub.app.data.AuthError
import com.nammahub.app.data.AuthOutcome
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.ui.pick
import com.nammahub.app.ui.GradientTopBar
import com.nammahub.app.ui.HubLogo
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.PrimaryButton
import com.nammahub.app.ui.SecondaryButton
import com.nammahub.app.ui.SimpleDropdown
import com.nammahub.app.ui.tr
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun authError(error: AuthError): Pair<String, String> = when (error) {
    AuthError.INVALID_NAME -> Pair("Enter a name between 2 and 40 characters.", "2 முதல் 40 எழுத்துகள் வரை பெயரை உள்ளிடவும்.")
    AuthError.INVALID_PHONE -> Pair("Enter a valid 10-digit Indian mobile number.", "சரியான 10 இலக்க இந்திய மொபைல் எண்ணை உள்ளிடவும்.")
    AuthError.INVALID_PIN -> Pair("The PIN must be exactly 4 digits.", "PIN சரியாக 4 இலக்கங்களாக இருக்க வேண்டும்.")
    AuthError.PIN_MISMATCH -> Pair("The two PINs do not match.", "இரு PIN-களும் பொருந்தவில்லை.")
    AuthError.INVALID_ANSWER -> Pair("Enter a security answer of at least 2 characters.", "குறைந்தது 2 எழுத்துகள் கொண்ட பாதுகாப்பு பதிலை உள்ளிடவும்.")
    AuthError.ALREADY_REGISTERED -> Pair("A local profile already exists on this device.", "இந்த சாதனத்தில் ஏற்கனவே ஒரு உள்ளூர் சுயவிவரம் உள்ளது.")
    AuthError.WRONG_CREDENTIALS -> Pair("The phone number or PIN is incorrect.", "மொபைல் எண் அல்லது PIN தவறானது.")
    AuthError.PROFILE_EXISTS -> Pair("A profile already exists. Please log in instead.", "ஏற்கனவே சுயவிவரம் உள்ளது. உள்நுழையவும்.")
    AuthError.PHONE_UNAVAILABLE -> Pair(
        "The secure phone data is unavailable. Use your PIN, or reset the local profile.",
        "பாதுகாப்பான மொபைல் தரவு கிடைக்கவில்லை. PIN பயன்படுத்தவும் அல்லது உள்ளூர் சுயவிவரத்தை மீட்டமைக்கவும்."
    )
}

@Composable
fun SplashScreen() {
    val language = LocalLanguage.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HubLogo(modifier = Modifier.size(132.dp))
            Spacer(Modifier.height(22.dp))
            Text(
                "NAMMA HUB",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                language.pick("Everything You Need in One App.", "உங்களுக்குத் தேவையான அனைத்தும் ஒரே ஆப்பில்."),
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            Spacer(Modifier.height(38.dp))
            CircularProgressIndicator(color = BrandCyan, strokeWidth = 3.dp)
        }
        Text(
            language.pick("Offline-first · Tamil & English", "இணையம் தேவையில்லை · தமிழ் & ஆங்கிலம்"),
            color = Color.White.copy(alpha = 0.55f),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 26.dp)
        )
    }
}

@Composable
fun WelcomeScreen(
    hasProfile: Boolean,
    onRegister: () -> Unit,
    onLogin: () -> Unit,
    onGuest: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val language = LocalLanguage.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.clickable { onToggleLanguage() }
                ) {
                    Text(
                        if (language == Language.TA) "English" else "தமிழ்",
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(Modifier.height(26.dp))
            HubLogo(modifier = Modifier.size(132.dp))
            Spacer(Modifier.height(18.dp))
            Text(
                "NAMMA HUB",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                language.pick("Everything You Need in One App.", "உங்களுக்குத் தேவையான அனைத்தும் ஒரே ஆப்பில்."),
                color = Color.White.copy(alpha = 0.88f),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(26.dp))
                    .padding(20.dp)
            ) {
                Text(
                    language.pick("Your daily all-in-one app", "உங்கள் தினசரி ஆல்-இன்-ஒன் ஆப்"),
                    style = MaterialTheme.typography.titleLarge,
                    color = BrandBlue
                )
                Spacer(Modifier.height(12.dp))
                listOf(
                    Triple("🧰", "30+ working tools", "30+ பயனுள்ள கருவிகள்"),
                    Triple("📚", "Tamil & English learning", "தமிழ் & ஆங்கில கற்றல்"),
                    Triple("⭐", "Local points & rewards", "உள்ளூர் புள்ளிகள் & வெகுமதிகள்"),
                    Triple("🏪", "Local services directory", "உள்ளூர் சேவை அடைவு"),
                    Triple("🔒", "Works offline, private by default", "இணையம் இல்லாமல், தனியுரிமையுடன்")
                ).forEach { (emoji, en, ta) ->
                    Row(
                        modifier = Modifier.padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(emoji, fontSize = 19.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(language.pick(en, ta), style = MaterialTheme.typography.bodyMedium, color = Color(0xFF334155))
                    }
                }
                Spacer(Modifier.height(18.dp))
                if (!hasProfile) {
                    PrimaryButton(language.pick("Create local profile", "உள்ளூர் சுயவிவரம் உருவாக்கு"), onClick = onRegister)
                    Spacer(Modifier.height(10.dp))
                } else {
                    PrimaryButton(language.pick("Login to your profile", "உங்கள் சுயவிவரத்தில் உள்நுழை"), onClick = onLogin)
                    Spacer(Modifier.height(10.dp))
                }
                SecondaryButton(language.pick("Continue as guest", "விருந்தினராகத் தொடர்"), onClick = onGuest)
                Spacer(Modifier.height(14.dp))
                Text(
                    language.pick(
                        "This account is stored only on this device. No OTP, no cloud recovery. Uninstalling or clearing app data removes it.",
                        "இந்த கணக்கு இந்த சாதனத்தில் மட்டுமே. OTP இல்லை, கிளவுட் மீட்பு இல்லை. ஆப்பை நீக்கினால் அல்லது தரவை அழித்தால் இது நீங்கும்."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onSubmit: suspend (name: String, phone: String, pin: String, question: String, answer: String) -> AuthOutcome,
    onSuccess: (Long) -> Unit
) {
    val language = LocalLanguage.current
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var pin by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf(SecurityQuestions.all.first().key) }
    var answer by rememberSaveable { mutableStateOf("") }
    var accepted by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<Pair<String, String>?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val selectedQuestion = SecurityQuestions.byKey(question) ?: SecurityQuestions.all.first()

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Create profile", "சுயவிவரம் உருவாக்கு"),
            subtitle = language.pick("Stored on this device only", "இந்த சாதனத்தில் மட்டும்"),
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            InfoBanner(
                text = language.pick(
                    "There is no OTP or online account. Your PIN protects this device profile, and a salted hash is stored instead of the PIN.",
                    "OTP அல்லது ஆன்லைன் கணக்கு இல்லை. உங்கள் PIN இந்த சாதன சுயவிவரத்தைப் பாதுகாக்கிறது; PIN-க்கு பதிலாக உப்பிட்ட ஹாஷ் சேமிக்கப்படும்."
                ),
                emoji = "🔐"
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text(language.pick("Display name", "காட்சிப் பெயர்")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                label = { Text(language.pick("Mobile number (10 digits)", "மொபைல் எண் (10 இலக்கம்)")) },
                prefix = { Text("+91 ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text(language.pick("4-digit PIN", "4 இலக்க PIN")) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text(language.pick("Confirm PIN", "PIN உறுதி")) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(language.pick("Security question (for local PIN reset)", "பாதுகாப்பு கேள்வி (உள்ளூர் PIN மீட்டமைப்புக்கு)"), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            SimpleDropdown(
                items = SecurityQuestions.all,
                selected = selectedQuestion,
                label = { it.text(language) },
                onSelect = { question = it.key }
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it.take(60) },
                label = { Text(language.pick("Security answer", "பாதுகாப்பு பதில்")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Top) {
                Checkbox(checked = accepted, onCheckedChange = { accepted = it })
                Text(
                    language.pick(
                        "I understand this profile is local-only and can be removed by uninstalling the app or clearing app data.",
                        "இந்த சுயவிவரம் உள்ளூர் மட்டுமே; ஆப்பை நீக்கினாலோ தரவை அழித்தாலோ இது நீங்கும் என்பதை புரிந்துகொள்கிறேன்."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    language.pick(error!!.first, error!!.second),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                text = language.pick("Create my profile", "என் சுயவிவரத்தை உருவாக்கு"),
                enabled = name.isNotBlank() && phone.length == 10 && pin.length == 4 && accepted,
                loading = loading,
                onClick = {
                    if (pin != confirm) {
                        error = authError(AuthError.PIN_MISMATCH)
                        return@PrimaryButton
                    }
                    error = null
                    loading = true
                    scope.launch {
                        val outcome = onSubmit(name, phone, pin, question, answer)
                        loading = false
                        if (outcome.userId != null) onSuccess(outcome.userId) else error = authError(outcome.error ?: AuthError.WRONG_CREDENTIALS)
                    }
                }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun LoginScreen(
    maskedPhone: String,
    onBack: () -> Unit,
    onSubmit: suspend (phone: String, pin: String) -> AuthOutcome,
    onSuccess: (Long) -> Unit
) {
    val language = LocalLanguage.current
    var phone by rememberSaveable { mutableStateOf("") }
    var pin by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<Pair<String, String>?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Login", "உள்நுழை"),
            subtitle = maskedPhone,
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            InfoBanner(
                text = language.pick(
                    "This is a local login. Enter the same phone number and PIN you used when creating the profile.",
                    "இது உள்ளூர் உள்நுழைவு. சுயவிவரம் உருவாக்கியபோது பயன்படுத்திய அதே மொபைல் எண் மற்றும் PIN-ஐ உள்ளிடவும்."
                ),
                emoji = "📱"
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                label = { Text(language.pick("Mobile number", "மொபைல் எண்")) },
                prefix = { Text("+91 ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text(language.pick("4-digit PIN", "4 இலக்க PIN")) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(language.pick(error!!.first, error!!.second), color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                text = language.pick("Login with phone & PIN", "மொபைல் & PIN மூலம் உள்நுழை"),
                enabled = phone.length == 10 && pin.length == 4,
                loading = loading,
                onClick = {
                    loading = true
                    error = null
                    scope.launch {
                        val outcome = onSubmit(phone, pin)
                        loading = false
                        if (outcome.userId != null) onSuccess(outcome.userId) else error = authError(outcome.error ?: AuthError.WRONG_CREDENTIALS)
                    }
                }
            )
            Spacer(Modifier.height(12.dp))
            Text(
                language.pick(
                    "Forgot the PIN? Log in screen can be reached from the lock screen; use the security answer there to set a new PIN.",
                    "PIN மறந்துவிட்டதா? பூட்டுத் திரையிலிருந்து பாதுகாப்பு பதிலைப் பயன்படுத்தி புதிய PIN அமைக்கலாம்."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LockScreen(
    user: LocalUser,
    maskedPhone: String,
    onUnlock: suspend (String) -> Boolean,
    onVerified: () -> Unit,
    onForgotPin: () -> Unit
) {
    val language = LocalLanguage.current
    var pin by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var attempts by rememberSaveable { mutableIntStateOf(0) }
    var lockSeconds by rememberSaveable { mutableIntStateOf(0) }
    var checking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(lockSeconds) {
        if (lockSeconds > 0) {
            delay(1000)
            lockSeconds -= 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HubLogo(modifier = Modifier.size(104.dp))
            Spacer(Modifier.height(16.dp))
            Text("NAMMA HUB", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Surface(shape = RoundedCornerShape(26.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        language.pick("Welcome back, ${user.displayName}", "மீண்டும் வருக, ${user.displayName}"),
                        style = MaterialTheme.typography.titleLarge,
                        color = BrandBlue,
                        textAlign = TextAlign.Center
                    )
                    Text(maskedPhone, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { input ->
                            pin = input.filter { it.isDigit() }.take(4)
                            error = null
                        },
                        label = { Text(language.pick("Enter 4-digit PIN", "4 இலக்க PIN உள்ளிடவும்")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    if (lockSeconds > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            language.pick("Too many attempts. Try again in ${lockSeconds}s.", "அதிக முயற்சிகள். ${lockSeconds} வினாடிகளில் மீண்டும் முயலவும்."),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(
                        text = language.pick("Unlock", "திற"),
                        enabled = pin.length == 4 && lockSeconds == 0,
                        loading = checking,
                        onClick = {
                            checking = true
                            val warning = if (attempts + 1 >= 5) {
                                language.pick("Incorrect PIN. Locked for 30 seconds.", "தவறான PIN. 30 வினாடிகள் பூட்டப்பட்டது.")
                            } else {
                                language.pick(
                                    "Incorrect PIN. ${5 - attempts - 1} attempt(s) left before a short pause.",
                                    "தவறான PIN. குறுகிய இடைவேளைக்கு முன் ${5 - attempts - 1} முயற்சி(கள்) உள்ளன."
                                )
                            }
                            scope.launch {
                                val ok = onUnlock(pin)
                                checking = false
                                if (ok) {
                                    onVerified()
                                } else {
                                    attempts++
                                    pin = ""
                                    if (attempts >= 5) lockSeconds = 30
                                    error = warning
                                }
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = onForgotPin) {
                        Text(language.pick("Forgot PIN?", "PIN மறந்துவிட்டதா?"))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                language.pick("Your PIN is stored only as a salted hash.", "உங்கள் PIN உப்பிட்ட ஹாஷாக மட்டுமே சேமிக்கப்படுகிறது."),
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun ForgotPinScreen(
    user: LocalUser,
    maskedPhone: String,
    onBack: () -> Unit,
    verifyAnswer: suspend (String) -> Boolean,
    setNewPin: suspend (String) -> Boolean,
    onSuccess: () -> Unit,
    onResetProfile: () -> Unit
) {
    val language = LocalLanguage.current
    var phase by rememberSaveable { mutableIntStateOf(0) }
    var answer by rememberSaveable { mutableStateOf("") }
    var pin by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val question = SecurityQuestions.byKey(user.securityQuestion)

    Column(Modifier.fillMaxSize()) {
        GradientTopBar(
            title = language.pick("Reset PIN", "PIN மீட்டமை"),
            subtitle = maskedPhone,
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            if (phase == 0) {
                InfoBanner(
                    text = language.pick(
                        "Answer your security question to set a new PIN. This is device-local verification, not an online identity check.",
                        "புதிய PIN அமைக்க பாதுகாப்பு கேள்விக்கு பதிலளிக்கவும். இது சாதன-உள்ளூர் சரிபார்ப்பு; ஆன்லைன் அடையாள சரிபார்ப்பு அல்ல."
                    ),
                    emoji = "🔑"
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    question?.text(LocalLanguage.current) ?: language.pick("Security question", "பாதுகாப்பு கேள்வி"),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it.take(60) },
                    label = { Text(language.pick("Your answer", "உங்கள் பதில்")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(18.dp))
                PrimaryButton(
                    text = language.pick("Verify answer", "பதிலைச் சரிபார்"),
                    enabled = answer.length >= 2,
                    loading = loading,
                    onClick = {
                        loading = true
                        val mismatch = language.pick("That answer does not match.", "அந்த பதில் பொருந்தவில்லை.")
                        scope.launch {
                            val ok = verifyAnswer(answer)
                            loading = false
                            if (ok) {
                                phase = 1
                                error = null
                            } else {
                                error = mismatch
                            }
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { showReset = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(language.pick("I forgot my security answer", "பாதுகாப்பு பதிலை மறந்துவிட்டேன்"))
                }
            } else {
                InfoBanner(
                    text = language.pick(
                        "Set a new 4-digit PIN. You will use it to unlock the app from now on.",
                        "புதிய 4 இலக்க PIN அமைக்கவும். இனி ஆப்பைத் திறக்க இதைப் பயன்படுத்துவீர்கள்."
                    ),
                    emoji = "✅"
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(language.pick("New PIN", "புதிய PIN")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { confirm = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(language.pick("Confirm", "உறுதி")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(18.dp))
                PrimaryButton(
                    text = language.pick("Save new PIN", "புதிய PIN சேமி"),
                    enabled = pin.length == 4 && confirm.length == 4,
                    loading = loading,
                    onClick = {
                        if (pin != confirm) {
                            error = language.pick("The two PINs do not match.", "இரு PIN-களும் பொருந்தவில்லை.")
                            return@PrimaryButton
                        }
                        loading = true
                        val failed = language.pick("Could not update the PIN.", "PIN புதுப்பிக்க முடியவில்லை.")
                        scope.launch {
                            val ok = setNewPin(pin)
                            loading = false
                            if (ok) onSuccess() else error = failed
                        }
                    }
                )
            }
        }
    }

    if (showReset) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(language.pick("Reset local profile?", "உள்ளூர் சுயவிவரத்தை மீட்டமைக்கவா?")) },
            text = {
                Text(
                    language.pick(
                        "This deletes the local account, notes, points and settings from this device. It cannot be undone and there is no cloud backup.",
                        "இந்த சாதனத்திலிருந்து கணக்கு, குறிப்புகள், புள்ளிகள் மற்றும் அமைப்புகள் அழிக்கப்படும். மீட்க முடியாது; கிளவுட் காப்புப்பிரதி இல்லை."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showReset = false
                    onResetProfile()
                }) { Text(language.pick("Delete and reset", "நீக்கி மீட்டமை")) }
            },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text(language.pick("Cancel", "ரத்து")) } }
        )
    }
}
