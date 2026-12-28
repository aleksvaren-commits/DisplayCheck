package com.geckotouch.displaycheck

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.StatFs
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val BrandGreen = Color(0xFF60D812)
private val OfficeGreen = Color(0xFF067D06)
private val Ink = Color(0xFF474747)
private val Page = Color(0xFFF5F7F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DisplayCheckApp(this) }
    }
}

private enum class TestMode { NONE, MATRIX, TOUCH }
private enum class Pattern(val title: String, val color: Color) {
    BLACK("Чёрный", Color.Black),
    WHITE("Белый", Color.White),
    RED("Красный", Color.Red),
    GREEN("Зелёный", Color.Green),
    BLUE("Синий", Color.Blue),
    GRAY("Серый 50%", Color(0xFF808080)),
    DARK_GRAY("Тёмно-серый", Color(0xFF303030)),
    LIGHT_GRAY("Светло-серый", Color(0xFFD0D0D0)),
    GRID("Сетка", Color.Black),
    GRADIENT("Градиент", Color.Black)
}

@Composable
private fun DisplayCheckApp(context: Context) {
    var tab by remember { mutableIntStateOf(0) }
    var testMode by remember { mutableStateOf(TestMode.NONE) }
    var patternIndex by remember { mutableIntStateOf(0) }
    val info = remember { readDeviceInfo(context) }

    MaterialTheme(colorScheme = lightColorScheme(primary = OfficeGreen, secondary = BrandGreen, background = Page)) {
        if (testMode == TestMode.MATRIX) {
            MatrixTest(patternIndex, onPattern = { patternIndex = it }, onClose = { testMode = TestMode.NONE })
            return@MaterialTheme
        }
        if (testMode == TestMode.TOUCH) {
            TouchTest(onClose = { testMode = TestMode.NONE })
            return@MaterialTheme
        }
        Scaffold(
            containerColor = Page,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(tab == 0, { tab = 0 }, icon = { Icon(Icons.Default.Speed, null) }, label = { Text("Диагностика") })
                    NavigationBarItem(tab == 1, { tab = 1 }, icon = { Icon(Icons.Default.Monitor, null) }, label = { Text("Тестирование") })
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("DisplayCheck", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = OfficeGreen)
                            Text("by Geckotouch", color = Ink, fontSize = 12.sp)
                        }
                        Box(Modifier.size(44.dp).background(BrandGreen, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Text("DC", color = Color.White, fontWeight = FontWeight.Black)
                        }
                    }
                }
                if (tab == 0) {
                    item { Heading("Производительность") }
                    item { InfoCard("Аппаратная платформа", info.platform, "Данные Android Build; точная модель SoC требует проверки") }
                    item { InfoCard("Оперативная память", info.ram, "Общий и доступный объём") }
                    item { InfoCard("Накопитель", info.storage, "Данные раздела приложения; не полный паспорт накопителя") }
                    item { InfoCard("Процессор", info.cpu, "Количество доступных ядер и текущая частота первого ядра, если доступна") }
                    item { InfoCard("Экран", info.display, "Разрешение, плотность и частота обновления Android Display") }
                    item { InfoCard("Системная информация", info.system, "ABI, fingerprint и патч безопасности") }
                    item { Heading("Android и прошивка") }
                    item { InfoCard("Версия Android", info.android, "API Level: " + Build.VERSION.SDK_INT) }
                    item { InfoCard("Сборка", info.build, "Ядро Linux: " + info.kernel) }
                    item { Heading("Порты и интерфейсы") }
                    item { InfoCard("HDMI IN / HDMI OUT", "Требуется аппаратный адаптер", "Версия и режимы не определяются только по наличию разъёма") }
                    item { InfoCard("USB-A / USB-C", "Требуется аппаратный адаптер", "Скорость, DP Alt Mode и Power Delivery будут определяться отдельно") }
                    item { InfoCard("Ethernet / Wi-Fi / Bluetooth", "Следующий этап", "Системные и vendor-источники данных") }
                    item { Text("DisplayCheck не подменяет неизвестные характеристики предположениями. Для каждого параметра будут указаны источник и статус доступности.", color = Ink, fontSize = 12.sp) }
                } else {
                    item { Heading("Тестирование") }
                    item { TestCard("Матрица", "Полноэкранные цвета, градиент, сетка и проверка пикселей", "Запустить тест матрицы") { patternIndex = 0; testMode = TestMode.MATRIX } }
                    item { TestCard("Сенсор", "Проверка касаний, мультитача, краёв и углов", "Запустить тест сенсора") { testMode = TestMode.TOUCH } }
                    item { InfoCard("Порты", "Требуется внешнее оборудование", "HDMI, USB-C и другие интерфейсы") }
                    item { Text("Для проверки дефектных пикселей переключайте сплошные цвета и осматривайте всю поверхность. Приложение не выполняет автоматическое измерение качества матрицы.", color = Ink, fontSize = 12.sp) }
                }
            }
        }
    }
}

@Composable
private fun MatrixTest(index: Int, onPattern: (Int) -> Unit, onClose: () -> Unit) {
    val pattern = Pattern.entries[index.coerceIn(Pattern.entries.indices)]
    Box(
        Modifier.fillMaxSize()
            .background(pattern.color)
            .pointerInput(index) {
                detectTapGestures { point ->
                    if (point.x >= size.width / 2f) onPattern((index + 1) % Pattern.entries.size)
                    else onPattern((index - 1 + Pattern.entries.size) % Pattern.entries.size)
                }
            }
    ) {
        when (pattern) {
            Pattern.GRID -> Canvas(Modifier.fillMaxSize()) {
                val step = 48.dp.toPx()
                for (x in 0..(size.width / step).toInt()) drawLine(Color.White, androidx.compose.ui.geometry.Offset(x * step, 0f), androidx.compose.ui.geometry.Offset(x * step, size.height), 1.dp.toPx())
                for (y in 0..(size.height / step).toInt()) drawLine(Color.White, androidx.compose.ui.geometry.Offset(0f, y * step), androidx.compose.ui.geometry.Offset(size.width, y * step), 1.dp.toPx())
                drawRect(Color.White, style = Stroke(2.dp.toPx()))
            }
            Pattern.GRADIENT -> Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color.Black, Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.White))))
            else -> Unit
        }
        Surface(
            Modifier.align(Alignment.TopEnd).padding(10.dp),
            color = Color.Black.copy(alpha = 0.22f),
            shape = RoundedCornerShape(20.dp)
        ) {
            TextButton(onClick = onClose, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                Text("Выход", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
            }
        }
        Text(
            "${index + 1}/${Pattern.entries.size} · ${pattern.title}   |   левая половина: назад · правая: далее",
            Modifier.align(Alignment.BottomCenter).padding(8.dp),
            color = Color.White.copy(alpha = 0.28f),
            fontSize = 10.sp
        )
    }
}

private enum class TouchSubtest { MULTITOUCH, EDGES }

private data class TouchLine(
    val start: androidx.compose.ui.geometry.Offset,
    val end: androidx.compose.ui.geometry.Offset
)

@Composable
private fun TouchTest(onClose: () -> Unit) {
    var subtest by remember { mutableStateOf(TouchSubtest.MULTITOUCH) }
    val active = remember { mutableStateMapOf<Int, androidx.compose.ui.geometry.Offset>() }
    val previous = remember { mutableStateMapOf<Int, androidx.compose.ui.geometry.Offset>() }
    val edgeLines = remember { mutableStateListOf<TouchLine>() }
    val trails = remember { mutableStateListOf<androidx.compose.ui.geometry.Offset>() }
    var maxConcurrent by remember { mutableIntStateOf(0) }
    var totalTouches by remember { mutableIntStateOf(0) }
    var leftSeen by remember { mutableStateOf(false) }
    var rightSeen by remember { mutableStateOf(false) }
    var topSeen by remember { mutableStateOf(false) }
    var bottomSeen by remember { mutableStateOf(false) }
    var surfaceWidth by remember { mutableIntStateOf(0) }
    var surfaceHeight by remember { mutableIntStateOf(0) }
    val edgeBand = with(androidx.compose.ui.platform.LocalDensity.current) { 32.dp.toPx() }

    data class EdgeSpan(
        var leftMin: Float = Float.POSITIVE_INFINITY,
        var leftMax: Float = Float.NEGATIVE_INFINITY,
        var rightMin: Float = Float.POSITIVE_INFINITY,
        var rightMax: Float = Float.NEGATIVE_INFINITY,
        var topMin: Float = Float.POSITIVE_INFINITY,
        var topMax: Float = Float.NEGATIVE_INFINITY,
        var bottomMin: Float = Float.POSITIVE_INFINITY,
        var bottomMax: Float = Float.NEGATIVE_INFINITY
    )
    val edgeSpans = remember { mutableMapOf<Int, EdgeSpan>() }

    fun updateEdgeProgress(id: Int, point: androidx.compose.ui.geometry.Offset) {
        if (surfaceWidth <= 0 || surfaceHeight <= 0) return
        val span = edgeSpans.getOrPut(id) { EdgeSpan() }
        if (point.x <= edgeBand) {
            span.leftMin = minOf(span.leftMin, point.y); span.leftMax = maxOf(span.leftMax, point.y)
            if (span.leftMax - span.leftMin >= surfaceHeight * 0.45f) leftSeen = true
        }
        if (point.x >= surfaceWidth - edgeBand) {
            span.rightMin = minOf(span.rightMin, point.y); span.rightMax = maxOf(span.rightMax, point.y)
            if (span.rightMax - span.rightMin >= surfaceHeight * 0.45f) rightSeen = true
        }
        if (point.y <= edgeBand) {
            span.topMin = minOf(span.topMin, point.x); span.topMax = maxOf(span.topMax, point.x)
            if (span.topMax - span.topMin >= surfaceWidth * 0.45f) topSeen = true
        }
        if (point.y >= surfaceHeight - edgeBand) {
            span.bottomMin = minOf(span.bottomMin, point.x); span.bottomMax = maxOf(span.bottomMax, point.x)
            if (span.bottomMax - span.bottomMin >= surfaceWidth * 0.45f) bottomSeen = true
        }
    }

    fun updatePointers(event: MotionEvent, liftedPointerId: Int? = null) {
        for (index in 0 until event.pointerCount) {
            val id = event.getPointerId(index)
            val point = androidx.compose.ui.geometry.Offset(event.getX(index), event.getY(index))
            if (id != liftedPointerId) {
                active[id] = point
                if (subtest == TouchSubtest.MULTITOUCH) {
                    trails.add(point)
                } else {
                    updateEdgeProgress(id, point)
                    previous[id]?.let { edgeLines.add(TouchLine(it, point)) }
                    previous[id] = point
                }
            }
        }
        if (trails.size > 1600) trails.removeRange(0, 200)
        if (edgeLines.size > 12000) edgeLines.removeRange(0, 2000)
        if (active.size > maxConcurrent) maxConcurrent = active.size
    }

    fun resetTest() {
        active.clear()
        previous.clear()
        edgeSpans.clear()
        trails.clear()
        edgeLines.clear()
        maxConcurrent = 0
        totalTouches = 0
        leftSeen = false
        rightSeen = false
        topSeen = false
        bottomSeen = false
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF101820))) {
        Canvas(
            Modifier.fillMaxSize()
                .onSizeChanged { surfaceWidth = it.width; surfaceHeight = it.height }
                .pointerInteropFilter { event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            active.clear()
                            previous.clear()
                            totalTouches++
                            updatePointers(event)
                        }
                        MotionEvent.ACTION_POINTER_DOWN -> {
                            totalTouches++
                            updatePointers(event)
                        }
                        MotionEvent.ACTION_MOVE -> updatePointers(event)
                        MotionEvent.ACTION_POINTER_UP -> {
                            val liftedId = event.getPointerId(event.actionIndex)
                            updatePointers(event, liftedId)
                            active.remove(liftedId)
                            previous.remove(liftedId)
                            edgeSpans.remove(liftedId)
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            active.clear()
                            previous.clear()
                            edgeSpans.clear()
                        }
                    }
                    true
                }
        ) {
            if (subtest == TouchSubtest.MULTITOUCH) {
                trails.forEach { point -> drawCircle(BrandGreen.copy(alpha = 0.38f), 5.dp.toPx(), point) }
                active.values.forEach { point ->
                    drawCircle(Color.Cyan, 34.dp.toPx(), point, style = Stroke(3.dp.toPx()))
                    drawCircle(Color.Cyan, 5.dp.toPx(), point)
                }
            } else {
                edgeLines.forEach { line ->
                    drawLine(BrandGreen, line.start, line.end, strokeWidth = 5.dp.toPx())
                }
                active.values.forEach { point ->
                    drawCircle(Color.Cyan, 7.dp.toPx(), point)
                }
                drawRect(Color.White.copy(alpha = 0.22f), style = Stroke(1.dp.toPx()))
            }
        }

        Surface(
            Modifier.align(Alignment.Center).padding(12.dp),
            color = Color.Black.copy(alpha = 0.78f),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
        ) {
            Column(
                Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text("ТЕСТ СЕНСОРА", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = subtest == TouchSubtest.MULTITOUCH,
                        onClick = { subtest = TouchSubtest.MULTITOUCH; resetTest() },
                        label = { Text("Мультитач") }
                    )
                    FilterChip(
                        selected = subtest == TouchSubtest.EDGES,
                        onClick = { subtest = TouchSubtest.EDGES; resetTest() },
                        label = { Text("Края и углы") }
                    )
                }
                if (subtest == TouchSubtest.MULTITOUCH) {
                    Text("Сейчас одновременно: ${active.size}", color = BrandGreen, fontWeight = FontWeight.Bold)
                    Text("Максимум за тест: $maxConcurrent", color = Color.White)
                    Text("Всего касаний: $totalTouches", color = Color.LightGray)
                    Text("Касайтесь экрана одновременно разным числом пальцев", color = Color.LightGray, fontSize = 11.sp)
                } else {
                    val sides = listOf(leftSeen, rightSeen, topSeen, bottomSeen).count { it }
                    Text("Проверено сторон: $sides / 4", color = BrandGreen, fontWeight = FontWeight.Bold)
                    Text(
                        "Лево ${if (leftSeen) "✓" else "○"}   Право ${if (rightSeen) "✓" else "○"}",
                        color = Color.White
                    )
                    Text(
                        "Верх ${if (topSeen) "✓" else "○"}   Низ ${if (bottomSeen) "✓" else "○"}",
                        color = Color.White
                    )
                    Text("Проведи вдоль каждого края не менее половины его длины", color = Color.LightGray, fontSize = 11.sp)
                    Text("Зелёный след сохраняется до сброса", color = Color.LightGray, fontSize = 10.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { resetTest() }) { Text("Сброс") }
                    Button(onClick = onClose) { Text("Выход") }
                }
            }
        }
    }
}

private data class DeviceInfo(val platform: String, val ram: String, val storage: String, val android: String, val build: String, val kernel: String, val cpu: String, val display: String, val system: String)

private fun readDeviceInfo(context: Context): DeviceInfo {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo()
    manager.getMemoryInfo(memory)
    val totalRam = memory.totalMem / (1024.0 * 1024 * 1024)
    val freeRam = memory.availMem / (1024.0 * 1024 * 1024)
    val stat = StatFs(context.filesDir.absolutePath)
    val freeStorage = stat.availableBytes / (1024.0 * 1024 * 1024)
    val totalStorage = stat.totalBytes / (1024.0 * 1024 * 1024)
    val cpuCount = Runtime.getRuntime().availableProcessors()
    val cpuFreq = try {
        val file = java.io.File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
        if (file.canRead()) String.format(Locale.US, "%.0f МГц", file.readText().trim().toLong() / 1000.0) else "частота недоступна"
    } catch (_: Exception) { "частота недоступна" }
    val metrics = context.resources.displayMetrics
    val refresh = getRefreshRate(context)
    val displayInfo = "${metrics.widthPixels} × ${metrics.heightPixels} px · ${metrics.densityDpi} dpi · " + if (refresh > 0f) String.format(Locale.US, "%.1f Гц", refresh) else "частота недоступна"
    val systemInfo = "ABI: ${Build.SUPPORTED_ABIS.joinToString()} · Security patch: ${Build.VERSION.SECURITY_PATCH.ifBlank { "неизвестно" }} · fingerprint: ${Build.FINGERPRINT}"
    val platform = listOf(Build.MANUFACTURER, Build.MODEL, Build.HARDWARE, Build.BOARD)
        .filter { it.isNotBlank() && it.lowercase(Locale.ROOT) != "unknown" }
        .distinct().joinToString(" / ").ifBlank { "Не определена" }
    return DeviceInfo(
        platform,
        String.format(Locale.US, "%.1f ГБ всего · %.1f ГБ свободно", totalRam, freeRam),
        String.format(Locale.US, "%.1f ГБ свободно / %.1f ГБ", freeStorage, totalStorage),
        "Android " + Build.VERSION.RELEASE,
        Build.DISPLAY.ifBlank { Build.FINGERPRINT },
        System.getProperty("os.version") ?: "Недоступно",
        "$cpuCount ядер · CPU0: $cpuFreq",
        displayInfo,
        systemInfo
    )
}

@Suppress("DEPRECATION")
private fun getRefreshRate(context: Context): Float = try { (context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager).defaultDisplay.refreshRate } catch (_: Exception) { 0f }

@Composable
private fun Heading(text: String) {
    Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
}

@Composable
private fun InfoCard(title: String, value: String, detail: String) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = OfficeGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(detail, color = Ink.copy(alpha = 0.7f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun TestCard(title: String, detail: String, action: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = OfficeGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(detail, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Button(onClick = onClick) { Text(action) }
        }
    }
}
