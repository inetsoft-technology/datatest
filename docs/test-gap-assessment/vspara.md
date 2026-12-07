# vspara 测试缺口与补充方案

> 模块：`vsothers`，profile `-Pvspara`，spec `Para_VS_Spec`、`VarExp_Binding_Spec`、`VarExp_Properties_Spec`；产品源码 `main`（2.1.0-SNAPSHOT）。
> 产品仓库 Java 单测的结果、行为规则、bug 清单见 [vspara-java-unit-tests.md](vspara-java-unit-tests.md)。

## 1. 结论

- **dashboard 用例够多（56 个用例、57 个 vs），问题在验证机制和断言层**：导出失败原先只打印堆栈，一个组件失败后面全不导出，基线里有陈旧文件；VarExp 的 32 个用例只比整页 PNG。
- **验证机制已严格化**（datatest PR #203、#206）；`VarExp_Binding_Spec` 的 22 个用例已加数据比对（89 个 `.txt` 基线）；7 个陈旧基线已删。
- **产品仓库 Java 单测已补**（PR #7974，加固 PR #8021）：14 个类 425 个用例，查出 14 个 bug（#81106–#81119）。原先的疑点 1、2、3、7 已在 `main` 修复（#7981）。
- **dashboard 侧（2026-11-12，datatest PR #218）：** G3 加了两个带 `.__type__` 的用例（日期、布尔的行为提了 #81180）；G4 新建 `ws_vartype` + `Para_wsvartype`；G7 不做（原资产已失效），删掉陈旧的 `Para_source` 基线；`Para_basequerysql` 已恢复（Q1，见第 5 节）；`prompt` 两层优先级已有结论（Q4，见第 7 节）。**剩：** 15 个 Chart 用例的 `ChartN.png` 基线；"ws `prompt=false` 且 vs 不禁用参数框"的组合没有用例。
- 浏览器验证（第 6 节）已于 2026-11-11 执行，结果见该节。

## 2. 覆盖情况

**规模：** 56 个用例对 57 个 vs（zip 内共 57 个 vs、31 个 worksheet、32 个书签存储）；**孤儿 vs：`ParaVS/Para_source`**；基线目录 56 个。

| spec | 用例 | `executeVS`（逐组件 TXT/PNG） | `exportAsPNG`（整页 PNG） | `VSExportTest`（PNG+HTML） |
|---|---|---|---|---|
| Para_VS_Spec | 24 | 17（其中 4 个同时比 PNG） | 7 | 0 |
| VarExp_Binding_Spec | 22 | 0 | 22 | 0 |
| VarExp_Properties_Spec | 10 | 0 | 8 | 2 |

`Para_VS_Spec` 里 4 个用例不发送参数（`Para_wsvariable2`、`Para_wsFormulapara`、`Para_vpm1`、`nullVSTest1`）。`VarExp_*` 的 32 个用例只有 `Form_Variable` 传了参数，其余靠书签 `bk1` 里保存的选择状态驱动动态值。

**参数类型：** 变量组件 15 个，全是 `prompt="true"`；类型是 string、byte、boolean、integer、long、time、short，**没有 double、float、date、datetime、char**。条件里的变量（35 个条件）类型只能从 spec 字符串推断，静态看不出。

**使用位置：** WS 条件充分（等于 5、属于 10、小于 1、大于 5、介于 4、开头 2、包含 2、TopN 1、BottomN 1、DateIn 2、Like 2）；WS 脚本 `parameter.x` 只有 2 个 worksheet；VS `=parameter.x` / `$(组件)` 动态值 24 / 33 个 vs，充分但只比 PNG；文本参数格式只有 `Para_textparameter1/2` 两个整页 PNG。

**验证机制：**

- 比对遍历的是"实际导出的文件"，不是"基线清单"（`CompareUtil.groovy:472`），少导出文件时没有东西可比。
- `executeVS0` 只导出 Chart（PNG + TXT）、Table、Crosstab、CalcTable（TXT）；Text、Gauge、RadioButton、CheckBox、ComboBox、Slider、Selection、Calendar、TimeSlider、Image 的动态值只能靠整页 PNG。
- Jenkins 的 vspara 阶段**没有 `catchError`**，失败会让流水线变红（其他 4 个阶段是 UNSTABLE）；GitHub 的 vspara 步骤带 `continue-on-error: true`。
- 基线是回归基线还是独立标准答案：未查。书签 `bk1` 里存的是选中项还是全部状态：静态无法判断。

## 3. 缺口台账

| 缺口 | 说明 | 状态 |
|---|---|---|
| G1 验证机制静默通过 | 导出失败只打印、一个组件失败后面全不导出、基线里有陈旧文件 | **已处理**：PR #203 在 `ViewsheetTest` 基类默认严格（导出失败即失败、其余组件继续导出并汇总、基线文件必须都被导出）；#206 修了 `executeVS0` 遇到 `PairsDataSet` 的死循环；严格基类下 `Para_query`（`Chart1.png`、`Chart1.txt`）、`nullVSTest2`（`RadioButton1.txt`、`RadioButton1_selected.txt`、`SelectionList1.txt`、`SelectionList1_selected.txt`、`Text1.txt`）的 7 个陈旧基线因"未被导出"失败，已删除；遗留的 `Para_basequerysql` 已恢复，见第 5 节 |
| G2 VarExp 只比整页 PNG | 动态值绑错字段、交叉表聚合列错位在像素容差内看不出 | **Binding 已处理**：22 个用例加 `executeVS` + `compareData`。`executeVS0` 只能导出 Chart 的 `.png`/`.txt` 和表格的 `.txt`，所以 15 个 Chart 用例改为比每个 `ChartN.png` 加 `.txt`；7 个 Crosstab 用例保留整页 PNG（工具无法单独导出表格 PNG）加 `.txt`。PNG 基线在 GitHub 上生成。**待做：生成 15 个 `ChartN.png`。** Properties 的 10 个用例作用于 Text、Gauge、Selection 等，`executeVS` 导出不到，不在本轮 |
| G3 没有用例发送 `.__type__` | 浏览器传 `x.__type__=date` 时转换出错（格式、时区、多值、空串）无人发现 | 单测已做（`ParameterServiceTest`）；dashboard 用例已做两个（`Para_wscondition2_typedNullInteger`、`Para_dataview_typedNull`，2026-11-12）；日期、布尔变体不保留，见第 7 节和 #81180 |
| G4 变量组件类型面窄 | 没有 double、float、date、datetime、char | 转换单测已做；dashboard 用例已做（`Para_wsvartype`，新建 ws `ws_vartype` 和 vs `Para_wsvartype`，2026-11-12），见第 7 节 |
| G5 文本参数格式 | number/text/date/currency/percent 格式出错只能靠像素 | 单测已做（`ParameterToolTest`） |
| G6 条件变量的数组、空数组、含 null | 多选变量传 0/1/含 null 值时条件被误忽略或误应用 | 单测已做；剩疑点 4、9 的产品决定 |
| G7 孤儿 vs `Para_source` | 数据源参数接线出错无人发现 | **不做**（2026-11-12）：原资产 `textPara/query` 是旧版独立查询，当前产品已无此类型，等价场景由 `Para_basequery` 等 worksheet 用例覆盖；陈旧基线已删，见第 7 节 |
| G8 `prompt=false` 路径 | 关闭提示后默认值不生效 | 已确认（Q4）：vs 禁用参数框与 ws 变量 `prompt` 都只能压制，取并，没有优先级冲突，见第 7 节；"ws `prompt=false` 且 vs 不禁用"的组合仍没有用例（V9） |
| G9 哨兵参数 `NULL_VALUE` 等 | 内存过滤里哨兵被改错，或与 SQL 路径不一致 | 内存和 SQL 路径单测已做 |
| G10 变量默认值类型边界、JSON 往返 | 大数默认值存成 integer、`3.0E9`、多值日期重载后类型变 | 单测已做，其余产品已有；#80154 仍未修 |
| G11 MV × 变量条件（#79482、#79417、#80152、#80155） | 同一变量条件在 MV 前后结果不一致 | 不属于 vspara，转交 MV 专项 |
| G12 文本参数 `duration` | 文档列出，代码只认 text/date/number/currency/percent（#79691） | 单测固定现状 |

方向判断：期望值能不依赖产品输出、独立算出来 → 单测；接线问题 → dashboard；验证机制本身 → 改基类。交互（筛选联动、参数面板输入）不属于静态 datatest。

## 4. 缺陷与疑点（状态）

| # | 疑点 | 状态 |
|---|---|---|
| 1、2、3、7 | 文本参数值含 `{parameter.<自身>}` 时 `ParameterTool` 死循环；多值参数含 null 元素空指针；`}` 出现在 `{parameter.` 之前时所有参数不替换；`DynamicValue.fullEquals` 比较自身 | **已修**（#7981）；回归测试 `ParameterToolParsingTest`、`DynamicValueFullEqualsTest` |
| 4 | 空数组经 `VariableTable.put` 存成 null，条件被忽略 | 测试人员判断符合预期：不填 = 没传 = 不过滤（V4 浏览器验证一致）；开发未正式确认（#80963 第 4 项），按现状钉住 |
| 5 | 日历 / 范围滑块参数传空串，结果是 `""` 不是 null | 不作为缺陷：界面里没选日期不发参数，空串只出现在手写 URL，与普通参数一致（V5 已验证，#80963 第 5 项），按现状钉住 |
| 6 | `Condition.evaluate` 原地改写哨兵值 | 多半是设计（C11，不开 bug） |
| 8 | 内存 `NULL` 运算符把空串也当 null，SQL `IS NULL` 不会 | 开放的产品决定（#80963 第 7 项） |
| 9 | TOP_N / BOTTOM_N 的 N：Long 超 int 回绕成负数；N 缺失时保持 `$(n)` 引用 | 回绕是缺陷，已修（#81106）；"缺失时是否忽略排名"是开放决定（#80963 第 8 项）。浏览器里 N 缺失时 Top N 被忽略，与普通条件一致（V7）；参数框给没有默认值的整数变量预填 0，见 #81094 |
| 10 | `Para_basequerysql`：VPM 数据源上的手写 SQL 被拒绝 | 设计如此（拒绝优先，#77473），不是缺陷；加 `-- vpm.tables:` 注释后通过，用例已恢复（第 5 节）；开发未正式确认 |
| 11 | 表达式默认值 `3000000000` 的 Long 变量，提示框显示 `3.0E9` 并报错 | 缺陷，[#80154](https://issues.inetsoft.com/issues/80154) 未修；单测 `@Disabled("#80154")` |
| 12 | `{parameter.p, duration, ...}` 文档列出但未实现 | 文档还是实现缺陷未定（#79691） |

单测新查出的 14 个 bug 见 [vspara-java-unit-tests.md](vspara-java-unit-tests.md) §3。dashboard 用例新查出的：#81180（null 加 `.__type__` 时日期、布尔与其他类型的转换不一致）、#81185（`time(...)` 函数解析失败），都标了 Dev feedback needed。

## 5. `Para_basequerysql`（Q1，已恢复）

原先在严格基类下失败，是产品行为变化，不是 spec 写错：旧基线 `TableView1.txt` 是 VPM 出现之前导出的，用例以前只因为导出失败被吞掉才是绿的。

- worksheet `wsForVSPara/ws_basequerySQL` 在数据源 `MySQL1` 上用手写 SQL（`parseResult=3`，未解析），读 `orders.orders`、`orders.contacts`、`orders.order_details`、`orders.customers`，不读 `orders.products`。
- `MySQL1` 上有 VPM `VPMP1`，条件作用于 `orders.products`：`product_id >= $(Ppid)`。
- 不传 `Ppid`：报 `Variable in VPM condition missing: Ppid`（`VpmCondition.normalizeExpression`，经 `VpmUtil.hasBlindTableCondition`），即使这条 SQL 不读 `products`。
- 传 `Ppid=10`：报 `Query rejected by VPM ... the sql is not parsed and the tables it reads are unknown`（默认 `vpm.unparsed.sql.policy=reject`，`VpmUtil.handleBlindVPM`）。

**Q1 结论（2026-11-11，读企业版 `VpmUtil` 加浏览器实测；开发尚未正式确认）：**

- 拒绝是设计如此，不是缺陷（Bug #77473，拒绝优先）。手写 SQL 解析不了，引擎不知道它读了哪些表；只要该用户适用的 VPM 带表条件，就无法证明没读受保护表，默认策略 `reject` 直接拒绝。
- 两条报错是同一个检查的两步：不传 `Ppid` 时先算 VPM 条件里的变量，报 `Variable in VPM condition missing`；传了 `Ppid` 后确认 VPM 会限制，但表未知，报 `Query rejected by VPM`。
- 修法：在 SQL 第一行加整行注释 `-- vpm.tables: orders.orders, orders.contacts, orders.order_details, orders.customers`（以 `--` 开头，`vpm.tables` 后跟冒号，表名逗号分隔，不列 `orders.products`）。报错里提示的 `/*<where>*/.../*</where>*/` 标记只在 VPM 需要往 SQL 里插入条件时才用，本用例不需要。
- 不建议用 `vpm.unparsed.sql.policy=warn`：会让 `Para_vpm1~3` 等本该被拒绝的场景也放行。
- 为什么 `ws_basequerySQL` 解析失败：SQL 里用了 `time(...)` 函数，语法里 `function_name` 只接受标识符和 `date`，`time(...)` 放在任何位置都会解析失败（Time 类型的列、`TIME '10:00:00'` 字面量、`cast(... as time)`、`hour()`、`time_format()` 都能解析）。不是回归；已提 #81185（Dev feedback needed）。
- 早先"加注释后仍报表未知"的原因已查清：测试存储目录没有重新还原，跑的还是旧内容，和直接改 blob 的方式无关。

**已做（2026-11-12）：** 把上述注释加进 `ws_basequerySQL`，更新 `vspara-storage.zip`，去掉 `@Ignore`。基线没有重新生成，用原来的 `TableView1.txt` 通过。

- 做法：直接改快照里该 ws 的存储块：在 `<sqlstring>` 开头插入注释行，重算内容的 MD5（文件名就是 MD5），再改 `blob-index.json` 里的 `digest` 和 `length`。
- 注意：测试用的存储是 `generate-test-resources` 阶段从 zip 还原到 `target/test-resources/server/config-vspara` 的；这个目录已存在时不会重新还原，改了 zip 后要先删掉该目录再跑。

**手写 SQL 里的参数留空：绑成 NULL，结果是空表，不适用"没传参数就忽略条件"（2026-11-12，读代码加界面实测）：**

- 现象：`ws_basequerySQL` 的副本（带注释）Preview 时 `y2004`、`cid` 都留空，没有报错，只有表头；填 `y2004=2004-01-01`、`cid=10` 则有数据。
- 原因：手写 SQL 里的 `$(变量名)` 由 `VarSQL.replaceVariables` 做文本替换加 JDBC 参数绑定，值为 null 时同样绑成 `?`，SQL 变成 `... > NULL`，任何行都不成立。界面条件在变量缺失时整条被忽略（`Condition.replaceVariable`），手写 SQL 没有这个逻辑。
- 结论：手写 SQL 的固有行为，不当缺陷提（开发未正式确认）。写用例时手写 SQL 不能用"不传参数"来期望"显示全部"，要传值。

## 6. 待验证清单（浏览器，服务启动后执行）

"bug 项"指 #80963 里的编号。V1–V3 对应的缺陷已修，用来验证修复。结果于 2026-11-11 在本机实例上用浏览器验证（构建含 community `afe28dda42`，即 #7981）。

| # | 对应 | 步骤 | 预期 | 结果 |
|---|---|---|---|---|
| V1 | 项 1（已修） | Text 内容 `{parameter.p}`，用 `?p=%7Bparameter.p%7D` 打开 | 显示字面 `{parameter.p}`，请求正常返回 | 未复现（已修复）：7 秒内正常加载，显示字面 `{parameter.p}`。 |
| V2 | 项 2（已修） | Selection List 绑定含 NULL 的列，多选 NULL 和另一项；Hyperlink 勾选"发送选择作为参数"，目标页放 Text `{parameter.列名}` | 显示 `[a,null]` 或跳过 null，不报错 | 未复现（已修复）：用 URL 模拟 `q=5&q=null&q.__type__=integer`，显示 `[5,null]`，不报错。未走真实 Selection List + Hyperlink 前端。 |
| V3 | 项 3（已修） | Text 内容 `{0} {parameter.name}`，用 `?name=abc` 打开 | 显示 `{0} abc` | 未复现（已修复）：显示 `{0} abc`。 |
| V4 | 项 4、G6 | ws 多选变量 `v`（条件：列 属于 `$(v)`），打开参数对话框不选任何值 | 与"空选"的约定一致（待决定）；现状：条件被忽略，显示全部行 | 符合预期（测试人员判断，开发未正式确认）：`Para_wsgroup` 的 `POneOf` 弹窗留空，条件被忽略（Customer1 从 11 行变 13 行），与代码一致。 |
| V5 | 项 5 | Calendar 的 `_dateStart` 参数用链接传空值 | 待决定：null 还是空串；现状空串 | 不作为缺陷：`cal_dateStart=` 得空串，不传得 `null`，与普通参数一致（`?p=` 按空值匹配，不传才忽略）。界面里日历不选日期点"发送选择作为参数"的超链接，目标页两个参数都是 `null`（参数没有发送）；选了日期后收到日期值。空串只会出现在手写 URL。 |
| V6 | 项 8 | 数据库一列同时有 NULL 和 `''`；ws 条件 `列 = $(p)`，`?p=NULL_VALUE`；比较 SQL 下推与内存过滤（Mirror 或 MV 之后）两种配置 | 行数一致，或开发说明为何不同；现状：SQL 只含 NULL 行，内存还含 `''` 行 | 复现了差异：H2 表（NULL、空串、字符串 `null`、`a`），`p=NULL_VALUE` 时 SQL 下推只返回 NULL 行，内存过滤（Mirror，关闭 Merge SQL）返回 NULL 行和空串行；其他值两边一致。与 #80963 第 7 项一致。 |
| V7 | 项 9 | ws 的 TopN，N 为 `$(n)`，不传 `n` 且 `prompt=false` 打开 | 与"变量缺失"的约定一致（待决定） | N 缺失时行为正确：弹窗给 `top`、`Pbottom` 预填 0，直接 OK 提交的是 0（Top 0 为空表）；点 Clear 去掉 0 后 Top N 被忽略，显示全部数据。预填 0 提了 #81094。待核实：`Pbottom=0` 时数据库表 `orders` 不过滤（22 行），`top=0` 时内存表 0 行。 |
| V8 | #80154 | ws `zz79607/expr`（#80154 附件）：Long 变量 `v`，默认值表达式 `3000000000`，在 Composer 打开 | 显示 `3000000000`，无错误；现状：显示 `3.0E9` 并提示 "Please enter an integer" | 复现：显示 `3.0E9` 并提示 "Please enter an integer."，#80154 未修。 |
| V9 | G8 | ws 变量 `prompt=false` 且有默认值，vs 不设 `disableParameterSheet` 打开 | 不弹对话框，用默认值；两层同时设置时的优先级待开发确认 | 部分：`Para_wsvariable2` 不弹窗、用默认值、数据同基线；但它的 ws 变量是 `prompt="true"`，不弹窗是因为 vs `disableFlag="true"`。"ws `prompt=false` 且 vs 不禁用"的组合没有覆盖。 |
| V10 | G3 | `Para_wscondition` 的 vs，URL 带 `x=2024-03-15&x.__type__=date`（`x` 换成该 ws 的日期变量名） | 行数与 `?x=2024-03-15` 一致 | 通过：用 `Para_wscondition2` 的 `PstartYear`/`PendYear`（`Para_wscondition` 没有日期变量），日期与日期时间各带或不带 `.__type__=date`，结果一致（4 行，同基线）。 |
| V11 | `$(组件)` | 跑现有 `VarExp_Binding_Spec`（`-Pvspara`），确认 `$(组件)` 取值与书签状态一致 | 全部通过 | 数据一致：22 个用例的 `compareData` 全部通过；失败都是 PNG（15 个 Chart 缺 `ChartN.png` 基线，7 个 Crosstab 本机像素差异）。 |

## 7. Dashboard 补充与待办

| 场景 | 做法 | 验证什么 | 前提 |
|---|---|---|---|
| VarExp 绑定类数据比对（G2） | 已实施 | 动态值绑定后的图表/交叉表数据正确 | 在 GitHub 上生成 15 个 `ChartN.png` 基线 |
| 带 `.__type__` 的参数（G3） | 已做（2026-11-12）：`Para_wscondition2_typedNullInteger`、`Para_dataview_typedNull` | 浏览器真实传参路径（null 加类型）下条件被忽略 | 日期、布尔见 #81180，修复后补 |
| 缺失变量类型（G4） | 已做（2026-11-12）：新建 ws `ws_vartype` + vs `Para_wsvartype` | double、float、date、datetime 变量到条件的接线、默认值 | 无 |
| 孤儿 `Para_source`（G7） | 不做（2026-11-12），陈旧基线已删 | — | 原资产已失效 |
| `prompt=false`（G8） | 新建带 `prompt=false`、vs 不禁用参数框的 ws 用例 | 默认值生效 | 两层优先级已有结论（Q4，见下） |
| 文本参数格式（G5） | 不新增：留给 `ParameterTool` 单测，`Para_textparameter1/2` 各保留一个代表 | 格式化接线 | 无 |

原则：每个新用例只验证"接线"，边界和语义放进单测。

**G3：超链接传 null 加类型（2026-11-12，datatest 实测）：**

- 浏览器只在超链接参数值为 `null` 时才发 `<名>.__type__`。表格列绑定的参数发 JS 的 `typeof`（`string`/`number`/`boolean`，null 单元格是 `object`，服务端得到 null）；写死的超链接参数发超链接里存的类型（`show-hyperlink.service.ts`、`hyperlink.service.ts`）。所以真实场景是"null 加类型"。
- `Para_wscondition2_typedNullInteger`：`top`、`Pbottom` 传 `null` 加 `integer`，两个排名条件被忽略，其余条件仍生效，表格由 5 行变成 23 行，`Paraws_condition` 由 3 行变成 4 行。符合"不传就不过滤"。
- `Para_dataview_typedNull`：`short`、`float`、`long` 传 `null` 加类型，每个单独都和"不传这个参数"得到同样的数据（逐个对比过）；`boolean` 保持正常值。`FreehandTable1.txt` 只有一行 `NULL, NULL, NULL`，是期望结果。
- 日期不一样：`PstartYear`、`PendYear` 传 `null` 加 `date`，值保持字符串 `"null"`（`ParameterService` 解析失败回退），日期条件让表格变成空表，没有报错。布尔也不一样：`boolean=null&boolean.__type__=boolean` 得到 `false`（`CoreTool.getData` 解析不了回退 `false`），`TableView1` 变成空表，而不传是 2 行。两者都写进 **#81180**（Dev feedback needed），用例不保留，免得把现状固定成期望。修复后可重做，日期参数是 `PstartYear=null&PstartYear.__type__=date`、`PendYear=null&PendYear.__type__=date`，其余同 `Para_wscondition2`，期望日期条件被忽略。
- 日期和布尔需要"写死的、类型为 date 或 boolean、值为 null"的超链接参数才会碰到；超链接对话框能否保存这样的参数未验证，是直接用超链接产生的 URL 复现的。

**G4：double、float、date、datetime 变量组件（2026-11-12）：新建 ws `wsForVSPara/ws_vartype` 和 vs `ParaVS/Para_wsvartype`。**

- `ws_vartype`：内嵌表 `Data`（`Key`、`Double`、`Float`、`Date`、`DateTime` 五列，6 行 A 到 F），镜像表 `Query1` 带四个条件，由四个变量组件驱动：`vdouble`（double，下拉框，`Double >= 值`）、`vfloat`（float，多选列表，`Float` 属于列表）、`vdate`（date，多选列表，`Date` 属于列表）、`vdatetime`（timeInstant，文本输入，默认值 `2020-05-01 12:00:00`，`DateTime <= 值`）。
- 四个条件各自只会丢掉一行（A 被 `vdouble` 丢，B 被 `vfloat` 丢，D 被 `vdate` 丢，F 被 `vdatetime` 丢），任何一个条件被忽略或写错，结果都会变。用例发 `vdouble=20.5`、`vfloat` 五个值、`vdate` 五个日期，不发 `vdatetime`（走默认值，默认值也是用例检查的一部分），期望 C、E 两行。
- 两个资产最初直接写 XML 加进 `vspara-storage.zip`，之后按 review 意见用 EM 导入本地实例，在 Composer 里打开（变量控件的类型、选项、默认值都正确）并重新保存一次；保存只规范化了写法（去掉冗余的 `<view>`、部分 `dataType`，加 `<id>`、元数据），语义不变。zip 里放的是 Composer 保存的版本，用例重跑通过，基线不变。

**G7：孤儿 vs `Para_source`（2026-11-12）：不做。**

- `Para_source` 的数据源是 `textPara/query`（旧版独立查询，`subType=text`）。zip 里没有这个查询，产品里也已没有这种数据源类型，无参数运行得到 `0 x 0` 的空表；旧基线（2 行）来自查询还存在的旧环境，已删除。
- 当前版本建不出独立查询；"查询当数据源时参数接线"的等价场景已由 `Para_basequery`、`Para_basequerysql`、`Para_query`、`Para_query2`、`Para_sub` 覆盖。
- 独立查询缺失时静默显示空表（worksheet 数据源缺失则明确报错），但只有旧版导入的遗留资产会碰到，不提单。

**Q4 结论（`prompt` 两层优先级）：没有优先级冲突，两层都是只能压制的开关，取并。**

- vs 禁用参数框（`ViewsheetInfo.isDisableParameterSheet`，存储里是 `disableFlag="true"`）：`VSEventUtil` 里整个"收集要弹窗的变量"的循环被跳过，所有变量都不弹。浏览器已观察到它压过 ws 变量的 `prompt="true"`（V9）。
- ws 变量 `prompt=false`：`XEngine` 收集提示变量时排除它（`isPrompt() || !promptOnly`），执行时用默认值。读代码得出，没有在浏览器里验证。
- 参数已在 URL 里传了（`SUtil.isNeedPrompt`）、或有同名输入组件（`VSEventUtil.refreshParameters`）：同样不弹。任何一个说"不弹"就不弹。

**其他待办：**

- 向开发确认：#80963 第 4、5、7、8 项（开放的产品决定）；#81180、#81185（Dev feedback needed）；Q1、Q4 的结论（测试人员已得出，开发未正式确认）；#81114（内存 LIKE 改成 SQL 通配符）对存量条件的影响。
- 产品 PR #8021：转 ready 或手动触发测试工作流确认 CI；已修 bug 对应的 `@Disabled` 去掉。
- 决定 `Hyperlink_Dynimac` 是否纳入 vspara（`Hyperlink_Dynimac.zip` 没有对应 spec），并解析 `docs/vs/VSParaDynimac/`（`vsparameter.xlsx`、`vsdynimac.xlsx`）里已有的缺口记录。

不在本轮：`VarExp_Properties_Spec` 的 10 个用例（`executeVS` 导出不到）。

## 8. 局限与待确认

- 运行情况：`VarExp_Binding_Spec`、`Para_VS_Spec` 在严格基类下运行过；其余用例没有运行。本机整页 PNG 与 GitHub 基线有像素差异（字体渲染，3%～13%），PNG 结果以 GitHub 为准。
- `param_scan.py` 只在 vspara 上运行过；条件变量的类型静态得不到，所以 G4 只能说"变量组件里没有这些类型"。
- `.__type__` 在前端只在 `show-hyperlink.service.ts` 看到出现，浏览器发送哪些参数以开发为准。
- `Hyperlink_Dynimac.zip` 是否属于 vspara 范围、`docs/vs/VSParaDynimac/` 里的缺口记录，未解析。

## 附：数据来源与复现

```
python .claude/workflow-shared/datatest-gap/vs_backup_scan.py inventory vsothers/src/test/resources/config/vspara-storage.zip
python .claude/workflow-shared/datatest-gap/vs_backup_scan.py crosscheck <zip> <Spec.groovy> vsothers/src/test/resources/expectData/vspara/<Spec>
python .claude/workflow-shared/datatest-gap/vs_backup_scan.py strictcheck <zip> <Spec.groovy> vsothers/src/test/resources/expectData/vspara/<Spec>
python .claude/workflow-shared/datatest-gap/param_scan.py params vsothers/src/test/resources/config/vspara-storage.zip
python .claude/workflow-shared/datatest-gap/param_scan.py cases vsothers/src/test/groovy/inetsoft/test/viewsheet/cases/vspara/*.groovy
```

`<Spec.groovy>` 在 `vsothers/src/test/groovy/inetsoft/test/viewsheet/cases/vspara/`，基线子目录名分别为 `Para_VS_Spec`、`VarExp_Binding_Spec`、`VarExp_Properties_Spec`。
