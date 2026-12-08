# vs 下推与内存一致性：分析与计划

## 目标

viewsheet 的数据最终来自 worksheet 表。vs 组件产生的条件、聚合、变量会走到下推（SQL）或内存，部分情况还走 MV。本文档逐条路径确认：条件长什么样、在哪一步决定下推，以及哪些取值会让下推和内存的结果不同。用例只看数据，不沿用现有 vs 用例的书签加 PNG 写法。

代码位置相对于 `stylebi/community/core/src/main/java/inetsoft/`，产品版本为 main `a9e00437bf`。标“推测”的是读代码得出、未经运行确认的结论。

## 1. 通用机制

### 条件放到哪

- `ViewsheetSandbox.refreshRuntimeConditionList`（`report/composition/execution/ViewsheetSandbox.java:4985`）收集各选择组件的 `getConditionList()`，用 AND 连起来。
- `setRuntimeConditionList`（:5066）按 `post = !isPlain() || !getAggregateInfo().isEmpty()`（:5092）决定位置：表是聚合表或交叉表时放到 post，否则放到 pre（WHERE）。pre 条件还会复制到引用这张表的子查询表（:5106-5140）。
- **已确认**：worksheet 表绑定到 vs 后，运行时改名为 `<表>_O`，上面加一张不带聚合的镜像表（`Viewsheet.createMirrorTable`），条件放在镜像表上，所以总是进 pre。绑定聚合表时，下推的是“分组子查询外面加 WHERE”：`select ... from (select ... group by ...) T_O where ...`，一条 SQL。post 分支只用于没有镜像的表（embedded、cube）。
- pre 条件之间只有 AND 时，`PreAssetQuery.mergeWhere` 把能合并的条件放进 WHERE，其余在内存执行；有 OR 时整组在内存。所以两个选择组件中一个不可合并（例如 vs 脚本计算字段）时，另一个仍下推。**已确认**（`mixedMerge`）：同一个值在两个列表上都选中，结果是 SQL 规则和内存规则各自保留的行的交集，比任一单独选择都少。
- 以下条件也追加到 pre：图表、表格自身的过滤，日期比较的区间（`getBoundTable` :1207-1228、`appendDateComparisonConditions` :1300-1318），zoom（`ChartVSAQuery.mergeZoomConds` :525-600）。**已确认无问题**（`ownFilter`）：同一张 ws 表上的图表、表格各带自身的过滤，每个组件只受自己的过滤，ws 表上不残留，读取顺序无关，7 个库两边一致；日期比较也不残留（#83276 已修，见 2.8）。
- brush 和钻取过滤作用到其他组件，经 `VSAQuery.applySharedCondition`（:656-735）。

### 下推的判定

- `AssetQuery.isSourceMergeable`（:890-898）：有运行时 MV 时为 false；否则取表的 Merge SQL 属性 `isSQLMergeable()`，就是 ws 表属性对话框里的 Merge SQL。
- `PreAssetQuery.isQueryMergeable0`（:3229）要求以下几项都能合并：数据源、pre 条件、post 条件、聚合、排名。
  - 条件（:3291、:1744）：每个属性必须是 SQL 列，或者是可合并的 `SQLExpressionRef` / `DateRangeRef`。
  - 聚合（:3691）：百分比、Mode、First、Last、Product、Concat、NthLargest、NthSmallest、NthMostFrequent、PthPercentile 不下推；Median 要看数据库是否支持；Derby 上整数列求平均不下推。
  - 分组（:3610）：time series、named group 不下推；SQL 表达式列只有支持表达式分组时才下推。
  - 排名（:3571-3602、:3901）：排名带 Others、嵌套分组上的排名、按数据列排名时，聚合不合并。
- `isMergePreferred`（:5154）：开启驱动数据缓存时，带选择条件的表不下推（表里有 SQL 表达式时例外）。测试环境未开缓存，不影响。
- 下推的 SQL 由 `ConditionListHandler`（`uql/jdbc/util/ConditionListHandler.java`）生成：
  - NULL 生成 `IS NULL`（:561）；
  - 不能精确表示的整数等值生成 `col <> col`（:572-588）。

### 内存比较

- `uql/Condition.evaluate`（:585）。
- 字符串比较按 `string.compare.casesensitive`，默认 false，即不区分大小写。
- NULL 运算符（:923-926）匹配 null、`""` 和字符串 `"null"`；SQL 的 `IS NULL` 只匹配真正的 NULL。

**控制内存那一份**：在绑定表的副本上建镜像表并关闭 Merge SQL，选择就在内存执行，数据仍由副本表下推读取（`VSSelPair_Spec` 已验证）。不能直接在绑定表上关闭 Merge SQL：SQL 表达式列会被当成脚本执行。

**运行时镜像**：viewsheet 运行时把绑定表改名为 `<表>_O`，再在上面加一张同名镜像表，选择条件放在镜像表上。所以选择能否下推取决于 `MirrorQuery.isSourceMergeable`：Informix 不支持 max rows，运行时的镜像表不合并，**Informix 上 viewsheet 的选择都在内存执行**，worksheet 预览则会下推（#82642，待开发答复）。

## 2. 各路径结论

### 2.1 Selection List

条件由 `uql/viewsheet/SelectionListVSAssembly.getConditionList`（:272）经 `VSUtil.createSelectionConditionList`（`uql/viewsheet/internal/VSUtil.java:689`）生成：

- 选一个值是 `=`，选多个是 `one of`，值按列类型转换。
- 选中项含 NULL 时生成 `(one of ...) OR col IS NULL`。
- TIME 列上，选中的每一秒生成 `>= t AND < t+1s`（:765-797）。
- 没有排除或取反模式；全选就是对所有列出的值做 `one of`。

列表本身的取值由 `AbstractSelectionVSAQuery.getTableAssembly`（:113-165）生成：去掉 pre 运行时条件，distinct 加升序；能下推时就是 `SELECT DISTINCT`。关联状态用 Java `equals` 比较（`SelectionSet.normalize`）。

| 风险 | 依据 | 下推与内存 |
|---|---|---|
| 空串与 NULL 合成一项，选中后生成 NULL 条件 | `SelectionListVSAQuery.java:182` 把 `""` 改成 null | **已修复**（#82640）：空白项下推为 `is null or = ''`，7 个库两边都得到 `''` 和 NULL 行 |
| 真实的字符串值 `"null"` 被当成 NULL | list 用 `Tool.getData(..., strictNull=false)`（:325-329）；tree 用 strictNull=true，运行时条件同样是 is null，原因未定位 | **已修复**（#82639）：7 个库 list 和 tree 都只选中文本 'null' 那一行 |
| 选择列表绑定聚合列（Sum、Average） | 聚合列在 vs 里是 double，选中项按 double 转换后用 `=` 比较 | **部分修复**（#82976，community `9200552005` 复查）：PostgreSQL 的查询不再失败；BIGINT 求和超过 2^53 两边都能选中；位数多的平均值（Oracle、MySQL，DB2 的 DECIMAL）选中后仍没有行。修复带来回归：REAL 聚合的项改按数值绑定，PostgreSQL 的 REAL 求和下推后选不中（DB2 的 REAL 平均在 `9cd2efe70b` 已修好） |
| 选择列表绑定数值列（INTEGER、DECIMAL、REAL、BIGINT） | 选中值按列类型转换后用 `=` 比较 | **已确认**（`selNumbers`）：DB2 上 REAL 表达式列的 0.1 这类项下推选不中（#83055，PostgreSQL 已修好；DB2 把 REAL 提升为 DOUBLE 与 Float 值比较，ws 的 numericEdge 按数据库规则处理，待开发决定）；其他库、其他取值两边都对。**已修复**（`6ed9cd483b`、`9200552005` 复查）：值经运行时镜像按字符串绑定（#83026），MySQL 上 float 列的项被丢掉（#83028），2^53 与 2^53+1 在列表里合成一项（#83027；Oracle 下推的列表里 2^53+1 排在 2^53 前面，行正确） |
| 大小写、尾部空格 | 不 trim、不转大小写 | **已确认**，与 ws 成对对照相同：Oracle、PostgreSQL、DB2、Derby 下推区分大小写，内存不区分；Derby、DB2、SQL Server 忽略尾部空格（#78887 和数据库规则） |
| 列表取值与选中后的过滤对不上 | 下推的列表是 SELECT DISTINCT，按数据库排序规则 | **已确认**：MySQL、SQL Server 的列表没有 'ABC'，Derby、DB2、SQL Server 没有 'abc '（合进 'abc'），选 'abc' 时这些行也被选中；内存列表各项都有。数据库规则 |
| 时间戳值丢毫秒 | 取值字符串格式为 `yyyy-MM-dd HH:mm:ss`（`CoreTool.java:1750`） | 推测：带毫秒的行两边都匹配不上；SQL Server DATETIME 精度为 3 毫秒，结果可能还不同 |

### 2.2 Selection Tree

`uql/viewsheet/SelectionTreeVSAssembly.java:542-700`。

- 列模式：每层生成 `col = v AND (下层条件)`，再用 OR 连接。转换值时 `strictNull=true`，NULL 用 `__null__` 表示，`""` 保持 `""`，与 Selection List 的处理不同。
- ID 模式：同 Selection List。

**风险**：同一列在 list 和 tree 上选“空”，生成的条件不同；tree 的 `__null__` 在 SQL 和内存里分别怎么处理，要用样板确认。

### 2.3 Range Slider（TimeSlider）

`uql/viewsheet/TimeSliderVSAssembly.getConditionList`（:669）经 `RangeCondition`、`RangeConditionListCreator` 生成 `col >= min AND col <(=) max`：

- 下界总是包含；上界看 `isUpperInclusive()`，组合 slider 总是包含。
- 组合 slider 生成按字典序展开的条件树，带 `IS NULL` 分支；判断 NULL 时把 null、`""`、`__null__` 都算作 NULL（:288）。
- 滑块的 min/max 来自一个 MIN/MAX 聚合查询（带 `IS NOT NULL`，`TimeSliderVSAQuery.java:203-228`），或者来自 MV 元数据（数值按 DOUBLE）。刻度按小数位四舍五入（:1215-1311）。
- 组合 slider（绑定字符串列时，单列也是组合 slider）的刻度是各行取值的组合，在 Java 里排序（忽略大小写）。

| 风险 | 依据 | 下推与内存 |
|---|---|---|
| 数值刻度和边界是 Double | `parseNumber` 返回 `Double`（:720） | **已修复**（#82645，community `aa77dc496d` 复查）：BIGINT 刻度为 long，2^53 以上逐个取值，7 个库两边都对 |
| 时间戳上界为 `下一单位 - 1ms`，类型是 `java.util.Date` | :1227-1254 | **已确认无问题**（7 个库，日、时、月、年）：下一单位 00:00:00 的行不被选入，SQL Server DATETIME 不进位 |
| DATE 列的上界被转成 `java.sql.Date` | `RangeCondition.getFixedDateValues` | **已修复**（#82643）：上界包含时改为下一天的半开区间，Oracle DATE 当天带时分秒的行两边都选入 |
| 组合 slider 第一列为 `''` 的刻度 | `TimeSliderVSAQuery` 拼值时 `vstr` 为空就不加 `::` | **已修复**（#82974，community `6ed9cd483b` 复查）：刻度保留分隔符，区间把 `''` 当作值，7 个库两边都与期望一致 |
| 组合 slider 的字符串区间 | 刻度按 Java 忽略大小写排序，条件是字典序 `>`、`<` | **已修复**（#82975，`7de2cc5c2c` 复查）：字符串区间改在内存执行，7 个库两边都与刻度一致 |
| 刻度数有上限 | 约 1500 个 | 数据跨 22 年时一个日刻度是 6 天，选不到单独一天；与下推无关 |
| viewer 不允许起止在同一刻度 | `vs-range-slider.component.ts` | 上界包含时最少选两个单位；用例按此取区间 |
| 刻度四舍五入 | :1215-1311 | 推测：边界落在两个刻度之间时，两边边界相同，结果一致；需要关注的是边界值本身 |

### 2.4 Calendar

`uql/viewsheet/CalendarVSAssembly`：

- 选中的每一天、周、月、年生成半开区间 `col >= start AND col < nextStart`（`appendCondition` :216-241）。相邻区间会合并，多段之间用 OR 连接。
- 区间端点按 JVM 默认时区（`new GregorianCalendar()`）计算；周的起始日取 `Tool.getFirstDayOfWeek()`。
- 端点类型（`convertToSqlDate` :1117）：DATE 列用 `java.sql.Date`，TIME_INSTANT 列用 `java.sql.Timestamp`，其他类型用 `java.util.Date`。

| 风险 | 依据 | 下推与内存 |
|---|---|---|
| Oracle DATE 带时分秒 | 半开区间，端点是 `java.sql.Date` | **已确认无问题**（7 个库；单天、不相邻两天、相邻两天合并、周、月、年，双日历范围及反向选择）：两边都按整天选中 |
| 数据库会话时区与 JVM 时区不同；夏令时切换日 | 端点按 JVM 时区计算 | 未测：切换发生在 02:00，零点总存在，端点不受影响；时区不同的服务器库测试环境里没有 |
| 周的起始日 | `getFirstDayOfWeek`，默认周日 | **已确认**：第 5 周为 2020-02-23 至 02-29，两边一致 |
| 双日历的范围模式 | :667-704；:686 用 `limitRangeMax` 和 `min` 比较 | 代码可疑但无可见影响：`limitRange` 是数据最大日期的下一天，上界不截断时后面没有数据，区间整个在数据之后时两种写法都得到空结果。不报 bug |

### 2.5 图表、交叉表的聚合

**图表**：`ChartVSAQuery.getTableAssembly`（:1219 起），下推的判定在 :1747-1898。

- 可以聚合再聚合（aoa）、分组能下推（`DataVSAQuery.isGroupSupportPushdown` :235），并且有百分比、排名或可合并的聚合计算字段时：基表保留 GROUP BY 并下推，排名、百分比、Others 在镜像表 `TABLE_VS<name>_mirror` 里用内存计算（:1812-1856）。
- 有排名或百分比但不能 aoa 时，不用 MV（:1859-1868）。
- **已确认**（`chartDate`）：不带排名的日期分组图表下推为一条带 GROUP BY 的 SQL（Informix 除外，#82642）；带 Top N 的图表（聚合含 Average，不能 aoa）只用 SQL 读明细行，分组、排名、Others 都在内存，7 个库都是这样。

**交叉表**：`AbstractCrosstabVSAQuery.pushDownAggregate`（:1431）。

- 不能 aoa，且有 post 条件、组合计或公式不能下推时，聚合不下推（:1435-1440）。
- 总计、小计、Top N、Others 始终由 `CrossTabFilter` / `SummaryFilter` 在内存计算（:643-720）。下推时它们处理的是数据库算好的部分聚合；不下推时处理的是原始行。
- **已确认**（`crosstabTotal`）：公式都能合并（Sum、Count、Max、Min）时，GROUP BY 下推，总计、Others 在内存补上；有 Average、Distinct Count、Median 又显示总计时只用 SQL 读行；Average 不显示总计时下推。M 一侧都在内存。**无问题**（`xtabMore`）：日期级别放在行和列上（季 × 年、年内月份 × 季度、星期几 × 年、小时，DT 的周 × 年）带总计，7 个库两边一致；DEC 的 Sum、Average、Min、Max 加总计按存储值精确，与期望一致；VS 的 named group 计数与期望一致（成员的大小写、尾部空格按库规则）；按计数降序的 Top 2 + Others，下推按库规则分组（Oracle、PostgreSQL 上 abc、ABC 分开，SQL Server 上 'abc ' 也合进来），数据库规则。**已修复**（#83022，`6ed9cd483b` 复查）：聚合不下推时（Average、Median、Distinct Count 等加总计），行维度 `Year(TS)` 曾被当成原始 TS 列查找，每个时间戳一行；现在 3 张按年的交叉表 7 个库都与期望一致。总计、Top N 的样板用 INT 列做维度。

**日期分组**：`uql/asset/DateRangeRef.getExpression`（:1040-1150）把分组级别映射到 `sqlhelper.xml` 里的函数。

- DAY_OF_YEAR、WEEK_OF_MONTH、整周这几个级别直接走内存（:1121-1132）。
- 周起始日不是周日时，WEEK 级别也走内存（:1046-1050）。

| 风险 | 依据 | 下推与内存 |
|---|---|---|
| WeekOfYear | Oracle `to_char(..,'WW')`、MySQL `week()+1`、SQL Server `datepart(week)` | **已修复**（#82200，`9200552005` 复查）：图表、brush、exclude 在 7 个库上两边一致；Derby 在内存 |
| DATE 列上的 Week | SQL Server 的周表达式是 `日期 - datepart(dw, 日期) + 1` | **已修复**（#83278，`2cda72772d` 复查）：原来 SQL Server 不允许 DATE 减数值，DATE 列按周分组下推时查询失败；现在 SQL Server 上图表、日期比较、交叉表两边一致 |
| NULL 日期分到哪一组 | Derby `hour_part` 遇到 NULL 返回 0（sqlhelper.xml:436） | **已修复**（#82978，`7de2cc5c2c` 复查）：Derby 按 HourOfDay 下推时 NULL 行归入 NULL 组；7 个库各级别 NULL 组两边一致 |
| 整数列求平均 | DB2、SQL Server 下推得到整数 | **已修复**（#83222，`2cda72772d` 复查）：下推的整数列平均改为保留小数，DB2、SQL Server 上图表、日期比较、交叉表、聚合列上的选择两边一致；Derby 整数列求平均不下推 |
| INT 求和溢出 | | **已确认无问题**：和超过 2^31 时 7 个库两边都正确 |
| 其他日期级别 | | **已确认无问题**：年、季、月、周、日、时，季度、月份、月内第几天、星期几，TIMESTAMP 和 DATE（Oracle 带时分秒）两边都与期望一致 |
| Top N 并列、Others | 图表的排名在内存（见上） | **已确认无问题**（图表）：Top 3、Top 4（三个月并列）、Bottom 2，带或不带 Others，两边一致；交叉表另见 vsCrosstabTotal |
| 总计 | 对部分聚合再聚合与对原始行聚合 | **已确认无问题**：总计、小计、Top N + Others（含边界上的并列，保留排序在前的值）7 个库两边一致、与期望一致；不能合并的公式加总计时不下推，不会出现平均的平均。DB2 上整数列的平均取整（数据库规则） |
| 计算字段、named group、表达式分组列 | 不可合并时整块回到内存 | 表达式列的 SQL 被当 JavaScript 执行（ws #82381、#75698） |

### 2.6 交互：brush、zoom、exclude、show details、钻取

- 图上选中的点由 `ChartVSSelectionUtil.getVSSelection`（:70）转成条件，见 `ChartVSAssemblyInfo.getConditionList`（:254）和 `createCondition`（:726-849）。
  - 属性是分组列。日期分组的点生成的是在分组值上做等值，例如 `Month(date) = 2024-03-01`，不是日期区间。能否下推取决于那个 `DateRangeRef`。
  - 空值或 null 生成 NULL 运算符。
  - Others 在没有展开时保留字面值 `"Others"`（:773-780）。
  - 非整数数值生成 `BETWEEN v-0.0001 AND v+0.0001`。
- exclude 经 `ConditionUtil.negate`（`uql/asset/internal/ConditionUtil.java:48`）取反，每个非 NULL 项都加上 `OR col IS NULL`。
- show details：图表在 `ChartVSAQuery:1661-1691`，交叉表在 `AbstractCrosstabVSAQuery:1302-1357`，都会去掉聚合；named group 由 `VSAQuery.replaceGroupValues`（:786-1000）展开。
- 钻取用同一个 `getConditionList(VSSelection)`（`VSChartDrillHandler` :110-132）。

| 风险 | 下推与内存 |
|---|---|
| exclude 空值点 | **已确认无问题**（`exclude`）：NULL 点取反为 `IS NOT NULL`，`''` 行两边都保留；`''` 点只去掉 `''` 行；日期、数值、Others 点（含 exclude 后 Top N 重新排名、两个点先后 exclude）7 个库两边与期望一致 |
| exclude named group 的点 | **已修复**（#83179、#83180，`2cda72772d` 复查）：含空白成员的组 G 被 exclude 后，G 和它的 NULL、`''` 行一起去掉，7 个库两边与期望一致（Oracle 下推也是）；剩下的差异是成员的大小写、尾部空格规则（#78887、#82382） |
| brush 按周或按小时分组的点 | **无问题**（`brush`）：brush 条件用同一个日期函数下推。WeekOfYear 的点和选中的行 7 个库两边一致（#82200 已修复）；Derby HourOfDay 的 NULL 点已一致（#82978 已修复）；月份点 7 个库一致 |
| brush 小数点用 ±0.0001 | **已修复**（#83008，`6ed9cd483b` 复查）：原来误差是 float 的 0.0001，DB2 上 brush 2.5 时把 2.4999、2.5001 也选中；现在 7 个库只选中该点 |
| brush 整数值点 | **已修复**（#83007，由 #83026 的修复解决，`6ed9cd483b` 复查）：DECIMAL、REAL 表达式列上 0、1、100 等点原来按字符串值下推，PostgreSQL 查询失败 |
| 未展开的 Others | **已确认无问题**：brush Others 点选中被归入 Others 的行，7 个库两边一致 |
| named group 的空值成员 | **已修复**（#83009，`7de2cc5c2c` 复查）：成员 `''` 下推正确，`''` 行在组内；剩下的差异是成员的大小写、尾部空格按库规则（#78887、#82382） |
| 多点 brush、show details | **无问题**（`multiBrush`）：点选（Ctrl）几个点得到 OR 连接的条件；范围选择在条形图上是 `PHYSICAL_RANGE`，同一维度的点合成 ONE_OF（日期分组值、整数为 IN，小数 BETWEEN 和 NULL 点保留 OR）。月份、Others + 月份、DEC、字符串的点两种选法 7 个库两边与期望一致；named group 的其余差异是成员的大小写、尾部空格规则（#78887、#82382） |
| named group 的 null 项（`VSAQuery:902`） | **已修复**（#83441，由 #83179 的修复 `3adf5e5907` 一并解决，`2cda72772d` 复查）：范围选择含空白成员的组（G = abc、''）和其他点时，原来空白成员的 IS NULL 与 ONE_OF 用 AND 连接、没有行；现在用 OR 连接，与点选结果相同，7 个库 brush 和 show details 一致 |
| show details | **已确认**：每个点的明细与 brush 选中的行相同（上面几条同样出现） |
| zoom | **无问题**（`zoom`）：zoom 与 exclude 同一服务，点的条件加到图表自己的查询上、不取反。8 张图逐点 zoom、两个点同时 zoom，7 个库两边与期望一致；zoom 到 Others 后 Top 3 图重新排名，正确；VS 的点按库的大小写、尾部空格规则（#78887） |
| 交叉表的 show details | **无问题**（`xtabDetails`）：Month、Month Top 3 + Others、DEC、VS named group 的行，表头单元格、计数单元格、总计的明细与 brush 的行一致（`BaseTableShowDetailsService.createCrosstabConditions`），7 个库两边一致；named group 的差异是成员的大小写、尾部空格规则 |

### 2.7 输入组件作变量

- viewer 改值走 `VSInputService.applySelection0`：先按组件的数据类型 `Tool.getData` 转换，再由 `refreshVariable` 放进 `VariableTable`。Check Box 选一项时是单个值，选多项才是数组，不选时为空；变量为空时条件被忽略（`Condition.replaceVariable`），显示全部行。
- 值的类型：
  - Combo、Radio、Check Box 绑定列时，项是列的值（`InputVSAQuery` 内存 `DistinctTableLens`），类型按列类型；项经应用的 ObjectMapper 发给浏览器，再原样发回：日期写成不带毫秒的 `yyyy-MM-dd HH:mm:ss`（`ThirdPartySupportModule`），数值在浏览器里是 JS double；
  - Text Input 目标是变量时数据类型是 string（列选项不改类型），变量值是输入的 String；
  - Slider、Spinner 是 Double，限制在 min/max 之间。
- 变量进入 ws 条件后，与 ws 条件一样下推或在内存执行。

| 情形 | 结论 |
|---|---|
| Combo、Radio、Check Box 绑定 DECIMAL、DATE 列，逐项选中 | **无问题**（`inputVar`）：7 个库两边一致且等于期望；Oracle DATE 带时分秒时，类型为 date 的列两边都按天比较 |
| 同上，TIMESTAMP 列带毫秒的项 | **已修复**（#83267，`2cda72772d` 复查）：列表模型的值改由 `TimestampMillisSerializer` 写出，.500 的项保留毫秒，选中自己的行 |
| 同上，BIGINT 列超过 2^53 的项 | **已修复**（#83268，`2cda72772d` 复查）：超过 2^53 的项写成字符串，原样发回，7 个库选中自己的行（Oracle 内存一侧见 #83522）。**已确认**（#83521）：Combo 的空白项保持为字符串 `''`，变量是 `''`（Radio 的空白项为 null，条件被忽略）；数值列上下推等于 0、内存无行，日期列两边无行，7 个库相同 |
| Text Input 给数值变量 | **已修复**（#83269，`2cda72772d` 复查）：变量仍是 String，内存一侧按数值精确比较，2^53 与 2^53+1 分开；非数字文本 'abc' 两边都没有行。**已确认**（#83522）：Oracle 的 NUMBER(19) 读作 BigDecimal，#82378 的修复后列切换为对象列时 2^53 的行变成 Double，内存里 Long 2^53+1 与 Double 2^53 按 double 相等，选 2^53+1 也选中 2^53 的行（选择列表、Combo、Radio、Check Box、Text Input 相同；下推正确） |
| Slider、Spinner 给 DECIMAL、BIGINT 变量 | **无问题**：两边一致；超出范围的值被限制到 max |
| SQL Server DATETIME 列与 .997 的值 | 数据库规则：参数按 datetime2 比较，存储的 .997 实为 .9966667，下推选不中 |

### 2.8 日期比较

- 每个时段生成一个 BETWEEN 条件（`DateComparisonInfo`），时段之间 OR，再与区间（to date、same day 等）的条件 AND，追加到绑定表的 pre 条件，可以下推。
- 标准时段的终点是结束日 23:59:59.999；结束日可以固定（不用今天）。区间默认不包含结束日：to date 是结束日的前一天。
- 设计值（`setDateLevelValue`、`setPreCountValue`、`setLevelValue` 等）运行时会重新求值，代码里建日期比较要用设计值，与对话框相同。

| 情形 | 结论 |
|---|---|
| 标准时段（年、月、周，包含或不包含当前时段）、month to date、year to date、same day，单张图表，TIMESTAMP 和 DATE 列 | **无问题**（`dateCompare`）：7 个库两边一致且等于期望，23:59:59.997、00:00:00.500 等边界正确；DB2 整数平均取整为数据库规则 |
| 同一张 ws 表上两张图表各带日期比较 | **已修复**（#83276，`2cda72772d` 复查）：每张图表只有自己的时段，7 个库与期望一致 |
| 自定义时段 | **已修复**（#83277，`2cda72772d` 复查）：终点是结束日 23:59:59.999，TIMESTAMP 列和 Oracle 带时分秒的 DATE 都包含结束日整天 |
| 周粒度的日期比较在 DATE 列上 | **已修复**（#83278，同 2.5） |

### 2.9 MV

- 入口：`ViewsheetSandbox.getBoundTable`（:1245-1262）调用 `MVManager.findRuntimeMV`。
- 转换链（`MVTransformer` :429-535）：SelectionUp、NamedSelection、NamedGroup、SelectionDown、AggregateDown、RangeSelection。
- 用 MV 时 `isSourceMergeable` 为 false。
- 归 mv 模块（`MVTest.compareWithoutMV` 已比较用与不用 MV 的结果，数据主要在 H2、DB2、Oracle 上）。本计划在 7 个库的样板数据上比较用与不用 MV（`mv`）。
- 建 MV 是一次普通的 RUNTIME 查询（`MVDef` :2381），能合并就下推：ws 层的条件、SQL 表达式列、ws 表自身的聚合按数据库规则算好存进 MV；列类型按前 1000 行判断（`Util.getColType`）。用 MV 后，vs 层的选择、分组、聚合从数据库移到 MV 引擎，按 MV 的规则：
  - 字符串 `=` 按原值精确匹配（`XDimDictionary.fixFilter`），不跟 `string.compare.casesensitive`，也不跟库的排序规则（#83416，待开发答复）；`''` 存成 NULL（`XDimDictionary` :216），明细里显示 null。
  - 数值度量存成 double（`mv.double.precision` 默认 true）：BIGINT 超过 2^53 时整张表不用 MV（#82941 的修复，`2cda72772d`），列表和明细读库、值精确；REAL 的项是 float 扩成的 double，选中后没有行（#83426）。
  - 日期、时间列都存成度量（`MVDef` :928）：时间戳只到秒，DATE 按半小时（`MVTimestampIntColumn`、`MVDateIntColumn`），明细丢掉毫秒、Oracle DATE 丢掉时分秒（#83422）；整秒、整日的范围选择不受影响。时间戳按无符号整数秒存，0 是 NULL（`NULL_UINT`）：1970-01-01 00:00 UTC 那一刻和它之后一秒内的值读回 NULL，2^32 秒（2106-02-07 06:28:16 UTC）读回 NULL、再晚一秒绕回 1970（列里有 1970 年以前的值时整列改存 double，只剩前一种）；按年范围选择漏掉变成 NULL 的行，按年分组的图表不受影响（日期级别建 MV 时算好）。DATE 列 1970 年前后、1950 年的值都正确（#83422）。
  - 聚合在 MV 上计算：chartDate 的日期级别、Top N、Others、INT 求和超过 2^31，nullMeasures 的 NULL 语义（计数、去重计数、和、平均、最小、最大、总计），7 个库上用 MV 都与期望一致；不用 MV 时 Derby DECIMAL 平均截断（数据库规则）在 MV 上不出现。排名图表（Top N、Bottom N）不用 MV（`VSMVAnalyzer`）。

### 2.10 Cube、Embedded、Calc 表

- `CubeVSAQuery` 是 `ChartVSAQuery`、`AbstractCrosstabVSAQuery` 的基类，不只用于 cube，按常规路径下推。
- Embedded 数据源只在内存执行，风险是混合类型的比较器（#82263、#82264），归入 stylebi 单测（ws-next-todo 8a），不在本计划内。
- Calc 表（`CalcTableVSAQuery`）有两条路径：quick 路径把布局（分组单元格、汇总单元格）转成一张或几张临时交叉表（`createCrosstabAssemblies`），按交叉表下推（`pushDownAggregate`，见 2.5），多张交叉表的结果再按表头值拼回；layout 里有公式单元格时走 script 路径，读明细，整张表在内存计算。`isPushDownFormula`（:1302-1345，两列公式、带 N 的公式为否）只决定日期列（None 级别）在结果里按什么名字查找。
- 产品单测 `CalcTableVSAQueryPathAgreementTest` 在嵌入数据上比较两条路径（NULL 与 `''` 分组、嵌套分组、列方向分组、#82972 的多位小数分组值）。缺的是数据库一侧：quick 路径的 GROUP BY 下推按库的排序规则、类型和精度分组，script 路径在内存分组；多张临时交叉表拼回时，库返回的分组值（大小写、尾部空格的变体）能否对上。样板：同一个布局跑两次，一次只有分组和汇总（quick，下推），一次加一个常量公式单元格（强制 script，内存），在 7 个库的 VS、DEC 数据上比较，`TableLayout`、`TableCellBinding` 按产品单测的写法在代码里建。
- **已确认**（`calc`，#83528）：字符串分组上两条路径不同：quick 路径按交叉表的规则分组（内存不区分大小写，abc 与 ABC 一组；下推按库的排序规则：MySQL 合并大小写，Derby、DB2 合并尾部空格，SQL Server 都合并），script 路径按精确值；quick 路径把前导空格的 ' abc' 排在最前，script 路径排在 'abc ' 之后（7 个库，P 和 M；与 JVM 语言无关）。DEC 的 Sum、Average 按组两条路径都与期望一致；NULL 与 `''` 两条路径都是一个空白组。路径（`createCrosstabAssemblies` 检查）：计数的布局在 P 上下推 GROUP BY（sql），Sum 加 Average 的临时交叉表只用 SQL 读行（rows，聚合在内存），Informix 在内存（#82642）。

### 2.11 表格列过滤（ad hoc filter）与 Selection Container

- viewer 在表格列头、图表度量、交叉表单元格上点 Filter（`ComposerAdhocFilterService.addTableFilter` / `addChartFilter`）加出 ad hoc 过滤器，viewsheet 里要有 Selection Container（没有时只提示）。字符串列是选择列表，数值、日期列是范围滑块，都绑定组件的 ws 表，与普通选择组件相同；图表度量、交叉表的聚合单元格是来源为组件本身（`VS_ASSEMBLY`）的范围滑块，条件在聚合值上：图表经 `VSAQuery.mergePostCondition` 在分组表上加镜像，随分组一起下推；交叉表放进 `CrossTabFilter`，在内存执行。拖到整个范围时过滤器被移除。
- **无问题**（`adhocFilter`）：表格列 DEC 的范围（边界落在 0、100 上）、GRP 的项，图表的 Sum、Average、Count(DEC)、Count(PRODUCT_ID) 范围（Count 的边界 4、9、11 包含在内，计数为 0 的组可选，聚合为 NULL 的组不落入任何范围），交叉表 Sum、Average 的范围（总计按剩下的组重算），7 个库两边与期望一致；字符串列的空白项选中 `''` 和 NULL 的行，文本 'null' 只选中自己。
- Selection Container 的服务只管布局（移动、展开子组件），不改条件；容器里的子组件是普通选择组件。“显示当前选择”用选中项的标签（`getDisplayValue`），含关联的项；空白项显示为空串，文本 'null' 显示为 null，两边相同。

### 2.12 钻取（drill）

- viewer 的轴上 +/-（`/vschart/drill`，`VSChartDrillService`）只换维度层级，不产生条件。在选中的点上向下钻取（`/vschart/drill-action`，`VSChartDrillActionService` → `VSDrillHandler.processDrillAction` → `VSChartDrillHandler.processDrillFilter`；交叉表为 `/crosstab/action/drill`、`CrosstabDrillHandler`）除换层级外还生成 drill filter：每个点的条件与 brush 相同（`getConditionList(VSSelection)`，日期分组为分组值上的等值），named group 经 `BaseDrillHandler.replaceNamedGroup`（`VSAQuery.replaceGroupValues`）换成原始列上的条件，同一字段的多个点用 OR 合并。向上钻取删掉条件。
- drill filter 经 `VSAQuery.applySharedCondition`（`ConditionUtil.getMergedDrillFilterCondition`）用 AND 合进所有绑定同一张 ws 表的组件的 pre 条件（钻取的图表自己和同表的表格），随 pre 条件下推；带日期比较的组件不加。
- 风险：年、季等级别的函数用在 WHERE 里（brush 只测了月、年内第几周、小时）；NULL 点；多点 OR；含空白成员的 named group（与 #83179、#83441 同一段代码）；drill filter 作用到同表其他组件；向上钻取后条件清除。
- 测试上下文里没有 `VSChartDrillHandler`、`VSDrillHandler`、`VSChartDrillActionService`（`CrosstabDrillHandler` 只有 stub）。`VSChartDrillHandler` 依赖 `VSChartDataHandler`、`ViewsheetService` 和 `RuntimeViewsheetRef`（产品测试配置里有，设 runtime id），在用例里构造（`VSBindingService` 只用来给 viewer 发 binding 模型，用 stub）。
- **无问题**（`drill`）：图表、交叉表上钻取 2020、NULL 点、两个年份（OR），图表、同表的交叉表换到 QuarterOfYear，同表的表格只剩这些行，向上钻取后恢复，7 个库两边与期望一致；年的下一层是 QuarterOfYear（年内季度），不是 Quarter。字符串维度没有下一层，钻取只加 drill filter：named group 的 G、H、G + H 按成员展开，差异只有成员的大小写、尾部空格规则（#78887、#82382），含空白成员的 G 下推和内存都正确。

### 2.13 选择组件之间的关联状态

- `RealtimeTableMetaData` 按 ws 表上所有选择列取一张 DISTINCT 元组表（P 下推，M 在内存），在 Java 里用其他组件的选择逐行过滤（`SelectionSet.normalize` 后 `equals`），得到每列的关联值（`ViewsheetSandbox.refreshSelectionValue` → `getAssociatedValues`）；`SelectionListVSAQuery.refreshSelectionValue0` 用 `HashSet.contains` 给每项标 selected、compatible、included、excluded（列表项的 `""` 先改成 null）。
- 风险：关联状态按 Java 规则算，过滤结果按库的规则（下推）或内存规则算，二者可能对不上：大小写、尾部空格（选 'abc' 时 Oracle 下推的行不含 ABC，内存的行含）；元组值与列表项类型不同（BigDecimal、Long、Double，Date、Timestamp）时 `contains` 失败；元组里的 `''` 是否同样转成 null；元组表的 DISTINCT 下推时按排序规则合并变体。
- **已确认**（`assoc`，#83527）：关联按精确值算（`RealtimeTableMetaData.getAssociatedValues` 按 `SelectionSet.normalize` 后的值查找），不跟 `string.compare.casesensitive`，也不跟库的排序规则。内存一侧（7 个库）选 'abc' 时行里有 ABC 的组，另一张列表却不标为 compatible；下推一侧在不区分大小写（MySQL、SQL Server、Informix）或忽略尾部空格（Derby、DB2、SQL Server）的库上相同；Oracle、PostgreSQL 下推一致。`''` 与 NULL、DECIMAL 两边一致。有第二张列表时列表项来自两列的 DISTINCT 元组表，SQL Server 下推的列表里也有 ABC、'abc '（单独一张列表时库把它们合成一项）。

### 2.14 runtime viewsheet 超时

- 与 runtime worksheet 相同（`RuntimeSheet.isTimeout` :274-284）：3 分钟没有心跳，或空闲超过 30 分钟，就会被 `WorksheetEngine.RecycleTask` 回收。
- 测试要像 `RuntimeWorksheetResource.startHeartbeat` 一样，在 `RuntimeViewsheetResource` 里加心跳。

## 3. 现有覆盖

- 现有 vs 用例都没有在 7 个服务器库上比较下推和内存：
  - vsothers（vscalc、vscrosstab、vsfreehand、vspara、otherassembly）、chart、vsexport、vsscript 的每个用例只跑它保存的 viewsheet 绑定的那一个库；
  - 选择状态靠书签恢复，结果大多是 PNG。
- 唯一比较两条路径的是 mv 模块的 `compareWithoutMV`，比较的是用与不用 MV。
- 下推与内存的成对比较只有 dbmatrix 的 `WSPair_Spec`、`WSPairDst_Spec`，都是 worksheet。
- commons 里没有在 selection list、slider、calendar 上做选择的 API。在代码里设状态的写法只在 mv 的几个 spec 里有（`TopMV_RuntimeAssets_Spec` :549-557、`IncrementalDataChange_Spec` :1883-1911），没有共用的工具方法。

## 4. 方法

1. **只看数据**：每个组件的结果导出为 txt，不比较图片。
   - 选择组件之后，导出绑定表的明细，加上列表自己的取值和状态。
   - 图表、交叉表导出数据集。
   - 变量和交互之后，导出受影响组件的数据。
2. **在代码里建、在代码里设状态**：用例在运行时从 pair 系列 worksheet 的表建出 worksheet 和 viewsheet，存进 storage，不进 zip。状态经 viewer 的服务设置（选择用 `VSSelectionService.applySelection`，brush、zoom 用对应的服务），不用书签。同一组取值循环跑 7 个库。
   - 代码里建的组件与界面保存的不完全相同：组合 slider 要设 `TimeSliderVSAssemblyInfo.setComposite(true)`，否则保存后按单列读回；交叉表维度要按 `CrosstabVSAQuerySupport.dateDim` 的写法建（不带实体的 `ColumnRef`，设数据类型）。只在两边都错时才能发现的 bug（如 #83022），报之前用界面保存的 viewsheet 再确认一次。
3. **两份结果**：同一个 viewsheet 里放两套组件，做同样的选择或交互：
   - 一套绑定原表 P（下推）；
   - 一套绑定 M：同一张表副本上的镜像表，关闭 Merge SQL（内存）。

   每次选择后检查运行时表能否合并（`isSourceMergeable`、`isPreConditionListMergeable`），确认 P 走 SQL、M 在内存，结果写进 summary。

   P 的执行路径不只“下推 / 内存”两种，summary 分开记：`sql`（一条 SQL）、`split`（AND 连接的条件拆开，能合并的进 WHERE，其余在内存，`PreAssetQuery.mergeWhere`）、`rows`（只用 SQL 读明细行，分组和聚合在内存：带排名的图表，不能合并的公式加总计的交叉表）、`sql+mem`（下推 GROUP BY，排名、Others、总计在内存）。P 走 `rows` 时与 M 用的是同一段聚合代码，两边对比不出差异（#83022 就在这条路径上）。所以按代码分支（`ChartVSAQuery` :1747-1898、`AbstractCrosstabVSAQuery.pushDownAggregate`）列出路径，每条路径至少一个带期望值的样板。图表的 `sql+mem` 路径（计划 2.5 所说的“基表保留 GROUP BY、排名在镜像表”）出现在只用 Count 的 Top 3 + Others 图上（`exclude`、`zoom`，Informix 以外 6 个库）；带 Average 的排名图表是 `rows`。
4. **期望值独立核对**：每个样板的数据只有几十行，取值都是精心挑选的。期望行由用例按 SQL 语义写出，或者用 JDBC 直接对库查出。两份结果都与期望比较，差异按 bug 号或数据库规则记入白名单。
   - P、M 对比只能发现两边不同的问题；两边一样错的（#83022、#82974）只有期望值能发现。每个样板都要有期望值。现在缺的：`mixedMerge` 没有期望值；`crosstabTotal` 的 INT 交叉表只有总计、小计、Others 行有期望值，其余单元格只比两边。
   - 度量含 NULL：pair 表每张只有 PRODUCT_ID 和一列取值，`nullMeasures` 在复制表之前加一个 SQL 表达式维度列（`build` 的 prepare），让 DECIMAL 度量分成无 NULL、部分 NULL、全为 NULL 三组。**已确认无问题**：COUNT(列) 与行数、Distinct Count、SUM、AVG、MIN、MAX，Median、Mode、Variance、StandardDeviation（这 4 个不下推，走 rows），全为 NULL 的组（计数 0，其余为 NULL）和总计，图表与交叉表的 sql、rows、memory 三条路径，7 个库两边都与期望一致；Derby 上 DECIMAL 的平均截到 4 位小数（数据库规则）。
5. **复用 dbmatrix**：
   - 用例放进 `dbmatrix`，数据来自现有的 pair 系列 worksheet（`pairDates`、`pairNumbers`、`pairStrings`）。
   - 把 `WSPair_Spec` 里的 `DBS`、`runDbs`、`allow(...)` 白名单、`summarize`、`rows`、`ids`（改成可配置主键列）抽到 commons，ws 和 vs 共用。
   - 用例和测试点补进 `dbmatrix/README.md`。
6. **心跳**：`RuntimeViewsheetResource` 增加心跳，与 worksheet 的一样。
7. **范围**：7 个服务器库（Oracle、MySQL、Derby、PostgreSQL、SQL Server、DB2、Informix）；ClickHouse 等数据扩充后再加。

## 5. 第一批样板

数据沿用 pair 系列 worksheet 里已有的取值：NULL、`''`、大小写、尾部空格、2^53 以上、毫秒、23:59:59、夏令时。

| 样板 | 组件和操作 | 检查点 |
|---|---|---|
| vsSelNull（已完成：`dbmatrix` 的 `VSSelPair_Spec.selNull`，含大小写、空格各项） | Selection List、Selection Tree 逐项选中 | 见 2.1、2.2 |
| vsExclude（已完成：`VSSelPair_Spec.exclude`） | brush 的 7 张图加不带 named group 的 VS 图，逐点 exclude，两个点先后 exclude | 见 2.6 |
| vsRangeNum（已完成：`VSSelPair_Spec.rangeNumbers`） | 数值 Range Slider：INT、DECIMAL、REAL、2^53 附近的 BIGINT | 见 2.3 |
| vsRangeTs（已完成：`VSSelPair_Spec.rangeDates`，含 DATE 列） | 时间戳、日期 Range Slider，日、时、月、年，上界包含和不包含 | 见 2.3 |
| vsCalendar（已完成：`VSSelPair_Spec.calendar`） | Calendar 选天、周、月、年，双日历范围 | 见 2.4 |
| vsSelAgg（已完成：`VSSelPair_Spec.selAgg`、`compositeSlider`、`mixedMerge`） | 选择组件绑定聚合表（分组列、计数列，数值列的 Sum、Average）；组合 slider（含 NULL、`''`、大小写）；VS 列表与脚本计算字段列表同时选择 | 见 1“条件放到哪”、2.1 聚合列、2.3 组合 slider |
| vsChartDate（已完成：`VSSelPair_Spec.chartDate`） | 图表按 12 个日期级别分组（TIMESTAMP、DATE），Top N 并列、Bottom N、Others，计数、求和、平均，INT 求和溢出；NULL 日期 | 见 2.5 |
| vsBrush（已完成：`VSSelPair_Spec.brush`） | brush 按月、年内第几周、小时分组的点，DECIMAL、REAL 列上的点，Others 点，named group（含空值成员）；brush 后同表的表格；每个点的 show details | 见 2.6 |
| vsCrosstabTotal（已完成：`VSSelPair_Spec.crosstabTotal`） | 交叉表 Top N + Others + 总计、小计，能合并与不能合并的公式，Top N 边界并列；按年分组加 Sum / Average、总计开或关 | 见 2.5 |
| vsSelNumbers（已完成：`VSSelPair_Spec.selNumbers`） | INTEGER、DECIMAL、REAL、BIGINT 列上的选择列表逐项选中 | 见 2.1 |
| vsNullMeasures（已完成：`VSSelPair_Spec.nullMeasures`） | 度量含 NULL 的图表、交叉表（计数、去重计数、和、平均、最小、最大，含全为 NULL 的组和总计） | 见第 4 节第 4 项 |
| vsInputVar（已完成：`VSSelPair_Spec.inputVar`） | Combo、Radio、Check Box、Text Input、Slider、Spinner 给变量，列为 DECIMAL、BIGINT、DATE、TIMESTAMP；Check Box 接 `one of` | 见 2.7 |
| vsDateCompare（已完成：`VSSelPair_Spec.dateCompare`） | 日期比较：标准时段、to date、same day、自定义时段，TIMESTAMP 与 DATE 列，结束日固定；同一张表上两张图表 | 见 2.8 |
| vsMultiBrush（已完成：`VSSelPair_Spec.multiBrush`） | brush 的 4 张图加不带 named group 的 VS 图，几个点同时 brush、show details，点选和范围选择 | 见 2.6 |
| vsCalc（已完成：`VSSelPair_Spec.calc`） | Calc 表的四个布局，quick 路径与 script 路径 | 见 2.10 |
| vsDrill（已完成：`VSSelPair_Spec.drill`） | 图表、交叉表上向下钻取（年份、NULL、两个年份、named group），再向上钻取 | 见 2.12 |
| vsAssoc（已完成：`VSSelPair_Spec.assoc`） | 同一张 ws 表上两张列表（VS 或 DEC，加 GRP），逐项选择，读另一张的关联状态 | 见 2.13 |
| vsAdhocFilter（已完成：`VSSelPair_Spec.adhocFilter`） | 表格列、图表度量、交叉表单元格上的 ad hoc 过滤器，Selection Container 的当前选择 | 见 2.11 |
| vsOwnFilter（已完成：`VSSelPair_Spec.ownFilter`） | 同一张 ws 表上三张图表、两张表格，各带或不带自身的过滤，正序、倒序读取 | 见第 1 节 |
| vsZoom（已完成：`VSSelPair_Spec.zoom`） | exclude 的 8 张图，逐点 zoom，两个点同时 zoom | 见 2.6 |
| vsXtabDetails（已完成：`VSSelPair_Spec.xtabDetails`） | 交叉表每行的表头、计数单元格和总计做 show details | 见 2.6 |
| vsXtabMore（已完成：`VSSelPair_Spec.xtabMore`） | 交叉表的 named group、行和列上的日期级别、DEC 的总计、按值排序加 Top N | 见 2.5 |
| vsMV（已完成：`VSSelPair_Spec.mv`） | selNull、selNumbers、rangeDates、chartDate、nullMeasures 的数据上，以及运行时加的 1970、2038、2106 前后的时间戳和日期，同一 viewsheet 不用与用 MV 各跑一遍 | 见 2.9 |

vsSelNull 已带出执行路径检查、选择服务调用（`RuntimeViewsheetResource.applySelection`）和 viewsheet 心跳。vsRangeTs、vsCalendar、vsRangeNum、vsSelAgg、vsChartDate、vsBrush、vsCrosstabTotal、vsExclude、vsInputVar、vsDateCompare、vsMV、vsMultiBrush、vsOwnFilter、vsZoom、vsXtabDetails、vsXtabMore、vsAdhocFilter、vsAssoc、vsDrill、vsCalc 已完成；selNumbers 加了 selection tree，nullMeasures 加了 Median、Mode、Variance、StandardDeviation。M 一侧（Merge SQL = false 的镜像）上，绑定的 ws 聚合表、图表和交叉表自己的聚合都在内存执行（vsSelAgg、vsChartDate、vsCrosstabTotal 确认）；图表的执行路径用 `ChartVSAQuery` 生成的表检查。vs 的比较和白名单在 `VSSelPair_Spec.judge` 里共用；与 `WSPair_Spec` 的判定规则相同但输入不同（ws 比较导出文件，vs 比较行号串），暂不抽到 commons，等第三个使用方出现时再做。

**后续项**（风险与上面的样板相同，样板做完后再补）：

- 选择列表中时间戳丢毫秒、TIME 列按秒取区间（2.1）。
- pre 条件复制到子查询表。

**暂不覆盖**：ClickHouse（等数据扩充）；数据库会话时区与 JVM 时区不同、夏令时（测试环境没有这样的服务器库）。

### 5b. 问题类型 × 组件

同一类问题在各组件里由各自的代码路径产生，修复一处不覆盖其他处（如 #82640 只修了选择列表）。按格检查；“未测”的格随对应样板补上。

| 问题类型 | 已确认 | 无问题 | 未测 |
|---|---|---|---|
| 界面取值转成条件值时的类型（double、字符串）；PostgreSQL 对类型最严，要必测 | 数值 slider（#82645，已修）；聚合列上的选择列表（#82976，部分修复，REAL 聚合回归）；数值 SQL 表达式列上的选择（#83026，已修）；列类型 float、值为 double 时选择被丢掉（#83028，已修）；brush 整数值点（#83007，已修）；brush 小数点 ±0.0001（#83008，已修）；BIGINT 列表输入组件的项在浏览器里按 double 取整（#83268，已修）；Text Input 给数值变量是 String（#83269，已修）；Oracle 上 2^53 的行变成 Double，内存与 Long 2^53+1 相等（#83522） | 日期 slider、日历的边界；物理数值列上的选择；数值列上的 selection tree（REAL 同 #83055，2^53+1 见 #83027）；表格列过滤和图表、交叉表聚合值上的 ad hoc 范围（`adhocFilter`） | |
| `''` 与 NULL | 选择列表、selection tree 的空白项（#82640，已修）；named group 的空值成员（#83009，已修）；组合 slider 第一列为 `''` 的刻度（#82974，已修）；内存 is null 匹配 `''`（#82547，ws）；exclude 含空白成员的 named group（#83179、#83180，已修）；范围选择含空白成员的 named group（#83441，已修）；Combo 空白项是字符串 `''`（#83521）；MV 把 `''` 存成 NULL，明细显示 null（#83416 备注） | 图表、交叉表的 NULL 组；exclude、zoom 空值点；交叉表的 named group 和 show details；ad hoc 列表的空白项和文本 'null'，Selection Container 的当前选择显示（`adhocFilter`） | |
| 排序规则（大小写、尾部空格、标点） | 组合 slider 的字符串区间（#82975，已修）；选择组件之间的关联状态（#83527）；Calc 表 quick 与 script 路径的分组和行序（#83528）；选择列表的 DISTINCT、分组（数据库规则，#82382）；用 MV 时字符串 = 精确匹配（#83416，待答复） | 日期、数值的区间 | 按值排序加 Top N（下推按库规则分组，数据库规则） |
| 日期函数下推 | WeekOfYear（#82200，已修）；SQL Server DATE 列的 Week（#83278，已修）；Derby HourOfDay 的 NULL（#82978，已修）；交叉表聚合不下推时日期级别失效（#83022，已修） | 年、季、月、周、日、时等其他级别，图表和 brush；交叉表行和列上的日期级别（`xtabMore`）；钻取的 drill filter（年在 WHERE 里，`drill`）；用 MV 时日期级别在 Java 里算，与期望一致（`mv`） | |
| 大数与精度 | BIGINT 求和超过 2^53 的选中（#82976，已修）；超过 2^53 的列表项合并（#83027，已修）；MySQL、PostgreSQL 上 BIGINT 平均读错（#82977，ws 层，已修）；MV 里 BIGINT 按 double（#82941，已修：这样的表不用 MV）、REAL 的项是扩成的 double 且选中后没有行（#83426）、时间戳只到秒和 Oracle DATE 丢时分秒（#83422） | INT 求和超过 2^31；DECIMAL(12,4) 的 Sum、Average、Min、Max 和总计（`xtabMore`）；用 MV 时 INT、DECIMAL 的项和选择，时间戳、日期按整日、整时、整月、整年的范围选择 | |
| 聚合遇到 NULL 度量 | | 计数、去重计数、和、平均、最小、最大、Median、Mode、Variance、StandardDeviation，全为 NULL 的组，总计（`nullMeasures`）；用 MV 时同样正确（`mv`）；聚合值上的过滤：聚合为 NULL 的组不落入范围，计数 0 可选（`adhocFilter`） | 百分位等其他公式；NULL 在维度和度量上同时出现 |

## 6. 待确认

- Informix 上 viewsheet 的选择不下推，是否为预期行为（#82642，待开发答复）。
- Informix 上 vs 的选择从不下推（#82642），这批样板在 Informix 上只测到内存一侧；对 Informix 的下推结论都来自 worksheet 的成对对照。
