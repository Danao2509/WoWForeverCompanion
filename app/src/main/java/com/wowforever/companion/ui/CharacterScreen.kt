package com.wowforever.companion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Brush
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
            if ((hd && (key == "main-raw" || key == "main")) || (!hd && key == "avatar")) {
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
        Box(Modifier.fillMaxWidth().height(if (apiBaseUrl.isBlank()) 250.dp else 150.dp).background(Brush.verticalGradient(listOf(Color(0xFF49352B), Color(0xFF211A17)))).padding(start = 20.dp, top = 22.dp)) {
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
            Box(Modifier.fillMaxWidth().height(680.dp).background(Brush.verticalGradient(listOf(Color(0xFF3B342A), Color(0xFF24211B), Color(0xFF100D0C))))) {
                Row(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 22.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(Modifier.width(58.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        left.forEachIndexed { i, key -> val item = itemMap[key]; GearSlot(key.toSlotLabel(), i, item?.optString("icon_url"), item?.optString("name")) }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        if (characterImage != null) AsyncImage(model = characterImage, contentDescription = "Personnage Elonye Holylight", modifier = Modifier.fillMaxWidth().height(570.dp))
                        else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Person, null, tint = Color(0xFFD4C2A4), modifier = Modifier.size(205.dp))
                            Text("Aperçu 3D indisponible", color = Color(0xFFBDAE96), fontSize = 10.sp)
                        }
                    }
                    Column(Modifier.width(58.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        right.forEachIndexed { i, key -> val item = itemMap[key]; GearSlot(key.toSlotLabel(), i + 8, item?.optString("icon_url"), item?.optString("name")) }
                    }
                }
                Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    listOf("MAIN_HAND", "OFF_HAND", "RANGED").forEachIndexed { i, key -> val item = itemMap[key]; GearSlot(key.toSlotLabel(), i + 16, item?.optString("icon_url"), item?.optString("name"), compact = true) }
                }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFF1B1512)).padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("SD", color = if (!hd) Color(0xFFFFC629) else Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Switch(checked = hd, onCheckedChange = { hd = it })
                Spacer(Modifier.width(8.dp))
                Text("HD", color = if (hd) Color(0xFFFFC629) else Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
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
    val left = listOf("Tête", "Cou", "Épaules", "Dos", "Torse", "Chemise", "Tabard", "Poignets")
    val right = listOf("Mains", "Taille", "Jambes", "Pieds", "Doigt 1", "Doigt 2", "Bijou 1", "Bijou 2", "Main droite", "Main gauche", "À distance")
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("ARMURERIE", "19 emplacements · équipement à synchroniser")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { left.forEachIndexed { i, name -> GearSlot(name, i) } }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { right.forEachIndexed { i, name -> GearSlot(name, i + 8) } }
        }
        Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text("APERÇU DU PERSONNAGE", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Le rendu 3D officiel sera affiché ici lorsque l’API character-media aura répondu.", color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StatsTab() {
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("STATISTIQUES", "Données détaillées issues du profil Blizzard")
        listOf("Force", "Agilité", "Endurance", "Intelligence", "Esprit", "Vie", "Mana", "Dégâts des sorts", "Critique", "Hâte").forEach { label ->
            Surface(color = Panel, shape = RoundedCornerShape(13.dp)) { Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Text(label, color = Color.White, modifier = Modifier.weight(1f)); Text("À récupérer", color = Muted, fontSize = 12.sp) } }
        }
    }
}

@Composable
private fun ProfessionsTab() {
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("MÉTIERS & SPÉCIALISATIONS", "Compétences, recettes et talents")
        listOf("Métier principal 1", "Métier principal 2", "Cuisine", "Pêche", "Premiers soins").forEach { label ->
            Surface(color = Panel, shape = RoundedCornerShape(14.dp)) { Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Work, null, tint = Gold); Spacer(Modifier.width(12.dp)); Column { Text(label, color = Color.White, fontWeight = FontWeight.SemiBold); Text("Données à synchroniser", color = Muted, fontSize = 11.sp) } } }
        }
        Surface(color = Panel, shape = RoundedCornerShape(14.dp)) { Column(Modifier.padding(15.dp)) { Text("TALENTS", color = Gold, fontWeight = FontWeight.Bold); Text("Arbre de talents et spécialisation active à récupérer.", color = Muted, fontSize = 12.sp) } }
    }
}

@Composable private fun Tag(text: String) { Surface(color = Color.Black.copy(alpha=.25f), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(.7.dp, Gold.copy(alpha=.4f))) { Text(text, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color(0xFFE9D9B6), fontSize = 10.sp) } }
@Composable private fun InfoTile(label: String, value: String, detail: String, modifier: Modifier = Modifier) { Column(modifier.clip(RoundedCornerShape(16.dp)).background(Panel).padding(14.dp)) { Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp); Text(value, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text(detail, color = Muted, fontSize = 10.sp) } }
@Composable private fun SectionTitle(title: String, subtitle: String) { Column { Text(title, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp); Text(subtitle, color = Muted, fontSize = 11.sp) } }
@Composable private fun DataLine(label: String, value: String) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f)); Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium) } }
@Composable
private fun GearSlot(name: String, index: Int, iconUrl: String? = null, itemName: String? = null, compact: Boolean = false) {
    var showDetails by remember { mutableStateOf(false) }
    val borderColor = when (index % 5) { 0 -> Color(0xFF78C86A); 1 -> Color(0xFF44413B); 2 -> Color(0xFF78C86A); 3 -> Color(0xFF78C86A); else -> Color(0xFF6AADE8) }
    Column(Modifier.width(if (compact) 82.dp else 66.dp).clip(RoundedCornerShape(2.dp)).clickable { showDetails = true }.padding(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(if (compact) 43.dp else 45.dp).background(Color(0xFF171513)).border(1.5.dp, if (itemName.isNullOrBlank()) Color(0xFF47413A) else borderColor), contentAlignment = Alignment.Center) {
            if (!iconUrl.isNullOrBlank() && iconUrl.startsWith("http")) AsyncImage(model = iconUrl, contentDescription = itemName ?: name, modifier = Modifier.fillMaxSize())
            else Icon(Icons.Rounded.Shield, null, tint = Color(0xFFC5BBA8), modifier = Modifier.size(28.dp))
        }
        Text(name, color = Color(0xFFE0D9CD), fontSize = if (compact) 9.sp else 10.sp, maxLines = 1)
    }
    if (showDetails) {
        AlertDialog(onDismissRequest = { showDetails = false }, containerColor = Color(0xFF211E19),
            title = { Text(itemName?.takeIf { it.isNotBlank() } ?: name, color = Gold) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Emplacement : $name", color = Color.White)
                Text(if (itemName.isNullOrBlank()) "Aucun objet équipé ou données non disponibles." else "Objet équipé récupéré depuis l’armurerie Blizzard.", color = Muted)
            } },
            confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Fermer", color = Gold) } })
    }
}

