# ProjectTrack 0.3.0 开发候选说明

[English](#projecttrack-030-development-candidate-notes)

> **状态：0.3.0 开发候选（Development Candidate），未发布。**
>
> `versionCode = 3`，`versionName = 0.3.0`；当前正式稳定版本仍是 **0.2.0（versionCode 2，Tag v0.2.0）**。本候选未签名、未创建 Tag/Release、未上传任何构建产物。

## 界面与操作重构

- 主页：品牌区、项目数量、项目卡片；卡片用底部分隔状态条突出“当前状态”和时间；设置入口清晰，新建项目为固定底部主操作。
- 项目详情：项目图标/名称/简介 Hero；当前状态 Spotlight 可进入当前节点；时间线/记录/文件三个分段；时间线按日期分组，带时间、节点标点和卡片；底部固定“记录当前情况”。
- 记录当前情况：显示所属项目上下文；标题、说明、手动时间、相关文件分节；文件添加入口为虚线区域；保存按钮固定在底部 Dock，键盘和系统导航栏出现时仍可用；部分失败保留节点并只重试失败文件。
- 新建项目：名称/简介简单表单；项目预览实时反映图标、颜色和名称；图标与识别色选择使用同一套视觉标识；未保存返回确认。
- 节点详情：所属项目、标题、说明、创建时间与手动指定时间（未设置显示“未指定”）、文字记录和文件分区；添加记录/导入文件/节点操作保持可达。
- 修复节点详情同时显示文字记录和文件时，两类自增 id 可能相同导致 LazyColumn 重复 key 崩溃的问题；两类列表 key 已加类型前缀，并有回归测试。
- 设置：首页仅保留外观主题、时间显示、备份与恢复三个列表项并显示当前摘要；三个子页分别提供主题预览、时间规则和本地备份操作。
- 本轮是 UI/交互重构：**没有提升 Room 版本（仍为 2）、没有改变备份格式（format 1 / databaseVersion 2）、没有新增迁移**。

## 主题与项目视觉

- 应用级整体主题：绿白（默认）、蓝白、黑白 Monochrome。
- 不依赖 Android 动态取色；选择主题不会被系统壁纸颜色覆盖。
- 主题写入本地偏好，切换立即生效，重启应用后保留。
- 项目新增持久化视觉标识：8 种 Material Icons 图标和 8 种识别色。
- 新建项目自动分配不同的默认图标/颜色组合；改名、编辑节点、备份恢复后保持稳定。
- 项目列表与详情显示同一视觉标识；图标有 `contentDescription`，颜色不是唯一信息载体。
- 项目编辑页提供图标/颜色选择器；视觉标识不表示阻塞、完成或任何固定流程状态。
- 图标为 Google Material Icons 本地 VectorDrawable，Apache-2.0；来源、许可和修改说明见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

## 统一“记录当前情况”

- 项目详情主操作改为 **记录当前情况**。
- 一次流程可填写自定义节点标题、当前情况说明、可选手动时间，并选择多个相关文件。
- 先创建节点，再导入文件；文件完全可选。
- 保存时防止重复点击重复创建节点；显示节点保存与文件导入状态。
- 节点成功但部分文件失败时保留节点，列出失败文件；只重试失败文件，不重复创建节点。
- 原有的节点编辑、文字记录和文件入口保留为次要能力。
- 未保存的节点/项目/统一记录表单在返回时显示放弃确认。

## 节点时间规则

- `createdAt` 在节点创建时写入一次，之后不可变。
- `occurredAt` 只有用户明确开启“手动指定节点时间”并确认保存时才改变；新增 `occurredAtManuallySet` 标志区分是否手动。
- 编辑标题、说明、文件关联或记录不会改变两个时间。
- 时间线排序和“当前状态”默认按创建时间；设置页可切换为手动指定时间，仅改变视图，不写数据库。
- 手动依据下，未明确设置手动时间的节点回退到创建时间；次级排序稳定使用 createdAt、id。
- Room 1→2 迁移保留旧 createdAt/occurredAt 原值；默认仍按创建时间显示。

## Room 与备份兼容

- Room schema 从 1 升级到 **2**，新增项目 icon/color 和节点 `occurredAtManuallySet`；提供真实 `Migration 1→2`，没有破坏性回退。
- 保留 `app/schemas/.../1.json`，新增 `2.json`。
- 备份 formatVersion 保持 1；databaseVersion 记录 2。
- v1 备份恢复时项目视觉字段使用默认值，旧 occurredAt 作为历史手动时间保留。
- v2 备份完整保留图标、颜色、手动时间标志和两个时间原值；恢复后生成新 ID 但视觉标识不变。
- 未知未来格式/数据库版本明确拒绝并提示升级，不修改现有数据。
- 附件大小、SHA-256、关系与路径校验继续有效。
- **旧数据继承**：本轮 UI 重构没有修改实体、DAO、数据库版本或备份 reader；既有数据库通过只读关系/字段检查，旧项目列表可直接显示。0.2.0/本轮 0.3.0 开发数据均不迁移、不重置、不要求重新创建项目。

## 测试与设备

- JVM：**89 tests，0 failures/errors/skips**（保留原 77 项，并新增时间/视觉/备份/repository/重复 key 回归测试）。
- Android 仪器测试：**24 tests**。
- API 36：**24/24 通过**。
- API 26：**24/24 通过**（SAF MediaStore 测试按既有 API29+ 条件跳过）。
- 新增覆盖：三主题持久化与预览、设置三子页、项目视觉创建与恢复、Room 1→2、v1/v2 备份、节点时间不可变、文件关联不改时间、设置切换不改写时间、统一流程无附件/有附件/部分失败重试、既有数据库只读继承检查、Compose 主页/详情/记录/设置流程、可访问性 contentDescription、键盘场景保存按钮、横竖屏布局。
- 红米 M511CD / API 37 当前未连接：**BLOCKED_PHONE**，未执行本轮真机复测；不能声称真机已验证。
- `assembleDebug`、`assembleDebugAndroidTest`、`testDebugUnitTest`、`lint`、`assembleRelease`、`bundleRelease` 全部通过；Lint 0 errors / 4 warnings。
- Release/AAB 仅为未签名候选构建，未上传；不包含 debug 测试宿主，无新增 Internet/相机/麦克风/外部存储权限。

## 已知限制

- 0.3.0 尚未发布、未正式签名；发布前必须由主审核重新审查、签名、测试并明确批准。
- 红米 API 37 未连接，本轮真机验证缺失。
- API 31/32 和其它 OEM ROM 未验证。
- 低存储、大备份人工取消、进程被杀恢复仍需更多设备级验证。
- 离线正式密钥备份仍按所有者决定暂缓，风险未消除。
- 历史一次性 HyperOS 空白窗口本轮未复现，不能据此证明已修复。
- 文件浏览器和媒体预览已保持功能并映射主题，但媒体预览页不是本轮页面级重绘范围；无大屏平板专项排版。

---

# ProjectTrack 0.3.0 Development Candidate Notes

> **Status: 0.3.0 development candidate; not released.**
>
> `versionCode = 3`, `versionName = 0.3.0`; the current published stable version remains **0.2.0 (versionCode 2, tag v0.2.0)**. This candidate is unsigned, has no tag or GitHub Release, and no build artifact has been uploaded.

## UI and interaction refactor

- Home: brand area, project count, and project cards. A separated status strip emphasizes each project's “current status” and time; the settings entry is clear and “New project” is the fixed bottom primary action.
- Project detail: icon/name/description hero; a current-status spotlight that opens the current node; distinct Timeline/Records/Files sections; a date-grouped timeline with time, node dot, and cards; a fixed bottom “Record current status” action.
- Record current status: project context; sectioned title, description, manual time, and files; a dashed file drop area; save stays in a bottom dock and remains available with the keyboard and system navigation; partial failures keep the node and retry only failed files.
- New project: simple name/description form, live project preview reflecting icon/color/name, one visual identity system for icon/color selection, and an unsaved-change prompt.
- Node detail: owning project, title, description, created time vs. manual time (“Not specified” when unset), notes, and files; add-note/import-file/node-actions remain reachable.
- Fixed a crash when a node showed both notes and files whose independently auto-incremented IDs matched: LazyColumn keys are now prefixed by item type, with regression tests.
- Settings: home lists only Appearance, Time Display, and Backup & Restore with current summaries; three subpages provide theme previews, time rules, and local backup actions.
- This round is a UI/interaction refactor: **Room is not bumped (still 2), the backup format is unchanged (format 1 / databaseVersion 2), and no new migration is added**.

## Themes and project visuals

- App-level themes: Green & White (default), Blue & White, and Monochrome.
- No Android dynamic color; the selected theme is not overridden by wallpaper colors.
- Theme choice is stored in local preferences, applies immediately, and survives process recreation.
- Projects have persistent visual identifiers: eight Material Icons and eight identification colors.
- New projects receive varied default icon/color combinations; identity stays stable across renames, node edits, and backup/restore.
- Project list and project detail show the same visual identity. Icons have `contentDescription`; color is not the only information carrier.
- The project editor offers icon/color pickers. Visuals do not encode blockers, completion, or any fixed workflow state.
- Icons are bundled Google Material Icons VectorDrawables under Apache-2.0; sources, license, and modifications are documented in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Unified “Record current status”

- The project detail primary action is now **Record current status**.
- One flow accepts a custom node title, current status description, optional manual time, and multiple optional related files.
- The node is created first, then files are imported; files are never mandatory.
- Repeated taps cannot create duplicate nodes; node-save and file-import states are shown.
- If the node succeeds but some files fail, the node is kept, failures are listed, and only failed files can be retried without creating another node.
- Existing node editing, notes, and file entry points remain available as secondary capabilities.
- Unsaved node/project/status forms prompt before discarding changes.

## Node time rules

- `createdAt` is written once at node creation and is immutable.
- `occurredAt` changes only when the user explicitly enables manual time and saves; a new `occurredAtManuallySet` flag distinguishes it.
- Editing title, description, file associations, or notes never changes either timestamp.
- Timeline ordering and “current status” default to creation time. A settings option can switch to manually specified time for display only, without database writes.
- Under manual basis, nodes without an explicit manual time fall back to creation time; secondary ordering is stable by createdAt then id.
- Room 1→2 preserves old createdAt/occurredAt values; the default display remains creation time.

## Room and backup compatibility

- Room schema increments from 1 to **2** with project icon/color and node `occurredAtManuallySet`; a real `Migration 1→2` is provided with no destructive fallback.
- `app/schemas/.../1.json` is retained and `2.json` is added.
- Backup formatVersion remains 1; databaseVersion records 2.
- v1 restores use default visual fields and preserve old occurredAt values as historical manual times.
- v2 restores preserve icons, colors, manual-time flags, and both timestamp values; IDs are remapped but visuals remain stable.
- Unknown future format/database versions are rejected with upgrade guidance and no partial restore.
- Existing attachment size, SHA-256, relationship, and path validation remains in force.
- **Existing-data inheritance**: this UI refactor does not modify entities, DAOs, database version, or backup readers. The existing database passed read-only field/relationship checks, and old project data rendered directly. No reset, no reinstall, and no project recreation is required.

## Tests and devices

- JVM: **89 tests, 0 failures/errors/skips** (the original 77 plus time/visual/backup/repository and duplicate-key regression tests).
- Android instrumentation: **24 tests**.
- API 36: **24/24 passed**.
- API 26: **24/24 passed** (SAF MediaStore test skipped by its existing API29+ condition).
- Added coverage: theme persistence/previews, settings subpages, project visual creation/restore, Room 1→2, v1/v2 backups, immutable node times, file association not changing times, time-setting switch not mutating stored values, unified flow without/with attachments and partial-failure retry, existing-database read-only inheritance, Compose home/detail/record/settings flows, accessibility content descriptions, save button with keyboard, and portrait/landscape layouts.
- Redmi M511CD / API 37 is not connected: **BLOCKED_PHONE**; no phone retest was performed for this round.
- `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest`, `lint`, `assembleRelease`, and `bundleRelease` all passed; Lint has 0 errors / 4 warnings.
- Release/AAB are unsigned candidate builds only and were not uploaded. No debug test host is included, and no Internet/camera/microphone/external-storage permission was added.

## Known limitations

- 0.3.0 is not released or production-signed; review, signing, testing, and explicit owner approval are required before release.
- Redmi API 37 is unavailable, so this round has no phone verification.
- API 31/32 and other OEM ROMs are not verified.
- Low-storage, large-backup manual cancellation, and process-killed recovery need further device-level verification.
- Offline production-key backup remains deferred by the owner; the risk is not eliminated.
- The historical one-off HyperOS blank window was not reproduced this round; that does not prove it is fixed.
- The file browser and media preview retain functionality and map the theme, but the media preview page is outside this round's page-level redraw; large-tablet layout is not specially tuned.
