# 火把 接手开发文档

> 版本 0.2.0（versionCode 200）· 面向接手者的工程说明
> 本文档只写"代码里真实成立的事"，凡是没落地的一律放在「待办与坑」里，不当成已实现功能描述。

---

## 1. 这是什么

一个 Android 端的 Minecraft Java 版启动器（自研，非 FCL 套壳，但输入子系统和部分安装逻辑参考了 FoldCraftLauncher 1.3.5.2）。

- **UI 形态**：竖屏，复刻网易版《我的世界》手机版主页风格（米黄底、棕木导航、场景图桌面）。
- **核心能力**：版本下载与安装、Fabric/Forge 加载器安装、实例（存档）管理、JRE 管理与解压、游戏进程启动、Mod/材质包扫描、崩溃日志分析、局域网服务器发现、微软/Authlib 账号登录、实例打包导入导出、控制器布局编辑。
- **不做的**：不连网易服务器，不实现会员/签到/通行证这类网易专有业务。

---

## 2. 构建环境

| 项 | 值 |
|---|---|
| JDK | 17（`JAVA_HOME=/home/user/tools/jdk17`） |
| Android SDK | platform 35、build-tools 35.0.0（`ANDROID_HOME=/home/user/tools/android-sdk`） |
| Gradle | 8.9（`/home/user/tools/gradle/bin/gradle`） |
| AGP / Kotlin | 8.7.3 / 2.0.21 |
| minSdk / targetSdk / compileSdk | 26 / 35 / 35 |
| 应用 ID | `com.torch.launcher` |

构建前必须清代理，否则 Gradle 走不通：

```bash
unset HTTP_PROXY HTTPS_PROXY http_proxy https_proxy
```

### 两种包

| 包型 | 命令 | 产物 | 体积 |
|---|---|---|---|
| 轻量 UI 壳 | 加 `-PuiShell=1` | 只含 Compose UI + 代码 | ≈ 20 MB |
| 完整包 | 不加参数 | 含 JRE 资产 + native .so | ≈ 114 MB |

```bash
# 只查编译错误（约 20–40 s）
gradle :app:compileDebugKotlin --console=plain --project-cache-dir ./.pc -PuiShell=1

# 打包
rm -f app/build/outputs/apk/debug/app-debug.apk
gradle :app:assembleDebug --console=plain --project-cache-dir ./.pc -PuiShell=1
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

### `-PuiShell=1` 开关原理

`app/build.gradle.kts` 顶部读取属性，命中后做三件事：

```kotlin
sourceSets.getByName("main") {
    jniLibs.setSrcDirs(listOf<File>())
    assets.setSrcDirs(listOf<File>())
}
packaging {
    jniLibs.excludes += "**/*.so"
    resources.excludes += "assets/runtime/java/**"
}
```

注意三个坑：

1. **必须 `setSrcDirs`**。`srcDirs(emptyList())` 是"追加"语义，清不掉默认目录，包仍然是 114 MB。
2. `packaging { assets.excludes += ... }` 不是合法字段，写了直接编译失败。资产裁剪只能靠 `sourceSets.assets.setSrcDirs`。
3. `jniLibs.useLegacyPackaging = true` 是**必须**的：JVM 侧按真实文件路径 `dlopen`，native 库必须解压到 `nativeLibraryDir`，不能留在 APK 压缩包里。

---

## 3. 代码结构

```
app/src/main/java/com/torch/launcher/
├── TorchApp.kt                  Application，初始化 AppGraph
├── MainActivity.kt           唯一 Launcher 入口（竖屏锁定）
├── core/                     纯逻辑层，无 Compose 依赖
│   ├── AppGraph.kt           手写依赖容器（无 DI 框架）
│   ├── LauncherSettings.kt   DataStore 偏好
│   ├── runtime/              JRE 管理、启动参数拼装、渲染器规格
│   ├── install/              版本安装 + Fabric/Forge 安装器
│   ├── version/              version_manifest / version.json / rules 解析
│   ├── instance/             实例模型、仓库、实例包导入导出
│   ├── download/             下载队列、断点续传
│   ├── mod/ modpack/         Mod 解析（依赖图、版本区间）、整合包导入
│   ├── account/              微软 OAuth、Authlib、令牌存储
│   ├── save/ server/ crash/  存档、局域网发现、崩溃分析
│   └── protocol/             NBT、VarInt、ServerPing
├── feature/                  每个功能页一个包（Compose）
└── ui/                       MainScreen 外壳 + theme
```

95 个 Kotlin 文件，约 1.5 万行。

### 关键文件职责

| 文件 | 职责 | 接手注意 |
|---|---|---|
| `ui/MainScreen.kt` | 全局外壳：5 个 tab + 字符串式 overlay 路由 | 所有页面跳转都在这里，加页面先加分支 |
| `feature/netease/GameHomePage.kt` | 网易风主页 + 底部棕木导航栏 | 布局改动最频繁的文件 |
| `feature/netease/InstanceListPage.kt` | 存档列表（启动/删除/版本管理入口） | |
| `feature/netease/FeedPage.kt` | 公告页，拉远端 JSON | 远端地址在文件顶部常量 |
| `feature/home/LauncherViewModel.kt` | 主页状态聚合 | `lastPlayed` 派生属性决定"上次游玩"条是否出现 |
| `core/runtime/GameLauncher.kt` | 组装 JVM 命令行、起进程、收集 stdout | 启动参数出错绝大多数在这里 |
| `core/runtime/RuntimePaths.kt` | 从 `release` 文件推 JRE 目录结构 | 支持 jdk8 与 17/21 两套布局 |
| `core/install/GameInstaller.kt` | 版本安装主流程 | 与 `DownloadQueue` 强耦合 |
| `input/` | TouchController 代理、键位映射、布局仓库与编辑器 | 布局文件后缀 `.torchlayout`，默认布局名"默认" |

### 依赖容器

没有 Hilt/Koin。`AppGraph` 是手写单例容器，`init(context)` 里按顺序 new 出各仓库，`TorchApp.onCreate` 调一次。新增仓库就在 `AppGraph` 加一个 `lateinit var`，别在 ViewModel 里直接 new。

---

## 4. UI 导航模型

**没有用 Navigation Compose**（依赖里引了 `navigation-compose`，但工程里不存在 `NavHost`，是历史遗留，可以删）。

导航靠两个状态变量：

```kotlin
private const val TAB_FEED = 0      // 新鲜事
private const val TAB_FRIENDS = 1   // 好友 / 联机大厅
private const val TAB_GAME = 2      // 游戏（默认）
private const val TAB_COMMUNITY = 3 // 控件市场
private const val TAB_ME = 4        // 我

var tab by rememberSaveable { mutableIntStateOf(TAB_GAME) }
var overlay by rememberSaveable { mutableStateOf("") }      // 全屏覆盖页
var showSaves by rememberSaveable { mutableStateOf(false) } // 存档列表
var showVersions by rememberSaveable { mutableStateOf(false) } // 版本文件管理
```

`overlay` 的取值（字符串前缀路由）：

| 值 | 页面 |
|---|---|
| `""` | 无覆盖，显示 tab 内容 |
| `detail:<instanceId>` | 实例详情 |
| `mods:<instanceId>` | Mod 管理 |
| `packs:<instanceId>` | 材质/光影包 |
| `crash:<instanceId>` | 崩溃分析 |
| `account` | 账号 |
| `layouts` | 控制器布局市场 |
| `download` | 版本/资源下载 |

追加页面 = 在 `when (overlay)` 里加分支 + 在入口处赋值，没有别的注册步骤。

---

## 5. 主题与视觉约束（硬要求）

用户明确要求：**永远亮色，不允许跟随系统深色，任何页面不得出现暗底**。

- `MainActivity` 里写死 `SfTheme(dark = false)`，不要接 `isSystemInDarkTheme()`。
- `Theme.kt` 的 Light 色板是网易米黄 + 草绿：background `#F6EFD9`、surface `#FFFDF6`、primary `#4E8F2E`、onSurface `#3A2E20`、outline `#A08B6A`。
- `res/values/themes.xml` 的 `windowBackground` 必须是 `#FFF6EFD9`，同时 `windowLightStatusBar` / `windowLightNavigationBar` 为 true。**这是"某些页面还是黑的"的根因**：页面自身不画背景时会透出窗口底色，光改 Compose 主题没用。
- 每个页面外层都要有 `Surface(color = background)` 兜底，非游戏页内容包 `Modifier.statusBarsPadding()`。
- 底部导航 `BottomWoodBar` 是深棕 `#4B3621` + `navigationBarsPadding()`，五格 `weight(1f)` + `fillMaxHeight()` + `clickable`。

---

## 6. 运行时与打包链路

1. JRE 以 `tar.xz` 形式放在 `assets/runtime/java/jreXX`，用 `commons-compress` + `xz` 解压（Android 无原生 xz）。首次启动解压到应用私有目录，之后复用。
2. 目录结构从 `release` 文件读 `OS_ARCH`，据此定位 `lib/<arch>/server/libjvm.so`，决定用 server 还是 client JVM。
3. 启动参数由 `ArgsBuilder` 拼装，`GameLauncher` 起进程。classpath、natives 路径、LWJGL 版本任一处错都会直接崩在 JVM 初始化。
4. 游戏内渲染走 `GameActivity`（`sensorLandscape`），Launcher 是 `portrait`，两者屏幕方向不同，改方向时注意清单里两个 activity 分别配置。

---

## 7. 已修过的真 bug（别退回去）

| # | 症状 | 根因 | 修法 |
|---|---|---|---|
| 1 | 底栏五格点不动 | 每格只画图标，没绑 `clickable` | 每格加 `clickable { onPick(i) }` |
| 2 | 底栏图标挤成一团 | `fillMaxSize()` 与 `weight(1f)` 冲突 | 改 `weight(1f).fillMaxHeight()` |
| 3 | 账号页、好友页全黑 | `themes.xml` 的 `windowBackground` 是近黑 | 改米黄 + Light 状态栏 |
| 4 | 页面透出黑底 | 页面没包 `Surface` | 外层统一 `Surface(color = background)` |
| 5 | 点什么都跳社区 | 两个入口同时指向 `TAB_COMMUNITY` | 各自改为 `overlay = "download"` |
| 6 | 轻量包仍 114 MB | `assets.srcDirs(emptyList())` 清不掉默认目录 | 改 `setSrcDirs(listOf<File>())` |
| 7 | APK 体积显示 114 MB 但内容只有 20 MB | 旧 APK 尾部残留被追加 | 打包前 `rm -f app-debug.apk` |
| 8 | 主页木牌位置漂移 | 固定 dp 偏移贴在图上，换机错位 | 改按 `BoxWithConstraints` 的宽高比例定位 |

---

## 8. 待办（接手第一优先级）

1. **主页四个入口卡片换成网易原版样式**。现状是四个纯色方块（绿/紫/蓝/橙）+ 白字，用户明确说"太 AI 了"，要求搬网易那套：方块内是一张 MC 风格插图，底部一条半透明黑栏压白字，圆角 4–6 dp。需要先给四个入口各配一张方形插图（`drawable-nodpi`）。
2. **返回键改系统原生行为**。现状各页面自绘返回箭头回调 `onBack = { overlay = "" }`，属于"内部回上一级"。用户要求走系统原生返回，不要自己实现层级回退。
3. **`strings_ui.xml` 还有约 177 处中文字面量**散落在 Kotlin 里未抽资源。用户要求零硬编码中文。
4. **约 80 处 `Color(0xFF...)` 硬编码**集中在 `GameHomePage.kt` / `InstanceListPage.kt`，属于网易风固定色板，是否迁进 `Color.kt` 待定。
5. 删掉未使用的 `navigation-compose` 依赖。

### 用户已明确否决（不要做回去）

- 横屏 FCL 三栏壳（左栏 7 图标 + 右侧 25% 侧栏）
- 暗色主题 / 跟随系统深色
- 「单人游戏」和「朋友联机」拆成两个并列入口 —— 玩家认知里这是同一个"游戏"，重复拆分算凑数
- 只有三块木牌的主页（网易按钮远不止这些）
- 空壳入口（点了没反应或只有占位页）。**没有真实后端支撑的入口宁可不放，也不许摆样子**

---

## 9. 交付与版本规则

- 版本号固定 `0.2.0` / `versionCode 200`，改版本必须同时改 `app/build.gradle.kts`。
- 交付前用 `aapt dump badging` 核一遍包名、版本、权限：

```bash
$ANDROID_HOME/build-tools/35.0.0/aapt dump badging app/build/outputs/apk/debug/app-debug.apk | head -5
```

- 当前交付物：
  - `TorchLauncher-portrait.apk` — 竖屏 UI 壳（≈ 20 MB，最新 UI）
  - `TorchLauncher-0.2.0.apk` — 完整包（≈ 114 MB，含运行时）
  - `TorchLauncher-src-0.2.0.7z` — 源码包（不含 `assets/runtime` 与 `jniLibs`）

---

## 10. 上手三步

```bash
# 1. 环境
export JAVA_HOME=/home/user/tools/jdk17
export ANDROID_HOME=/home/user/tools/android-sdk
unset HTTP_PROXY HTTPS_PROXY http_proxy https_proxy

# 2. 先只编译，确认基线是绿的
gradle :app:compileDebugKotlin --console=plain --project-cache-dir ./.pc -PuiShell=1

# 3. 改 UI 后打轻量包自测
rm -f app/build/outputs/apk/debug/app-debug.apk
gradle :app:assembleDebug --console=plain --project-cache-dir ./.pc -PuiShell=1
```

改 UI 只需要轻量包，改运行时/JRE/安装逻辑才需要打完整包（慢，且依赖 `assets/runtime` 与 `jniLibs` 在位）。
