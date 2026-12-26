package com.wowforever.companion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF343047), Color(0xFF191D2A), Color(0xFF11151D))))) {
            Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                Text("PERSONNAGE EU · FOREVER", color = Gold, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
                Text("Elonye Holylight", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Text("Prêtre  ·  Niveau 33", color = Color(0xFFD7D2E8), fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Tag("EU")
                    Tag("WoW Forever")
                    Tag("Niveau 33")
                }
            }
            Box(Modifier.align(Alignment.TopEnd).padding(17.dp).size(74.dp).clip(CircleShape).background(Color(0xFFB79BD9).copy(alpha=.13f)).border(1.dp, Purple.copy(alpha=.65f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Person, null, tint = Purple, modifier = Modifier.size(43.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoTile("CLASSE", "Prêtre", "Sacré / Ombre / Discipline", Modifier.weight(1f))
            InfoTile("NIVEAU", "33", "Progression à récupérer", Modifier.weight(1f))
        }
        SectionTitle("APERÇU DU PERSONNAGE", "Les données de jeu se chargeront depuis Blizzard")
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            DataLine("Race", "À récupérer")
            DataLine("Faction", "À récupérer")
            DataLine("Règles", "À récupérer")
            DataLine("Guilde", "À récupérer")
            DataLine("Dernière déconnexion", "À récupérer")
            DataLine("Niveau d’objet moyen", "À récupérer")
        }
        Text("APERÇU DE CONCEPTION · les champs inconnus ne sont pas inventés", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ArmoryTab() {
    val left = listOf("Tête", "Cou", "Épaules", "Dos", "Torse", "Chemise", "Tabard", "Poignets")
    val right = listOf("Mains", "Taille", "Jambes", "Pieds", "Doigt 1", "Doigt 2", "Bijou 1", "Bijou 2", "Main droite", "Main gauche", "À distance")
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("ARMURERIE", "19 emplacements · équipement à synchroniser")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { left.forEach { GearSlot(it) } }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { right.forEach { GearSlot(it) } }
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
@Composable private fun GearSlot(name: String) { Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel).padding(8.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(35.dp).clip(RoundedCornerShape(8.dp)).background(Panel2).border(1.dp, Gold.copy(alpha=.2f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Shield, null, tint = Gold.copy(alpha=.7f), modifier = Modifier.size(18.dp)) }; Spacer(Modifier.width(8.dp)); Column { Text(name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold); Text("Vide · à charger", color = Muted, fontSize = 9.sp) } } }
