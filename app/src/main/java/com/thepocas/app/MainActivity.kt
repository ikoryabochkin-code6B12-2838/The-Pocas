package com.thepocas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val page = Color(0xFFF1F6FA)
private val ink = Color(0xFF243348)
private val sub = Color(0xFF7C8B9D)
private val blue = Color(0xFF68BCEB)
private val red = Color(0xFFE98D9B)
private val glass = Color(0xCCFFFFFF)
private val line = Color(0xFFDCE8F1)

data class Skin(val name: String, val weapon: String, val rarity: String, val value: Int, val tint: Color)
data class CasePack(val name: String, val price: Int, val subtitle: String, val tint: Color)

private val catalog = listOf(
    Skin("Redline", "AK-47", "Classified", 850, Color(0xFFE88D9B)),
    Skin("Asiimov", "AWP", "Covert", 2400, Color(0xFFFFA66B)),
    Skin("Printstream", "M4A1-S", "Covert", 3100, Color(0xFF8CBFEA)),
    Skin("Howl", "M4A4", "Contraband", 12000, Color(0xFFE66F78)),
    Skin("Neo-Noir", "AWP", "Covert", 1900, Color(0xFFB49CEB)),
    Skin("Vulcan", "AK-47", "Covert", 4200, Color(0xFF6CA9D9)),
    Skin("Dragon Lore", "AWP", "Covert", 90000, Color(0xFFE4B66E)),
    Skin("Kill Confirmed", "USP-S", "Covert", 2600, Color(0xFFE97883)),
    Skin("Hyper Beast", "M4A1-S", "Covert", 1700, Color(0xFF73B8B4)),
    Skin("Mecha Industries", "Desert Eagle", "Classified", 650, Color(0xFFB9C8D6)),
    Skin("Nightwish", "AK-47", "Covert", 3600, Color(0xFFB58BE7)),
    Skin("Fever Dream", "AWP", "Classified", 720, Color(0xFF78A9D9)),
    Skin("Blue Phosphor", "MP9", "Classified", 1800, Color(0xFF70C5E8)),
    Skin("Chromatic Aberration", "AWP", "Covert", 2800, Color(0xFFE58EA9)),
    Skin("The Emperor", "M4A4", "Covert", 5200, Color(0xFFD7B16F)),
    Skin("Neon Rider", "AK-47", "Covert", 3900, Color(0xFFE47C9A)),
    Skin("Ocean Drive", "Five-SeveN", "Covert", 2100, Color(0xFF6BBED2)),
    Skin("Duality", "AK-47", "Classified", 980, Color(0xFFCE9B80))
)

private val cases = listOf(
    CasePack("STARTER", 250, "Первый шаг в коллекцию", Color(0xFF9FBED8)),
    CasePack("SKYLINE", 420, "Холодные оттенки", Color(0xFF75BDE5)),
    CasePack("ROSE", 550, "Розовая серия", Color(0xFFE89BAA)),
    CasePack("NEON", 700, "Яркие находки", Color(0xFFB49CEB)),
    CasePack("PRO", 950, "Для опытных коллекционеров", Color(0xFF83B6C9)),
    CasePack("ELITE", 1250, "Редкие предметы", Color(0xFFE3B47A)),
    CasePack("LEGEND", 1800, "Высокий класс", Color(0xFFE68D99)),
    CasePack("PREMIUM", 2400, "Премиальная подборка", Color(0xFF8BA9E5))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PocasApp() }
    }
}

@Composable
fun PocasApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("the_pocas_save", 0) }
    var tab by remember { mutableStateOf("Главная") }
    var balance by remember { mutableIntStateOf(prefs.getInt("balance", 2500)) }
    var inventory by remember {
        mutableStateOf(
            prefs.getString("inventory", "").orEmpty().split(",")
                .mapNotNull { it.toIntOrNull() }.mapNotNull { catalog.getOrNull(it) }
        )
    }
    var message by remember { mutableStateOf("Твоя коллекция начинается здесь") }
    var selected by remember { mutableStateOf<Skin?>(null) }
    var drop by remember { mutableStateOf<Skin?>(null) }
    var reveal by remember { mutableStateOf(false) }
    var upgradeTarget by remember { mutableStateOf<Skin?>(null) }

    LaunchedEffect(balance, inventory) {
        prefs.edit().putInt("balance", balance)
            .putString("inventory", inventory.joinToString(",") { catalog.indexOf(it).toString() })
            .apply()
    }

    fun openCase(pack: CasePack) {
        if (balance < pack.price) {
            message = "Не хватает игровой валюты"
            return
        }
        balance -= pack.price
        val pool = when (pack.name) {
            "STARTER" -> catalog.take(10)
            "SKYLINE" -> catalog.filter { it.tint.blue > it.tint.red }
            "ROSE" -> catalog.filter { it.tint.red > it.tint.blue }
            "NEON" -> catalog.filter { it.rarity == "Covert" }
            "PRO" -> catalog.filter { it.value >= 900 }
            "ELITE", "LEGEND", "PREMIUM" -> catalog.filter { it.value >= 1700 }
            else -> catalog
        }.ifEmpty { catalog }
        val result = pool[Random.nextInt(pool.size)]
        inventory = inventory + result
        drop = result
        reveal = false
        tab = "Открытие"
    }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF5AAFE0), secondary = Color(0xFFE68D9B),
        background = page, surface = Color.White, onSurface = ink
    )) {
        Column(Modifier.fillMaxSize().background(page)) {
            Header(balance)
            AnimatedContent(targetState = tab, label = "screen", modifier = Modifier.weight(1f)) { screen ->
                when (screen) {
                    "Главная" -> HomeScreen(balance, inventory.size, message, onCases = { tab = "Кейсы" }, onUpgrade = { tab = "Апгрейд" })
                    "Кейсы" -> CasesScreen(balance, onOpen = ::openCase)
                    "Инвентарь" -> InventoryScreen(
                        inventory = inventory,
                        onSelect = { selected = it },
                        onSell = { index ->
                            val item = inventory[index]
                            balance += item.value
                            inventory = inventory.toMutableList().also { it.removeAt(index) }
                            message = "${item.name} продан за ◈ ${item.value}"
                        },
                        onUpgrade = { item -> upgradeTarget = item; tab = "Апгрейд" }
                    )
                    "Апгрейд" -> UpgradeScreen(
                        balance = balance, item = upgradeTarget ?: inventory.lastOrNull(),
                        onUpgrade = { item ->
                            val index = inventory.indexOf(item)
                            if (index < 0) message = "Сначала выбери предмет в инвентаре"
                            else {
                                val next = catalog.filter { it.value > item.value }.minByOrNull { it.value }
                                if (next == null) message = "У предмета уже максимальный уровень"
                                else {
                                    val cost = (item.value * 0.35).toInt().coerceAtLeast(100)
                                    if (balance < cost) message = "Недостаточно средств: нужно ◈ $cost"
                                    else {
                                        balance -= cost
                                        inventory = inventory.toMutableList().also { it[index] = next }
                                        upgradeTarget = next
                                        message = "Улучшено: ${item.name} → ${next.name}"
                                    }
                                }
                            }
                        },
                        message = message,
                        onInventory = { tab = "Инвентарь" }
                    )
                    "Профиль" -> ProfileScreen(balance, inventory.size)
                    "Открытие" -> DropScreen(drop, reveal, onReveal = { reveal = true }, onInventory = { tab = "Инвентарь" }, onAgain = { tab = "Кейсы" })
                    else -> HomeScreen(balance, inventory.size, message, onCases = { tab = "Кейсы" }, onUpgrade = { tab = "Апгрейд" })
                }
            }
            NavigationBar(containerColor = Color(0xEFFFFFFF), tonalElevation = 0.dp) {
                listOf("Главная", "Кейсы", "Инвентарь", "Апгрейд", "Профиль").forEach { item ->
                    NavigationBarItem(
                        selected = tab == item, onClick = { tab = item },
                        icon = { Text(when (item) { "Главная" -> "⌂"; "Кейсы" -> "▦"; "Инвентарь" -> "◇"; "Апгрейд" -> "↗"; else -> "◉" }, fontSize = 19.sp) },
                        label = { Text(item, fontSize = 9.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF4B9FD2), selectedTextColor = Color(0xFF4B9FD2), indicatorColor = Color(0xFFDCEFFA), unselectedIconColor = sub, unselectedTextColor = sub)
                    )
                }
            }
        }
        selected?.let { skin ->
            AlertDialog(
                onDismissRequest = { selected = null },
                containerColor = Color.White,
                title = { Text(skin.name, color = ink, fontWeight = FontWeight.Bold) },
                text = { Text("${skin.weapon}\nРедкость: ${skin.rarity}\nОценка: ◈ ${skin.value}", color = sub) },
                confirmButton = { TextButton(onClick = { selected = null }) { Text("ЗАКРЫТЬ") } }
            )
        }
    }
}

@Composable
private fun Header(balance: Int) {
    Row(
        Modifier.fillMaxWidth().background(Color(0xF7FFFFFF)).padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("THE POCAS", color = ink, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
            Text("SKIN COLLECTION", color = sub, fontSize = 8.sp, letterSpacing = 1.8.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("БАЛАНС", color = sub, fontSize = 8.sp, letterSpacing = 1.sp)
            Text("◈ $balance", color = Color(0xFF4D9CCB), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeScreen(balance: Int, count: Int, message: String, onCases: () -> Unit, onUpgrade: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(
                Brush.linearGradient(listOf(Color(0xFFE1F3FC), Color(0xFFFBE8EC), Color.White))
            ).border(1.dp, Color.White, RoundedCornerShape(26.dp)).padding(22.dp)) {
                Text("ТВОЯ КОЛЛЕКЦИЯ", color = Color(0xFF669AB8), fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("Открывай новое.\nСобирай своё.", color = ink, fontSize = 29.sp, lineHeight = 33.sp, fontWeight = FontWeight.Black)
                Text("Лёгкий стеклянный стиль и коллекция редких находок.", color = sub, fontSize = 12.sp)
                Spacer(Modifier.height(18.dp))
                Button(onClick = onCases, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5CAFE0)), shape = RoundedCornerShape(14.dp)) {
                    Text("СМОТРЕТЬ КЕЙСЫ")
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("БАЛАНС", "◈ $balance", Modifier.weight(1f), blue)
                StatCard("ПРЕДМЕТОВ", count.toString(), Modifier.weight(1f), red)
            }
        }
        item { SectionTitle("БЫСТРЫЕ ДЕЙСТВИЯ") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile("Апгрейд", "↗", Modifier.weight(1f), onUpgrade, Color(0xFFE5F3FC))
                ActionTile("Кейсы", "▦", Modifier.weight(1f), onCases, Color(0xFFFBE9ED))
            }
        }
        item { Text(message, color = sub, fontSize = 11.sp) }
        item { SectionTitle("ПОПУЛЯРНЫЕ ПРЕДМЕТЫ") }
        items(catalog.take(5)) { SkinCard(it, compact = true, onClick = {}) }
    }
}

@Composable
private fun CasesScreen(balance: Int, onOpen: (CasePack) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("КЕЙСЫ", color = ink, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text("Выбирай набор и пополняй коллекцию игровой валютой.", color = sub, fontSize = 11.sp)
        }
        items(cases) { pack ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(glass)
                    .border(1.dp, Color.White, RoundedCornerShape(20.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CaseArtwork(pack.tint)
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(pack.name, color = ink, fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp)
                    Text(pack.subtitle, color = sub, fontSize = 10.sp)
                    Text("◈ ${pack.price}", color = Color(0xFF4C9CCB), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(onClick = { onOpen(pack) }, enabled = balance >= pack.price,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5CAFE0), disabledContainerColor = Color(0xFFE0E8EE)),
                    shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 13.dp, vertical = 9.dp)
                ) { Text("ОТКРЫТЬ", fontSize = 10.sp) }
            }
        }
    }
}

@Composable
private fun InventoryScreen(inventory: List<Skin>, onSelect: (Skin) -> Unit, onSell: (Int) -> Unit, onUpgrade: (Skin) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        item {
            Text("ИНВЕНТАРЬ", color = ink, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text("Предметов: ${inventory.size} · Нажми «Продать» или выбери апгрейд.", color = sub, fontSize = 11.sp)
        }
        if (inventory.isEmpty()) item { GlassCard { Text("Здесь пока пусто. Загляни в кейсы!", color = sub) } }
        itemsIndexed(inventory) { index, skin ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(glass).border(1.dp, Color.White, RoundedCornerShape(18.dp)).padding(10.dp)) {
                SkinCard(skin, compact = true, onClick = { onSelect(skin) })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onSell(index) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(8.dp)) {
                        Text("ПРОДАТЬ  ◈ ${skin.value}", color = Color(0xFFD66F80), fontSize = 10.sp)
                    }
                    Button(onClick = { onUpgrade(skin) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5CAFE0)), contentPadding = PaddingValues(8.dp)) {
                        Text("АПГРЕЙД", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpgradeScreen(balance: Int, item: Skin?, onUpgrade: (Skin) -> Unit, message: String, onInventory: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("АПГРЕЙД", color = ink, fontSize = 25.sp, fontWeight = FontWeight.Black)
        Text("Повышай ценность предмета за игровую валюту.", color = sub, fontSize = 11.sp)
        if (item == null) {
            GlassCard { Text("Выбери предмет в инвентаре, чтобы улучшить его.", color = sub) }
            Button(onClick = onInventory) { Text("ОТКРЫТЬ ИНВЕНТАРЬ") }
        } else {
            SkinCard(item, compact = false, onClick = {})
            val next = catalog.filter { it.value > item.value }.minByOrNull { it.value }
            val cost = (item.value * 0.35).toInt().coerceAtLeast(100)
            GlassCard {
                Text("СЛЕДУЮЩИЙ УРОВЕНЬ", color = sub, fontSize = 9.sp, letterSpacing = 1.sp)
                Text(next?.name ?: "Максимальный уровень", color = ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(if (next != null) "Стоимость: ◈ $cost  ·  Новая оценка: ◈ ${next.value}" else "У этого предмета уже максимальная оценка.", color = sub, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { onUpgrade(item) }, enabled = next != null && balance >= cost,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5CAFE0))) { Text("УЛУЧШИТЬ") }
            }
            Text(message, color = Color(0xFF5C9CC4), fontSize = 11.sp)
        }
    }
}

@Composable
private fun ProfileScreen(balance: Int, count: Int) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("ПРОФИЛЬ", color = ink, fontSize = 25.sp, fontWeight = FontWeight.Black)
        StatCard("ИГРОВОЙ БАЛАНС", "◈ $balance", Modifier.fillMaxWidth(), blue)
        StatCard("ПРЕДМЕТОВ В КОЛЛЕКЦИИ", count.toString(), Modifier.fillMaxWidth(), red)
        GlassCard { Text("THE POCAS · версия 0.2\nВсе предметы и валюта существуют только внутри симулятора.", color = sub, fontSize = 11.sp) }
    }
}

@Composable
private fun DropScreen(item: Skin?, revealed: Boolean, onReveal: () -> Unit, onInventory: () -> Unit, onAgain: () -> Unit) {
    val rotation by animateFloatAsState(if (revealed) 0f else -7f, animationSpec = tween(650, easing = FastOutSlowInEasing), label = "dropRotation")
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("КЕЙС ОТКРЫТ", color = Color(0xFF5B9FC9), fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(18.dp))
        AnimatedVisibility(visible = revealed, enter = fadeIn(tween(500)) + slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(650)), exit = fadeOut() + slideOutVertically()) {
            if (item != null) SkinCard(item, compact = false, onClick = {})
        }
        if (!revealed) {
            CaseArtwork(Color(0xFF8CC7E8), Modifier.size(190.dp).rotate(rotation))
            Spacer(Modifier.height(16.dp))
            Text("Твой предмет уже внутри", color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Нажми, чтобы увидеть выпадение", color = sub, fontSize = 11.sp)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onReveal, shape = RoundedCornerShape(14.dp)) { Text("ПОКАЗАТЬ ПРЕДМЕТ") }
        } else {
            Spacer(Modifier.height(14.dp))
            Text(item?.name ?: "", color = ink, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("Добавлено в инвентарь", color = sub, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onInventory, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("В ИНВЕНТАРЬ") }
            TextButton(onClick = onAgain) { Text("ЕЩЁ КЕЙС") }
        }
    }
}

@Composable
private fun SkinCard(skin: Skin, compact: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(glass)
            .border(1.dp, Color.White, RoundedCornerShape(17.dp)).clickable { onClick() }
            .padding(if (compact) 9.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkinArtwork(skin, Modifier.size(if (compact) 72.dp else 118.dp, if (compact) 58.dp else 96.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(skin.weapon.uppercase(), color = sub, fontSize = 9.sp, letterSpacing = 1.sp)
            Text(skin.name, color = ink, fontSize = if (compact) 14.sp else 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(skin.rarity.uppercase(), color = skin.tint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("◈ ${skin.value}", color = Color(0xFF4D9CCB), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SkinArtwork(skin: Skin, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(skin.tint.copy(alpha = .28f), Color.White, skin.tint.copy(alpha = .48f)))),
        contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth(.76f).height(7.dp).clip(CircleShape).background(skin.tint.copy(alpha = .8f)).rotate(-20f))
        Box(Modifier.size(34.dp).offset(x = 19.dp, y = (-12).dp).clip(CircleShape).background(Color.White.copy(alpha = .42f)))
        Box(Modifier.fillMaxWidth(.55f).height(2.dp).offset(y = 13.dp).background(Color.White.copy(alpha = .85f)).rotate(18f))
        Text("✦", color = skin.tint, fontSize = 27.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun CaseArtwork(tint: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(76.dp).clip(RoundedCornerShape(19.dp)).background(Brush.linearGradient(listOf(tint.copy(alpha = .35f), Color.White, tint.copy(alpha = .55f)))).border(1.dp, Color.White, RoundedCornerShape(19.dp)), contentAlignment = Alignment.Center) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = .42f)).rotate(18f))
        Text("✦", color = tint, fontSize = 28.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier, tint: Color) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(glass).border(1.dp, Color.White, RoundedCornerShape(18.dp)).padding(15.dp)) {
        Text(title, color = sub, fontSize = 9.sp, letterSpacing = .8.sp)
        Text(value, color = tint, fontSize = 18.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun ActionTile(title: String, icon: String, modifier: Modifier, onClick: () -> Unit, tint: Color) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(tint).clickable { onClick() }.padding(17.dp)) {
        Text(icon, color = ink, fontSize = 25.sp)
        Text(title, color = ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(glass).border(1.dp, Color.White, RoundedCornerShape(19.dp)).padding(17.dp), content = content)
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
}
