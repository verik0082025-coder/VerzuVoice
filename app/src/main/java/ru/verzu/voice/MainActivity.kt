package ru.verzu.voice

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.core.content.ContextCompat
import ru.verzu.voice.audio.AudioEngine
import ru.verzu.voice.audio.VoiceDsp

private val Night = Color(0xFF090B12)
private val Panel = Color(0xFF151A27)
private val Accent = Color(0xFF8B5CF6)
private val Muted = Color(0xFF9AA3B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Night, surface = Panel, primary = Accent,
                onBackground = Color.White, onSurface = Color.White
            )) {
                VoiceHome(
                    hasMicPermission = {
                        ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                    }
                )
            }
        }
    }
}

@Composable
private fun VoiceHome(hasMicPermission: () -> Boolean) {
    val engine = remember { AudioEngine() }
    var running by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Готов к проверке микрофона") }
    var noiseOn by remember { mutableStateOf(true) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            running = engine.start()
            status = if (running) "Микрофон обрабатывается — надень наушники" else "Не удалось запустить аудиоустройство"
        } else {
            status = "Нет разрешения на микрофон"
        }
    }
    val presets = listOf(
        "Оригинал" to VoiceDsp.Preset.CLEAN,
        "Осёл" to VoiceDsp.Preset.DONKEY,
        "Minecraft" to VoiceDsp.Preset.MINECRAFT,
        "Монстр" to VoiceDsp.Preset.MONSTER,
        "Мультяшный" to VoiceDsp.Preset.CARTOON
    )
    var selected by remember { mutableStateOf(VoiceDsp.Preset.CARTOON) }
    var drive by remember { mutableFloatStateOf(0.35f) }

    engine.preset = selected
    engine.drive = drive
    engine.noiseSuppression = noiseOn
    DisposableEffect(engine) {
        onDispose { engine.stop() }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Night) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("VERZU", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Text("VOICE", color = Accent, fontSize = 30.sp, fontWeight = FontWeight.Black)
                }
                Box(modifier = Modifier.background(Color(0xFF20283A), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text("AUDIO TEST 0.3", color = Color(0xFFC4B5FD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ГОЛОСОВОЙ ПРОФИЛЬ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text(presets.first { it.second == selected }.first, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Выбирай эффект во время работы микрофона", color = Muted, fontSize = 12.sp)
                presets.chunked(3).forEach { line ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        line.forEach { (label, preset) ->
                            val active = selected == preset
                            Box(
                                modifier = Modifier.weight(1f)
                                    .background(if (active) Accent.copy(alpha = 0.28f) else Color(0xFF202638), RoundedCornerShape(12.dp))
                                    .clickable { selected = preset; engine.preset = preset }
                                    .padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (active) Color(0xFFD8CCFF) else Color.White, fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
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
                Text("ШУМОПОДАВЛЕНИЕ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (noiseOn) "Фоновый шум: фильтр включён" else "Фоновый шум: фильтр выключен", color = Color.White, fontSize = 13.sp)
                        Text("Используется системный фильтр Android, если он поддерживается устройством", color = Muted, fontSize = 11.sp)
                    }
                    Button(
                        onClick = {
                            noiseOn = !noiseOn
                            engine.noiseSuppression = noiseOn
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (noiseOn) Accent else Color(0xFF30384A)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (noiseOn) "ВКЛ" else "ВЫКЛ") }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("ИНТЕНСИВНОСТЬ ЭФФЕКТА", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Обработка голоса", color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text("${(drive * 100).toInt()}%", color = Color(0xFFC4B5FD), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Slider(value = drive, onValueChange = { drive = it })
            }

            Button(
                onClick = {
                    if (running) {
                        engine.stop()
                        running = false
                        status = "Обработка остановлена"
                    } else if (hasMicPermission()) {
                        running = engine.start()
                        status = if (running) "Микрофон обрабатывается — надень наушники" else "Не удалось запустить аудиоустройство"
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFFB45309) else Accent),
                shape = RoundedCornerShape(15.dp)
            ) {
                Text(if (running) "ОСТАНОВИТЬ ОБРАБОТКУ" else "ЗАПУСТИТЬ ЖИВОЙ ТЕСТ", fontWeight = FontWeight.Bold)
            }

            Column(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF211B35), RoundedCornerShape(18.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(if (running) "МИКРОФОН АКТИВЕН" else "СТАТУС", color = Color(0xFFC4B5FD), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(status, color = Color.White, fontSize = 13.sp)
                Text("Надень наушники, чтобы избежать эха. Шумоподавление зависит от поддержки системного фильтра телефоном. Это обработка внутри VERZU VOICE; Android не позволяет обычному приложению подменять микрофон Roblox.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            }

            Spacer(Modifier.height(8.dp))
            Text("VERZU LABS  •  ANDROID", color = Color(0xFF626B7D), fontSize = 10.sp, letterSpacing = 1.5.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}
