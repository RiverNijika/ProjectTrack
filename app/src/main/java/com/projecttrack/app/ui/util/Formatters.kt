package com.projecttrack.app.ui.util

import com.projecttrack.app.data.model.FileCategory
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {
    private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.CHINA)
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.CHINA)
    private val clockFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.CHINA)
    private val compactDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd", Locale.CHINA)
    private val monthDayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("M 月 d 日", Locale.CHINA)
    private val yearMonthDayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy 年 M 月 d 日", Locale.CHINA)

    fun dateTime(epochMillis: Long): String = zoned(epochMillis).format(dateTimeFormatter)

    fun date(epochMillis: Long): String = zoned(epochMillis).format(dateFormatter)

    fun clock(epochMillis: Long): String = zoned(epochMillis).format(clockFormatter)

    /** 节点详情等紧凑位置使用的日期时间，例如 2026.12.03 · 23:18。 */
    fun compactDateTime(epochMillis: Long): String {
        val zoned = zoned(epochMillis)
        return "${zoned.format(compactDateFormatter)} · ${zoned.format(clockFormatter)}"
    }

    /** 列表中的相对日期时间：今天/昨天 HH:mm，更早显示 M 月 d 日 HH:mm。 */
    fun relativeDateTime(epochMillis: Long): String {
        val zoned = zoned(epochMillis)
        val date = zoned.toLocalDate()
        val today = LocalDate.now()
        return when {
            date == today -> "今天 ${zoned.format(clockFormatter)}"
            date == today.minusDays(1) -> "昨天 ${zoned.format(clockFormatter)}"
            date.year == today.year -> "${zoned.format(monthDayFormatter)} ${zoned.format(clockFormatter)}"
            else -> "${zoned.format(yearMonthDayFormatter)} ${zoned.format(clockFormatter)}"
        }
    }

    /** 时间线日期分组主标签：今天、昨天或具体日期。 */
    fun dayGroupLabel(epochMillis: Long): String {
        val date = zoned(epochMillis).toLocalDate()
        val today = LocalDate.now()
        return when (date) {
            today -> "今天"
            today.minusDays(1) -> "昨天"
            else -> if (date.year == today.year) {
                zoned(epochMillis).format(monthDayFormatter)
            } else {
                zoned(epochMillis).format(yearMonthDayFormatter)
            }
        }
    }

    /** 时间线日期分组附注。 */
    fun dayGroupDetail(epochMillis: Long): String {
        val date = zoned(epochMillis).toLocalDate()
        val today = LocalDate.now()
        return if (date.year == today.year) {
            zoned(epochMillis).format(monthDayFormatter)
        } else {
            zoned(epochMillis).format(yearMonthDayFormatter)
        }
    }

    private fun zoned(epochMillis: Long): ZonedDateTime =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())

    fun fileSize(bytes: Long): String {
        if (bytes < 0) return "大小未知"
        if (bytes < 1024) return "$bytes B"
        val kilo = bytes / 1024.0
        if (kilo < 1024) return String.format(Locale.CHINA, "%.1f KB", kilo)
        val mega = kilo / 1024.0
        if (mega < 1024) return String.format(Locale.CHINA, "%.1f MB", mega)
        return String.format(Locale.CHINA, "%.2f GB", mega / 1024.0)
    }

    fun categoryLabel(category: FileCategory): String = when (category) {
        FileCategory.AUDIO -> "音频"
        FileCategory.VIDEO -> "视频"
        FileCategory.TEXT -> "文本"
        FileCategory.OTHER -> "其他"
    }

    fun nodeLocation(projectName: String, nodeTitle: String?): String =
        if (nodeTitle == null) "$projectName · 未关联节点" else "$projectName · $nodeTitle"

    /** 播放进度格式化：mm:ss，超过一小时为 h:mm:ss。 */
    fun duration(millis: Long): String {
        val safeMillis = millis.coerceAtLeast(0L)
        val totalSeconds = safeMillis / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = totalSeconds / 3600
        return if (hours > 0) {
            String.format(Locale.CHINA, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.CHINA, "%02d:%02d", minutes, seconds)
        }
    }
}
