package com.royalcards.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royalcards.data.preferences.GameSettings

private val gold = Color(0xFFE8C477)
private val ivory = Color(0xFFFFF8E8)

@Composable
fun SettingsScreen(settings: GameSettings, onUpdate: (GameSettings) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF080D0B)).padding(22.dp)) {
        Text("‹ BACK", color = gold, modifier = Modifier.clickable { onBack() }.padding(vertical = 10.dp))
        Text("SETTINGS", color = ivory, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Spacer(Modifier.height(24.dp))
        Text("BACKGROUND MUSIC", color = gold, fontSize = 11.sp)
        Slider(value = settings.musicVolume, onValueChange = { onUpdate(settings.copy(musicVolume = it)) })
        Text("${(settings.musicVolume * 100).toInt()}%", color = ivory, fontSize = 11.sp)
        Spacer(Modifier.height(14.dp))
        Text("SOUND EFFECTS", color = gold, fontSize = 11.sp)
        Slider(value = settings.sfxVolume, onValueChange = { onUpdate(settings.copy(sfxVolume = it)) })
        Text("${(settings.sfxVolume * 100).toInt()}%", color = ivory, fontSize = 11.sp)
        Spacer(Modifier.height(18.dp))
        SettingToggle("Haptic feedback", settings.hapticsEnabled) { onUpdate(settings.copy(hapticsEnabled = it)) }
        SettingToggle("Reduce motion", settings.reducedMotion) { onUpdate(settings.copy(reducedMotion = it)) }
        Spacer(Modifier.height(24.dp))
        Text("GRAPHICS QUALITY", color = gold, fontSize = 11.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("BATTERY_SAVER", "BALANCED", "HIGH").forEach { quality ->
                Button(
                    onClick = { onUpdate(settings.copy(graphicsQuality = quality)) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (settings.graphicsQuality == quality) gold else Color(0xFF20372A),
                        contentColor = if (settings.graphicsQuality == quality) Color.Black else ivory
                    )
                ) { Text(quality.replace("_", " "), fontSize = 8.sp) }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("All settings are stored locally on this device.", color = Color.LightGray, fontSize = 10.sp)
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = ivory, fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
