# 开屏广告自动跳过助手

一个本地运行的 Android 无障碍辅助工具。它尝试在当前界面中识别明确标注为“跳过”“跳过广告”或“关闭广告”的可访问性节点，并点击对应的可点击控件。

## 功能

- 通过 Android AccessibilityService 监听窗口状态和内容变化。
- 仅匹配明确的跳过/关闭标签，包括部分带倒计时数字的标签。
- 查找匹配文本所在节点的可点击父节点。
- 使用点击冷却和重复尝试保护，避免频繁触发。

## 限制与隐私

- 不保证兼容所有应用或广告。
- 如果广告按钮是无文字图片、不可访问节点，或应用没有提供无障碍语义，本工具可能无法识别。
- 不使用坐标猜测，不读取网络流量，不承诺绕过没有跳过入口的广告。
- 无障碍权限可以读取当前窗口的可访问性内容；请仅在理解该权限用途后启用。

## 项目配置

- Application ID：`cn.local.adskip`
- Namespace：`cn.local.adskip`
- Min SDK：34
- Compile SDK：36
- Target SDK：35
- Version：1.0.0
- Gradle：9.6.1
- Android Gradle Plugin：9.3.1

## 构建说明

仓库已包含 Gradle Wrapper 文件（`gradlew`、`gradlew.bat` 和 `gradle/wrapper/gradle-wrapper.jar`）。

在已安装 Android SDK Platform 36 的环境中，可运行：

```bash
./gradlew assembleDebug
```

Windows 环境可运行：

```bat
gradlew.bat assembleDebug
```

首次构建时，Gradle 需要联网下载所需的 Gradle 插件和依赖。当前仅补齐了 Wrapper 文件，尚未在本次操作中验证整个 Android 项目能否成功编译。

## 许可证

本项目采用 MIT License，详见 [LICENSE](LICENSE)。


## 自动构建

每次向 `main` 分支推送提交时，GitHub Actions 会尝试构建 Debug APK，并将构建产物保存为 `adskip-assistant-debug-apk` 工作流附件（保留 14 天）。
