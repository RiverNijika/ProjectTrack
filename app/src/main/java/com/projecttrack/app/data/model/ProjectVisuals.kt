package com.projecttrack.app.data.model

/** 项目基础图标。ID 持久化到数据库和备份，保持稳定。 */
enum class ProjectIcon(val storageId: String) {
    FOLDER("folder"),
    FLAG("flag"),
    ROCKET("rocket_launch"),
    CODE("code"),
    BUILD("build"),
    DESCRIPTION("description"),
    CHECK_CIRCLE("check_circle"),
    WARNING("warning"),
    ;

    companion object {
        val DEFAULT = FOLDER

        fun fromStorage(value: String?): ProjectIcon =
            entries.firstOrNull { it.storageId == value } ?: DEFAULT
    }
}

/** 项目识别色。仅用于视觉区分，不表示阻塞、完成或其他固定状态。 */
enum class ProjectColor(val storageId: String) {
    SLATE("slate"),
    BLUE("blue"),
    TEAL("teal"),
    GREEN("green"),
    AMBER("amber"),
    ORANGE("orange"),
    ROSE("rose"),
    PURPLE("purple"),
    ;

    companion object {
        val DEFAULT = BLUE

        fun fromStorage(value: String?): ProjectColor =
            entries.firstOrNull { it.storageId == value } ?: DEFAULT
    }
}

data class ProjectVisual(
    val icon: ProjectIcon = ProjectIcon.DEFAULT,
    val color: ProjectColor = ProjectColor.DEFAULT,
)

/**
 * 新项目默认视觉组合：按图标/颜色序列轮换，避免相邻项目连续完全相同。
 * 已有项目不会因为改名、节点编辑或重启而重新分配。
 */
object ProjectVisualDefaults {
    val MIGRATION_DEFAULT = ProjectVisual(ProjectIcon.FOLDER, ProjectColor.SLATE)

    private val icons = ProjectIcon.entries
    private val colors = ProjectColor.entries

    fun next(existingProjectCount: Int): ProjectVisual {
        val index = existingProjectCount.coerceAtLeast(0)
        return ProjectVisual(
            icon = icons[index % icons.size],
            color = colors[index % colors.size],
        )
    }
}
