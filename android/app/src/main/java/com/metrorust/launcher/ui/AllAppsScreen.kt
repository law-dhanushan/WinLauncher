package com.metrorust.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrorust.launcher.model.CategorizedApp
import com.metrorust.launcher.model.CategoryGroup
import com.metrorust.launcher.model.DrawerMode
import com.metrorust.launcher.model.LauncherSettings
import kotlinx.coroutines.launch

@Composable
fun AllAppsScreen(
    allApps: List<CategorizedApp>,
    filteredApps: List<CategorizedApp>,
    categories: List<CategoryGroup>,
    searchQuery: String,
    drawerMode: DrawerMode,
    settings: LauncherSettings,
    onSearchChange: (String) -> Unit,
    onModeChange: (DrawerMode) -> Unit,
    onLaunchApp: (String) -> Unit,
    onPinApp: (CategorizedApp) -> Unit,
    onOpenInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    loadIcon: suspend (String) -> ImageBitmap?
) {
    val accentColor = remember(settings.accentHex) { parseHexColor(settings.accentHex) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showJumpOverlay by remember { mutableStateOf(false) }

    val alphaGroups = remember(allApps) {
        allApps.groupBy { it.sortLetter }.toSortedMap()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (settings.showWallpaper) 0.78f else 0.98f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.35f))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search apps or categories...",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                            cursorBrush = SolidColor(accentColor),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = Color.White,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onSearchChange("") }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(accentColor)
                        .clickable {
                            onModeChange(
                                if (drawerMode == DrawerMode.CATEGORIES) {
                                    DrawerMode.ALPHABETICAL
                                } else {
                                    DrawerMode.CATEGORIES
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (drawerMode == DrawerMode.CATEGORIES) {
                            Icons.Default.SortByAlpha
                        } else {
                            Icons.Default.Category
                        },
                        contentDescription = "Switch View Mode",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (searchQuery.isBlank() && drawerMode == DrawerMode.CATEGORIES && categories.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEachIndexed { catIdx, group ->
                        val catColor = parseHexColor(group.accentHex, accentColor)
                        Box(
                            modifier = Modifier
                                .background(catColor.copy(alpha = 0.25f))
                                .border(1.dp, catColor)
                                .clickable {
                                    var targetIndex = 0
                                    for (i in 0 until catIdx) {
                                        targetIndex += 1 + categories[i].apps.size
                                    }
                                    scope.launch {
                                        listState.animateScrollToItem(targetIndex)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${group.name} (${group.apps.size})",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 48.dp)
            ) {
                if (searchQuery.isNotBlank()) {
                    item {
                        Text(
                            text = "${filteredApps.size} RESULTS",
                            color = accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                    items(filteredApps, key = { it.packageName }) { app ->
                        MetroAppRow(
                            app = app,
                            accentColor = parseHexColor(app.accentHex, accentColor),
                            showCategoryBadge = true,
                            onClick = { onLaunchApp(app.packageName) },
                            onPin = { onPinApp(app) },
                            onInfo = { onOpenInfo(app.packageName) },
                            onUninstall = { onUninstall(app.packageName) },
                            loadIcon = loadIcon
                        )
                    }
                } else if (drawerMode == DrawerMode.CATEGORIES) {
                    categories.forEach { group ->
                        val catColor = parseHexColor(group.accentHex, accentColor)
                        item(key = "cat_header_${group.id}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 6.dp, height = 24.dp)
                                        .background(catColor)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = group.name,
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Light
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${group.apps.size}",
                                    color = catColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        items(group.apps, key = { "cat_${group.id}_${it.packageName}" }) { app ->
                            MetroAppRow(
                                app = app,
                                accentColor = catColor,
                                showCategoryBadge = false,
                                onClick = { onLaunchApp(app.packageName) },
                                onPin = { onPinApp(app) },
                                onInfo = { onOpenInfo(app.packageName) },
                                onUninstall = { onUninstall(app.packageName) },
                                loadIcon = loadIcon
                            )
                        }
                    }
                } else {
                    alphaGroups.forEach { (letter, appsInLetter) ->
                        item(key = "alpha_$letter") {
                            Box(
                                modifier = Modifier
                                    .padding(top = 14.dp, bottom = 6.dp)
                                    .size(40.dp)
                                    .border(1.5.dp, accentColor)
                                    .clickable { showJumpOverlay = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    color = accentColor,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Light
                                )
                            }
                        }

                        items(appsInLetter, key = { "az_${it.packageName}" }) { app ->
                            MetroAppRow(
                                app = app,
                                accentColor = accentColor,
                                showCategoryBadge = true,
                                onClick = { onLaunchApp(app.packageName) },
                                onPin = { onPinApp(app) },
                                onInfo = { onOpenInfo(app.packageName) },
                                onUninstall = { onUninstall(app.packageName) },
                                loadIcon = loadIcon
                            )
                        }
                    }
                }
            }
        }

        if (showJumpOverlay) {
            val allLetters = listOf("#") + ('A'..'Z').map { it.toString() }
            val presentLetters = alphaGroups.keys

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .clickable { showJumpOverlay = false }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(allLetters) { letter ->
                        val hasApps = presentLetters.contains(letter)
                        Box(
                            modifier = Modifier
                                .height(58.dp)
                                .background(
                                    if (hasApps) accentColor else Color.White.copy(alpha = 0.08f)
                                )
                                .clickable(enabled = hasApps) {
                                    showJumpOverlay = false
                                    var targetIdx = 0
                                    for ((k, list) in alphaGroups) {
                                        if (k == letter) break
                                        targetIdx += 1 + list.size
                                    }
                                    scope.launch {
                                        listState.scrollToItem(targetIdx)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                color = if (hasApps) Color.White else Color.White.copy(alpha = 0.28f),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MetroAppRow(
    app: CategorizedApp,
    accentColor: Color,
    showCategoryBadge: Boolean,
    onClick: () -> Unit,
    onPin: () -> Unit,
    onInfo: () -> Unit,
    onUninstall: () -> Unit,
    loadIcon: suspend (String) -> ImageBitmap?
) {
    val icon by produceState<ImageBitmap?>(initialValue = null, app.packageName) {
        value = loadIcon(app.packageName)
    }
    var menuExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { menuExpanded = true }
                )
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(accentColor.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon!!,
                        contentDescription = app.label,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showCategoryBadge) {
                    Text(
                        text = app.categoryName,
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.background(Color(0xFF1F1F1F))
        ) {
            DropdownMenuItem(
                text = { Text("Pin to Start", color = Color.White) },
                leadingIcon = {
                    Icon(Icons.Default.PushPin, contentDescription = null, tint = Color.White)
                },
                onClick = {
                    menuExpanded = false
                    onPin()
                }
            )
            DropdownMenuItem(
                text = { Text("App info", color = Color.White) },
                leadingIcon = {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
                },
                onClick = {
                    menuExpanded = false
                    onInfo()
                }
            )
            DropdownMenuItem(
                text = { Text("Uninstall", color = Color(0xFFFF6B6B)) },
                leadingIcon = {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF6B6B))
                },
                onClick = {
                    menuExpanded = false
                    onUninstall()
                }
            )
        }
    }
}
