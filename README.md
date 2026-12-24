# 留住 · 原生 Android 客户端（设计稿）

> 当前状态：**仅设计文档（RFC 草案），尚无实现代码。**
> 这是把 Retain the Word 做成原生 Android App 的独立仓库。本轮只做文档；设计获确认后再进入实现。

## 这是什么

Retain the Word（留住）把「学单词」和「读文章」连在一起：每天学一组词、按 FSRS 排队复习，再到文章里重逢。现有客户端是 Web SPA；本仓库的提案是走 **Android 原生 SDK** 路径：Kotlin + Jetpack Compose + Material 3，单 Activity，直接调用现有 HTTP API。**不做 WebView 壳，不打包旧 SPA。**

## 仓库边界

| 项目 | 位置 | 本仓库怎么处理 |
|---|---|---|
| 原生 Android 客户端 | `E:\retain-the-word-android`（本仓库） | 只放设计和日后的 Android 实现 |
| 后端与现行契约 | `E:\Retain the word` / [Taler97/retain-the-word](https://github.com/Taler97/retain-the-word) | 只读引用，不改后端、契约或数据库 |
| 现有 Web 前端 / Reader SPA | `E:\retain-the-word-frontend` / [Taler97/retain-the-word-frontend](https://github.com/Taler97/retain-the-word-frontend) | 只当作交互与字段的参考；不把 SPA 放入 App |

接口字段的最终权威始终是后端的 [docs/02-api-contract.md](https://github.com/Taler97/retain-the-word/blob/main/docs/02-api-contract.md)；接入导航用 [docs/09-前端接口冻结清单.md](https://github.com/Taler97/retain-the-word/blob/main/docs/09-前端接口冻结清单.md)。本仓库若与它们打架，以它们为准，并回来改本稿。

## 首版提案范围

- 邮箱登录/注册、记住登录、退出登录与退出全部设备。
- 今天：当天进度、连续学习、当前词书、秒杀名单入口、推荐文章。
- 统一学习流程 v3：三选一答题卡、10 秒计时、词条详情「下一个」、结算失败的同操作重试、完成页。
- 词条详情、系统 TextToSpeech 发音、学习状态、加入/移出生词本。
- 生词本（来源筛选、分页）、词书（查看与切换）、进度（今日数据、30 日曲线、掌握度分布）、设置（每日任务上限 N 等）。
- 秒杀名单。
- 阅读：文章列表和基础正文。**划词、画布标注、语法拆分、文章导入不在首版。**

**当前优先闭环（2026-12-24）：** 学习 detail 收藏 → 提示或完成页去生词本 → 词条回看 → 移出。它仍只是收藏，不会进入每日学习计划；详见 [00 §4.1](docs/00-product-scope.md) 与 [06 Q-11](docs/06-open-questions.md)。

更细的分期和明确的非目标见 [产品范围](docs/00-product-scope.md)。

## 文档目录

| 文档 | 回答什么 |
|---|---|
| [00 · 产品范围与边界](docs/00-product-scope.md) | 为谁做什么、首版做哪些、哪些不做、不能破坏哪些产品语义 |
| [01 · 技术架构与安全](docs/01-architecture.md) | 原生技术栈、分层、导航、网络、会话、时区、安全、错误模型 |
| [02 · 统一学习流程](docs/02-study-flow.md) | 学习状态机、10 秒计时、操作编号、失败重试、完成态 |
| [03 · 页面与交互规格](docs/03-screen-spec.md) | 每个页面的内容、入口、按钮、文案、空态和错误态 |
| [04 · 接口映射](docs/04-api-map.md) | 页面用到哪些接口、字段、分页与严格的请求体边界 |
| [05 · 测试验收与交付](docs/05-testing-delivery.md) | 如何验证、分几期、验收门槛、风险与回退 |
| [06 · 待确认问题](docs/06-open-questions.md) | 需要 owner 拍板的事项与推荐默认 |

建议评审顺序：先看 00 的范围，再看 02 的学习流程，然后按需要看 01、03、04，最后处理 06。

## 评审状态

这份稿子是 **待评审**，不是已确认决策。特别是 [06 · 待确认问题](docs/06-open-questions.md) 里的事项，需得到人的明确回答后才落实现；在评审通过前不写可执行代码。

改动文档前请保持一个原则：**设计写「做什么、为什么、如何验收」，不要把实现细节偷渡成既定事实。** 当前仓库没有构建文件，没有源码，也不能声称已经能安装或运行。
