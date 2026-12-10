package ru.verzu.voice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF090B12)
private val Panel = Color(0xFF151A27)
private val Accent = Color(0xFF8B5CF6)
private val Muted = Color(0xFF9AA3B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Night,
                surface = Panel,
                primary = Accent,
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                VoiceHome()
            }
        }
    }
}

@Composable
private fun VoiceHome() {
    val presets = listOf("Обычный", "Робот", "Низкий", "Высокий", "Монстр")
    var selected by remember { mutableStateOf("Обычный") }
    var pitch by remember { mutableFloatStateOf(0f) }
    var tone by remember { mutableFloatStateOf(0.5f) }
    var noiseGate by remember { mutableFloatStateOf(0.2f) }

    Surface(modifier = Modifier.fillMaxSize(), color = Night) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("VERZU", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Text("VOICE", color = Accent, fontSize = 30.sp, fontWeight = FontWeight.Black)
                }
                Box(modifier = Modifier.background(Color(0xFF20283A), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text("BETA 0.1", color = Color(0xFFC4B5FD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ГОЛОСОВОЙ ПРОФИЛЬ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text(selected, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Выбери характер звучания", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(2.dp))
                presets.chunked(3).forEach { line ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        line.forEach { preset ->
                            val active = selected == preset
                            Box(
                                modifier = Modifier.weight(1f)
                                    .background(if (active) Accent.copy(alpha = 0.24f) else Color(0xFF202638), RoundedCornerShape(12.dp))
                                    .clickable { selected = preset }
                                    .padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(preset, color = if (active) Color(0xFFD8CCFF) else Color.White, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                        repeat(3 - line.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("НАСТРОЙКА ЗВУКА", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                SliderSetting("Высота голоса", "\${(pitch * 12).toInt()} st", pitch, -1f, 1f) { pitch = it }
                SliderSetting("Тембр", "\${(tone * 100).toInt()}%", tone, 0f, 1f) { tone = it }
                SliderSetting("Шумоподавление", "\${(noiseGate * 100).toInt()}%", noiseGate, 0f, 1f) { noiseGate = it }
            }

            Column(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF211B35), RoundedCornerShape(18.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("ПЕРВЫЙ ЭТАП", color = Color(0xFFC4B5FD), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Интерфейс и структура проекта созданы.", color = Color.White, fontSize = 14.sp)
                Text("Следующий этап — подключение обработки микрофона и тестирование внутри VERZU VOICE. Подмена микрофона в SIM/WhatsApp/Telegram обычному приложению Android недоступна без поддержки системы или самих приложений.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }

            Spacer(Modifier.weight(1f))
            Text("VERZU LABS  •  ANDROID", color = Color(0xFF626B7D), fontSize = 10.sp, letterSpacing = 1.5.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun SliderSetting(
    title: String,
    valueLabel: String,
    value: Float,
    minimum: Float,
    maximum: Float,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(valueLabel, color = Color(0xFFC4B5FD), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = minimum..maximum)
    }
}
