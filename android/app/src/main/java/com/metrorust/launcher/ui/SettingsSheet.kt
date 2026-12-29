package com.metrorust.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrorust.launcher.model.LauncherSettings
import com.metrorust.launcher.model.METRO_ACCENT_PALETTE

@Composable
fun SettingsOverlay(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onResetAutoLayout: () -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onClose: () -> Unit
) {
    val accent = parseHexColor(settings.accentHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF20D0D0D))
            .clickable(enabled = false) {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "personalization",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraLight
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Settings",
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { onClose() }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "ACCENT COLOR",
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            METRO_ACCENT_PALETTE.chunked(6).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { (_, hex) ->
                        val c = parseHexColor(hex)
                        val selected = settings.accentHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .background(c)
                                .then(
                                    if (selected) Modifier.border(2.5.dp, Color.White) else Modifier
                                )
                                .clickable {
                                    onUpdateSettings { it.copy(accentHex = hex) }
                                }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "TILE TRANSPARENCY (${(settings.tileOpacity * 100).toInt()}% OPACITY)",
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Slider(
                value = settings.tileOpacity,
                onValueChange = { value ->
                    onUpdateSettings { it.copy(tileOpacity = value) }
                },
                valueRange = 0.25f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = accent
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            SettingToggleRow(
                title = "Show more tiles (6-column grid)",
                subtitle = "Switch between classic 4-column and compact 6-column Start screen",
                checked = settings.columns == 6,
                accent = accent,
                onCheckedChange = { more ->
                    onUpdateSettings { it.copy(columns = if (more) 6 else 4) }
                }
            )

            SettingToggleRow(
                title = "Show system wallpaper behind tiles",
                subtitle = "Turn off for pure AMOLED black background",
                checked = settings.showWallpaper,
                accent = accent,
                onCheckedChange = { show ->
                    onUpdateSettings { it.copy(showWallpaper = show) }
                }
            )

            SettingToggleRow(
                title = "Color tiles by Rust auto-category",
                subtitle = "Give each category its own Metro accent color on Start",
                checked = settings.useCategoryTileColors,
                accent = accent,
                onCheckedChange = { useCat ->
                    onUpdateSettings { it.copy(useCategoryTileColors = useCat) }
                }
            )

            Spacer(modifier = Modifier.height(22.dp))

            MetroActionButton(
                label = "Set MetroRust as Default Home App",
                accent = accent,
                onClick = onOpenDefaultLauncher
            )
            Spacer(modifier = Modifier.height(10.dp))
            MetroActionButton(
                label = "Re-run Rust Auto-Layout for Start Screen",
                accent = Color(0xFF333333),
                onClick = {
                    onResetAutoLayout()
                    onClose()
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "MetroRust v1.0 • Powered by native Rust JNI engine (liblauncher_core.so)",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Normal)
            Text(text = subtitle, color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent
            )
        )
    }
}

@Composable
private fun MetroActionButton(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(accent)
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
