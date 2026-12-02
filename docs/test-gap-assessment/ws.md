# ws 测试缺口与补充方案

> 模块：`ws`（无 profile，`./mvnw test -pl ws`），spec：`ws/src/test/groovy/inetsoft/test/worksheet/cases/` 下 6 个；多库用例在 `dbmatrix` 模块（`WSMultiDB_Spec`、`WSPair_Spec`、`WSPairDst_Spec`，`./mvnw test -Pdbmatrix -pl dbmatrix`，默认构建不含，只手动运行，何时运行见根目录 README；用例与测试点矩阵见 `dbmatrix/README.md`）。datatest 基线分支：`Stateless-Sessions1`。产品：`main`（2.1.0-SNAPSHOT）。状态更新到 2026-11-30（产品构建 `202611300028`）。

## 1. 结论

- **验证机制：** `WorksheetTest` 已是严格模式（PR #213）：导出失败、少导出、上传失败都会让用例失败。96 个用例（ws 62 个；dbmatrix 34 个，其中成对对照的 4 个按 7 个库展开为 28 次运行）中，除 `InRange_Spec` 和 2 个 `@Ignore`（`clickhouse`、`ws group case check`）外都真正比对数据。查询失败时产品导出的占位表由 `ws_scan.py crosscheck` 检查；`WSPair_Spec` 把下推一侧失败的对标为 failed，两侧都失败的对算作错误。
- **CI：** `test-ws.yml` 只能手动触发、失败不挡合入；Jenkins 没有 ws 阶段；`InRange_Spec` 在 Linux 上整个跳过，所以**表条件里的 date in 在 CI 上是 0 覆盖**。严格模式之后 CI 没有跑过（最后一次 2026-10-13）。
- **执行路径：** 全部用 `LIVE_MODE`，没有 `RUNTIME_MODE`。是否下推由 plan 记录并进入基线：`DataComposition_Spec` 的 9 个用例（G5）、G11 样板、8b 和 G12 样板、方言执行检查；成对对照（`WSPair_Spec`）对每个条件各建一张下推表和一张内存表，逐对比较，只允许白名单里写明 bug 号或数据库规则的差异。
- **各库差异：** 7 个服务器库（Oracle、MySQL、Derby、PostgreSQL、SQL Server、DB2、Informix）上，G11 的 5 类代表场景、`sqlhelper.xml` 声明的操作（方言执行检查）、条件运算 × 列类型（日期、时间戳、TIME、整数、小数、BIGINT、REAL、VARCHAR、CHAR、布尔、夏令时）的下推与内存对照都已覆盖。ClickHouse 只有 G8、G11 样板（`DB/clickhouseSamples`），方言检查和成对对照待扩充测试数据。
- **产品单测：** 28 个类、670 个测试（stylebi PR #8046、#8064，已合并），另在 `SQLBoundTableBuiltinVariableTest` 补 2 个（#8746，已合并），混合类型比较补 6 个类、27 个测试（#9079，已合并，其中 3 个是已知缺陷的 `@Disabled` 用例）；覆盖 lens、unpivot、`RotatedQuery`、排名并列、日期级别与日期条件、数值分段与命名分组、各库日期与统计公式 SQL、上传类型识别与 `CSVLoader`、`CSVInfo`、列类型转换、查询变量按比较列定类型、`XUtil` 与 `PreAssetQuery` 的下推规则，以及内存 join、distinct、集合运算、排序分组、条件对不同 Java 类型的同一个值的处理。写测试发现的 14 个缺陷全部已修（见 7b）。
- **datatest 发现的缺陷：** G8 以来报的 ws 缺陷大多已修，基线和白名单已按修复结果更新（`202611302341`）。未修：#82200（WeekOfYear）、#82547（内存 is null 匹配空串）、#82579（夏令时跳过的一小时）、#82263（内存非等值 join 把 Long 和小数按 long 比）、#82620（内存等值 join 的时间戳键只比到秒）、#82621（单列 distinct 不合并类型不同的相等数值）；#82270（数字、日期列上的 starting with）只在条件对话框里拒绝，已保存的 worksheet 照旧执行，待定；#82382（分组、去重的大小写规则，文档）待定。
- **本机运行：** 最近一次整套重跑是 2026-11-24（产品 `main` `ad63807e37`：64 个用例 58 通过、5 个跳过，只有 `InRange_Spec` 失败，本机无法改系统日期）。之后新增和修改的用例都单独运行过（更新基线一次、不更新两次，全部通过），整套没有重跑。`WSPair_Spec` 一次约 1 小时，可用 `-Dpair.dbs=` 只跑部分库。

**接下来：** 第 8 节的建议顺序中，8b、G12、方言执行检查、成对对照都已完成；stylebi 单测（混合类型比较器）也已完成；剩下 ClickHouse。多库用例已拆到 `dbmatrix` 模块。

## 2. 覆盖情况

**规模：** ws 6 个 spec、62 个用例（`DataComposition` 10、`InRange` 4、`WSAsset` 2、`WSData` 27、`WSOthers` 9、`WSProperty` 10）；dbmatrix 3 个 spec、34 个用例（`WSMultiDB` 30、`WSPair` 3、`WSPairDst` 1（成对对照按库展开共 28 次））。`wsStorage.zip`：97 个 worksheet、4 个 viewsheet、32 个逻辑模型、13 个数据源；`dbmatrix-storage.zip` 是 zip 生成链的输出（176 个 worksheet），`wsStorage.zip` 由它去掉 dbmatrix 专用的 79 个 `DB/` worksheet 得到（`ws_dbmatrix_split.py`）。实际运行范围（去掉 Linux 上跳过的 `InRange_Spec` 和 2 个 `@Ignore`）：ws 47 个 worksheet、578 张可见表；dbmatrix 30 个 worksheet、1922 张，另加成对对照的 49 个 worksheet、3452 张表（`WSPair_Spec` 按库拼接 worksheet 名，`ws_scan.py` 不计入）。下面的覆盖矩阵和统计是评估时的口径（42 个 worksheet、470 张表，不含后来加入运行的 `suquery_execute`、`specialChar`、`DB/setOperation`、`DB/fullOuterJoin`、`DB/statAggregate`、`DB/dateGroup`、`DB/maxRows`、`DB/nonEquiJoin`、`DB/stringCompare`、`DB/stringOps`、`DB/postCondition`、`DB/dateInRolling`、`DB/clickhouseSamples`、`DB/h2Samples`，以及 8b 的 7 个、G12 的 6 个、方言执行检查的 8 个）。

**覆盖矩阵**（CI 范围 470 张可见表，单元格为"表数（worksheet 数）"，来自 `ws_scan.py inventory`）：

| 查询类型 | 表 | 前置条件 | 后置条件 | 排名 | 分组聚合 | 表达式 SQL | 表达式脚本 | 范围列 | 排序 | 去重 | 最大行数 | 变量 | mergeable=false |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| BoundQuery（逻辑模型） | 63 | 10 (7) | 1 (1) | 1 (1) | 13 (10) | 6 (5) | 2 (2) | 7 (6) | 12 (4) | 6 (2) | 0 | 0 | 1 (1) |
| PhysicalBoundQuery | 114 | 28 (15) | 3 (3) | 3 (2) | 24 (12) | 22 (11) | 9 (4) | 9 (6) | 10 (6) | 3 (3) | 6 (2) | 2 (2) | 1 (1) |
| SQLBoundQuery | 91 | 14 (11) | 0 | 2 (2) | 15 (9) | 19 (13) | 12 (7) | 12 (9) | 12 (9) | 8 (4) | 4 (2) | 12 (7) | 3 (3) |
| EmbeddedQuery（含快照） | 40 | 0 | 0 | 0 | 7 (7) | 0 | 9 (8) | 6 (5) | 9 (8) | 0 | 0 | 0 | 0 |
| MirrorQuery | 51 | 8 (5) | 3 (3) | 5 (3) | 16 (11) | 7 (5) | 4 (2) | 9 (7) | 3 (3) | 2 (2) | 0 | 2 (2) | 1 (1) |
| JoinQuery | 65 | 10 (8) | 2 (2) | 0 | 17 (10) | 2 (2) | 2 (2) | 13 (10) | 11 (8) | 1 (1) | 0 | 2 (1) | 0 |
| ConcatenatedQuery | 20 | 1 (1) | 0 | 1 (1) | 2 (1) | 1 (1) | 2 (2) | 3 (2) | 1 (1) | 0 | 0 | 0 | 1 (1) |
| RotatedQuery | 15 | 5 (3) | 0 | 0 | 4 (3) | 0 | 1 (1) | 0 | 1 (1) | 0 | 0 | 1 (1) | 0 |
| UnpivotQuery | 11 | 5 (5) | 0 | 1 (1) | 2 (2) | 0 | 3 (2) | 0 | 1 (1) | 0 | 0 | 3 (2) | 0 |

- 统计只含表类 assembly。变量 25 / 17、命名分组 23 / 22、日期范围 2 / 2（全部 / CI 范围 worksheet 里的个数）不在矩阵里。
- 运算符：inner 27、cross 14、union 10、left 8、minus 6、merge join 5、right 5、intersect 5、full 5、`>` 3、`<` 2、`<=` 2、`<>` 2；`>=` join 在 CI 范围为 0。
- 条件运算符：前置 equal 25、greater 24、one of 18、less 16、null 12、between 8、contains 5、starting with 2、like 1；后置 15；排名 top 9、bottom 4。**表条件里的 date in 在 CI 范围为 0**；另有 4 个 date in 在 `postprocess` 的命名分组和日期范围里，是否被表应用未核实。
- 聚合公式 24 种（Sum 59、Count 13、Max 12，其余 1～2 次）；日期分组 16 个级别；范围列 DateRangeRef 139、NumericRangeRef 18；表达式列 SQL 113、脚本 82。
- 数据源（表数）：Oracle 122、MySQL 41、mvtest 27、DB2 21、Examples/Orders 18、SQL Server 12、Informix 9、sqlite 5、PostgreSQL 5、Access 3、securityTest 3、Derby 2、ClickHouse 0。`Examples/Orders` 是嵌入式 Derby；`Access`、`mvtest`、`securityTest` 是 H2。CI 的 8 个服务器库由 `gcp-db-server-iac` 启动：MySQL 8.0.12、PostgreSQL 11、SQL Server 2017、DB2 10.5、Oracle XE 11g、Informix 14.10、Derby 10.15、ClickHouse 22.1。逻辑模型只落在 Oracle、MySQL、DB2。
- 业务设计表 `docs/ws/Worksheet Auto.xlsx`："ws->表"的行中 176 行对应的表被运行；17 行的 worksheet 不在 zip；13 行的表名在 worksheet 里找不到；1 行是隐藏表。
- 断言：每张可见表导出整表 txt（排序后）比对，没有 PNG；隐藏表（13 张）只经依赖它的可见表间接验证。基线是产品输出生成的回归基线，不是独立答案（本轮新增和更新的基线除外，见 4b-J、第 5 节）。

**功能面差集**（产品能力清单对照 worksheet XML；"全部"是 94 个 worksheet，"CI"是 CI 范围 42 个）：

| 能力 | 全部 / CI 用到 | 零覆盖项 |
|---|---|---|
| 表 assembly 类（15） | 11 | `Cube`、`Data`、`QueryBound`、`Tabular`：0 / 0；能否由用户创建未核实 |
| 非表 assembly 类（8） | 5 | `MirrorDateRangeAssembly`、`DefaultConditionAssembly`、`MirrorConditionAssembly`：0 / 0 |
| 日期分组级别（21） | 16 | `week of month`、`day of year`：0 / 0（am/pm、millisecond、am/pm of day 不被 `DateRangeRef` 支持，不算） |
| 聚合公式（27） | 24 | `SumSQ`、`SumWT`、`Aggregate`：内部构件，用户选不到，由 `AggregateFormulaStatSqlTest` 间接覆盖 |
| join / 并集运算（14） | 13 | `>=` join：全部 1 / CI 0 |
| 相对日期条件（`DateCondition` 子类 13） | XML 里 Year 3 / 3、Quarter 2 / 2 | 其余靠 `InRange_Spec` 的变量传入，按名字看几乎全覆盖，该 spec 在 CI 跳过 |
| 条件运算（15） | date in 全部 3 / CI 0；like 1、starting with 2 | `pseudo`、`correlated`：0 / 0 |
| 变量样式（6） | 5 | `DATE_COMBOBOX`：0 / 0 |
| 变量数据类型（13） | CI 5：string 18、boolean 2、timeInstant 3、date 3、time 1 | float、decimal、char、byte、short、long：0；double、integer 只在 CI 外 |
| 列引用 | ExpressionRef 225 / 196、DateRangeRef 148 / 140、NumericRangeRef 18 / 18 | `NamedRangeRef`：0 / 0 |
| 配置项 | `join.table.maxrows`、`crossJoin.maxCellCount` 已设置 | 未设置：`asset.sample.maxrows`、`formula.avg.keep.type`、`query.cache.data`、`asset.date.conditions`、`jdbc.query.filter` |
| 上传 | delimited 文本、xls、xlsx | xlsb 拒绝提示、文件大小与行列上限提示无用例（固定宽度文本不是上传功能，见 4b-G） |

spec 里设置的上传 `fileType` 不起作用：类型由 `TextUtil.detectType` 按文件内容判断。

**SQL 下推分支清单（3b-C）**

入口 `PreAssetQuery.isQueryMergeable`（`:2992`）→ `isQueryMergeable0`（`:3035`）：数据源、作为子查询的 SQL、where、group by、having、order by、select、ranking，任一步不通过就整体退回内存。规则已由产品单测覆盖（`PreAssetQuery*MergeableTest` 5 个类 216 个测试、`XUtilQueryMergeableTest`，见 4b-A）。下表"状态"是 CI 资产会不会走到该分支：有 / 部分 / 无 / 未验证（未核对资产）。

| 阶段 | 分支 | 结果 | CI 资产 | 状态 |
|---|---|---|---|---|
| 数据源 | `EmbeddedQuery`、`DataQuery`、`CubeQuery` | 恒不可合并 | 嵌入表 40 张（含快照 20） | 有 |
| 数据源 | `AssetQuery.java:890`：用户关闭合并，或含运行时 MV | 不可合并 | `mergeable=false` 7 张 | 有 |
| 数据源 | `BoundQuery.java:285`：SQL 表走父类，其余用 `XUtil.isQueryMergeable`；`PhysicalBoundQuery`、`LMBoundQuery` 恒为 true | 默认可合并 | 物理表 114、逻辑模型 63 | 未验证 |
| 数据源 | `MirrorQuery.java:311`：子查询可合并、库支持 `MIRROR_TABLE`、`FROM_SUBQUERY`、`MAXROWS` | 因库而异 | 镜像表 51 | 未验证 |
| 数据源 | `JoinQuery.java:154`：`FROM_SUBQUERY`、`MAXROWS`、`FULL_OUTERJOIN`、`join.table.maxrows`、子查询可合并、同一数据源 | 因库和配置而异 | join 65、full join 5 | 部分 |
| 数据源 | `ConcatenatedQuery.java:319`：union / intersect / minus 需库支持 | 因库而异 | union 10、intersect 5、minus 6 | 未验证 |
| 子查询 | `:3042`：作为子查询且 SQL 不可合并 | 不可合并 | `mergeable=false` 的表被引用时 | 未验证 |
| where | `:3112`、`:3143`：条件列或值不可合并 | 不可合并 | 前置条件表 90 张 | 未验证 |
| where | `:3118`：mongo 的 `ONE_OF` | 不可合并 | 无 mongo | 无 |
| where | `:3124`：相对日期条件 | 可合并 | 表上 date in 为 0 | 无 |
| where | `:3128`：条件不是 `Condition` | 不可合并 | — | 未验证 |
| where | `:3156`-`:3185`：子查询值（数据源不同、子查询不可合并、库不支持 `CONDITION_SUBQUERY`） | 不可合并 | 3 个 worksheet | 部分 |
| group by / having | `:3293`：交叉表聚合 | 不可合并 | 只在 viewsheet 路径 | 无 |
| group by / having | `:3306`、`:3373`：排名带 Group Others、嵌套分组排名、按另一引用排名 | 不可合并 | 排名表 13 | 未验证 |
| group by / having | `:3319`：distinct + 子表 + 列数不等于分组加聚合 | 不可合并 | distinct 表 21 | 未验证 |
| group by / having | `:3414`：时间序列分组 | 不可合并 | — | 未验证 |
| group by / having | `:3485`：命名分组的分组 | 不可合并 | 命名分组 22 个 worksheet | 未验证 |
| group by / having | `:3440`、`:3453`：表达式分组、日期分组函数 | 因库而异 | 日期分组 16 个级别 | 部分 |
| group by / having | `:3351`：需要非分组列 | 改在内存 | — | 未验证 |
| 聚合公式 | `:3498`：百分比 | 不可合并 | 只在 viewsheet | 无 |
| 聚合公式 | `:3516`-`:3524`：MODE、FIRST、LAST、PRODUCT、CONCAT、NTH_*、PTH_PERCENTILE | 不下推 | First 8、Last 2、其余各 1 | 部分 |
| 聚合公式 | `:3529`：MEDIAN | 因库而异 | 1 | 部分 |
| 聚合公式 | `:3534`：Derby 整数列 AVG | 不可合并 | — | 未验证 |
| 聚合公式 | `:3541`：其余按 `supportsOperation` | 因库而异 | — | 未验证 |
| order by | `:3621`：H2 分组输出无序 | 不可合并 | H2 本地库 | 部分 |
| order by | `:3628`、`:3653`：distinct + order by、聚合列 order by | 因库而异 | — | 未验证 |
| order by | `:3641`：FIRST / LAST 加排序 | 不可合并 | — | 未验证 |
| order by | `:3690`：隐藏列上的无括号函数关键字（#78489） | 不可合并 | 无 | 无 |
| select | `:1624`：没有可见列 | 不可合并 | — | 未验证 |
| select | `:1644`：列类型不可合并 | 不可合并 | — | 未验证 |
| select | `:1652`：脚本表达式列 | 不可合并 | 82 | 有 |
| select | `:1664`-`:1675`：范围列按库 `isMergeable()` | 因库而异 | DateRangeRef 139、NumericRangeRef 18 | 部分 |
| select | `:1715`：SQL 表达式引用 `parameter.` | 不可合并 | — | 未验证 |
| select | `:1723`：`field['…']` 引用的列不可合并 | 不可合并 | — | 未验证 |
| ranking | `:3710`：有排名条件 | 排名总在内存 | 13 | 有 |

合计 35 个分支：有 4、部分 7、无 5、未验证 19。资产上覆盖的主要是"恒不可合并"的路径；因库而异的判断资产会不会走到基本没有核对（G5、G11）。

**各库 SQL 支持矩阵**（`sqlhelper.xml` 加 `MySQLHelper`、`SQLServerHelper`、`DerbyHelper` 的覆盖；✓ 表示没有被列为不支持）：

| 能力 | Oracle | MySQL | SQL Server | DB2 | Informix | PostgreSQL | Derby | ClickHouse | H2 |
|---|---|---|---|---|---|---|---|---|---|
| union 下推 | ✓ | ✓（> 4.1） | ✓ | ✓ | ✗ | ✓ | ✗ | ✓ | ✓ |
| intersect、minus 下推 | ✓ | ✗ | ✗ | ✓（列名需一致） | ✗ | ✓ | ✗ | ✓ | ✓ |
| full outer join | ✓ | ✗ | ✓ | ✓ | ✓ | ✓ | ✗ | ✓ | ✗ |
| maxrows | ✓ | ✓（WHERE 子查询除外） | ✓ | ✓ | ✗ | ✓ | ✓（WHERE 子查询除外） | ✗ | ✗ |
| FROM 子查询 | ✓ | ✓ | ✓ | ✓ | ✗ | ✓ | ✓ | ✓ | ✓ |
| 表达式 group by | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗（`expgrp` 时除外） | ✓ | ✓ |
| 表达式列 group by | ✓ | ✓ | ✓ | ✓ | ✗ | ✓ | ✓ | ✓ | ✓ |
| 聚合列、隐藏列 order by | ✓ | ✓ | ✓ | ✓ | ✗ | ✓ | ✓ | ✓ | ✓ |
| 多个 distinct | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✓ | ✓ |
| correlation、covariance | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ |
| stddev、var 函数名 | ✓ | ✓ | ✓ | – | – | – | – | – | – |
| correl、covar 函数名 | ✓ | – | – | ✓ | – | – | – | – | – |
| 日期函数个数（0 = 全在内存） | 22 | 25 | 22 | 30 | 9 | 24 | 9 | 0 | 0 |

- `day of year`、`week of month` 在任何库都只在内存算，没有跨库差异。Informix、Derby 缺 week、hour、minute、second 等级别。
- `week` 在一周起始日不是周日且设置了 `user.locale.weekGrouping` 时不下推。

**现有覆盖（CI 范围，场景 × 库，表数）：**
- 集合运算：union 在 Oracle 5、DB2 1、H2 4；intersect 只在 H2 3；minus 在 Oracle 2、PostgreSQL 1、H2 3。MySQL、SQL Server 的 union 为 0；不下推的库上 intersect、minus 的内存回退为 0。
- full outer join：Oracle 2、SQL Server 1；MySQL 1、H2 2（内存回退）；其余为 0。
- 统计聚合：MySQL 1、Derby 1、H2 2；Oracle、SQL Server 为 0。
- 日期分组：MySQL 15、DB2 4、Oracle 3、Derby 1、H2 4、sqlite 2；SQL Server、PostgreSQL、Informix 为 0。
- max rows：Oracle 3、MySQL 1、Derby 6；其余为 0。
- distinct：Oracle 12、MySQL 5、Derby 1、H2 1；其余为 0。
- 规模（含派生表和隐藏表）：Oracle 166、MySQL 79、H2 68、Derby 30、DB2 29、SQL Server 17、Informix 11、PostgreSQL 8、sqlite 6、嵌入表 89、ClickHouse 0。

**G11 代表场景（同一场景在不同库走不同路径的才值得跨库跑）：**
1. 集合运算：全部下推（Oracle、PostgreSQL）、只有 union 下推（MySQL、SQL Server）、都不下推（Informix、Derby）各取 union 和 minus。**样板已做**（见下）。
2. full outer join：内存回退（MySQL、Derby、H2）对下推（Oracle、SQL Server、DB2、PostgreSQL）。**样板已做**（见下）。
3. 统计聚合：有函数名（Oracle、MySQL、SQL Server）对没有（DB2、PostgreSQL 等）。**样板已做**（见下）。
4. 日期分组：补 SQL Server、PostgreSQL；Informix、Derby、ClickHouse、H2 各取一个。**样板已做**（见下；ClickHouse 另做在 `DB/clickhouseSamples`；H2 在 `DB/h2Samples`（`WSMultiDB_Spec.h2Samples`，数据源 Access，H2 自带的 ORDERS 120 行、CUSTOMERS 20 行，不是服务器库的数据）：`sqlhelper.xml` 没有声明 h2 的日期函数，分组在内存做，结果等于内存定义；maxrows 对 h2 不支持，排序和限行在内存做，与 join 时每次结果相同；各表与 JDBC 读出的数据独立计算一致。Informix 走 worksheet 能读；只是直接用 JDBC 读结果集会报 `NoClassDefFoundError: org/bson/BSONObject`：驱动 `jdbc-4.50.7.1.jar` 引用 MongoDB 的 BSON 库，插件包和 datatest 类路径都没有带）。
5. max rows：支持的库对 Informix、ClickHouse、H2。**样板已做**（见下；ClickHouse 另做在 `DB/clickhouseSamples`，H2 在 `DB/h2Samples`，见上一项）。

**G11 样板（`WSMultiDB_Spec.setOperation`（dbmatrix）、`fullOuterJoin`、`statAggregate`、`dateGroup`、`maxRows`，worksheet `DB/setOperation`、`DB/fullOuterJoin`、`DB/statAggregate`、`DB/dateGroup`、`DB/maxRows`）：** 覆盖 Oracle、PostgreSQL、MySQL、SQL Server、Derby、Informix，统计聚合、日期分组、max rows 另含 DB2，每库一组表，打开 `exportMergePlan`。用例按 SQL 语义里容易做错的地方设计，不只照产品现有的处理：
- 集合运算，CUSTOMERS：A（STATE 属于 NJ、NY、CA，14 行）、B（NY、TX，8 行），union 去重 18 行，minus 10 行。
- 集合运算，只选 PRODUCTS.DESCRIPTION：两边各有 3 个 NULL 行。集合运算把 NULL 视为相同、结果去重，所以 union 只有 1 个 NULL 行（5 行），minus 里 NULL 被减掉（2 行）。
- full outer join，PRODUCTS 中 PA（类别 1、3）对 PB（类别 1、2）：按 DESCRIPTION 连接时 NULL 不与 NULL 匹配，产品 1、15、16 都在未匹配侧（14 行）；按 CATEGORY_ID 连接、只有 CATEGORY_ID 一列时，有 36 行完全相同的 `(1, 1)`，用 UNION 模拟 full join 会把它们去重（42 行）；对补 NULL 的一侧加 `PRODUCT_ID is null`，条件必须在连接之后生效（5 行）。
- 统计聚合，ORDERS 挑 16 个订单按 CUSTOMER_ID 分组，对 DISCOUNT 求 Sum、Average、Count、DistinctCount、Min、Max、样本和总体的方差与标准差、Covariance、Correlation（第二列 EMPLOYEE_ID）、Median、Mode。分组按边界拼出：只有 1 个值、全是 NULL、NULL 加 1 个值、NULL 加重复值、偶数个值且 EMPLOYEE_ID 恒定。结果：NULL 都被跳过（Average 除以非 NULL 个数，全 NULL 组 Count 为 0、Sum 和 Average 为 NULL），含 NULL 的数据对不进协方差和相关系数，1 对数据或一列恒定时 Correlation 为 NULL。样本方差、标准差在只有 1 个值时为 0 而不是 SQL 标准的 NULL，是 #80342 定下的约定（下推、MV、内存一致）；该修复当时只在 H2 上实测，这次在 5 个库上都得到 0。每库 4 张表：`basic`、`var`、`corr` 的聚合在 SQL 里做（方差、相关系数在没有原生函数的库上拆成 SQL 子聚合），`mem` 加了 Median、Mode，整组在内存算，两条路径结果相同。同一列的第二个聚合按 composer 的做法用表达式列 `DISCOUNT_<n>` = `field['DISCOUNT']`。统计聚合另含 DB2，并对所有库加了 Average(EMPLOYEE_ID)：Average 的 SQL 是不带转换的 `AVG(col)`，DB2、SQL Server（int）、Derby（INTEGER）对整数列的 AVG 返回整数，DB2 上客户 7 得到 1（应为 9/7 = 1.2857，内存路径正确）；同根因的 #76921 已以"暂不修复"拒绝，本例基线保留当前结果。数据避开了第 4 位小数正好是 5 的值（导出保留 4 位，SQL 与内存最后一位的差异会让中点舍入方向不同）。
- 日期分组，6 个库（含 DB2）各挑 15 个跨年附近的日期（不同星期几的 1 月 1 日、12 月最后几天、闰日），按 WeekOfYear、DayOfWeek、Week、Quarter 加 ORDER_ID 分组；`NoSQL` 表改对脚本表达式副本 `ORDER_DATE_JS` = `field['ORDER_DATE']` 分组，同一份数据上日期部分在内存算。DayOfWeek、Week、Quarter 在 SQL 和内存、各库之间都一致且正确，但这是在测试库的美式会话设置下：各库原生函数本身不同（PostgreSQL、Informix 周日为 0，产品 +1 换算；MySQL、DB2 固定周日为 1），Oracle 的 `to_char(d,'D')` 随 NLS_TERRITORY、SQL Server 的 `datepart(dw)` 随 `@@DATEFIRST` 变化（测试库为 AMERICA、7；实测改成 GERMANY、`SET DATEFIRST 1` 后 2005-01-01 为 6、所在周从周一 2004-12-27 起），而内存按 `week.start`（默认周日），所以非美式设置的 Oracle、SQL Server 上 DayOfWeek、Week 也会与内存不一致；EM 的 Week Start Day（Time Settings，组织级 `week.start`）设为周一时：Week 不再下推（Bug #1126 的处理），与内存一致；WeekOfYear 仍下推且 SQL 不跟随，内存改按周一，不一致的日期更多（#82200 里有对照）。datatest 里要在 `initWS` 之后用 `SreeEnv.setProperty('week.start', ..., true)` 设组织级属性并 `Tool.clearWeekStartCache()`，`initHome` 的属性和全局属性对组织上下文不起作用（未做成用例）。WeekOfYear 在内存里 6 个库一致（周日分界，1 月 1 日所在周为第 1 周，12 月底与次年 1 月 1 日同周的几天为第 1 周），下推的 SQL 在同一库同一数据上与内存不同，所以不只是各库函数的差异，而是同一 worksheet 的结果随执行路径变化（`Tool.getFirstDayOfWeek` 注释写明要与下推的周表达式一致），已报 **#82200**（[Dev feedback needed]）；MySQL、SQL Server、DB2 把这几天算成 53；PostgreSQL 用 ISO 周（2004-12-27、2005-01-01 为 53，2005-01-04、01-08 为 1）；Oracle 的 `WW` 从 1 月 1 日起每 7 天一周，第一个周日之后的大多数日期少 1（如 2004-02-29 为 9）。基线保留当前结果。加不能下推的聚合不会让日期部分改在内存算（日期表达式仍在 SELECT 里），表上的 `mergeable="false"` 也不影响查询，所以用脚本表达式副本走内存。MySQL 的 `week()+1` 在 1 月 1 日是周日的年份会多 1，现有数据（2002～2005）没有这种年份。
- max rows，6 个库（含 DB2）在 ORDERS 上建设了最大行数的表，按与物理顺序相反的方向排序，顶层导出并与 CUSTOMERS inner join（这时表的 SQL 成为子查询，被各库的限行写法包住：Oracle `rownum`、MySQL 和 PostgreSQL `limit`、SQL Server `top`、DB2 和 Derby `fetch first`）：ORDER_ID 降序取 5、去重后的 CUSTOMER_ID 降序取 5、按客户计数并按客户降序排序取 3，以及加了不能下推的 Mode、在内存分组的表（取 3，分组升序，客户 1、2、3）。42 张表在各库的顶层和子查询中都正确，派生表里的 ORDER BY 在外层限行时没有丢。没有排序、带最大行数的分组表不在用例里：SQL 只有 GROUP BY 没有 ORDER BY，保留哪些分组由数据库决定（Oracle 1、25、30，MySQL 20、26、33，PostgreSQL 1、4、35，Derby、SQL Server、DB2 1、2、3，内存为 1、2、3），即 #80446 记录的已知限制，结果随执行计划变化，不适合存基线。
- 下推：集合运算 union、minus 在 Oracle、PostgreSQL 都下推，MySQL、SQL Server 只下推 union，Derby 都不下推；full outer join 在 Oracle、PostgreSQL、SQL Server 下推，MySQL、Derby 不下推（含 `joinCond` 的条件）。与 SQLHelper 的支持矩阵一致；统计聚合的 group by 在 6 个库都下推，`mem` 表不下推（Oracle 有 MEDIAN，所以 mem 表靠 Mode 留在内存）；日期分组在 Derby 上 WeekOfYear、DayOfWeek、Week 不下推。
- 期望值独立得到：各库 CUSTOMERS、PRODUCTS 数据相同（JDBC 逐行核对过），用 JDBC 取原始行，在脚本里按上述 SQL 语义算出集合运算、full join、统计聚合共 99 张表，与导出逐行一致（统计聚合除 1 个值的样本方差按 #80342 取 0、DB2 整数 Average 截断外全部一致）；日期分组按 Java 周规则逐日核对（一次性核对，未纳入测试）。worksheet 由 `.claude/workflow-shared/datatest-gap/ws_g11_gen.py` 生成 XML 加入 zip（重新运行结果相同），产品能正常打开执行。
- Informix：期望值不能直接用 JDBC 读（缺 `org.bson`），改为与其他库对照：除 DB2 的整数 Average 外，各表结果与另外 5 个库逐行一致，说明数据相同、结果正确。下推：集合运算、full join 都不下推；统计聚合的 group by 下推；日期分组 Quarter、DayOfWeek 下推，Week、WeekOfYear 在内存算（与 Derby 相同）。max rows：Informix 不支持 SQL 限行，单独的表由 JDBC `setMaxRows` 截断，结果正确；但 join 在内存做时，两边子查询在线程池里同时执行、共用一个变量表，一边放进的 `HINT_MAX_ROWS` 会被另一边用到或删掉，同一个 join 先后得到 35、0 行（应为 5 行，#82290）；修复后三张 join 表已放回样板，结果与其他库一致。
- 没覆盖：大小写（内存默认不区分，Oracle、PostgreSQL、DB2、Derby 区分）、Oracle 把空串当 NULL、CHAR 补空格比较，现有数据没有这些值，归 G8；ClickHouse 见 `DB/clickhouseSamples`；DB2 的集合运算、full join 未做。#80342 记录的 DB2 `getExpressionSub` 除以 n*n 只在 MV 转换（`NamedGroupTransformer`、`SelectionUpTransformer` 创建的 `CompositeAggregateRef`）里走到，ws 碰不到，归 mv 模块。

**LIVE 模式的边界**（只用 `LIVE_MODE`，G6 暂缓）：
- 输入：每个明细表最多 `asset.sample.maxrows` = 50000 行；RUNTIME 没有这一项。
- 输出：最多 `query.preview.maxrow` = 5000 行；RUNTIME 用 `query.runtime.maxrow`（默认不限）。被截断的基线：`property_crossJoin.maxCellCount` 的 `TestData`、`Query1`，以及 `specialChar` 的 7 个。
- 其他差异：聚合与后置条件的使用、行数上限来源、公共列选择、SQL 表达式失败的处理、超时（设计时 2 分钟，运行时 20 分钟）。

**G5 是否下推的断言：** `WorksheetTest.exportMergePlan = true` 时，每张导出的表另写 `<表名>.plan.txt`：`mergeable`（`isQueryMergeable(false)`）、`source`（`isSourceMergeable()`），来源可合并时再写 where、group by、having、sort、select、ranking 各步。每项判断都在表的克隆上新建查询（`createAssetQuery(t, mode, box, false, -1L, true, false)`），不影响导出的数据。来源不可合并时各步都返回 false，所以不写。某一步为 false 表示这一步没有全部下推，能下推的部分仍进 SQL（`merge CM2` 的 `CM2_3`：3 条前置条件里 SQL 表达式列和普通列的 2 条在 WHERE 里，脚本表达式列的 1 条在内存）。LIVE 与 RUNTIME 的判断结果相同。生成的 SQL 文本没有纳入基线。

**判断与实际执行一致：** 对 142 张表按 sandbox 的方式执行查询并读出实际发给数据库的 SQL（一次性核对，未纳入测试）：执行后的判断与 plan 基线全部一致；判断为可合并的表，前置条件、分组、distinct、排序都出现在 SQL 里；判断为不可合并的部分都不在 SQL 里，组合表不可合并时没有合并后的 SQL。datatest 里产品的 SQL 日志不可用（slf4j-api 1.7 与 logback 1.5 不兼容，日志为空实现）。

已在 `checkMergeable CM1`、`CM2` 打开（30 张表）。设计矩阵 `docs/ws/DataCompostion_matrix.xls` 的 `CheckMergeable_TestCaseList` 规划了约 108 个"不可合并"用例（`CM1_1`～`CM1_64`、`CM2_1`～`CM2_44`），资产实现了其中 20 个：

| 结论 | 表 |
|---|---|
| 与设计一致（不可合并，原因相符） | `CM1`（设计 `CM1_4`）、`CM1_7`、`CM1_9`、`CM1_19`（Informix）、`CM1_29`、`CM1_55`（DB2）、`CM1_61`；`CM2_2`（where）、`CM2_8`（where）、`CM2_10`、`CM2_11`、`CM2_15`（group by）、`CM2_20`（having）、`CM2_30`、`CM2_44`（select，Informix） |
| 资产没复现设计场景，按实际（可合并）记录 | `CM1_6`（设计是 FreeformSQL，资产是普通结构化 SQL）、`CM1_32`～`CM1_35`（设计是 Access；名为 Access 的数据源是 H2，产品按 JDBC 地址和驱动判断为 H2，支持集合运算下推）。以后若改资产复现设计场景，这 5 个 plan 基线会按预期变为不可合并，不是回归 |

另 10 张辅助表（底表、嵌入表、外部表）没有设计预期，按实际记录。

`merge CM1`～`CM8`（112 张表）也已打开。设计 `Merge_Rule`、`Merge_TestCaseList` 描述的是可合并时如何合并进 SQL，只有个别用例写明某一步不可合并。结果：109 张整体可合并；`merge CM2` 的 `CM2_3`（条件不可合并，where 为 false）、`CM2_5`（分组不可合并，group by、having 为 false）、`CM2_2`（select 为 false）。

**期望值的来源：**
- 来自设计、先于结果：用例表的整体是否可合并；`checkMergeable` 设计写明的不可合并原因；merge 系列"默认可合并"和 `CM2_3`、`CM2_5` 的例外。
- 看到结果后对照设计核对：`merge CM2_2`（设计是可见的 SQL 表达式列；表里还有可见的 JS 表达式列 `js_M2_08`，按 `CheckMergeable_Rule` 2.5 与 Pre1 第 3 条 select 不可合并）；各表在主要原因之外的步骤值（如 `checkMergeable CM2_2` 的 select 也为 false）。
- 按实际记录：`CM1_6`、`CM1_32`～`CM1_35`（资产没复现设计场景）和 10 张辅助表。

把一行期望改错用例会失败。

## 3. 缺口与方向

| # | 缺口 | 会放过什么错误 | 方向与状态 | 优先级 |
|---|---|---|---|---|
| G1 | 基类吞异常、只比实际导出的文件 | 打不开、查询异常、上传失败照样通过 | **已完成**（严格模式，#213）；查询失败的占位表仍会被当成结果导出，待修（第 6 节） | 高 |
| G2 | `WSBuildServer_Spec` 的 40 个 worksheet 不在 zip | 302 个基线代表的场景未验证 | **已完成**：spec 与基线已删除（#213） | 高 |
| G3 | 上传用例假通过；上传无单测 | 列类型识别、分隔符、表头、unpivot 出错 | **已完成**：假通过已修（#213）；`TextUtilTypeDetectionTest`、`CSVLoaderRulesTest`、`CSVInfoDetectionTest`；上传服务不加单测（4b-G） | 高 |
| G4 | 表上的 date in 在 CI 为 0（`InRange_Spec` 只能在保存了管理员凭据的 Windows 上改系统时间运行） | 相对日期范围算错 | 单测已补（`DateConditionBuiltinTest`、`DateConditionRelativeRangesTest`）；dashboard 等产品支持注入参考日期 | 高 |
| G5 | 不记录是否下推 | 本应下推的退回内存；两条路径结果不一致 | 规则单测已补（4b-A）；基类已能记录（`exportMergePlan`），`DataComposition_Spec` 的 `checkMergeable`、`merge` 9 个用例已断言（第 2 节），G11、8b、G12 样板、方言执行检查、成对对照也记录；`WSOthers_Spec`、`WSProperty_Spec`、`WSAsset_Spec` 和 `WSData_Spec` 的早期用例未打开 | 中 |
| G6 | 只用 `LIVE_MODE` | 只在运行时出现的错误 | **暂缓** | 低 |
| G7 | lens 取值 | 结果行、表头、null 处理出错 | 单测已补（4b-A）；未做 unpivot 后聚合、MV | 高 |
| G8 | 薄弱格子：`>=` join、表上 date in、LIKE 1、starting with 2、Rotated/Unpivot/Concatenated 的后置条件、ClickHouse | 这些组合的接线出错；下推与内存规则不同 | **基本完成**（第 5 节）：5 组样板已做（#82263、#82264、#82270、#82271、#82290、#82304～#82307）；ClickHouse 另做在 `DB/clickhouseSamples` | 中 |
| G9 | 49 个 worksheet 没有用例运行 | 准备了却没验证的场景 | **已核对**（第 5 节）：只有 `suquery_execute` 的测试点没覆盖，已补 `WSData_Spec.queryVariableTypes`；其余资产保留不删 | 低 |
| G10 | 3 个陈旧基线 | 误以为被验证 | **已完成**：已删除（#213） | 低 |
| G11 | 各库 SQL 差异未区分 | 某个库上生成错误或不支持的 SQL | 生成层单测已补（`DateRangeRefDialectTest`、`AggregateFormulaStatSqlTest`、`SQLHelperOperationSupportTest`，只有 Derby 真正执行）；dashboard 按"场景 × 库"对照：5 类样板已做（Oracle、PostgreSQL、MySQL、SQL Server、Derby、Informix，统计聚合、日期分组、max rows 含 DB2；`WSMultiDB_Spec.setOperation`（dbmatrix）、`fullOuterJoin`、`statAggregate`、`dateGroup`、`maxRows`）；发现 WeekOfYear 下推与内存不一致（已报 #82200，待开发反馈）、DB2 整数 Average 截断（同 #76921，不再报）；其他库和场景待定 | 中 |
| G12 | 功能面零覆盖（见第 2 节"功能面差集"） | 这些能力出错无人发现 | **已核对并补样板**（第 5 节）：用户能建的 4 类补了下推与内存成对的样板；其余不在 ws 范围或产品已不支持 | 中 |
| G13 | 已知 bug 的根因类别无验证（第 7 节） | 同类 bug 复发 | 重命名、快照、提示信息需要先有机制 | 中 |

## 4. Java 单测补充（产品仓库 `core`）

| 被测对象 | 现状 |
|---|---|
| lens：join、集合运算、rotate、filter（13.8 移植） | 4 个类、63 个测试 |
| unpivot | `AssetUtilUnpivotTest` 14、`UnpivotQueryTest` 6、`XEmbeddedTableSetDataTypesTest` 23；没做 unpivot 后交叉表 |
| `RotatedQuery` | `RotatedQueryTest` 9 |
| `DateCondition` | `DateConditionBuiltinTest` 39、`DateConditionRelativeRangesTest` 42 |
| `PreAssetQuery.is*Mergeable` | 5 个类、216 个测试；`XUtilQueryMergeableTest` 16 |
| 上传 | `TextUtilTypeDetectionTest` 43、`CSVLoaderRulesTest` 41、`CSVInfoDetectionTest` 30；上传服务不加（4b-G） |
| 排名 | `RankingTiesTest` 6 |
| 日期级别 | `DateRangeRefLevelValuesTest` 5、`DateRangeRefFullWeekLevelsTest` 3、`DateLevelSummaryTest` 5 |
| 数值分段、命名分组 | `NumericRangeRefBoundaryTest` 5、`NamedRangeRefGroupsTest` 12 |
| 各库方言 | `DateRangeRefDialectTest` 38、`AggregateFormulaStatSqlTest` 41、`SQLHelperOperationSupportTest` 13；只有 Derby 真正执行 |
| MV 对 rotate/unpivot | 只读代码，不加单测（4b-I） |
| 查询变量定类型 | `SQLBoundTableBuiltinVariableTest` 补 2 个（#8746）：布尔、时间戳、日期、时间、小数列，IN 多值保留日期类型 |
| 合计 | 28 个类、670 个测试（stylebi PR #8046、#8064，已合并），另补 2 个（#8746），当前没有 `@Disabled` 的缺陷测试 |

### 4b. 已补单测的细节

**A. 测试类清单**

| 类 | PR | 测试数 | 对象 |
|---|---|---|---|
| `JoinLensesTest` | #8046 | 20 | join（13.8 移植） |
| `SetOperationLensesTest` | #8046 | 18 | union、intersect、minus、distinct（13.8 移植） |
| `SortSummaryFilterTest` | #8046 | 15 | 排序、汇总、top N（13.8 移植） |
| `RotateFormulaLensesTest` | #8046 | 10 | rotate、脚本表达式列（13.8 移植） |
| `DateRangeRefDialectTest` | #8046 | 38 | 16 个日期级别 × 各库是否下推，Derby 执行对照 `java.time` |
| `AggregateFormulaStatSqlTest` | #8046 | 41 | 统计公式的组合 SQL，Derby 执行对照 Java |
| `SQLHelperOperationSupportTest` | #8046 | 13 | 各库支持矩阵 |
| `DateRangeRefLevelValuesTest` | #8046 | 5 | 19 个日期级别 × 10 个日期 |
| `DateRangeRefFullWeekLevelsTest` | #8046 | 3 | week of month / quarter 与整周级别 |
| `DateLevelSummaryTest` | #8046 | 5 | 日期级别分组求和 |
| `AssetUtilUnpivotTest` | #8046 | 14 | unpivot 的列名、类型、行序、null、越界、重名 |
| `UnpivotQueryTest` | #8046、#8064 | 6 | worksheet 里 unpivot、改列类型、分组求和 |
| `RotatedQueryTest` | #8046、#8064 | 9 | 旋转表；空名、数字与日期表头、类型规则 |
| `NumericRangeRefBoundaryTest` | #8046 | 5 | 三种包含方式，SQL 与脚本对同一张表 |
| `RankingTiesTest` | #8046 | 6 | 恰好取 N 行、并列按输入顺序 |
| `TextUtilTypeDetectionTest` | #8046 | 43 | 文件类型与单值类型 |
| `CSVLoaderRulesTest` | #8046 | 41 | 列类型合并、表头去重、分隔符、引号、BOM、行列上限 |
| `XUtilQueryMergeableTest` | #8046 | 16 | `XUtil.isQueryMergeable` 的分支 |
| `DateConditionBuiltinTest` | #8046 | 39 | ToDate、最近 N 个月/天、第 N 季度/半年/月、PartDate |
| `CSVInfoDetectionTest` | #8064 | 30 | 分隔符、引号、首行表头、编码猜测 |
| `PreAssetQueryAggregateMergeableTest` | #8064 | 87 | 聚合公式能否下推 |
| `PreAssetQuerySortMergeableTest` | #8064 | 26 | 排序能否下推 |
| `PreAssetQueryConditionMergeableTest` | #8064 | 14 | 条件能否下推 |
| `PreAssetQuerySourceMergeableTest` | #8064 | 70 | Mirror、Join、集合运算、SQL 手写模式、内嵌/旋转/反透视表 |
| `PreAssetQueryGroupMergeableTest` | #8064 | 19 | 分组、选择列、排名、整条查询、结果缓存 |
| `XEmbeddedTableSetDataTypesTest` | #8064 | 23 | 改列类型：文本转数字、千分位、`$`、`%`、括号负数、强制置 null、日期 |
| `DateConditionRelativeRangesTest` | #8064 | 42 | 六个相对日期条件，周起始日周日/周一/周六，内存与下推 SQL |
| `NamedRangeRefGroupsTest` | #8064 | 12 | 命名分组，SQL 与脚本对同一批值 |

- 同一 JVM 整体跑和每个类单独跑结果一致；期望值按代码规则独立推导；关键类做过变异检查。
- 依赖当前时钟的测试用 `DayChange` 扩展，跨日时跳过；`DateConditionRelativeRangesTest` 的夏令时窗口用例会跳过 1 个。默认时区是 `core/pom.xml` 写死的 America/New_York。

**B. 搭建要点**
- `PreAssetQuery` 夹具 `MergeableFixture`：用 API 构造 `UniformSQL`（选择列带表名 `a.k`），`new SQLBoundQuery(RUNTIME_MODE, new AssetQuerySandbox(ws), table, false, false)`，不连库；脚本表达式列要 `setSQL(false)`；库版本由 mock 的 `XRepository.getMetaData` 返回，数据源本身不能配版本。
- worksheet 级测试需要 `AssetDataCache` bean，再 `setActive(true)`、`refreshColumnSelection`。
- `SummaryFilter2` 只合并相邻分组行，调用前必须排序。
- `-q` 加 `-Dsurefire.failIfNoSpecifiedTests=false` 可能一个测试都没跑也返回成功，要看 `Tests run:`。

**C. 与 13.8 的差异**
- 13.8 已修的缺陷 #80298、#80297、#80538，StyleBI 侧对应 #81092、#81091、#80538，均已修。
- StyleBI 新发现：#81093（`TextComparer.isAsciiOnly` 误判，中文不按拼音排序，已修）。
- 有意的行为变化：脚本一律受限模式（#77396）；`FormulaTableLens` 一批计算只报告一次失败。

**D. 写测试发现的缺陷**：见 7b。

**E. 从代码读出的规则**（已写成测试；"设计是否合理"是产品判断）

| 对象 | 规则 | 测试 |
|---|---|---|
| 各"周"日期级别 | `minimalDaysInFirstWeek = 7`：每月第一个不满整周的部分属于上个月最后一周；整周级别取周起始日所在月；`week of quarter` 以季度第一个整周为第 1 周 | `DateRangeRefFullWeekLevelsTest` |
| 没有日期函数的库 | `sqlhelper.xml` 25 个方言里 13 个没有 `sqlfunc`（含 h2、clickhouse、derby embedded），所有日期级别都在内存分组，结果不变 | 已固定 |
| 排名并列 | worksheet 排名固定 `setEqualityKept(false)`，恰好取 N 行，有意设计（#49245）；稳定排序，并列按输入顺序；总在内存算 | `RankingTiesTest` |
| `NumericRangeRef` 边界 | 默认 `LOWER` [下界, 上界)；`UPPER` (下界, 上界]；`NONE` 两端都闭、先匹配先得；空值进 Others | `NumericRangeRefBoundaryTest` |
| `DateCondition` 参考日期 | 不能注入：13 个子类直接用 `System.currentTimeMillis()` | 只能相对当前时间写期望 |
| 上传类型 | `detectType` 只看文件头 8 字节（xlsx、xls，其余按分隔文本）；`TextUtil.getType` 识别日期、时间、整数、小数，没有布尔；`CSVLoader` 把 `true`/`false` 识别为布尔，之后出现其他值变字符串；小数要求整串解析 | `TextUtilTypeDetectionTest`、`CSVLoaderRulesTest` |
| `XUtil.isQueryMergeable` | 非 JDBC、非 UniformSQL、解析失败、lossy、数据源为空、`jdbc.pushdown.blacklist`、手写 SQL 里 `$(@...)` 都不合并 | `XUtilQueryMergeableTest` |
| 各库能力 | 要同时看 `sqlhelper.xml` 和 helper 类：`SQLServerHelper` 集合运算只有 union，`MySQLHelper` union 看版本，`MongoHelper` 不支持 mirror 和集合运算，`DerbyHelper` 管表达式分组 | `PreAssetQuerySourceMergeableTest` |
| 库的版本 | helper 版本只在数据源没有 `version` 时才查 `DBProductVersion`；只影响 Oracle 中位数下推，影响很小 | 已固定 |

**F. 固定了现状、不报的行为**
- 上传类型：`1.2.3` 识别为日期；空字符串识别为 double；`1,234` 和超过 int 的整数识别为 double。
- `CSVLoader`：类型只由开头几行决定，之后不符的值变 null；行数等于 `rowLimit` 时也标记超限。
- `XEmbeddedTable.setDataTypes`：数字只读开头的数字（`12abc` → 12.0、`50%` 在整数列 → 0），用户明确指定类型时可接受。
- 命名分组：整数列里不在任何组的值，脚本侧返回 `7.0`，SQL 侧返回 `7`。
- `NthQuarter` 等的 setter 静默忽略越界值；Sybase `SUMSQ` 名字对不上（内部构件，无影响）；`isSortInfoMergeable()` 会改查询持有的表（生产上是克隆）；Join、Concatenated 的"数据源相同"判断多余。
- 读代码、未运行：`DaysCondition` 的 SQL 用毫秒减 24 小时，跨夏令时差 1 小时。

**G. 上传服务与 `CSVInfo`**
- `ImportCSVDialogService` 不加单测：`loadData` 依赖 `utils/inetsoft-xml-formats` 的 `PoiExcelFileSupport`，core 的测试类路径上没有。
- 固定宽度文本不是上传功能（只用于文本数据源）。
- 读代码、未验证：`process()` 把最大单元格大小（500）当列上限传给 `loadData`；改选项后的预览可能丢列上限提示；xlsb 可能先报 "Failed to parse XLS" 而到不了 xlsb 提示。
- `CSVInfo` 评分规则：前 10 行，列数一致且多于 1 列得"列数 + 100"，不一致得列数，引号未闭合得 0，取最小值，平局取先出现的。每行都有同样个数的引号内逗号时猜测为不处理引号。编码识别 UTF-8、GBK、UTF-16、ASCII 与代码一致。

**H. 没有覆盖的**

| 对象 | 没覆盖 |
|---|---|
| 统计公式、日期方言 | 只在 Derby 执行；其他库只断言生成的文本 |
| `DateRangeRefLevelValuesTest` | 其他 `week.start`、非默认时区、夏令时、`java.sql.Time` |
| `DateLevelSummaryTest` | 完整链路、条件组、cube、Sum 以外的公式 |
| unpivot、旋转表 | 之后再聚合或做交叉表；MV |
| `DateCondition` | 夏令时切换日 |
| `NamedRangeRefGroupsTest` | 日期类、浮点类、非等值命名分组；整条视图表路径 |
| `PreAssetQuery*MergeableTest` | `PhysicalBoundQuery`、`LMBoundQuery`；真实 mongo helper |
| 上传服务 | 预览、unpivot 选项、各种上限提示、Excel 读取 |

**I. MV 对 rotate/unpivot 的处理**（只读代码，不加单测，不报）
- 5 处类型判断：`SelectionUpTransformer`（`:210`、`:216`、`:1630`、`:1635`）、`WSMVSelectionDownTransformer.canMoveDown`、`VSMVAnalyzer`（`:851`）、`MVDef.isColumnsShareable`。
- `isColumnsShareable`：已有 MV 的列包含新定义的全部列，且列数相等或绑定表树里没有嵌入表、unpivot 表（相关 #52564、#60857）。套在数据库表上的旋转表没有特殊处理；重名后缀、空名按行序编号，源数据变了可能指向别的行。没有在真实 MV 上验证，是否有意要问开发。

**J. 在当前产品上重跑 datatest 的结果**（本机，产品 `main` `ad63807e37`）

| 用例 | 结果 | 处理 |
|---|---|---|
| `property_crossJoin.maxCellCount` | #81087 修复后行序确定 | `Customer1` 加排序（State、Reseller）；`All Sales1` 加排序（`Order Number`，唯一），`Query1` 每行取它的第一行（12001），基线由 `TestData` 和这一行推导，与输出一致 |
| `rotate/Query4`、`condition1/Query7`、`grouping1/Query1` | #81102 修复后多出以前被丢的重名列 | 对照来源核对后更新基线 |
| `condition2/Query3` | #81193 修复后与原基线一致（3×2） | 不变 |
| `condition2/Query1` | 3×29 → 3×200：前 29 列不变，后面是重名列，截在 sandbox 列数上限 200（`max.col.count`） | 来源 `query21` 加第二排序键 `order_id`（唯一），基线由排序后的 `query21` 逐格推导，与输出一致 |
| `WSAsset_Spec.varible` 的 `rotation`、`Copy of rotation1` | 6×20 → 6×200，同上 | 给来源 `query11` 加排序（`ORDER_DATE`、`CUSTOMER_ID`、`EMPLOYEE_ID`，顺序完全确定），基线由排序后的 `query11` 独立推导，与输出逐字节一致；同一 worksheet 的其他 12 张表输出不变 |
| `range&formula/Embedded` | `f_byte`（byte，`field['byte']/0.5`）-6、-2 → 250、254 | #81200 有意修改（超出声明类型范围时保留原值）；基线已更新 |
| `WSData_Spec.SqlQuery` | 修复前单独运行约 340 秒，整套里 312 秒时 sheet 过期；修复后单独运行 19 秒，整套里通过，数据与基线一致 | 产品性能缺陷 **#82116**（见下），stylebi #8682 已修复，已验证 |
| `InRange_Spec` | 系统日期没改成（无保存的管理员凭据） | 环境原因 |
| `specialChar`（原 `@Ignore`：CI 上约 18 分钟） | 本机 44 秒；基线里的 `mysql.txt` 对应的表已不存在（现为 `mysql query`，列也不同） | 删除陈旧基线 `mysql.txt`，去掉 `@Ignore`；CI 上的时长待确认 |
| `customer bugs`（原 `@Ignore`：mock 报错） | mock 问题已不存在（#213 改为真实对象）；32013 处差异全部是 datatest 导出格式（`NULL`、`#0.####`、时间戳不带 `.0`），数据、表头、行数相同 | 去掉 `@Ignore`，基线按现在的导出格式更新 |
| `ws group case check`（`@Ignore`） | 用到的 `wsCheck/ws1`、`vsCheck/vs1` 不在 zip 里 | 保留 `@Ignore` |
| `clickhouse`（`@Ignore`，新增时即忽略，未写原因） | 一直连不上：ClickHouse JDBC 驱动（0.7.1）按 URI 解析地址，主机名 `clickhouse_server` 含下划线、不是合法的 URI 主机名，驱动退回 localhost（CI 同样写这个名字）；数据源密码也与测试服务器不同。另外查的是一直在变的 `system.trace_log`，条件是 2025-08 的具体时间值，服务器上的 `default.trace_log` 是 2025-09-23 的快照 | 数据源改为 `clickhouse-server`、密码取 `gcp-db-server-iac/docker-compose.yml`（`ws_ds_password.py`），CI 的 `ensure-db-server` 同时映射 `clickhouse-server`；原用例保留 `@Ignore`（条件是 2025-08 `system.trace_log` 的具体值，改查快照等于重写）；ClickHouse 的场景另做在 `DB/clickhouseSamples`（`default.base_type`） |

- `WSAsset_Spec.varible` 导出里第一次出现的列显示为 `7`、重名列为 `7.00_1`：产品里两者都按 `0.00##` 命名（`7.00`、`7.00_1`），`7` 是 datatest 导出用 `#0.####` 格式化原始 Double 表头的结果，不是产品缺陷。
- **#82116：** 打开 worksheet 收集变量时，`oracle q21`、`sql server q11` 的派生表在 `uniform_sql` 里存成带引号的整段 SQL 文本（`issql=false`，13.7 保存），被当成物理表取列；`JDBCHandler.getTableColumns` 找不到，进入扫描所有 schema 的 `getTables` 和同义词查询，Oracle 上每次几分钟。查询本身用存好的 SQL 执行，数据正确。修复（stylebi #8682）：`UniformSQL.parseXML` 把这种旧格式识别为派生表，下次保存时写成 `issql=true`。

## 5. Dashboard 与机制补充

| 场景 | 做法 | 状态 |
|---|---|---|
| 严格模式（G1） | 导出失败即失败、每张表单独捕获后汇总、基线文件必须都已导出、`-Dupdate.baseline`、清理 case 目录 | 已完成（#213） |
| `WSBuildServer_Spec`（G2） | 删除 spec 与 302 个基线 | 已完成（#213）；找到资产再补回 |
| 上传（G3） | 修好基类后重跑 | 已完成（#213） |
| date in（G4） | 语义放单测；dashboard 留 1～2 个代表用例，不依赖改系统时间 | 等产品支持注入参考日期 |
| 执行路径（G5） | `exportMergePlan` 写 `<表名>.plan.txt` 并纳入基线 | `checkMergeable CM1`、`CM2`，`merge CM1`～`CM8` 已完成；G11、8b、G12、方言执行检查、成对对照的用例也记录；其余早期用例未打开 |
| 运行时取数（G6） | 基类支持 `RUNTIME_MODE` | 暂缓 |
| 薄弱格子（G8） | 新建小 worksheet：`>=` join、date in、LIKE/starting with、Rotated/Unpivot/Concatenated 后置条件、ClickHouse | 已做，见下（ClickHouse 在 `DB/clickhouseSamples`） |
| 各库差异（G11） | 每类代表场景在各库建小 worksheet，基线带 plan，按库分表 | 5 类样板已完成（Oracle、PostgreSQL、MySQL、SQL Server、Derby、Informix，后三类含 DB2）；ClickHouse 另做在 `DB/clickhouseSamples`，H2 的日期分组和 max rows 在 `DB/h2Samples`；推广范围待定 |
| 功能面零覆盖（G12） | 用户能建的项补下推与内存成对的小 worksheet | 已完成，见下 |
| 未运行的 worksheet（G9） | 核对后补用例 | 已完成，见下 |

做法原则：新建小 worksheet，不改已有资产；改 zip 后用 `ws_scan.py inventory` 前后对比。

**未运行的 worksheet（G9）：** 49 个，都没有被其他资产引用。资产保留不删。

| 类别 | 数量 | 结论 |
|---|---|---|
| 迁移前 query 等资产的原件，副本已在被测 worksheet 里（如 `oracle q1` → `Common/sql query` 的 `oracle q11`；`CM8`、`CM8_distinct` → `merge/CM8` 的 `CM8_1_1`～`CM8_1_6`） | 30 | 不是缺口 |
| `Common/nullws`：上传用例的导入目标（`ws_scan.py crosscheck` 已能识别经变量传入的 `importCSVToEMTable`） | 1 | 在用 |
| `Examples/*`：产品示例 | 11 | 不属于 ws 数据测试 |
| 迁移原件、没有副本：`Sample Queries` 3 个（示例）、`userInfo`（安全模块）、`db2formula`、`suquery_execute` | 6 | 只有 `suquery_execute` 需要补 |
| `DB/clickhouse_sql`：ClickHouse 的 IPv6、Array 表，未用 | 1 | 归 G8、G11，等 `clickhouse` 用例去掉 `@Ignore` 时用上 |

**`WSData_Spec.queryVariableTypes`（补 `suquery_execute`）：** DB2 查询里三个文本输入变量分别与 DECIMAL、boolean（DB2 里是 VARCHAR `true`/`false`）、TIMESTAMP 列比较：`PRICE > $(expr)`、`RESELLER = $(exb)`、`PRODUCE_DATETIME < $(exd)`。此前查询变量只与数值列和一个 MySQL 日期表达式比较过，DB2 上没有。两组参数压在数据边界上：

| 文件前缀 | `expr` / `exb` / `exd` | 结果（CUSTOMER_ID） | 被排除的边界行 |
|---|---|---|---|
| `resellerTrue` | `125` / `true` / `2001-01-01 01:13:13` | 1、3、5、8、14 | 2（价格等于 125）、21 和 22（时间相等） |
| `resellerFalse` | `30` / `false` / `2006-01-01 09:09:09` | 4、13、23 | 19（时间相等）、9 和 10（时间更晚） |

基线由纯 JDBC 读出的 DB2 原始行按条件筛选得出，不来自产品输出；删掉基线一行用例会失败。查询没有 ORDER BY，但导出时按全部列排序，行序不影响基线。

**薄弱格子（G8）分析：** 现有资产：`>=` join 只在 `Examples/ProductSales`（CI 外，嵌入 Derby）；LIKE 只在 `Common/condition2` 的旋转表上（内存）；starting with 只在 `Common/innerJoin1` 的 Oracle 表上（下推）；表上的 date in 只在 `Common/condition_inrange`（MySQL，`InRange_Spec`）；Rotated、Unpivot、Concatenated 没有后置条件；`clickhouse` 用例 `@Ignore`。同一个条件下推时按数据库的规则算，留在内存时按产品的规则算，两边规则不同的地方就是要测的点（代码依据为 `main` `70342cdbc9`；除 ClickHouse、Informix 外各行已由样板实测，其余按数据库语义推断）：

| 格子 | 内存（产品规则） | 下推（各库规则） | 用例要点 |
|---|---|---|---|
| 字符串比较：=、starting with、contains、LIKE、字符串列上的 join | 默认不区分大小写（`string.compare.casesensitive=false`）；非等值 join 比较前去掉首尾空格 | Oracle、PostgreSQL、DB2、Derby、Informix、ClickHouse 区分大小写，MySQL、SQL Server 默认不区分；= 比较时 MySQL、SQL Server、DB2、Derby、Informix 忽略尾部空格，Oracle、PostgreSQL 不忽略（实测）；没有库忽略首部空格 | 同一批大小写不同、首尾带空格的值，同一个条件各做一张下推表和一张留在内存的表 |
| starting with、contains 的值含 `%`、`_` | 按字面匹配 | 加 `ESCAPE` 后按字面匹配（#79610）（Informix 的 helper 继承 DB2，也加 ESCAPE）；ClickHouse 的 helper 不加 ESCAPE，`%`、`_` 仍是通配符 | 在 ClickHouse 上与内存对照 |
| LIKE 运算符的值 | `%`、`_`、`?` 是通配符，其他字符按字面（#81114） | 不加 ESCAPE：PostgreSQL、MySQL、Informix、ClickHouse 把 `\` 当转义符，SQL Server 把 `[...]` 当字符集 | 值含 `\`、`[` |
| starting with、contains、LIKE 用在数字、日期列上（界面允许） | 先转成字符串再比 | 直接生成 `列 LIKE '…%'`，不做类型转换：PostgreSQL、Derby 不支持数字列 LIKE，会报错；Oracle 把日期按 NLS_DATE_FORMAT（默认 `DD-MON-RR`）转成字符串 | 整数列 starting with `1`、日期列 starting with `2005`，6 个库 |
| null 条件 | 空串和字符串 `null` 都算 null | `IS NULL`：只有 Oracle 把空串当 NULL | 列里有空串时，各库与内存对照 |
| `>=`、`<=` 等非等值 join | 先做 cross join 再逐行比较（`SelfJoinOperator`）：两列第一个非空值的类型不同（如字符串对整数）时比较器返回 IGNORED，所有非空的行对都保留；一边是 Long（BIGINT）时两边都按 long 比，小数被截断（1 >= 1.5 成立） | 按各库的类型规则：Oracle、MySQL 隐式转换后比较，PostgreSQL 报类型错误；BIGINT 对 DECIMAL 按精确值比较 | 跨数据源（只能在内存）和同源（下推）用同一份数据对照：同类型、字符串对整数、BIGINT 对小数、字符串大小写；边界相等的行必须保留，NULL 不匹配 |
| 后置条件 | 在内存聚合后过滤 | Concatenated 在能下推集合运算的库上可作为 HAVING 包在 union 子查询外（待 plan 确认）；Rotated、Unpivot 总在内存 | Concatenated：两边有相同的行，union 先去重再聚合，阈值卡在去重前后的 Sum 之间，下推库和 Derby 对照；Unpivot 后按属性列聚合再加后置条件；Rotated 的列名来自数据值 |
| 表上的 date in | 按应用服务器时钟算区间 | 区间先算成日期常量再下推（`DateConditionRelativeRangesTest` 已对照内存和 SQL） | 只做内存：脚本表达式列 `dateAdd('d', -n, new Date())` 生成相对今天的日期，只用 Today、Yesterday、最近 N 天这类按天滚动的条件，结果不随运行日期变化；下推路径的数据库时钟与应用时区可能差一天，不做 |
| ClickHouse | — | `DB/clickhouse` 查的是 `system.trace_log`，数据一直在变，基线不可能稳定，这是 `@Ignore` 的原因 | 先确认 ClickHouse 镜像里有固定数据的表（`DB/clickhouse_sql` 的 IPv6、Array 表），再给上面各行加 ClickHouse 组 |

与现有用例核对（datatest 全部资产 zip，含 mv、vsothers、vsexport 等模块；stylebi 单测）：
- 已覆盖：内存里的非等值 join，只有同类型整数和不会撞大小写的字符串（`checkMergeable CM1` 的 `CM1_19`，=、>、<>，不可下推）；下推的非等值 join（`merge CM7` 的 `CM7_4_31`、`innerJoin1`、`innerJoin2`、`grouping1`）；Oracle 上整数列的 starting with（`innerJoin1` 的 `CONTACTS1`、`CONTACTS2`）；内存规则本身（`ConditionTest`、`ConditionIgnoreCaseLocaleTest`、`JoinLensesTest`）；ClickHouse 不加 ESCAPE（`ConditionListHandlerLikeEscapeTest`，只断言生成的文本）；相对日期条件的区间（`DateConditionBuiltinTest`、`DateConditionRelativeRangesTest`）。
- 没覆盖：表中其余各点。现有字符串条件的值要么作用在全大写的列上（`innerJoin1` 的 `STATE contains 'A'`），要么在内存表上，没有同一数据下推与内存的大小写对照；starting with、contains 的值里没有 `%`、`_`，LIKE 的值里没有 `\`、`[`；数字列 starting with 只在 Oracle，日期列没有；非等值 join 没有类型不同、BIGINT 对小数、大小写或空格的数据；Concatenated 的后置条件只在 mv 的 `submv/postcondition-expression`（走 MV）；CI 里的 date in 只有 This year、Last year（mv、vsothers、`postprocess` 的命名分组），没有按天滚动的。
- MV 已按数据库的 LIKE 大小写规则匹配（#79417、#80152：`SQLHelper.getLikeCaseSensitivity`，Oracle、PostgreSQL、DB2、Derby、H2 为区分），worksheet 的内存路径仍按 `string.compare.casesensitive`。同一个下推与内存的差异，产品在 MV 侧处理了，ws 侧没有。

**G8 样板（`WSMultiDB_Spec.nonEquiJoin`、`stringCompare`、`stringOps`、`postCondition`（dbmatrix），`WSData_Spec.dateInRolling`，worksheet 同名放在 `DB/` 下）：** Oracle、MySQL、Derby、PostgreSQL、SQL Server、DB2、Informix 各一组表，打开 `exportMergePlan`。同一份 PRODUCTS 数据上每个用例做两张表：下推的一张，内存的一张（join 的一边带脚本表达式列，条件放在脚本表达式副本上），plan 确认两条路径。测试库没有的值用 SQL 表达式列造出（`CAST(PRICE AS BIGINT)`、`PRICE + 0.5`、PRICE 转字符串、`LOWER(PRODUCT_NAME)`、名字加尾部空格）。期望值在运行前按各库语义推出，运行结果与之一致：
- `>=` join，L = 产品 4、21、13、16（价格 75、40、35、29），R = 18、22、20（75、40、79）。PRICE >= PRICE 在两条路径上都是 3 行，相等的值保留。BIGINT >= PRICE + 0.5：下推 1 行，内存 3 行（Oracle 的 BIGINT 读成 BigDecimal，为 1 行），Long 与小数按 long 比，75 >= 75.5 成立（#82263）。数字 >= 字符串（只在内存）：按数字比，3 行（#82264 已修，之前 12 行全保留）。名字 >= 小写名字：Oracle、DB2、Derby 按二进制序 0 行，MySQL、SQL Server、PostgreSQL（排序规则）和内存不区分大小写 6 行。
- 字符串条件：= `netstorage`、starting with `net`、contains `inch`、like `%lcd`，下推后 Oracle、PostgreSQL、DB2、Derby 区分大小写，MySQL、SQL Server 不区分，内存不区分；名字加尾部空格 = `NetStorage`，MySQL、SQL Server、Derby、DB2 忽略尾部空格，Oracle、PostgreSQL 和内存不忽略。大小写和空格的差异是已定的行为（#78887 决定只改文档，#79386），基线固定现状。
- #82263、#82270 的基线固定的是现在的结果（#82270 的修复不改变已保存的 worksheet，`202611302341` 复查结果不变）；#82271、#82491 已修（202611300028），#82264 已修（stylebi#9002），基线已按修复后的结果更新。#82263、#82264 的复现 worksheet 建在 `Examples/Orders` 上，附在 bug 里。
- worksheet 由 `.claude/workflow-shared/datatest-gap/ws_g8_gen.py` 生成。
- 字符串运算（`stringOps`）：LIKE `Green\ Planet`、`Green [P]lanet` 在各库和内存都按字面比较，不返回（PostgreSQL、MySQL、Informix 曾把 `\` 当转义符，SQL Server 曾把 `[P]` 当字符集，返回产品 4；#82271 已修）。starting with `Wireless_` 在各库和内存都不返回（`_` 已转义，#79610）。数字列上 contains `.` 这种非数字值在各库和内存都不返回（#82491 已修；之前下推时变成 contains `0.0`，内存返回全部 25 行）。数字、日期列上的 starting with 下推时值先转成列的类型（`'2'` → 2.0，`'2001'` → 当天日期），Oracle、SQL Server 查不到 2、20-25，各库都找不到 2001 年的日期；内存按文本比较（#82270：条件对话框已拒绝数字、日期列上的文本运算符，已保存的条件照旧执行，结果不变，待定）。PostgreSQL、Derby 不支持数字、日期列的 LIKE，查询失败，只保留它们的内存表。空串当 null：Oracle（把 `''` 存为 NULL）和内存返回产品 1-3，其他库不返回，代码里是有意的写法，不报。
- Informix：join、union 都不下推（plan 为 false），`Informix_bigHalf` 也在内存算，同样得到 #82263 的 3 行；字符串条件区分大小写，比较时忽略尾部空格（`padEq` 返回 25），LIKE 里的 `\` 按字面（`likeBs` 不返回；修复前返回产品 4，#82271），starting with 加 `ESCAPE '!'`，`_` 按字面；数字、日期列上的 LIKE 报 `Wildcard matching may not be used with non-character types`，只保留内存表。
- 后置条件（`postCondition`）：类别 1、7 与 7、6 的 PRODUCTS（只取 CATEGORY_ID、PRICE）做 UNION 后按类别求和，后置条件 Sum 在 3000～5000 之间。union 去重（同一边内的重复行也去掉），类别 7 为 3410（不去重为 6900），只保留类别 7。除 Derby 外以 HAVING 下推，内存表结果相同。
- 按天滚动的 date in（`dateInRolling`，只在内存）：产品 1-11 的隐藏脚本列取今天往前 OFFSET 天（-1、0、1、7、8、14、15、30、31、60、61），Today、Yesterday、Tomorrow、Last 7 days、Last 8-14 days、Last 30 days、Last 31-60 days 保留的 OFFSET 都正确，结果不随运行日期变化。
- ClickHouse（`WSMultiDB_Spec.clickhouseSamples`，worksheet `DB/clickhouseSamples`，由 `ws_ch_gen.py` 生成）：服务器上没有 ORDERS、PRODUCTS，G8、G11 里在 ClickHouse 上会不同的场景都放在 `default.base_type`（20 行固定数据）上，每个场景一张下推表、一张内存表。
  - 大小写：`upper(string_col)` 上用小写值做 =、starting with、contains、like，ClickHouse 不返回，内存返回 id 1（已定的行为）。尾部空格两边都不忽略。ClickHouse 的 String 不会是 NULL，空串的 is null 下推不返回，内存返回 1-3。
  - LIKE：ClickHouse 22.1 不支持 `ESCAPE` 语法，starting with `hel_`、contains `l%o` 下推后 `_`、`%` 曾仍是通配符、返回 hello（#82304，已修复）；现在下推与内存都按字面，不返回。
  - join：ge 两边 5 行；bigHalf 下推 4 行、内存 5 行（#82263）；数字对字符串按数字比 5 行（#82264 已修）；名字对大写名字下推按二进制序 9 行、内存 1 行。
  - full outer join：下推后没匹配上的一侧曾填默认值（`join_use_nulls=0`，id 为 0，#82305，已修复）；现在与内存一样为 NULL。
  - minus 下推和内存都是 1.732；统计聚合下推与内存一致，并与独立计算一致；日期分组不下推；单独的 top、distinct 分别是 5、3 行。
  - 不放进样板：Covariance/Correlation 下推（SQL 里 Float64 加 Decimal，ClickHouse 报类型错误，#82307）。union（生成的 `UNION` 不带 ALL/DISTINCT，#82306）、带最大行数的表参与内存 join（20 行而不是 5 行，#82290）修复后已放回。
  - ClickHouse 上 LIKE 值含 `\` 的两张表都不返回。

**G12 样板（`WSMultiDB_Spec.variableTypes`、`variableTypes2`、`subqueryConditions`、`avgInteger`（dbmatrix），`WSData_Spec.relativeDates`，`WSProperty_Spec` 的 `property_formula.avg.keep.type`，worksheet 放在 `DB/` 下，由 `ws_g12_gen.py` 生成）：** 第 2 节零覆盖项逐项按产品代码核对能否由用户建出。
- 不补：`DataTableAssembly`、`NamedRangeRef`、week of month / day of year 只在 viewsheet 内部；Tabular、Cube 表由 `tabular`、`olap` 模块覆盖；`DefaultConditionAssembly`、`MirrorConditionAssembly`、`DefaultDateRangeAssembly` 及其镜像在 composer 里没有新建入口；`DATE_COMBOBOX` 不在 ws 变量对话框里；SumSQ / SumWT / Aggregate、pseudo 是内部构件；`QueryBoundTableAssembly` 是产品已不支持的旧功能；`jdbc.query.filter`、`asset.sample.maxrows`、`asset.date.conditions` 风险低。`capability` 的 correlated 为 0 是统计口径：相关子查询记在子查询值的 `mainRef` 上，资产里有 4 个 worksheet 用到（Oracle、DB2、MySQL）。
- 变量类型（`variableTypes`，SQL Server、DB2、Informix 在 `variableTypes2`，因为放在一起超过 3 分钟）：变量对话框提供的 Integer、Short、Byte、Long、Double、Float、String、Character，值按对话框的转换方式给出，7 个库各一张下推表、一张内存表。整数类、Double、String 对整数列都对；多值 one of、无值（条件被忽略）都对。Float 变量 0.15 对 DECIMAL 列曾经下推 2 行、内存 0 行（#82410），数值型 SQL 表达式列上的变量值曾按字符串绑定（#82379），Long 变量对 BIG（2^53 + 3）曾在 Oracle、SQL Server 内存 0 行（#82378），都已修复，基线已更新。
- 子查询条件（`subqueryConditions`）：in / not in 一个含 NULL 的子查询（11 / 0 行，与 SQL 语义一致）、不含 NULL 的（6 行）、跨库子查询、相关子查询（3 / 32 行），下推与内存一致。`>` 一个返回两行的子查询：曾经 7 个库下推都报错（#82411），修复后下推与内存都按"大于任一值"返回 6 行，下推表已放回。
- 整数列 Average（`avgInteger`、`property_formula.avg.keep.type`）：默认 SQL Server、DB2 下推为整数（16，同 #76921，不修），内存与其他库 16.1667；打开 `formula.avg.keep.type` 后内存也取整（16），但 Oracle、MySQL、PostgreSQL、Informix 下推仍有小数。两个场景用两个 worksheet，避免一次运行的结果被另一次复用。
- 相对日期（`relativeDates`）：26 个内置范围，日期点相对今天（0 点）：月份类取某月 15 号，年份类取去年、明年同一天（最多 28 号），另有前后 1、7、14 天和上月 1 号；每个范围只放成员关系不随运行日期变化的点，日期列隐藏，导出点名。`pg_` 由 PostgreSQL 计算并下推（会话时区与 JVM 一致），`pgMem_` 是它的脚本副本，`js_` 由脚本按 JVM 时间计算；三者一致，也与预期一致。到今天为止类范围的终点是当前时刻，不是今天结束；Last N months 是从 N 个月前的同一天到今天的滚动区间，不是整月。其他测试库返回的当前时间是 UTC，用数据库当前时间造的数据每天有 8 小时与 JVM 的今天差一天，所以下推只用 PostgreSQL。另在 7 个库上用时间戳和日期两种列试过：6 个库下推与内存一致；Derby 上 WHERE 里含 `TIMESTAMPADD` 的表达式在 Derby 内部报 NullPointerException（普通日期列正常）。

**方言执行检查（`WSMultiDB_Spec.dialectSetOps`、`dialectJoins`、`dialectJoins2`、`dialectOrderBy`、`dialectGroupBy`、`dialectDates`、`dialectTimestamps`、`dialectTimes`，worksheet 同名放在 `DB/` 下，由 `ws_dialect_gen.py` 生成）：** `sqlhelper.xml` 和各库 helper 代码声明的操作，在 Oracle、MySQL、Derby、PostgreSQL、SQL Server、DB2、Informix 上各建一张使用它的表，再建一张同样的内存版：join、集合运算用关闭合并（`mergeable="false"`）；排序、分组、日期分组改用脚本列副本，因为物理表关闭合并后仍整张下推，日期范围列也仍在 SQL 里算。每张内存版的 plan 都是 `mergeable: false`。plan 记录每张表是否下推。覆盖：union、union all、intersect、minus（含重复值和 NULL）；inner、left、right、full、cross 和 5 种不等 join（含重复键和 NULL 键）；按隐藏列排序、去重后排序、分组后按分组列或聚合值排序（借最大行数看出顺序）；按 SQL 表达式分组、同一查询里两个 DistinctCount；有 SQL 函数的 16 个日期级别（TIMESTAMP 列），DATE 列上分组对话框提供的 10 个日期级别。
- 结果：下推与内存全部一致，只有 WeekOfYear 在 Oracle、PostgreSQL（DATE、TIMESTAMP 列）和 MySQL（TIMESTAMP 列）上不一致（#82200，基线保留现状）。哪张表下推与声明一致：MySQL、SQL Server 的 intersect、minus，Derby、Informix 的集合运算，MySQL、Derby 的 full join，Informix 的 join 都在内存；没有 SQL 函数的日期级别在内存。
- `multi_distinct`：`sqlhelper.xml` 声明 Derby 不支持，但代码里没有读这个声明，Derby 照常下推多个 COUNT(DISTINCT)，结果正确。
- intersect、minus 的"保留重复行"在对话框里只对 union 可用，所以只测去重版；Oracle 上手写成不去重会生成 11g 不支持的 `INTERSECT ALL`。DATE 列在分组对话框里没有小时、分、秒级别，所以时间级别只测 TIMESTAMP 列（Derby 对 DATE 取小时会报错）。
- 运行时 worksheet 3 分钟没有心跳就被回收（`RuntimeSheet.isTimeout`）。`WorksheetTest` 现在每分钟刷新打开的 worksheet 的心跳（同产品前端的 `TouchAssetService.touchAsset`），单个 worksheet 不再受 3 分钟限制；日期分成 3 个 worksheet、join 按库分成 2 个是在此之前拆的，保留。

**成对对照（`WSPair_Spec.pairDates_<库>`、`pairNumbers_<库>`、`pairStrings_<库>`，`WSPairDst_Spec.pairDst_<库>`（单独 JVM），worksheet `DB/pairDates1_<库>`、`DB/pairDates2_<库>`、`DB/pairNumbers1_<库>`、`DB/pairNumbers2_<库>`、`DB/pairStrings1_<库>`、`DB/pairStrings2_<库>`、`DB/pairDst1_<库>`，由 `ws_pair_gen.py` 生成）：** 每个条件建两张表：下推版；内存版是同一张表，把条件和一个永不为真的隐藏脚本列条件用 OR 连起来，整组条件留在内存，作用在同一列上（plan 为 `where: false`；不用脚本列副本，因为 Oracle DATE 的副本会丢掉时分秒）。spec 逐对比较，差异只允许出现在白名单 `ALLOWED` 里（写明 bug 号或数据库规则）；每个库只存一个 `summary.txt` 作基线（每对保留的 PRODUCT_ID、下推还是内存、查询失败标为 failed），表文件移到导出目录的 `tables/` 下，不比较。第一批：用 SQL CASE 造的 TIMESTAMP、DATE、TIME 列（含重复值、NULL、午夜、闰日、毫秒、跨日、跨年，Oracle 的 DATE 带时分秒），以及真实的 PRODUCE_DATETIME、PRODUCE_DATE；运算为 =、one of、<、<=、>、>=、between、is null、starting with 及其取反；覆盖 7 个服务器库。第二批：同样造的 INTEGER（0、负数、重复值、±2147483647）、DECIMAL(12,4)（2.5 与 2.5000、1 与 1.0000、0.1、-0.0001、12345678.9999）、BIGINT（2^53 附近和 2^63-1，Oracle 为 NUMBER(19)）、REAL（0.5 精确，0.1、0.15 不精确，1E10），以及真实的 CATEGORY_ID；starting with 只在 INTEGER 和 CATEGORY_ID 上。第三批：VARCHAR（重复值、大小写、前后空格、空串、`%`、`_`、引号、文本 `null`）、CHAR(5)、真实的 DESCRIPTION 和布尔列（Oracle 为 NUMBER(1)，DB2 测试库上带 TRUE/FALSE 的 CASE 执行失败，不放），运算加上 contains、like。第四批：纽约 2021 年夏令时切换前后的时间戳（3 月 14 日 02:00～02:59 不存在，11 月 7 日 01:00～01:59 出现两次），用例执行时把 JVM 时区设为 America/New_York，结束后恢复。
- 结果（`202611300028` 构建）：时间戳、DATE 列全部一致，时间戳列也与按 SQL 语义独立算出的结果一致；is null 和取反对 NULL 的处理都正确。
- 不一致的（都在白名单里）：starting with 两边都错（#82270：下推时值被换成当前日期或时间；内存会先把像日期的值 `2020-02` 解析成日期）；测试用的 MySQL 驱动（Connector/J 5.1.48）读 TIME(3) 时丢掉毫秒，所以内存的 =、one of 把 00:00:00.500 当成 00:00:00（驱动规则）；MySQL 把 TIME(3) 的 CASE 表达式和 `{t}` 当字符串比较，等于边界值的行会丢失，IN 不返回任何行，属于数据库规则。
- 这几批发现、已在 `202611300028` 修复的：SQL Server 上 TIME 列的比较条件下推失败（#82475）；Oracle 的 DATE 带时分秒时下推精确比较、内存按天比较，开发定为两边都按天，下推改为区间（#82476）；内存比较 TIME 忽略毫秒、Informix 读 TIME 丢毫秒（#82477）；Oracle NUMBER(19) 在 2^53 附近内存按 double 比较（#82378）。
- 数字列：除下面几项外，下推与内存全部一致，也与按精确十进制语义独立算出的结果一致（含 2.5 = 2.5000、1 = 1.0000、2^53 附近的 BIGINT、2^63-1）。DB2 把 REAL 提升为 DOUBLE 再和条件值比较，0.1、0.15 不相等，其他库和内存都相等（数据库规则，同 8b 第 6 项）；数字列上的 starting with 是 #82270（double 类型的列上值变成 1.0；Derby、PostgreSQL、Informix 上对数字做 LIKE 直接报错）。
- 字符串和布尔列：内存的比较在 7 个库上一致：不区分大小写（`string.compare.casesensitive` 默认 false）、空格精确比较、空串算 NULL；CHAR 读入时去掉尾部空格（#82548），Oracle 除外（保留补齐空格，= / one of `ab` 两条路径都不匹配）。与下推的差异：大小写（Oracle、Derby、PostgreSQL、DB2、Informix 区分，已定为产品行为，#78887、#79386）；SQL Server、Derby、DB2、Informix 比较时忽略尾部空格，SQL Server 的 LIKE 也忽略，PostgreSQL 的 en_US 排序与二进制顺序不同（数据库规则）；内存的 is null 也匹配空串，下推不匹配（#82547，待开发决定；Oracle 的空串本身是 NULL）；Derby、PostgreSQL、DB2 的 LIKE `ab` 不匹配补齐空格的 CHAR，内存匹配（数据库规则）。`%` 作为 contains 的值、引号、文本 `null`、布尔列两边一致。
- 夏令时：7 个库结果相同。重复的一小时（秋季）两边都对；跳过的一小时（春季）里的时刻转成 JVM 时区的时间戳时被顺延一小时：下推时顺延的是条件值（= 02:30 一行不匹配，> 02:00 漏掉 02:30、03:00），内存里顺延的是读出的值（< 03:00 漏掉 02:00、02:30），两边各错一部分（#82579，待开发决定）。只在服务器时区有夏令时、数据落在跳过的一小时里时出现。
- Derby、DB2 的 TIME 没有小数秒；Informix 的 INTEGER 不能存 -2147483648（它表示 NULL），所以取值用 ±2147483647。每个库分成两个 worksheet，各在 3 分钟内跑完。

`WSOthers_Spec` 的 `ws group case check`（`@Ignore`）用到的 `wsCheck/ws1` 不在 zip 里，去掉 `@Ignore` 前要先补回。

## 6. 局限与待确认

**需要开发回答：**
1. `DateCondition` 能否改成可注入 `Clock`（决定 date in 能否不靠改系统时间测试）。
2. worksheet 层哪些组合"应当"下推：现状已写成测试，是否合理是产品判断。
3. 上传类型识别、`NumericRangeRef` 边界、排名并列的规则是否合理（现状已写成测试，见 4b-E）。
4. MV 对套在数据库表上的旋转表不做特殊处理是否有意（4b-I）。

**需要用户决定：**
- `ensure-db-server` 的等待和重试是否足够（严格模式下数据库不可用会让 CI 变红）。
- ws 的 CI 是否改为定时运行、失败挡合入、加入 Jenkins。

**严格模式的漏洞（G1）：** LIVE 模式下查询失败时，产品不抛异常，返回失败查询的占位表（数字 999.99 或 999，字符串 XXXXX，`AssetQuery.getDesignTableLens(vars, true)`），错误只作为一条警告（`common.table.getDataFailed`）。`WorksheetTest` 把占位表当正常结果导出，用例照常通过。现有基线里 `specialChar/sqlserver.txt` 就是占位行：2024-08 的基线有 11 行数据，2025-11-25 更新基线时变成占位行；原因是 SQL Server 测试库没有数据库 `test.1`（表 `"test.1".dbo."test.tb"` 不存在，`sys.databases` 里没有）；本地测试服务器与 CI 用同一镜像 `inetsoft-dbs-sqlserver:2017`，CI 上同样没有。暂不处理。vpm 的 `disable default connection in worksheet` 两个占位基线是有意的（禁用连接后查询应失败），它走 `AdditionalConnectionTest`，不经过 `WorksheetTest`。

**没验证的：**
- 严格模式后 CI 上的结果（只在本机 Windows 跑过）。
- 查询是否下推在 `DataComposition_Spec` 和第 5 节的多库样板里断言；`WSOthers_Spec`、`WSProperty_Spec`、`WSAsset_Spec` 和 `WSData_Spec` 的早期用例没有。
- 设计矩阵里约 88 个"不可合并"用例资产没有实现（含 Access、Sybase、Ingres 等 CI 没有的库）。
- `LIVE_MODE` 与 `RUNTIME_MODE` 只确认了行数上限的差别。
- 命名分组、变量、日期范围在 worksheet 里的实际用法；`InRange_Spec` 的范围名与 `DateCondition` 子类只按名字对应。
- 49 个未运行的 worksheet 只看了表结构，没有执行。
- 库 × 处理步骤的交叉统计没有做。

## 7. 已知 bug 对照

范围：Redmine "Product"、分类 "Worksheet Execution"、Bug、2025-11-01 至 2026-11-11 创建，共 118 条（`project_id=1`、`category_id=19`、`tracker_id=1`）。按标题粗分；覆盖情况只看 datatest 一侧。

**与数据结果直接相关的 27 条：**

| bug | 根因类别 | datatest 覆盖 |
|---|---|---|
| #81047（已修，stylebi #8051） | 脚本函数名与同表列名冲突 | 否 |
| #79997 | 脚本里与列同名的顶层变量 | 未验证 |
| #77999 | `new Date(field['…'])` | 否 |
| #73000 | 脚本引用另一个数据块 | 否 |
| #75662、#75698 | 公式数据改成分组后取不到 | 未验证 |
| #79841 | SQL 表 WHERE 里的内置变量与提示变量同时存在时 NPE | 部分 |
| #77860 | schema 限定表的表限定列 + 行数上限预览 | 否 |
| #75323、#75322 | 子查询条件取错列、SQL 报错 | 部分 |
| #74534 | 自动生成的笛卡尔 join 导致延迟 | 否 |
| #74213 | 查询没有继承 VPM | 未验证（vpm 模块） |
| #74100 | postgres 执行异常 | 部分 |
| #78225 | th_TH 区域下 Excel 日期早 543 年 | 否 |
| #74328 | 导入 vso 后数据缺失 | 未验证 |
| #80154 | Long 变量默认值是表达式时显示 3.0E9 | 否 |
| #77248 | join / 并集的子查询警告不显示 | 否 |
| #73485、#73375、#73368、#73322、#73134、#73422 | 快照导出导入、快照嵌入表、重启后数据丢失 | 否 |
| #79840、#73364、#73361、#73073 | 重命名与依赖传播 | 否 |

结论：27 条里没有一类有明确覆盖；最薄的是重命名与依赖传播、快照、提示信息、JVM 区域、Long 变量、脚本表达式的几种写法（G13）。

**不在 ws datatest 范围的 80 条**（另 Rejected 11 条不计）：

| 类别 | 条数 | 编号 |
|---|---|---|
| UI / 浏览器控制台 | 24 | #77023、#76941、#75845、#75317、#75314、#75258、#75228、#74920、#74737、#74434、#74407、#74200、#74199、#73997、#73573、#73553、#73551、#73488、#73414、#73269、#73268、#73181、#73093、#73019 |
| XSwapper / 内存交换 | 21 | #77877、#77830、#77710、#77693、#77685、#77683、#77682、#77676、#77655、#77653、#77652、#77649、#77638、#77636、#77635、#77623、#77622、#77608、#77593、#77591、#77579 |
| 并发 / 死锁 | 9 | #77874、#77873、#77681、#77311、#77301、#77273、#77223、#77215、#77158 |
| 数据源认证 / 缓存 | 7 | #77730、#77699、#77692、#77672、#76658、#75755、#75737 |
| 无状态会话 | 7 | #74884、#74739、#73736、#73735、#73631、#73571、#73076 |
| 其他（资产导入、权限、图表绑定） | 6 | #79843、#79842、#78053、#76236、#74108、#73121 |
| Worksheet MV（归 mv 模块） | 3 | #78452、#78340、#78339 |
| 损坏数据导入 | 3 | #77584、#77499、#77412 |
| 已拒绝（不计） | 11 | #78500、#78121、#77729、#77650、#75751、#75536、#74888、#73954、#73928、#73640、#73133 |

### 7b. 补单测和 datatest 时发现的缺陷

都已修复（版本 stylebi-2.1.0）；#82116 为 Resolved，其余 Closed。

| bug | 问题 | 修复 | 测试 / datatest |
|---|---|---|---|
| #81087 | cross join 行序取决于哪边先加载完 | `main` | `CrossJoinTableLensRowOrderTest`；`property_crossJoin.maxCellCount` 基线已更新 |
| #81091 | 连接列检查不阻止 hash、merge join（13.8 #80297） | `main` | `JoinLensesTest` |
| #81092 | `join.table.maxrows` 把表头算进上限（13.8 #80298） | `main` | `JoinLensesTest` |
| #81093 | `TextComparer.isAsciiOnly` 误判，中文不按拼音排序 | `main` | `SortSummaryFilterTest` |
| #81095 | 无原生函数的库里，一列为 NULL 时协方差、相关系数算错 | `main` | `AggregateFormulaStatSqlTest` |
| #81096 | 单行相关系数除零 | `main` | `AggregateFormulaStatSqlTest` |
| #81102 | 旋转表第一列重名时丢列丢数据 | `main` | `RotatedQueryTest`；3 个基线已更新 |
| #81105 | 数值分段脚本把 null 放进最后一段 | `main` | `NumericRangeRefBoundaryTest` |
| #81178 | `MonthsCondition` 对 Timestamp 内存判断与 SQL 不一致 | stylebi #8313 | `DateConditionBuiltinTest` |
| #81193 | #81102 修复后旋转表晚出现的名字被列上限截掉（回归） | stylebi #8092 | `RotatedQueryTest`；`condition2` 基线已更新 |
| #81220 | `CSVInfo` 用正则切 `\|` 首行，表头猜错 | stylebi #8226 | `CSVInfoDetectionTest` |
| #81229 | mongo 的 `ONE_OF` 让整个 where 留在内存 | stylebi #8270 | `PreAssetQueryConditionMergeableTest` |
| #81235 | 命名分组值或组名带单引号时 SQL 不转义 | stylebi #8236 | `NamedRangeRefGroupsTest` |
| #81236 | 只含 null 的命名分组生成空 `IN ()` | stylebi #8238 | `NamedRangeRefGroupsTest` |
| #80538 | 非 distinct union 加载中多算一行（原有） | stylebi #8209 | `UnionTableLensTest`、`SetOperationLensesTest`（stylebi #8643） |
| #82116 | 派生表的 SQL 文本被当表名，Oracle 上打开 worksheet 要几分钟（Resolved，datatest 已验证） | stylebi #8682 | `UniformSQLLegacyQuotedSubQueryTest`；`WSData_Spec.SqlQuery` 从约 340 秒降到 19 秒 |

## 8. 后续待做（G12 以外）

### 8a. G8、G11 发现的缺陷暴露的测试缺口

| 类别 | 缺陷 | 缺口 | 补法 |
|---|---|---|---|
| 同一操作下推与内存结果不同 | #82263、#82264、#82270、#82271、#82304、#82305、#82200 | 用例只跑一条路径对基线，两条路径不一致看不出来；G8 只手工挑了一部分场景 | 机械化成对对照：条件运算 × 列类型（字符串、整数、小数、日期、布尔）× 数据库，同一份数据各做一张下推表、一张内存表 |
| 内存比较器遇到混合类型 | #82263（Long 对小数按 long 比）、#82264（类型不同返回 IGNORED，保留所有行对）、#82378（超过 2^53 的 BigDecimal 按 double 比） | 单测只测同类型 | **已完成**（stylebi #9079）：等值 join（hash、merge 两个引擎）、非等值 join、distinct（排序、hash 两条路径）、union / intersect / minus、排序分组、条件，Integer、Long、Double、BigDecimal（含不同 scale）与 sql.Date、Timestamp、util.Date 两两组合，期望值按 SQL 语义。报为 #82620、#82621，都在 worksheet 上复现；#82263 也有用例。字符串键对数字键的等值 join 在 hash 引擎上不返回行、在 merge 引擎上返回部分行，但 worksheet 的 join 编辑器不允许类型不同的列建 join（`AssetUtil.isMergeable`），不报 |
| 少用数据库的方言 | ClickHouse 4 个（#82304～#82307）、Informix（#82290）、#82200 | 方言单测只断言生成的 SQL 文本，只有 Derby 真正执行；`sqlhelper.xml` 标为支持的操作在真实库上未必能执行（ClickHouse 的 union） | `sqlhelper.xml` 声明支持的每项操作在真实库上执行一次：7 个服务器库**已完成**（方言执行检查，第 5 节）；ClickHouse 待扩充测试数据后再做 |
| 小数位较多的大数 | #82977（vs 下推样板发现） | 成对对照和 8b 的大数只有整数（BIGINT、NUMBER(19)）和 DECIMAL(12,4) 的小值；`XBDDoubleColumn.toDouble` 对小数位 1～9 的 BigDecimal 用 `unscaledValue().longValue()`，有效数字超过 18 位时溢出（MySQL、PostgreSQL 上 BIGINT 的 Average 读成 -216172782113782.97） | 成对对照加一组 DECIMAL(38,4) 等小数位较多、有效数字超过 18 位的取值，以及 BIGINT 的 Average；读出的值与 JDBC 直接查出的比较 |
| 并发与共享状态 | #82290 | 内存 join、union 的两边在线程池里同时执行、共用一个 `VariableTable`，其中不只 `HINT_MAX_ROWS` | **已完成**：#82290 的修复（stylebi #8840）让每个并行成员用自己的 `VariableTable` 副本，带并发单测 `MemberQueryMaxRowsRaceTest`、`MemberQueryVariablesTest`；`VariableTable` 以外的共享状态未查 |

### 8b. 其他容易出问题的地方（按数据库语义推断；10 项都已在 7 个库上用 probe 验证）

1. **跨数据源的等值 join，数字键类型不同**：同一个值，Oracle NUMBER 读成 BigDecimal，MySQL INT 是 Integer，BIGINT 是 Long；跨源 join 只能在内存做，若哈希匹配不统一键的类型，`Integer(1)` 与 `BigDecimal(1.0)` 匹配不上，行静默丢失。**已验证，无问题**：跨库按 CUSTOMER_ID 的等值 join 6 组都是 35 行，按日期（DATE 对 TIMESTAMP）3 组都是 3 行。
2. **超过 2^53 的整数在内存处理**：BIGINT ID 在内存分组、去重、join、比较时若转成 double，相邻值合并，分组变少、join 多出行。#82099 只修了条件值的截断。**已验证，有问题**：值为 `CUSTOMER_ID + 2^53` 时，读成 Long（MySQL、PostgreSQL、DB2、Derby 的 BIGINT）在内存里分组、join、比较都正确；读成 BigDecimal（Oracle NUMBER、SQL Server numeric）时内存分组曾经 19 组（应为 35）、内存等值条件 3 行（应为 1），按 double 比较（#82378，`202611300028` 已修复，基线已更新）。同时发现：数值型 SQL 表达式列上的等于条件，值按字符串绑定（表达式列的 sqlType 是 VARCHAR），PostgreSQL 报错，MySQL 按 double 比较（#82379，`202611260547` 已修复，变量值同样修复）；分组列是 SQL 表达式而聚合不能下推（Median、Mode）时，SQL 文本曾按 JavaScript 执行，报错或在 Oracle 上静默按 double 算（#82381，已修复，`grpMode_*` 已放回，6 个库都是 35 组）。
3. **NULL 与取反条件**：SQL 里 `<>`、`NOT IN` 不返回 NULL 行，`NOT IN` 的列表含 NULL 时一行都不返回；内存里取反对 NULL 的处理没有用例。**已验证，无问题**：`<>`、not one of、not between 在 7 个库上下推与内存一致，NULL 都被排除（21、20、8、7 行，与手算一致）。
4. **NULL 排序位置与最大行数、Top N**：升序时 Oracle、PostgreSQL 把 NULL 放最后，MySQL、SQL Server、Derby 放最前，内存另有规则；配合最大行数或 Top N 时，下推和内存截出不同的行。**已验证**：升序时 MySQL、SQL Server、Informix 和内存把 NULL 放最前，Oracle、PostgreSQL、DB2、Derby 放最后，降序相反；属于数据库规则。同时发现：排序在内存做（如按脚本列排序）时，最大行数先作用到源查询，表保留的是数据库返回的前 N 行再排序，不是排序后的前 N 行，7 个库都一样（#82389，`202611260547` 已修复，基线已更新）。
5. **不区分大小写的库上做 GROUP BY、DISTINCT**：MySQL、SQL Server 默认把 'A' 与 'a'、'a' 与 'a ' 归为同一个值；G8 只测了条件，没测分组和去重，同一份数据可能得到不同的组数。**已验证**：下推分组时 Oracle、PostgreSQL、DB2、Derby、Informix 区分大小写，MySQL、SQL Server 不区分；尾部空格 MySQL、SQL Server、DB2、Derby、Informix 忽略，Oracle、PostgreSQL 不忽略；内存分组不区分大小写、保留尾部空格。属于已定的行为（#78887），文档补充为 #82382。带脚本列的去重曾被下推到 SQL、作用在隐藏列上，可见结果不去重（#82380，已修复）；修复后内存去重区分大小写、保留尾部空格（MIX 20 行），与内存分组不区分大小写（14 组）不一致。
6. **浮点列的等值条件**：REAL、Float32 存近似值（ClickHouse 上 2.718 读成 2.71799993），`= 2.718` 下推可能不匹配，内存比较若带容差则结果不同。**已验证**：单精度列上 one of 0.15，DB2 下推 0 行（REAL 提升为 DOUBLE 后比较），其他 6 个库下推和内存都是 2 行；属于数据库规则。
7. **时间精度与时区**：SQL Server DATETIME 精度约 3 毫秒，MySQL 默认不存小数秒，带毫秒的等值条件对不上；Oracle DATE 带时分秒，"等于某天"很少匹配；会话时区与 JVM 时区不同时，按小时、按天分组和夏令时切换日的下推与内存相差一小时或一天。**已验证，无问题**：按 Hour、HourOfDay 分组，7 个库下推与内存一致，无时区偏移（夏令时、毫秒见第 5 节成对对照，#82579、#82477）。下推的日期分组没有 ORDER BY，行序与内存（已排序）不同。PRODUCE_DATETIME 只有 Derby、Informix 有 12 点以后的时间，其他库都在 12 点以内，是测试库数据的差异。
8. **整数求和溢出**：SQL Server 对 INT 求 SUM 超出范围报错，其他库自动放宽类型，内存按 long 或 double 算。**已验证，有问题**：INT 列求和超过 2^31，下推在 SQL Server、DB2、Derby 上报溢出，Oracle、MySQL、PostgreSQL、Informix 和内存求和正确（#82390，`202611300028` 已修复，`sumInt_*` 已放回，7 个库结果相同）。查询失败时 SQL Server、DB2 显示失败前已读到的行加警告，不是占位表，第 8c 第 5 项的占位行检查发现不了。
9. **有并列值的排序加限行**：排序列有重复值时保留哪几行由数据库决定，下推与内存可能不同（#80446 只记了分组不排序的情况）。**已验证**：7 个库保留的行各不相同；做基线时排序要加唯一列。
10. **LIVE 数据缓存**：缓存键由 SQL 文本、变量等组成；变量改变、换用户或两个数据源执行同一段 SQL 时是否取到别人的结果，没有用例。**已验证变量部分，无问题**：同一 worksheet 的变量条件依次换成 NJ、NY、NJ、CA、NY，按产品方式刷新变量并重置、或每次新开沙盒，结果都正确（换用户、多数据源未测）。

viewsheet 的条件、过滤同样有下推和内存两条路径，做 vs 模块时一并检查。

### 8c. 建议顺序

1. stylebi 单测：8a 的混合类型比较器、内存 join 并发：**已完成**（2026-12-01，stylebi #9079；并发由 #82290 的修复和单测覆盖）。
2. 8b 的 10 项：**已完成**（2026-11-26，`202611252340` 构建）。第 1、3、7、10 项无问题；第 4、6、9 项是数据库规则；报为 #82378～#82381、#82389、#82390，文档 #82382。已做成样板：`WSMultiDB_Spec.crossSourceJoin`、`bigNumbers`、`nullSemantics`、`caseGrouping`、`numericEdge`、`hourGroup`、`variableCache`（worksheet 同名放在 `DB/` 下，由 `ws_8b_gen.py` 生成），基线保留缺陷的现状，修复后更新（#82389、#82378、#82380 已更新）；查询失败的表修复后放回（#82379、#82381、#82390 的表都已放回）；第 9 项的结果由数据库决定，不做样板。`numericEdge` 的 real_PostgreSQL 在 #82410 第二次修复后没有行（Float 按小数绑定，PostgreSQL 把 real 与 numeric 按 double 比较），报为 #83055，基线保留 2 行。
3. G12：**已完成**（2026-11-26，`202611260547` 构建），见第 5 节；报为 #82410、#82411，都已修复（`202611300028`），基线已更新、`gtTwo_*` 已放回。
4. 方言执行检查：7 个服务器库**已完成**（2026-11-26，第 5 节），ClickHouse 待扩充测试数据。
5. 机械化成对对照：条件运算（=、one of、<、>、<=、>=、between、null 及取反；starting with、contains、like 只在字符串列，数字、日期列各留一个代表）× 列类型（整数、小数、BIGINT、REAL、VARCHAR、CHAR、DATE、TIMESTAMP、TIME、BOOLEAN，缺的用 SQL 表达式造）× 7 个服务器库，取值压在 NULL、重复值、between 两端、大小写、尾部空格、REAL 的 0.1、带时分秒的 Oracle DATE、毫秒上。约 2400 张表，不逐表存基线：单独的 spec 直接比较每对下推与内存的结果，只允许白名单（写明 bug 号或数据库规则）里的差异，每个库导出一个汇总文件作基线；第一批做日期、时间戳、TIME：**已完成**（2026-11-27，`202611260547` 构建），见第 5 节；报为 #82475～#82477，#82270 补充了内存一侧的问题。第二批做整数、小数、BIGINT、REAL：**已完成**（2026-11-27），没有新问题，差异都是 #82270、#82378 和 DB2 的 REAL 规则。第三批做字符串、CHAR、布尔：**已完成**（2026-11-30，`202611300028` 构建），报为 #82547、#82548。第四批做夏令时：**已完成**（2026-11-30），报为 #82579。8b 第 4、6、9 项的数据库差异、第 7 项未测的毫秒和夏令时并入其中。
6. `ws_scan.py crosscheck` 的占位表检查：**已完成**。按产品占位表的规则（`XNodeMetaTable`：只有一行，字符串 X…，数字 999.99、999、99，布尔 true，日期取当前时间）检查基线根目录下所有 txt，新出现的报为 New。已知的只有 `specialChar/sqlserver.txt`（SQL Server 测试镜像里没有数据库 `test.1`，见第 6 节）；用在 vpm 上命中 3 个，都是有意的。查询在读取行时失败（如 #82390 的溢出）只留下部分行和警告，这种基线检查不出来。

### 8d. 成对对照和 vs 下推之后还缺的测试点（未做）

1. **条件拆开执行**：成对对照的 M 表把条件与永不为真的脚本列条件 OR 起来，只比较了全部下推和全部内存。AND 连接、一部分不能下推时走 `PreAssetQuery.mergeWhere`（能合并的进 WHERE，其余在内存），这条路径没有对照。补法：每对加第三张表，条件 AND 一个永远为真的脚本列条件，三张表互相比较；先挑各类型的代表运算做一批。
2. **问题类型 × 表类型**：成对对照只在绑定的物理表上做；同一类问题在不同代码路径各自出现，修一处不覆盖其他处（#82379 只修了 worksheet，vs 上仍有 #83026）。第 2 节下推分支清单里镜像、join、union、子查询、having 大多“未验证”。按格抽样，“未测”的格补样板：

   | 问题类型 | 已确认 | 无问题 | 未测 |
   |---|---|---|---|
   | 条件值的类型转换（PostgreSQL 必测） | SQL 表达式列（#82379，已修）；超过 2^53 的条件值（#82099，已修） | 物理列 | 镜像、join、union 结果表上的条件；分组后的条件（having）；子查询给的值 |
   | `''` 与 NULL | 内存 is null 匹配 `''`（#82547） | 物理列上的取反条件（8b 第 3 项） | 镜像、join、union 结果表；分组后的条件 |
   | 排序规则（大小写、尾部空格） | 分组、去重的库间差异（数据库规则，#82382）；带脚本列的去重（#82380，已修） | 物理列上的条件（G8） | join 键、union 去重、intersect / minus |
   | 日期函数下推 | WeekOfYear（#82200）；夏令时（#82579） | 其他日期级别 | 镜像、join 结果表上的日期分组 |
   | 大数与精度 | 超过 2^53 的 BigDecimal（#82378，已修）；小数位多的大数（#82977） | BIGINT 读成 Long 的分组、join、比较 | union、join 结果表上的大数 |

3. **SQL 表达式列单独作为一个维度**：#82379、#82381、#83026 都出在数值型表达式列的 sqlType 是 VARCHAR；成对对照只用表达式补缺的列类型。补法：数值、日期、布尔结果的表达式列 × 条件、分组、聚合、排序、去重、join 键，7 个库。
4. **字符串排序配合最大行数、Top N、排名**：8b 第 4 项只测了 NULL 的位置，第 5 项测了分组和去重；大小写、尾部空格、标点在 ORDER BY 中的顺序库间不同，加限行、Top N、排名时下推与内存截出的行可能不同。
5. **非 ASCII 字符**：成对对照的取值都是 ASCII。SQL Server NVARCHAR 列的条件值不带 `N''` 前缀会丢字符；MySQL `_ci` 排序规则把 é 与 e 当成相同，utf8 与 utf8mb4 对 emoji 不同；Oracle NVARCHAR2。内存比较没有这些规则。补法：取值加中文、带重音的字母、emoji，走条件、分组、去重、排序。
6. **两边同样错**：成对对照的 `summary.txt` 是第一次运行的结果，不是独立算出的期望值。条件值的解析和类型转换两条路径共用，这里错了两边一起错；vs 上的 #83022、#82974 就只有期望值能发现。补法：按第 2 节集合运算的做法，用 JDBC 取原始行、按 SQL 语义算出每对的期望行，每批每个库核对一次。

## 附：数据来源与复现

```
python .claude/workflow-shared/datatest-gap/ws_scan.py inventory ws/src/test/resources/config/wsStorage.zip ws/src/test/groovy/inetsoft/test/worksheet/cases/*_Spec.groovy
python .claude/workflow-shared/datatest-gap/ws_scan.py capability ws/src/test/resources/config/wsStorage.zip ws/src/test/groovy/inetsoft/test/worksheet/cases/*_Spec.groovy
python .claude/workflow-shared/datatest-gap/ws_scan.py flagcheck ws/src/test/resources/config/wsStorage.zip
python .claude/workflow-shared/datatest-gap/ws_scan.py dbmatrix ws/src/test/resources/config/wsStorage.zip <产品仓库>/community/core/src/main/resources/inetsoft/uql/sqlhelper.xml ws/src/test/groovy/inetsoft/test/worksheet/cases/*_Spec.groovy
python .claude/workflow-shared/datatest-gap/ws_scan.py crosscheck ws/src/test/resources/config/wsStorage.zip ws/src/test/resources/expectData ws/src/test/groovy/inetsoft/test/worksheet/cases/*_Spec.groovy
./mvnw package -pl commons -DskipTests && ./mvnw test -pl ws
./mvnw test -Pdbmatrix -pl dbmatrix   # 多库用例（WSMultiDB_Spec、WSPair_Spec、WSPairDst_Spec），改过 dbmatrix-storage.zip 后先 ./mvnw clean -Pdbmatrix -pl dbmatrix
# 更新基线：加 -Dupdate.baseline=true（导出文件写回 ws/src/test/resources/expectData，不比对）
# 删除过 spec 或基线、改过 wsStorage.zip 后先 ./mvnw clean -pl ws（zip 只在 target/test-resources/server/config-ws 不存在时导入）
```
