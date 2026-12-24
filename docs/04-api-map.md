# 04 · 接口映射

| 项 | 值 |
|---|---|
| 日期 | 2026-12-24 |
| 状态 | 草案 / 待评审 |
| 权威 | 后端 `docs/02-api-contract.md`（字段/校验/错误/示例）；`docs/09-前端接口冻结清单.md`（现行入口） |

**本表只列首版要用的接口。** 如果本表和 02 不一致，02 优先并要回改这里；不按旧 v1 的 session/cursor/评分字段实现。文档里的路径都是网关外路径（例如 `/srs/today`），没有额外前缀。

## 1. 通用规则

- 成功判定：**HTTP 2xx 且信封 `code == 0`**；响应形状 `{code,message,data}`。错误也要读 `code` 和 `message`，保留可能存在的 `data`。
- 业务请求带 `Authorization: Bearer <access_token>` 和 `X-User-TZ: <设备 IANA 时区>`。不发送 `X-User-Id`；不拿内部 `user_id` 当公开 ID。
- 公开 ID 都是字符串：`word_id`/`word_uid` 为 `w_…`，`book_id` 为 `b_…`，`user_id` 为 `u_…`。不要转数字或截字符串。
- 分页统一 `page`（从 1）/`page_size`，但上限随接口不同。使用响应回显的 page/page_size；越界页 200+空 items 是合法空结果。
- 所有请求 JSON 字段严格按契约；不把 DTO 中可选的 null 字段无条件序列化，不用默认值把缺失字段发出去。响应可忽略不认识的字段。
- 重要的不可回传字段：`settings.updated_at`（B-17 时区缺陷）；首版不读取也不发送。
- 日期键是 `X-User-TZ` 时区的当地日；UTC 的 RFC3339 时刻才转本地。

## 2. 页面 → 接口

| 页面/动作 | 接口 |
|---|---|
| 启动/会话 | 读取本地会话；必要时 `GET /auth/me` 刷新用户信息（401 走 01 §4.3） |
| 登录 | `POST /auth/login` |
| 注册 | `POST /auth/register` |
| 刷新（仅在网络层） | `POST /auth/refresh` |
| 退出当前 | `POST /auth/logout` + 清本地会话 |
| 退出全部 | `POST /auth/logout-all` + 清本地会话 |
| 今天页 | `GET /srs/today`、`GET /users/me/settings`、`GET /srs/streak`、`GET /srs/books`、`GET /srs/quick-known?page=1&page_size=1`、`GET /read/articles?sort=recommended&page=1&page_size=1` |
| 今天页「开始今日学习」 | `POST /srs/study/enter` |
| 学习页（进入/恢复/重同步） | `GET /srs/today` |
| 学习页：取词头/详情 | `GET /words/{word_id}`；`GET /srs/state/{word_id}`（词条详情页） |
| 三选一 | `POST /srs/study/answer` |
| 下一个 | `POST /srs/study/next` |
| 词条详情 | `GET /words/{word_id}`、`GET /srs/state/{word_id}`、`GET /srs/notebook`（确认是否已收藏）、`POST /srs/notebook/add`、`DELETE /srs/notebook/{word_id}` |
| 学习 detail 的收藏开关 | 同一套 `GET /srs/notebook` / `POST /srs/notebook/add` / `DELETE /srs/notebook/{word_id}`；不是学习接口，不改变 phase 或进度 |
| 生词本 | `GET /srs/notebook`；每行 `GET /words/{word_id}` 补全；`DELETE /srs/notebook/{word_id}` |
| 词书 | `GET /srs/books`、`POST /srs/books/{book_id}/join` |
| 进度 | `GET /stats/today`、`GET /stats/learning/curve?days=30`、`GET /srs/streak`、`GET /srs/today`（分日卡） |
| 设置 | `GET /users/me/settings`、`PUT /users/me/settings`、`GET /users/me/fsrs-model-status`、`POST /auth/logout`、`POST /auth/logout-all` |
| 秒杀名单 | `GET /srs/quick-known?page=&page_size=` |
| 阅读列表 | `GET /read/articles?level=&sort=&page=&page_size=` |
| 阅读正文 | `GET /read/articles/{article_uid}`、`GET /read/articles/{article_uid}/report?preview_limit=24` |

## 3. 认证与设置

### 3.1 请求与成功数据

| 方法 路径 | 请求体（严格） | 成功 data 用到的字段 |
|---|---|---|
| `POST /auth/register` | `{email,password,nickname?}`（email 3–128、password 8–128 字符、nickname ≤64，均为服务端校验） | `access_token,refresh_token,token_type,expires_in,refresh_expires_in,user` |
| `POST /auth/login` | `{email,password}` | 同上 |
| `POST /auth/refresh` | `{refresh_token}` | 新 token 对：`access_token,refresh_token,token_type,expires_in,refresh_expires_in`（无 user） |
| `POST /auth/logout` | `{refresh_token}` | `null` |
| `POST /auth/logout-all` | 无 body，带用户 access | `null` |
| `GET /auth/me` | 无 | `user_id,email,nickname,created_at` |
| `GET /users/me/settings` | 无 | `daily_remember_limit,current_book_uid,auto_popup_discern,hint_enabled,fsrs_model_kind,updated_at` |
| `PUT /users/me/settings` | 仅本次改变的可写字段（见下） | 返回更新后的设置；只取可写字段 |
| `GET /users/me/fsrs-model-status` | 无 | `model_kind, training{status,params_version}` |

`user` 对象：`{user_id,email,nickname,created_at}`。`token_type` 应为 `Bearer`；`expires_in` 单位秒（access 900，refresh 2592000）。不把 `token_type` 写死成 `Bearer` 去拼前缀以外的值；只接受 Bearer。

### 3.2 settings 的写边界

- 可写字段：`daily_remember_limit`（整数，5–50，默认 20）、`current_book_uid`（`b_…` 或 null）、`auto_popup_discern`（bool，默认 true）、`hint_enabled`（bool，默认 true）、`fsrs_model_kind`（`universal|personalized`，首版只读不修改）。
- PUT 是严格部分更新：**只发实际改动的键**。未知键、错误类型、不允许的 null 都是 400/10001。唯一可显式 null 的是 `current_book_uid`。`updated_at` 不可回传。
- 首版设置页面只改 `daily_remember_limit`、`auto_popup_discern`、`hint_enabled`；切当前词书只调 `/srs/books/{id}/join`，不直接把 `current_book_uid` 塞进设置 PUT。
- `GET /users/me/fsrs-model-status` 是 P2 占位，当前固定返回 `{model_kind:'universal', training:{status:'not_started', params_version:null}}`。只作为「模型功能暂未上线」的说明，不呈现真实训练进度，不提供切换。
- 不读/不显示 `updated_at`，不作为排序/陈旧判断。

## 4. 学习、词条与词书

### 4.1 StudyView（`GET /srs/today`、`POST /srs/study/enter|answer|next`）

| 调用 | 请求 | 成功 data |
|---|---|---|
| `GET /srs/today` | query 无，只读 | StudyView |
| `POST /srs/study/enter` | 无 body | StudyView（建立/恢复当天计划） |
| `POST /srs/study/answer` | `{word_uid,choice,elapsed_ms,operation_id}` | StudyView |
| `POST /srs/study/next` | `{word_uid}`，没有 operation_id | StudyView |

StudyView 字段：`has_plan,plan_uid,local_date,timezone,planned_n,total_items,answered_count,closed,timing{answer_limit_ms,known_easy_before_ms,known_good_before_ms},current_head{word_id,phase:'answer'|'detail'}|null`。

`phase=detail` 时显示的收藏开关走 [§4.3](#43-生词本与秒杀名单) 的生词本接口；它不增删 StudyView 字段，也不是 `enter` / `answer` / `next` 的请求参数。加入或移出生词本后不重发 `answer`，不本地改 `answered_count` 或 `closed`。状态机与失败处理见 [02 §7.1](02-study-flow.md)。

严格请求：`word_uid` 为 `w_[0-9]{8}` 的字符串；`choice` 仅 `instant|unknown|known`；`elapsed_ms` 是 0..10000 的 JSON 整数（不是字符串/小数/布尔）；`operation_id` 是规范 UUID。**answer 不额外发送 rating、日期、hint 等；next 不发送 operation_id、elapsed_ms 等**。过渡旧字段（session_id、cursor、stage、remembered_count、degraded 等）不再存在。

### 4.2 词条、状态与词书

| 方法 路径 | 成功 data / 用量 |
|---|---|
| `GET /words/{word_id}` | WordDetail：`lemma,phonetic_uk,phonetic_us,freq_band,freq_rank,tags[],senses[],examples{by_sense,word_level},forms[],root,relations{synonyms,antonyms,lookalikes}`。`freq_band/freq_rank` 当作标量展示，不假设特定枚举。404 在答题卡可继续；独立词条页显示「没有找到这个词」。 |
| `GET /srs/state/{word_id}` | `word_id,fsrs_state,mastery,stability,difficulty,next_review_at,last_reviewed_at,last_result,lapses,lapse_count,review_count,consecutive_correct_no_hint,total_hints,skipped_at,initial_self_eval,book_uid`。无记录也可能 200（mastery:new，可带 skipped_at）。前端展示字段见 03 §7.3。 |
| `GET /srs/books` | **data 是数组**。用 `id,name,description,total_count,learned_count,progress,joined,is_current,completed,category,difficulty`；进度为整数 0–100。`band_remaining` 是详情字段，首版不用。 |
| `POST /srs/books/{book_id}/join` | 幂等；设为当前词书并写回 settings。成功后重拉列表。返回字段以 02 为准。 |

WordDetail 详情结构：`senses[{no,pos,zh,en}]`；`examples.by_sense` 是 `map<string, [{example_id,sentence_en,sentence_zh}]>`，`examples.word_level` 是 `[{example_id,sentence_en,sentence_zh}]`；`forms[{form,type}]`；`root{text,morpheme_uid,meaning_zh,origin}`；关系项 `{word_id,lemma,pos,gloss_zh}`。所有可选字段缺失/null 只隐藏/空态，`relations.word_id` 可导航到另一个词条。

### 4.3 生词本与秒杀名单

| 方法 路径 | 请求/响应 |
|---|---|
| `GET /srs/notebook?source=&page=&page_size=` | `source` 可选 `srs` / `reading` / `manual`；`page_size` 1–100（页面用 20；收藏状态检查翻页用 100）；`data {items[{word_id,source,added_at}],page,page_size,total}`，服务端按 added_at DESC。列表只给 id，需要 `/words/{id}` 补全。 |
| `POST /srs/notebook/add` | body `{word_id,source}` 必填；首版只传 `source:'manual'`；成功 `{word_id,source,added_at}`。重复 add 会覆盖最近 source 并刷新 added_at（不是严格幂等）。 |
| `DELETE /srs/notebook/{word_id}` | 成功 `{word_id,removed:true}`；不存在也 200。移除不影响学习/统计。 |
| `GET /srs/quick-known?page=&page_size=` | `{items:[{word_id,skipped_at,word}],page,page_size,total}`，page_size 1–100 默认 20；`word` 为 WordRef 或 null。WordRef=`{word_id,lemma,phonetic_uk,phonetic_us,pos,gloss_zh}`；不可达是 503/90002。 |

生词本不调用任何学习接口，不改变 user_words / review_records / daily_draws。阅读批量收藏 `POST /read/articles/{uid}/notebook` 首版不使用。

- **确认是否已收藏**：只在 detail 阶段进入时、或 add 结果不确定时发。不带 `source`（全部来源），从 `page=1` 起用 `page_size=100`，逐页取到已取得的 `items` 覆盖 `total` 或没有下一页为止；跨页按 `word_id` 去重后判断当前词是否出现。只看第一页或 `page_size=20` 的默认页不能得出「未收藏」。读失败=状态未知，界面显示「收藏状态暂时读不到」，不能当成未收藏。
- **加入**：只发 `{word_id,source:'manual'}`，两字段必填、不传 `added_at`。成功 `data` 是该行 `{word_id,source,added_at}`，以它切换为「已在生词本」；不本地伪造时间。该写不是严格幂等：同一词重发会刷新 `added_at`、覆盖 source。只有明确没写入的错误才保留未收藏态；超时/响应丢失先重发 `GET` 确认，不能自动重发 POST。
- **移出**：先确认，再 `DELETE /srs/notebook/{word_id}`；成功 `{word_id,removed:true}` 才切回未收藏。不存在或已删也返回成功，所以超时不确定时可以重试同一 DELETE；失败不误改界面。
- 所有来源筛选都走同一个 `GET /srs/notebook?source=...`；页面缺省 `page_size=20`，切 source 回 `page=1` 并丢旧结果。`added_at` 是 UTC 时刻，按本地时间格式化；不能重发它。重新 add 会改 source，所以手动加入后来源是 `manual`。

## 5. 统计与阅读

### 5.1 统计

| 方法 路径 | 成功 data |
|---|---|
| `GET /stats/today` | `date,timezone,new_learned,reviewed_count,correct_rate(null 可能),streak_days,mastered_count,computed_at`。无 query；不强加 date。 |
| `GET /stats/learning/curve?days=30` | `from,to,timezone,points[{date,new_learned,reviewed_count,correct_rate}],mastery_distribution{learning,familiar,mastered,unknown,total},computed_at`；days 1..365。 |
| `GET /srs/streak` | `{current,longest,active_today}` |

`correct_rate`、`new_word_rate` 可为 null，界面对应「—」，**不要用 0 或旧值填补**。SRS/统计不可用返回 502/90003 时展示错误与重试。`quick_known` 只贡献活跃日，不计入 new_learned/reviewed_count/correct_rate/mastery。

### 5.2 阅读

| 方法 路径 | 成功 data / 查询 |
|---|---|
| `GET /read/articles` | `level` 可空；取值 `easy` / `moderate` / `challenging` / `hard`；`sort` 为 `recommended` / `newest`（默认推荐）；`page/page_size`（1–50，界面 20）。data `{items[{article_uid,title,author,license,level,word_count,distinct_lemma_count,new_word_count,new_word_rate,readability,in_comfort_band,has_canvas,estimated_minutes}],total,page,page_size,cache{degraded,computed_at}}`。`level`、`new_word_rate` 可 null。 |
| `GET /read/articles/{article_uid}` | `article_uid,title,level,word_count,author,source_url,license,created_at,updated_at,body{version:1,paragraphs[{sentences[{text,tokens[{text,start,end,lemma,word_uid}]}]}]},canvas_version,canvas_updated_at`，其中 token 的 `word_uid` 可为 null。首版只渲染 text，不动画布。 |
| `GET /read/articles/{article_uid}/report?preview_limit=24` | `preview_limit` 1..50（默认 24）；使用 `new_word_count,new_word_rate,estimated_minutes`、`preview[{word_id,lemma,phonetic_uk,phonetic_us,pos,gloss_zh,occurrences}]`、`preview_truncated,preview_degraded,degraded,degraded_reason` 等降级字段。字段以 02 实际表为准。 |

降级：`cache.degraded` 用于列表提示；报告的 `degraded`/`preview_degraded` 为 true 时不要假装「没有生词」。word-service 挂时 preview 可能为空但请求仍 200。`new_word_rate` 缺失/非法按显示「—」处理。

### 5.3 首版明确不调用

`GET/PUT /read/articles/{uid}/canvas`、`POST .../lookup`、`POST .../notebook`（批量收藏）、`POST .../import`、`POST .../sentences/{idx}/parse`、`GET .../new-word-rate`（轻量接口先不用；用 report）、`GET /stats/review/forecast`、`/stats/reading`、`/stats/model/effect`、`GET /words/search`、`GET /srs/books/{id}` 详情、`train/*`、所有内部接口和 service token。它们要么未交付，要么首版不做，遇到 404 不能伪装成功。

## 6. 错误速查（客户端映射）

| HTTP / code | 含义 | 对界面 |
|---|---|---|
| 400 / 10001 | 参数/载荷不符合契约 | 不原样循环重试；报告/修正后重新同步 |
| 401 / 20001、20002 | 未认证 / access 过期 | 仅受保护请求走单飞 refresh；refresh 失败回登录 |
| 401 / 20003 | refresh 无效/过期/复用 | 清会话，回登录 |
| 401 / 20004（或约定状态） | 账号禁用 | 回登录并显示可读提示，不继续刷 |
| 429 / 20005 | 限流 | 提示稍后再试；不自动循环 |
| 403 / 30001 | 无权限 | 显示不可用，不重试 |
| 404 / 40401 | 找不到；词条详情可用、学习词条可继续 | 词条页空态 / 学习占位；其他按页面错误 |
| 409 / 10002 | 学习队列过期/错位 | 清 pending，GET today 重同步 |
| 409 / 50001 | 注册邮箱冲突 | 提示去登录 |
| 502 / 90003、503 / 90002 | 下游不可用 / 结算失败 | 显示可读错误；answer 的 503 保留原卡片同操作重试（02） |
| 非信封 / 超时 | 网关 HTML、网络断开 | 通用网络错误，不崩溃、不冒充成功 |

错误 `message` 可展示；不要把错误 `data` 中的画布等敏感载荷暴露给首版不存在的界面。

## 7. 接口变动的检查清单

- [ ] 02 契约与 09 索引是否有冲突？若有先报告，不擅自选。
- [ ] 是否引入了旧路径 `/session/*`、`POST /srs/study/quick-known` 等已退役接口？不要。
- [ ] 是否新增了请求字段？未确认的字段不能发。
- [ ] 是否发送了 `updated_at` 或把 null 填成默认值？不要。
- [ ] 新的错误码是否映射到语义而不是「操作失败」大杂烩？
