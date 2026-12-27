# 02 · 统一学习流程 v3

| 项 | 值 |
|---|---|
| 主题 | 今日计划、三选一、词条详情、下一个、完成与失败恢复 |
| 日期 | 2026-12-24 |
| 状态 | 后续联调语义基线 / 待评审；本轮不实施（当前以 [07](07-tech-stack.md) 为准） |
| 权威依据 | [后端 02 契约 §4](https://github.com/Taler97/retain-the-word/blob/main/docs/02-api-contract.md)、[09 前端接入索引 §3.3–3.4](https://github.com/Taler97/retain-the-word/blob/main/docs/09-前端接口冻结清单.md)、[26 统一学习流程设计稿](https://github.com/Taler97/retain-the-word/blob/main/docs/26-统一学习流程设计稿.md) |

> **本轮（A1–A4 骨架、只用本地 fixture）不实现本文状态机，也不做后端联调。** 本文保留后续接统一学习 v3 时必须遵守的服务端权威、计时、幂等与恢复语义；本轮界面只以 [07 §4](07-tech-stack.md) 的定档稿为准。

这是 App 最不能做错的一段。服务端决定计划、队首和评分；客户端只展示当前视图，把用户的点选、计时和重试准确地送过去。

## 1. 一个视图，四种呈现

所有入口（`GET /srs/today`、`POST /srs/study/enter`、`POST /srs/study/answer`、`POST /srs/study/next`）的成功数据都是 `StudyView`：

| 字段 | 含义 |
|---|---|
| `has_plan` | 当天是否有固定计划；false 时不要回答或下一个 |
| `plan_uid` | 今日计划标识，无计划可为 null |
| `book_uid` / `round_no` | 本计划快照的词书与轮次，不从设置的当前书反推。无计划均为 null |
| `local_date`、`timezone` | 服务端算出的当地日期与请求时区；只用于显示/核对 |
| `planned_n` | 建计划时按每日上限 N 抽的词数上限；可能大于实际项数 |
| `total_items` | 计划快照的实际项数 |
| `answered_count` | 已经 answered 的项数（进入 detail 或 done 都算；秒了也算） |
| `closed` | 当日计划是否全部完成 |
| `timing` | `answer_limit_ms`、`known_easy_before_ms`、`known_good_before_ms`；超时边界以它为准，不写死 |
| `current_head` | 当前唯一可操作项 `{word_id, phase: answer｜detail}` 或 null |

服务端视图到界面的映射：

| 视图 | 界面 | 允许调用 |
|---|---|---|
| `has_plan=false` | 「今天还没有计划」+ 开始今日学习 | `enter` |
| `has_plan=true, closed=false, current_head.phase=answer` | 答题卡 | 队首的 `answer` |
| `has_plan=true, closed=false, current_head.phase=detail` | 词条详情 + 下一个 | 队首的 `next`（不带 operation_id） |
| `closed=true` | 完成页 | 回今天 / 去生词本 / 看秒杀名单；不再 answer/next |

**前端不能从 `answered_count` 或 `answered_count+1` 自己推导 phase，不能跳过 current_head，不能因为本轮答完最后一个 answer 就提前进入完成页。** 收到响应后直接采用服务端返回的整个视图。

## 2. 进入与开始

1. 今天页只读 `GET /srs/today`。无计划时显示「开始今日学习」；有未完成计划显示「继续今日学习」；已完成显示完成状态。开始按钮在请求中禁用，防止连点建多次。
2. 点「开始今日学习」调用 `POST /srs/study/enter`（无 body）。成功返回的 StudyView 直接交给学习页；`has_plan` 仍可能因服务端决定而为 false/closed，按返回结果渲染，不假设会有词。
3. 从「继续今日学习」或重进学习路由时，学习页先 `GET /srs/today`，按服务端的 phase 渲染。不要凭本地记住的旧卡继续。
4. 重复 `enter` 恢复当前计划。普通 `join` 仅切换当前书。另有需明确确认的 `switch` 重开流程，每个当地日最多重开一次，须以响应里的 `study` 为准。
5. `enter` 可能触发跨日补结。若它返回 503/90002，显示「今日计划暂时没准备好，记忆计算暂时不可用。请重试。」并停在今天页或学习入口；不能当作已有计划，不能自动发送 answer。
6. 学习页重同步后发现 `has_plan=false`（例如跨日）：只显示入口和「开始今日学习」，由用户点按才 `enter`；不在错误恢复里悄悄给用户建新计划。

## 3. 主状态机

```text
           enter 成功
 无计划 ───────────────▶ 答题卡（answer）
                              │
              三选一 → POST answer 成功
                              ▼
                       词条详情（detail）
                              │
                  「下一个」→ POST next 成功
                ┌─────────────┴──────────────┐
                ▼                            ▼
          下一个词 answer               closed=true（完成）
                │                            │
                └────── 继续同一流程 ─────────┘
```

任何一步遇到 409/10002、旧日期或本地不确定：**停下来重新读 `GET /srs/today`**，以返回的视图重新定位。`next` 不调用 compute，不会因训练服务不可用而 503；`answer` 在全部完成的最后一条仍可能触发批次结算。

在界面内部还有几个**本地**状态（服务端没有）：`读取今日视图中`、`词条加载中`、`提交 answer 中`、`提交 next 中`、以及带错误的待重试态。本地状态不能改变服务端的 phase 或计数。

## 4. 答题卡与词条加载

答题卡只能拿到 `current_head.word_id`。显示词头前需要 `GET /words/{word_id}` 取 `lemma`；这个接口同时返回完整详情，但 **answer 阶段只显示单词（及计时、三选项），绝不能在用户点选前露出释义、例句或词根**。详情留在内存里，等 answer 成功后进入 `phase=detail` 才展示。

| 词条加载结果 | 界面 | 计时/按钮 |
|---|---|---|
| 成功 | 显示 lemma，准备答题卡 | 当卡可操作的那一帧开始计时，启用三选一 |
| 404/40401 | 词条缺失，但流程可继续：用 `word_id` 作占位（可写「词条数据暂缺」） | 同样视为 ready；开始计时、可以作答 |
| 其他错误 | 「词条加载失败」+ 重试 | **不计时、不启用按钮**，直到成功或确认 404 |
| 加载中 | 骨架/「正在准备这个词」 | 不计时、不启用按钮 |

- 切换 `current_head.word_id` 或收到新的 answer 视图时，必须重置词条加载、计时和错误。`detail` 回到同一个词时，可复用刚才已取到的详情，不重复显示加载。
- 不能把首页/词书里的释义或缓存当作 answer 卡的词头来源；仍以 `/words/{id}` 的当前结果为准备条件。

### 4.1 答题卡内容与按钮

- 顶栏：`今日学习`、`answered_count / total_items` 和一条进度。
- 大号衬线词头 `lemma`；提示「看到这个词，你的第一感觉是？」；剩余时间文字。
- 三选一（顺序、选择值、副说明）：

| 按钮 | choice | 副说明 |
|---|---|---|
| 秒了 | `instant` | 已经记住，不再学习 |
| 不认识 | `unknown` | 还没想起来 |
| 认识 | `known` | 知道它的意思 |

- 没有第四档；不区分新词/复习。三个按钮都可选；选择之前不显示任何评分、稳定性或下次复习时间。
- 选完后显示已选项并锁住三个按钮；计时停住。直到成功或进入明确的冲突重同步，才能离开此状态。

## 5. 计时

1. **起点**：词条 ready（成功或确认 404）后，answer 卡第一次可操作的那一帧。加载词条期间不计时。
2. **时钟**：只用单调时钟（`SystemClock.elapsedRealtime` 一类），不用墙上时间；记录单调起点，显示现在减起点。
3. **上报值**：`elapsed_ms = min(answer_limit_ms, max(0, floor(now - startedAt)))`，必须是 0..10000 的 JSON 整数；`answer_limit_ms` 来自 `StudyView.timing`，不硬编码阈值。
4. **到点**：到 `answer_limit_ms` 时停表、显示「时间到 · 仍可选择」，**不自动提交、不切换详情、按钮仍可点**。第一次点选时用当时冻结的值（到点后就是上限）提交。
5. **切后台/回前台**：单调时钟继续；回来若已超时，直接显示到点态，仍等用户点选。旋转等配置变化保留起点；进程被杀后状态由服务端重建，计时重新从现在开始（没有本地持久化起点，也不影响服务端记录的 choice）。
6. **提交中**：点选瞬间冻结该次 `elapsed_ms`，显示「已选「X」 · 计时停住」/「正在保存…」。重试时不能重新计时或更新 elapsed。
7. **多个词**：每次进入新的 answer 卡都重新起跑；沿用上一词的起点是 bug。

服务端按 `choice + elapsed_ms` 派生 FSRS 评分，客户端不传 rating（这些边界只用于测试与理解，不在界面展示）：unknown 恒 again；known 在 `<2000` 为 easy、`2000–4999` 为 good、`5000–9999` 为 hard、恰 `10000` 为 easy；elapsed=10000 的 unknown 为 again。阈值以服务端下发的 timing 为准。

## 6. 提交 answer：先锁存，再请求

用户第一次点选时生成并锁存一次待提交意图：

| 字段 | 规则 |
|---|---|
| `word_uid` | 当前 `current_head.word_id`（`w_` 前缀字符串，不当数字） |
| `choice` | 就是用户点的 instant / unknown / known |
| `elapsed_ms` | 点选瞬间冻结的 0..10000 整数 |
| `operation_id` | 这一次意图生成的规范 UUID；**不是每次 HTTP 重试都新生成** |

请求 `POST /srs/study/answer` 的 body **严格只有这四个键**；不额外塞 rating、日期、hint、客户端版本或未知字段。后端会拒绝未知字段。

- 点选后立刻锁住按钮，不允许通过双击、快速重复点或换选另一个 choice 产生第二个意图。
- 请求中显示保存态；若同时存在「下一个」入口则不可用。所有重试重用锁存的 `operation_id` 与完全相同的 payload。
- **成功**（HTTP 2xx 且 code=0）：清掉 pending；把返回的 StudyView 作为新视图；同步 `answered_count`。通常同词变为 `phase=detail`，此时才揭示完整详情。最后一项的 answer 成功后**仍是 detail，未 closed**。
- 成功之后才允许下一步。客户端不能自己把本地 `answered_count` 加一后就先展示详情或完成页。

### 6.1 失败分支

| 结果 | 是否已记入 | 保留同一个待提交 payload？ | 界面与下一步 |
|---|---|---|---|
| 网络中断、超时、读响应失败 | 不确定 | **是**，保持同一 operation_id 和四字段 | 留在答题卡：`这次还没有记入` +「网络连接中断，这次提交还没有确认。请重试。」+「重试提交」 |
| 503 / 90002（最后一条结算失败/超时） | 否，整条回滚 | **是** | 留在原卡：「记忆计算暂时不可用，这次没有记入。请重试。」+「重试提交」 |
| 429 / 20005 或其它 5xx | 不确定是否接受 | 是 | 显示服务端可读提示/「暂时没保存成功，请重试」；可重试同一 payload，不循环自动重放 |
| 401（access 过期） | 否 | 是（由网络层自动处理） | 单飞 refresh 后原请求带同一 payload 重试一次；refresh 失败才回登录；见 [01 · 后续联调架构与安全基线](01-architecture.md) §4 |
| 409 / 10002 队列过期、阶段不符、旧计划 | 否 | **否** | 清除 pending，重新 `GET /srs/today`；拿到最新视图后按新 phase 继续。不要继续用旧 operation 猜 |
| 400 / 10001 等请求载荷错误 | 否 | 否（不应原样死循环） | 提示数据格式异常，重新同步今日视图；这是程序或契约问题，记录下来 |
| 其它 4xx | 否/不确定 | 除明确冲突外保留 | 显示可读错误与重试；如果后端明确告知状态变化，则重新同步 |

「重试提交」必须复用完全相同四字段，不能重新读取计时、不能改用新的 UUID、不能换成用户刚刚点过的另一个选项。重试成功才清 pending 并采用响应视图。

若上一次请求其实已在服务端成功，但响应丢失：同 `operation_id` 同载荷重试会得到当前最新视图（即使已 next 或跨日）；服务端不会重复记分。若同 operation 被不同载荷占用会 409/10002——这也是 UI 绝不能在锁存后修改 payload 的原因。

### 6.2 离开页面或进程死亡

- 锁存的待提交意图只在当前学习页/进程内存中。离开学习页或进程被杀，重试入口会消失；下次进入先 `GET /srs/today`。
- 服务端若已接受，视图会直接显示 detail/已推进；若没接受，仍是 answer，用户可重新点选（此时是一次新意图，新 UUID）。
- 不在后台继续重放；不将待提交答案写进普通磁盘来冒充离线能力。

## 7. detail：看完，下一个

- 仅在服务端 `current_head.phase=detail` 时显示完整词条和底部「下一个」；不显示三选一和三选一计时。
- 详情内容按 [07 §4 的 A2 定档骨架](07-tech-stack.md) 展示；`instant` 进入 detail 时额外标明：「已加入秒杀名单，可在那里恢复学习。」
- 「下一个」调用 `POST /srs/study/next`，body **只有** `{word_uid}`（当前词的 string id），没有 operation_id、没有 elapsed。
- 点击后按钮禁用，显示「正在进入下一个…」，不能重复发。
- 成功：采用返回的 StudyView；若下一项是 answer，重置并加载新词条，重新开始计时；若 `closed=true`，进入完成页。
- 失败：保留当前详情和按钮，不自行跳到下一个。显示「还没有进入下一个」+「重试」；网络超时/5xx 时可重复同一个 word_uid 的 next（若上次其实成功，服务端对已 done 的同词 next 返回最新视图）。409/10002 仍走重同步。
- `next` 永远不调用 compute、不因训练失败而 503，也不写额外 attempt；不要把它当作「保存」或「下一次复习评分」。
- 秒了的词也走同一条 detail→next 路径：它占据计划一项，成功 answer 后进入 detail，next 之后继续下一项；没有 pending 的普通题时不触发 compute。

### 7.1 detail 内的生词本闭环

生词本操作是整个 detail 阶段的一部分，不是 StudyView 的字段，也不是第四种 phase。这是后续学习流的约束：本轮 A1–A4 没有生词本界面，也不实施答题或收藏闭环。请求与字段以后端 [API 契约](https://github.com/Taler97/retain-the-word/blob/main/docs/02-api-contract.md) 为准。

- 只有 `current_head.phase=detail` 时显示收藏开关；`phase=answer` 与 `closed=true` 不显示。开关读写只改本地收藏状态，**不改变** `answered_count`、`current_head`、`phase` 或 `closed`，不调 `answer` / `next` 来代替收藏。
- 进入 detail 时并行读 `GET /srs/notebook`（`page_size=100` 全量翻页）确认当前 `word_id` 的 membership。确认中按钮不可点并显示「正在确认收藏状态…」；读失败显示「收藏状态暂时读不到」+「重试」，**不能**当成未收藏，也不锁住「下一个」。读到的结果只属于发起它的 `word_id`，换词或收到新 StudyView 后必须丢弃旧响应。
- 已确认未收藏时才可 `POST /srs/notebook/add`，body 严格 `{word_id, source:'manual'}`；已收藏时 `DELETE /srs/notebook/{word_id}` 前必须确认。成功才改按钮（「加入生词本」↔「已在生词本」）并给成功反馈。
- **加入不幂等**：重复 add 会刷新 `added_at`、并可能覆盖原来的 source。请求超时/响应丢失时不要直接再次 POST；先重读生词本确认。已存在就按服务端状态显示已收藏；仍不存在才给用户明确的重试加入。`DELETE` 对不存在也成功，不确定时可以直接重试同一 DELETE。
- 收藏写请求进行中，收藏开关禁用，并暂禁「下一个」，避免请求结果落到下一个词上；读 membership 不阻止「下一个」。若请求已结束但结果不确定（例如超时/响应丢失），离开或 `next` 可用，之后丢弃该词的本页收藏请求结果；下次进入以服务端为准。
- `next` 成功或收到新的 StudyView 后，只保留新 `current_head.word_id` 的收藏状态；旧词的成功 Snackbar 和「去生词本」动作一起收起，不能让旧动作指向新词。
- 从学习 detail 的「去生词本」离开属于主动离开学习页：不自动发 `next`。回来时按 §9 重新 `GET /srs/today`；服务端仍是该词的 detail，就重新确认收藏状态并显示。

## 8. 完成

- 只有收到 `closed=true`（通常是最后一次 next 的响应）才显示完成页。最后一条 answer 成功不能提前完成。
- 完成页：「TODAY, COMPLETE」「今天的词，都见过了。」「今天完成了 X / Y 个词。」其中 X=`answered_count`，Y=`total_items`；不要用 `planned_n` 代替 Y。若 `total_items < planned_n` 属于正常。
- 操作：「回到今天」「去生词本」「秒杀名单」。去生词本打开「全部」筛选，空生词本也进入空态；不隐藏入口。完成页不再出现答题/下一个按钮。再进学习页仍按 `GET today` 的 closed 视图。
- 如果 `total_items == 0`：不除零、不显示 NaN；按服务端视图显示无词可学/空态并给回今天。

## 9. 重同步规范（409 与跨日）

1. 清除旧 pending 或旧 next 进度，避免把已被拒绝的操作重放。
2. 调 `GET /srs/today`（不计时；显示「正在同步今日进度…」）。
3. 若成功：采用整个新视图。`closed` 则完成页；detail 则详情；answer 则重新加载词条并重新计时；`has_plan=false` 则显示开始按钮。
4. 若同步请求也失败：显示「进度状态已变化，同步失败」+「重试同步」；不要退回旧卡继续提交。
5. 解释文案保持平静，如「今日进度已更新，已同步到最新状态。」不是错误告警。

何时重同步：收到 409/10002、从后台/跨日回来看 `GET today` 发现日期或状态变化、启动学习页、从其他 tab 返回、切换账号后。不要凭客户端日历判定「肯定过了 12 点」。

## 10. 必须遵守的边界（实现 review 用）

- [ ] `GET today` 不建计划；只有用户点开始才 `enter`。
- [ ] 没有在响应之外自增/自减 `answered_count`。
- [ ] answer body 严格四字段，`elapsed_ms` 是 0..10000 整数；`operation_id` 是一次意图一个，不是一次 HTTP 尝试一个。
- [ ] 词条加载未成功/非 404 之前不开始计时，不启用选择。
- [ ] 到点不自动提交，到点后按钮仍可点；切换词后计时重置。
- [ ] 失败时保留 pending 并锁住原选择；重试不改 payload；冲突时无脑重试被禁止。
- [ ] 最后一条 answer 成功仍是 detail；只有 next 返回 closed 才完成。
- [ ] `next` 只有 `{word_uid}`；绝不重复 answer 或带 operation_id。
- [ ] 404 词条在学习流程中可继续；普通错误、冲突、401、503 的处理严格按下表执行。

文案是后续联调的可用基线，实现时允许统一标点/中英文间距，但不能改变意思（尤其「到点不自动提交」「这次没有记入」「沿用同一操作编号」）。本轮可验收的屏幕仅见 [07 §4](07-tech-stack.md)；本文的答题、失败与完成态不是 A1–A4 本轮验收项。
