package com.pocketkit.app.tools.file

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen

@Composable
fun FileBrowserTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var files by remember { mutableStateOf<List<FileInfo>>(emptyList()) }
    var dirName by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            val picked = queryChildren(context, uri)
            files = picked
            dirName = displayName(context, uri) ?: "已选目录"
        }
    }

    ToolScreen("文件浏览", onBack) {
        SectionCard(title = "选择目录") {
            Text("通过系统文件选择器打开任意目录，应用不请求存储权限，也不联网。",
                style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = { launcher.launch(null) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null)
                Text("  打开目录")
            }
            if (dirName.isNotEmpty()) {
                Text("当前：$dirName（${files.size} 项）", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (files.isNotEmpty()) {
            SectionCard(title = "目录内容") {
                LazyColumn {
                    items(files, key = { it.name + it.size }) { f ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(f.name, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    if (f.isDir) "文件夹" else formatSize(f.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FileSearchTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val roots = listOf(context.filesDir, context.cacheDir.parentFile,
        android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS),
        android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOCUMENTS))
    val results = remember(query) {
        if (query.length < 2) emptyList()
        else roots.filterNotNull().flatMap { root -> searchFiles(root, query, 2, 60) }.distinctBy { it.path }.take(80)
    }
    ToolScreen("文件搜索", onBack) {
        SectionCard(title = "按文件名搜索本机文件") {
            OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("文件名关键字") },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            Text("搜索应用目录、下载与文档目录（最多 80 条）。", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (results.isNotEmpty()) {
            SectionCard(title = "结果 · ${results.size}") {
                LazyColumn {
                    items(results, key = { it.path }) { f ->
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Text(f.name, style = MaterialTheme.typography.bodyMedium)
                            Text(f.path, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

private data class FoundFile(val name: String, val path: String)

private fun searchFiles(dir: java.io.File, query: String, depth: Int, limit: Int): List<FoundFile> {
    if (depth < 0 || !dir.exists() || !dir.canRead()) return emptyList()
    val out = mutableListOf<FoundFile>()
    try {
        dir.listFiles()?.forEach { f ->
            if (out.size >= limit) return@forEach
            if (f.name.contains(query, true)) out.add(FoundFile(f.name, f.absolutePath))
            if (f.isDirectory) out.addAll(searchFiles(f, query, depth - 1, limit - out.size))
        }
    } catch (e: Exception) { }
    return out
}

data class FileInfo(val name: String, val size: Long, val isDir: Boolean)

private fun displayName(context: Context, uri: Uri): String? {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) {
            val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (i >= 0) return c.getString(i)
        }
    }
    return uri.lastPathSegment
}

private fun queryChildren(context: Context, treeUri: Uri): List<FileInfo> {
    val result = mutableListOf<FileInfo>()
    val childrenUri = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, treeUri) ?: return result
    for (doc in childrenUri.listFiles()) {
        result.add(FileInfo(doc.name ?: "?", doc.length(), doc.isDirectory))
    }
    return result.sortedBy { it.name }
}

private fun formatSize(b: Long): String = when {
    b >= 1024L * 1024 -> "%.1f MB".format(b / 1024.0 / 1024)
    b >= 1024L -> "%.1f KB".format(b / 1024.0)
    else -> "$b B"
}
