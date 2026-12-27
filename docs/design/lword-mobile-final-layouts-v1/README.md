# lword · 移动端定档布局 v1

> 交付日期：2026-12-27（Asia/Shanghai）  
> 来源：主仓库 `docs/mobile-redesign-assets`，打包前基准提交 `ed0e2fa`  
> 本包只含 4 张已定档的手机静态布局。**定档**表示这一版布局与信息层级已确认为后续设计基线，不代表实现完成、实现验收或实施授权。

## 四张定档稿

| 编号 | 定档布局 | 定档的这一张画面 | 预览 |
|---|---|---|---|
| A1 | [今天 · 首页 v1](layouts/mobile-home-v1.html) | app「今天」**尚未开始**的一屏 | [首屏 780×1688](previews/mobile-home-v1-first-screen.png) · [全页预览 1560×3376](previews/mobile-home-v1-preview.png) |
| A2 | [词条详情 v1](layouts/mobile-word-v1.html) | 「词条详情」**成功态**，下方四个页签 | [首屏 780×1688](previews/mobile-word-v1-first-screen.png) · [四页签联览 1680×3612](previews/mobile-word-v1-preview.png) |
| A3 | [阅读发现页 v1](layouts/mobile-read-v1.html) | app「阅读」发现**初始态**：推荐 + 全部难度、第 1 页 | [首屏 780×1688](previews/mobile-read-v1-first-screen.png) · [全页 780×2990](previews/mobile-read-v1-full.png) |
| A4 | [长按拆句 v1](layouts/mobile-reader-grammar-v1.html) | Reader 长按后的**底部拆句 sheet**，无 radio / 页签 | [常显主干图 780×1688](previews/mobile-reader-grammar-v1.png) |

## 每张的范围

- **A1 今天 · 首页 v1**：窗外静态占位 → 今日计划 → 连续学习 / 正在读的词书 → 底栏四项（今天 / 阅读 / 生词本 / 我的）。只画「尚未开始」态，一屏展示；窗外只占布局位，不含真实地址、天气或动效。
- **A2 词条详情 v1**：词头、音标、四星词频与 3 个中英义项默认常显在同一张词条卡；下方四组原生 radio 页签依次为例句（默认）/ 词形 / 词根 / 近反义词。不显示学习进度条；底部的「下一个」是学习流上下文动作，在阅读查词或直接搜索复用时按入口替换。
- **A3 阅读发现页 v1**：一张阅读推荐卡 → 推荐 / 最新与难度筛选 → 10 行文章列表 → 分页；筛选与分页只画初始态。
- **A4 长按拆句 v1**：同一句 9 个成分 span 用五色常显，配合粗体主干、下划线谓语、括号从句与 5 项图例；两个挂点接三条分支，每条有中文 gloss，末尾常显全句中文。只画成功态 sheet。

## 边界

- 只有上表 4 张。6 张**待评审**稿（手机学习流程、Reader 纯阅读、轻点查词、我的、学习进度、学习设置）没有收入本包，也不属于定档集合。
- 这是静态设计稿，不是完整应用或可点原型：不包含加载、失败、空态、手势状态机等未定稿分支；文案与计数为示例数据。四张 HTML 均无 `<script>`、无外部样式或外部网络资源。
- 这些 HTML 以 390px 手机宽为基准，≤720px 满版，桌面显示居中的手机框。底栏的「今天 / 阅读」可互跳；「我的」仍指向未随包发出的 `mobile-me-v1.html`，其他 `#` 链接是原稿的静态占位；不代表有完整导航。
- 定档是设计基线，不是实现验收；要进入实现仍走仓库流程。完整的范围与依据留在主仓 `docs/mobile-redesign-assets/06-定档前端资产整理.md`，未随包发出。

## 校验

- `SHA256SUMS.txt` 覆盖包内除它自身以外的 12 个文件：本 README、4 个定稿 HTML、7 张预览图。可在本目录运行 `sha256sum -c SHA256SUMS.txt`；Windows 可用 `Get-FileHash -Algorithm SHA256` 对照。
- `layouts/` 与 `previews/` 里的文件是主仓定档文件的逐字节副本，没有改稿。ZIP 内纯文本采用 UTF-8 与 LF。
