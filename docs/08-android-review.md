# A1–A4 离线核对与界面调整

核对基线为 Android `155001e`、[后端契约第 2–6 节](https://github.com/Taler97/Lword/blob/19046109019d9d6b53810529dc0bca3c5bb5dce6/docs/02-api-contract.md) 和 [Web 学习入口](https://github.com/Taler97/retain-the-word-frontend/blob/87adf6995abdd888dc04b6406a951835d05898a8/app/main.js)。这里只对照源码与文档，不判断线上部署情况。路径相对网关，接入时以当时的契约为准。

## 1. 实现层

**当前四屏是本地演示。** [导航](../app/src/main/java/com/retain/word/ui/RetainApp.kt)从今天直接进词条，点「下一个」返回。阅读发现和拆句使用不同样例。四个[仓库方法](../core/src/main/kotlin/com/retain/word/core/port/StudyRepository.kt)同步、无参数，没有用户、词 ID、文章 ID 或请求结果。直接换数据源会绕过答题、把不同文章串在一起。

| 入口 | 后端已有能力 | Android 现状与接入前缺口 |
| --- | --- | --- |
| A1 今天 | `GET /srs/today` 只读。`has_plan=false` 时三项计数均为 0。`GET /users/me/settings` 提供 `daily_remember_limit` | 本轮只展示未开始。大数字为每轮上限。建轮后另用 `answered_count / total_items`，不能拿设置或 `planned_n` 当分母。看 `closed` 判断完成。 |
| 词书和连续学习 | `GET /srs/books` 返回当前书和进度。`GET /srs/streak` 返回 `current / longest / active_today` | 管理按钮留在原位。`join` 不重开，`switch` 重开需显式确认。计划取 `book_uid / round_no`。七日逐日记录没有直接字段，不能从连续天数或复习曲线反推。 |
| 秒杀名单 | `GET /srs/quick-known?page=1&page_size=1` 的 `total`。无请求体 `POST /srs/quick-known/{word_id}/restore` | Android 只有入口，所核 Web 主线也未调用恢复接口。恢复后回未学候选，不改已建计划。`restored=false` 表示无需重复恢复。词典摘要为 null 仍允许恢复。 |
| A1 → A2 | `POST /srs/study/enter` 建立或恢复。按 `current_head.word_id` 取词，`phase` 决定答题或详情 | 缺答题、完成和异常恢复。Web 已按阶段分派，可对照 [enter](https://github.com/Taler97/retain-the-word-frontend/blob/87adf6995abdd888dc04b6406a951835d05898a8/app/main.js#L2120)、[answer](https://github.com/Taler97/retain-the-word-frontend/blob/87adf6995abdd888dc04b6406a951835d05898a8/app/main.js#L2196) 与 [next](https://github.com/Taler97/retain-the-word-frontend/blob/87adf6995abdd888dc04b6406a951835d05898a8/app/main.js#L2257)。答题只露词头，计时到上限不自动提交。`answer` 传 `word_uid / choice / elapsed_ms / operation_id`。三种选择成功都到同词详情。`next` 只传 `word_uid`。503 重试保留原载荷，409 重读 today。详见[学习流程](02-study-flow.md)。 |
| A2 词条 | [词典](https://github.com/Taler97/Lword/blob/19046109019d9d6b53810529dc0bca3c5bb5dce6/services/word-service/API.md) `GET /words/{word_id}` 有音标、义项、例句、词形、词根和关系 | 空组不显示。五星仅为原样例，不能从 `freq_band` 猜星数。朗读沿用系统 TTS。收藏或查词复用详情时不显示「下一个」。 |
| 生词本 | `GET /srs/notebook` 分页，`POST /srs/notebook/add` 传 `word_id / source`，`DELETE /srs/notebook/{word_id}` | 目前是占位页。不能凭第一页没有该词就判未收藏。收藏会影响以后新建计划的候选，不能代替答题。 |
| A3 阅读发现 | `GET /read/articles` 支持 `sort=recommended` 或 `sort=newest`、`level`、`page`、`page_size`。全部不传 level，适中对应 `moderate` | 推荐、十行、筛选和翻页为样例。需按 `article_uid` 导航。`level` 是文章难度，`readability` 是个人分级。直接显示 `new_word_rate`，分母是去重词元数。`has_canvas` 不表示批注数量。 |
| A4 正文与查词 | `GET /read/articles/{article_uid}`，相对该路径 `POST /lookup` 传 `form`，`POST /notebook` 可部分成功 | 当前从「我的 → 演示入口」进入，A3 的 Socrates 与 A4 的 The Shape of a Sentence 是两个独立样例。缺真实正文、选区、查词及收藏回写。查询未命中、歧义和批量收藏 `failed` 需要分别处理。 |
| A4 拆句 | 文章下 `GET /grammar` 读取。用户选择完整句段后才 `POST /grammar/parse`，提交原文 `text` 与 UTF-16 半开区间 `anchor.start/end` | **版本待确认。** 契约第 6.8 节示例仍为 v2 标签，[主线结构](https://github.com/Taler97/Lword/blob/19046109019d9d6b53810529dc0bca3c5bb5dce6/services/read-service/src/domain/grammar.ts)已有 v3 主干、谓语与修饰语挂接。整句翻译不能拆作逐分支释义。示例的三条分支、颜色和中文解释不能硬套到任意句子。 |

后续先用脱敏本地样例覆盖未建轮、候选不足、最后一题停在详情、重复提交、跨日、空词条、阅读无数据、语法版本不匹配。再按[联调边界](01-architecture.md)确定会话与时区。首批只读验证通过后，再分别验证学习写入和阅读解析。本次没有新增网络权限、请求、登录或存储。

## 2. 布局层

以仓库最新四屏为基线，保留页头、主卡、双卡、底栏、页签和拆句连线。A1 不恢复「窗外」，A2 不恢复「释义」栏头。合并词条的重复分隔线、收紧重复间距，页签允许窄屏换行。A1 以「开始后确定词数」替代分数，空进度条不再向读屏工具报告虚假进度。A2 例句增大内边距，分开原文与译文。A3 按是否已有画布展示状态，题名采用均衡换行。A4 分支线尾和标签留 5 dp，挂点关系不变。缺字段时不绘制空分组。原始定档稿与截图留作对照。

## 3. 主题层

固定浅色。暖纸底和近白卡片区分阅读层次，松绿用于操作和选中态，琥珀色标示重点。英文词头和文章题名使用系统衬线体。拆句保留文字标签、五种语法色和挂接线。沿用现有图标和几何书封，文章只需文本与元数据，无逐篇配图、图片请求或新字体依赖。
