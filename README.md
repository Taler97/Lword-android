# Lword · 原生 Android 客户端（首批界面骨架）

> 当前状态：已按 [07 · 技术栈与首批界面骨架](docs/07-tech-stack.md) 落地首轮 Compose 骨架（2026-12-27），可构建、可启动。
> 启动直接进入 A1「今天」的本地演示样例状态；本轮不登录、不联网、不保存学习进度。
> 2026-12-27 后续调整：应用名改为 Lword；首页移除「窗外」区块；词条详情移除「释义 / 3 个义项」栏头，三个义项仍完整展示。

> [08 · 四屏离线核对与界面调整](docs/08-android-review.md) 记录了后端支持范围、与 Web 的差异和本次界面调整。未开始的数字表示每轮上限。界面使用暖纸色与松绿，不依赖文章插画。

## 四屏预览（390 × 844 dp）

| 今天 | 词条详情 | 阅读发现 | 句子拆解 |
| --- | --- | --- | --- |
| ![今天](docs/screenshots/paper-reading/a1.png) | ![词条详情](docs/screenshots/paper-reading/a2.png) | ![阅读发现](docs/screenshots/paper-reading/a3.png) | ![句子拆解](docs/screenshots/paper-reading/a4.png) |

以上为 Compose 本地样例渲染，不包含设备系统栏。文章只依赖文字与元数据。

## 调整前的界面截屏（390×844dp）

- [首页 · 今天](docs/screenshots/lword-home-390x844.png)
- [词条详情 · consider](docs/screenshots/lword-word-detail-390x844.png)

由 Android 16（API 36）模拟器实际启动后截取，物理像素 1170×2532（480 dpi，即 390×844dp）。

## 已落地

- 原生 Android：Kotlin 2.2.20 + Jetpack Compose（BOM 2025.06.00）+ Material 3，单 Activity，只有 `:app` 与 `:core` 两个 Gradle 模块；没有 KMP 插件或 iOS target。
- 四张定态稿：A1 今天、A2 词条详情、A3 阅读发现、A4 Reader + 句子拆解 sheet；结构沿用[定档布局](docs/design/lword-mobile-final-layouts-v1/README.md)，应用名与 A1/A2 的两处删减见上方后续调整。
- `:app` 负责 UI、主题、共享组件、ViewModel、导航、手写 AppContainer、Android TextToSpeech 适配器与本地 fixture；`:core` 是无 Android 依赖的 Kotlin/JVM，放模型、UiState、Action/reducer 与 port。
- 状态由 `StateFlow` 驱动，只保留在 ViewModel 内存中；本地样例只是演示数据，不是业务默认值。
- 仍然不接后端：无 HTTP 客户端、无网络权限、无服务地址、无登录/会话/token、无本地持久化，也不用 WebView。07 §7 的后端联调与 KMP/iOS 留待另行确认。

## 运行与验证

前置：JDK 17 或以上、Android SDK（compileSdk/targetSdk 36，minSdk 26）以及 API 26+ 的设备或模拟器。让 `ANDROID_HOME`（或 `ANDROID_SDK_ROOT`）指向 SDK，或在本机未提交的 `local.properties` 里设置 `sdk.dir`。

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :core:test :app:connectedDebugAndroidTest
.\gradlew.bat :app:lintDebug
```

macOS / Linux 把 `gradlew.bat` 换成 `./gradlew`。Debug APK 位于 `app/build/outputs/apk/debug/app-debug.apk`；安装与启动：

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.retain.word/.MainActivity
```

- `:core:test`：纯 JVM 单测覆盖 UiState 与 `WordDetailReducer`。
- `:app:connectedDebugAndroidTest`：Compose UI 测试覆盖 A1–A4、四个入口、320×568 窄/矮屏滚动到主按钮、A2 独立复用无「下一个」、占位页与演示入口导航。
- `@Preview` 位于 `app/src/main/java/com/retain/word/ui/previews/ScreenPreviews.kt`（390×844，含 A2 独立复用稿）。
- 初版（`155001e`）在 Android 16（API 36）模拟器、390×844dp 下实测：`:core:test` 8/8，connected Compose UI 测试 12/12，`:app:lintDebug` 0 errors（9 条 warning 为锁定版本的升级提示及系统资源建议）。

## 怎么看四张定态稿

- 启动即 A1 今天；A1 的「开始今日学习」进入带「下一个」的 A2 学习流上下文。底栏「阅读」进入 A3，「生词本」「我的」只显示中性占位页（页面名 + 待定稿）。
- 「我的」→「演示入口」→ A1–A4 四个已评审状态；其中 A2 独立复用不带底部「下一个」，A4 由演示入口打开句子拆解 sheet。
- 只实现 07 §4 写出的状态：A2 的四个页签会切换现有词条内容；A1 的秒杀名单/管理词书、A3 的排序、筛选、分页与文章行只呈现定稿外观，不跳转到未定稿结果。加载、空、失败、后页等稿外状态不冒充已定。

## 代码入口

- `app/src/main/java/com/retain/word/MainActivity.kt`：单 Activity 入口；`RetainWordApp.kt` / `AppContainer.kt`：Application、样例仓库与 TextToSpeech 的装配。
- `app/src/main/java/com/retain/word/ui/`：`theme`、`components`、`today`、`word`、`read`、`reader`、`placeholder`、`previews`；`RetainApp.kt` 是类型安全导航，`RetainViewModels.kt` 管屏幕状态。
- `app/src/main/java/com/retain/word/fixtures/SampleFixtures.kt`：只读本地演示数据，仅用于本轮骨架。
- `core/src/main/kotlin/com/retain/word/core/`：`model`、`state`、`action`、`usecase`、`port`。
- `app/src/androidTest/java/com/retain/word/ui/`：四屏、导航与窄屏 Compose UI 测试。

## 文档

- [07 · 技术栈与首批界面骨架](docs/07-tech-stack.md)：首批骨架基线（技术栈、模块边界、A1–A4 与验收）。
- [00 · 产品边界与语义](docs/00-product-scope.md)：产品目标、不可违背的学习语义与术语。
- [02 · 统一学习流程 v3](docs/02-study-flow.md) 与 [01 · 后续联调架构与安全基线](docs/01-architecture.md)：服务端联调时再看，本轮不启用。
- 旧 03–06 已移除，不再作为依据；需要追溯旧文字可看 git 历史。07 §7 的后端联调与 KMP/iOS 入口须另行确认。

本仓库与后端仓库、现行 Web 前端仓库保持分离；接口字段与格式的最终权威仍是后端的接口契约，本轮不引用它实现任何网络调用。
