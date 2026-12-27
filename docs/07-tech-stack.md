# 07 · 技术栈与首批界面骨架

| 项 | 值 |
|---|---|
| 日期 | 2026-12-27 |
| 状态 | 首轮骨架已按本稿落地（2026-12-27） |
| 适用仓库 | `retain-the-word-android` |
| 界面基线 | `lword-mobile-final-layouts-v1-2026-12-27`：A1 今天、A2 词条详情、A3 阅读发现、A4 长按拆句 |
| 本轮目标 | 原生 Android 的页面骨架与本地演示数据；不做后端接口联调 |

> 2026-12-27 实施后用户调整（优先于下文原稿）：应用名 Lword；A1 不显示「窗外」区块；A2 不显示「释义 / 3 个义项」栏头，三个义项仍保留。

> 后续四屏调整见 [08 · 离线核对与界面调整](08-android-review.md)。下文保留初版基线。A1 的计划数、A2 的空分组、A3 的缺失值和四屏配色以 08 的修订为准。

## 1. 结论

- 首轮走 **原生 Android**：Kotlin + Jetpack Compose + Material 3，单 Activity，直接使用 Android SDK。
- **现在不启用 KMP**：不应用 Kotlin Multiplatform 插件，不建 iOS target，不做共享 UI。
- 可共享的业务代码先放进无 Android 依赖的纯 Kotlin `:core` 模块；从第一天按可迁 KMP 的边界写。
- 只用本地演示数据做 A1–A4 的 Compose 界面骨架；**先不做后端接口联调**。

## 2. 技术栈

### 2.1 本轮启用

| 层 | 选择 | 落地口径 |
|---|---|---|
| 语言与异步 | Kotlin、kotlinx.coroutines | 协程作用域由生命周期层持有；业务状态用 `StateFlow` 暴露。 |
| UI | Jetpack Compose + Material 3 | Material 3 只作组件底座；颜色、圆角、字体、间距按定档布局覆写。 |
| 宿主 | 单 `ComponentActivity` | Activity 只挂 Compose 根；不做多 Activity 栈。 |
| 导航 | Navigation Compose | 四项底栏主壳与二级页；route 用类型安全参数。 |
| 状态 | ViewModel + 不可变 UiState + StateFlow | 单向数据流；屏幕发 Action，状态由 `:core` 的纯 Kotlin reducer / use case 生成。 |
| 共享层 | `:core`（Kotlin/JVM，纯 Kotlin） | 模型、UiState、Action、use case、仓库接口、平台能力接口；不依赖 Android。 |
| 依赖组装 | 手写 `AppContainer` + 构造器注入 | 不用 Hilt/Koin；Activity/Context 不进长期对象。 |
| 平台能力 | Android TextToSpeech | 经 `:core` 的发音接口调用；首轮只做词条的发音按钮。 |
| 构建 | Gradle Kotlin DSL + version catalog | JDK 17；minSdk 26，compileSdk/targetSdk 36；固定 wrapper 与依赖版本。 |
| 测试 | JUnit + Compose UI test + `@Preview` | `:core` 纯 JVM 单测；主界面用 Compose 测试与预览覆盖。 |
| 本地样例 | 版本库内的 fixture + 样例仓库实现 | 只读样例，不联网；不把示例当后端真值。 |

版本基线直接固定在本稿：Kotlin 2.2.20、Compose BOM 2025.06.00、navigation-compose 2.9.0、AGP 8.13.0、Gradle 8.13、JVM 17。首次建工程时把这些写进 `gradle/libs.versions.toml` 并锁定 Gradle wrapper；后续升级单独改，不夹在页面 PR 里。

### 2.2 本轮不启用

- **KMP / iOS**：不应用 `org.jetbrains.kotlin.multiplatform`，不建 `commonMain` / `iosMain` 空目录，不做 Compose Multiplatform 共享 UI。
- **后端**：不加 HTTP 客户端，不配服务地址，不写登录/注册/会话，不接账号、学习计划、进度、词书、收藏或统计接口，不保存 token。
- **本地持久化**：不引 Room、SQLDelight、DataStore、WorkManager、离线队列；本轮状态只在内存和样例数据里。
- **其他**：不用 WebView 加载 HTML 稿；不把现有 SPA 打进 App；不做埋点、推送、深链。

## 3. 模块边界：现在原生，后续可迁 KMP

首轮只有两个 Gradle 模块，不按页面拆模块：

```text
:app    Android 应用：MainActivity、AppContainer、Compose UI、
        ViewModel、导航、theme、Android 适配器、本地 fixture
  │
  ▼ 只依赖
:core   纯 Kotlin/JVM：UI model、UiState、Action、reducer / use case、
        仓库接口、平台能力接口
```

建议目录：

```text
app/src/main/kotlin/.../   MainActivity、AppContainer、ui/{theme,components,today,word,read,reader}、platform/、fixtures/
core/src/main/kotlin/.../  model/、state/、action/、usecase/、port/
```

- `:app` 可依赖 `:core`；`:core` 不得反向依赖 `:app`，也不能依赖任何 Android API。
- 本稿只定边界与职责，具体文件名在实现 PR 中按小步落地。

### 3.1 KMP-ready 约束

1. `:core` 不出现 `android.*` / `androidx.*`、`Context`、`R`、`Log`、`Binder`；只用 Kotlin 公共 API 和白名单库。
2. 优先 KMP 都有实现的基础库：`kotlinx.coroutines`、`kotlinx.serialization`、`kotlinx.datetime`。网络开始后共享层用 `Ktor Client`；`OkHttp`、`Retrofit`、`Room` 不进 `:core`。
3. 屏幕状态、Action、reducer、用例、时间/计时/发音/会话等接口都放 `:core`；Android `ViewModel` 只负责生命周期与把状态交给 Compose。
4. 平台能力用 `:core` 接口 + `:app` 的 Android 实现（如 `TtsSpeaker`）；由 `AppContainer` 装配。`expect/actual` 现在不写，未来接 iOS 时再加。
5. UI 只写 Compose，不写 Android 自定义 View；Composable 尽量无状态，把状态和事件从外面传入，画面用真实数据模型和预览 fixture 驱动。
6. `:core` 的时间用注入的 `TimeSource` / `Clock`；经过时长用单调时钟，不用墙上时钟差值。日期显示用 `kotlinx.datetime`，不用 `java.time`。
7. 保持纯 JVM 单测：`:core` 不依赖 Robolectric、不启动模拟器也能跑。

这些是预留边界，不等于已经迁移。以后需要共享逻辑时，把 `:core` 改为 KMP 模块并加 `commonMain` 和平台源集；是否把 Compose 页面也迁到 Compose Multiplatform 另开任务。现在不建 iOS 工程。

## 4. 首批界面骨架（A1–A4）

定档源文件在 `E:/Retain the word/docs/mobile-redesign-assets/layouts/`：A1 `mobile-home-v1.html`、A2 `mobile-word-v1.html`、A3 `mobile-read-v1.html`、A4 `mobile-reader-grammar-v1.html`。只按这四张定档稿搭骨架；它们各自只覆盖该稿的那一个状态。

| ID | Compose 页面 | 首轮必须保留的骨架 | 首轮 state / fixture |
|---|---|---|---|
| A1 | `TodayScreen` | 页头（RETAIN / 今天 / 日期）→ 静态「窗外」占位 → 今日计划（待开始、20 个词、0/20、开始今日学习）→ 秒杀名单入口 → 连续学习 → 正在读的词书 → 四项底栏，今天为当前项 | `TodayNotStartedUiState` |
| A2 | `WordDetailScreen` | 返回 + 「词条详情」 → 同一张词条卡里的词头、UK/US 音标、发音、词频、标签、3 个中英义项 → 例句（默认）/ 词形 / 词根 / 近反义词四个页签，一次只显示一组 → 底部「下一个」 | `WordDetailUiState(selectedTab = Examples)` |
| A3 | `ReadDiscoveryScreen` | 页头（阅读、篇数）→ 阅读推荐卡 →「挑一篇读」的推荐/最新与难度筛选 → 10 行文章列表 → 分页 → 四项底栏，阅读为当前项 | `ReadDiscoveryUiState(sort = Recommended, difficulty = All, page = 1)` |
| A4 | `ReaderScreen` + `GrammarSheet` | 阅读页静态上下文 → 遮罩 → 约 84% 高的底部拆句 sheet：原句 9 个成分五色常显（粗体主干、下划线谓语、括号从句）→ 5 项图例 → 2 个挂点、3 条分支的主干图，中文 gloss，末尾全句中译；无 radio、无页签 | `GrammarSheetUiState(pieces, legend, anchors, branches, translation)` |

### 4.1 四张稿共同的约定

- 底栏固定四项：**今天 / 阅读 / 生词本 / 我的**。A1 只把「今天」标为当前，A3 只把「阅读」标为当前。
- 「生词本」「我的」尚无定档页面；本轮点进去只显示中性的占位页（页面名 +「待定稿」），不从待评审稿补内容。
- A2 的「下一个」是学习流上下文动作，由入口传入的底部动作决定；独立复用词条详情时不默认带它。词条详情不显示学习进度条。
- A4 的 Reader 背景只是该稿的静态上下文；不按待评审的 `mobile-reader-v1` 补全文或交互。本轮用演示入口打开 sheet；真实长按的触发阈值、滚动/取消、焦点与返回等状态在实现前单独验收。
- 只实现稿里画出的状态：A1 尚未开始、A2 成功态、A3 发现初始态、A4 拆句成功 sheet。加载、空、失败、分页后页、筛选结果等尚未定稿的稿外状态不冒充已定，不写成验收基线。
- 示例数字、词条、文章、例句和译文都是 fixture。不要把 `20`、`12`、`55` 等样例写成业务默认值，也不要当作真实用户或服务端数据。
- 在 390×844 基线之外，窄屏/矮屏按稿的自然滚动处理，不裁掉关键按钮，不写死 390 px。

### 4.2 视觉 token 来源

颜色与字体以四张定档 HTML 为准，集中放 `ui/theme` 的语义 token，不在页面里散写十六进制。共同变量是 `#FFFFFF` 纸底、`#F5F5F1` wash、`#E8E8E3` canvas、`#191917` ink、`#62625A` muted、`#8D8D83` faint、`#C8C8BC` line、`#74746A` line-strong；圆角 20px。A4 的语法五色及底色用该稿自己的变量。首轮固定浅色，只认四张定档稿的 token，不另立一套旧色板。

## 5. 数据与状态：本轮不接后端

```text
Compose Screen → ViewModel → :core reducer / use case → Repository 接口
                                                        ↑
                                            :app 的样例仓库实现 + fixture
```

- 启动直接进 A1「今天」的样例状态，不设登录门。
- `:core` 定义状态和仓库接口；`:app` 暂时提供读取 fixture 的 `SampleRepository`（名称可调整）。以后用远程实现替换接口，界面不直接发请求。
- 本轮不建 API DTO，不模拟错误码，不造接口信封；界面模型只表达屏幕需要的数据。
- 状态只在内存：旋转经 ViewModel 保留，进程被杀重开后回到样例。没有真实账号、计划、进度或收藏被保存。
- 系统 TextToSpeech 是 Android 本地能力：`TextToSpeechSpeaker` 实现 `:core` 的发音接口，不接后端朗读音频。语音不可用或引擎失败时的 UI 还没定稿：不要报告发音成功，留作失败态评审。
- 样例 fixture 放 `:app` 的专用目录，明确标记为演示数据。

## 6. 实施顺序与首轮验收

实施顺序：

1. 建 `:app` + `:core`、version catalog、wrapper 与最小 Compose 入口，先保证可构建、可启动。
2. 落 `ui/theme`、共享顶部栏、卡片、筛选 chip、四项底栏和按钮等通用组件。
3. 依次实现 A1 `TodayScreen`、A3 `ReadDiscoveryScreen`、A2 `WordDetailScreen`、A4 `ReaderScreen` + `GrammarSheet`，全部由 fixture 驱动。
4. 给 `:core` 的状态逻辑写 JVM 单测；给四个画面补 `@Preview` 和关键 Compose UI 测试。

首轮验收：

- `:app` 可构建、可启动；四个页面可从应用内演示入口到达，使用本地 fixture，不崩溃。
- A1–A4 的层级、顺序、底栏选中项和 A2/A4 的上下文动作符合 §4；没有把 HTML/CSS 或 WebView 当运行时。
- 页面无网络依赖：没有 HTTP 客户端、正式/测试 API 地址、token、cookie 或后端接口调用；也不新增 token 存储。
- KMP 仍未启用：没有 Multiplatform 插件或 iOS target；`:core` 无 Android import，JVM 单测通过。
- Compose 预览与基础 UI 测试覆盖四个画面；390×844 可完整看到关键动作，窄屏/矮屏可滚动到主按钮。

## 7. 后续阶段的两个入口

### 7.1 后端联调（待另行确认后开始）

网络层用 **Ktor Client + kotlinx.serialization**，先由 Android 引擎实现，放在数据层，不进 UI。把 `SampleRepository` 换成远程仓库实现，`:core` 的状态和界面不变。接入时遵守 [01 · 后续联调架构与安全基线](01-architecture.md) 的认证、`X-User-TZ`、401 单飞刷新、超时与安全规则，以及 [02 · 统一学习流程](02-study-flow.md) 的请求边界；字段与格式以后端 [API 契约](https://github.com/Taler97/retain-the-word/blob/main/docs/02-api-contract.md) 为最终权威。本轮不预建 `ApiService`、空网络模块或 HTTP 依赖。

### 7.2 KMP / iOS（待另行确认后开始）

先把 `:core` 改成 KMP 模块：代码进 `commonMain`，平台能力补 `iosMain` 适配器；再接 iOS 宿主的 Xcode 工程。需要共享 UI 时，再分批把 Compose 页面与 theme 迁到 Compose Multiplatform。业务状态、模型和接口按 §3 的边界放着，不需要重写。UI 的跨端迁移仍是单独评估与改动，不会自动完成。

## 8. 文档口径

- 本轮唯一依据是本稿：技术栈、模块划分、导航主壳、A1–A4 界面骨架和首轮验收都以这里为准。视觉基线是 2026-12-27 的 A1–A4 定档稿；未随包发出的待评审稿不是依据。
- [00 · 产品边界与语义](00-product-scope.md) 只保留产品语义；[02 · 统一学习流程](02-study-flow.md) 与 [01 · 后续联调架构与安全基线](01-architecture.md) 只约束后续联调，本轮不启用。
- 旧页面规格、接口映射、验收计划与待确认问题文档（03–06）已移除，避免和本稿形成两套范围或选型。字段、错误和接口细节以后端 API 契约与上列后续基线为准。
- 若本文与旧文档、旧草稿冲突，先按本稿执行；不能用旧文字给本轮加页面、加网络或加依赖。
