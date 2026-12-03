# 第三方资源与许可 / Third-Party Notices

## Google Material Icons

本项目使用以下 Google Material Icons 基础图标，并将其转换为 Android VectorDrawable（仅保留 `pathData`，使用应用内 `tint` 着色；未修改图标形状）：

The project uses the following Google Material Icons and converts them to Android VectorDrawables (only `pathData` is retained and app-side `tint` is used; icon shapes are unchanged):

| 图标 / Icon | 官方来源 / Official source |
| --- | --- |
| folder | https://github.com/google/material-design-icons/blob/master/src/file/folder/materialicons/24px.svg |
| flag | https://github.com/google/material-design-icons/blob/master/src/content/flag/materialicons/24px.svg |
| rocket_launch | https://github.com/google/material-design-icons/blob/master/src/action/rocket_launch/materialicons/24px.svg |
| code | https://github.com/google/material-design-icons/blob/master/src/action/code/materialicons/24px.svg |
| build | https://github.com/google/material-design-icons/blob/master/src/action/build/materialicons/24px.svg |
| description | https://github.com/google/material-design-icons/blob/master/src/action/description/materialicons/24px.svg |
| check_circle | https://github.com/google/material-design-icons/blob/master/src/action/check_circle/materialicons/24px.svg |
| warning | https://github.com/google/material-design-icons/blob/master/src/alert/warning/materialicons/24px.svg |

- 许可：Apache License 2.0。
- 完整许可文本：`app/src/main/assets/licenses/material-design-icons-Apache-2.0.txt`。
- 修改说明：将 SVG 的图标路径转换为 Android VectorDrawable 的 24dp/24 viewport 资源；移除了 SVG 中的空 `<rect>`，颜色由应用主题在 Compose 中着色。
- 图标仅用于项目视觉识别，不表示固定状态、阻塞或完成。
- 图标随 APK 打包，不在运行时联网下载；没有引用远程图片 URL。

License: Apache License 2.0. The full license text is packaged at `app/src/main/assets/licenses/material-design-icons-Apache-2.0.txt`.

Modification notice: SVG icon paths were converted into Android VectorDrawable resources with a 24dp/24 viewport; empty SVG `<rect>` elements were omitted and color is applied by the app theme in Compose. The icons are used only for visual project identification, not as fixed status, blocker, or completion semantics. Icons are bundled in the APK and are never downloaded at runtime; no remote image URLs are used.
