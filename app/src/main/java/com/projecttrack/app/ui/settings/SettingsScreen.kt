package com.projecttrack.app.ui.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.data.preferences.AppTheme
import com.projecttrack.app.data.preferences.NodeTimeBasis
import com.projecttrack.app.ui.AppViewModelProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("整体主题", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "选择后立即生效，并保留到下次启动。不依赖系统壁纸动态取色。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AppTheme.entries.forEach { theme ->
                ThemeOptionRow(
                    theme = theme,
                    selected = state.theme == theme,
                    onClick = { viewModel.selectTheme(theme) },
                )
            }

            Spacer(Modifier.height(8.dp))
            Text("时间显示依据", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "这里只改变时间线排序和“当前状态”的计算方式，不会改写任何节点的创建时间或手动时间。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            NodeTimeBasis.entries.forEach { basis ->
                TimeBasisOptionRow(
                    basis = basis,
                    selected = state.timeBasis == basis,
                    onClick = { viewModel.selectTimeBasis(basis) },
                )
            }

            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("节点时间规则", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "创建时间在节点创建时写入一次，之后永不变更；手动指定时间只在明确编辑时改变。编辑标题、说明或关联文件不会修改两个时间。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionRow(
    theme: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val (title, description, swatches) = when (theme) {
        AppTheme.MONOCHROME -> Triple(
            "黑白 Monochrome",
            "中性黑白灰，清晰对比，不等于强制深色模式",
            listOf(Color(0xFF1B1B1D), Color(0xFFE3E2E6), Color(0xFFFFFFFF)),
        )
        AppTheme.BLUE_WHITE -> Triple(
            "蓝白 Blue & White",
            "浅色背景配蓝色主色",
            listOf(Color(0xFF1565C0), Color(0xFFD3E4FF), Color(0xFFF8FAFF)),
        )
        AppTheme.GREEN_WHITE -> Triple(
            "绿白 Green & White",
            "默认主题；浅色背景配绿色主色",
            listOf(Color(0xFF1F6F5C), Color(0xFFA7F2D9), Color(0xFFF6FBF8)),
        )
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "主题选项：$title" },
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                swatches.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(color, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeBasisOptionRow(
    basis: NodeTimeBasis,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val (title, description) = when (basis) {
        NodeTimeBasis.CREATED -> "创建时间（默认）" to "按节点创建时间排序和选择当前状态；升级后默认使用此规则"
        NodeTimeBasis.MANUAL -> "手动指定时间" to "仅对明确设置过手动时间的节点使用该时间；未设置的节点回退到创建时间"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "时间依据：$title" },
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
