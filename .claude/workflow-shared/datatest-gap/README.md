# datatest-gap 共享规则与工具

被 `/datatest-gap-workflow` 使用。产出是每个模块**一个文件**：`docs/test-gap-assessment/<module>.md`，骨架见 `module-template.md`。

## 文件

| 文件 | 作用 | 验证状态 |
|---|---|---|
| `vs_backup_scan.py` | 静态扫描 StyleBI backup zip：`inventory`（组件、计算字段矩阵、书签数）、`crosscheck`（spec 对 vs 对基线）、`strictcheck`（预测哪些基线文件不会被导出） | 在 vscalc 上运行，结果与手工核对一致；`strictcheck` 在 vscalc、vspara、chart `TrendComparison_Spec` 上与实际运行一致。**照 vscalc 写的，适用范围见下** |
| `param_scan.py` | `params <zip>`：worksheet 变量组件（xtype×单/多值×prompt）、带变量的条件（按运算符）、VS 动态值（`=parameter.x`、`$(组件)`）；`cases <Spec.groovy…>`：每个用例的导出方法、比对方式、书签、参数。复用 `vs_backup_scan.load` | 在 vspara 上运行；`cases` 只认 `ViewsheetTest`/`VSExportTest` 写法 |
| `ws_scan.py` | 扫描 backup zip 里的 worksheet：`inventory <zip> [<Spec.groovy>...]`（查询类型 × 处理步骤矩阵、运算符、条件、聚合、表达式 SQL/脚本、数据源；传入 spec 时只统计 CI 实际运行的可见表）；`crosscheck <zip> <baseline-root> <Spec.groovy>...`（未运行的 worksheet、用例的 worksheet 不在 zip、可见表与基线文件对照；基线根目录下所有 txt 是否是查询失败的占位表，已知的列在 `PLACEHOLDER_KNOWN`）；`capability <zip> <Spec.groovy>...`（按产品能力清单统计使用次数，全部 worksheet 与 CI 范围各一列，零覆盖项标出；清单写死在脚本里，产品变了要重读源码）；`flagcheck <zip>`（把 `inventory` 读到的用户设置节点与 `assemblyInfo` 上的派生标志逐表对照）；`dbmatrix <zip> <sqlhelper.xml> <Spec.groovy>...`（从产品的 `sqlhelper.xml` 读出各库支持的 SQL 操作、聚合函数名、日期函数，再统计 CI 范围的场景落在哪些库上；数据源的库类型取自 JDBC 地址）。属性默认值已按产品源码核对 | 在 ws 上运行；执行路径（是否下推 SQL）只是静态信号；`crosscheck` 只认字面量的 `executeWS` |
| `ws_g11_gen.py` | `<src.zip> <dst.zip>`：生成 G11 跨库样板的 5 个 worksheet（`DB/setOperation`、`DB/fullOuterJoin`、`DB/statAggregate`、`DB/dateGroup`、`DB/maxRows`）写进 ws 的 `wsStorage.zip`，只新增这些 worksheet 及其索引和 `DB` 文件夹条目，其他条目原样复制；时间戳固定，重复运行结果相同 | 按 composer 的存储格式写（对照现有资产核对过，同一列的第二个聚合用表达式列 `<列>_<n>`）；产品能打开执行，结果与 JDBC 独立计算一致；改完 zip 要 `./mvnw clean -pl ws` |
| `ws_g8_gen.py` | `<src.zip> <dst.zip>`（src 为 `ws_g11_gen.py` 的输出）：生成 G8 样板的 5 个 worksheet（`DB/nonEquiJoin`、`DB/stringCompare`、`DB/stringOps`、`DB/postCondition`、`DB/dateInRolling`）写进 ws 的 `wsStorage.zip`，做法同 `ws_g11_gen.py`（只新增这些 worksheet 及索引和 `DB` 文件夹条目，时间戳固定） | 每个用例一张下推表、一张内存表（join 一边带脚本表达式列，条件放在脚本表达式副本上）；测试库没有的值用 SQL 表达式列造出；改完 zip 要 `./mvnw clean -pl ws` |
| `ws_ch_gen.py` | `<src.zip> <dst.zip>`（src 为 `ws_g8_gen.py` 的输出）：生成 ClickHouse 样板 worksheet `DB/clickhouseSamples`（`default.base_type` 上 G8、G11 在 ClickHouse 上不同的场景），表结构用 `ws_g8_gen.py`、`ws_g11_gen.py` 里的函数生成 | 每个场景一张下推表、一张内存表；下推失败或结果不稳定的表不放进去（见脚本末尾 `LEFT_OUT`） |
| `ws_ds_password.py` | `<src.zip> <dst.zip> <数据源> <compose 服务> <密码变量> [<旧主机> <新主机>]`：把 ws 的 `wsStorage.zip` 里一个 JDBC 数据源的密码设成 `gcp-db-server-iac/docker-compose.yml` 里测试库的密码，可选替换 URL 里的主机名；zip 生成链的第四步（`ws_g11_gen.py` → `ws_g8_gen.py` → `ws_ch_gen.py` → 本脚本 → `ws_8b_gen.py` → `ws_g12_gen.py` → `ws_dialect_gen.py` → `ws_pair_gen.py` → `ws_h2_gen.py` → `ws_dbmatrix_split.py`，参数 `Clickhouse clickhouse CLICKHOUSE_PASSWORD clickhouse_server clickhouse-server`） | 只改该数据源的 blob 和索引；不打印密码 |
| `ws_8b_gen.py` | `<src.zip> <dst.zip>`（src 为 `ws_ds_password.py` 的输出）：生成 ws.md 8b 的样板 worksheet `DB/crossSourceJoin`、`DB/bigNumbers`、`DB/nullSemantics`、`DB/caseGrouping`、`DB/numericEdge`、`DB/hourGroup`、`DB/variableCache`，表结构用 `ws_g8_gen.py`、`ws_g11_gen.py` 里的函数生成；zip 生成链的第五步 | 只做 join 输入的表隐藏不导出；查询失败的表不放进去（见脚本末尾 `LEFT_OUT`） |
| `ws_g12_gen.py` | `<src.zip> <dst.zip>`（src 为 `ws_8b_gen.py` 的输出）：生成 G12 的样板 worksheet `DB/variableTypes`、`DB/variableTypes2`、`DB/subqueryConditions`、`DB/avgInteger`、`DB/avgKeepType`、`DB/relativeDates`，表结构用 `ws_8b_gen.py` 里的函数生成；zip 生成链的第六步 | 查询失败的表不放进去（见脚本末尾 `LEFT_OUT`）；相对日期的每张表只放成员关系不随运行日期变化的日期点 |
| `ws_dialect_gen.py` | `<src.zip> <dst.zip>`（src 为 `ws_g12_gen.py` 的输出）：生成方言执行检查的 worksheet `DB/dialectSetOps`、`DB/dialectJoins`、`DB/dialectJoins2`、`DB/dialectOrderBy`、`DB/dialectGroupBy`、`DB/dialectDates`、`DB/dialectTimestamps`、`DB/dialectTimes`，每张表配一张内存版（关闭合并；日期分组用脚本列副本）；zip 生成链的第八步 | 拆成多个 worksheet 是在 `WorksheetTest` 发心跳之前做的（当时运行时 worksheet 3 分钟后过期） |
| `ws_pair_gen.py` | `<src.zip> <dst.zip>`（src 为 `ws_dialect_gen.py` 的输出）：生成成对对照的 worksheet `DB/pairDates1_<库>`、`DB/pairDates2_<库>`、`DB/pairNumbers1_<库>`、`DB/pairNumbers2_<库>`、`DB/pairStrings1_<库>`、`DB/pairStrings2_<库>`、`DB/pairDst1_<库>`（7 个服务器库），每个条件一张下推表，一张内存版（条件和永不为真的隐藏脚本列条件用 OR 连接，留在内存）；输出交给 `ws_h2_gen.py` | 每个库拆成两个 worksheet 是在 `WorksheetTest` 发心跳之前做的；比较和白名单在 `WSPair_Spec` 里 |
| `ws_h2_gen.py` | `<src.zip> <dst.zip>`（src 为 `ws_pair_gen.py` 的输出，dst 即 dbmatrix 模块的 `dbmatrix-storage.zip`）：生成 H2 样板 worksheet `DB/h2Samples`（G11 的日期分组和 max rows，数据源 Access，H2 自带的 ORDERS、CUSTOMERS），表结构用 `ws_g11_gen.py` 的函数生成 | 结果与 JDBC 读出的数据独立计算核对过；dbmatrix 读的是复制到 `dbmatrix/target/H2Data` 的 H2 文件，不改动仓库里的文件 |
| `ws_dbmatrix_split.py` | `<src.zip> <dst.zip>`（src 为 `ws_h2_gen.py` 的输出，即 dbmatrix 模块的 `dbmatrix-storage.zip`）：从中删去只有 dbmatrix 用例（`WSMultiDB_Spec`、`WSPair_Spec`）使用的 `DB/` worksheet，写出 ws 的 `wsStorage.zip`；ws 用例用到的 `DB/` worksheet 列在脚本的 `KEEP` 里，其他条目原样复制。zip 生成链的最后一步 | 只删 blob 索引、`DB` 文件夹条目和 blob 文件（生成脚本不写依赖和 key-value 条目）；改完 zip 要 `./mvnw clean -pl ws` |
| `mv_vs_scan.py` | `[<repo-root>]`：对 `mv/.../mvStorage.zip` 的 viewsheet 按 MV 相关的组件和选项做静态扫描（`viewsheetInfo` 的 `full`/`associationEnabled`/`bypass`/`mvOnDemand`/`meta`、时间滑块的单值和复合、日历、选择组件的度量、图表和交叉表的日期级别/百分比/排名、不可合并公式、列表输入和标量绑定、计算字段的 `@nomv`/`parameter.`），再与 mv 各 spec 字面量引用的 viewsheet 求交，按 profile 分开；末尾另统计书签状态（选择、画刷、缩放、钻取、adhoc）；复用 `vs_backup_scan.load`、`load_bookmarks` | 在 mvStorage.zip 上运行，XML 节点名对照真实 XML 核对过；只是静态存在与否，不代表用例断言了这条规则；spec 里 id 不是字面量的 viewsheet 会显示成未引用；`rangeType` 的数字含义没有解码 |
| `mv_freehand_script_gen.py` | `<src.zip> <dst.zip>`（src 为 `mv/src/test/resources/config/mvStorage.zip`，dst 另存一个文件再拷回去）：把 `hit mv/freehand1` 复制成 `hit mv/freehand-script1`，表头文字单元格 `Year(ORDER_DATE)` 改成公式 `'Year(ORDER_DATE)'`，让整张表走脚本路径（mv 模块其他 Freehand vs 的公式单元格数全为 0，只走快速路径和明细列）；只加这个 vs、它的 blob-index 条目和文件夹条目，其余条目原样复制。跑之前要删 `mv/target`（存储是从 zip 导入到那里的，不删就看不到新 vs） |
| `vpm_freehand_script_gen.py` | `<src.zip> <dst.zip>`（src 为 `vpm/src/test/resources/config/vpm-storage.zip`，dst 另存一个文件再拷回去）：把孤儿 vs `VPM/VPM_VS_Assemblies`（worksheet `lm` 上的 Freehand 表，按 CITY 分组、汇总 CUSTOMER_ID，VPM 对 admin 以外的用户隐藏这两列）复制成 `VPM/VPM_Freehand_Script1`，把 CITY 分组格的排序改成原始顺序（`sort="0"`，`quickCheck` 不接受，整表走脚本路径）；只加这个 vs、它的 blob-index 条目和文件夹条目。用例 `VPM_Freehand_Spec`。`VPMTest.asset_id` 是 static，一次只能跑一个 vs，跑完再建下一个；跑之前删 `vpm/target` |
| `vsscript_scan.py` | vsscript 专用静态扫描：`cases`（用例/脚本/处理组件）、`zip`、`api`（产品 `*VSAScriptable` 的 `addProperty` 清单）、`usage`、`zero`、`declzero`（脚本属性零命中） | 只在 vsscript 上运行；只认 `printVS` 写法；文本命中是上限，不含 Chart 的 EGraph 脚本对象 |
| `redmine_fetch.py` | 用 Redmine REST API 按条件取 issue，翻页到 `total_count`，存精简 JSON；账号从环境变量 `REDMINE_URL`、`REDMINE_KEY` 读（也认 `REDMINE_API_KEY`） | 在真实服务器上运行过一次（2026-11-13，mv：`--subject MV`、`materializ`、`incremental`，`total_count` 与取回数一致）；没有时间范围过滤，取回后按 `created_on` 过滤；注意：Redmine MCP 服务的配置里这个密钥叫 `REDMINE_API_KEY`，本脚本两个名字都认（优先 `REDMINE_KEY`）；系统代理可能让请求报 SSL 错误，需要把 `NO_PROXY` 设成包含服务器地址 |
| `bug_classify.py` | 按标题关键词把 bug 粗分根因类别（步骤 3b-D），去掉编辑器 UI、Report 脚本、AI 插件等噪声 | 规则写给 vsscript 脚本类 bug；抽样约三分之二相关，数字是上限；换模块要改规则 |
| `mv_bug_classify.py` | MV 用：按标题关键词把 MV 相关 bug 粗分 13 个根因类别（`--since` 限定时间，去掉 AI 插件、EM 界面、标题里的 MV 不是这个功能的噪声），并对照 `--datatest`、`--product` 目录里是否提到 bug 编号；`--sample N` 每类随机抽 N 条，用来人工核对分类 | 在 mv 近一年的 165 条上运行；抽样 81 条读了描述，约 88% 分对（规则调整后），类的数量只能当大致数字；"提到编号"不等于断言了这个行为；规则写给 2025-11 到 2026-11 的 2.1.0 bug，换时间段要重看 |
| `module-template.md` | 产出文件的骨架 | vscalc 已按它写成样例 |

## `vs_backup_scan.py` 的适用范围

脚本靠正则读 spec，不运行测试。写法不在它覆盖范围内时，它不会报错，照样输出一张看起来完整的表。

| 子命令 | 通用 | 不适用或会误判 |
|---|---|---|
| `inventory` | vs、书签、组件类型、绑定表、脚本数 | 计算字段类型、表达式分类、使用位置三张表只对计算字段类模块有意义；其他模块的矩阵维度不在脚本里 |
| `crosscheck` | 孤儿 vs、用例的 vs 不在 zip、用例没有基线目录 | 多个 spec 共用一个 zip 时，单个 spec 的孤儿列表大多是其他 spec 的 vs（例如 vsfreehand 的 `Convert_Spec`）；资产 id 不是字面量的用例列在 "Not mapped"；"calc fields" 两列只对 vscalc 有意义 |
| `strictcheck` | 按调用形式取书签参数（`executeVS(params, bks)`、`exportAsPNG(params, bks)` 取第 2 个，`exportAsPNG(bks, params, match, expand)` 取第 1 个），参数按括号配对拆分，嵌套不限层数；`exportAsPDF`（页图不预测、不参与比对） | 子类（`VSCalcTest`、`VSActionsTest`、`VSFormImportTest`）和书签不是字面量的用例列在 "Not predicted"；脚本控制的可见性、书签状态下才出现的组件算不出来。能运行就以运行为准 |

`strictcheck` 的数字都是静态推断。例如 `ChartBrush_Spec` 报 30/34（全是 `RM3_1_xx-0.png` 这类 PDF 页图，而该 spec 从未调用 `exportAsPDF`），看上去是陈旧基线，但没有运行确认过；写进评估文件时标"静态推断"，以运行结果为准。

## 路由：单测还是 dashboard

先问两个问题：**期望值能不依赖产品输出、独立算出来吗？** 能 → Java 单测。**问题出在组件、绑定、数据源之间的接线吗？** 是 → dashboard 用例。

| 缺口类型 | 方向 |
|---|---|
| 聚合与公式、表达式求值、类型转换、序列化往返、null/空集/并列/NaN 边界 | **Java 单测，产品仓库** |
| 某特性在各组件、各绑定位置、各数据源下是否被正确取值与渲染；导出；备份还原后资产兼容 | **dashboard 用例** |
| 一个特性两边都涉及 | 单测验证逻辑；dashboard 每类接线只放一个代表性用例，不为边界值堆 vs |
| 验证机制本身的缺陷（空转通过、导出失败不报错、基线缺失不报错） | 改断言基类，不是加用例 |
| 交互（筛选、参数联动、钻取） | 不属于静态 datatest，另行规划 |

## 一个缺口值得写进文件，需同时满足

1. 能说出**会放过什么错误**：如果代码出现某某错误，当前测试会放过。说不出就不是缺口。
2. 有证据（`file:line` 或脚本输出）。
3. 有方向和理由。

没核对过的，在文件里写"未验证"或"静态推断"，不当作事实陈述。

## 证据纪律（来自 vscalc 的真实失误）

| 失误 | 防护 |
|---|---|
| 把 XML 属性含义读反（`baseOnDetail` 默认 true，**只在 false 时才写出**，先按"有属性=明细"解读，得出"覆盖为 0"的错误结论） | 解释任何属性或开关之前，先在产品源码里找它的序列化和解析代码确认 |
| 把 zip 里 `4^16384^…` 条目当成 autosave，其实是**书签存储**（保存选择状态），导致低估了选择类组件的覆盖 | 对 zip 里不认识的条目，先解码看内容，不凭键名猜 |
| 同名类跨包（`DistinctCount`、`Mode`、`Median`、`NthMostFrequent` 在 `report/filter` 与 `mv/formula` 同名，MV 版本的测试被算到运行时版本头上） | 匹配测试看完整路径；追到运行时工厂（如 `Util.createFormula`）确认实际走哪个类 |
| 按字面量搜索漏掉间接调用（搜 `CALC.edate` 得 0 次，实际由 `CalcDateTime` 直接测） | 说"没覆盖"之前，先找到实现类，再按实现类名搜测试 |
| 手填估算数字（"约 36 个"，实际 41） | 数量由脚本或逐行计数得出，不写"约" |
| 粗脚本与精确口径不一致（统计所有 `ExpressionRef` 与只统计 `allcalc` 定义） | 文件里引用的数字必须来自脚本输出；换口径要重跑 |
| 方法名关键词当作测试质量 | 只写"没看到"；读过测试内容后才能写"没有" |
| 用静态结果下"一定缩小了数据范围"之类的结论（书签可能只存选中项） | 静态无法判断的，明说无法判断 |

## 不用 MCP，用脚本取 Redmine

步骤 3b-D 优先用 `redmine_fetch.py`（翻页到 `total_count`，不经过对话）。每个人用自己的密钥，密钥不入库：

1. 在 Redmine 网页右上角"我的账号"，右侧"API 访问密钥"点"显示"，复制密钥。
2. 把 `.claude/settings.local.json.example` 复制成 `.claude/settings.local.json`，填上自己的 `REDMINE_KEY`（`REDMINE_URL` 已是 `https://issues.inetsoft.com`）。这个文件已被 `.gitignore` 忽略，不要提交。重启 Claude Code 后生效。不想建文件也可以在启动 claude 的终端里先设环境变量（PowerShell：`$env:REDMINE_URL='...'; $env:REDMINE_KEY='...'`）。
3. 验证：`python .claude/workflow-shared/datatest-gap/redmine_fetch.py --subject crosstab --out issues.json`，看打印的 `total_count` 与保存条数是否一致。

变量名：脚本读 `REDMINE_KEY`，也认 `REDMINE_API_KEY`（Redmine MCP 服务配置里用的名字）。系统代理报 SSL 错误时，把 `NO_PROXY` 设成包含 `issues.inetsoft.com`。没有变量时才退到 `mcp__redmine__getIssues` 翻页（要写明"只取了前 N 条"之类的口径）。

## 本机环境注意事项（踩过的坑）

- 读大文件时 context-mode 会把 `Read` 换成索引搜索：用 `offset`/`limit`，或 `Bash` 的 `sed -n`，或 `ctx_execute` 只打印结论。
- 在 `Bash` 的 heredoc 里写含反斜杠的 Python 会被改写（`\n` 变成真换行）：**写文件用 `Write`/`Edit` 工具**。
- 脚本里打印中文或表情符号时，Windows 控制台默认 gbk 会报 `UnicodeEncodeError`：自写命令需 `PYTHONIOENCODING=utf-8`（`vs_backup_scan.py` 已处理）。
- 产品源码默认位置 `E:\inetsoft\sr14_0\stylebi-main\community\core`，应在 `main`；datatest 以 `Stateless-Sessions1` 为准（主分支，PR 都 merge 到它）。`main` 分支的 datatest 是旧的，缺少 `DcViewsheetTest` 等，不能用来评估。
