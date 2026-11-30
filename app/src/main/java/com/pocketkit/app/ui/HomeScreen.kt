package com.pocketkit.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.data.ALL_TOOLS
import com.pocketkit.app.data.TOOL_BY_ID
import com.pocketkit.app.data.ToolCategory
import com.pocketkit.app.data.ToolMeta
import com.pocketkit.app.data.ToolPrefs
import com.pocketkit.app.ui.theme.Brand
import com.pocketkit.app.ui.theme.Ink

private enum class Tab { TOOLS, FAVORITES, RECENT, SETTINGS }

@Composable
fun HomeScreen(onOpenTool: (String) -> Unit) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<ToolCategory?>(null) }
    var favoritesVersion by remember { mutableIntStateOf(0) }
    var recentVersion by remember { mutableIntStateOf(0) }

    fun refreshLists() {
        favoritesVersion++
        recentVersion++
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                val items = listOf(
                    Triple("工具箱", Icons.Filled.Build, Tab.TOOLS),
                    Triple("收藏", Icons.Filled.Star, Tab.FAVORITES),
                    Triple("最近", Icons.Filled.History, Tab.RECENT),
                    Triple("设置", Icons.Filled.Settings, Tab.SETTINGS)
                )
                items.forEachIndexed { index, (label, icon, target) ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index; refreshLists() },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (Tab.entries[tab]) {
                Tab.TOOLS -> ToolsTab(
                    query = query, onQueryChange = { query = it },
                    category = category, onCategoryChange = { category = it },
                    onOpenTool = onOpenTool,
                    onFavoriteChanged = { refreshLists() },
                    favoritesVersion = favoritesVersion
                )
                Tab.FAVORITES -> FavoritesTab(onOpenTool, favoritesVersion) { refreshLists() }
                Tab.RECENT -> RecentTab(onOpenTool, recentVersion) { refreshLists() }
                Tab.SETTINGS -> SettingsTab { refreshLists() }
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Column(modifier = Modifier.padding(horizontal = 16.dp).padding(top = 18.dp, bottom = 10.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "POCKETKIT",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified
            )
        }
        Text(
            "FIELD TOOLKIT  /  70 UTILITIES  /  v1.0",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Ink)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(7.dp).clip(RoundedCornerShape(50)).background(Brand))
            Spacer(Modifier.width(9.dp))
            Text(
                "OFFLINE ONLY  ·  0 NETWORK PERMISSIONS",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = Color(0xFFF3EDE2)
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("搜索 70 个工具…") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "清空")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(8.dp)
    )
}

@Composable
private fun ToolsTab(
    query: String,
    onQueryChange: (String) -> Unit,
    category: ToolCategory?,
    onCategoryChange: (ToolCategory?) -> Unit,
    onOpenTool: (String) -> Unit,
    onFavoriteChanged: () -> Unit,
    favoritesVersion: Int
) {
    val context = LocalContext.current
    val matched = remember(query, category) {
        ALL_TOOLS.filter { tool ->
            (category == null || tool.category == category) &&
                (query.isBlank() || tool.title.contains(query, true) ||
                    tool.description.contains(query, true) || tool.keywords.contains(query, true))
        }
    }

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        BrandHeader()
        SearchField(query, onQueryChange)

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CategoryChip("全部", category == null) { onCategoryChange(null) }
            ToolCategory.entries.forEach { cat ->
                CategoryChip(cat.label, category == cat) { onCategoryChange(cat) }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (query.isBlank() && category == null) {
            val recent = ToolPrefs.recent(context).take(6)
            if (recent.isNotEmpty()) {
                SectionLabel("最近使用", "${recent.size}")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recent.forEach { id ->
                        TOOL_BY_ID[id]?.let { tool ->
                            AssistChip(
                                onClick = { onOpenTool(tool.id) },
                                label = { Text(tool.title) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        if (query.isNotBlank()) {
            SectionLabel("搜索结果", "${matched.size}")
            ToolGrid(matched, onOpenTool, context, favoritesVersion, onFavoriteChanged)
        } else {
            ToolCategory.entries.forEach { cat ->
                val tools = matched.filter { it.category == cat }
                if (tools.isNotEmpty()) {
                    SectionLabel(cat.label, "${tools.size}")
                    ToolGrid(tools, onOpenTool, context, favoritesVersion, onFavoriteChanged)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
        AssistChip(
            onClick = onClick,
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = if (selected) Ink else MaterialTheme.colorScheme.surface,
                labelColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        )
}

@Composable
private fun SectionLabel(label: String, count: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(3.dp).height(14.dp).background(Brand))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Text(count, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ToolGrid(
    tools: List<ToolMeta>,
    onOpenTool: (String) -> Unit,
    context: android.content.Context,
    favoritesVersion: Int,
    onFavoriteChanged: () -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier
            .height( ( (tools.size + 2) / 3 * 96).dp )
            .padding(horizontal = 12.dp),
        contentPadding = PaddingValues(4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false
    ) {
        items(tools, key = { it.id }) { tool ->
            ToolTile(tool, onOpenTool, context, favoritesVersion, onFavoriteChanged)
        }
    }
}

@Composable
private fun ToolTile(
    tool: ToolMeta,
    onOpenTool: (String) -> Unit,
    context: android.content.Context,
    favoritesVersion: Int,
    onFavoriteChanged: () -> Unit
) {
    val isFav = remember(favoritesVersion) { ToolPrefs.isFavorite(context, tool.id) }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onOpenTool(tool.id) }
            .padding(10.dp)
            .height(76.dp)
    ) {
        Column {
            Box(
                Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(tool.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(tool.icon, contentDescription = null, tint = tool.accent, modifier = Modifier.size(15.dp))
            }
            Text(
                tool.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (tool.isNew) {
                Text("NEW", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace), color = Brand)
            }
        }
        androidx.compose.material3.IconButton(
            onClick = {
                ToolPrefs.toggleFavorite(context, tool.id)
                onFavoriteChanged()
            },
            modifier = Modifier.size(24.dp).align(Alignment.TopEnd)
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = "收藏",
                tint = if (isFav) Brand else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun FavoritesTab(onOpenTool: (String) -> Unit, version: Int, onChange: () -> Unit) {
    val context = LocalContext.current
    val tools = remember(version) { ToolPrefs.favorites(context).mapNotNull { TOOL_BY_ID[it] } }
    Column(modifier = Modifier.verticalScroll(rememberScrollState()).fillMaxSize()) {
        BrandHeader()
        SectionLabel("我的收藏", "${tools.size}")
        if (tools.isEmpty()) {
            EmptyState("还没有收藏的工具", "在工具详情页点击右上角星标即可收藏。")
        } else {
            ToolGrid(tools, onOpenTool, context, version, onChange)
        }
    }
}

@Composable
private fun RecentTab(onOpenTool: (String) -> Unit, version: Int, onChange: () -> Unit) {
    val context = LocalContext.current
    val tools = remember(version) { ToolPrefs.recent(context).mapNotNull { TOOL_BY_ID[it] } }
    Column(modifier = Modifier.verticalScroll(rememberScrollState()).fillMaxSize()) {
        BrandHeader()
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionLabel("使用记录", "${tools.size}")
            if (tools.isNotEmpty()) {
                TextButtonLike("清空") { ToolPrefs.clearRecent(context); onChange() }
            }
        }
        if (tools.isEmpty()) {
            EmptyState("暂无使用记录", "打开任意工具后会自动记录在这里。")
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                tools.forEachIndexed { index, tool ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTool(tool.id) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "%02d".format(index + 1),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = Brand
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tool.title, fontWeight = FontWeight.SemiBold)
                            Text(tool.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(tool.icon, contentDescription = null, tint = tool.accent, modifier = Modifier.size(18.dp))
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(onChange: () -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.verticalScroll(rememberScrollState()).fillMaxSize()) {
        BrandHeader()
        SectionLabel("应用信息", "01")
        InfoLine("版本", "1.1.0 (2)")
        InfoLine("工具总数", "70")
        InfoLine("网络权限", "无")
        InfoLine("数据去向", "仅本机")
        Spacer(Modifier.height(12.dp))
        SectionLabel("隐私", "02")
        InfoLine("统计 SDK", "0")
        InfoLine("广告 SDK", "0")
        InfoLine("账号系统", "无")
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = { ToolPrefs.clearRecent(context); onChange() },
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
        ) { Text("清除使用记录") }
        Spacer(Modifier.height(20.dp))
        Text(
            "PocketKit 借鉴了 Termux、Material Files、Amaze、Omni 等开源项目的设计优点。\n所有功能均可离线使用，源码可审计。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TextButtonLike(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = Brand,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 10.dp)
    )
}

@Composable
private fun EmptyState(title: String, hint: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
