package com.nammahub.app.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.media.RingtoneManager
import android.net.Uri
import android.os.SystemClock
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.Binarizer
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import com.nammahub.app.core.LocalLanguage
import com.nammahub.app.data.db.LocalUser
import com.nammahub.app.ui.AppNavigator
import com.nammahub.app.ui.GradientTopBar
import com.nammahub.app.ui.HubCard
import com.nammahub.app.ui.InfoBanner
import com.nammahub.app.ui.Screen
import com.nammahub.app.ui.SectionTitle
import com.nammahub.app.ui.SimpleDropdown
import com.nammahub.app.ui.ToolDef
import com.nammahub.app.ui.PrimaryButton
import com.nammahub.app.ui.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

// ------------------------------------------------------------------ QR generator

@Composable
fun QrGeneratorTool(tool: ToolDef, navigator: AppNavigator) {
    val context = LocalContext.current
    var text by rememberSaveable { mutableStateOf("") }
    var qr by remember { mutableStateOf<Bitmap?>(null) }

    ToolScaffold(tool, navigator) {
        Column {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Text to encode") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = "Generate QR code",
                enabled = text.trim().isNotEmpty(),
                onClick = {
                    if (text.trim().isNotEmpty()) {
                        qr = QrGenerator.generate(text.trim(), 1024)
                    }
                }
            )
        }
        qr?.let { bitmap ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Image(bitmap.asImageBitmap(), contentDescription = "QR code", modifier = Modifier.height(220.dp))
                Spacer(Modifier.height(10.dp))
                Text("Scan with any QR reader", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { shareImageFile(context, bitmap, "namma-hub-qr-${System.currentTimeMillis()}.png") }) {
                    Text("Share QR code")
                }
            }
        }
        InfoBanner("QR codes are generated fully offline. · QR குறியீடுகள் முழுவதும் இணையமின்றி உருவாகின்றன.", emoji = "🔳")
    }
}

object QrGenerator {
    fun generate(text: String, sizePx: Int): Bitmap {
        val bitMatrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bitmap = Bitmap.createBitmap(bitMatrix.width, bitMatrix.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(AndroidColor.WHITE)
        val paint = Paint()
        for (x in 0 until bitMatrix.width) {
            for (y in 0 until bitMatrix.height) {
                if (bitMatrix.get(x, y)) {
                    canvas.drawRect(RectF(x.toFloat(), y.toFloat(), (x + 1).toFloat(), (y + 1).toFloat()), paint)
                }
            }
        }
        return bitmap
    }
}

private fun shareImageFile(context: Context, bitmap: Bitmap, name: String) {
    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
    val file = File(dir, name)
    FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
    val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Share image"))
}

// ------------------------------------------------------------------ QR / barcode scanner

@Composable
fun ScannerTool(tool: ToolDef, navigator: AppNavigator, barcodeOnly: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }
    val previewView = remember { androidx.camera.view.PreviewView(context) }
    var result by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val foundRef = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    val cameraExecutor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }

    DisposableEffect(hasPermission, lifecycleOwner) {
        if (hasPermission) {
            val cameraProvider = ProcessCameraProvider.getInstance(context).get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
            analysis.setAnalyzer(cameraExecutor) { imageProxy: ImageProxy ->
                if (!foundRef.get()) {
                    try {
                        val bitmap = imageProxy.toBitmap()
                        val source = RGBLuminanceSource(bitmap.width, bitmap.height, IntArray(bitmap.width * bitmap.height) { bitmap.getPixel(it % bitmap.width, it / bitmap.width) })
                        val reader = MultiFormatReader()
                        val formats: List<BarcodeFormat> = if (barcodeOnly) {
                            listOf(
                                BarcodeFormat.CODE_128,
                                BarcodeFormat.CODE_39,
                                BarcodeFormat.CODE_93,
                                BarcodeFormat.EAN_13,
                                BarcodeFormat.EAN_8,
                                BarcodeFormat.UPC_A,
                                BarcodeFormat.UPC_E,
                                BarcodeFormat.ITF,
                                BarcodeFormat.CODABAR,
                                BarcodeFormat.QR_CODE
                            )
                        } else {
                            listOf(BarcodeFormat.QR_CODE)
                        }
                        val hints = java.util.HashMap<DecodeHintType, Any?>()
                        hints.put(DecodeHintType.POSSIBLE_FORMATS, formats)
                        reader.setHints(hints)
                        val bitmap2 = BinaryBitmap(GlobalHistogramBinarizer(source))
                        val decoded = runCatching { reader.decode(bitmap2) }
                        if (decoded.isSuccess) {
                            foundRef.set(true)
                            result = decoded.getOrNull()?.text
                        }
                    } catch (t: Throwable) {
                        error = "Scan failed"
                    }
                }
                imageProxy.close()
            }
            cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
        }
        onDispose {
            cameraExecutor.shutdownNow()
        }
    }

    if (!hasPermission) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(tool.emoji, fontSize = 56.sp)
            Spacer(Modifier.height(14.dp))
            Text(tool.titleEn, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(tool.descEn, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("Grant camera access")
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
                AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(12.dp))
            Surface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tool.emoji, fontSize = 40.sp)
                    Spacer(Modifier.height(8.dp))
                    val scanError = error
                    if (scanError != null) {
                        Text(scanError, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    } else if (result != null) {
                        Text(result ?: "", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        TextButton(onClick = {
                            foundRef.set(false)
                            result = null
                        }) { Text("Rescan") }
                    } else {
                        Text(tool.descEn, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ PDF viewer

private suspend fun loadPdfPages(context: Context, uri: Uri, maxPages: Int, targetWidth: Int): Pair<List<Bitmap>, Int> =
    withContext(Dispatchers.IO) {
        val pages = mutableListOf<Bitmap>()
        var count = 0
        val descriptor = context.contentResolver.openFileDescriptor(uri, "r") ?: return@withContext Pair(emptyList<Bitmap>(), 0)
        val renderer = android.graphics.pdf.PdfRenderer(descriptor)
        try {
            count = renderer.pageCount
            val limit = minOf(count, maxPages)
            for (i in 0 until limit) {
                val page = renderer.openPage(i)
                try {
                    val scale = targetWidth.toFloat() / page.width
                    val widthPx = (page.width * scale).toInt()
                    val heightPx = (page.height * scale).toInt()
                    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(AndroidColor.WHITE)
                    page.render(bitmap, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    pages.add(bitmap)
                } finally {
                    page.close()
                }
            }
        } finally {
            renderer.close()
        }
        Pair(pages, count)
    }

@Composable
fun PdfViewerTool(tool: ToolDef, navigator: AppNavigator) {
    val context = LocalContext.current
    var uriString by rememberSaveable { mutableStateOf<String?>(null) }
    var pages by remember { mutableStateOf<List<Bitmap>?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { uriString = it.toString() }
    }

    LaunchedEffect(uriString) {
        val uri = uriString?.let { Uri.parse(it) } ?: return@LaunchedEffect
        val loaded = loadPdfPages(context, uri, maxPages = 30, targetWidth = 1080)
        pages = loaded.first
    }

    ToolScaffold(tool, navigator) {
        val loadedPages = pages
        if (loadedPages == null) {
            InfoBanner("Pick a local PDF from your files to read it offline. · உங்கள் கோப்புகளில் இருந்து PDF ஐ தேர்ந்தெடு.", emoji = "📄")
        } else {
            loadedPages.forEach { page ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                ) {
                    Image(page.asImageBitmap(), contentDescription = "PDF page", modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { picker.launch(arrayOf("application/pdf")) }) {
            Text("Open PDF from files")
        }
    }
}

@Composable
fun PdfToolsTool(tool: ToolDef, navigator: AppNavigator) {
    val context = LocalContext.current
    var uriString by rememberSaveable { mutableStateOf<String?>(null) }
    var pageCount by remember { mutableIntStateOf(0) }
    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    var rendered by remember { mutableStateOf<Bitmap?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { uriString = it.toString() }
    }

    LaunchedEffect(uriString, currentPage) {
        val uri = uriString?.let { Uri.parse(it) } ?: return@LaunchedEffect
        val loaded = loadPdfPages(context, uri, maxPages = 200, targetWidth = 1600)
        pageCount = loaded.second
        rendered = loaded.first.getOrNull(currentPage)
    }

    ToolScaffold(tool, navigator) {
        if (pageCount == 0) {
                InfoBanner("Open a local PDF to render a page as an image. · ஒரு உள்ளூர் PDF ஐ திறந்து பக்கத்தை படமாக மாற்றலாம்.", emoji = "🖨️")
        } else {
            rendered?.let { bmp ->
                Box(modifier = Modifier.fillMaxWidth().background(androidx.compose.ui.graphics.Color.White, RoundedCornerShape(16.dp))) {
                    Image(bmp.asImageBitmap(), contentDescription = "PDF page render", modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Page ${currentPage + 1} / ${pageCount.coerceAtLeast(1)}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { currentPage = (currentPage - 1).coerceAtLeast(0) }) { Text("Previous") }
                Button(onClick = { currentPage = (currentPage + 1).coerceAtMost((pageCount - 1).coerceAtLeast(0)) }) { Text("Next") }
            }
        }
        Button(onClick = { picker.launch(arrayOf("application/pdf")) }) { Text("Open PDF from files") }
    }
}

// ------------------------------------------------------------------ image compressor

@Composable
fun ImageCompressorTool(tool: ToolDef, navigator: AppNavigator) {
    val context = LocalContext.current
    var original by remember { mutableStateOf<Bitmap?>(null) }
    var compressed by remember { mutableStateOf<Bitmap?>(null) }
    var originalBytes by remember { mutableLongStateOf(0L) }
    var compressedBytes by remember { mutableLongStateOf(0L) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val input = context.contentResolver.openInputStream(uri) ?: return@rememberLauncherForActivityResult
        original = BitmapFactory.decodeStream(input)
        original?.let { bmp ->
            originalBytes = bmp.rowBytes.toLong() * bmp.height
        }
        val picked = original
        if (picked != null) {
            val scaled = scaleDown(picked, maxDim = 1600)
            val out = File(context.cacheDir, "compressed-${System.currentTimeMillis()}.jpg")
            FileOutputStream(out).use { f -> scaled.compress(Bitmap.CompressFormat.JPEG, 70, f) }
            compressed = BitmapFactory.decodeFile(out.absolutePath)
            compressedBytes = out.length()
        }
    }

    ToolScaffold(tool, navigator) {
        val currentOriginal = original
        if (currentOriginal == null) {
        InfoBanner("Pick a local image to reduce its size while keeping quality. · தரத்தை இழக்காமல் பட அளவைக் குறைக்க படத்தைத் தேர்ந்தெடு.", emoji = "🖼️")
        } else {
            Column {
                Image(currentOriginal.asImageBitmap(), contentDescription = "Original image", modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                val currentCompressed = compressed
                if (currentCompressed != null) {
                    Image(currentCompressed.asImageBitmap(), contentDescription = "Compressed image", modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(12.dp))
                Text("Original: $originalBytes bytes", style = MaterialTheme.typography.bodyMedium)
                Text("Compressed: $compressedBytes bytes", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Button(onClick = { picker.launch("image/*") }) { Text("Pick an image") }
    }
}

private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
    val scale = if (maxDim > 0 && maxOf(bitmap.width, bitmap.height) > maxDim) maxDim.toFloat() / maxOf(bitmap.width, bitmap.height) else 1f
    val w = (bitmap.width * scale).toInt()
    val h = (bitmap.height * scale).toInt()
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawBitmap(bitmap, 0f, 0f, Paint())
    return out
}

// ------------------------------------------------------------------ stopwatch

@Composable
fun StopwatchTool(tool: ToolDef, navigator: AppNavigator) {
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }
    var base by remember { mutableLongStateOf(0L) }
    var startMark by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<Pair<String, Long>>() }

    LaunchedEffect(running) {
        if (running) {
            while (running) {
                elapsed = base + SystemClock.elapsedRealtime() - startMark
                delay(31)
            }
        }
    }

    fun startStopwatch() {
        startMark = SystemClock.elapsedRealtime()
        running = true
    }

    fun stopStopwatch() {
        base = elapsed
        running = false
    }

    fun resetStopwatch() {
        base = 0L
        elapsed = 0L
        running = false
    }

    fun addLap() {
            laps.add("${laps.size + 1}. ${formatStopwatchClock(elapsed)}" to elapsed)
    }

    ToolScaffold(tool, navigator) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(formatStopwatchClock(elapsed), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            if (running) {
                Button(onClick = { stopStopwatch() }) { Text("Stop") }
            } else {
                Button(onClick = { startStopwatch() }) { Text("Start") }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { resetStopwatch() }) { Text("Reset") }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { addLap() }) { Text("Lap") }
            Spacer(Modifier.height(16.dp))
            laps.forEach { lap ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(lap.first)
                    Text(formatStopwatchClock(lap.second))
                }
            }
        }
    }
}

// ------------------------------------------------------------------ timer

@Composable
fun TimerTool(tool: ToolDef, navigator: AppNavigator) {
    val context = LocalContext.current
    var totalSeconds by rememberSaveable { mutableIntStateOf(300) }
    var remaining by remember { mutableIntStateOf(300) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        if (running) {
            while (remaining > 0 && running) {
                delay(1000)
                remaining -= 1
            }
            if (remaining <= 0) {
                running = false
                finished = true
                RingtoneManager.getRingtone(context, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))?.play()
            }
        }
    }

    ToolScaffold(tool, navigator) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(formatStopwatchClock(remaining * 1000L), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            Text(tool.descEn, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            if (!finished) {
                Button(onClick = { if (remaining > 0) running = true }) { Text("Start") }
            }
            if (finished) {
                AlertDialog(
                    onDismissRequest = { finished = false; remaining = 300 },
                    title = { Text("Time is up") },
                    text = { Text("Your timer alert rang.") },
                    confirmButton = { Button(onClick = { finished = false; remaining = 300 }) { Text("OK") } },
                    dismissButton = { TextButton(onClick = { finished = false; remaining = 300 }) { Text("Close") } }
                )
            }
        }
    }
}

// ------------------------------------------------------------------ helpers

fun formatStopwatchClock(millis: Long): String {
    val totalSeconds = (millis / 1000L).toInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
