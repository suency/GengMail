# Gengmail

Gengmail 是一个基于 Kotlin 和 Jetpack Compose 开发的 Android 邮件客户端示例项目。应用支持添加邮箱账号、配置 IMAP/POP3/SMTP 服务器、同步邮件列表、查看邮件详情，并在本地缓存账号配置和邮件数据。

## 功能特性

- 多邮箱账号管理
- 邮箱服务器配置和域名预设
- IMAP 邮件同步
- 收件箱、未读、最近、星标、草稿、已发送、垃圾邮件、废纸篓等分类入口
- 邮件列表和邮件详情查看
- HTML 邮件内容展示
- 邮件正文按需加载
- 邮件数量统计
- 本地缓存账号、邮件和域名预设数据

## 技术栈

- Kotlin
- Jetpack Compose
- Material 3
- Android Gradle Plugin
- Gradle Kotlin DSL
- Eclipse Angus Mail / Jakarta Mail

## 环境要求

- Android Studio
- JDK 21
- Android SDK 36
- Gradle Wrapper 已包含在项目中

项目主要版本：

| 依赖 | 版本 |
| --- | --- |
| Android Gradle Plugin | 9.2.1 |
| Kotlin Compose Plugin | 2.2.10 |
| Compose BOM | 2026.02.01 |
| Gradle | 9.4.1 |
| Min SDK | 24 |
| Target SDK | 36 |

## 快速开始

克隆项目：

```bash
git clone https://github.com/your-username/gengmail.git
cd gengmail
```

使用 Android Studio 打开项目，等待 Gradle 同步完成后，选择 `app` 运行配置并启动到模拟器或真机。

也可以使用命令行构建 Debug APK：

```bash
./gradlew assembleDebug
```

Windows PowerShell：

```powershell
.\gradlew.bat assembleDebug
```

构建产物位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 测试

运行本地单元测试：

```bash
./gradlew test
```

运行 Android 仪器测试：

```bash
./gradlew connectedAndroidTest
```

Windows PowerShell：

```powershell
.\gradlew.bat test
.\gradlew.bat connectedAndroidTest
```

## 邮箱配置说明

应用通过 IMAP 协议同步邮件。添加账号时需要填写邮箱地址、授权码或应用专用密码，以及对应的服务器配置。

内置预设包括：

- Gmail
- Outlook / Hotmail / Live
- 163 邮箱
- 126 邮箱
- 新浪邮箱
- 搜狐邮箱

不同邮箱服务商通常需要在网页版邮箱设置中开启 IMAP/SMTP，并生成授权码或应用专用密码。普通登录密码可能无法直接用于第三方客户端。

## 数据存储

应用使用 Android `SharedPreferences` 在本地保存：

- 邮箱账号配置
- 邮件缓存
- 域名服务器预设

当前项目没有后端服务，邮件数据不会上传到第三方服务器。请注意，账号授权码会保存在设备本地，生产环境建议改用 Android Keystore、EncryptedSharedPreferences 或其他更安全的凭据存储方案。

## 项目结构

```text
.
+-- app/
|   +-- build.gradle.kts
|   +-- src/
|       +-- main/
|       |   +-- AndroidManifest.xml
|       |   +-- java/com/bang/gengmail/
|       |   |   +-- MainActivity.kt
|       |   |   +-- ui/theme/
|       |   +-- res/
|       +-- test/
|       +-- androidTest/
+-- gradle/
|   +-- libs.versions.toml
|   +-- wrapper/
+-- build.gradle.kts
+-- settings.gradle.kts
+-- gradlew / gradlew.bat
```

## GitHub 上传前建议

上传仓库前建议确认以下文件不会被提交：

- `local.properties`
- `.gradle/`
- `.idea/`
- `build/`
- `app/build/`
- 个人邮箱账号、授权码、测试数据和签名文件

可以使用下面命令检查待提交文件：

```bash
git status
```

## 许可证

本项目暂未声明开源许可证。上传到 GitHub 前可以根据需要添加 `LICENSE` 文件，例如 MIT、Apache-2.0 或 GPL。
