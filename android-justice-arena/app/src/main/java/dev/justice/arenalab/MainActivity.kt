package dev.justice.arenalab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.InetAddress
import kotlin.math.hypot
import kotlin.random.Random

private val Bg = Color(0xFF090A12)
private val Panel = Color(0xFF151827)
private val Purple = Color(0xFF9B6CFF)
private val Cyan = Color(0xFF52E5FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JusticeLab() }
    }
}

@Composable
private fun JusticeLab() {
    var autoAim by remember { mutableStateOf(true) }
    var autoDodge by remember { mutableStateOf(true) }
    var autoFire by remember { mutableStateOf(true) }
    var running by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }
    var dnsStatus by remember { mutableStateOf("Не проверялся") }
    var dnsBusy by remember { mutableStateOf(false) }
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var enemyX by remember { mutableFloatStateOf(0.5f) }
    var enemyY by remember { mutableFloatStateOf(0.24f) }
    var bulletX by remember { mutableFloatStateOf(0.25f) }
    var bulletY by remember { mutableFloatStateOf(0.57f) }
    var hint by remember { mutableStateOf("Симуляция запущена — это отдельная мини-арена.") }

    LaunchedEffect(running, autoAim, autoDodge, autoFire) {
        while (true) {
            if (running) {
                enemyX = (enemyX + Random.nextFloat() * 0.12f - 0.06f).coerceIn(0.12f, 0.88f)
                bulletY += 0.045f
                if (bulletY > 0.88f) {
                    bulletY = 0.35f
                    bulletX = enemyX
                }
                if (autoAim && autoFire && Random.nextFloat() > 0.72f) score += 1
                if (autoDodge && bulletY > 0.65f && kotlin.math.abs(playerX - bulletX) < 0.22f) {
                    playerX = if (playerX > 0.5f) 0.22f else 0.78f
                    hint = "Auto Dodge: уклонение от снаряда!"
                } else if (autoAim) {
                    hint = "Auto Aim: цель отслеживается в тренировочной арене."
                }
            }
            delay(180)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Purple, secondary = Cyan
    )) {
        Column(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17132B), Bg)))
                .verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("JUSTICE", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("ARENA LAB  •  ANDROID", color = Cyan, fontSize = 11.sp, letterSpacing = 2.sp)
                }
                Surface(color = Color(0xFF20352F), shape = RoundedCornerShape(50)) {
                    Text("● OFFLINE SIM", color = Color(0xFF7CFFB2), modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 10.sp)
                }
            }

            Surface(color = Panel, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("TRAINING ARENA", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("SCORE  $score", color = Cyan, fontWeight = FontWeight.Bold)
                    }
                    Canvas(Modifier.fillMaxWidth().height(270.dp).background(Color(0xFF0D1020), RoundedCornerShape(14.dp))) {
                        val w = size.width; val h = size.height
                        for (i in 1..5) drawLine(Color(0xFF242A43), Offset(w * i / 6f, 0f), Offset(w * i / 6f, h), 1f)
                        for (i in 1..4) drawLine(Color(0xFF242A43), Offset(0f, h * i / 5f), Offset(w, h * i / 5f), 1f)
                        drawCircle(Color(0xFFFA6A83), 16f, Offset(w * enemyX, h * enemyY))
                        drawCircle(Cyan, 12f, Offset(w * bulletX, h * bulletY))
                        drawCircle(Purple, 19f, Offset(w * playerX, h * 0.84f))
                        drawCircle(Purple.copy(alpha = .18f), 34f, Offset(w * playerX, h * 0.84f))
                        if (autoAim) drawLine(Purple.copy(alpha = .7f), Offset(w * playerX, h * .84f), Offset(w * enemyX, h * enemyY), 2f)
                    }
                    Text(hint, color = Color.LightGray, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) {
                            Text(if (running) "ПАУЗА" else "СТАРТ")
                        }
                        OutlinedButton(onClick = { score = 0; playerX = .5f; bulletY = .57f }, modifier = Modifier.weight(1f)) {
                            Text("СБРОС")
                        }
                    }
                }
            }

            Text("MODULES", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            ModuleToggle("AUTO AIM", "Наведение на цель внутри симулятора", autoAim) { autoAim = it }
            ModuleToggle("AUTO DODGE", "Автоуклонение от тренировочных снарядов", autoDodge) { autoDodge = it }
            ModuleToggle("AUTO FIRE", "Автоматический выстрел в мини-арене", autoFire) { autoFire = it }

            Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DNS LATENCY CHECK", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Проверяет время DNS-запроса устройства. Не меняет системный DNS и не подключается к Brawl Stars.", color = Color.LightGray, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(dnsStatus, color = Cyan, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        Button(enabled = !dnsBusy, onClick = {
                            dnsBusy = true
                        }) { Text(if (dnsBusy) "ТЕСТ..." else "ПРОВЕРИТЬ") }
                    }
                    LaunchedEffect(dnsBusy) {
                        if (dnsBusy) {
                            dnsStatus = try {
                                val ms = withContext(Dispatchers.IO) {
                                    val start = System.nanoTime()
                                    InetAddress.getByName("www.google.com")
                                    (System.nanoTime() - start) / 1_000_000
                                }
                                "DNS lookup: ${ms} ms"
                            } catch (_: Exception) { "Не удалось выполнить DNS-запрос" }
                            dnsBusy = false
                        }
                    }
                }
            }
            Text("Это самостоятельный тренировочный симулятор. Он не читает экран, не управляет Brawl Stars и не взаимодействует с игрой.", color = Color(0xFF9296AA), fontSize = 11.sp)
        }
    }
}

@Composable
private fun ModuleToggle(title: String, description: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(description, color = Color.LightGray, fontSize = 11.sp)
            }
            Switch(checked = checked, onCheckedChange = onChecked)
        }
    }
}
