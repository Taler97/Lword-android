# 10 · 主题包契约：固定产品骨架，开放视觉语言

| 项 | 值 |
|---|---|
| 日期 | 2026-12-29 |
| 状态 | 已实施（2026-12-29，第一版主题包）：`wordbed` 词圃已按本稿交付；`spacing` 仍冻结、动效未实现，落地范围见 §4.8 |
| 关系 | 固定骨架沿用 [07 · 技术栈与定档界面骨架（A1–A10）](07-tech-stack.md)；实现口径、切换与持久化见 [09 · 固定骨架，可换主题](09-theme-system.md) |
| 现行实现 | `RetainThemeSpec` 已含 `key` / `label` / `isDark` / `colors` / `grammar` 及 `type` / `shape` / `spacing` / `surface` / `art` / `skin` 六组；`RetainColors` 新增 `surfaceCard`，共 21 个颜色角色 |

 > 2026-12-29 起，第一版主题包已落地：`RetainAppearance.kt` 提供非颜色 token，`BotanicalArt.kt` 绘制词圃的植物图鉴，`RetainThemes.kt` 登记 `Paper` / `Night` / `Wordbed` 三套 spec。`wordbed` 同时改变字族、圆角轮廓、三处植物插图与主按钮皮肤。
> 09 早先「字族/字号/间距/圆角不属于主题契约」「不做字体、背景、插图主题」是主题阶段之前的描述，现由本稿取代。09 的颜色角色、A10 切换、主题 key 持久化、不做系统自动深浅色等约束继续有效。
> 本稿的「可以定义」是完整能力边界；**第一版已经实现了什么以 §4.8 为准**，不能把尚未开放的插槽或 `spacing` 当成可用能力。

## 1. 一句话原则

**屏幕决定“必须出现什么、怎么工作”；主题包决定“长成什么样”。**

主题包（Theme Pack）是一套可切换的完整视觉语言，不只是调色板。它提供样式 token、样式插槽和组件皮肤；
页面只消费语义角色，不复制屏幕，也不按主题写分支。

## 2. 固定的是产品骨架

下列内容不由主题决定，任何主题都不能删改或挪走：

- A1–A10 的信息区块是否存在、先后顺序、信息层级，以及各块之间的语义关系。
- 入口、主要操作、退出路径和它们的相对位置；不能把关键动作挪到看不到、滚不到或下一屏。
- 页面状态的定义与覆盖：现有默认态、选中态、展开/收起、作答与反馈等，都要由 UiState 决定。
- 导航去向、点击结果、业务状态、数据来源与文案含义。主题不能新增、跳过或更改学习流程。
- 可访问性：控件可发现、可读、可点，触控区不缩小，读屏顺序仍与阅读顺序一致，文字不被截断。
- 底栏选中规则、主题 key 的存储方式，以及“主题只来自用户显式选择、不跟随系统深浅色”的约束。

主题也不能改变业务状态如何保存：它只改呈现，不拥有或缓存学习数据。

## 3. 开放的是整套视觉语言

| 维度 | 主题可以定义 | 方向示例 |
|---|---|---|
| 颜色 | 既有的 21 个语义色（含新增 `surfaceCard`）、6 种语法成分配色，以及新增语义色（须先扩契约） | 纸感、夜墨、高饱和、低饱和、暖冷对照 |
| 文字 | 字族、字重、字号、行高、字距、标题与正文搭配 | 文学衬线标题、手写标注、几何无衬线、编辑部式排版 |
| 形状与线条 | 圆角、切角、描边粗细、分割线、阴影、层次 | 直角纸片、胶囊、手帐边框、粗描边、无边框平铺 |
| 密度 | 页面边距、区块间距、卡片内边距、局部分配 | 紧凑、呼吸感、列表密排、留白式 |
| 表面 | 卡片/按钮的表面处理、渐变、纸纹、噪点、贴纸、蒙层、高亮 | 纸质肌理、磨砂玻璃、印刷网点、硬阴影 |
| 背景 | 每屏的背景图、纹理、布局底纹、留白与装饰图形 | 满版插图、局部角花、淡网格、纯白留白 |
| 插图 | 页头装饰、空态、提示卡、状态插图等**固定插槽**的内容 | 手绘线稿、几何图形、拼贴、纯文字徽章 |
| 组件外观 | 按钮、卡片、chip、输入区、底栏、底部 sheet 的造型与选中/按压表现 | 硬边票券、软圆角卡片、下划线式控件 |
| 动效 | 可选的切换与反馈动效；可为空 | 淡入、翻页感、轻微纸张反馈 |

“背景”是应用页面内的主题背景，不是 Android 系统壁纸，也不是动态取色。
密度可以调局部间距，但区块顺序不变，主要操作仍须在窄/矮屏可达。
主题也不得减少必要的状态反馈；动效不能是唯一的反馈方式，也不能阻塞输入。

## 4. 主题包的组成

`RetainThemeSpec` 继续保留现有的 `key` / `label` / `isDark`、`colors` 和 `grammar`，
并已把以下语义分组设为必填字段（类型见 `RetainAppearance.kt`）。分组是契约要求；不能省略某组能力或把判断塞回屏幕。

### 4.1 文字样式（Type）

- 建立与现有 `RetainTypography` 语义层级对应的字阶，例如标题、正文、说明、强调等。
- 每个字阶提供字族、字重、字号、行高、字距；页面通过字阶角色取样式，不写专属字体对象。
- 字体文件随 APK 本地打包，不使用在线字体；相应授权要可追溯。
- 字号变大或换字族后，不得出现截字、遮挡关键操作或不可读的溢出。

### 4.2 形状、线条与层次（Shape / Outline）

- 按组件语义给角色，例如卡片、sheet、输入区、chip、按钮，而不是按某个页面命名。
- 可以表达圆角/切角、描边宽度与样式、分割线、阴影和层叠关系。
- 外轮廓可以变，点击区域、信息顺序和状态语义不能变。

### 4.3 密度（Spacing）

- 可定义页面水平边距、区块间距、卡片内边距、块内文字与控件间距等。
- 可按现有布局约束调整局部节奏，但不改变区块顺序、信息层级和主要操作位置。
- 320×568 等窄/矮屏仍须满足“可以滚到主要按钮、内容不被裁切”的既有验收。

### 4.4 表面与背景（Surface / Backdrop）

- 页面、卡片、浮层、按压态等可按语义角色提供纯色、渐变、纹理、图案或图片。
- 背景必须位于内容之下，不响应点击，不抢文字对比度，也不代替承载信息的控件。
- 需要时可为主题提供蒙层或局部底板，把文字放在满足对比度的有效背景上。

### 4.5 插图与装饰插槽（Art）

- 插槽按语义用途命名，例如 `pageHeaderArt`、`emptyStateArt`、`tipCardArt`、`sectionOrnament`；
  首批完整名单在迁移时盘点，但必须做到“屏幕提供位置与边界，主题提供图像/绘制”。
- 插槽只决定美术内容；在哪个位置、占多大范围、何时出现由屏幕布局和状态决定。
- 装饰性插图不进入读屏语义、不拦截触摸；有信息含义的插图要提供说明文字。
- 不能用装饰图替换返回、搜索、选择等有操作含义的图标。图标可以换线型和画法，语义不能变。

### 4.6 组件皮肤（Component skin）

- 按钮、卡片、chip、输入区、底栏、底部 sheet 等共享组件可以按主题提供整体外观。
- 皮肤可以改填充、轮廓、文字表现和按压/选中样式；不能接管回调、导航、业务数据或状态所有权。
- 同一组件的语义角色、可访问性语义与行为在各主题下保持同一套；组件皮肤不是页面模板。

### 4.7 动效（Motion，可选）

- 默认可以完全没有自定义动效；需要时由主题提供轻量的进入、切换或反馈效果。
- 不改变操作结果和步数；不阻塞输入；尊重系统的减弱动效设置。

### 4.8 第一版已落地范围（2026-12-29）

| 维度 | 当前代码实际开放的能力 | 尚未开放 |
|---|---|---|
| 颜色 | 21 个 `RetainColors`（新增 `surfaceCard`）+ 6 个 `RetainGrammarColors`；页面无十六进制字面量 | 主题自定义语义之外的色；须扩契约 |
| 文字 | `RetainTypeSpec`：sans / serif 两个族槽、`sizeScale`、`lineHeightScale`、`weightOffset`、`letterSpacingEm`；`retainTextStyle` / `RetainTypography` 消费；词圃把两个族槽都解析到系统衬线 | 逐字阶独立角色对象；词圃没有改字号、行高、字重或字距 |
| 形状 | `RetainShapeSpec(cornerStyle, cornerScale, maxCut)`；`Round` / `Cut`；`retainCornerShape` 两个重载与 `RetainPillShape` 圆形角色；词圃用 `Round, cornerScale = .48f` | 描边宽度 / 线型 / 阴影专属 token 尚未新增（粗细仍用原布局值）；`Cut` 保留但当前三套主题未用 |
| 密度 | `RetainSpacingSpec(factor)` 已进 spec 且所有主题显式填 `1f`；**无屏幕消费，固定不改布局** | 页面边距、区块间距、内边距的可调值 |
| 表面 | `RetainSurfaceSpec(cardFinish)`：`Flat` / `Sheen`；`Modifier.retainCardSurface`；当前三套都用 `Flat` | 纹理 / 噪点 / 图片式表面；其它组件专属表面 |
| 背景 | `RetainArtSpec(pageBackdrop)`：`None` / `PressedField`；`Modifier.retainPageBackdrop` 在内容下画页边压叶、小枝与种子点 | 满版插图、纹理图片与其它未声明的背景能力 |
| 插图 | `RetainArtSpec` 的 `pageHeader`（`None` / `SeedSprig`）与 `studyGrowth`（`None` / `GrowthPlate`）；由 Today 页眉现有空隙、Study 原 weighted spacer 消费。都以 `drawBehind` 绘制，不加尺寸 / 语义 / 输入 | 空态、提示卡、分节装饰等具名插槽；不按单词或释义生成配图 |
| 组件皮肤 | `RetainSkinSpec(primaryButton)`：`Ink` / `Brass`；共享 `RetainPrimaryButton` 消费 | 卡片、chip、输入区、底栏、sheet 的独立皮肤 enum |
| 动效 | 未实现（可选能力） | 进入 / 切换 / 反馈动效 |

第一版以「不改布局」为硬约束：`wordbed` 的字号与行高倍率为 1、字重偏移 0、字距 0、spacing = 1f；只改变系统衬线字族、圆角轮廓（`cornerScale = .48f`）、三处植物插图与主按钮皮肤。插图都画在既有的页底 / 页眉空域 / 学习空白里，没有新增块、挪动顺序或挤占文本；不把主按钮或卡片表面换版。09 §3–§5 有完整取值、对比度与验证记录。扩展尚未开放的维度时必须先补类型和所有已登记主题，不得在页面里写主题 key 分支。

## 5. 页面和主题之间的边界

用三种手段承接自由度，**不复制页面，不在屏幕里写 `if (theme.key)`**：

1. **样式 token**：跨组件复用的 Appearance 值，例如字阶、尺寸不变量、圆角、描边、表面和间距。
2. **装饰插槽**：屏幕提供固定位置和边界，主题填入页面背景、页头、空态等美术内容。
3. **组件皮肤**：共享组件按主题提供不同造型，但保留同一套语义、状态和行为。

落地约定：

- 页面通过 `RetainTheme` 的语义访问器读取样式；不得直接引用 `RetainThemes.Paper` / `Night` 或写颜色、字体、圆角和图片资源。
- 用主题 key 决定布局、文案、是否显示某个信息块、调用哪个回调，属于违反契约。不同主题共享同一份导航与 UiState。
- 插槽内容只接收呈现所需的信息（例如插槽角色和状态），不能自己查询仓库或改变业务状态。
- 新的外观需求先落到语义 token / slot / skin；不存在就正式扩充契约，给全部已登记主题补上合法值或明确的空实现，再由屏幕消费。
- 新角色的命名描述用途，不描述某一套主题（例如 `emptyStateArt`，而不是 `inkSplash`）。
- 派生样式不要用无主题 key 的 `remember` 永久缓存；主题切换后应按新的主题包重新计算。沿用 09 中“先取局部值，再捕获到 DrawScope/非 Composable lambda”的做法。
- 主题切换继续走现有 `ThemeStore` → 根 `RetainTheme`；即时重组生效，不重启 Activity，也不丢当前页面状态。

## 6. 资产与可访问性

- 字体、插图、背景随 APK 本地交付，不能运行时联网下载、执行远程代码或依赖系统壁纸。
- 资产要注明来源与授权；优先矢量或尺寸合适的资源，避免整屏大图无谓增加包体。
- 新主题的每个样式、每种状态都要检查实际画面，不只检查 token。

沿用 09 §3.2 的文字对比度门槛；有背景图、纹理、渐变或蒙层时，要按**实际呈现的有效背景**检查最差处：

- `foreground` 对 `background` / `surfaceSubtle` / `surfaceMuted` ≥ 7:1；`foregroundMuted` 对同一组表面 ≥ 4.5:1。
- 语法成分的 `foreground` 对各自 `background` ≥ 4.5:1；`plain` 的文字对所在主题背景 ≥ 4.5:1。
- 新增深色主题的 `foregroundFaint` 对上述三种表面 ≥ 4.5:1，`borderStrong` 对同一组表面 ≥ 3:1。
- Paper 的历史色值为保持基线而例外，不得顺带重调；其他主题必须达标。
- 文字与背景不能只靠颜色区分语法成分，保留现有的文字标注、线型等非颜色线索。
- 文本不能烘焙在插图里来逃避字阶和缩放；装饰图不设 `contentDescription`，信息图必须有无障碍说明。

## 7. 开发一套新主题的步骤

**交付单位是 Theme Pack，不是十张重新设计的页面。** 设计师交付设计 token、资产和插槽说明；开发者接到共享契约。词圃按以下步骤落地，后续主题沿用同一路线。

1. **确定身份**：选一个稳定的 ASCII `key`、`label` 和 `isDark`；说明这套主题的视觉方向，以及是否用到字体、背景、插图或动效。词圃是 `wordbed` / `词圃` / 深色。
2. **登记到主题表**：在 `RetainThemes.kt` 写独立 `RetainThemeSpec` 并加入 `RetainThemes.all`（A10 的显示顺序），`byKey` 从同一表取。A10 chip、数量、A8 副标题、预览参数全部从登记表派生。
3. **填满完整视觉词汇**：必须填 `colors`（21 个角色）、`grammar`（6 组成分）和 `type` / `shape` / `spacing` / `surface` / `art` / `skin` 六组。第一版中 `spacing` 显式取 `1f`，`art` 有 `pageBackdrop` / `pageHeader` / `studyGrowth` 三个具名插槽，`skin` 只开放 `primaryButton`，`motion` 还没有对应类型或插槽。新主题不能少填必填角色后悄悄回退到纸白；不用某个能力时用中性的显式值（如 `None` / `Flat` / `Round`）表达。
4. **准备本地资产**：字族、纹理等放 `res` 时按主题归属；纯绘制的插图放 `ui/theme` 的主题文件，不引用别的主题的资源。词圃不引入第三方资产：字体用系统衬线，植物插图全由 `BotanicalArt.kt` 的 Compose `DrawScope` 路径自绘，无字体文件 / 位图 / 联网。以后新增第三方资产仍须记录来源与授权。
5. **接入插槽和皮肤**：优先只填现有 token/slot。要开放新能力（例如另一处 art、另一类组件 skin、会动 spacing 的 token）时，先扩类型、给全部主题补值，再让共享 Composable 消费；不要在页面里写主题 key 分支。
6. **接入预览**：新主题进入 `ThemePreviewParameter` 后，13 个 `@Preview` 自动扩成 13 × `all.size` 个画面（当前 39）。预览矩阵不等于全状态测试；关键状态另有共享组件测试或仪器测试。
7. **做验收**：按 §8 检查并跑测试。纸白的既有全量测试保持；新增主题至少跑切换、持久化、重建、关键操作与检查。09 §7 记录词圃的 9 个 JVM 对比度 / spec 测试、26 个仪器测试和 2 张实机截图。
8. **更新文档与样例**：09 记录取值、资产来源 / 授权、能力边界和验收数字；把实机截图放进 `docs/screenshots/` 并引用。本轮更新了 09、本稿、07、README；不要只把颜色表复制进文档就结束。

## 8. 验收清单（Definition of Done）

主题包或新 token 只有在以下都满足后才算完成。2026-12-29 词圃第一版的证据写在每项后面；原始数字见 09 §3、§7。

- [x] 十屏的信息块、顺序、主要操作、导航去向、文案含义与业务状态没有被主题条件分支改变。— 共享屏幕未加主题分支；26 项仪器回归通过（含 A1、A5–A10 与导航流程）。
- [x] 页面没有颜色/字体/圆角/背景图硬编码，没有按主题 key 分支，也没有复制页面或新增页面模板。— 审计后十六进制色只在 `RetainThemes.kt`；形状 helper 只在 `RetainAppearance.kt`；`theme.key` 未用于布局判断；没有主题专属 Screen。
- [x] 纸白（默认基线）在迁移后不因顺手调样式而变化；默认主题的既定回归通过。— `paperAndNight_keepTheirFlatBaselineDefaults` / `paper_remainsTheReviewedBaseline` 锁定默认值，全部既有测试通过。
- [x] 主题列表、A10 选择、数量文案、预览参数都来自登记表；不存在写死的第二份主题名单。— `RetainThemes.all` → chip / `all.size` 文案 / `ThemePreviewParameter`；三枚 chip 和「3 套」为实际界面文案。
- [x] 新主题在运行时即时切换，切换不丢当前页面状态；重建 Activity 或重启后仍保留主题 key。— `AppNavigationTest.appearance_wordbedSelectionAppliesImmediatelyAndSurvivesActivityRecreation` 与 `ThemeStoreTest` 的 wordbed / canonical 持久化断言通过。
- [x] 默认态、选中态、按下态、展开态及已有页面状态都能覆盖；没有缺图，必需内容没有被装饰挤掉。— 选中/未选/按下/禁用色仍在共享组件中；词圃的 `pageBackdrop`、`pageHeader`、`studyGrowth` 都画在既有的无内容 / 空白区域，不加尺寸、不接输入；39 个预览变体覆盖 13 个画面；没有新增图像资源缺口。
- [x] 对比度、读屏、触控区、截字和窄屏滚动通过；背景图的文字对比度按实际有效背景验收。— `RetainThemesTest` 覆盖四档表面、语法色与词圃插图最实色 `pressedSoft` 的对比度；Today 与 Study 实机截图按文字边界抽查，文字与插图笔触重合为 0。共享语义未改，现有窄屏 / 滚动测试通过；外观块与 Today 未见截字。三处插图都是无 `contentDescription` 的 `drawBehind`，没有点击。
- [x] `:core:test`、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug` 与适用的仪器测试通过。— 2026-12-29：core 14/14，app 9/9，仪器 26/26（Android 16 API 36 AVD，390×844dp），lint 0 error / 9 warning，debug APK 成功。
- [x] 至少有一张主题在字体、形状、表面、背景/插图或组件皮肤上做出非颜色的可见差别；只是换色不算主题包验收完成。— 词圃换成系统衬线双族、Round .48 收紧圆角、三处植物图鉴线稿（PressedField / SeedSprig / GrowthPlate）和 Brass 主按钮；不只换颜色。
- [x] 本地资产有授权记录，不新增网络依赖，也不用新依赖替代 Android 已提供的能力。— 词圃不引入第三方字体或位图：系统字体 + `BotanicalArt.kt` 自绘矢量，无字体 / 图片资源，无运行时网络；没有新增依赖。

证据口径：本轮完成自动化回归、对比度计算与关键实机截图复核，没有声称做了逐状态人工视觉签核或无障碍人工测试；复选框依据的是代码审阅与上述可重复的测试。

## 9. 第一版落地记录（2026-12-29）

1. **颜色与语法**：`RetainColors` 从 20 个扩到 21 个，新增 `surfaceCard`；`Paper` / `Night` 显式填 `surfaceCard = background` 保持基线，`Wordbed` 是独立苔绿 `#163B2D`。六个语法成分配色、状态色、时间条与掌握度色全部从主题取值。
2. **文字**：`RetainTypeSpec` 经 `retainTextStyle` 与 `RetainTypography` 消费 sans / serif 族槽、尺寸、行高、字重、字距。词圃把两个族槽都解析到系统衬线，字号与行高倍率 1、字重偏移 0、字距 0，不改布局度量；不携带字体文件。
3. **形状**：`RetainShapeSpec` 与 `Round` / `Cut` 接住所有 `retainCornerShape` 消费点，`RetainPillShape` 统一圆形 / 胶囊，屏幕不再直接写形状。词圃用 `Round, cornerScale = .48f` 收紧既有圆角。
4. **表面与插图**：`retainCardSurface`（`Flat` / `Sheen`）当前三套都用 Flat；`retainPageBackdrop` 的 `PressedField` 画页边压叶。新增 `pageHeader = SeedSprig`（Today 页眉左右标题中间）与 `studyGrowth = GrowthPlate`（Study 既有 weighted spacer、读 `progressFraction` 生长）；它们是主题级复用线稿，不按单词或释义出图，全部位于内容下 / 留白中、无点击或语义。
5. **皮肤**：`RetainSkinSpec(primaryButton = Brass)` 只作用于共享 `RetainPrimaryButton`：`pressedStrong` 暖金底 + `background` 字；禁用态仍用既有 `surfaceMuted` / `foregroundFaint`。未复制页面，不改变回调与尺寸。
6. **边界**：`RetainSpacingSpec(factor = 1f)` 显式存在但没有屏幕消费，布局间距不改；art 只开放 `pageBackdrop` / `pageHeader` / `studyGrowth`，skin 只有 primaryButton，motion 未实现。下一阶段扩大能力需先扩类型并重做布局 / 对比度验收。
7. **验证**：9 个 JVM 主题测试、26 个仪器测试、core 14/14、lint 0 error / 9 warning、debug 构建通过；39 个预览变体。截图：`docs/screenshots/theme-wordbed-today-390x844.png`、`theme-wordbed-appearance-390x844.png`、`theme-wordbed-study-390x844.png`；三套主题对比见 09 §3。

后续迁移不再从“把现有字阶 / 圆角抽 token”的草稿步骤重新开始；已落地能力见 §4.8，未来新 token 按 §7 的步骤和 §8 的清单追加。

## 10. 本稿明确不做

- 不做每套主题的一整套屏幕代码、重新排版的页面模板或按主题隐藏/移动信息块的页面。
- 不做主题编辑器、主题商店、运行时下载、系统动态取色或跟随系统深浅色切换。
- 不让主题进入 `:core` 的 UiState / Action / reducer，也不为它新增业务持久化。

后面若要“每个主题连布局都重排”，那是主题自带页面模板的另一套契约，需要重新评估十屏状态覆盖与维护成本，不能借这份契约悄悄实现。
