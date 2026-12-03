package com.projecttrack.app.data.backup

/**
 * 备份格式版本与数据库版本的兼容层。
 *
 * - `formatVersion` 描述 ZIP/JSON 容器结构，由对应的 reader 负责解码。
 * - `databaseVersion` 描述备份生成时的 Room schema；reader 负责把旧 schema 的 DTO
 *   映射到当前业务模型，而不是简单地要求它等于当前 Room 版本。
 *
 * 当前支持 format v1、database v1/v2：
 * - v1 备份没有项目视觉字段，使用默认图标/颜色；旧节点的 occurredAt 视为历史手动时间。
 * - v2 备份保留用户选择的图标、颜色和节点手动时间标志。
 * - 未知未来 databaseVersion 明确拒绝并提示升级，不修改现有数据。
 */
internal data class DecodedBackup(
    val manifest: BackupManifest,
    val data: BackupData,
)

internal object BackupCompatibility {

    fun decode(
        manifestJson: String,
        dataJson: String,
        currentDatabaseVersion: Int,
    ): DecodedBackup {
        val manifest = BackupJson.decodeManifest(manifestJson)

        if (manifest.formatVersion > BackupFormat.FORMAT_VERSION) {
            throw BackupValidationException(
                "不支持的备份格式版本：${manifest.formatVersion}（当前支持版本 ${BackupFormat.FORMAT_VERSION}），请升级应用后再恢复",
            )
        }
        if (manifest.formatVersion < BackupFormat.FORMAT_VERSION) {
            throw BackupValidationException(
                "不支持的备份格式版本：${manifest.formatVersion}（当前支持版本 ${BackupFormat.FORMAT_VERSION}）",
            )
        }
        if (manifest.databaseVersion > currentDatabaseVersion) {
            throw BackupValidationException(
                "备份数据库版本 ${manifest.databaseVersion} 高于当前应用支持的数据库版本 " +
                    "$currentDatabaseVersion，请升级应用后再恢复；现有数据未被修改",
            )
        }
        val reader: BackupDataReader = when (manifest.databaseVersion) {
            1 -> BackupV1Reader
            2 -> BackupV2Reader
            else -> throw BackupValidationException(
                "当前应用不支持从数据库版本 ${manifest.databaseVersion} 的备份恢复",
            )
        }
        if (!reader.supportsDatabaseVersion(manifest.databaseVersion)) {
            throw BackupValidationException(
                "当前应用不支持从数据库版本 ${manifest.databaseVersion} 的备份恢复",
            )
        }

        val rawData = BackupJson.decodeData(dataJson)
        val mappedData = reader.mapToCurrent(rawData, manifest.databaseVersion, currentDatabaseVersion)
        return DecodedBackup(manifest = manifest, data = mappedData)
    }
}

private interface BackupDataReader {
    fun supportsDatabaseVersion(version: Int): Boolean

    fun mapToCurrent(
        data: BackupData,
        sourceDatabaseVersion: Int,
        currentDatabaseVersion: Int,
    ): BackupData
}

/** v1 数据库备份：新增字段使用安全默认值，旧 occurredAt 作为历史手动时间保留。 */
private object BackupV1Reader : BackupDataReader {
    override fun supportsDatabaseVersion(version: Int): Boolean = version == 1

    override fun mapToCurrent(
        data: BackupData,
        sourceDatabaseVersion: Int,
        currentDatabaseVersion: Int,
    ): BackupData = data.copy(
        projects = data.projects.map { project ->
            project.copy(icon = "folder", color = "slate")
        },
        nodes = data.nodes.map { node ->
            node.copy(occurredAtManuallySet = true)
        },
    )
}

/** v2 数据库备份：项目视觉字段和节点手动时间标志按备份内容保留。 */
private object BackupV2Reader : BackupDataReader {
    override fun supportsDatabaseVersion(version: Int): Boolean = version == 2

    override fun mapToCurrent(
        data: BackupData,
        sourceDatabaseVersion: Int,
        currentDatabaseVersion: Int,
    ): BackupData = data
}
