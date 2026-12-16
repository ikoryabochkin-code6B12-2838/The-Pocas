package com.thepocas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val bg = Color(0xFF090B12)
private val panel = Color(0xFF171D2B)
private val cyan = Color(0xFF65D9FF)
private val muted = Color(0xFF929BB0)

data class Skin(val name: String, val weapon: String, val rarity: String, val value: Int)

private val catalog = listOf(
    Skin("Redline", "AK-47", "Classified", 850),
    Skin("Asiimov", "AWP", "Covert", 2400),
    Skin("Printstream", "M4A1-S", "Covert", 3100),
    Skin("Howl", "M4A4", "Contraband", 12000),
    Skin("Neo-Noir", "AWP", "Covert", 1900),
    Skin("Vulcan", "AK-47", "Covert", 4200),
    Skin("Dragon Lore", "AWP", "Covert", 90000),
    Skin("Kill Confirmed", "USP-S", "Covert", 2600),
    Skin("Hyper Beast", "M4A1-S", "Covert", 1700),
    Skin("Mecha Industries", "Desert Eagle", "Classified", 650)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PocasApp() }
    }
}

@Composable
fun PocasApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("the_pocas_save", 0) }
    var tab by remember { mutableStateOf("Главная") }
    var balance by remember { mutableIntStateOf(prefs.getInt("balance", 2500)) }
    var inventory by remember {
        mutableStateOf(prefs.getString("inventory", "")!!.split(",")
            .mapNotNull { it.toIntOrNull() }
            .mapNotNull { catalog.getOrNull(it) })
    }
    LaunchedEffect(balance, inventory) {
        prefs.edit().putInt("balance", balance)
            .putString("inventory", inventory.joinToString(",") { catalog.indexOf(it).toString() })
            .apply()
    }
    var message by remember { mutableStateOf("Добро пожаловать в THE POCAS") }
    var selected by remember { mutableStateOf<Skin?>(null) }

    MaterialTheme(colorScheme = darkColorScheme(primary = cyan, background = bg, surface = panel)) {
        Column(Modifier.fillMaxSize().background(bg)) {
            Row(Modifier.fillMaxWidth().background(Color(0xFF0D111B)).padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("THE POCAS", fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("SKIN COLLECTION SIMULATOR", color = muted, fontSize = 8.sp, letterSpacing = 1.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("БАЛАНС", color = muted, fontSize = 9.sp)
                    Text("◈ $balance", color = cyan, fontWeight = FontWeight.Bold)
                }
            }

            when (tab) {
                "Главная" -> LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item {
                        Column(Modifier.fillMaxWidth().background(
                            Brush.linearGradient(listOf(Color(0xFF28345B), Color(0xFF35234F))),
                            RoundedCornerShape(22.dp)).padding(20.dp)) {
                            Text("СОБИРАЙ СВОЮ КОЛЛЕКЦИЮ", color = Color(0xFFB8C8FF), fontSize = 10.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("ОТКРЫВАЙ.\nСОБИРАЙ.\nУЛУЧШАЙ.", fontSize = 27.sp, lineHeight = 30.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { tab = "Кейсы" }) { Text("ОТКРЫТЬ КЕЙСЫ") }
                        }
                    }
                    item { Text("ПОПУЛЯРНЫЕ ПРЕДМЕТЫ", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp) }
                    items(catalog.take(5)) { SkinRow(it) { selected = it } }
                }
                "Кейсы" -> LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item {
                        Text("МАГАЗИН КЕЙСОВ", fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text("Только игровая валюта. Никаких реальных платежей.", color = muted, fontSize = 11.sp)
                    }
                    items(listOf("STARTER CASE" to 250, "NEON CASE" to 600, "ELITE CASE" to 1200)) { case ->
                        Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(18.dp)) {
                            Text(case.first, fontWeight = FontWeight.Black, fontSize = 17.sp)
                            Text("Случайный предмет из коллекции", color = muted, fontSize = 11.sp)
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("◈ ${case.second}", color = cyan, fontWeight = FontWeight.Bold)
                                Button(onClick = {
                                    if (balance >= case.second) {
                                        balance -= case.second
                                        val drop = catalog[Random.nextInt(catalog.size)]
                                        inventory = inventory + drop
                                        message = "Выпало: ${drop.weapon} | ${drop.name}"
                                        tab = "Результат"
                                    } else message = "Недостаточно игровой валюты"
                                }) { Text("ОТКРЫТЬ") }
                            }
                        }
                    }
                    item { Text(message, color = cyan, fontSize = 12.sp) }
                }
                "Инвентарь" -> LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { Text("МОЯ КОЛЛЕКЦИЯ", fontSize = 22.sp, fontWeight = FontWeight.Black) }
                    item { Text("Предметов: ${inventory.size}", color = muted, fontSize = 11.sp) }
                    if (inventory.isEmpty()) item { Text("Пока пусто. Открой первый кейс!", color = muted) }
                    items(inventory) { SkinRow(it) { selected = it } }
                }
                "Профиль" -> Column(Modifier.weight(1f).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ПРОФИЛЬ", fontSize = 22.sp, fontWeight = FontWeight.Black)
                    InfoCard("ИГРОВОЙ БАЛАНС", "◈ $balance")
                    InfoCard("ПРЕДМЕТОВ В КОЛЛЕКЦИИ", inventory.size.toString())
                    InfoCard("УРОВЕНЬ", "1 · НОВИЧОК")
                    Text("Валюта и предметы существуют только внутри симулятора.", color = muted, fontSize = 11.sp)
                }
                "Результат" -> Column(Modifier.weight(1f).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("КЕЙС ОТКРЫТ!", color = cyan, fontSize = 12.sp, letterSpacing = 2.sp)
                    Text(message, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = { tab = "Инвентарь" }) { Text("В ИНВЕНТАРЬ") }
                    TextButton(onClick = { tab = "Кейсы" }) { Text("ЕЩЁ ОДИН КЕЙС") }
                }
            }

            NavigationBar(containerColor = Color(0xFF101522)) {
                listOf("Главная", "Кейсы", "Инвентарь", "Профиль").forEach { item ->
                    NavigationBarItem(selected = tab == item, onClick = { tab = item },
                        icon = { Text(when (item) { "Главная" -> "⌂"; "Кейсы" -> "▣"; "Инвентарь" -> "◇"; else -> "◉" }, fontSize = 20.sp) },
                        label = { Text(item, fontSize = 10.sp) })
                }
            }
        }
        selected?.let { skin ->
            AlertDialog(onDismissRequest = { selected = null }, title = { Text(skin.name) },
                text = { Text("${skin.weapon}\nРедкость: ${skin.rarity}\nОценка: ◈ ${skin.value} игровой валюты") },
                confirmButton = { TextButton(onClick = { selected = null }) { Text("ЗАКРЫТЬ") } })
        }
    }
}

@Composable
fun SkinRow(skin: Skin, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(16.dp)).clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(62.dp).background(Brush.linearGradient(listOf(Color(0xFF283C58), Color(0xFF563B70))), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center) { Text("✦", color = cyan, fontSize = 28.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(skin.weapon, color = muted, fontSize = 10.sp)
            Text(skin.name, fontWeight = FontWeight.Bold)
            Text(skin.rarity.uppercase(), color = Color(0xFFB18CFF), fontSize = 9.sp)
        }
        Text("◈ ${skin.value}", color = cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun InfoCard(title: String, value: String) {
    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(16.dp)).padding(18.dp)) {
        Text(title, color = muted, fontSize = 10.sp)
        Text(value, color = cyan, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}
