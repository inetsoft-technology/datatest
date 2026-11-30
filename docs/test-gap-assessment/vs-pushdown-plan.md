# vs 下推与内存一致性：分析计划

## 目标

viewsheet 的数据最终落在 worksheet 表上，ws 里已发现的下推与内存不一致（ws.md 第 8 节）在 vs 里会从别的入口出现；vs 还有自己的几条路径：

- 选择组件把条件加到绑定表上：`ViewsheetSandbox`、`ViewsheetEngine`（`setPreRuntimeConditionList` / `setPostRuntimeConditionList`）。
- 图表、交叉表的聚合决定下推还是内存：`ChartVSAQuery`、`CrosstabVSAQuery`、`AbstractCrosstabVSAQuery`。
- 用 MV 时的第三条路径：`mv/trans/*Transformer`（`SelectionDownTransformer`、`AggregateDownTransformer` 等），归 mv 模块，vs 只确认边界。

计划分析每条路径上同一操作在下推、内存（以及 MV）上是否给出同样的结果，并按数据库语义设计取值（NULL、重复值、大小写、尾部空格、精度、时区）。

## 风险点（按优先级）

### 1. 选择组件生成的条件

相关类：`SelectionListVSAQuery`、`SelectionTreeVSAQuery`、`TimeSliderVSAQuery`、`CalendarVSAQuery`、`AbstractSelectionVSAQuery`。

| 场景 | 可能的问题 | ws 里的对应 |
|---|---|---|
| Calendar、日期 Range Slider 选某天或某段 | Oracle DATE 带时分秒：下推精确比较，内存按天 | #82476 |
| 时间、毫秒列上的范围 | SQL Server TIME 下推失败；内存忽略毫秒 | #82475、#82477 |
| 数值 Range Slider | 边界在 2^53 以上的 BigDecimal；REAL 列 | #82378、DB2 REAL 规则 |
| Selection List / Tree 选 NULL 或空串 | 生成 `IS NULL` 还是 `= ''`、`IN (...)`；排除模式、取反与 NULL | 8b 第 3 项 |
| 选中值的大小写、尾部空格 | MySQL、SQL Server 下推不区分，内存区分 | #82382 |
| 列表本身的取值（distinct） | 列表显示的值与选中后过滤出的行对不上 | #82380 |

### 2. 图表、交叉表的聚合

| 场景 | 可能的问题 | ws 里的对应 |
|---|---|---|
| 能下推与不能下推的聚合混用（Median、Mode、计算字段、named group） | 表达式分组列的 SQL 被当 JavaScript 执行 | #82381、#75698 |
| 日期分组级别 | WeekOfYear 各库不同；小时级别与时区 | #82200、8b 第 7 项 |
| Top N、Others、按值排序 | 并列值加限行保留的行由数据库决定；先截断再排序 | 8b 第 9 项、#82389 |
| 总计、小计 | INT 求和下推溢出 | #82390 |
| 整数列求平均 | SQL Server、DB2 下推为整数 | #76921 |

### 3. 交互产生的条件

- Brush、Zoom、Exclude：图上的点转成条件，点的值经过格式化或日期分组（按月分组后 brush 得到月份范围条件），会碰到 Oracle DATE、时区问题。
- Show Details、钻取：明细查询的条件与图上的分组值能否对上（NULL 组、Others 组、named group）。
- 表格列头的过滤、排序：多在内存做，与下推结果是否一致。

### 4. 输入组件作为变量值

相关类：`InputVSAQuery`；Combo、Radio、TextInput 绑定条件变量。

- 变量类型与列类型不一致：数值表达式列按字符串绑定（#82379）、Float 对 DECIMAL（#82410）、Long 对 2^53 以上（#82378）。
- 多选给 one of、无值时条件是否被忽略。

### 5. 日期比较、相对日期

- Date Comparison 自动生成的日期区间和分组（`ChartVSAQuery`、`AbstractCrosstabVSAQuery`）：区间端点（到当前时刻还是当天结束、滚动的 Last N months，见 ws.md G12 相对日期）；下推时数据库时区与 JVM 时区。

### 6. 用 MV 与不用 MV

- `SelectionDownTransformer`、`AggregateDownTransformer` 等把选择、聚合改写到 MV：第三条路径。由 mv 模块负责，vs 只记录边界，避免重复。

### 7. Cube、Embedded、Calc 表

相关类：`CubeVSAQuery`、`EmbeddedTableVSAQuery`、`CalcTableVSAQuery`。

- 不走 SQL 下推，基本在内存；风险是内存比较器遇到混合类型（#82263、#82264）。

## 方法

沿用 ws 的成对对照（ws.md 第 5 节 `WSPair_Spec`）：

1. 同一个 vs 组件做两份：一份绑定下推的表，一份绑定同一张表的内存版（条件与永不为真的隐藏脚本列条件用 OR 连接，整组条件留在内存）。
2. 对两份组件做同样的选择或交互，比较结果；差异只允许出现在白名单里（写 bug 号或数据库规则）；每个库存一个汇总基线。
3. 期望值另按 SQL 语义独立计算核对。
4. 覆盖 7 个服务器库（Oracle、MySQL、Derby、PostgreSQL、SQL Server、DB2、Informix），ClickHouse 待扩充数据后再做。
5. 运行时 worksheet 的心跳由 `WorksheetTest` 刷新；vs 用的 `ViewsheetTest` 是否同样需要，开始时先确认。
6. 用例放在 `dbmatrix` 模块，共用 `dbmatrix-storage.zip` 里 `DB/` 下的 worksheet 和数据源；`WSPair_Spec` 的比较与白名单逻辑届时抽到 commons 共用；用例与测试点补进 `dbmatrix/README.md`。

## 建议顺序

1. 第 1 类：Calendar、Range Slider、Selection List / Tree 选 NULL 与大小写。几乎每个 dashboard 都用。
2. 第 2 类：图表的日期分组、Top N。已知问题最多。
3. 第 4 类：输入组件作变量。
4. 第 3、5 类：交互和日期比较。
5. 第 7 类：Cube、Embedded、Calc 表的混合类型。
6. 第 6 类只与 mv 模块核对边界。

## 开始前要确认

- 先盘点 vs 各模块（vscalc、vsfreehand、vspara、vsscript 等）现有用例覆盖了哪些组件和交互，避免重复。
- 先看产品代码里每类组件的条件在哪一步生成、是否可能下推，再定样板。
