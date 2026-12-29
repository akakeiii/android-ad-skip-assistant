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

## 构建说明

本仓库目前包含应用源码和主要 Gradle 配置。Gradle Wrapper 启动脚本及二进制 Wrapper JAR 尚未由本次聊天内容提供，因此当前仓库还不能保证通过 `./gradlew` 直接构建。

请使用与 Android Gradle Plugin 配套的 Gradle 版本，并在 Android SDK 中安装所需的 Android SDK Platform 36。构建前请先核对本机 Android Gradle Plugin 与 Gradle 版本兼容性。

## 许可证

本项目采用 MIT License，详见 [LICENSE](LICENSE)。
