package com.geckotouch.displaycheck

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.StatFs
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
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

@Composable
private fun DisplayCheckApp(context: Context) {
    var tab by remember { mutableIntStateOf(0) }
    val info = remember { readDeviceInfo(context) }
    MaterialTheme(colorScheme = lightColorScheme(primary = OfficeGreen, secondary = BrandGreen, background = Page)) {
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
                    item {
                        Text("DisplayCheck не подменяет неизвестные характеристики предположениями. Для каждого параметра будут указаны источник и статус доступности.", color = Ink, fontSize = 12.sp)
                    }
                } else {
                    item { Heading("Тестирование") }
                    item { InfoCard("Матрица", "Подготовка тестов", "Чёрный, белый, RGB, серый, градиенты и дефектные пиксели") }
                    item { InfoCard("Сенсор", "Подготовка тестов", "Мультитач, края, углы, траектории и фантомные касания") }
                    item { InfoCard("Порты", "Требуется внешнее оборудование", "HDMI, USB-C и другие интерфейсы") }
                }
            }
        }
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
