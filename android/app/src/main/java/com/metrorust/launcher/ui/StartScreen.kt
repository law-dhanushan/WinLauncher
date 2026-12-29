package com.metrorust.launcher.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrorust.launcher.model.CategorizedApp
import com.metrorust.launcher.model.LauncherSettings
import com.metrorust.launcher.model.TileItem
import com.metrorust.launcher.model.TileSize
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StartScreen(
    tiles: List<TileItem>,
    allApps: List<CategorizedApp>,
    settings: LauncherSettings,
    editingTileId: String?,
    onTileClick: (TileItem) -> Unit,
    onTileLongPress: (TileItem) -> Unit,
    onClearEdit: () -> Unit,
    onUnpin: (String) -> Unit,
    onCycleSize: (String) -> Unit,
    onMoveTile: (String, Int) -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    loadIcon: suspend (String) -> ImageBitmap?
) {
    val scrollState = rememberScrollState()
    val accentColor = remember(settings.accentHex) { parseHexColor(settings.accentHex) }
    val appLookup = remember(allApps) { allApps.associateBy { it.packageName } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (editingTileId != null) onClearEdit()
            }
            .verticalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (editingTileId != null) {
                Text(
                    text = "EDITING TILES • TAP BACKGROUND TO FINISH",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Box(
                modifier = Modifier
                    .clickable { onOpenSettings() }
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Launcher Settings",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = settings.columns.coerceAtLeast(4)
            val gap = 6.dp
            val unitSize: Dp = (maxWidth - gap * (cols - 1)) / cols

            val maxRowEnd = tiles.maxOfOrNull { it.row + it.size.spanRows() } ?: 0
            val gridHeight = if (maxRowEnd > 0) {
                unitSize * maxRowEnd + gap * (maxRowEnd - 1)
            } else {
                200.dp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight)
            ) {
                tiles.forEach { tile ->
                    val spanW = tile.size.spanCols().coerceAtMost(cols)
                    val spanH = tile.size.spanRows()
                    val tileWidth = unitSize * spanW + gap * (spanW - 1)
                    val tileHeight = unitSize * spanH + gap * (spanH - 1)
                    val xOffset = (unitSize + gap) * tile.col
                    val yOffset = (unitSize + gap) * tile.row

                    val matchedApp = appLookup[tile.packageName]
                    val tileColor = when {
                        tile.accentHex != null -> parseHexColor(tile.accentHex, accentColor)
                        settings.useCategoryTileColors && matchedApp != null ->
                            parseHexColor(matchedApp.accentHex, accentColor)
                        else -> accentColor
                    }

                    val isEditingThis = editingTileId == tile.id
                    val isDimmed = editingTileId != null && !isEditingThis

                    MetroTile(
                        tile = tile,
                        tileColor = tileColor,
                        opacity = settings.tileOpacity,
                        isEditing = isEditingThis,
                        isDimmed = isDimmed,
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .width(tileWidth)
                            .height(tileHeight),
                        onClick = {
                            if (editingTileId != null) {
                                onClearEdit()
                            } else {
                                onTileClick(tile)
                            }
                        },
                        onLongPress = { onTileLongPress(tile) },
                        onUnpin = { onUnpin(tile.id) },
                        onCycleSize = { onCycleSize(tile.id) },
                        onMoveUp = { onMoveTile(tile.id, -1) },
                        onMoveDown = { onMoveTile(tile.id, 1) },
                        loadIcon = loadIcon
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenAllApps() }
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "All apps",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Light
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(1.5.dp, Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "All apps",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MetroTile(
    tile: TileItem,
    tileColor: Color,
    opacity: Float,
    isEditing: Boolean,
    isDimmed: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onUnpin: () -> Unit,
    onCycleSize: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    loadIcon: suspend (String) -> ImageBitmap?
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            isEditing -> 0.97f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tileScale"
    )

    val tileAlpha = if (isDimmed) 0.45f else 1f

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = tileAlpha
            }
            .background(tileColor.copy(alpha = opacity))
            .then(
                if (isEditing) {
                    Modifier.border(2.dp, Color.White)
                } else {
                    Modifier.border(0.5.dp, Color.White.copy(alpha = 0.14f))
                }
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongPress
            )
    ) {
        if (tile.packageName == "__CLOCK_LIVE__") {
            LiveClockTileContent(size = tile.size)
        } else {
            AppTileContent(tile = tile, loadIcon = loadIcon)
        }

        if (isEditing) {
            EditCornerButton(
                icon = Icons.Default.Close,
                contentDescription = "Unpin",
                modifier = Modifier.align(Alignment.TopEnd),
                onClick = onUnpin
            )
            EditCornerButton(
                icon = Icons.Default.AspectRatio,
                contentDescription = "Resize Tile",
                modifier = Modifier.align(Alignment.BottomEnd),
                onClick = onCycleSize
            )
            EditCornerButton(
                icon = Icons.Default.KeyboardArrowUp,
                contentDescription = "Move Earlier",
                modifier = Modifier.align(Alignment.TopStart),
                onClick = onMoveUp
            )
            EditCornerButton(
                icon = Icons.Default.KeyboardArrowDown,
                contentDescription = "Move Later",
                modifier = Modifier.align(Alignment.BottomStart),
                onClick = onMoveDown
            )
        }
    }
}

@Composable
private fun EditCornerButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(28.dp)
            .background(Color.Black.copy(alpha = 0.85f))
            .border(1.dp, Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun LiveClockTileContent(size: TileSize) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(10_000L)
        }
    }

    val timeStr = remember(now) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
    }
    val dayStr = remember(now) {
        SimpleDateFormat("EEEE", Locale.getDefault()).format(now)
    }
    val dateStr = remember(now) {
        SimpleDateFormat("d MMMM", Locale.getDefault()).format(now)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        if (size == TileSize.SMALL) {
            Text(
                text = timeStr,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Column(modifier = Modifier.align(Alignment.TopStart)) {
                Text(
                    text = timeStr,
                    color = Color.White,
                    fontSize = if (size == TileSize.WIDE) 44.sp else 32.sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-1).sp
                )
            }
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = dayStr,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal
                )
                Text(
                    text = dateStr,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Light
                )
            }
            if (size == TileSize.WIDE) {
                Text(
                    text = "METRORUST",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

@Composable
private fun AppTileContent(
    tile: TileItem,
    loadIcon: suspend (String) -> ImageBitmap?
) {
    val icon by produceState<ImageBitmap?>(initialValue = null, tile.packageName) {
        value = loadIcon(tile.packageName)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        val iconSize = when (tile.size) {
            TileSize.SMALL -> 36.dp
            TileSize.MEDIUM -> 48.dp
            TileSize.WIDE -> 56.dp
        }

        if (icon != null) {
            Image(
                bitmap = icon!!,
                contentDescription = tile.label,
                modifier = Modifier
                    .size(iconSize)
                    .align(
                        if (tile.size == TileSize.WIDE) Alignment.CenterStart else Alignment.Center
                    )
                    .padding(start = if (tile.size == TileSize.WIDE) 10.dp else 0.dp)
            )
        }

        if (tile.size == TileSize.WIDE) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 78.dp, end = 8.dp)
            ) {
                Text(
                    text = tile.label,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Light,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.categoryName,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else if (tile.size == TileSize.MEDIUM) {
            Text(
                text = tile.label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}
