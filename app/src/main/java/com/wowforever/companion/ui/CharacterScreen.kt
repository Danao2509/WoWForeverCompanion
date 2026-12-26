package com.wowforever.companion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Work
import coil.compose.AsyncImage
import com.wowforever.companion.BuildConfig
import com.wowforever.companion.data.CharacterApi
import kotlinx.coroutines.launch
import org.json.JSONObject
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF10131B)
private val Panel = Color(0xFF1A202C)
private val Panel2 = Color(0xFF222A38)
private val Gold = Color(0xFFD8B56D)
private val Muted = Color(0xFF9AA5B5)
private val Purple = Color(0xFF9D8BDB)
private const val DEFAULT_API_BASE_URL = "https://wow-forever-companion-api.onrender.com"

@Composable
fun WowTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Night, surface = Panel, onSurface = Color.White)) { content() }
}

@Composable
fun CharacterScreen() {
    var selected by remember { mutableStateOf("Fiche") }
    val tabs = listOf("Fiche", "Armurerie", "Stats", "Métiers")
    Surface(Modifier.fillMaxSize(), color = Night) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("AZEROTH COMPANION", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("WoW Forever", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(Modifier.clip(CircleShape).background(Panel2).padding(10.dp)) { Icon(Icons.Rounded.AutoAwesome, null, tint = Gold) }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEach { tab ->
                    val active = selected == tab
                    Surface(onClick = { selected = tab }, color = if (active) Gold.copy(alpha = .16f) else Panel, shape = RoundedCornerShape(22.dp), border = if (active) androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .65f)) else null) {
                        Text(tab, Modifier.padding(horizontal = 18.dp, vertical = 10.dp), color = if (active) Gold else Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            when (selected) {
                "Fiche" -> ProfileTab()
                "Armurerie" -> ArmoryTab()
                "Stats" -> StatsTab()
                else -> ProfessionsTab()
            }
        }
    }
}

@Composable
private fun ProfileTab() {
    var selectedPage by remember { mutableStateOf("PERSONNAGE") }
    var hd by remember { mutableStateOf(true) }
    var characterScale by remember { mutableFloatStateOf(1f) }
    var characterOffsetX by remember { mutableFloatStateOf(0f) }
    var characterOffsetY by remember { mutableFloatStateOf(0f) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("wow_companion", android.content.Context.MODE_PRIVATE) }
    var apiBaseUrl by remember { mutableStateOf(prefs.getString("api_base_url", DEFAULT_API_BASE_URL).orEmpty().ifBlank { DEFAULT_API_BASE_URL }) }
    var profile by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val left = listOf("HEAD", "NECK", "SHOULDER", "BACK", "CHEST", "SHIRT", "TABARD", "WRIST")
    val right = listOf("HANDS", "WAIST", "LEGS", "FEET", "FINGER_1", "FINGER_2", "TRINKET_1", "TRINKET_2")
    fun refresh() {
        scope.launch {
            loading = true
            error = null
            try {
                profile = CharacterApi.load(apiBaseUrl, "Elonye", "Holylight", "eu")
            } catch (e: Exception) {
                error = e.message ?: "Impossible de charger le personnage."
            } finally { loading = false }
        }
    }
    LaunchedEffect(Unit) { refresh() }
    val p = profile?.optJSONObject("profile")
    val items = profile?.optJSONObject("equipment")?.optJSONArray("equipped_items")
    val itemMap = remember(items) {
        buildMap<String, JSONObject> {
            if (items != null) for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val key = item.optJSONObject("slot")?.optString("type").orEmpty()
                put(key, item)
            }
        }
    }
    val mediaAssets = profile?.optJSONObject("media")?.optJSONArray("assets")
    val characterImage = remember(mediaAssets, hd) {
        var found: String? = null
        if (mediaAssets != null) for (i in 0 until mediaAssets.length()) {
            val asset = mediaAssets.optJSONObject(i) ?: continue
            val key = asset.optString("key")
            if (key == "main-raw" || key == "main") {
                found = asset.optString("value").takeIf { it.startsWith("http") }
                if (found != null) break
            }
        }
        found ?: profile?.optString("image")?.takeIf { it.startsWith("http") }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(Color(0xFF100D0C))) {
        Row(Modifier.fillMaxWidth().height(62.dp).background(Color(0xFF382725)).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("☰", color = Color.White, fontSize = 25.sp)
            Text("W", color = Color(0xFFFFC629), fontSize = 34.sp, fontWeight = FontWeight.Black)
            Icon(Icons.Rounded.Person, null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Box(Modifier.fillMaxWidth().height(if (apiBaseUrl.isBlank()) 220.dp else 105.dp).background(Brush.verticalGradient(listOf(Color(0xFF49352B), Color(0xFF211A17)))).padding(start = 20.dp, top = 22.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(p?.optString("name")?.takeIf { it.isNotBlank() } ?: "Elonye Holylight", color = Color(0xFFF4F0E9), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                val level = p?.optInt("level", 33) ?: 33
                val race = p?.optJSONObject("race")?.optString("name") ?: "Humain"
                val clazz = p?.optJSONObject("character_class")?.optString("name") ?: "Prêtresse"
                Text("$level  $race  $clazz - Normal", color = Color.White, fontSize = 15.sp)
                if (loading) Text("Synchronisation Blizzard…", color = Color(0xFFFFD65A), fontSize = 11.sp)
                error?.let { Text(it, color = Color(0xFFFF8B80), fontSize = 11.sp, maxLines = 2) }
                if (apiBaseUrl.isBlank()) {
                    OutlinedTextField(value = apiBaseUrl, onValueChange = { apiBaseUrl = it }, label = { Text("URL HTTPS du serveur API") }, singleLine = true)
                    TextButton(onClick = { prefs.edit().putString("api_base_url", apiBaseUrl.trim()).apply(); refresh() }) { Text("Enregistrer le serveur et synchroniser", color = Color(0xFFFFC629)) }
                }
                if (profile == null && !loading) TextButton(onClick = { refresh() }) { Text("Réessayer", color = Color(0xFFFFC629)) }
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).background(Color(0xFF211A17)).padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            listOf("PERSONNAGE", "COLLECTIONS", "JOUEUR CONTRE JOUEUR").forEach { label ->
                Column(Modifier.clickable { selectedPage = label }.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(label, color = if (selectedPage == label) Color.White else Color(0xFFFFC629), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Box(Modifier.fillMaxWidth().height(3.dp).background(if (selectedPage == label) Color(0xFFFFC629) else Color.Transparent))
                }
            }
        }
        if (selectedPage == "PERSONNAGE") {
            Box(Modifier.fillMaxWidth().height(520.dp).background(Brush.verticalGradient(listOf(Color(0xFF3B342A), Color(0xFF24211B), Color(0xFF100D0C))))) {
                Row(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(Modifier.width(62.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        left.forEachIndexed { i, key -> GearSlot(key.toSlotLabel(), i, itemMap[key], showLabel = false) }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        if (characterImage != null) AsyncImage(model = characterImage, contentDescription = "Personnage Elonye Holylight", modifier = Modifier.fillMaxWidth().height(500.dp)
                                .pointerInput(Unit) { detectTransformGestures { _, pan, zoom, _ ->
                                    characterScale = (characterScale * zoom).coerceIn(1f, 10f)
                                    characterOffsetX += pan.x
                                    characterOffsetY += pan.y
                                } }
                                .pointerInput(Unit) { detectTapGestures(onDoubleTap = {
                                    characterScale = 1f; characterOffsetX = 0f; characterOffsetY = 0f
                                }) }
                                .graphicsLayer {
                                    scaleX = characterScale
                                    scaleY = characterScale
                                    translationX = characterOffsetX
                                    translationY = characterOffsetY
                                })
                        else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Person, null, tint = Color(0xFFD4C2A4), modifier = Modifier.size(205.dp))
                            Text("Aperçu 3D indisponible", color = Color(0xFFBDAE96), fontSize = 10.sp)
                        }
                    }
                    Column(Modifier.width(62.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        right.forEachIndexed { i, key -> GearSlot(key.toSlotLabel(), i + 8, itemMap[key], showLabel = false) }
                    }
                }
                Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    listOf("MAIN_HAND", "OFF_HAND", "RANGED").forEachIndexed { i, key -> val item = itemMap[key]; GearSlot(key.toSlotLabel(), i + 16, item, compact = true, showLabel = false) }
                }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFF1B1512)).padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("HD", color = Color(0xFFFFC629), fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("Pincer pour zoomer jusqu'à ×10 · Double toucher pour réinitialiser", color = Color(0xFFBDAE96), fontSize = 9.sp)
                TextButton(onClick = { refresh() }) { Text("↻ Actualiser", color = Color(0xFFFFC629), fontSize = 12.sp) }
            }
        } else {
            Box(Modifier.fillMaxWidth().height(300.dp).padding(20.dp), contentAlignment = Alignment.Center) { Text("Données de cette section à synchroniser.", color = Muted) }
        }
    }
}

private fun String.toSlotLabel(): String = when (this) {
    "HEAD" -> "Tête"; "NECK" -> "Cou"; "SHOULDER" -> "Épaules"; "BACK" -> "Dos"; "CHEST" -> "Torse"
    "SHIRT" -> "Chemise"; "TABARD" -> "Tabard"; "WRIST" -> "Poignets"; "HANDS" -> "Mains"; "WAIST" -> "Taille"
    "LEGS" -> "Jambes"; "FEET" -> "Pieds"; "FINGER_1" -> "1er anneau"; "FINGER_2" -> "2e anneau"
    "TRINKET_1" -> "1er bijou"; "TRINKET_2" -> "2e bijou"; "MAIN_HAND" -> "Main droite"; "OFF_HAND" -> "Main gauche"; else -> "À distance"
}

@Composable
private fun ArmoryTab() {
    val context = LocalContext.current
    var profile by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("wow_companion", android.content.Context.MODE_PRIVATE) }
    val apiUrl = prefs.getString("api_base_url", DEFAULT_API_BASE_URL).orEmpty().ifBlank { DEFAULT_API_BASE_URL }
    fun load() {
        scope.launch {
            loading = true; error = null
            try { profile = CharacterApi.load(apiUrl, "Elonye", "Holylight", "eu") }
            catch (e: Exception) { error = e.message ?: "Erreur de synchronisation" }
            finally { loading = false }
        }
    }
    LaunchedEffect(Unit) { load() }
    val items = profile?.optJSONObject("equipment")?.optJSONArray("equipped_items")
    val itemMap = remember(items) {
        buildMap<String, JSONObject> {
            if (items != null) for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                put(item.optJSONObject("slot")?.optString("type").orEmpty(), item)
            }
        }
    }
    val slots = listOf(
        "HEAD" to "Tête", "NECK" to "Cou", "SHOULDER" to "Épaules", "BACK" to "Dos",
        "CHEST" to "Torse", "SHIRT" to "Chemise", "TABARD" to "Tabard", "WRIST" to "Poignets",
        "HANDS" to "Mains", "WAIST" to "Taille", "LEGS" to "Jambes", "FEET" to "Pieds",
        "FINGER_1" to "1er anneau", "FINGER_2" to "2e anneau", "TRINKET_1" to "1er bijou",
        "TRINKET_2" to "2e bijou", "MAIN_HAND" to "Main droite", "OFF_HAND" to "Main gauche", "RANGED" to "À distance"
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionTitle("ARMURERIE", "Elonye Holylight · 19 emplacements")
                Text("${itemMap.size} objets équipés", color = Muted, fontSize = 11.sp)
            }
            TextButton(onClick = { load() }, enabled = !loading) { Text(if (loading) "…" else "↻ Actualiser", color = Gold) }
        }
        if (error != null) Text(error!!, color = Color(0xFFFF8B80), fontSize = 12.sp)
        if (loading && profile == null) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold)
        // Répartition en deux colonnes, avec un espacement compact pour se rapprocher de l'armurerie Blizzard.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                slots.take(8).forEachIndexed { index, pair -> GearSlot(pair.second, index, itemMap[pair.first]) }
                slots.drop(16).forEachIndexed { index, pair -> GearSlot(pair.second, index + 16, itemMap[pair.first]) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                slots.subList(8, 16).forEachIndexed { index, pair -> GearSlot(pair.second, index + 8, itemMap[pair.first]) }
            }
        }
        if (!loading && profile != null && itemMap.isEmpty()) Text("Aucun équipement n'a été retourné par Blizzard.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun StatsTab() {
    val context = LocalContext.current
    var data by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("wow_companion", android.content.Context.MODE_PRIVATE) }
    val apiUrl = prefs.getString("api_base_url", DEFAULT_API_BASE_URL).orEmpty().ifBlank { DEFAULT_API_BASE_URL }
    fun load() {
        scope.launch {
            loading = true; error = null
            try { data = CharacterApi.load(apiUrl, "Elonye", "Holylight", "eu") }
            catch (e: Exception) { error = e.message ?: "Erreur de synchronisation" }
            finally { loading = false }
        }
    }
    LaunchedEffect(Unit) { load() }
    val profile = data?.optJSONObject("profile")
    val stats = profile?.optJSONObject("stats")
    val groups = listOf(
        "Attributs" to listOf("strength" to "Force", "agility" to "Agilité", "stamina" to "Endurance", "intellect" to "Intelligence", "spirit" to "Esprit"),
        "Ressources" to listOf("health" to "Points de vie", "power" to "Mana / énergie")
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { SectionTitle("STATISTIQUES", "Caractéristiques du personnage"); Text("Niveau ${profile?.optInt("level", 0)?.takeIf { it > 0 } ?: "—"}", color = Muted, fontSize = 11.sp) }
            TextButton(onClick = { load() }, enabled = !loading) { Text("↻ Actualiser", color = Gold) }
        }
        if (loading && data == null) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold)
        error?.let { Text(it, color = Color(0xFFFF8B80), fontSize = 12.sp) }
        groups.forEach { (title, fields) ->
            Text(title.uppercase(), color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            fields.forEach { (key, label) ->
                val node = stats?.optJSONObject(key)
                val value = when {
                    node != null && node.has("effective") -> node.optInt("effective").toString()
                    node != null && node.has("value") -> node.optInt("value").toString()
                    stats?.has(key) == true -> stats.opt(key).toString()
                    else -> "—"
                }
                Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, color = Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        Text(value, color = if (value == "—") Muted else Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
        if (stats == null && !loading) Text("Blizzard n'a pas fourni le bloc de caractéristiques pour ce personnage. Les champs restent vides plutôt que d'afficher des valeurs inventées.", color = Muted, fontSize = 12.sp)
        val achievementStats = data?.optJSONObject("statistics")
        if (achievementStats != null) Text("Statistiques de hauts faits reçues également.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ProfessionsTab() {
    val context = LocalContext.current
    var data by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("wow_companion", android.content.Context.MODE_PRIVATE) }
    val apiUrl = prefs.getString("api_base_url", DEFAULT_API_BASE_URL).orEmpty().ifBlank { DEFAULT_API_BASE_URL }
    fun load() {
        scope.launch {
            loading = true; error = null
            try { data = CharacterApi.load(apiUrl, "Elonye", "Holylight", "eu") }
            catch (e: Exception) { error = e.message ?: "Erreur de synchronisation" }
            finally { loading = false }
        }
    }
    LaunchedEffect(Unit) { load() }
    val professions = data?.optJSONObject("professions")
    val specs = data?.optJSONObject("specializations")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { SectionTitle("MÉTIERS & TALENTS", "Professions et spécialisations Blizzard") }
            TextButton(onClick = { load() }, enabled = !loading) { Text("↻ Actualiser", color = Gold) }
        }
        if (loading && data == null) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold)
        error?.let { Text(it, color = Color(0xFFFF8B80), fontSize = 12.sp) }
        val professionGroups = professions?.optJSONArray("primaries")
        if (professionGroups != null && professionGroups.length() > 0) {
            Text("MÉTIERS PRINCIPAUX", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            for (i in 0 until professionGroups.length()) {
                val profession = professionGroups.optJSONObject(i) ?: continue
                ProfessionCard(profession)
            }
        }
        val secondary = professions?.optJSONArray("secondaries")
        if (secondary != null && secondary.length() > 0) {
            Text("MÉTIERS SECONDAIRES", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            for (i in 0 until secondary.length()) {
                val profession = secondary.optJSONObject(i) ?: continue
                ProfessionCard(profession)
            }
        }
        val specArray = specs?.optJSONArray("specializations")
        if (specArray != null && specArray.length() > 0) {
            Text("SPÉCIALISATIONS & TALENTS", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            for (i in 0 until specArray.length()) {
                val spec = specArray.optJSONObject(i) ?: continue
                val specName = spec.optJSONObject("specialization")?.optString("name")
                    ?: spec.optString("name", "Spécialisation")
                Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(specName, color = Color.White, fontWeight = FontWeight.SemiBold)
                        val selected = spec.optBoolean("active", false)
                        if (selected) Text("Spécialisation active", color = Gold, fontSize = 11.sp)
                        val talents = spec.optJSONArray("talents")
                        if (talents != null) Text("${talents.length()} talents retournés par l'API", color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        if ((professionGroups == null || professionGroups.length() == 0) && (secondary == null || secondary.length() == 0) && (specArray == null || specArray.length() == 0) && !loading) {
            Text("Aucun métier ou arbre de talents n'a été retourné par l'API pour ce personnage.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProfessionCard(profession: JSONObject) {
    val name = profession.optJSONObject("profession")?.optString("name")
        ?: profession.optString("name", "Métier")
    val rank = profession.optJSONObject("skill")?.optInt("value", -1)
            ?: profession.optInt("rank", -1)
    val max = profession.optJSONObject("skill")?.optInt("max", -1)
            ?: profession.optInt("max", -1)
    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Work, null, tint = Gold)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
                if (rank >= 0) Text(if (max >= 0) "$rank / $max" else "Niveau $rank", color = Gold, fontSize = 12.sp)
                else Text("Niveau non communiqué", color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable private fun Tag(text: String) { Surface(color = Color.Black.copy(alpha=.25f), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(.7.dp, Gold.copy(alpha=.4f))) { Text(text, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color(0xFFE9D9B6), fontSize = 10.sp) } }
@Composable private fun InfoTile(label: String, value: String, detail: String, modifier: Modifier = Modifier) { Column(modifier.clip(RoundedCornerShape(16.dp)).background(Panel).padding(14.dp)) { Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp); Text(value, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text(detail, color = Muted, fontSize = 10.sp) } }
@Composable private fun SectionTitle(title: String, subtitle: String) { Column { Text(title, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp); Text(subtitle, color = Muted, fontSize = 11.sp) } }
@Composable private fun DataLine(label: String, value: String) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f)); Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium) } }
@Composable
private fun GearSlot(name: String, index: Int, item: JSONObject? = null, compact: Boolean = false, showLabel: Boolean = true) {
    var showDetails by remember { mutableStateOf(false) }
    val itemName = item?.optString("name")?.takeIf { it.isNotBlank() }
    val iconUrl = item?.optString("icon_url")?.takeIf { it.startsWith("http") }
    val borderColor = when (index % 5) { 0 -> Color(0xFF78C86A); 1 -> Color(0xFF44413B); 2 -> Color(0xFF78C86A); 3 -> Color(0xFF78C86A); else -> Color(0xFF6AADE8) }
    Column(
        Modifier.width(if (compact) 72.dp else 62.dp)
            .clip(RoundedCornerShape(2.dp))
            .clickable { showDetails = true }
            .padding(vertical = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(if (compact) 40.dp else 43.dp)
                .background(Color(0xFF171513))
                .border(1.5.dp, if (itemName == null) Color(0xFF47413A) else borderColor),
            contentAlignment = Alignment.Center
        ) {
            if (iconUrl != null) AsyncImage(model = iconUrl, contentDescription = itemName ?: name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Icon(Icons.Rounded.Shield, null, tint = Color(0xFFC5BBA8), modifier = Modifier.size(25.dp))
        }
        if (showLabel) Text(name, color = Color(0xFFE0D9CD), fontSize = if (compact) 8.sp else 9.sp, maxLines = 1)
    }
    if (showDetails) {
        ItemTooltipDialog(item = item, slotName = name, onDismiss = { showDetails = false })
    }
}

@Composable
private fun ItemTooltipDialog(item: JSONObject?, slotName: String, onDismiss: () -> Unit) {
    val quality = item?.optJSONObject("quality")?.optString("name").orEmpty()
    val qualityColor = when (item?.optJSONObject("quality")?.optInt("type", -1)) {
        1 -> Color(0xFF1EFF00)
        2 -> Color(0xFF0070DD)
        3 -> Color(0xFFA335EE)
        4 -> Color(0xFFFF8000)
        5 -> Color(0xFFE6CC80)
        else -> Color(0xFFFFFFFF)
    }
    val itemName = item?.optString("name")?.takeIf { it.isNotBlank() } ?: slotName
    val binding = item?.optJSONObject("binding")?.optString("name").orEmpty()
    val itemClass = item?.optJSONObject("item_class")?.optString("name").orEmpty()
    val inventoryType = item?.optJSONObject("inventory_type")?.optString("name").orEmpty()
    val level = item?.optJSONObject("requirements")?.optJSONObject("level")?.optInt("value", 0) ?: 0
    val durability = item?.optJSONObject("durability")
    val stats = item?.optJSONArray("stats")
    val icon = item?.optString("icon_url")?.takeIf { it.startsWith("http") }
    val sell = item?.optJSONObject("sell_price")
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(.94f).fillMaxHeight(.78f),
            color = Color(0xFF171717),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF39332A))
        ) {
            Column(Modifier.fillMaxSize().padding(18.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("DÉTAILS DE L’OBJET", color = Color(0xFFB7A98C), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("✕", color = Gold, fontSize = 22.sp) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).border(2.dp, qualityColor).background(Color(0xFF242424)), contentAlignment = Alignment.Center) {
                        if (icon != null) AsyncImage(model = icon, contentDescription = itemName, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        else Icon(Icons.Rounded.Shield, null, tint = Color.LightGray, modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(itemName, color = qualityColor, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        if (quality.isNotBlank()) Text(quality, color = Color(0xFFBDBDBD), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFF393939))
                Spacer(Modifier.height(12.dp))
                if (item == null) {
                    Text("Aucun objet équipé sur cet emplacement.", color = Color.White, fontSize = 14.sp)
                    Text("Les données seront affichées ici dès qu’elles seront disponibles.", color = Color(0xFFAAAAAA), fontSize = 12.sp)
                } else {
                    if (binding.isNotBlank()) Text(binding, color = Color(0xFFE6E6E6), fontSize = 13.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(inventoryType.ifBlank { slotName }, color = Color(0xFFE6E6E6), fontSize = 13.sp)
                        Text(itemClass, color = Color(0xFFBDBDBD), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    if (stats != null) for (i in 0 until stats.length()) {
                        val stat = stats.optJSONObject(i) ?: continue
                        val statName = stat.optJSONObject("type")?.optString("name").orEmpty()
                        val value = stat.optInt("value", 0)
                        val display = stat.optJSONObject("display")?.optString("display_string").orEmpty()
                        Text(display.ifBlank { "+$value $statName" }, color = Color(0xFFE6E6E6), fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (durability != null) {
                        val current = durability.optInt("value", -1)
                        val maximum = durability.optInt("display", -1)
                        if (current >= 0 && maximum >= 0) Text("Durabilité $current / $maximum", color = Color(0xFFE0E0E0), fontSize = 13.sp)
                    }
                    if (level > 0) Text("Niveau $level requis", color = Color(0xFFE0E0E0), fontSize = 13.sp)
                    if (sell != null) {
                        val gold = sell.optInt("gold", 0)
                        val silver = sell.optInt("silver", 0)
                        val copper = sell.optInt("copper", 0)
                        Text("Prix de vente : $gold pièces d’or  $silver argent  $copper cuivre", color = Color(0xFFE0E0E0), fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("Touchez un autre emplacement pour consulter son objet.", color = Color(0xFF9B9B9B), fontSize = 11.sp)
            }
        }
    }
}
