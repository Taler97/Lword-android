# 01 · 原生 Android 技术架构与安全

| 项 | 值 |
|---|---|
| 主题 | Retain the Word 独立原生 Android 客户端 |
| 日期 | 2026-12-24 |
| 范围 | 本仓库；后端、旧 Web 前端只作为只读依赖 |
| 状态 | 草案 / 待评审；当前仅有文档，没有可执行实现 |

## 1. 约束与目标

- **原生 Android SDK 路径**：Kotlin、Jetpack Compose、Android 平台 API；不用 WebView 加载 SPA，也不用跨平台运行时。
- **保持服务端权威**：不重算 FSRS，不本地推进队列，不在离线时伪造学习结果。
- **首版小而可靠**：单 app 模块、单 Activity；把统一学习 v3 的幂等、重试和生命周期处理做对，比铺很多功能重要。
- **不改别人**：后端、数据库、网关、旧前端都不在本仓库修改范围内。
- **最小敏感数据面**：只保存 token、用户资料与端点地址；不保存密码、不记录请求体、不做埋点。

## 2. 技术基线（提案）

| 项 | 选择 | 理由 |
|---|---|---|
| 语言 | Kotlin 2.2.20 | Android 原生现代语言；协程与类型安全 |
| UI | Jetpack Compose + Material 3（Compose BOM 2025.06.00） | 声明式、可预览、可测试；原生渲染 |
| 宿主 | 单 ComponentActivity | 状态与返回栈集中在导航层，避免多个 Activity 各自保留旧状态 |
| 导航 | navigation-compose 2.9.0 | 路由参数、返回栈、底部 tab 状态保存 |
| 网络 | OkHttp 4.12 + kotlinx.serialization JSON 1.9.0 | 请求层可控；严格处理非统一信封、超时和鉴权重放 |
| 异步 | Kotlin Coroutines + StateFlow | 取消、并发、屏幕状态稳定 |
| 构建 | Gradle 8.13 + AGP 8.13.0 + JVM 17 | 与 SDK 36 兼容；wrapper 固定版本 |
| SDK | compileSdk/targetSdk 36，minSdk 26 | 使用现行 Android SDK；Android 8.0+ 覆盖较广 |
| 存储 | Android Keystore + SharedPreferences（只存加密后的会话） | 数据量很小，没有离线库需求 |
| 依赖注入 | 应用内手写 AppContainer | 单模块小应用；避免引入 Hilt/Koin 的额外构建复杂度 |
| 发音 | 平台 TextToSpeech（en-US） | 无服务端音频字段；可离线依赖系统语音 |
| 图标 | Material Symbols 图标或等价矢量资源 | 原生矢量、无光栅素材依赖；图标名称以最终资源表为准 |

基础版本是**建议默认**，需 owner 确认后固定；见 [06 · 待确认问题](06-open-questions.md)。以后若升 AGP/SDK，应单独评审，不夹在功能 PR 里。

### 2.1 被否决的路线

| 方案 | 不选的原因 |
|---|---|
| WebView 包壳 / 把现有 SPA 打包 | 不是用户指定的原生 SDK 路径；生命周期、计时、TTS 和无障碍都要额外桥接 |
| Flutter / React Native 等跨平台 | 依赖另一套运行时和工具链，偏离 Android SDK 路径 |
| Room 本地数据库 + 离线队列 | 首版不承诺离线；会引入与服务端计划/幂等的双写冲突 |
| WorkManager 自动提交 answer | 学习操作必须由当前卡上的主动点选触发；后台重放容易让用户误解 |
| Hilt / Koin / Retrofit | 不是不可用；只是单模块规模下手工组合已足够，减少构建与版本面 |

## 3. 分层与职责

```text
Compose 页面（只渲染状态、发意图）
        │ 用户事件
        ▼
ScreenState / ViewModel（viewModelScope，一次操作一个意图）
        │ 调用仓库能力；不拼 HTTP 信封
        ▼
Repository（Auth / Study / Word / Book / Notebook / Stats / Read）
        │
        ▼
ApiClient（统一信封、Authorization、X-User-TZ、401 单飞刷新）
        │ 唯一出网口
        ▼
OkHttp → 网关 → auth / user / word / srs / stats / read 服务

SessionStore / EndpointStore  ◀── 提供当前会话与基址给 ApiClient
```

- **UI 层**：只根据屏幕状态渲染；不读 SharedPreferences，不直接发请求，不自行改 `answered_count` 或 `phase`。
- **屏幕状态层**：每个目的地拥有独立的加载/内容/错误状态；同一页面的多个网络结果用独立字段表示，避免一份失败把整页清空。脱离界面后取消未完成工作（提交中的请求是否被接受由服务端状态决定）。
- **仓库层**：把接口调用组织成任务（开始学习、提交答案、翻页等）；负责 DTO → 界面所需数据的映射。它不决定评分或计划。
- **ApiClient**：只做传输和认证；统一解析信封、错误码、超时、刷新重放。
- **AppContainer**：应用级单例的手工装配点；在 Application 创建时构造，不把 Activity/Context 放进长期对象。

建议的代码归属（实现时再定具体文件名）：

```text
app/                      只有一个 Android 应用模块
  src/main/java/app/retain/word/
    MainActivity.kt       单 Activity，挂载根 Composable
    RetainApplication.kt  创建 AppContainer
    data/                 API 客户端、DTO、仓库、会话、端点
    ui/theme/             Material 3 色板、字体、尺寸
    ui/common/            共享的加载/错误/空态/顶栏组件
    ui/today|study|word|notebook|books|progress|settings|quickknown|reading/
    util/                 日期与时区、计时、金额以外的纯工具（不依赖界面）
  src/test/               JVM 单元测试
  src/androidTest/        模拟器上的 Compose/集成测试
docs/                     本设计文档
```

### 3.1 状态与生命周期

- 用屏幕状态持有 `Loading / Content / Empty / Error`，可保存的导航页用稳定 key；旋转不重置计时锚点。
- 关键状态来自最后一次服务端 `StudyView`。**成功的 answer/next 返回值直接成为当前视图**；不做「先 answered_count+1 再等响应」的乐观推进。
- 启动、从后台回来、下拉刷新、返回今天页时重新读取服务端数据；不会用本地缓存覆盖新数据。
- 导航：底部五个主 tab `today`（起始）、`read`、`notebook`、`books`、`progress`；`settings` 从今天页进入；`study`、`quick-known`、`word/{word_id}`、`article/{article_uid}` 为二级页。主 tab 用保存/恢复状态的切换；二级页有返回并向 Tab 回退。返回不能把旧 StudyView 当成现状。
- 从学习页返回再进入：重新 `GET /srs/today`。如果此前提交已送达，会自然看到 detail；如果没送达，仍是 answer。提交期间离开并不会取消服务端已收到的处理。
- 不提供深链；首版没有 widget、通知或后台任务入口。

## 4. 网络层

### 4.1 基址与传输安全

- **不写死生产地址**：登录页提供「服务地址」输入，启动时用最近一次成功配置的基址；留空不能登录。
- 模拟器调试默认 `http://10.0.2.2:8080`（只作 debug 提示，不当作生产地址）。默认值随构建类型不同；本稿不假设正式域名。
- 地址必须是绝对 `http(s)://host[:port][path]`；规范化尾部斜线后拼接路径，不把路径参数当字符串拼 query。
- **release 只允许 HTTPS**；系统网络安全配置禁止明文。debug 构建才显式允许 HTTP 调试流量。由 HTTP 改为 HTTPS 时必须重新确认地址，不能降级重试。
- 证书校验使用平台默认，不信任用户 CA（除非未来有明确企业测试需求），不做 `TrustManager` 绕过。

### 4.2 请求约定

- 用户业务请求统一带 `Authorization: Bearer <access_token>` 和 `X-User-TZ: <设备 IANA 时区>`；**真正身份只来自 token**，绝不发送 `X-User-Id`、service token 或内部签名。
- 登录、注册、刷新、忘记类匿名接口不带用户 Authorization；刷新只发 `{refresh_token}`。
- JSON 响应先判 **HTTP 2xx 且信封 `code == 0`** 才算成功。HTTP 与业务码必须同时成立，不能因为 HTTP 200 就认为成功。
- 失败统一成为可识别的 API 错误：HTTP 状态、业务 code、服务端 message、可选 data。`409/40901` 等带数据的错误必须保留 `data`（虽然首版不调用画布接口）。
- 网关返回 HTML/空体/截断 JSON 时当作传输/格式错误，不崩溃、不把原始内容当用户文案。
- 响应 DTO 忽略未知新增字段，但必填字段缺失应在该屏显示「数据格式异常，请重试」，不能当正常空数据。发出去的 DTO **严格**按契约，不多发字段；首版不在实现里塞未确认的预留字段。
- 不自动重试写请求。读请求也采用用户驱动的重试；只有本稿明确列出的 answer 同操作重放和 next 重试规则可以提交。

### 4.3 401 与单飞刷新

1. 任一需要认证的请求收到 401 时，先检查当前 access 是否已被另一个并发刷新替换：若已替换，直接用新的 access 重试原请求一次。
2. 否则进入一个进程内单飞的 refresh（互斥/单共享结果）：并发请求等待同一次结果，不能各自用旧 refresh 轮换，否则会触发 refresh token family 失效。
3. 刷新成功：**先持久化新的 access/refresh 对**，再让所有等待请求用新 access 各重试原请求 **一次**。原请求重试仍 401 就按会话失效处理，不循环刷新。
4. `/auth/refresh` 返回 401/20003 等明确无效（或 token 对不可再用）→ 清空本地会话，回登录并提示「登录已过期，请重新登录。」。
5. refresh 的网络错误/超时：**不登出**，不清 token；给用户网络错误和重试入口。不要把网络失败当成刷新 token 失效。
6. refresh 请求自身绝不递归触发刷新。logout 不因 401 再去刷 refresh。
7. `/auth/login` 返回 401/20001 是密码错误，不是「会话过期」，不能触发刷新/过期提示。

access 是短期 JWT（900 秒），refresh 30 天且轮换。旧 refresh 只可使用一次。客户端不解析 JWT 自己判断过期；以服务端 401 和 `expires_in` 的合理提示为准，不拿客户端时钟认定 token 失效时刻。

### 4.4 错误呈现原则

| 类别 | 例子 | 客户端行为 |
|---|---|---|
| 校验/参数 | 400/10001 | 不重试同一错载荷；提示数据异常；必要时回到安全状态重新加载 |
| 认证 | 401/20001、20002、20003、20004 | 走 4.3；会话确认失效才回登录 |
| 限流 | 429/20005 | 显示服务端可读提示，不循环自动重试；保留当前未提交的输入/待重试操作 |
| 无权限/找不到 | 403/30001、404/40401 | 显示不可用；词条 404 在学习流程中按「词条缺失但可继续」处理 |
| 流程冲突 | 409/10002 | **重读今日视图**，不动本地计数；不是网络错误 |
| 结算失败 | 503/90002 | 留在答题卡，保留同一 operation 的 pending payload；见 02 |
| 服务/网络不可用 | 5xx、超时、断网 | 保留用户当前输入和可重试操作；显示原文可读信息或统一重试，不伪装成功 |

不直接显示后端堆栈、HTML 错误页或提交载荷。服务端中文 message 可显示；没有可读信息时使用本地稳定文案。

## 5. 时间与时区

- 每次业务请求都从设备当前时区取 IANA id（例如 `Asia/Shanghai`）放入 `X-User-TZ`。不提供「时区设置」字段，不用固定 UTC 偏移代替。
- `local_date`、`date`、`from`、`to` 是当地日期键，原样显示，不做二次时区换算；不要把 UTC 日期拿来对比。
- `next_review_at`、`added_at`、`computed_at` 等 RFC3339 是 UTC 时间，展示时转设备本地；时间缺失/null 显示「—」或「尚未安排」。
- **不使用 `settings.updated_at`**：当前有 B-17 时区缺陷，不展示、不排序、不比较，也不在 PUT 中回传。
- 答题计时只用单调时钟（如 `SystemClock.elapsedRealtime`），不用墙上时钟；用户改系统时间不会影响已开始的计时。
- 系统时区改变或跨日回到 App：重新请求 today。服务端会按新时区给出新的 local_date；本地的旧视图不能继续当今天。

## 6. 会话与本地存储

| 数据 | 保存方式 | 生命周期 |
|---|---|---|
| access token、refresh token、user 概要 | 记住登录时：Keystore 加密后写入私有 SharedPreferences；否则内存 StateFlow | 退出登录/会话失效清空 |
| 服务地址 | 私有 SharedPreferences 明文（不是秘密） | 退出登录保留，方便再次登录 |
| 计时锚点、未提交答案、屏幕加载状态 | 内存中的屏幕状态 | 离开页面/进程死亡丢弃；从服务端重新取事实 |
| 密码、验证码、完整请求体、token 日志 | 不保存 | — |

### 6.1 记住登录

- 登录页的「保持登录」默认勾选。勾选：登录/刷新成功后的 token 对与用户信息加密持久化；不勾选：只在内存保留，同时清掉旧的持久化会话。
- 持久化用 Android Keystore 中不可导出的 AES-GCM 密钥加密，每次加密用新随机 IV；只写私有存储。密钥/密文缺失、损坏或解密失败 → 清掉并回登录，不崩溃。
- 应用关闭或进程被杀再开：有可读持久会话就直接进入主界面；请求时若 access 过期走单飞 refresh，不把「启动时网络不可用」当会话失效。
- 「退出登录」先尽力发 `POST /auth/logout`（refresh_token），随后**无论网络是否成功**清掉本机会话并回登录；向用户说明本机已退出。需要服务端全量失效时用「退出全部设备」（`POST /auth/logout-all`）。
- 退出登录不得保留旧 token 的明文/密文副本；不得让旧页面继续显示私密数据。
- 安全期望以设备未被攻破为前提。不会声称能抵抗已经 root / 被调试的设备；禁止把 token 放入 URL、剪贴板、日志、崩溃报告或备份。
- 首版关闭敏感存储的 Android 云备份/设备迁移，避免 token 被带走。

## 7. 视觉与无障碍基线

- 采用「页边 / Margin」的纸感方向，Material 3 只是组件底座。色板（只作参考，以现有 tokens 为准）：纸底 `#f2f1ec`、卡片 `#fbfaf6`、墨色 `#1b1f1c`、主强调 `#235679`、线框 `#dcd9d0`。避免紫色渐变、发光和装饰性阴影。
- 词头用衬线展示字体；正文/操作使用系统中文字体；音标/数字可用等宽。若打包 Newsreader 等外部字体，仅使用有明确许可的字体并记录来源。
- 首版固定纸色浅色主题；系统深色模式作为 P1。不得通过颜色单独传达「剩余时间」「成功/失败」。
- 触控目标至少 48dp；文字随系统字号缩放不截断关键按钮；图标按钮提供 content description；TalkBack 顺序与视觉阅读顺序一致。
- 错误、空态、加载态使用统一组件；空态告诉用户「这里为什么空」并给出可执行按钮。
- 触感/动画保持克制；不为了动效牺牲可读性或让计时显得在提交之后还在走。

## 8. 影响面与回退

- **后端/数据库/契约**：无修改。所有调用都按现有 v3 契约；不新增 service token、不直连内部服务。
- **现有 Web 前端**：不修改、不移除。原生 App 使用独立构建与独立发布入口。
- **新仓库**：当前只有文档。实现前的回退是丢弃文档提交即可；发布后的回退是停用新包/回滚到上一版本，无服务端迁移与数据清理。
- **文档同步**：若后端契约变动，先更新 04 的映射并检查 02、03 的受影响处，再进入代码。

## 9. 待评审的架构选择

以下为需要 owner 确认的提案，确认前不变成不可逆实现：包名 `app.retain.word`、minSdk 26、Compile 36、Compose 优先、手写依赖注入和不引入 Room/离线。若确认了正式的 API 地址与 TLS 状态，再决定 release 的服务地址配置方式。汇总见 [06 · 待确认问题](06-open-questions.md)。
