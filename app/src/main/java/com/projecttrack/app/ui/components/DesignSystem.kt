package com.projecttrack.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projecttrack.app.ui.theme.trackPalette

/**
 * 原型中的品牌标记：强调色圆角方块内的简化进度轨。
 * 本地绘制，不引入远程资源；装饰性图形不进入语义树。
 */
@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 30.dp) {
    val palette = trackPalette()
    Canvas(
        modifier = modifier
            .size(size)
            .background(palette.accent, RoundedCornerShape(size * 0.30f)),
    ) {
        val stroke = this.size.minDimension * 0.075f
        val start = Offset(this.size.width * 0.28f, this.size.height * 0.67f)
        val mid = Offset(this.size.width * 0.50f, this.size.height * 0.40f)
        val end = Offset(this.size.width * 0.74f, this.size.height * 0.57f)
        drawLine(
            color = palette.onAccent,
            start = start,
            end = mid,
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = palette.onAccent,
            start = mid,
            end = end,
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawCircle(palette.onAccent, radius = stroke * 0.9f, center = start)
        drawCircle(palette.onAccent, radius = stroke * 1.2f, center = mid)
        drawCircle(palette.onAccent, radius = stroke * 0.9f, center = end)
    }
}

@Composable
fun BrandWordmark(modifier: Modifier = Modifier) {
    val palette = trackPalette()
    Text(
        text = "ProjectTrack",
        modifier = modifier,
        color = palette.ink,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        letterSpacing = (-0.2).sp,
    )
}

/** 圆形、带细边框的返回/更多按钮，对应原型的 round-btn。 */
@Composable
fun RoundIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
) {
    val palette = trackPalette()
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .semantics { this.contentDescription = contentDescription },
        shape = CircleShape,
        color = palette.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.inkSecondary,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
fun ProjectTrackTopRow(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    title: String? = null,
    moreDescription: String? = null,
    onMore: (() -> Unit)? = null,
) {
    val palette = trackPalette()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            RoundIconButton(contentDescription = "返回", onClick = onBack)
        }
        if (title != null) {
            if (onBack != null) Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink,
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (onMore != null && moreDescription != null) {
            RoundIconButton(
                contentDescription = moreDescription,
                onClick = onMore,
                icon = Icons.Default.MoreVert,
            )
        }
    }
}

@Composable
fun TrackCountBadge(text: String, modifier: Modifier = Modifier) {
    val palette = trackPalette()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(7.dp),
        color = palette.accentSoft,
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.accentLine),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = palette.accent,
        )
    }
}

@Composable
fun FormSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    val palette = trackPalette()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = palette.inkSecondary,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.line),
        )
    }
}

@Composable
fun InfoNote(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Info,
) {
    val palette = trackPalette()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.muted,
            modifier = Modifier.size(14.dp).padding(top = 2.dp),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = palette.muted,
        )
    }
}

/** 底部主操作 Dock；包含导航栏与输入法 insets，避免被系统栏或键盘遮挡。 */
@Composable
fun BottomDock(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = trackPalette()
    Surface(color = palette.paper, modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            content()
        }
    }
}

@Composable
fun PrimaryDockButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector = Icons.Default.Add,
    contentDescription: String = text,
) {
    val palette = trackPalette()
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .semantics { this.contentDescription = contentDescription },
        enabled = enabled && !loading,
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.accent,
            contentColor = palette.onAccent,
            disabledContainerColor = palette.accent.copy(alpha = 0.36f),
            disabledContentColor = palette.onAccent.copy(alpha = 0.75f),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = palette.onAccent,
            )
        } else {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * 虚线边框容器，对应原型的 dropzone / empty panel。
 */
@Composable
fun DashedPanel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = trackPalette()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent, RoundedCornerShape(16.dp)),
    ) {
        content()
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 1.dp.toPx()
            val corner = 16.dp.toPx()
            drawRoundRect(
                color = palette.lineStrong,
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(
                    width = stroke,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 7.dp.toPx())),
                ),
            )
        }
    }
}

/** 文件添加入口：原型中的虚线 dropzone。 */
@Composable
fun Dropzone(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "添加相关文件",
    subtitle: String = "保存后自动关联到该节点",
    enabled: Boolean = true,
) {
    val palette = trackPalette()
    DashedPanel(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = title },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 17.dp, horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = palette.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.padding(7.dp).size(15.dp),
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = palette.inkSecondary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.faint,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun EmptyPanel(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Info,
) {
    val palette = trackPalette()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 26.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.surfaceAlt,
            border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.faint,
                modifier = Modifier.padding(9.dp).size(19.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = palette.inkSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = palette.faint,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.82f),
        )
    }
}

@Composable
fun DashedEmptyPanel(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Info,
) {
    val palette = trackPalette()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(1.dp),
    ) {
        EmptyPanel(title = title, description = description, icon = icon)
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 1.dp.toPx()
            val corner = 16.dp.toPx()
            drawRoundRect(
                color = palette.lineStrong,
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(
                    width = stroke,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 7.dp.toPx())),
                ),
            )
        }
    }
}

@Composable
fun VerticalRule(modifier: Modifier = Modifier) {
    val palette = trackPalette()
    Box(modifier = modifier.width(1.dp).background(palette.line))
}

/**
 * 时间戳使用的等宽小标签，保证时间数字在列表中不跳动。
 */
@Composable
fun MonoLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    val palette = trackPalette()
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = color ?: palette.faint,
    )
}
