package com.geckotouch.displaycheck

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.StatFs
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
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
                    item { InfoCard("Накопитель", info.storage, "Данные файловой системы приложения") }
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
    Box(Modifier.fillMaxSize().background(pattern.color)) {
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
        val foreground = if (pattern == Pattern.WHITE || pattern == Pattern.LIGHT_GRAY) Color.Black else Color.White
        Surface(Modifier.align(Alignment.TopCenter).padding(12.dp), color = Color.Black.copy(alpha = 0.62f), shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${index + 1}/${Pattern.entries.size} · ${pattern.title}", color = Color.White, fontWeight = FontWeight.Bold)
                TextButton(onClick = onClose) { Text("Выход", color = Color.White) }
            }
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { onPattern((index - 1 + Pattern.entries.size) % Pattern.entries.size) }) { Text("Назад") }
            Button(onClick = { onPattern((index + 1) % Pattern.entries.size) }) { Text("Далее") }
        }
    }
}

@Composable
private fun TouchTest(onClose: () -> Unit) {
    val active = remember { mutableStateMapOf<Long, androidx.compose.ui.geometry.Offset>() }
    val trails = remember { mutableStateListOf<androidx.compose.ui.geometry.Offset>() }
    Box(Modifier.fillMaxSize().background(Color(0xFF101820))) {
        Canvas(
            Modifier.fillMaxSize().pointerInput(Unit) {
                awaitEachGesture {
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach { change ->
                            val id = change.id.value
                            if (change.pressed) {
                                active[id] = change.position
                                trails.add(change.position)
                                if (trails.size > 1600) trails.removeRange(0, 200)
                            } else active.remove(id)
                        }
                    } while (event.changes.any { it.pressed })
                    active.clear()
                }
            }
        ) {
            trails.forEach { point -> drawCircle(BrandGreen.copy(alpha = 0.45f), 5.dp.toPx(), point) }
            active.values.forEachIndexed { i, point ->
                drawCircle(Color.Cyan, 34.dp.toPx(), point, style = Stroke(3.dp.toPx()))
                drawCircle(Color.Cyan, 5.dp.toPx(), point)
            }
        }
        Column(Modifier.align(Alignment.TopStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ТЕСТ СЕНСОРА", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("Касайтесь экрана несколькими пальцами одновременно. Проверьте углы и края.", color = Color.White)
            Text("Одновременных касаний: ${active.size}", color = BrandGreen, fontWeight = FontWeight.Bold)
            Text("Касаний за тест: ${trails.size}", color = Color.LightGray)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { trails.clear(); active.clear() }) { Text("Очистить") }
                Button(onClick = onClose) { Text("Завершить") }
            }
        }
        Text("Проведите пальцем по всей поверхности", Modifier.align(Alignment.BottomCenter).padding(18.dp), color = Color.White.copy(alpha = 0.75f))
    }
}

private data class DeviceInfo(val platform: String, val ram: String, val storage: String, val android: String, val build: String, val kernel: String)

private fun readDeviceInfo(context: Context): DeviceInfo {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo()
    manager.getMemoryInfo(memory)
    val totalRam = memory.totalMem / (1024.0 * 1024 * 1024)
    val freeRam = memory.availMem / (1024.0 * 1024 * 1024)
    val stat = StatFs(context.filesDir.absolutePath)
    val freeStorage = stat.availableBytes / (1024.0 * 1024 * 1024)
    val totalStorage = stat.totalBytes / (1024.0 * 1024 * 1024)
    val platform = listOf(Build.MANUFACTURER, Build.MODEL, Build.HARDWARE, Build.BOARD)
        .filter { it.isNotBlank() && it.lowercase(Locale.ROOT) != "unknown" }
        .distinct().joinToString(" / ").ifBlank { "Не определена" }
    return DeviceInfo(
        platform,
        String.format(Locale.US, "%.1f ГБ всего · %.1f ГБ свободно", totalRam, freeRam),
        String.format(Locale.US, "%.1f ГБ свободно / %.1f ГБ", freeStorage, totalStorage),
        "Android " + Build.VERSION.RELEASE,
        Build.DISPLAY.ifBlank { Build.FINGERPRINT },
        System.getProperty("os.version") ?: "Недоступно"
    )
}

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
