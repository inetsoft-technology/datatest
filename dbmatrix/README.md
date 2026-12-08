# dbmatrix 模块：用例与测试点

同一场景在每个测试库上执行，比较**下推到 SQL** 与**内存计算**的结果。何时运行、怎么运行见根目录 `README.md` 的 "dbmatrix Module"。worksheet 用例之外，viewsheet 的下推与内存对照（`docs/test-gap-assessment/vs-pushdown-plan.md`）也放在这里（第 5 节），共用 `dbmatrix-storage.zip` 里 `DB/` 下的 worksheet 和数据源。

库：Oracle、MySQL、Derby、PostgreSQL、SQL Server、DB2、Informix（7 个服务器库），ClickHouse 只有 `clickhouseSamples`，H2 只有 `h2Samples`。

## 1. 两种比对方式

| spec | 怎么建表 | 怎么判定 |
|---|---|---|
| `WSMultiDB_Spec`（31 个用例） | 每个库一组表 `<库>_<场景>`；多数场景配一张内存版 `<场景>Mem` / `NoSQL` / `Js`（条件或分组放在脚本表达式副本上，join、集合运算关闭合并） | 每张表一个基线，另有 `.plan.txt` 记录是否下推（`exportMergePlan`）；基线按 SQL 语义独立核对过，已知错误的结果保留现状并在用例注释里写 bug 号 |
| `VSSelPair_Spec`（25 个用例 × 7 个库） | 用例在代码里建 worksheet 和 viewsheet：P 是绑定表（选择下推），M 是同一张表副本上的镜像表、关闭 Merge SQL（选择在内存）；聚合用例在 P 和 M 上做同样的聚合；两边各有 selection list、selection tree、range slider（含组合值）、calendar、输入组件（给 ws 变量）、图表（含日期比较）或交叉表，以及表格 | 用例逐项选中列表里的每一项、按区间拖动 slider、或在日历上选日期（走 viewer 的选择服务和日历服务），比较两边表格的行；差异和与期望值（`EXPECTED`）的不同都要在 `ALLOWED` 里写明原因。每个库一个 `summary.txt` 基线（两边的列表、每项的行、P 是否真的走 SQL） |
| `WSPair_Spec`（3 个用例 × 7 个库）、`WSPairDst_Spec`（1 个用例 × 7 个库，夏令时） | 每个条件两张表，行相同：`<条件>_<库>` 下推；`<条件>Mem_<库>` 把条件与永不为真的隐藏脚本列条件 OR 起来，整组留在内存 | 用例自己逐对比较：结果必须相同，除非在 `ALLOWED` 里写明原因（bug 号或数据库规则）；白名单里的条目不再有差异时也算失败。每个库一个 `summary.txt` 基线（每对保留的行、是否真的走 SQL） |

## 2. 用例 × 库

✓ 表示该库有表；空白表示没有该库的表（见备注）。

| 用例 | Oracle | MySQL | Derby | PostgreSQL | SQL Server | DB2 | Informix | 来源 |
|---|---|---|---|---|---|---|---|---|
| setOperation | ✓ | ✓ | ✓ | ✓ | ✓ |  | ✓ | G11 |
| fullOuterJoin | ✓ | ✓ | ✓ | ✓ | ✓ |  | ✓ | G11 |
| statAggregate | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G11 |
| dateGroup | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G11 |
| dateGroupMonday | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | #82200 |
| maxRows | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G11 |
| nonEquiJoin | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G8 |
| stringCompare | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G8 |
| stringOps | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G8 |
| postCondition | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G8 |
| crossSourceJoin | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 8b |
| bigNumbers | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 8b |
| nullSemantics | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 8b |
| caseGrouping | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 8b |
| numericEdge | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 8b |
| hourGroup | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 8b |
| variableCache | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 8b |
| variableTypes / variableTypes2 | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G12（前 4 库 / 后 3 库） |
| subqueryConditions | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G12 |
| avgInteger | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | G12 |
| dialectSetOps | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 方言 |
| dialectJoins / dialectJoins2 | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 方言（前 4 库 / 后 3 库） |
| dialectOrderBy | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 方言 |
| dialectGroupBy | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 方言 |
| dialectDates | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 方言 |
| dialectTimestamps | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 方言 |
| dialectTimes | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 方言 |
| WSPair_Spec pairDates / pairNumbers / pairStrings，WSPairDst_Spec pairDst | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 成对对照 |
| VSSelPair_Spec selNull、rangeDates、rangeNumbers、calendar、selAgg、compositeSlider、mixedMerge、chartDate、brush、crosstabTotal、selNumbers、nullMeasures、exclude、inputVar、dateCompare、mv、multiBrush、ownFilter、zoom、xtabDetails、xtabMore、adhocFilter、assoc、drill、calc | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓（只有内存） | vs 下推计划 |
| clickhouseSamples | 只有 ClickHouse（`default.base_type`） |  |  |  |  |  |  | G8、G11 |
| h2Samples | 只有 H2（数据源 Access，H2 自带的 ORDERS、CUSTOMERS） |  |  |  |  |  |  | G11 |

G11 的 `setOperation`、`fullOuterJoin` 没有 DB2 的表；DB2 的集合运算和 full join 在 `dialectSetOps`、`dialectJoins2` 里。来源一栏对应 `docs/test-gap-assessment/ws.md` 的 G8、G11、G12、8b 和第 8 节（方言执行检查、成对对照）。

## 3. WSMultiDB_Spec 用例 × 测试点

"已知差异"只列基线里保留的、下推与内存或各库之间的不同：bug 号是产品缺陷，"规则"是数据库自身的行为。dateGroup、dateGroupMonday、dialectDates、dialectTimestamps 的基线对应 stylebi main community `9cd2efe70b`（2026-12-05 构建，含 #82200 的修复）。

| 用例 | 测试点 | 已知差异 |
|---|---|---|
| setOperation | union（distinct）、minus；两边都有 NULL 时集合运算把 NULL 视为相等并去重；记录各库是否下推 | — |
| fullOuterJoin | NULL 键不匹配；重复键（36 行不能被去重）；join 后再加条件；MySQL、Derby 没有 FULL JOIN 时走内存 | — |
| statAggregate | Sum、Avg、Count 忽略 NULL；全 NULL 组；样本方差、标准差（一个值为 0，#80342）；相关系数；Median、Mode 使整组聚合走内存 | DB2 整数列 Avg 下推为整数（规则，同 #76921） |
| dateGroup | WeekOfYear、DayOfWeek、Week、Quarter，下推与脚本列副本（内存）对照，15 个跨年日期 | — |
| dateGroupMonday | 同 dateGroup，组织属性 Week Start Day 为周一：WeekOfYear 仍下推，SQL 与内存都按周一分周；Week 改在内存算；DayOfWeek 不随周起始日变化 | — |
| maxRows | 带排序的 max rows、distinct + max rows、分组排序 + max rows、内存分组；作为子查询被 join 时的行限制 | 不排序的分组 + max rows 不放（保留哪些组由数据库决定，#80446） |
| nonEquiJoin | `>=` join：并列值；BIGINT 对小数；数字对字符串；大小写 | #82263 Long 对小数按 long 比较；#82264 不同类型时比较器忽略条件；大小写按库排序规则（#78887、#79386 文档） |
| stringCompare | =、starting with、contains、like 的大小写；尾部空格 | 大小写、尾部空格按库规则，内存不区分大小写、保留尾部空格（文档） |
| stringOps | like 中的反斜杠、`[...]`；starting with 中的 `_`；数字、日期列上的 starting with / contains；`''` 是否为 NULL | #82270 数字、日期列上的 starting with（修复只在条件对话框里拒绝这些运算符，已保存的 worksheet 照旧执行，待定）；Oracle 把 `''` 存为 NULL（规则）。#82271（`\`、`[`）和 #82491（数字列上的非数字值）已修，现在两条路径都不返回行 |
| postCondition | union 后分组，Sum 上的 post condition（HAVING）；union 在一边内部也去重 | — |
| crossSourceJoin | 跨两个库的等值 join（总在内存），键在两边读成不同 Java 类型（NUMBER/INT/DOUBLE，DATE/TIMESTAMP） | — |
| bigNumbers | 2^53 以上的值：分组、等值条件、两次相等、join 后分组、Mode | #82378 内存把 BigDecimal 当 double 比较；#82381 SQL 表达式分组加 Mode 把 SQL 当 JavaScript 执行 |
| nullSemantics | 取反条件（<>、not one of、not between）排除 NULL；NULL 在排序里的位置 + max rows | NULL 排在前还是后由库决定（规则） |
| caseGrouping | 大小写不同、带尾部空格的值：分组、distinct，下推与内存 | #82382 内存分组不区分大小写而 distinct 区分（文档待定） |
| numericEdge | REAL 列等值；INT 求和溢出 | DB2 REAL 对 DOUBLE 不匹配（规则）；#82390 下推求和溢出（SQL Server、DB2、Derby） |
| hourGroup | Hour、HourOfDay 分组，下推与内存（无时区偏移） | — |
| variableCache | 同一变量换值重复执行，LIVE 结果不能复用旧值的缓存 | — |
| variableTypes / variableTypes2 | 变量对话框提供的各种类型（Integer、Short、Byte、Long、Double、String、Float、多值、无值）作为条件值 | #82410 Float 变量在内存不匹配；#82378 |
| subqueryConditions | in / not in 含 NULL 的子查询；相关子查询；`>` 单行 NULL 子查询；`>` 多行子查询 | #82411 多行子查询下推被拒（只放内存版） |
| avgInteger | 整数列 Avg，下推与内存 | SQL Server、DB2 下推为整数（规则，#76921）；`formula.avg.keep.type` 见 ws 模块 `WSProperty_Spec` |
| dialectSetOps | `sqlhelper.xml` 声明的 union、union all、intersect、minus，含重复值和 NULL | — |
| dialectJoins / dialectJoins2 | 各种 join 类型，重复键；NULL 键的 inner、left、full join | — |
| dialectOrderBy | 按隐藏列排序、distinct + 排序、分组按组或按计数排序，配 max rows | — |
| dialectGroupBy | SQL 表达式分组（LOWER）；一个查询里两个 DistinctCount | — |
| dialectDates | DATE 列上的各日期级别 | — |
| dialectTimestamps | TIMESTAMP 列上的各日期级别 | — |
| dialectTimes | TIMESTAMP 列上的各时间级别 | — |
| clickhouseSamples | G8、G11 中在 ClickHouse 上不同的场景：大小写、通配符、尾部空格、空串、`>=` join、full join、集合运算、统计、top | #82263、#82264；#82307 协方差 SQL 被 ClickHouse 拒绝（该表不放） |
| h2Samples | G11 的日期分组（120 个订单的 WeekOfYear、DayOfWeek、Week、Quarter，另有脚本副本版）和 max rows（top、distinct、groupSort、groupMem，前三个与 CUSTOMERS 做 join）在 H2 上的执行路径和结果 | 不是差异：h2 没有日期函数、不支持 maxrows，分组、排序、限行都在内存做（plan 记录），结果与 JDBC 读出的数据独立计算一致 |

## 4. WSPair_Spec、WSPairDst_Spec 列类型 × 运算符

列由 SQL CASE 在 PRODUCT_ID 1-11 上造值（12-25 为 NULL），另有真实列。每个运算符同时测取反（`<条件>Not`）。✓ 表示有这一对。条件值不带毫秒（条件对话框没有毫秒）。各列取值的完整说明在 `ws_pair_gen.py` 开头。

| 列（前缀） | = | one of | < | <= | > | >= | between | is null | starting with | contains | like | 额外取值 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| TIMESTAMP（ts） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  |  | 闰日、跨日跨年、带毫秒的值；条件值 23:59:59 对 23:59:59.997（tsEqMs） |
| DATE（dt） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  |  |  |
| TIME（tm，Oracle 无 TIME 类型，不测） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  |  | 毫秒（库保留时） |
| 真实 PRODUCE_DATETIME（pdt） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  | ✓ |  |  |  |
| 真实 PRODUCE_DATE（pd） | ✓ | ✓ | ✓ | ✓ | ✓ |  | ✓ |  | ✓ |  |  |  |
| INTEGER（int） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  |  | 0、负数、重复值、±2147483647（intEqMax） |
| DECIMAL(12,4)（dec） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  |  |  | 2.5 与 2.5000、1 与 1.0000（decEqOne）、12345678.9999（decEqBig） |
| BIGINT 约 2^53（big） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  |  |  | 2^63 - 1（bigEqMax） |
| REAL（rl；MySQL 为 DOUBLE） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  |  |  | 0.5 精确，0.1（rlEqInexact）、0.15 不精确，1E10 |
| 真实 CATEGORY_ID（cat） | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |  | ✓ |  |  |  |
| VARCHAR(20)（vs） | ✓ | ✓ | ✓ |  | ✓ |  | ✓ | ✓ | ✓ | ✓ | ✓ | 大小写、前后空格、`''`、文本 `'null'`、`%` 与 `_`、O'Brien |
| CHAR(5)（ch；MySQL 为 VARCHAR） | ✓ | ✓ | ✓ |  | ✓ |  |  | ✓ | ✓ |  | ✓ | 补齐空格（#82548 已修：读入时去掉尾部空格，Oracle 除外）、大小写、前导空格 |
| 真实 DESCRIPTION（desc） |  |  |  |  |  |  |  | ✓ | ✓ | ✓ | ✓ |  |
| 布尔（bl；Oracle 为 NUMBER(1)，SQL Server 为 BIT；DB2 上 CASE 返回 TRUE/FALSE 会失败，不测） | ✓（true/false） |  |  |  |  |  |  | ✓ |  |  |  |  |
| 夏令时 TIMESTAMP（ds，JVM 时区 America/New_York） | ✓ | ✓ | ✓ |  | ✓ | ✓ | ✓ |  |  |  |  | 跳过的一小时（dsEqGap）、重复的一小时（dsEqDup） |

`ALLOWED` 中的差异（原因写在 `WSPair_Spec.allowed()`）：

| 原因 | 涉及 |
|---|---|
| #82270 日期、数字列上的 starting with（对话框已拒绝，已保存的 worksheet 照旧，待定） | pdSw、pdtSw、tmSw、tsSw、dtSw、catSw、intSw |
| #82547 内存 is null 也匹配空串（待开发决定） | vsNull（Oracle 以外） |
| #82579 夏令时跳过的一小时被移后一小时（待开发决定） | dsEqGap、dsOneOf、dsLt、dsGt |
| #78887 / #79386 内存不区分大小写，下推按库排序规则（文档） | vs 的比较和匹配；ch 的 =、one of、<、>、starting with、like；descLike 等 |
| 数据库规则：尾部空格（Derby、DB2、Informix、SQL Server）、Derby、PostgreSQL、DB2 的 LIKE 不匹配补齐空格的 CHAR（内存读入时已去掉尾部空格，#82548）、PostgreSQL en_US 排序、DB2 REAL 按 DOUBLE 比较、MySQL TIME(3) 按文本比较 | 见 `allowed()` |
| 驱动规则：测试用的 MySQL Connector/J 5.1 读 TIME(3) 丢毫秒 | tmEq、tmOneOf |

## 5. VSSelPair_Spec 组件 × 取值

selNull 的数据是 `pairStrings1_<库>` 的 VS 列（第 4 节）：abc 两行、ABC、'abc '、' abc'、`''`（Oracle 为 NULL）、a%c、a_c、O'Brien、文本 'null'、abd，产品 12-25 为 NULL。rangeDates 的数据是 `pairDates1_<库>` 的 TS（TIMESTAMP）、DT（DATE，Oracle 带时分秒）列，用 PRODUCT_ID 条件去掉 1999 年那一行（slider 最多约 1500 个刻度，跨 22 年时一个日刻度是 6 天），按小时时只留两天的行；期望行写在 `RANGES` 里。

| 用例 | 组件 | 操作 | 检查点 |
|---|---|---|---|
| selNull | selection list（单列） | 逐项选中，两边列表的并集 | 两边列表的项（下推列表是 SELECT DISTINCT）；每项两边的行；空项、文本 'null' 项与期望值 |
| selNull | selection tree（一层） | 同上 | 同上 |
| rangeDates | range slider（TS） | 日、时、月、年，上界包含（a..b）和不包含（a->b）；起止刻度不同（viewer 不允许同一刻度） | 上界包含时是下一单位减 1 毫秒：下一单位 00:00:00 的行（TS 5）不能被选入，SQL Server DATETIME 不进位；带毫秒的行（.997、.500） |
| rangeDates | range slider（DT） | 日、月，上界包含和不包含 | Oracle DATE 带时分秒时最后一天的整天 |
| rangeNumbers | range slider（数值：INT、DECIMAL(12,4)、REAL、BIGINT） | 上界包含和不包含；按 PRODUCT_ID 去掉离群值，让刻度为整数步长；BIGINT 只留 2^53 附近的行 | BIGINT 在 2^53 以上逐个取值（long 刻度，#82645 修复后），边界相邻的行精确比较；期望行写在 `NUMBER_RANGES` 里 |
| calendar | 单日历（TS、DT） | 单天、不相邻两天、相邻两天（合并成一个区间）、周（周日开始）、月、年 | 半开区间 [起点, 下一起点)；Oracle DATE 带时分秒的行按整天选中；期望行写在 `CALENDARS` 里，数据不过滤 |
| calendar | 双日历范围模式（TS、DT） | 两天、反向选择、两个月 | 从第一个日期到第二个日期的末尾 |
| selAgg | selection list，绑定 ws 聚合表（VS 分组、计数 PRODUCT_ID） | 分组列、计数列逐项选中 | 运行时是分组子查询外加 WHERE，一条 SQL；两边的分组（大小写、尾部空格）和每项的行 |
| selAgg | selection list，绑定 ws 聚合表（INT、DEC、REAL、BIGINT 的 Sum、Average，不分组） | 选中唯一的一项 | 每边选中自己的聚合值后仍是那一行（`AGG_NUMBERS`；两边聚合值本身的差异归 ws 成对对照） |
| compositeSlider | range slider，组合值 (VS, PRODUCT_ID) | 按 PRODUCT_ID 找刻度取区间（`COMPOSITE_RANGES`）：只含 NULL、NULL 到 `''`、`''` 到 ' abc'、大小写相邻、尾部空格、文本 'null'、全部 | 期望为两端刻度之间显示的产品 |
| mixedMerge | 两个 selection list：VS 和 vs 脚本计算字段 E（`field['VS']`） | 只选 VS、只选 E、两者同值（`MIXED`） | summary 的 split 表示可合并的条件下推、其余在内存（`PreAssetQuery.mergeWhere`） |
| chartDate | 图表：TS 按年、季、月、周、日、时、季度、月份、年内第几周、月内第几天、星期几、小时分组；Month 的 Top 3、Top 4（并列）、Bottom 2，带或不带 Others；DT 按月、周、日、星期几；INT 求和（超过 2^31）、平均 | 计数、求和、平均 PRODUCT_ID（`CHARTS`，期望按数据推出） | 每组的值、NULL 组；summary 的路径：sql 一条 SQL，rows 用 SQL 读行、内存分组（排名图表、Derby 不下推的级别），memory 全在内存 |
| brush | 图表（Month、WeekOfYear、HourOfDay、Month Top 3 带 Others、DEC、REAL、VS 的 named group：G = abc 和空值，H = ABC 和 abd）+ 同表的表格 | 逐点 brush（`VSChartBrushService`，`Count(...)^INDEX:<行>`）和 show details（`BRUSH_CHARTS`） | 每个点 brush 后表格的行、show details 的行，与按数据推出的期望比较；ALLOWED 按点给出（`brush:<图> <点>_<库>`、`details:<图> <点>_<库>`） |
| crosstabTotal | 交叉表（`intEq`，产品 INT_IDS）：INT 行，Sum、Count、Average、Distinct Count、Max、Min、Median；Top 2 / Top 3（边界并列）+ Others；INT 小计加 PRODUCT_ID 内层；总计开或关（`CROSSTABS`）；`tsEq` 上按 Year(TS) 分组的 Sum 加总计、Average 加或不加总计（`CROSSTAB_YEARS`，全部单元格与期望比较） | 打开 viewsheet 读交叉表 | 两边的全部单元格；总计、小计、Others 行与期望比较；summary 的路径：sql 下推 GROUP BY（总计、Others 在内存），rows 只读行，memory 全在内存 |
| selNumbers | selection list、selection tree：INT、DEC、REAL、BIGINT 列（`SEL_NUMBERS`） | 逐项选中（tree 逐个节点） | 期望为取值等于该项的产品（2.5 与 2.5000 同值），NULL 项为 12-25 |
| nullMeasures | 图表、交叉表（带总计，所有公式 / 只用能合并的公式 / Median、Mode、Variance、StandardDeviation）：DEC 按加入的 SQL 表达式维度 GRP 分 A（无 NULL）、B（部分 NULL）、C（全为 NULL）（`NULL_COMPONENTS`） | 打开 viewsheet 读取 | 每组每个度量的值与 `NULL_EXPECTED` 比较 |
| inputVar | Combo Box、Radio Button、Check Box（绑定 B 表的列）、Text Input、Slider、Spinner，目标是 ws 变量（`$(v<组件>)`），P_<组件>、M_<组件> 的条件为 `列 = $(变量)`（Check Box 为 one of）；列为 DEC、BIGINT、DT、TS（`INPUT_COLUMNS`） | 列表组件逐项选中，项值按浏览器拿到的样子发回（应用的 ObjectMapper 按 `ListInputModel.values` 的 `TimestampMillisSerializer` 写出：带毫秒的时间戳保留毫秒，超过 2^53 的整数为字符串，其他数值经 JS double）；Check Box 选一项、两项、不选；Text Input 输入数字、日期和非数字文本；Slider、Spinner 给数值（超出范围时被限制） | 变量的值和类型；两边的行与取值相等的产品比较（DT 按天）；Check Box 不选、Radio 选空白项时变量为空，条件被忽略（全部行）；Combo 选空白项时变量为字符串 ''（#83521） |
| dateCompare | 图表（按日分组，计数、求和、平均 PRODUCT_ID），TS 和 DT 各 8 种日期比较（`DC_CHARTS`）：标准时段按年、月、周，结束日固定（不用今天），包含或不包含当前时段；month to date、year to date、same day；自定义时段（一天的时段和跨两天的时段）；另有同一张表上两张各带日期比较的图表（`DC_SHARED`） | 每种比较一个 viewsheet；打开后读图表 | 比较重新分组后的每组的值，与 `DC_EXPECTED`（按数据推出）比较；summary 另记条件（每个时段一个 BETWEEN，与区间的条件 AND） |
| exclude | 图表（brush 的 7 张，另加不带 named group 的 VS）（`EXCLUDE_CHARTS`） | 逐点 exclude（`VSChartZoomService`，exclude = true），另有两个点先后 exclude | exclude 后图表剩下的点和计数（VS、named group 只比较剩下的行数，两边的点按库的大小写规则不同），与按数据推出的期望比较；Top 3 图重新排名，期望单独写出 |
| multiBrush | brush 的 Month、Month Top 3 带 Others、DEC、VS named group 图表，另加不带 named group 的 VS（`MULTI_BRUSH`） | 同时选中几个点（`Count(...)^INDEX:<行>`，点之间用两个反引号连接）后 brush 和 show details，先逐点点选，再用范围选择（`rangeSelection`，条形图为 `PHYSICAL_RANGE`，同一维度的点合成 ONE_OF，named group 由 `VSAQuery.replaceGroupValues` 展开） | 表格的行、show details 的行，与几个点的行的并集比较；summary 另记表格收到的 brush 条件 |
| calc | Calc 表（`CALCS`）：按 VS 分组计数、GRP 嵌套 VS 计数、VS 在行 GRP 在列计数（assoc 的数据）、按 GRP 对 DEC 求和与平均；布局按产品单测 `CalcTableVSAQueryPathAgreementTest` 的写法在代码里建 | 每个布局在 P、M 上各两张：quick 路径（布局转临时交叉表，P 上下推 GROUP BY）和 script 路径（表头加一个常量公式单元格，读明细在内存计算） | 同一边两条路径的单元格按顺序比较（`calc:`），排序后的行与期望比较（`calcrows:`，期望按数据的精确值写出）；路径用 `createCrosstabAssemblies` 检查（无公式的表必须转成临时交叉表，有公式的不能），summary 记临时交叉表的路径 |
| drill | ts：按 Year(TS) 的图表和交叉表（Count(PRODUCT_ID)）和表格；vs：brush 的 VS named group 图表和表格（`DRILLS`） | 在点上向下钻取（viewer 的 Drill Down，`VSDrillHandler.processDrillAction`，钻取的 handler 在用例里构造）：图表上 2020、NULL、2019 + 2020，钻取 2020 后再向上钻取，交叉表行表头上 2020、NULL；named group 的 G、H、G + H、普通成员 a_c | 钻取后图表、交叉表（换到 QuarterOfYear）和同表的表格，与按数据推出的期望比较；summary 另记钻取后的字段和 drill filter |
| assoc | 同一张 ws 表上两张 selection list：V（selNull 的 VS 或 DEC）和 G（加入的 SQL 表达式列 GRP：A = 产品 1、2，B = 3，C = 4，D = 6，E = 12-25，F = 其他，让 abc、ABC、'abc '、`''`、NULL 各在一组）（`ASSOC_SETS`） | 在 V 上逐项选择，再在 G 上逐项选择 | 另一张列表标为 compatible 的项，与表格剩下的行里出现的值比较（每边各自判定） |
| adhocFilter | viewer 的 Filter 加出的 ad hoc 过滤器（产品的 `ComposerAdhocFilterService.addTableFilter` / `addChartFilter`，viewsheet 里有 Selection Container）：nullMeasures 的数据（GRP 分 A、B、C）上表格列 DEC（范围滑块）、GRP（选择列表），图表的 Sum、Average、Count(DEC)、Count(PRODUCT_ID)，Sum、Average 交叉表的单元格（范围滑块，来源为组件本身，`VS_ASSEMBLY`）；selNull 的数据上表格列 VS（选择列表）（`ADHOC_RANGES`、`ADHOC_ITEMS`） | 过滤器加好后连同 viewsheet 存回；每个范围、每项重新打开后选择（滑块按刻度，`slide`） | 表格的行、图表剩下的组、交叉表剩下的组和总计，与按数据推出的期望比较；summary 另记 Selection Container 显示的当前选择 |
| ownFilter | 同一张 ws 表（P 直接绑定，M 为镜像）上三张图表、两张表格，各带或不带自身的过滤（组件的 Conditions，`OWN_FILTERS`） | 按顺序读取，再在新打开的 viewsheet 里倒序读取 | 每个组件只受自己的过滤，与期望比较；summary 记 ws 表 P 上残留的条件 |
| zoom | 图表（exclude 的 8 张，`EXCLUDE_CHARTS`） | 逐点 zoom（`VSChartZoomService`，exclude = false：点的条件加到图表自己的查询上，不取反），另有两个点同时 zoom | zoom 后图表剩下的点和计数，与按数据推出的期望比较（`ZOOM_EXPECTED`：zoom 到 Others 后 Top 3 图重新排名） |
| xtabDetails | 交叉表（brush 的 Month、Month Top 3 带 Others、DEC、VS named group 图表的维度，计数 PRODUCT_ID，带总计，`XTAB_DETAILS`） | 每行的表头单元格、计数单元格和总计做 show details（`BaseTableShowDetailsService.createCrosstabConditions` 生成条件） | 明细的行与该点的行（`BRUSH_CHARTS`）比较，总计为全部行 |
| xtabMore | 交叉表（`XTAB_MORE`）：VS 的 named group 计数；TS 按季 × 年、年内月份 × 季度、星期几 × 年、小时，DT 按周 × 年（日期维度在行和列上，带总计）；DEC 的 Sum、Average、Min、Max 带总计（不舍入）；按 DEC 值分组求和；VS 按计数降序 Top 2 + Others | 打开 viewsheet 读交叉表 | named group、DEC、Top 2 与期望比较，日期级别比较两边的全部单元格；summary 记路径（日期级别、named group、Top 2 为 sql，Derby 上部分级别在内存，DEC 的 Average 加总计为 rows） |
| mv | 同一 viewsheet 先不用 MV、再建 MV（`MaterializedViewResource`，full data、bypass VPM）后各跑一遍：selNull 的列表（字符串）、selNumbers 的 4 个列表（INT、DECIMAL、REAL、BIGINT）、rangeDates 的每个滑块（TS、DT）、chartDate 的图表（日期级别、Top N、Others、INT 求和超过 2^31）、nullMeasures 的图表和交叉表（度量含 NULL）、epoch（运行时在 tsEq 上加 SQL 表达式列：时间戳 EP、EQ 为 1970-01-01 00:00 UTC 及其后 0.5 秒、之前 1 秒、1950 年、2^31 秒、2^32 秒和 2^32+1 秒，日期 ED 为 1970-01-01、1969-12-31、1950-06-15，按 JVM 时区写成各库的常量） | 逐项选择、逐个范围、读图表和交叉表；另比较不选时 TP 的明细（所有列） | 用 MV 与不用 MV 的结果、各自与原用例的期望比较；断言 TP 读的是 MV（`MVQuery.getMVInfos`），summary 记下不读 MV 的组件（排名图表按设计不用 MV）；用完删掉 MV |

`ALLOWED` 中的差异（原因写在 `VSSelPair_Spec.allowed()`）：

| 原因 | 涉及 |
|---|---|
| #78887 / #79386 内存不区分大小写，下推按库排序规则；尾部空格、SQL Server 不区分大小写（数据库规则） | selNull 'abc'、'ABC'；mixedMerge vs abc |
| 数据库规则：下推的列表是 SELECT DISTINCT，按库的排序规则把项合并，内存列表里有、下推列表里没有 | MySQL、SQL Server 的 'ABC'；Derby、DB2、SQL Server 的 'abc ' |
| 数据库规则（#82382）：在库里分组按库的大小写、尾部空格规则，内存忽略大小写、保留尾部空格；Informix 上选择在内存执行（#82642），'ABC' 也选中 abc 组 | selAgg 的分组项和计数项（MySQL 以外） |
| #82976 聚合列的项是 double：位数多的平均值选中后没有行（BIGINT 求和超过 2^53 已修好） | selAgg：Oracle、MySQL 的平均值，DB2 的 dec average |
| #82976 修复带来的回归：REAL 聚合的项改按数值绑定（原来按字符串），下推选中后没有行（DB2 的 rl average 已修好） | selAgg：rl sum（PostgreSQL） |
| 拆分执行：VS = abc 在 SQL（按库规则），E = abc 在内存，结果是两者都保留的行 | mixedMerge both abc（Oracle、PostgreSQL、Derby、DB2） |
| #78887 / #82382 named group 成员的大小写、尾部空格按库规则 | brush vs named group（7 个库）；exclude vs named group G、H（7 个库：内存里 ABC 算进 G，exclude G 也去掉 ABC）；zoom vs named group G、H（7 个库）；xtabDetails vs named group G、H（7 个库）；xtabMore vs named group（MySQL、SQL Server、DB2）；drill vs chart G、H（7 个库）、G + H（MySQL、Derby、SQL Server、DB2） |
| #78887 / #82382 内存里 abc 与 ABC 是一组（3 行），下推的分组按库规则：Oracle、PostgreSQL 上 abc 单独一组（2），SQL Server 上 abc、ABC、'abc ' 一组（4） | xtabMore vs by count desc, top 2（Oracle、PostgreSQL、SQL Server） |
| #78887 / 数据库规则：abc 与 ABC 不区分大小写时是一个点（内存；MySQL、SQL Server 下推），exclude abc 也去掉 ABC、zoom 到 abc 也留下 ABC，没有 ABC 点 | exclude、zoom 的 vs 'abc'、'ABC'（7 个库） |
| 数据库规则：尾部空格，'abc ' 下推时不是单独的点（Derby 上与 abc 算在一起） | exclude、zoom 的 vs、vs named group 的 'abc '，exclude、zoom vs named group G + H，xtabDetails vs named group 'abc '、G（Derby、SQL Server、DB2） |
| #83055（PostgreSQL 已修好，DB2 未修好）：REAL 表达式列上的 Float 值按 Float 绑定，DB2 把 REAL 提升为 DOUBLE 比较，0.1 等不相等；#83026 修复前按字符串绑定能匹配 | selNumbers rl 的列表和 tree（DB2 上 -0.1、0.1、0.15、0.3333333、2.718） |
| #83027（Feedback，selection tree）：tree 没有 2^53+1 的节点，2^53 只选中产品 1、2，产品 3 选不到（Oracle、PostgreSQL 下推时节点在） | selNumbers tree big 9007199254740993（7 个库） |
| 数据库规则：Derby 上 DECIMAL 的平均截到 4 位小数 | nullMeasures chart（Derby） |
| #83521 Combo 的空白项保持为字符串 ''（#83268 修复后；Radio 的空白项为 null，条件被忽略）：数值列上下推等于 0，内存无行 | inputVar combo dec ''、combo big ''（7 个库） |
| #83522 Oracle 的 NUMBER(19) 读作 BigDecimal，#82378 修复后列切换为对象列时 2^53 的行是 Double，内存里 Long 2^53+1 与 Double 2^53 按 double 相等，选 2^53+1 也选中 2^53 的行 | inputVar combo、radio、check、text 的 big 2^53+1，selNumbers big 9007199254740993（Oracle） |
| 数据库规则：SQL Server DATETIME 列与参数按 datetime2 比较，存储的 .997 实为 .9966667 | inputVar combo、radio、text 的 ts .997（SQL Server） |
| #78887 / #82382 named group 成员的大小写、尾部空格按库规则（多点，点选和范围选择） | multiBrush vs named group G + H（Derby、SQL Server、DB2）、G + a_c、H + null（7 个库） |
| #83528 Calc 表 quick 路径把 ' abc' 排在最前、script 路径排在 'abc ' 之后；quick 路径按交叉表的规则分组（内存不区分大小写，下推按库的排序规则），script 路径按精确值 | calc grp > vs count、vs by grp count（7 个库，P 和 M）；vs count（7 个库的 M，P 上 Oracle、PostgreSQL 只有行序）；calcrows vs count（7 个库的 M，P 上 MySQL、Derby、DB2、SQL Server、Informix） |
| #83527 关联按字符串精确比较，过滤在内存不区分大小写、下推按库的排序规则：另一个变体的组在行里却不是 compatible | assoc vs VM 'abc'、'ABC'（7 个库）；VP 'abc'、'ABC'（MySQL、Informix），'abc'、'ABC'、'abc '（SQL Server），'abc'、'abc '（Derby、DB2） |
| #83416（待开发答复）用 MV 时 = 按原值精确匹配（大小写、尾部空格）；不用 MV 时下推按库的排序规则，DISTINCT 把变体合成一项 | mv str 'abc'（MySQL、Derby、SQL Server、DB2、Informix）、'ABC'（MySQL、SQL Server、Informix）、'abc '（Derby、SQL Server、DB2） |
| #83416（备注）MV 把 '' 存成 NULL，明细第 6 行显示 null | mv str rows（Oracle 以外 6 个库） |
| #83426 用 MV 时 REAL 的项是 float 扩成的 double（0.10000000149011612），选中后没有行（`9cd2efe70b` 上为保留所有行） | mv num:rl 的 -0.1、0.1、0.15、0.3333333、2.718 及其扩展值（MySQL 以外，MySQL 的列是 DOUBLE） |
| #83422 MV 的时间戳只到秒（.997、.500 显示为 .0），Oracle DATE 丢掉时分秒；范围选中的行、图表的分组不变 | mv range:ts*、chart:ts 的 rows（7 个库），range:dt*、chart:dt 的 rows（Oracle） |
| #83422（备注）MV 的时间戳是无符号整数秒、0 为 NULL：1970-01-01 00:00 UTC 及其第一秒内读回 NULL，2^32 秒读回 NULL，2^32+1 秒绕回 1970；按年范围选择漏掉这两行 | mv epoch ep values、eq values、rows、ep years 1950..1970（7 个库），ed values（Oracle，DATE 类型） |
| 不用 MV 一侧的已知差异，用 MV 时结果正确：Derby DECIMAL 平均截到 4 位（数据库规则） | mv nullm chart（Derby） |

基线和上表对应 stylebi main community `2cda72772d`（2026-12-08 构建）。#82200、#82639、#82640、#82643、#82645、#82974、#82975、#82977、#82978、#83007、#83008、#83009、#83022、#83026、#83027（列表）、#83028、#83179、#83180、#83222、#83267、#83268、#83269、#83276、#83277、#83278、#83441 已修复，#82976 的 BIGINT 求和已修复，对应条目已删除；#82941 修复后含超过 2^53 的 long 列的表不用 MV（mv 的 num:big 组断言 TP 不读 MV）。产品升级后上表的 bug 修复了，用例会因条目不再有差异而失败，届时删掉条目、更新 `summary.txt`。

`ALLOWED` 的条目按点、按项逐个列出（`brush:<图> <点>_<库>`、`num:<列> <项>_<库>` 等），一个条目只对应一个已知差异；没有条目的差异、不再有差异的条目、对应的点或项已不存在（从没被判定）的条目都让用例失败。

Informix 不支持 max rows，viewsheet 运行时在绑定表上加的镜像表不合并（`MirrorQuery.isSourceMergeable`），P 也在内存计算，summary 里 P 显示 memory（#82642，待开发答复）。

## 6. 维护

- worksheet 由 `.claude/workflow-shared/datatest-gap/` 的生成脚本写进 zip（生成链见该目录 README）：链的输出就是 `src/test/resources/config/dbmatrix-storage.zip`，再用 `ws_dbmatrix_split.py` 得到 ws 模块的 `wsStorage.zip`。改过 zip 要先 `./mvnw clean -Pdbmatrix -pl dbmatrix`。
- JVM 时区由 pom 固定为 Asia/Shanghai（`-Duser.timezone`，与 `test-dbmatrix.yml` 的 `TZ` 相同）：`VSSelPair_Spec` mv 的 epoch 组按时刻构造数据，summary 里的时间和年份随时区变化。
- 每个 spec 在新的 JVM 里运行（pom 里 `reuseForks=false`）：`WSPairDst_Spec` 把 JVM 时区设成 America/New_York，必须在该 JVM 读任何数据库日期之前设置；中途切换时，之前创建的对象保留旧时区，下推条件会整体偏移，所以不能和其他用例共用 JVM。
- `WorksheetTest`、`ViewsheetTest` 每分钟刷新打开的 worksheet、viewsheet 的心跳，单个 worksheet 不受 3 分钟限制。有的场景拆成两个 worksheet（`variableTypes2`、`dialectJoins2`，成对对照每类两个）是在此之前做的，保留。
- `VSSelPair_Spec` 重新打开 viewsheet 时先关闭上一个（`open`），每个用例结束时关闭最后一个（`cleanup`，`ViewsheetTest.closeVS`），并清掉测试上下文里会记录调用的 mock 的调用记录（产品测试配置的 `securityEngine` 每次权限检查都被调用，一个用例一个库约 15 万次）；`DatatestSpringDuplicateFixConfiguration` 的 mock 都是 `stubOnly`。否则整个 spec 在一个 `-Xmx2g` 的 JVM 里放不下（之前停在 inputVar，现在 25 个用例（含 mv）约 21 分钟）。其他模块的长时间运行同样受 `securityEngine` 的影响。
- bug 修复后：`WSMultiDB_Spec` 更新对应基线和用例注释；`WSPair_Spec`、`VSSelPair_Spec` 删掉 `ALLOWED` 的条目并更新 `summary.txt`。同时更新本文件第 3-5 节。
- 新增用例或测试点时，在本文件第 2-5 节补上对应的行。
- `VSSelPair_Spec` 的 worksheet、viewsheet 在运行时建好存进 storage（worksheet `DB/vsSelNull_<库>`、`DB/vsRange<列><单位>[Excl]_<库>`（含数值列）、`DB/vsCalendar<列>_<库>`、`DB/vsInputVar<列>_<库>`、`DB/vsDateCompare<列><序号>_<库>`、`DB/vsMV<组>_<库>`、`DB/vsMultiBrush<序号><表>_<库>`、`DB/vsOwnFilter_<库>`、`DB/vsAdhocFilter_<库>`、`DB/vsAdhocFilterVs_<库>`、`DB/vsAssocVs_<库>`、`DB/vsAssocDec_<库>`、`DB/vsDrillTs_<库>`、`DB/vsDrillVs_<库>`、`DB/vsCalcVs_<库>`、`DB/vsCalcDec_<库>`，viewsheet 在根目录：viewsheet 不能存进 worksheet 的 DB 文件夹），不在 zip 里。
