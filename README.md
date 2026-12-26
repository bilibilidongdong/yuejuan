# 智能阅卷教师端 Android APK 工程

本工程为 `smart_grading_admin_full` 考务端内置手机版（`/m`）的标准 Android WebView 壳工程，支持：

- 局域网 HTTP 明文访问（`usesCleartextTraffic="true"`）与公网 HTTPS 穿透地址（Cloudflare Tunnel / Tailscale）
- 记住上次输入的考务端地址（`SharedPreferences`）
- 断网/连接失败重试页与切换服务器地址
- Android 返回键支持网页历史回退
- 自动加载 `<考务端地址>/m`

## 云端一键生成 `.apk`（推荐，无需本地装 Android Studio）

1. 在 GitHub 新建一个仓库并上传本目录全部文件（含 `.github/workflows/build-apk.yml`）。
2. 打开仓库的 **Actions** 页面，选择 **Build Android APK** → **Run workflow**。
3. 构建完成后（约 2 分钟），在产物 **Artifacts** 中下载 `smart-grading-teacher-apk` 即可得到可安装的 `app-debug.apk`。

## 本地构建

安装 JDK 17 与 Android SDK（API 34）及 Gradle 8.7 后，在工程根目录执行：

```bash
gradle assembleDebug
```

产物路径：`app/build/outputs/apk/debug/app-debug.apk`
