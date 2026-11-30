package com.pocketkit.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.data.ALL_TOOLS
import com.pocketkit.app.data.TOOL_BY_ID
import com.pocketkit.app.data.ToolCategory
import com.pocketkit.app.data.ToolMeta
import com.pocketkit.app.data.ToolPrefs

private enum class Tab { TOOLS, FAVORITES, RECENT, SETTINGS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onOpenTool: (String) -> Unit) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<ToolCategory?>(null) }
    var favoritesVersion by remember { mutableIntStateOf(0) }
    var recentVersion by remember { mutableIntStateOf(0) }

    fun refresh() { favoritesVersion++; recentVersion++ }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(when (Tab.entries[tab]) {
                    Tab.TOOLS -> "PocketKit"
                    Tab.FAVORITES -> "收藏"
                    Tab.RECENT -> "最近使用"
                    Tab.SETTINGS -> "设置"
                }) },
                actions = {
                    if (tab == 0) {
                        IconButton(onClick = { query = if (query.isEmpty()) " " else "" }) {
                            Icon(Icons.Filled.Search, contentDescription = "搜索")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    Triple("工具箱", Icons.Filled.Build, Tab.TOOLS),
                    Triple("收藏", Icons.Filled.Star, Tab.FAVORITES),
                    Triple("最近", Icons.Filled.History, Tab.RECENT),
                    Triple("设置", Icons.Filled.Settings, Tab.SETTINGS)
                )
                items.forEachIndexed { index, (label, icon, target) ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index; refresh() },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (Tab.entries[tab]) {
                Tab.TOOLS -> ToolsTab(query, { query = it }, category, { category = it },
                    onOpenTool, favoritesVersion, ::refresh)
                Tab.FAVORITES -> SimpleListTab(
                    ToolPrefs.favorites(context).mapNotNull { TOOL_BY_ID[it] },
                    favoritesVersion, onOpenTool, ::refresh, "还没有收藏的工具", "在工具列表点击星标即可收藏。"
                )
                Tab.RECENT -> {
                    val recent = ToolPrefs.recent(context).mapNotNull { TOOL_BY_ID[it] }
                    Column {
                        if (recent.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { ToolPrefs.clearRecent(context); refresh() }) {
                                    Text("清空")
                                }
                            }
                        }
                        SimpleListTab(recent, recentVersion, onOpenTool, ::refresh,
                            "暂无使用记录", "打开任意工具后会自动记录在这里。")
                    }
                }
                Tab.SETTINGS -> SettingsTab(::refresh)
            }
        }
    }
}

@Composable
private fun ToolsTab(
    query: String, onQueryChange: (String) -> Unit,
    category: ToolCategory?, onCategoryChange: (ToolCategory?) -> Unit,
    onOpenTool: (String) -> Unit, favoritesVersion: Int, onFavoriteChanged: () -> Unit
) {
    val context = LocalContext.current
    val matched = remember(query, category) {
        ALL_TOOLS.filter { tool ->
            (category == null || tool.category == category) &&
                (query.isBlank() || tool.title.contains(query.trim(), true) ||
                    tool.description.contains(query.trim(), true) ||
                    tool.keywords.contains(query.trim(), true))
        }
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("搜索工具") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "清空")
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = category == null,
                    onClick = { onCategoryChange(null) },
                    label = { Text("全部") }
                )
                ToolCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { onCategoryChange(cat) },
                        label = { Text(cat.label) }
                    )
                }
            }
        }
        if (query.isBlank() && category == null) {
            val recentIds = ToolPrefs.recent(context).take(4)
            if (recentIds.isNotEmpty()) {
                item { SectionHeader("最近使用") }
                items(recentIds.mapNotNull { TOOL_BY_ID[it] }, key = { "r_" + it.id }) { tool ->
                    ToolRow(tool, onOpenTool, favoritesVersion, onFavoriteChanged)
                }
            }
        }
        if (query.isNotBlank()) {
            item { SectionHeader("搜索结果 · ${matched.size}") }
            items(matched, key = { it.id }) { tool ->
                ToolRow(tool, onOpenTool, favoritesVersion, onFavoriteChanged)
            }
        } else {
            ToolCategory.entries.forEach { cat ->
                val tools = matched.filter { it.category == cat }
                if (tools.isNotEmpty()) {
                    item { SectionHeader("${cat.label} · ${tools.size}") }
                    items(tools, key = { it.id }) { tool ->
                        ToolRow(tool, onOpenTool, favoritesVersion, onFavoriteChanged)
                    }
                }
            }
        }
        item { Box(Modifier.size(16.dp)) }
    }
}

@Composable
private fun SimpleListTab(
    tools: List<ToolMeta>, version: Int,
    onOpenTool: (String) -> Unit, onFavoriteChanged: () -> Unit,
    emptyTitle: String, emptyHint: String
) {
    if (tools.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.StarBorder, contentDescription = null,
                modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(emptyTitle, modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.titleMedium)
            Text(emptyHint, modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(tools, key = { it.id }) { tool ->
                ToolRow(tool, onOpenTool, version, onFavoriteChanged)
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun ToolRow(
    tool: ToolMeta, onOpenTool: (String) -> Unit,
    favoritesVersion: Int, onFavoriteChanged: () -> Unit
) {
    val context = LocalContext.current
    val isFav = remember(favoritesVersion) { ToolPrefs.isFavorite(context, tool.id) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenTool(tool.id) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(tool.icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(tool.title, style = MaterialTheme.typography.bodyLarge)
            Text(tool.description, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = {
            ToolPrefs.toggleFavorite(context, tool.id)
            onFavoriteChanged()
        }) {
            Icon(
                if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = "收藏",
                tint = if (isFav) MaterialTheme.colorScheme.primary
                       else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    HorizontalDivider(
        modifier = Modifier.padding(start = 68.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun SettingsTab(onChange: () -> Unit) {
    val context = LocalContext.current
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { SectionHeader("关于") }
        item { InfoLine("版本", "2.0.0") }
        item { InfoLine("工具总数", "${ALL_TOOLS.size}") }
        item { InfoLine("网络权限", "无") }
        item { InfoLine("数据去向", "仅本机") }
        item { SectionHeader("隐私") }
        item { InfoLine("统计 SDK", "0") }
        item { InfoLine("广告 SDK", "0") }
        item { InfoLine("账号系统", "无") }
        item {
            TextButton(
                onClick = { ToolPrefs.clearRecent(context); onChange() },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) { Text("清除使用记录") }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(label, modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
    }
}
