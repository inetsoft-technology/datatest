package inetsoft.test.viewsheet.cases

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import inetsoft.analytic.composition.ViewsheetService
import inetsoft.graph.data.DataSet
import inetsoft.mv.data.MVQuery
import inetsoft.report.CellBinding
import inetsoft.report.TableCellBinding
import inetsoft.report.TableFilter
import inetsoft.report.TableLayout
import inetsoft.report.TableLens
import inetsoft.report.composition.ChangedAssemblyList
import inetsoft.report.composition.RuntimeViewsheet
import inetsoft.report.composition.execution.AbstractCrosstabVSAQuery
import inetsoft.report.composition.execution.AssetQuery
import inetsoft.report.composition.execution.AssetQuerySandbox
import inetsoft.report.composition.execution.CalcTableVSAQuery
import inetsoft.report.composition.execution.ChartVSAQuery
import inetsoft.report.composition.execution.CrosstabVSAQuery
import inetsoft.report.composition.execution.CubeVSAQuery
import inetsoft.report.composition.execution.DataMap
import inetsoft.report.composition.execution.ViewsheetSandbox
import inetsoft.report.composition.graph.VSDataSet
import inetsoft.report.composition.region.ChartConstants
import inetsoft.report.lens.CalcTableLens
import inetsoft.test.ConfigurationContextInitializer
import inetsoft.test.IntegrationTestConfiguration
import inetsoft.test.SreeHome
import inetsoft.test.SreeProperty
import inetsoft.test.core.DatatestBaseConfiguration
import inetsoft.test.core.DatatestSpringDuplicateFixConfiguration
import inetsoft.test.core.MessageTestUtils
import inetsoft.test.modules.ViewsheetTest
import inetsoft.test.mv.MaterializedViewResource
import inetsoft.test.worksheet.cases.WSPair_Spec
import inetsoft.uql.ColumnSelection
import inetsoft.uql.Condition
import inetsoft.uql.ConditionItem
import inetsoft.uql.ConditionList
import inetsoft.uql.JunctionOperator
import inetsoft.uql.XCondition
import inetsoft.uql.XConstants
import inetsoft.uql.asset.AggregateFormula
import inetsoft.uql.asset.AggregateInfo
import inetsoft.uql.asset.AggregateRef
import inetsoft.uql.asset.AssetCondition
import inetsoft.uql.asset.AssetContent
import inetsoft.uql.asset.AssetEntry
import inetsoft.uql.asset.ColumnRef
import inetsoft.uql.asset.GroupRef
import inetsoft.uql.asset.MirrorTableAssembly
import inetsoft.uql.asset.NamedRangeRef
import inetsoft.uql.asset.SNamedGroupInfo
import inetsoft.uql.asset.SourceInfo
import inetsoft.uql.asset.TableAssembly
import inetsoft.uql.asset.Worksheet
import inetsoft.uql.asset.internal.AssetUtil
import inetsoft.uql.erm.AttributeRef
import inetsoft.uql.erm.DataRef
import inetsoft.uql.erm.ExpressionRef
import inetsoft.uql.schema.UserVariable
import inetsoft.uql.schema.XSchema
import inetsoft.uql.viewsheet.AssociatedSelectionVSAssembly
import inetsoft.uql.viewsheet.CalcTableVSAssembly
import inetsoft.uql.viewsheet.CalculateRef
import inetsoft.uql.viewsheet.CalendarVSAssembly
import inetsoft.uql.viewsheet.ChartVSAssembly
import inetsoft.uql.viewsheet.CheckBoxVSAssembly
import inetsoft.uql.viewsheet.ComboBoxVSAssembly
import inetsoft.uql.viewsheet.CompositeTimeInfo
import inetsoft.uql.viewsheet.CrosstabVSAssembly
import inetsoft.uql.viewsheet.CurrentSelectionVSAssembly
import inetsoft.uql.viewsheet.DrillFilterVSAssembly
import inetsoft.uql.viewsheet.DynamicBindableVSAssembly
import inetsoft.uql.viewsheet.InputVSAssembly
import inetsoft.uql.viewsheet.ListBindingInfo
import inetsoft.uql.viewsheet.ListInputVSAssembly
import inetsoft.uql.viewsheet.NumericRangeVSAssembly
import inetsoft.uql.viewsheet.RadioButtonVSAssembly
import inetsoft.uql.viewsheet.SelectionListVSAssembly
import inetsoft.uql.viewsheet.SelectionTreeVSAssembly
import inetsoft.uql.viewsheet.SelectionValue
import inetsoft.uql.viewsheet.SingleTimeInfo
import inetsoft.uql.viewsheet.SliderVSAssembly
import inetsoft.uql.viewsheet.SpinnerVSAssembly
import inetsoft.uql.viewsheet.TableVSAssembly
import inetsoft.uql.viewsheet.TextInputVSAssembly
import inetsoft.uql.viewsheet.TimeInfo
import inetsoft.uql.viewsheet.TimeSliderVSAssembly
import inetsoft.uql.viewsheet.VSAggregateRef
import inetsoft.uql.viewsheet.VSAssembly
import inetsoft.uql.viewsheet.VSCrosstabInfo
import inetsoft.uql.viewsheet.VSDimensionRef
import inetsoft.uql.viewsheet.Viewsheet
import inetsoft.uql.viewsheet.graph.VSChartAggregateRef
import inetsoft.uql.viewsheet.graph.VSChartDimensionRef
import inetsoft.uql.viewsheet.graph.VSChartInfo
import inetsoft.uql.viewsheet.internal.CalendarVSAssemblyInfo
import inetsoft.uql.viewsheet.internal.ChartVSAssemblyInfo
import inetsoft.uql.viewsheet.internal.CurrentSelectionVSAssemblyInfo
import inetsoft.uql.viewsheet.internal.CustomPeriods
import inetsoft.uql.viewsheet.internal.DateComparisonInfo
import inetsoft.uql.viewsheet.internal.DateComparisonInterval
import inetsoft.uql.viewsheet.internal.DatePeriod
import inetsoft.uql.viewsheet.internal.StandardPeriods
import inetsoft.uql.viewsheet.internal.TimeSliderVSAssemblyInfo
import inetsoft.uql.viewsheet.internal.VSUtil
import inetsoft.util.ConfigurationContext
import inetsoft.util.Tool
import inetsoft.web.binding.service.VSBindingService
import inetsoft.web.composer.vs.objects.controller.ComposerAdhocFilterService
import inetsoft.web.composer.vs.objects.controller.VSTableService
import inetsoft.web.composer.vs.objects.event.FilterChartEvent
import inetsoft.web.composer.vs.objects.event.FilterTableEvent
import inetsoft.web.json.ThirdPartySupportModule
import inetsoft.web.json.TimestampMillisSerializer
import inetsoft.web.viewsheet.controller.table.BaseTableShowDetailsService
import inetsoft.web.viewsheet.event.ApplySelectionListEvent
import inetsoft.web.viewsheet.event.calendar.ImmutableCalendarSelectionEvent
import inetsoft.web.viewsheet.event.chart.VSChartBrushEvent
import inetsoft.web.viewsheet.event.chart.VSChartShowDetailsEvent
import inetsoft.web.viewsheet.event.chart.VSChartZoomEvent
import inetsoft.web.viewsheet.handler.DrillHandler
import inetsoft.web.viewsheet.handler.VSDrillHandler
import inetsoft.web.viewsheet.handler.chart.VSChartDrillHandler
import inetsoft.web.viewsheet.handler.crosstab.CrosstabDrillHandler
import inetsoft.web.viewsheet.model.ChartDrillFilterAction
import inetsoft.web.viewsheet.model.CrosstabDrillFilterAction
import inetsoft.web.viewsheet.model.RuntimeViewsheetRef
import inetsoft.web.viewsheet.service.CommandDispatcher
import inetsoft.web.viewsheet.service.CoreLifecycleService
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.test.context.ContextConfiguration
import spock.lang.Shared
import spock.lang.Specification

import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.math.RoundingMode
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.concurrent.atomic.AtomicInteger

/**
 * Viewsheet selections, pushed / in-memory pairs (docs/test-gap-assessment/vs-pushdown-plan.md, section 5).
 * The case builds its worksheet and viewsheet in code from the VS column of DB/pairStrings1_&lt;db&gt; (a VARCHAR
 * made by an SQL CASE on PRODUCT_ID, see ws_pair_gen.py: abc twice, ABC, 'abc ', ' abc', '' (NULL on Oracle),
 * a%c, a_c, O'Brien, the text 'null', abd; NULL for products 12-25):
 * <ul>
 * <li>P: the bound table without conditions, so a selection on it is pushed to the database;</li>
 * <li>M: a mirror of a copy B of the same table, with "Merge SQL" off, so the selection is evaluated in memory
 *     on the values B reads (a mirror is used for the pushed side neither: on Informix, which has no max rows, a
 *     mirror is never merged at runtime, MirrorQuery.isSourceMergeable).</li>
 * </ul>
 * The viewsheet has a selection list, a selection tree (one level) and a table on each of P and M. Every item of
 * the lists is selected in turn, through the viewer's selection service (VSSelectionService.applySelection), on
 * both sides, and the rows of the two tables are compared. summary.txt (compared with its baseline) holds the two
 * lists, the rows of each selection and whether P really went to SQL. A difference must be in ALLOWED, and an item
 * with an expected result (EXPECTED, from the data) must give it on both sides unless allowed.
 * rangeDates does the same with a range slider on the TIMESTAMP and DATE columns of DB/pairDates1_&lt;db&gt; (RANGES),
 * rangeNumbers with a number range slider on the number columns of DB/pairNumbers1/2_&lt;db&gt; (NUMBER_RANGES),
 * calendar with a single and a double calendar on the same columns (CALENDARS).
 * selAgg puts the lists on aggregated tables (the runtime mirror over the aggregate takes the selection as a
 * WHERE over the GROUP BY subquery): VS grouped and counted, and number columns summed and averaged
 * (AGG_NUMBERS). compositeSlider selects ranges of a composite slider on (VS, PRODUCT_ID) (COMPOSITE_RANGES).
 * mixedMerge selects on VS and on a script calculated field together (MIXED). chartDate compares charts grouped
 * by date levels on the two tables (CHARTS). brush brushes every point of a chart and takes its Show Details
 * (BRUSH_CHARTS). crosstabTotal compares crosstabs with totals, subtotals, Top N and Others (CROSSTABS).
 * selNumbers selects every item of selection lists on number columns (SEL_NUMBERS). nullMeasures aggregates a
 * measure with NULLs in charts and crosstabs (NULL_COMPONENTS, NULL_EXPECTED). exclude excludes chart points, one
 * at a time and two together (EXCLUDE_CHARTS). inputVar sets worksheet variables from input components (combo box,
 * radio button, check box, text input, slider, spinner) that the conditions of P and M compare with a column
 * (INPUT_COLUMNS).
 */
@ContextConfiguration(classes = [DatatestBaseConfiguration, IntegrationTestConfiguration, DatatestSpringDuplicateFixConfiguration], initializers = [ConfigurationContextInitializer])
@SreeHome(
   security = true,
   properties = [
      @SreeProperty(name = 'security.enabled', value = 'true'),
      @SreeProperty(name = 'security.login.orgLocation', value = 'domain')
   ]
)
class VSSelPair_Spec extends Specification {
   @Autowired
   ApplicationContext context
   private static final String ORG = '^host-org'

   /**
    * item value -> the rows a user expects when selecting it (independent of the database): the text 'null' is
    * product 10, the blank item stands for '' (product 6) and NULL (12-25)
    */
   static final Map<String, String> EXPECTED = ['null': '(1) 10', '': '(15) 6, 12-25']

   /**
    * "&lt;kind&gt;:&lt;item&gt;_&lt;db&gt;" (kind list or tree, item as shown in summary.txt; for rangeDates the
    * range label) -> why the pushed and
    * in-memory rows, or the rows and EXPECTED, may differ
    */
   static final Map<String, String> ALLOWED = allowed()

   /**
    * the ALLOWED keys looked up by judge() and selectOnly(); an entry of a case that is never looked up (its point or
    * item is gone) is reported by unjudged(). Shared by the iterations of all databases: a key ends with _&lt;db&gt;
    * and unjudged() checks the keys of its own database only, so running one database alone checks that one.
    */
   static final Set<String> JUDGED = Collections.synchronizedSet(new HashSet<String>())

   private static Map<String, String> allowed() {
      Map<String, String> map = [:]
      def allow = { String reason, List<String> dbs, List<String> items ->
         dbs.each { db -> items.each { item -> ['list', 'tree'].each { map[it + ':' + item + '_' + db] = reason } } }
      }
      List<String> all = WSPair_Spec.DBS
      String cs = '#78887 (documented in #79386): in memory strings are compared ignoring case ' +
         '(string.compare.casesensitive=false), pushed they follow the database collation'
      String trail = 'the database ignores trailing blanks in = (database rule)'
      allow(cs, ['Oracle', 'PostgreSQL', 'DB2', 'Derby'], ["'abc'", "'ABC'"])
      allow(cs + '; ' + trail, ['Derby', 'DB2'], ["'abc'"])
      allow('SQL Server ignores case and trailing blanks in = (database rule)', ['SQLServer'], ["'abc'"])
      String distinct = 'the pushed list is a SELECT DISTINCT, which follows the database collation: the item is ' +
         'merged into another one (database rule, #78887 / #82382)'
      allow(distinct, ['MySQL', 'SQLServer'], ["'ABC'"])
      allow(distinct, ['Derby', 'DB2', 'SQLServer'], ["'abc '"])
      // Informix: no max rows, so the runtime mirror that a viewsheet puts on a bound table is never merged
      // (MirrorQuery.isSourceMergeable) and P is computed in memory too
      // (#82639, #82640, #82643, #82645 are fixed in community aa77dc496d: their entries were removed)

      // selAgg: keys "<group|count>:<item>_<db>" and "<column> <formula>_<db>"
      def put = { String reason, List<String> dbs, List<String> keys ->
         dbs.each { db -> keys.each { map[it + '_' + db] = reason } }
      }
      String grouping = 'grouped in the database, the groups follow its case and trailing-blank rules; in memory ' +
         'case is ignored and trailing blanks kept (database rule, #82382)'
      put(grouping, ['Oracle', 'PostgreSQL', 'Derby', 'DB2'], ["group:'ABC'", "count:'1'"])
      put(grouping, ['Derby', 'DB2', 'SQLServer'], ["group:'abc '"])
      put(grouping, ['Oracle', 'PostgreSQL', 'SQLServer'], ["group:'abc'", "count:'1'", "count:'3'"])
      put(grouping, ['Oracle', 'PostgreSQL'], ["count:'2'"])
      put(grouping, ['SQLServer'], ["count:'4'"])
      put(grouping + '; on Informix the selection on the grouped rows runs in memory (#82642), where \'ABC\' ' +
          'also matches the group abc', ['Informix'], ["group:'ABC'", "group:'abc'", "group:'abc '", "count:'1'"])
      String aggItem = '#82976: the item of an aggregated column is a double; an average with more digits does ' +
         'not equal the aggregate, so selecting it keeps no row'
      // (the big sum of #82976, the in-memory item of a sum above 2^53, selects its row in community 9200552005:
      // its entries were removed)
      put(aggItem, ['Oracle', 'MySQL'], ['big average', 'int average', 'dec average'])
      put(aggItem, ['DB2'], ['dec average'])
      // (the PostgreSQL query failures of #82976 are fixed in community 6ed9cd483b: their entries were removed)
      String realAgg = '#82976 (regression of its fix): the item of a REAL aggregate is bound as a number now, ' +
         'not as a string; the pushed selection keeps no row (PostgreSQL REAL sum 4.8013334)'
      put(realAgg, ['PostgreSQL'], ['rl sum'])
      // (the DB2 REAL average selects its row in community 9cd2efe70b, #83055 PR 9275: its entry was removed)

      // compositeSlider: keys "composite <first>..<last>_<db>" (#82975, ranges by the database collation, fixed:
      // the range runs in memory; #82974, the '' tick, fixed in community 6ed9cd483b)

      // chartDate: keys "chart:<chart>_<db>"
      // (#82200, Week of Year pushed with the database's own week function, agrees in community 9200552005; #83278,
      // the SQL Server week expression on a DATE column, and #83222, the DB2 integer average pushed as an integer,
      // are fixed in community 2cda72772d: their entries were removed)

      // dateCompare: keys "dc:<table> <case>_<db>"
      // (#83276, the first chart's date comparison left on the shared worksheet table, #83277, a custom period
      // ending at 00:00 of its end day, #83278 and #83222 are fixed in community 2cda72772d: their entries were
      // removed)

      // brush: keys "brush:<chart> <point>_<db>" and "details:<chart> <point>_<db>", one per point that differs
      def brush = { String reason, List<String> dbs, String chart, List<String> points ->
         dbs.each { db -> points.each { pt -> ['brush:', 'details:'].each { map[it + chart + ' ' + pt + '_' + db] = reason } } }
      }
      // (#82200, Week of Year points and rows by the database's own week function, agrees in community
      // 9200552005: its entries were removed, here and in exclude)
      // (#83008, DB2 decimal points brushed with a margin of 0.0001, and #83007, PostgreSQL whole-number points,
      // are fixed in community 6ed9cd483b: their entries were removed)
      // named groups G = abc, '' and H = ABC, abd (#83009, the empty member pushed as is null, fixed)
      String caseRule = '#78887 / #82382: in memory the members are compared ignoring case (G and H both match ' +
         'abc and ABC); pushed they follow the database collation'
      String trailing = "the database ignores trailing blanks (database rule), so 'abc ' is a member of G pushed"
      brush(caseRule, ['Oracle', 'MySQL', 'PostgreSQL', 'Informix'], 'vs named group', ["'G'"])
      brush(caseRule + '; ' + trailing, ['Derby', 'SQLServer', 'DB2'], 'vs named group', ["'G'"])
      brush(caseRule, all, 'vs named group', ["'H'"])
      brush("database rule: the database ignores trailing blanks, so 'abc ' is not a point of its own pushed " +
            '(SQL Server, DB2) or selects abc too (Derby)', ['Derby', 'SQLServer', 'DB2'], 'vs named group',
            ["'abc '"])

      // multiBrush: keys "mbrush:[range ]<chart> <p1 + p2>_<db>" and "mdetails:..." (click, range selection)
      def mbrush = { String reason, List<String> dbs, List<String> kinds, String label ->
         dbs.each { db ->
            kinds.each { k ->
               ['mbrush:', 'mdetails:'].each { map[it + k + 'vs named group ' + label + '_' + db] = reason }
            }
         }
      }
      // (#83441, a range selection over a group with a blank member gave IS NULL AND ONE_OF, is fixed in community
      // 2cda72772d by the fix of #83179 / #83180: the range now gives the rows of the clicks)
      mbrush(trailing, ['Derby', 'SQLServer', 'DB2'], ['', 'range '], "'G' + 'H'")
      mbrush(caseRule, ['Oracle', 'MySQL', 'PostgreSQL', 'Informix'], ['', 'range '], "'G' + 'a_c'")
      mbrush(caseRule + '; ' + trailing, ['Derby', 'SQLServer', 'DB2'], ['', 'range '], "'G' + 'a_c'")
      mbrush(caseRule, all - 'SQLServer', ['', 'range '], "'H' + 'null'")
      mbrush(caseRule + "; SQL Server also ignores trailing blanks, so H matches 'abc ' too", ['SQLServer'],
             ['', 'range '], "'H' + 'null'")

      // drill: keys "drill:<set> <component> <points>_<db>"; the drill filter of a named group is its members on the
      // column (BaseDrillHandler.replaceNamedGroup), so the rules of brush vs named group apply
      put(caseRule, ['Oracle', 'MySQL', 'PostgreSQL', 'Informix'], ["drill:vs chart 'G'", "drill:vs chart 'H'"])
      put(caseRule + '; ' + trailing, ['Derby', 'SQLServer', 'DB2'], ["drill:vs chart 'G'", "drill:vs chart 'H'"])
      put(caseRule + ' (pushed on MySQL: ABC falls in G)', ['MySQL'], ["drill:vs chart 'G' + 'H'"])
      put(trailing + ' (and on SQL Server ABC in G)', ['Derby', 'SQLServer', 'DB2'], ["drill:vs chart 'G' + 'H'"])

      // calc: keys "calc:<layout> <side>_<db>" (quick path vs script path)
      String calcOrder = "#83528: the quick path puts ' abc' (leading blank) first, the script path after 'abc '"
      put(calcOrder, all, ['grp > vs count', 'vs by grp count'].collectMany { l -> ['P', 'M'].collect { 'calc:' + l + ' ' + it } })
      String calcGroups = calcOrder + '; and the quick path groups like a crosstab, the script path by the exact value: '
      put(calcGroups + 'in memory abc and ABC are one group', all, ['calc:vs count M'])
      put(calcGroups + 'Oracle, PostgreSQL group pushed as the script path does', ['Oracle', 'PostgreSQL'],
          ['calc:vs count P'])
      put(calcGroups + "pushed by the database collation (MySQL: abc and ABC; Derby, DB2: abc and 'abc '; SQL " +
          'Server: all three; Informix in memory)', ['MySQL', 'Derby', 'DB2', 'SQLServer', 'Informix'], ['calc:vs count P'])
      // calcrows: the sorted rows against the expected (exact) groups; only the groups of the quick path differ
      String calcRows = '#83528: the quick path groups like a crosstab, the script path (and the expected rows) by ' +
         'the exact value: '
      put(calcRows + 'in memory abc and ABC are one group', all, ['calcrows:vs count M'])
      put(calcRows + "pushed by the database collation (MySQL: abc and ABC; Derby, DB2: abc and 'abc '; SQL Server: " +
          'all three; Informix in memory)', ['MySQL', 'Derby', 'DB2', 'SQLServer', 'Informix'], ['calcrows:vs count P'])

      // ownFilter: keys "own:[back ]<component>_<db>" (#83222, DB2 integer average, fixed: its entries were removed)

      // crosstabTotal: keys "xtab:<crosstab>_<db>" (the cells) and "xtotal:<crosstab>_<db>" (the total rows)
      // (#83022, the row header Year(TS) of a crosstab whose aggregate is not pushed, is fixed in community
      // 6ed9cd483b; #83222, the DB2 integer average pushed as an integer, in 2cda72772d: their entries were removed)

      // selNumbers: keys "num:<column> <item>_<db>", one per item that differs
      def num = { String reason, String db, String col, List<String> items ->
         items.each { map['num:' + col + ' ' + it + '_' + db] = reason }
      }
      // (#83026, values bound as strings through the runtime mirror, and #83028, MySQL float items dropped, are
      // fixed in community 6ed9cd483b: their entries were removed)
      num('#83055 (fixed on PostgreSQL, not on DB2): the Float value on a REAL SQL expression column is bound as ' +
          'a Float, DB2 compares the REAL as a DOUBLE and 0.1 and the like do not match (bound as a string ' +
          'before #83026, it matched)', 'DB2', 'rl', ['-0.1', '0.1', '0.15', '0.3333333', '2.718'])
      // (#83027, 2^53 and 2^53+1 shown as one item, is fixed in community 9200552005 for the list: its entries
      // were removed)
      num('#83522: on Oracle (NUMBER(19), read as BigDecimal) the rows of 2^53 are Double after the column switches ' +
          'to objects (#82378 fix), and 2^53+1 equals Double 2^53 in memory', 'Oracle', 'big', ['9007199254740993'])
      // the selection tree on the same columns: keys "numtree:<column> <item>_<db>"
      put('#83055 (as the list): the Float value on a REAL SQL expression column is bound as a Float, DB2 compares ' +
          'the REAL as a DOUBLE', ['DB2'], ['-0.1', '0.1', '0.15', '0.3333333', '2.718'].collect { 'numtree:rl ' + it })
      String treeBig = '#83027 (feedback, selection tree): the tree has no 2^53+1 node, 2^53 selects products 1, 2 ' +
         'only; product 3 cannot be selected'
      put(treeBig + ' (pushed the node is there on Oracle, PostgreSQL)', ['Oracle', 'PostgreSQL'],
          ['numtree:big 9007199254740993'])
      put(treeBig, all - 'Oracle' - 'PostgreSQL', ['numtree:big 9007199254740993'])

      // exclude: keys "exclude:<chart> <point or p1 + p2>_<db>"
      put('#78887 / database rule: abc and ABC are one point where strings are compared ignoring case (in memory; ' +
          'pushed on MySQL, SQL Server), so excluding abc also removes ABC and there is no ABC point', all,
          ["exclude:vs 'abc'", "exclude:vs 'ABC'"])
      put("database rule: the database ignores trailing blanks, so 'abc ' is not a point of its own pushed",
          ['Derby', 'SQLServer', 'DB2'], ["exclude:vs 'abc '", "exclude:vs named group 'abc '"])
      put(caseRule + ': excluding H also removes abc in memory (and pushed on MySQL, SQL Server)', all,
          ["exclude:vs named group 'H'"])
      // (#83179, excluding G kept its NULL rows, and #83180, Oracle kept only the NULL rows, are fixed in community
      // 2cda72772d: G is removed with its NULL and '' rows; what is left is the case and trailing-blank rule)
      put(caseRule + ': excluding G also removes ABC in memory (and pushed on MySQL, SQL Server)', all,
          ["exclude:vs named group 'G'"])
      put(trailing + ', and excluding G + H removes it too', ['Derby', 'SQLServer', 'DB2'],
          ["exclude:vs named group 'G' + 'H'"])

      // zoom: keys "zoom:<chart> <point or p1 + p2>_<db>"; the case and trailing-blank rules of exclude
      String trailZoom = "the database ignores trailing blanks (database rule), so 'abc ' is not a point of its own " +
         'pushed (SQL Server, DB2) or is counted with abc (Derby)'
      put('#78887 / database rule: abc and ABC are one point where strings are compared ignoring case (in memory; ' +
          'pushed on MySQL, SQL Server), so zooming to abc keeps ABC too and there is no ABC point', all,
          ["zoom:vs 'abc'", "zoom:vs 'ABC'"])
      put(trailZoom, ['Derby', 'SQLServer', 'DB2'], ["zoom:vs 'abc '", "zoom:vs named group 'abc '",
                                                     "zoom:vs named group 'G' + 'H'"])
      put(caseRule, all, ["zoom:vs named group 'G'", "zoom:vs named group 'H'"])

      // xtabDetails: keys "xdetails:<crosstab> <point> <header|count>_<db>"; the rules of brush vs named group
      def xdetails = { String reason, List<String> dbs, List<String> points ->
         put(reason, dbs, points.collectMany { pt ->
            ['header', 'count'].collect { 'xdetails:vs named group ' + pt + ' ' + it }
         })
      }
      xdetails(caseRule, ['Oracle', 'MySQL', 'PostgreSQL', 'Informix'], ["'G'"])
      xdetails(caseRule + '; ' + trailing, ['Derby', 'SQLServer', 'DB2'], ["'G'"])
      xdetails(caseRule, all, ["'H'"])
      xdetails("database rule: the database ignores trailing blanks, so 'abc ' is not a row of its own pushed " +
               '(SQL Server, DB2) or selects abc too (Derby)', ['Derby', 'SQLServer', 'DB2'], ["'abc '"])

      // xtabMore: keys "xmore:<crosstab>_<db>"
      put('database rule (#82382): grouped pushed, the members of G and H follow the collation: ABC (and on SQL ' +
          "Server 'abc ') falls in G with abc where case is ignored (MySQL, SQL Server), 'abc ' in G where " +
          'trailing blanks are ignored (DB2, SQL Server)', ['MySQL', 'SQLServer', 'DB2'], ['xmore:vs named group'])
      // (#83278, the SQL Server week on a DATE column, fixed in community 2cda72772d: its entry was removed)
      put('#78887 / #82382: in memory abc and ABC are one group (3); pushed the group follows the collation: abc ' +
          "alone (2) on Oracle, PostgreSQL; abc, ABC and 'abc ' (4) on SQL Server", ['Oracle', 'PostgreSQL',
          'SQLServer'], ['xmore:vs by count desc, top 2'])

      // assoc: keys "assoc:<set> <list><side> <item>_<db>" (the compatible items of the other list vs the values
      // in the rows left)
      String assoc = '#83527: the association compares strings exactly; the rows are filtered ignoring case in ' +
         'memory (string.compare.casesensitive=false) or by the database collation pushed, so the group of '
      put(assoc + 'the other case variant is in the rows but not compatible', all,
          ["assoc:vs VM 'abc'", "assoc:vs VM 'ABC'"])
      put(assoc + 'ABC (or abc) is in the rows but not compatible (the database ignores case)', ['MySQL', 'Informix'],
          ["assoc:vs VP 'abc'", "assoc:vs VP 'ABC'"])
      put(assoc + "ABC and 'abc ' are in the rows but not compatible (SQL Server ignores case and trailing blanks)",
          ['SQLServer'], ["assoc:vs VP 'abc'", "assoc:vs VP 'ABC'", "assoc:vs VP 'abc '"])
      put(assoc + "'abc ' (or abc) is in the rows but not compatible (the database ignores trailing blanks)",
          ['Derby', 'DB2'], ["assoc:vs VP 'abc'", "assoc:vs VP 'abc '"])

      // nullMeasures: keys "nullm:<component>_<db>"
      map['nullm:chart_Derby'] = 'database rule: Derby returns the average of a DECIMAL(12,4) with scale 4, ' +
         'truncated (1.2749 for 1.274975)'

      // mixedMerge: keys "mixed:<scenario>_<db>"
      put(cs, ['Oracle', 'PostgreSQL'], ['mixed:vs abc'])
      put(cs + '; ' + trail, ['Derby', 'DB2'], ['mixed:vs abc'])
      put('SQL Server ignores case and trailing blanks in = (database rule)', ['SQLServer'], ['mixed:vs abc'])
      put('split: VS = abc in SQL (' + cs + ', and trailing blanks on Derby, DB2), E = abc in memory; the rows ' +
          'are those both keep', ['Oracle', 'PostgreSQL', 'Derby', 'DB2'], ['mixed:both abc'])

      // inputVar: keys "in:<component> <column> <value>_<db>"
      // (#83267, timestamp items without milliseconds, and #83268, long items held as doubles, are fixed in
      // community 2cda72772d: their entries were removed)
      put("#83521: the combo box keeps its blank item as the String '' (a radio button gives null, the condition " +
          'is ignored); on a number column the pushed condition matches 0, in memory nothing', all,
          ["in:combo dec ''", "in:combo big ''"])
      put('#83522: on Oracle (NUMBER(19), read as BigDecimal) the rows of 2^53 are Double after the column switches ' +
          'to objects (#82378 fix), and Long 2^53+1 equals Double 2^53 in memory', ['Oracle'],
          ['in:combo big 9007199254740993', 'in:radio big 9007199254740993', 'in:check big [9007199254740993]',
           "in:text big '9007199254740993'"])
      // (#83269, the Text Input String compared as a double in memory and 'abc' pushed as 0, is fixed in community
      // 2cda72772d: its entries were removed)
      put('database rule: SQL Server compares a DATETIME column with the parameter as datetime2, where the stored ' +
          '.997 is .9966667', ['SQLServer'], ['in:combo ts 2020-02-29 23:59:59.997', 'in:radio ts 2020-02-29 23:59:59.997',
                                              "in:text ts '2020-02-29 23:59:59.997'"])

      // mv: keys "mv:<group> <item, range or rows>_<db>", without MV vs with MV
      String mvCase = '#83416: with MV = matches the exact value (case, trailing blanks); without MV the pushed ' +
         'selection follows the database collation and its DISTINCT merges the variants into one item'
      put(mvCase, ['MySQL', 'Derby', 'SQLServer', 'DB2', 'Informix'], ["mv:str 'abc'"])
      put(mvCase, ['MySQL', 'SQLServer', 'Informix'], ["mv:str 'ABC'"])
      put(mvCase, ['Derby', 'SQLServer', 'DB2'], ["mv:str 'abc '"])
      put("#83416 (note): the MV turns '' into NULL, row 6 shows null with MV (on Oracle '' is NULL anyway)",
          all - 'Oracle', ['mv:str rows'])
      String mvReal = '#83426: with MV the item of a REAL value that is not exact in binary is the float widened ' +
         'to double, and selecting it keeps no row (in community 9cd2efe70b: every row)'
      List<String> reals = ['-0.1', '0.1', '0.15', '0.3333333', '2.718']
      List<String> widened = ['-0.10000000149011612', '0.10000000149011612', '0.15000000596046448',
                              '0.3333333134651184', '2.7179999351501465']
      // MySQL: the column is DOUBLE
      put(mvReal, all - 'MySQL', (reals + widened).collect { 'mv:num:rl ' + it })
      // (#82941: since community 2cda72772d an MV whose long values go beyond 2^53 is not used, so the BIGINT
      // list reads the database with and without MV; its entries were removed)
      put('#83422: the MV keeps timestamps in whole seconds, the table shows .997 and .500 as .0 (the ranges ' +
          'select the same rows)', all,
          ['tsday', 'tsdayExcl', 'tshour', 'tshourExcl', 'tsmonth', 'tsmonthExcl', 'tsyear', 'tsyearExcl']
             .collect { 'mv:range:' + it + ' rows' })
      put('#83422: the MV keeps an Oracle DATE as a date, the time of day is lost (the ranges select the same rows)',
          ['Oracle'], ['dtday', 'dtdayExcl', 'dtmonth'].collect { 'mv:range:' + it + ' rows' })
      put('#83422: the MV keeps timestamps in whole seconds, the table shows .997 and .500 as .0 (the charts give ' +
          'the same groups)', all, ['mv:chart:ts rows'])
      put('#83422: the MV keeps an Oracle DATE as a date, the time of day is lost (the charts give the same groups)',
          ['Oracle'], ['mv:chart:dt rows'])
      // (without MV, #83222 the DB2 integer average and #83278 the SQL Server week on a DATE column are fixed in
      // community 2cda72772d: their entries were removed, here and for the epoch charts)
      put('database rule: without MV Derby cuts the average of a DECIMAL to 4 decimals (1.2749); with MV it is 1.275',
          ['Derby'], ['mv:nullm chart'])
      String epoch = '#83422 (note): the MV reads a timestamp of 0 s back as NULL: EP (with a value before the ' +
         'epoch, kept as doubles) has the epoch and the epoch + 0.5 s as NULL, 2^32 s and 2^32 + 1 s right'
      String epochInt = '#83422 (note): EQ (no value before the epoch) is kept as whole seconds in an unsigned int ' +
         'where 0 is NULL: the epoch and 2^32 s read back as NULL, 2^32 + 1 s as 1970-01-01 00:00:01 UTC'
      put(epoch, all, ['mv:epoch ep values'])
      put(epochInt, all, ['mv:epoch eq values'])
      put(epoch + '; ' + epochInt, all, ['mv:epoch rows'])
      put(epoch + '; the slider does not select the two NULLs', all, ['mv:epoch ep years 1950..1970'])
      put('#83422: the MV keeps an Oracle DATE as a date (the values are right)', ['Oracle'], ['mv:epoch ed values'])
      return map
   }

   /** the viewsheet tests of the running case, closed after it (cleanup) */
   private final List<ViewsheetTest> opened = []

   /**
    * A ViewsheetTest whose runtime viewsheet is closed when the case ends: kept open (with its heartbeat) it would
    * only expire after 30 minutes, and the whole spec would not fit the heap of one JVM.
    */
   private ViewsheetTest viewsheetTest(String assetId, String caseName) {
      ViewsheetTest vt = new ViewsheetTest(assetId, caseName)
      opened << vt
      return vt
   }

   def cleanup() {
      opened.each { it.closeVS() }
      recordingMocks(context).each { Mockito.clearInvocations(it) }
   }

   /** the beans of the test context that are mocks recording their invocations, found once */
   @Shared
   private List<Object> recording = null

   /**
    * The mocks of the test configuration that record their invocations (not stub-only), e.g. securityEngine of the
    * product's test configuration: it is called on every permission check, about 150000 times in one case on one
    * database, and kept every call until the heap was full. cleanup() clears the calls after each case; the stubs
    * stay, and nothing verifies these calls.
    */
   private List<Object> recordingMocks(ApplicationContext context) {
      if(recording == null) {
         // singletons only, without creating lazy or prototype beans
         Map<String, Object> mocks = context.getBeansOfType(Object, false, false).findAll {
            Mockito.mockingDetails(it.value).isMock() &&
               !Mockito.mockingDetails(it.value).getMockCreationSettings().isStubOnly()
         }
         println 'Mocks whose invocations are cleared after each case: ' + mocks.keySet().sort()
         recording = mocks.values().toList()
      }

      return recording
   }

   /**
    * Open the viewsheet of vt (vt.asset_id) again, closing the one vt had open: a case opens a viewsheet many times
    * (once per table, or again to clear a selection); the replaced ones are closed instead of waiting to be recycled.
    * A sandbox taken before is not used afterwards.
    */
   private static void open(ViewsheetTest vt) {
      vt.closeVS()
      vt.initVS(null)
   }

   def setupSpec() {
      ViewsheetTest.initHome(this.class.getName())
   }

   def 'selNull_#db' () {
      String name = 'vsSelNull_' + db
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^' + name, 'selNull_' + db)
      vt.ensurePrincipal()
      build(vt, 'pairStrings1_' + db, 'vsEq_' + db, name) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         addListAndTree(vs, t, c)
      }
      List<String> lines = []
      List<String> problems = []

      ['list', 'tree'].each { kind ->
         String sel = kind == 'list' ? 'SL' : 'ST'
         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         Map<String, SelectionValue> pItems = items(box, sel + 'P')
         Map<String, SelectionValue> mItems = items(box, sel + 'M')
         lines << kind + ' P: ' + pItems.keySet().join(', ')
         lines << kind + ' M: ' + mItems.keySet().join(', ')
         List<String> keys = ((pItems.keySet() as List<String>) + (mItems.keySet() as List<String>)).unique()

         keys.each { String key ->
            open(vt)
            String a = 'no item'
            String b = 'no item'

            if(pItems[key]) {
               select(vt, sel + 'P', pItems[key])
            }

            if(mItems[key]) {
               select(vt, sel + 'M', mItems[key])
            }

            box = sandbox(vt)
            String path = pItems[key] ? plan(box, 'P') : ''
            String mPath = mItems[key] ? plan(box, 'M') : 'memory'

            if(pItems[key]) {
               a = ids(box.getVSTableLens('TP', false))
            }

            if(mItems[key]) {
               b = ids(box.getVSTableLens('TM', false))
            }

            if(mPath != 'memory') {
               problems << kind + ' ' + key + ': M is not computed in memory (' + mPath + ')'
            }

            String id = kind + ':' + key + '_' + db
            String value = (pItems[key] ?: mItems[key]).getValue() ?: ''
            lines << judge(String.format('%-6s %-10s %-6s', kind, key, path), id, a, b, EXPECTED[value],
                           problems)
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Range slider ranges: [column, unit, upper inclusive, first tick, last tick, expected rows, products]. As in
    * the viewer (vs-range-slider.component.ts) the last tick is after the first: with an inclusive upper bound the
    * range holds both ticks' units ("a..b"), with an exclusive one it ends where the last tick starts ("a->b"). The
    * inclusive upper bound is the next unit minus 1 ms (TimeSliderVSAssembly), so a row at the start of the next
    * unit (TS 5, 2020-03-01 00:00) checks that it stays out. The ticks are
    * found by the start of their label; the rows are restricted to the listed products. TS (TIMESTAMP, DB/pairDates1_&lt;db&gt; tsEq_&lt;db&gt;): 1, 2 2020-02-29
    * 00:00, 3 13:45:30, 4 23:59:59.997, 5 2020-03-01 00:00, 6 00:00:00.500, 7 2019-12-31 23:59:59, 8 2021-01-01
    * 12:00, 9 1999-12-31 23:59:59, 10 2020-02-28 12:00, 11 2020-03-01 13:45:30. DT (DATE, dtEq_&lt;db&gt;; a time
    * of day only on Oracle): 1, 2 2020-02-29, 3 2020-02-29 13:45:30, 4 2020-03-01, 5 2019-12-31, 6 2021-01-01,
    * 7 1999-12-31, 8 2020-02-28, 9 2020-02-29 00:00:01, 10 2020-03-01 23:59:59, 11 2020-12-31. A selected day
    * holds every row of that day, whatever its time.
    */
   // the products of a slider's table: a slider has at most about 1500 ticks, over 1999-2021 a day tick is 6 days,
   // so the 1999 row is left out (and for hours all but the two days); the PRODUCT_ID condition is pushed on both
   // sides (P, and B under M)
   static final List<Integer> TS_IDS = [1, 2, 3, 4, 5, 6, 7, 8, 10, 11]
   static final List<Integer> DT_IDS = [1, 2, 3, 4, 5, 6, 8, 9, 10, 11]
   static final List<Integer> HOUR_IDS = [1, 2, 3, 4, 5, 6, 11]

   static final List<List> RANGES = [
      ['ts', TimeInfo.DAY, true, '2020-02-28', '2020-02-29', '(5) 1-4, 10', TS_IDS],
      ['ts', TimeInfo.DAY, true, '2020-02-29', '2020-03-01', '(7) 1-6, 11', TS_IDS],
      ['ts', TimeInfo.DAY, false, '2020-02-29', '2020-03-01', '(4) 1-4', TS_IDS],
      ['ts', TimeInfo.HOUR, true, '2020-02-29 23', '2020-03-01 00', '(3) 4-6', HOUR_IDS],
      ['ts', TimeInfo.HOUR, false, '2020-02-29 23', '2020-03-01 00', '(1) 4', HOUR_IDS],
      ['ts', TimeInfo.MONTH, true, '2020 Jan', '2020 Feb', '(5) 1-4, 10', TS_IDS],
      ['ts', TimeInfo.MONTH, false, '2020 Feb', '2020 Mar', '(5) 1-4, 10', TS_IDS],
      ['ts', TimeInfo.YEAR, true, '2019', '2020', '(9) 1-7, 10, 11', TS_IDS],
      ['ts', TimeInfo.YEAR, false, '2019', '2020', '(1) 7', TS_IDS],
      ['dt', TimeInfo.DAY, true, '2020-02-28', '2020-02-29', '(5) 1-3, 8, 9', DT_IDS],
      ['dt', TimeInfo.DAY, false, '2020-02-29', '2020-03-01', '(4) 1-3, 9', DT_IDS],
      ['dt', TimeInfo.MONTH, true, '2020 Feb', '2020 Mar', '(7) 1-4, 8-10', DT_IDS],
   ]

   /**
    * Number range slider ranges, as RANGES (the ticks are matched by their whole label, the first one that
    * matches). Ticks: INT (pairNumbers1 intEq) every 2 from -6, DEC (DECIMAL(12,4), decEq) and RL (REAL,
    * pairNumbers2 rlEq) every 1, BIG (BIGINT, bigEq) every 1 from 2^53-1 (long ticks since the fix of #82645; they
    * were doubles that skip the odd values). Data: INT 0, 0, -5, 7, 100, _, _, 7, 1, -1, 99; DEC 2.5, 2.5000,
    * 0.1, -0.0001, _, 0, 1, 2.4999, 2.5001, -2.5; RL 0.1, 0.1, 0.15, 0.5, 1, -0.1, 2.718, _, 0, 0.3333333;
    * BIG 2^53, 2^53, 2^53+1, 2^53+2, 2^53+3 (products 1-5), 2^53-1 (11). Products left out (_) keep the ticks small.
    */
   static final List<Integer> INT_IDS = [1, 2, 3, 4, 5, 8, 9, 10, 11]
   static final List<Integer> DEC_IDS = [1, 2, 3, 4, 6, 7, 8, 9, 10]
   static final List<Integer> RL_IDS = [1, 2, 3, 4, 5, 6, 7, 9, 10]
   static final List<Integer> BIG_IDS = [1, 2, 3, 4, 5, 11]
   static final String P53 = '9007199254740992'

   static final List<List> NUMBER_RANGES = [
      ['int', TimeInfo.NUMBER, true, '0', '6', '(3) 1, 2, 9', INT_IDS],
      ['int', TimeInfo.NUMBER, false, '0', '8', '(5) 1, 2, 4, 8, 9', INT_IDS],
      ['dec', TimeInfo.NUMBER, true, '-1', '2', '(4) 3, 4, 6, 7', DEC_IDS],
      ['dec', TimeInfo.NUMBER, true, '2', '3', '(4) 1, 2, 8, 9', DEC_IDS],
      ['dec', TimeInfo.NUMBER, false, '-3', '0', '(2) 4, 10', DEC_IDS],
      ['rl', TimeInfo.NUMBER, true, '0', '1', '(7) 1-5, 9, 10', RL_IDS],
      ['rl', TimeInfo.NUMBER, false, '-1', '0', '(1) 6', RL_IDS],
      ['big', TimeInfo.NUMBER, true, '9007199254740991', P53, '(3) 1, 2, 11', BIG_IDS],
      ['big', TimeInfo.NUMBER, false, P53, '9007199254740994', '(3) 1-3', BIG_IDS],
      ['big', TimeInfo.NUMBER, false, '9007199254740994', '9007199254740996', '(2) 4, 5', BIG_IDS],
   ]

   static final Map<String, String> RANGE_SHEETS = [ts: 'pairDates1_', dt: 'pairDates1_', int: 'pairNumbers1_',
                                                    dec: 'pairNumbers1_', big: 'pairNumbers2_', rl: 'pairNumbers2_']

   static final Map<Integer, String> UNITS = [(TimeInfo.DAY): 'day', (TimeInfo.HOUR): 'hour',
                                              (TimeInfo.MONTH): 'month', (TimeInfo.YEAR): 'year',
                                              (TimeInfo.NUMBER): 'number']

   def 'rangeDates_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsRangeDates_' + db, 'rangeDates_' + db)
      List<String> problems = ranges(vt, db, RANGES)

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   def 'rangeNumbers_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsRangeNumbers_' + db, 'rangeNumbers_' + db)
      List<String> problems = ranges(vt, db, NUMBER_RANGES)

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Run the slider ranges (RANGES rows) on both sides, write summary.txt.
    * @return the problems
    */
   private static List<String> ranges(ViewsheetTest vt, String db, List<List> all) {
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []
      // one viewsheet per column, unit and inclusion: a slider always restricts its table, so one slider per sheet
      Map<String, List<List>> groups = all.groupBy { it[0] + UNITS[it[1]] + (it[2] ? '' : 'Excl') }
      groups.each { k, v -> assert v.collect { it[6] }.unique().size() == 1: 'one product list per slider: ' + k }

      groups.each { String key, List<List> ranges ->
         String col = ranges[0][0]
         int unit = ranges[0][1]
         boolean incl = ranges[0][2]
         String name = 'vsRange' + key.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, RANGE_SHEETS[col] + db, col + 'Eq_' + db, name, ranges[0][6]) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            TimeSliderVSAssembly slider = new TimeSliderVSAssembly(vs, 'RS' + t)
            slider.setTableName(t)
            SingleTimeInfo info = new SingleTimeInfo()
            info.setDataRef(c)
            info.setRangeTypeValue(unit)
            slider.setTimeInfo(info)
            slider.setUpperInclusiveValue(incl)
            vs.addAssembly(slider)
         }

         ranges.each { List r ->
            String label = col + ' ' + UNITS[unit] + ' ' + r[3] + (incl ? '..' : '->') + r[4]
            open(vt)
            ViewsheetSandbox box = sandbox(vt)
            List<String> errs = ['P', 'M'].collect { t ->
               slide(vt, box, 'RS' + t, r[3], r[4], unit == TimeInfo.NUMBER)
            }
            box = sandbox(vt)
            String a = errs[0] ?: ids(box.getVSTableLens('TP', false))
            String b = errs[1] ?: ids(box.getVSTableLens('TM', false))
            String path = plan(box, 'P')
            String mPath = plan(box, 'M')

            if(mPath != 'memory') {
               problems << label + ': M is not computed in memory (' + mPath + ')'
            }

            String id = label + '_' + db
            lines << judge(String.format('%-36s %-6s', label, path), id, a, b, r[5], problems)
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      problems.each { println 'PROBLEM ' + it }
      return problems
   }

   /**
    * Calendar selections: [name, double calendar, dates as the viewer sends them, expected TS rows, expected DT
    * rows]. Dates: d&lt;year&gt;-&lt;month from 0&gt;-&lt;day&gt;, w&lt;year&gt;-&lt;month&gt;-&lt;week of month&gt;,
    * m&lt;year&gt;-&lt;month&gt;, y&lt;year&gt;. A single calendar ORs its dates (adjacent ones are merged into one
    * range); a double calendar in range mode selects from the first date to the end of the second. Each day,
    * week, month or year is a half-open range [start, next start) computed in the JVM time zone. Weeks start on
    * Sunday (week.start unset): week 5 of February 2020 is 2020-02-23 .. 2020-02-29. Data as in RANGES (all rows).
    */
   static final List<List> CALENDARS = [
      ['day', false, ['d2020-1-29'], '(4) 1-4', '(4) 1-3, 9'],
      ['twoDays', false, ['d2020-1-28', 'd2020-2-1'], '(4) 5, 6, 10, 11', '(3) 4, 8, 10'],
      ['adjacentDays', false, ['d2020-1-29', 'd2020-2-1'], '(7) 1-6, 11', '(6) 1-4, 9, 10'],
      ['week', false, ['w2020-1-5'], '(5) 1-4, 10', '(5) 1-3, 8, 9'],
      ['month', false, ['m2020-1'], '(5) 1-4, 10', '(5) 1-3, 8, 9'],
      ['year', false, ['y2019'], '(1) 7', '(1) 5'],
      ['range', true, ['d2020-1-28', 'd2020-2-1'], '(8) 1-6, 10, 11', '(7) 1-4, 8-10'],
      ['rangeReversed', true, ['d2020-2-1', 'd2020-1-28'], '(8) 1-6, 10, 11', '(7) 1-4, 8-10'],
      ['rangeMonths', true, ['m2020-1', 'm2020-2'], '(8) 1-6, 10, 11', '(7) 1-4, 8-10'],
   ]

   def 'calendar_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsCalendarTs_' + db, 'calendar_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      ['ts', 'dt'].each { String col ->
         String name = 'vsCalendar' + col.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         // a single calendar (CS) and a double calendar in range mode (CD) on each side; an empty calendar adds
         // no condition, and each selection starts from a newly opened viewsheet
         build(vt, 'pairDates1_' + db, col + 'Eq_' + db, name) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            ['CS', 'CD'].each { kind ->
               CalendarVSAssembly cal = new CalendarVSAssembly(vs, kind + t)
               cal.setTableName(t)
               cal.setDataRef(c)

               if(kind == 'CD') {
                  cal.setViewModeValue(CalendarVSAssemblyInfo.DOUBLE_CALENDAR_MODE)
               }

               vs.addAssembly(cal)
            }
         }

         CALENDARS.each { List r ->
            String label = col + ' ' + r[0] + ' ' + r[2].join(',')
            boolean dual = r[1]
            List<String> dates = r[2]
            open(vt)

            ['P', 'M'].each { t ->
               def event = ImmutableCalendarSelectionEvent.builder()
                  .dates(dates as String[])
                  .currentDate1(dates[0].substring(1).replaceAll(/^(\d+-\d+).*$/, '$1'))
                  .currentDate2(dual ? dates[1].substring(1).replaceAll(/^(\d+-\d+).*$/, '$1') : null)
                  .build()
               vt.viewsheetResource.applyCalendar((dual ? 'CD' : 'CS') + t, event, vt.principal)
            }

            ViewsheetSandbox box = sandbox(vt)
            String a = ids(box.getVSTableLens('TP', false))
            String b = ids(box.getVSTableLens('TM', false))
            String path = plan(box, 'P')
            String mPath = plan(box, 'M')

            if(mPath != 'memory') {
               problems << label + ': M is not computed in memory (' + mPath + ')'
            }

            String id = label + '_' + db
            String expected = col == 'ts' ? r[3] : r[4]
            lines << judge(String.format('%-44s %-6s', label, path), id, a, b, expected, problems)
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Number columns aggregated without groups: [column, sheet, table, products, formula]. The products leave out
    * the values whose sum overflows (as in NUMBER_RANGES).
    */
   static final List<List> AGG_NUMBERS = [
      ['int', 'pairNumbers1_', 'intEq_', INT_IDS], ['dec', 'pairNumbers1_', 'decEq_', DEC_IDS],
      ['rl', 'pairNumbers2_', 'rlEq_', RL_IDS], ['big', 'pairNumbers2_', 'bigEq_', BIG_IDS],
   ].collectMany { r -> ['Sum', 'Average'].collect { r + [it] } }

   def 'selAgg_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsSelAggStr_' + db, 'selAgg_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      // VS grouped, PRODUCT_ID counted: a list on the group column (SG) and one on the count (SA)
      build(vt, 'pairStrings1_' + db, 'vsEq_' + db, 'vsSelAggStr_' + db, null, { TableAssembly t ->
         aggregate(t, 1, 0, AggregateFormula.COUNT_ALL)
      }) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         addList(vs, 'SG' + t, t, c)
         addList(vs, 'SA' + t, t, cols.getAttribute(0))
      }

      ['SG': 'group', 'SA': 'count'].each { sel, kind ->
         eachItem(vt, sel, kind, db, lines, problems) { key -> null }
      }

      // a number column summed and averaged without groups: the list has one item, the aggregate, and selecting
      // it compares the aggregate with the value read back from it
      AGG_NUMBERS.each { List r ->
         String col = r[0]
         // AggregateFormula is not loaded in a static initializer: it needs the server
         AggregateFormula formula = r[4] == 'Sum' ? AggregateFormula.SUM : AggregateFormula.AVG
         String kind = col + ' ' + formula.getFormulaName().toLowerCase()
         String name = 'vsSelAgg' + col.capitalize() + formula.getFormulaName() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, r[1] + db, r[2] + db, name, r[3], { TableAssembly t ->
            aggregate(t, -1, 1, formula)
         }) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            addList(vs, 'SA' + t, t, cols.getAttribute(cols.getAttributeCount() - 1))
         }

         selectOnly(vt, 'SA', kind, db, lines, problems)
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['group:', 'count:', 'int ', 'dec ', 'rl ', 'big '], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Composite slider ranges on (VS, PRODUCT_ID) of DB/pairStrings1_&lt;db&gt; vsEq: [first product, last product].
    * Each tick is one product; the ticks are found by their product (the value after the last "::"). A user
    * expects the products of the ticks from the first to the last one, in the order the slider shows them.
    */
   static final List<List<Integer>> COMPOSITE_RANGES = [
      [12, 13],   // NULL only
      [25, 6],    // the last NULL to ''
      [6, 5],     // '' to ' abc'
      [5, 8],     // ' abc' .. a_c
      [1, 3],     // abc,1 .. ABC,3: the slider orders ignoring case, a database may not
      [2, 4],     // abc,2 .. 'abc ',4: trailing blank
      [3, 11],    // ABC .. abd
      [11, 9],    // abd .. O'Brien over the text 'null'
      [10, 10],   // the text 'null' alone (viewer: two ticks at least, so with the next one)
      [12, 9],    // all
   ]

   def 'compositeSlider_#db' () {
      String name = 'vsCompositeSlider_' + db
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^' + name, 'compositeSlider_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []
      build(vt, 'pairStrings1_' + db, 'vsEq_' + db, name) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         TimeSliderVSAssembly slider = new TimeSliderVSAssembly(vs, 'RC' + t)
         slider.setTableName(t)
         CompositeTimeInfo info = new CompositeTimeInfo()
         info.setDataRefs([c, cols.getAttribute(0)] as DataRef[])
         slider.setTimeInfo(info)
         // as the binding dialog does; otherwise the saved slider is read back with a single time info
         ((TimeSliderVSAssemblyInfo) slider.getInfo()).setComposite(true)
         vs.addAssembly(slider)
      }

      open(vt)
      ViewsheetSandbox box = sandbox(vt)
      box.resetAll(new ChangedAssemblyList())
      Map<String, List<SelectionValue>> ticks = ['P', 'M'].collectEntries { t ->
         TimeSliderVSAssembly s = (TimeSliderVSAssembly) box.getViewsheet().getAssembly('RC' + t)
         [(t): (s.getSelectionList()?.getSelectionValues() ?: new SelectionValue[0]) as List]
      }
      ticks.each { t, list -> lines << 'ticks ' + t + ': ' + list.collect { "'" + it.getValue() + "'" }.join(', ') }
      def product = { SelectionValue v -> v.getValue().replaceAll(/^.*::/, '') as int }

      COMPOSITE_RANGES.each { List<Integer> r ->
         String label = 'composite ' + r[0] + '..' + r[1]
         int first = ticks.P.findIndexOf { product(it) == r[0] }
         int last = r[0] == r[1] ? first + 1 : ticks.P.findIndexOf { product(it) == r[1] }
         String expected = first < 0 || last <= first ? null :
            idList(ticks.P[first..last].collect { product(it) })
         open(vt)
         List<String> got = ['P', 'M'].collect { t ->
            int s = ticks[t].findIndexOf { product(it) == r[0] }
            int e = r[0] == r[1] ? s + 1 : ticks[t].findIndexOf { product(it) == r[1] }

            if(s < 0 || e <= s) {
               return 'no range (' + s + ', ' + e + ')'
            }

            try {
               ApplySelectionListEvent event = new ApplySelectionListEvent()
               event.setType(ApplySelectionListEvent.Type.APPLY)
               event.setSelectStart(s)
               event.setSelectEnd(e)
               vt.viewsheetResource.applySelection('RC' + t, event, vt.principal)
               return null
            }
            catch(Exception ex) {
               return error(ex)
            }
         }

         box = sandbox(vt)
         String a = got[0] ?: ids(box.getVSTableLens('TP', false))
         String b = got[1] ?: ids(box.getVSTableLens('TM', false))
         String path = plan(box, 'P')

         if(plan(box, 'M') != 'memory') {
            problems << label + ': M is not computed in memory (' + plan(box, 'M') + ')'
         }

         lines << judge(String.format('%-18s %-6s', label, path), label + '_' + db, a, b, expected, problems)
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['composite '], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Two selection lists on one table: SV on VS (mergeable) and SE on E, a viewsheet calculated field
    * field['VS'] (a script, never mergeable): [name, VS items, E items], items as shown in summary.txt of selNull.
    * Conditions joined by AND only are split (PreAssetQuery.mergeWhere): the mergeable ones go to SQL and the
    * others are evaluated in memory (with an OR the whole list stays in memory; not sampled: the NULL item that
    * gives an OR is incompatible once the other list selects a text, and an incompatible item adds no condition).
    */
   static final List<List> MIXED = [
      ['vs abc', ["'abc'"], []],
      ['e abc', [], ["'abc'"]],
      ['both abc', ["'abc'"], ["'abc'"]],
      ['both abd', ["'abd'"], ["'abd'"]],
   ]

   def 'mixedMerge_#db' () {
      String name = 'vsMixedMerge_' + db
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^' + name, 'mixedMerge_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []
      build(vt, 'pairStrings1_' + db, 'vsEq_' + db, name) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         CalculateRef calc = new CalculateRef(true)
         ExpressionRef expr = new ExpressionRef(null, 'E')
         expr.setExpression("field['VS']")
         calc.setDataRef(expr)
         calc.setDataType(XSchema.STRING)
         calc.setSQL(false)
         vs.addCalcField(t, calc)
         addList(vs, 'SV' + t, t, c)
         addList(vs, 'SE' + t, t, new ColumnRef(new AttributeRef(null, 'E')))
      }

      MIXED.each { List r ->
         String label = r[0]
         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         Map<String, Map<String, SelectionValue>> all = ['SVP', 'SEP', 'SVM', 'SEM'].collectEntries {
            [(it): items(box, it)]
         }
         open(vt)

         // a side without one of the items is not selected
         List<String> missing = ['P', 'M'].collect { t ->
            List<String> lost = []
            [SV: r[1], SE: r[2]].each { sel, List<String> keys ->
               keys.findAll { !all[sel + t][it] }.each { lost << sel + ' ' + it }
            }

            if(lost) {
               return 'no item ' + lost.join(', ')
            }

            // one click per item, as in the viewer
            [SV: r[1], SE: r[2]].each { sel, List<String> keys ->
               keys.each { k -> select(vt, sel + t, all[sel + t][k]) }
            }

            return null
         }

         box = sandbox(vt)
         String a = missing[0] ?: ids(box.getVSTableLens('TP', false))
         String b = missing[1] ?: ids(box.getVSTableLens('TM', false))
         String path = plan(box, 'P')

         if(plan(box, 'M') != 'memory') {
            problems << label + ': M is not computed in memory (' + plan(box, 'M') + ')'
         }

         lines << judge(String.format('%-20s %-6s', label, path), 'mixed:' + label + '_' + db, a, b, null,
                        problems)
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['mixed:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Charts (vsChartDate): name -> [table, date level of the dimension (null: no dimension), ranking
    * [option, n, others] or null, expected rows]. Each chart shows Count, Sum and Average of PRODUCT_ID (of INT for
    * "int all") by the dimension; a row is "group|count|sum|average", the average rounded to 3 decimals (the
    * databases return 4 to 16 digits). Tables: ts = tsEq of DB/pairDates1_&lt;db&gt; (data in RANGES; NULL for
    * products 12-25), dt = dtEq (DATE, a time of day on Oracle), int = intEq of DB/pairNumbers1_&lt;db&gt;
    * restricted to products 4, 5, 6, 8, 11 (7, 100, 2147483647, 7, 99: the sum is above 2^31). Week of year and
    * day of week count from Sunday (week.start unset), a week of year is the week that holds the day (US rule, as
    * in memory). The expected rows were derived from the data.
    */
   static final Map<String, List> CHARTS = [
      'ts year': ['ts', XConstants.YEAR_DATE_GROUP, null, '1999-01-01 00:00|1|9|9, 2019-01-01 00:00|1|7|7, 2020-01-01 00:00|8|42|5.25, 2021-01-01 00:00|1|8|8, null|14|259|18.5'],
      'ts quarter': ['ts', XConstants.QUARTER_DATE_GROUP, null, '1999-10-01 00:00|1|9|9, 2019-10-01 00:00|1|7|7, 2020-01-01 00:00|8|42|5.25, 2021-01-01 00:00|1|8|8, null|14|259|18.5'],
      'ts month': ['ts', XConstants.MONTH_DATE_GROUP, null, '1999-12-01 00:00|1|9|9, 2019-12-01 00:00|1|7|7, 2020-02-01 00:00|5|20|4, 2020-03-01 00:00|3|22|7.333, 2021-01-01 00:00|1|8|8, null|14|259|18.5'],
      'ts week': ['ts', XConstants.WEEK_DATE_GROUP, null, '1999-12-26 00:00|1|9|9, 2019-12-29 00:00|1|7|7, 2020-02-23 00:00|5|20|4, 2020-03-01 00:00|3|22|7.333, 2020-12-27 00:00|1|8|8, null|14|259|18.5'],
      'ts day': ['ts', XConstants.DAY_DATE_GROUP, null, '1999-12-31 00:00|1|9|9, 2019-12-31 00:00|1|7|7, 2020-02-28 00:00|1|10|10, 2020-02-29 00:00|4|10|2.5, 2020-03-01 00:00|3|22|7.333, 2021-01-01 00:00|1|8|8, null|14|259|18.5'],
      'ts hour': ['ts', XConstants.HOUR_DATE_GROUP, null, '1999-12-31 23:00|1|9|9, 2019-12-31 23:00|1|7|7, 2020-02-28 12:00|1|10|10, 2020-02-29 00:00|2|3|1.5, 2020-02-29 13:00|1|3|3, 2020-02-29 23:00|1|4|4, 2020-03-01 00:00|2|11|5.5, 2020-03-01 13:00|1|11|11, 2021-01-01 12:00|1|8|8, null|14|259|18.5'],
      'ts quarterOfYear': ['ts', XConstants.QUARTER_OF_YEAR_DATE_GROUP, null, '1|9|50|5.556, 4|2|16|8, null|14|259|18.5'],
      'ts monthOfYear': ['ts', XConstants.MONTH_OF_YEAR_DATE_GROUP, null, '12|2|16|8, 1|1|8|8, 2|5|20|4, 3|3|22|7.333, null|14|259|18.5'],
      'ts weekOfYear': ['ts', XConstants.WEEK_OF_YEAR_DATE_GROUP, null, '10|3|22|7.333, 1|3|24|8, 9|5|20|4, null|14|259|18.5'],
      'ts dayOfMonth': ['ts', XConstants.DAY_OF_MONTH_DATE_GROUP, null, '1|4|30|7.5, 28|1|10|10, 29|4|10|2.5, 31|2|16|8, null|14|259|18.5'],
      'ts dayOfWeek': ['ts', XConstants.DAY_OF_WEEK_DATE_GROUP, null, '1|3|22|7.333, 3|1|7|7, 6|3|27|9, 7|4|10|2.5, null|14|259|18.5'],
      'ts hourOfDay': ['ts', XConstants.HOUR_OF_DAY_DATE_GROUP, null, '0|4|14|3.5, 12|2|18|9, 13|2|14|7, 23|3|20|6.667, null|14|259|18.5'],
      // Month ranked by Count: NULL (14) is the largest group; three months tie at 1 (top 4 keeps the first)
      'ts month top 3 others': ['ts', XConstants.MONTH_DATE_GROUP, [XCondition.TOP_N, 3, true], '2020-02-01 00:00|5|20|4, 2020-03-01 00:00|3|22|7.333, Others|3|24|8, null|14|259|18.5'],
      'ts month top 4 others': ['ts', XConstants.MONTH_DATE_GROUP, [XCondition.TOP_N, 4, true], '1999-12-01 00:00|1|9|9, 2020-02-01 00:00|5|20|4, 2020-03-01 00:00|3|22|7.333, Others|2|15|7.5, null|14|259|18.5'],
      'ts month top 4': ['ts', XConstants.MONTH_DATE_GROUP, [XCondition.TOP_N, 4, false], '1999-12-01 00:00|1|9|9, 2020-02-01 00:00|5|20|4, 2020-03-01 00:00|3|22|7.333, null|14|259|18.5'],
      'ts month bottom 2 others': ['ts', XConstants.MONTH_DATE_GROUP, [XCondition.BOTTOM_N, 2, true], '1999-12-01 00:00|1|9|9, 2019-12-01 00:00|1|7|7, Others|23|309|13.435'],
      'dt month': ['dt', XConstants.MONTH_DATE_GROUP, null, '1999-12-01 00:00|1|7|7, 2019-12-01 00:00|1|5|5, 2020-02-01 00:00|5|23|4.6, 2020-03-01 00:00|2|14|7, 2020-12-01 00:00|1|11|11, 2021-01-01 00:00|1|6|6, null|14|259|18.5'],
      // Week on a DATE column: SQL Server's week expression subtracts a number from the date
      'dt week': ['dt', XConstants.WEEK_DATE_GROUP, null, '1999-12-26 00:00|1|7|7, 2019-12-29 00:00|1|5|5, 2020-02-23 00:00|5|23|4.6, 2020-03-01 00:00|2|14|7, 2020-12-27 00:00|2|17|8.5, null|14|259|18.5'],
      'dt day': ['dt', XConstants.DAY_DATE_GROUP, null, '1999-12-31 00:00|1|7|7, 2019-12-31 00:00|1|5|5, 2020-02-28 00:00|1|8|8, 2020-02-29 00:00|4|15|3.75, 2020-03-01 00:00|2|14|7, 2020-12-31 00:00|1|11|11, 2021-01-01 00:00|1|6|6, null|14|259|18.5'],
      'dt dayOfWeek': ['dt', XConstants.DAY_OF_WEEK_DATE_GROUP, null, '1|2|14|7, 3|1|5|5, 5|1|11|11, 6|3|21|7, 7|4|15|3.75, null|14|259|18.5'],
      'int all': ['int', null, null, '5|2147483860|429496772'],
   ]

   static final Map<String, List> CHART_TABLES = [ts: ['pairDates1_', 'tsEq_', null],
                                                  dt: ['pairDates1_', 'dtEq_', null],
                                                  int: ['pairNumbers1_', 'intEq_', [4, 5, 6, 8, 11]]]

   def 'chartDate_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsChartDateTs_' + db, 'chartDate_' + db)
      vt.ensurePrincipal()
      // the expected week of year, week and day of week of CHARTS count from Sunday
      assert Tool.getFirstDayOfWeek() == Calendar.SUNDAY: 'CHARTS expects weeks that start on Sunday (week.start ' +
         'unset), the first day of week is ' + Tool.getFirstDayOfWeek()
      List<String> lines = []
      List<String> problems = []

      CHART_TABLES.keySet().each { String tkey ->
         Map<String, List> charts = buildCharts(vt, db, tkey, 'vsChartDate' + tkey.capitalize() + '_' + db)
         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         charts.eachWithIndex { e, i ->
            List<String> got = ['P', 'M'].collect { t ->
               try {
                  return chartRows((DataSet) box.getData('C' + i + t))
               }
               catch(Exception ex) {
                  return error(ex)
               }
            }

            String path = chartPath(box, 'C' + i + 'P')

            if(chartPath(box, 'C' + i + 'M') != 'memory') {
               problems << e.key + ': M is not computed in memory (' + chartPath(box, 'C' + i + 'M') + ')'
            }

            lines << judge(String.format('%-26s %-8s', e.key, path), 'chart:' + e.key + '_' + db, got[0], got[1],
                           e.value[3], problems)
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['chart:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Build the viewsheet name (vt.asset_id is set to it) with the CHARTS of table tkey (CHART_TABLES) as C&lt;i&gt;P and
    * C&lt;i&gt;M.
    * @return the charts, in the order of their index i
    */
   private static Map<String, List> buildCharts(ViewsheetTest vt, String db, String tkey, String name) {
      List src = CHART_TABLES[tkey]
      Map<String, List> charts = CHARTS.findAll { it.value[0] == tkey }
      vt.asset_id = '1^128^__NULL__^' + name
      build(vt, src[0] + db, src[1] + db, name, src[2], null) {
         Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         String id = cols.getAttribute(0).getName()
         charts.eachWithIndex { e, i -> addChart(vs, 'C' + i + t, t, c, id, e.value) }
      }

      return charts
   }

   /**
    * Date comparisons (vsDateCompare): name -> [table (CHART_TABLES), periods, interval [level, context level,
    * granularity], expected rows]. Periods: [date level, previous count, end day, inclusive] for standard periods
    * (the end day fixed, not today), a list of [start, end] days for custom ones. The comparison shows the values
    * (no change). Each chart is Count, Sum and Average of PRODUCT_ID by the date at day level, which the comparison
    * regroups; its conditions (a BETWEEN per period, ANDed with the interval's) go to the bound table's pre
    * conditions. The data is that of CHARTS (TS and DT of RANGES).
    */
   static final Map<String, List> DC_CHARTS = [
      'year prev 1 to 02-29': [[XConstants.YEAR_DATE_GROUP, 1, '2020-02-29', true],
                               [DateComparisonInfo.ALL, null, DateComparisonInfo.MONTH]],
      'year prev 1 to 02-28': [[XConstants.YEAR_DATE_GROUP, 1, '2020-02-28', true],
                               [DateComparisonInfo.ALL, null, DateComparisonInfo.MONTH]],
      'month prev 1 excl 03-01': [[XConstants.MONTH_DATE_GROUP, 1, '2020-03-01', false],
                                  [DateComparisonInfo.ALL, null, DateComparisonInfo.DAY]],
      'week prev 1 to 03-01': [[XConstants.WEEK_DATE_GROUP, 1, '2020-03-01', true],
                               [DateComparisonInfo.ALL, null, DateComparisonInfo.DAY]],
      'month prev 2 mtd 03-01': [[XConstants.MONTH_DATE_GROUP, 2, '2020-03-01', true],
                                 [DateComparisonInfo.MONTH_TO_DATE, XConstants.MONTH_DATE_GROUP,
                                  DateComparisonInfo.DAY]],
      'year prev 1 ytd 03-01': [[XConstants.YEAR_DATE_GROUP, 1, '2020-03-01', true],
                                [DateComparisonInfo.YEAR_TO_DATE, XConstants.YEAR_DATE_GROUP,
                                 DateComparisonInfo.MONTH]],
      'month prev 2 same day 02-29': [[XConstants.MONTH_DATE_GROUP, 2, '2020-02-29', true],
                                      [DateComparisonInfo.SAME_DAY, XConstants.MONTH_DATE_GROUP,
                                       DateComparisonInfo.DAY]],
      'custom 12-31, 02-29..03-01': [[['2019-12-31', '2019-12-31'], ['2020-02-29', '2020-03-01']],
                                     [DateComparisonInfo.ALL, null, DateComparisonInfo.DAY]],
   ]

   /**
    * Cases of more than one chart on the same table: name -> the DC_CHARTS of its charts, in order; the last one is
    * judged. Each other case is one chart alone in its viewsheet.
    */
   static final Map<String, List<String>> DC_SHARED = [
      'two charts: week prev 1 to 03-01 after year prev 1 to 02-29': ['year prev 1 to 02-29', 'week prev 1 to 03-01'],
   ]

   def 'dateCompare_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsDateCompareTs_' + db, 'dateCompare_' + db)
      vt.ensurePrincipal()
      assert Tool.getFirstDayOfWeek() == Calendar.SUNDAY: 'DC_CHARTS expects weeks that start on Sunday ' +
         '(week.start unset), the first day of week is ' + Tool.getFirstDayOfWeek()
      List<String> lines = []
      List<String> problems = []
      Map<String, List<String>> cases = DC_CHARTS.collectEntries { [(it.key): [it.key]] } + DC_SHARED

      ['ts', 'dt'].each { String tkey ->
         List src = CHART_TABLES[tkey]

         cases.eachWithIndex { e, n ->
            String name = 'vsDateCompare' + tkey.capitalize() + n + '_' + db
            vt.asset_id = '1^128^__NULL__^' + name
            build(vt, src[0] + db, src[1] + db, name, src[2], null) {
               Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
               String id = cols.getAttribute(0).getName()
               e.value.eachWithIndex { String chart, int i ->
                  List spec = DC_CHARTS[chart]
                  addChart(vs, 'C' + i + t, t, c, id, [tkey, XConstants.DAY_DATE_GROUP, null])
                  ChartVSAssemblyInfo info = (ChartVSAssemblyInfo) vs.getAssembly('C' + i + t).getVSAssemblyInfo()
                  info.setDateComparisonEnabled(true)
                  info.setDateComparisonInfo(dateComparison(spec[0], spec[1]))
               }
            }

            open(vt)
            ViewsheetSandbox box = sandbox(vt)
            // every chart's data, as the viewer gets them; the last chart is judged
            List<String> got = []
            e.value.eachWithIndex { String chart, int i ->
               got = ['P', 'M'].collect { t ->
                  try {
                     return chartRows((DataSet) box.getData('C' + i + t))
                  }
                  catch(Exception ex) {
                     return error(ex)
                  }
               }
            }

            String last = 'C' + (e.value.size() - 1)
            String path = chartPath(box, last + 'P')

            if(chartPath(box, last + 'M') != 'memory') {
               problems << tkey + ' ' + e.key + ': M is not computed in memory (' + chartPath(box, last + 'M') + ')'
            }

            lines << judge(String.format('%-3s %-28s %-8s', tkey, e.key, path), 'dc:' + tkey + ' ' + e.key + '_' + db,
                           got[0], got[1], DC_EXPECTED[tkey + ' ' + e.value[-1]], problems)
            lines << '    conditions ' + conditionText(box.getDateComparisonConditions(last + 'P'))
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['dc:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Expected rows of DC_CHARTS by "&lt;table&gt; &lt;chart&gt;", derived from the data (the rows as chartRows()
    * writes them).
    */
   static final Map<String, String> DC_EXPECTED = [
      // (month of year, year): Feb 2020 10, 1-4; Dec 2019 7
      'ts year prev 1 to 02-29': '12|2019-01-01 00:00|1|7|7, 2|2020-01-01 00:00|5|20|4',
      'ts year prev 1 to 02-28': '12|2019-01-01 00:00|1|7|7, 2|2020-01-01 00:00|1|10|10',
      // (day of month, month)
      'ts month prev 1 excl 03-01': '28|2020-02-01 00:00|1|10|10, 29|2020-02-01 00:00|4|10|2.5',
      // (day of week, week): Sunday 03-01 5, 6, 11
      'ts week prev 1 to 03-01': '1|2020-03-01 00:00|3|22|7.333, 6|2020-02-23 00:00|1|10|10, 7|2020-02-23 00:00|4|10|2.5',
      // the interval is not inclusive: to date is the day before the end day, the 29th of each month
      'ts month prev 2 mtd 03-01': '1|2020-03-01 00:00|3|22|7.333, 28|2020-02-01 00:00|1|10|10, 29|2020-02-01 00:00|4|10|2.5',
      // 2020-01-01 .. 02-29 and 2019-01-01 .. 02-28
      'ts year prev 1 ytd 03-01': '2|2020-01-01 00:00|5|20|4',
      'ts month prev 2 same day 02-29': '2020-02-29 00:00|4|10|2.5',
      // (day of the periods, the periods' days as the label; period): every row of the chosen days
      'ts custom 12-31, 02-29..03-01': '2019-12-31/2020-02-29|2019|1|7|7, 2019-12-31/2020-02-29|2020|4|10|2.5, 2020-03-01|2020|3|22|7.333',
      'dt year prev 1 to 02-29': '12|2019-01-01 00:00|1|5|5, 2|2020-01-01 00:00|5|23|4.6',
      'dt year prev 1 to 02-28': '12|2019-01-01 00:00|1|5|5, 2|2020-01-01 00:00|1|8|8',
      'dt month prev 1 excl 03-01': '28|2020-02-01 00:00|1|8|8, 29|2020-02-01 00:00|4|15|3.75',
      'dt week prev 1 to 03-01': '1|2020-03-01 00:00|2|14|7, 6|2020-02-23 00:00|1|8|8, 7|2020-02-23 00:00|4|15|3.75',
      'dt month prev 2 mtd 03-01': '1|2020-03-01 00:00|2|14|7, 28|2020-02-01 00:00|1|8|8, 29|2020-02-01 00:00|4|15|3.75',
      'dt year prev 1 ytd 03-01': '2|2020-01-01 00:00|5|23|4.6',
      'dt month prev 2 same day 02-29': '2020-02-29 00:00|4|15|3.75',
      'dt custom 12-31, 02-29..03-01': '2019-12-31/2020-02-29|2019|1|5|5, 2019-12-31/2020-02-29|2020|4|15|3.75, 2020-03-01|2020|2|14|7',
   ]

   /**
    * a condition list as text, dates as yyyy-MM-dd HH:mm:ss.SSS
    */
   private static String conditionText(ConditionList conds) {
      if(conds == null) {
         return 'none'
      }

      SimpleDateFormat fmt = new SimpleDateFormat('yyyy-MM-dd HH:mm:ss.SSS')
      return (0..<conds.getSize()).collect { i ->
         def item = conds.getItem(i)

         if(item instanceof JunctionOperator) {
            return ((JunctionOperator) item).getJunction() == JunctionOperator.OR ? 'or' : 'and'
         }

         XCondition cond = ((ConditionItem) item).getXCondition()
         List vals = cond instanceof AssetCondition ? (0..<((AssetCondition) cond).getValueCount()).collect {
            Object v = ((AssetCondition) cond).getValue(it)
            v instanceof Date ? fmt.format((Date) v) : String.valueOf(v)
         } : []
         return '(' + ((ConditionItem) item).getLevel() + ') ' + vals.join(' .. ')
      }.join(' ')
   }

   /**
    * a date comparison: periods and interval as DC_CHARTS has them; a standard interval ends on the periods' end day
    */
   private static DateComparisonInfo dateComparison(List periods, List interval) {
      DateComparisonInfo dc = new DateComparisonInfo()

      if(periods[0] instanceof List) {
         CustomPeriods custom = new CustomPeriods()
         // as the dialog sets them: the days as text
         custom.setDatePeriods(periods.collect { List p ->
            DatePeriod period = new DatePeriod()
            period.setStartValue(p[0] as String)
            period.setEndValue(p[1] as String)
            return period
         })
         dc.setDateComparisonPeriods(custom)
      }
      else {
         StandardPeriods standard = new StandardPeriods()
         // as the dialog sets them: the design values (the runtime ones are evaluated again from these)
         standard.setDateLevelValue(periods[0] as String)
         standard.setPreCountValue(periods[1] as String)
         standard.setToDayAsEndDay(false)
         standard.setEndDateValue(periods[2] as String)
         standard.setToDate(false)
         standard.setInclusive(periods[3] as boolean)
         dc.setDateComparisonPeriods(standard)
      }

      DateComparisonInterval dci = new DateComparisonInterval()
      dci.setLevelValue(interval[0] as String)
      dci.setGranularityValue(interval[2] as String)

      if(interval[1] != null) {
         dci.setContextLevelValue(interval[1] as String)
         dci.setEndDayAsToDate(true)
      }

      dc.setDateComparisonInterval(dci)
      dc.setComparisonOption(DateComparisonInfo.VALUE)
      return dc
   }

   /**
    * A chart on table tname: the dimension dim at the date level of spec[1] (no dimension when null, the values
    * themselves when NONE_DATE_GROUP), ranked by spec[2],
    * and Count(id), Sum, Average of id (of dim when there is no dimension).
    */
   private static void addChart(Viewsheet vs, String name, String tname, DataRef dim, String id, List spec) {
      ChartVSAssembly chart = new ChartVSAssembly(vs, name)
      chart.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, tname))
      VSChartInfo info = chart.getVSChartInfo()
      String measure = dim.getName()

      if(spec[1] != null) {
         measure = id
         VSChartDimensionRef ref = new VSChartDimensionRef((DataRef) dim.clone())
         ref.setGroupColumnValue(dim.getName())
         // NONE_DATE_GROUP: a dimension on the values themselves (a number column)
         if(spec[1] != XConstants.NONE_DATE_GROUP) {
            ref.setDateLevelValue(spec[1] + '')
         }

         if(spec[2] != null) {
            ref.setRankingOptionValue(spec[2][0] + '')
            ref.setRankingNValue(spec[2][1] + '')
            ref.setRankingColValue('Count(' + id + ')')
            ref.setGroupOthersValue(String.valueOf(spec[2][2]))
         }

         info.addXField(ref)
      }

      ['Count', 'Sum', 'Average'].each { f ->
         VSChartAggregateRef agg = new VSChartAggregateRef()
         agg.setColumnValue(f == 'Count' ? id : measure)
         agg.setFormulaValue(f)
         info.addYField(agg)
      }

      vs.addAssembly(chart)
   }

   /**
    * the rows of a chart, sorted: dates as yyyy-MM-dd HH:mm, the last column (the average) rounded to 3 decimals
    */
   private static String chartRows(DataSet data) {
      List<String> out = []

      for(int r = 0; r < data.getRowCount(); r++) {
         out << (0..<data.getColCount()).collect { c ->
            Object v = data.getData(c, r)

            if(v instanceof Date) {
               return new SimpleDateFormat('yyyy-MM-dd HH:mm').format((Date) v)
            }

            if(v instanceof Number && c == data.getColCount() - 1) {
               v = new BigDecimal(v.toString()).setScale(3, RoundingMode.HALF_UP)
            }

            if(v instanceof Number) {
               return number(v)
            }

            // a label of several lines (the days of custom periods) on one line
            return v == null ? v : v.toString().replace('\n', '/')
         }.join('|')
      }

      return out.sort().join(', ')
   }

   /**
    * where a chart's query runs: "sql" when its table (grouped by the chart) is one SQL; "sql+mem" when only the
    * table under its mirror is and it groups (the GROUP BY is pushed, ranking and Others in memory); "rows" when
    * the table under the mirror is pushed without grouping (the rows are read with SQL and grouped in memory, as
    * for a ranked chart); otherwise "memory"
    */
   private static String chartPath(ViewsheetSandbox box, String name) {
      AssetQuerySandbox aq = box.getAssetQuerySandbox()
      TableAssembly table = new ChartVSAQuery(box, name, false).getTableAssembly(false)
      def merged = { TableAssembly t ->
         AssetQuery.createAssetQuery((TableAssembly) t.clone(), AssetQuerySandbox.RUNTIME_MODE, aq, false, -1L,
                                     true, false).isQueryMergeable(false)
      }

      if(merged(table)) {
         return 'sql'
      }

      TableAssembly base = table instanceof MirrorTableAssembly ? ((MirrorTableAssembly) table).getTableAssembly() :
         null

      if(base == null || !merged(base)) {
         return 'memory'
      }

      return base.getAggregateInfo().isEmpty() ? 'rows' : 'sql+mem'
   }

   /**
    * Brushed charts (vsBrush): name -> [sheet, table, setup of the dimension (dim, id column), expected rows per
    * point]. Each chart shows Count(PRODUCT_ID) by one dimension; every point is brushed (the table TP / TM on the
    * same worksheet table receives the brush, VSAQuery.applySharedCondition) and its Show Details is taken, on
    * both sides. A point is named as pointKey() shows it. The expected rows are those of the point's group in the
    * data (RANGES, NUMBER_RANGES, the VS values of selNull). Named groups: G = abc, '' (the empty member stands
    * for '' and NULL, as the blank item of a list), H = ABC, abd.
    */
   static final Map<String, List> BRUSH_CHARTS = [
      'ts month': ['pairDates1_', 'tsEq_', { VSChartDimensionRef d, String id ->
         d.setDateLevelValue(XConstants.MONTH_DATE_GROUP + '') },
         ['1999-12-01 00:00': '(1) 9', '2019-12-01 00:00': '(1) 7', '2020-02-01 00:00': '(5) 1-4, 10',
          '2020-03-01 00:00': '(3) 5, 6, 11', '2021-01-01 00:00': '(1) 8', 'null': '(14) 12-25']],
      'ts weekOfYear': ['pairDates1_', 'tsEq_', { VSChartDimensionRef d, String id ->
         d.setDateLevelValue(XConstants.WEEK_OF_YEAR_DATE_GROUP + '') },
         ['1': '(3) 7-9', '9': '(5) 1-4, 10', '10': '(3) 5, 6, 11', 'null': '(14) 12-25']],
      'ts hourOfDay': ['pairDates1_', 'tsEq_', { VSChartDimensionRef d, String id ->
         d.setDateLevelValue(XConstants.HOUR_OF_DAY_DATE_GROUP + '') },
         ['0': '(4) 1, 2, 5, 6', '12': '(2) 8, 10', '13': '(2) 3, 11', '23': '(3) 4, 7, 9', 'null': '(14) 12-25']],
      // the Others point stands for the months left out (1999-12, 2019-12, 2021-01)
      'ts month top 3 others': ['pairDates1_', 'tsEq_', { VSChartDimensionRef d, String id ->
         d.setDateLevelValue(XConstants.MONTH_DATE_GROUP + '')
         d.setRankingOptionValue(XCondition.TOP_N + '')
         d.setRankingNValue('3')
         d.setRankingColValue('Count(' + id + ')')
         d.setGroupOthersValue('true') },
         ['2020-02-01 00:00': '(5) 1-4, 10', '2020-03-01 00:00': '(3) 5, 6, 11', "'Others'": '(3) 7-9',
          'null': '(14) 12-25']],
      // a point with a fraction is brushed as BETWEEN v-0.0001 AND v+0.0001, a whole number with =
      'dec': ['pairNumbers1_', 'decEq_', { VSChartDimensionRef d, String id -> },
         ['-2.5': '(1) 10', '-0.0001': '(1) 4', '0': '(1) 6', '0.1': '(1) 3', '1': '(1) 7', '2.4999': '(1) 8',
          '2.5': '(2) 1, 2', '2.5001': '(1) 9', '100': '(1) 11', '12345678.9999': '(1) 5', 'null': '(14) 12-25']],
      'rl': ['pairNumbers2_', 'rlEq_', { VSChartDimensionRef d, String id -> },
         ['-0.1': '(1) 6', '0': '(1) 9', '0.1': '(2) 1, 2', '0.15': '(1) 3', '0.3333333': '(1) 10', '0.5': '(1) 4',
          '1': '(1) 5', '2.718': '(1) 7', '100.25': '(1) 8', '10000000000': '(1) 11', 'null': '(14) 12-25']],
      'vs named group': ['pairStrings1_', 'vsEq_', { VSChartDimensionRef d, String id ->
         SNamedGroupInfo info = new SNamedGroupInfo()
         info.setDataRef(d.getDataRef())
         info.setGroupValue('G', ['abc', ''])
         info.setGroupValue('H', ['ABC', 'abd'])
         d.setNamedGroupInfo(info)
         d.setGroupType(String.valueOf(NamedRangeRef.DATA_GROUP)) },
         ["'G'": '(17) 1, 2, 6, 12-25', "'H'": '(2) 3, 11', "' abc'": '(1) 5', "'a%c'": '(1) 7', "'a_c'": '(1) 8',
          "'abc '": '(1) 4', "'O'Brien'": '(1) 9', "'null'": '(1) 10']],
   ]

   static final Map<String, String> BRUSH_SHEETS = ['pairDates1_': 'Ts', 'pairNumbers1_': 'Dec',
                                                    'pairNumbers2_': 'Rl', 'pairStrings1_': 'Vs']

   def 'brush_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsBrush_' + db, 'brush_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      BRUSH_CHARTS.eachWithIndex { e, n ->
         String chart = e.key
         List spec = e.value
         String name = 'vsBrush' + n + BRUSH_SHEETS[spec[0]] + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name, null, null) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            String id = cols.getAttribute(0).getName()
            ChartVSAssembly assembly = new ChartVSAssembly(vs, 'C' + t)
            assembly.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSChartDimensionRef dim = new VSChartDimensionRef((DataRef) c.clone())
            dim.setGroupColumnValue(c.getName())
            spec[2](dim, id)
            assembly.getVSChartInfo().addXField(dim)
            VSChartAggregateRef agg = new VSChartAggregateRef()
            agg.setColumnValue(id)
            agg.setFormulaValue('Count')
            assembly.getVSChartInfo().addYField(agg)
            vs.addAssembly(assembly)
         }

         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         Map<String, List<String>> points = ['P', 'M'].collectEntries { t ->
            DataSet data = (DataSet) box.getData('C' + t)
            [(t): (0..<data.getRowCount()).collect { pointKey(data.getData(0, it)) }]
         }
         String measure = ((ChartVSAssembly) box.getViewsheet().getAssembly('CP')).getVSChartInfo().getYField(0)
            .getFullName()
         lines << chart + ' points P: ' + points.P.join(', ')
         lines << chart + ' points M: ' + points.M.join(', ')
         (points.P + points.M).unique().each { String point ->
            Closure<String> selected = { String t ->
               points[t].contains(point) ? measure + '^INDEX:' + points[t].indexOf(point) : null
            }

            // brush: the rows of the table on the same worksheet table
            open(vt)
            List<String> brushed = ['P', 'M'].collect { t ->
               if(selected(t) == null) {
                  return 'no point'
               }

               VSChartBrushEvent event = new VSChartBrushEvent()
               event.setChartName('C' + t)
               event.setRangeSelection(false)
               event.setSelected(selected(t))
               vt.viewsheetResource.brushOnChart(event, vt.principal)
               return null
            }
            box = sandbox(vt)
            String a = brushed[0] ?: idsOrError(box, 'TP')
            String b = brushed[1] ?: idsOrError(box, 'TM')

            if(points.M.contains(point) && plan(box, 'V_MM_TM') != 'memory') {
               problems << chart + ' ' + point + ': the brushed table M is not computed in memory'
            }

            lines << judge(String.format('brush   %-22s %-18s %-6s', chart, point, plan(box, 'V_MP_TP')),
                           'brush:' + chart + ' ' + point + '_' + db, a, b, spec[3][point], problems)

            // Show Details of the point
            open(vt)
            List<String> details = ['P', 'M'].collect { t ->
               if(selected(t) == null) {
                  return 'no point'
               }

               VSChartShowDetailsEvent event = new VSChartShowDetailsEvent()
               event.setChartName('C' + t)
               event.setColumn(0)
               event.setRangeSelection(false)
               event.setSelected(selected(t))

               try {
                  return detailIds(vt.viewsheetResource.showDetailOnChart(event, 'C' + t, vt.principal))
               }
               catch(Exception ex) {
                  return error(ex)
               }
            }
            lines << judge(String.format('details %-22s %-18s %-6s', chart, point, ''),
                           'details:' + chart + ' ' + point + '_' + db, details[0], details[1], spec[3][point],
                           problems)
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['brush:', 'details:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Points brushed together (vsMultiBrush), by chart of BRUSH_CHARTS. Points of one dimension are joined into one
    * condition: equal values become ONE_OF (ChartVSAssemblyInfo.convertOr2In), a NULL point or a fraction (BETWEEN)
    * keeps the ORs; a ONE_OF on a named group is expanded to the members' values and IS NULL for a NULL member
    * (VSAQuery.replaceGroupValues). Expected: the rows of the points together.
    */
   static final Map<String, List<List<String>>> MULTI_BRUSH = [
      'ts month': [['2020-02-01 00:00', '2020-03-01 00:00'], ['null', '2020-02-01 00:00']],
      'ts month top 3 others': [["'Others'", '2020-02-01 00:00'], ["'Others'", 'null']],
      'dec': [['0', '1', '100'], ['2.5', '0.1'], ['null', '2.5']],
      'vs named group': [["'G'", "'H'"], ["'G'", "'a_c'"], ["'H'", "'null'"], ["'a%c'", "'O'Brien'"]],
      // values without a twin in case or trailing blanks: no database rule in between
      'vs': [["'a%c'", "'a_c'"], ["'O'Brien'", "'null'"], ['null', "'a_c'"]],
   ]

   def 'multiBrush_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsMultiBrush_' + db, 'multiBrush_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      MULTI_BRUSH.eachWithIndex { e, n ->
         String chart = e.key
         List spec = BRUSH_CHARTS[chart] ?: EXCLUDE_CHARTS[chart]
         String name = 'vsMultiBrush' + n + BRUSH_SHEETS[spec[0]] + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name, null, null) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            String id = cols.getAttribute(0).getName()
            ChartVSAssembly assembly = new ChartVSAssembly(vs, 'C' + t)
            assembly.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSChartDimensionRef dim = new VSChartDimensionRef((DataRef) c.clone())
            dim.setGroupColumnValue(c.getName())
            spec[2](dim, id)
            assembly.getVSChartInfo().addXField(dim)
            VSChartAggregateRef agg = new VSChartAggregateRef()
            agg.setColumnValue(id)
            agg.setFormulaValue('Count')
            assembly.getVSChartInfo().addYField(agg)
            vs.addAssembly(assembly)
         }

         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         Map<String, List<String>> points = ['P', 'M'].collectEntries { t ->
            DataSet data = (DataSet) box.getData('C' + t)
            [(t): (0..<data.getRowCount()).collect { pointKey(data.getData(0, it)) }]
         }
         String measure = ((ChartVSAssembly) box.getViewsheet().getAssembly('CP')).getVSChartInfo().getYField(0)
            .getFullName()

         e.value.each { List<String> pts ->
            String label = pts.join(' + ')
            // the points as the viewer sends a selection of several points
            Closure<String> selected = { String t ->
               pts.every { points[t].contains(it) } ?
                  pts.collect { measure + '^INDEX:' + points[t].indexOf(it) }.join('``') : null
            }
            Map<String, String> rows = spec[3]

            // Oracle stores '' as NULL: product 6 is in the NULL point
            if(db == 'Oracle' && rows.containsKey("''")) {
               rows = rows.findAll { it.key != "''" } + ['null': '(15) 6, 12-25']
            }

            String expected = idList(pts.collectMany { idsOf(rows[it]) }.unique())

            // a click on each point (Ctrl), then a range selection over them (ChartVSAssemblyInfo builds ONE_OF)
            [false, true].each { boolean range ->
               String kind = range ? 'range ' : ''
               open(vt)
               List<String> brushed = ['P', 'M'].collect { t ->
                  if(selected(t) == null) {
                     return 'no point'
                  }

                  VSChartBrushEvent event = new VSChartBrushEvent()
                  event.setChartName('C' + t)
                  event.setRangeSelection(range)
                  event.setSelected(selected(t))
                  vt.viewsheetResource.brushOnChart(event, vt.principal)
                  return null
               }
               box = sandbox(vt)
               String a = brushed[0] ?: idsOrError(box, 'TP')
               String b = brushed[1] ?: idsOrError(box, 'TM')

               if(brushed[1] == null && plan(box, 'V_MM_TM') != 'memory') {
                  problems << kind + chart + ' ' + label + ': the brushed table M is not computed in memory'
               }

               String head = String.format('%-7s %-22s %-34s', range ? 'rbrush' : 'brush', chart, label)
               lines << judge(head + String.format(' %-6s', plan(box, 'V_MP_TP')),
                              'mbrush:' + kind + chart + ' ' + label + '_' + db, a, b, expected, problems)
               lines << '        conditions ' + conditionDetail(brushCondition(box, 'V_MP_TP'))

               open(vt)
               List<String> details = ['P', 'M'].collect { t ->
                  if(selected(t) == null) {
                     return 'no point'
                  }

                  VSChartShowDetailsEvent event = new VSChartShowDetailsEvent()
                  event.setChartName('C' + t)
                  event.setColumn(0)
                  event.setRangeSelection(range)
                  event.setSelected(selected(t))

                  try {
                     return detailIds(vt.viewsheetResource.showDetailOnChart(event, 'C' + t, vt.principal))
                  }
                  catch(Exception ex) {
                     return error(ex)
                  }
               }
               lines << judge(String.format('%-7s %-22s %-34s %-6s', range ? 'rdetail' : 'details', chart, label, ''),
                              'mdetails:' + kind + chart + ' ' + label + '_' + db, details[0], details[1], expected,
                              problems)
            }
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['mbrush:', 'mdetails:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * the products of an id list as idList() writes it: "(4) 1, 2, 12-25" -> [1, 2, 12, ..., 25]
    */
   private static List<Integer> idsOf(String text) {
      String list = text.replaceFirst(/^\(\d+\) ?/, '')

      return list ? list.split(', ').collectMany { String part ->
         part.contains('-') ? ((part.split('-')[0] as int)..(part.split('-')[1] as int)).toList() : [part as int]
      } : []
   }

   /**
    * a condition list as text: "(level) attribute [not] operation [values]", junctions as and / or
    */
   private static String conditionDetail(ConditionList conds) {
      if(conds == null) {
         return 'none'
      }

      return (0..<conds.getSize()).collect { i ->
         def item = conds.getItem(i)

         if(item instanceof JunctionOperator) {
            return ((JunctionOperator) item).getJunction() == JunctionOperator.OR ? 'or' : 'and'
         }

         ConditionItem citem = (ConditionItem) item
         XCondition cond = citem.getXCondition()
         String text = '(' + citem.getLevel() + ') ' + citem.getAttribute()?.getName() + ' ' +
            (cond.isNegated() ? 'not ' : '') + cond.getOperation()

         if(cond instanceof Condition) {
            text += ' [' + (0..<((Condition) cond).getValueCount()).collect {
               Object v = ((Condition) cond).getValue(it)
               v == null ? 'null' : "'" + v + "'"
            }.join(', ') + ']'
         }

         return text
      }.join(' ')
   }

   /**
    * the brush condition a table receives from the charts on the same worksheet table (VSAQuery.applySharedCondition)
    */
   private static ConditionList brushCondition(ViewsheetSandbox box, String name) {
      TableAssembly table = (TableAssembly) box.getAssetQuerySandbox().getWorksheet().getAssembly(name)
      return table?.getPreRuntimeConditionList()?.getConditionList()
   }

   /**
    * Components with their own filter (Conditions of the component), vsOwnFilter: name -> [kind, filter on
    * PRODUCT_ID as [operation, values], expected]. A chart shows Count, Sum, Average of PRODUCT_ID (no dimension),
    * a table the products. All are on the same worksheet table: P (bound directly, as #83276) or M (a mirror).
    * The filter of a component goes into the pre conditions of the table it is bound to (ViewsheetSandbox
    * .getBoundTable); each component must have only its own.
    */
   static final Map<String, List> OWN_FILTERS = [
      'chart id <= 5': ['chart', [XCondition.LESS_THAN, true, [5]], '5|15|3'],
      'chart id >= 4': ['chart', [XCondition.GREATER_THAN, true, [4]], '22|319|14.5'],
      'table id 10..20': ['table', [XCondition.BETWEEN, false, [10, 20]], '(11) 10-20'],
      'chart no filter': ['chart', null, '25|325|13'],
      'table no filter': ['table', null, '(25) 1-25'],
   ]

   def 'ownFilter_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsOwnFilter_' + db, 'ownFilter_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []
      List<String> names = OWN_FILTERS.keySet() as List<String>
      build(vt, 'pairDates1_' + db, 'tsEq_' + db, 'vsOwnFilter_' + db, null, null) {
         Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         DataRef id = cols.getAttribute(0)
         names.eachWithIndex { String key, int i ->
            List spec = OWN_FILTERS[key]
            DynamicBindableVSAssembly assembly

            if(spec[0] == 'chart') {
               addChart(vs, 'F' + i + t, t, id, id.getName(), [null, null, null])
               assembly = (DynamicBindableVSAssembly) vs.getAssembly('F' + i + t)
            }
            else {
               TableVSAssembly table = new TableVSAssembly(vs, 'F' + i + t)
               table.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
               table.setColumnSelection(cols.clone())
               vs.addAssembly(table)
               assembly = table
            }

            if(spec[1] != null) {
               AssetCondition cond = new AssetCondition(id.getDataType())
               cond.setOperation(spec[1][0])
               cond.setEqual(spec[1][1])
               spec[1][2].each { cond.addValue(Tool.getData(id.getDataType(), it as String)) }
               ConditionList conds = new ConditionList()
               conds.append(new ConditionItem((DataRef) id.clone(), cond, 0))
               assembly.setPreConditionList(conds)
            }
         }
      }

      // the components read in order, then in the reverse order in a new viewsheet
      [names, names.reverse()].eachWithIndex { List<String> order, int pass ->
         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         order.each { String key ->
            int i = names.indexOf(key)
            List<String> got = ['P', 'M'].collect { t ->
               try {
                  return OWN_FILTERS[key][0] == 'chart' ? chartRows((DataSet) box.getData('F' + i + t)) :
                     ids(box.getVSTableLens('F' + i + t, false))
               }
               catch(Exception ex) {
                  return error(ex)
               }
            }
            String path = OWN_FILTERS[key][0] == 'chart' ? chartPath(box, 'F' + i + 'P') : plan(box, 'P')
            lines << judge(String.format('%-6s %-18s %-8s', pass == 0 ? 'order' : 'back', key, path),
                           'own:' + (pass == 0 ? '' : 'back ') + key + '_' + db, got[0], got[1],
                           OWN_FILTERS[key][2], problems)
         }

         lines << '    conditions on the worksheet table P: ' +
            conditionText(((TableAssembly) box.getAssetQuerySandbox().getWorksheet().getAssembly('P'))
                             ?.getPreRuntimeConditionList()?.getConditionList())
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['own:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Excluded charts (vsExclude): name -> [sheet, table, setup of the dimension, rows per point (as BRUSH_CHARTS),
    * what is compared ('points': each point left with its count; 'total': the rows left, where the points differ
    * on the two sides by the database rules of case and trailing blanks), the pair excluded together, expected
    * values that do not follow from the rows per point (point or "p1 + p2" -> value)]. Excluding a point adds the
    * negated condition of the point to the chart's own query (ChartVSAssemblyInfo.getZoomConditionList,
    * ConditionUtil.negate: NOT cond OR col IS NULL, a NULL point gives IS NOT NULL); the chart is read again.
    * Expected: the chart without the rows of the excluded points. The top 3 chart ranks again after the exclusion
    * (ties keep the first month, as in CHARTS).
    */
   static final Map<String, List> EXCLUDE_CHARTS = [
      'ts month': BRUSH_CHARTS['ts month'] + ['points', ['null', '2020-02-01 00:00'], [:]],
      'ts weekOfYear': BRUSH_CHARTS['ts weekOfYear'] + ['points', ['null', '9'], [:]],
      'ts hourOfDay': BRUSH_CHARTS['ts hourOfDay'] + ['points', ['null', '0'], [:]],
      'ts month top 3 others': BRUSH_CHARTS['ts month top 3 others'] + ['points', ['null', "'Others'"], [
         'null': "(11) 'Others'=2, 1999-12-01 00:00=1, 2020-02-01 00:00=5, 2020-03-01 00:00=3",
         '2020-02-01 00:00': "(20) 'Others'=2, 1999-12-01 00:00=1, 2020-03-01 00:00=3, null=14",
         '2020-03-01 00:00': "(22) 'Others'=2, 1999-12-01 00:00=1, 2020-02-01 00:00=5, null=14",
         "'Others'": '(22) 2020-02-01 00:00=5, 2020-03-01 00:00=3, null=14',
         // after null is excluded the chart ranks again: Others is 2019-12 and 2021-01, 1999-12 is a point of its own
         "null + 'Others'": '(9) 1999-12-01 00:00=1, 2020-02-01 00:00=5, 2020-03-01 00:00=3']],
      'dec': BRUSH_CHARTS['dec'] + ['points', ['null', '2.5'], [:]],
      'rl': BRUSH_CHARTS['rl'] + ['points', ['null', '0.1'], [:]],
      // VS values (selNull): abc 1, 2; ABC 3; 'abc ' 4; ' abc' 5; '' 6 (NULL on Oracle); a%c 7; a_c 8; O'Brien 9;
      // the text 'null' 10; abd 11; NULL 12-25
      'vs': ['pairStrings1_', 'vsEq_', { VSChartDimensionRef d, String id -> },
         ["'abc'": '(2) 1, 2', "'ABC'": '(1) 3', "'abc '": '(1) 4', "' abc'": '(1) 5', "''": '(1) 6',
          "'a%c'": '(1) 7', "'a_c'": '(1) 8', "'O'Brien'": '(1) 9', "'null'": '(1) 10', "'abd'": '(1) 11',
          'null': '(14) 12-25'], 'total', ['null', "'abd'"], [:]],
      'vs named group': BRUSH_CHARTS['vs named group'] + ['total', ["'G'", "'H'"], [:]],
   ]

   def 'exclude_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsExclude_' + db, 'exclude_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      EXCLUDE_CHARTS.eachWithIndex { e, n ->
         String chart = e.key
         List spec = e.value
         Map<String, String> rows = spec[3]
         String mode = spec[4]

         // Oracle stores '' as NULL: product 6 is in the NULL point
         if(db == 'Oracle' && rows.containsKey("''")) {
            rows = rows.findAll { it.key != "''" } + ['null': '(15) 6, 12-25']
         }

         String name = 'vsExclude' + n + BRUSH_SHEETS[spec[0]] + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name, null, null) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            String id = cols.getAttribute(0).getName()
            ChartVSAssembly assembly = new ChartVSAssembly(vs, 'C' + t)
            assembly.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSChartDimensionRef dim = new VSChartDimensionRef((DataRef) c.clone())
            dim.setGroupColumnValue(c.getName())
            spec[2](dim, id)
            assembly.getVSChartInfo().addXField(dim)
            VSChartAggregateRef agg = new VSChartAggregateRef()
            agg.setColumnValue(id)
            agg.setFormulaValue('Count')
            assembly.getVSChartInfo().addYField(agg)
            vs.addAssembly(assembly)
         }

         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         String measure = ((ChartVSAssembly) box.getViewsheet().getAssembly('CP')).getVSChartInfo().getYField(0)
            .getFullName()
         lines << chart + ' P: ' + chartPoints(box, 'CP', 'points')
         lines << chart + ' M: ' + chartPoints(box, 'CM', 'points')
         List<List<String>> excludes = rows.keySet().collect { [it] } + [spec[5]]

         excludes.each { List<String> pts ->
            String label = pts.join(' + ')
            open(vt)
            List<String> result = ['P', 'M'].collect { t ->
               try {
                  for(String point : pts) {
                     DataSet data = (DataSet) sandbox(vt).getData('C' + t)
                     Integer row = (0..<data.getRowCount()).find { pointKey(data.getData(0, it)) == point }

                     if(row == null) {
                        return 'no point ' + point
                     }

                     VSChartZoomEvent event = new VSChartZoomEvent()
                     event.setChartName('C' + t)
                     event.setRangeSelection(false)
                     event.setExclude(true)
                     event.setSelected(measure + '^INDEX:' + row)
                     vt.viewsheetResource.zoomOnChart(event, vt.principal)
                  }

                  return chartPoints(sandbox(vt), 'C' + t, mode)
               }
               catch(Exception ex) {
                  return error(ex)
               }
            }
            box = sandbox(vt)

            if(chartPath(box, 'CM') != 'memory') {
               problems << chart + ' ' + label + ': the chart M is not computed in memory'
            }

            String expected = spec[6][label] ?: excluded(rows, pts, mode)
            lines << judge(String.format('exclude %-22s %-34s %-7s', chart, label, chartPath(box, 'CP')),
                           'exclude:' + chart + ' ' + label + '_' + db, result[0], result[1], expected, problems)

            // the points left, for a chart compared by its total
            if(mode == 'total') {
               ['P', 'M'].each { t ->
                  lines << '        ' + t + ' points left: ' + (result[0].startsWith('(') ?
                     chartPoints(sandbox(vt), 'C' + t, 'points') : '')
               }
            }
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['exclude:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Expected chartPoints() after zooming that do not follow from the rows per point: chart -> point or
    * "p1 + p2" -> value. Zooming to Others keeps its months, which the top 3 chart then ranks again.
    */
   static final Map<String, Map<String, String>> ZOOM_EXPECTED = [
      'ts month top 3 others': [
         "'Others'": '(3) 1999-12-01 00:00=1, 2019-12-01 00:00=1, 2021-01-01 00:00=1',
         // NULL 14 and the three months of 1: two of them (ties keep the first) and Others for the third
         "null + 'Others'": "(17) 'Others'=1, 1999-12-01 00:00=1, 2019-12-01 00:00=1, null=14",
      ],
   ]

   /**
    * Zoomed charts (vsZoom): the charts of EXCLUDE_CHARTS; each point is zoomed (VSChartZoomService, exclude =
    * false: the condition of the point is added to the chart's own query, not negated), then the pair of
    * EXCLUDE_CHARTS selected together. Expected: the chart with only the rows of the zoomed points.
    */
   def 'zoom_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsZoom_' + db, 'zoom_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      EXCLUDE_CHARTS.eachWithIndex { e, n ->
         String chart = e.key
         List spec = e.value
         Map<String, String> rows = spec[3]
         String mode = spec[4]

         // Oracle stores '' as NULL: product 6 is in the NULL point
         if(db == 'Oracle' && rows.containsKey("''")) {
            rows = rows.findAll { it.key != "''" } + ['null': '(15) 6, 12-25']
         }

         String name = 'vsZoom' + n + BRUSH_SHEETS[spec[0]] + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name, null, null) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            String id = cols.getAttribute(0).getName()
            ChartVSAssembly assembly = new ChartVSAssembly(vs, 'C' + t)
            assembly.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSChartDimensionRef dim = new VSChartDimensionRef((DataRef) c.clone())
            dim.setGroupColumnValue(c.getName())
            spec[2](dim, id)
            assembly.getVSChartInfo().addXField(dim)
            VSChartAggregateRef agg = new VSChartAggregateRef()
            agg.setColumnValue(id)
            agg.setFormulaValue('Count')
            assembly.getVSChartInfo().addYField(agg)
            vs.addAssembly(assembly)
         }

         open(vt)
         String measure = ((ChartVSAssembly) sandbox(vt).getViewsheet().getAssembly('CP')).getVSChartInfo()
            .getYField(0).getFullName()
         List<List<String>> zooms = rows.keySet().collect { [it] } + [spec[5]]

         zooms.each { List<String> pts ->
            String label = pts.join(' + ')
            open(vt)
            List<String> result = ['P', 'M'].collect { t ->
               try {
                  DataSet data = (DataSet) sandbox(vt).getData('C' + t)
                  List<Integer> idx = pts.collect { pt ->
                     (0..<data.getRowCount()).find { pointKey(data.getData(0, it)) == pt }
                  }

                  if(idx.contains(null)) {
                     return 'no point ' + pts[idx.indexOf(null)]
                  }

                  VSChartZoomEvent event = new VSChartZoomEvent()
                  event.setChartName('C' + t)
                  event.setRangeSelection(false)
                  event.setExclude(false)
                  event.setSelected(idx.collect { measure + '^INDEX:' + it }.join('``'))
                  vt.viewsheetResource.zoomOnChart(event, vt.principal)
                  return chartPoints(sandbox(vt), 'C' + t, mode)
               }
               catch(Exception ex) {
                  return error(ex)
               }
            }
            ViewsheetSandbox box = sandbox(vt)

            if(chartPath(box, 'CM') != 'memory') {
               problems << chart + ' ' + label + ': the chart M is not computed in memory'
            }

            String expected = ZOOM_EXPECTED[chart]?.get(label) ?: kept(rows, pts, mode)
            lines << judge(String.format('zoom %-22s %-34s %-7s', chart, label, chartPath(box, 'CP')),
                           'zoom:' + chart + ' ' + label + '_' + db, result[0], result[1], expected, problems)
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['zoom:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Crosstabs whose cells are shown in detail (vsXtabDetails): chart of BRUSH_CHARTS (data and expected rows per
    * point) -> setup of the row dimension. Count(PRODUCT_ID) by the dimension, with a grand total.
    */
   static final Map<String, Closure> XTAB_DETAILS = [
      'ts month': { VSDimensionRef d, String id -> d.setDateLevelValue(XConstants.MONTH_DATE_GROUP + '') },
      'ts month top 3 others': { VSDimensionRef d, String id ->
         d.setDateLevelValue(XConstants.MONTH_DATE_GROUP + '')
         d.setRankingOptionValue(XCondition.TOP_N + '')
         d.setRankingNValue('3')
         d.setRankingColValue('Count(' + id + ')')
         d.setGroupOthersValue('true') },
      'dec': { VSDimensionRef d, String id -> },
      'vs named group': { VSDimensionRef d, String id ->
         SNamedGroupInfo info = new SNamedGroupInfo()
         info.setDataRef(d.getDataRef())
         info.setGroupValue('G', ['abc', ''])
         info.setGroupValue('H', ['ABC', 'abd'])
         d.setNamedGroupInfo(info)
         d.setGroupType(String.valueOf(NamedRangeRef.DATA_GROUP)) },
   ]

   /**
    * Show Details of crosstab cells (BaseTableShowDetailsService: createCrosstabConditions builds the condition
    * of the selected cell, the crosstab's detail query runs without its aggregates, AbstractCrosstabVSAQuery).
    * Each row's header cell and count cell, and the grand total, on both sides. Expected: the rows of the point
    * (BRUSH_CHARTS), all rows for the total.
    */
   def 'xtabDetails_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsXtabDetails_' + db, 'xtabDetails_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []
      Method conditions = BaseTableShowDetailsService.getDeclaredMethod('createCrosstabConditions',
         CrosstabVSAssembly, ViewsheetSandbox, String, Map, boolean)
      conditions.setAccessible(true)

      XTAB_DETAILS.eachWithIndex { e, n ->
         String chart = e.key
         List spec = BRUSH_CHARTS[chart]
         String name = 'vsXtabDetails' + n + BRUSH_SHEETS[spec[0]] + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name, null, null) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            String id = cols.getAttribute(0).getAttribute()
            CrosstabVSAssembly crosstab = new CrosstabVSAssembly(vs, 'X' + t)
            crosstab.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSDimensionRef dim = crosstabDim(c)
            e.value(dim, id)
            crosstab.getVSCrosstabInfo().setDesignRowHeaders([dim] as DataRef[])
            VSAggregateRef agg = new VSAggregateRef()
            agg.setColumnValue(id)
            agg.setFormulaValue('Count')
            crosstab.getVSCrosstabInfo().setDesignAggregates([agg] as DataRef[])
            crosstab.getVSCrosstabInfo().setRowTotalVisibleValue('true')
            crosstab.getVSCrosstabInfo().setColTotalVisibleValue('true')
            vs.addAssembly(crosstab)
         }

         open(vt)
         // the rows of each crosstab by point: header row 0, the grand total last
         Map<String, Map<String, Integer>> rowsOf = ['P', 'M'].collectEntries { t ->
            // the data without formats: the points as BRUSH_CHARTS names them
            TableLens lens = (TableLens) sandbox(vt).getData('X' + t)
            Map<String, Integer> map = new LinkedHashMap<>()
            int last = lens.getRowCount() - 1

            for(int r = lens.getHeaderRowCount(); r <= last; r++) {
               String key = r == last ? 'total' : pointKey(lens.getObject(r, 0))
               // the crosstab holds the NULL group as '' (no '' values in the date and number columns)
               map[key == "''" && !spec[3].containsKey(key) ? 'null' : key] = r
            }

            [(t): map]
         }
         Map<String, String> expected = spec[3] + ['total': '(25) 1-25']

         (rowsOf.P.keySet() + rowsOf.M.keySet()).findAll { !expected.containsKey(it) }.each {
            problems << chart + ': no expected rows for the crosstab row ' + it
         }
         lines << chart + ' rows P: ' + rowsOf.P.keySet().join(', ')
         lines << chart + ' rows M: ' + rowsOf.M.keySet().join(', ')

         (rowsOf.P.keySet() + rowsOf.M.keySet()).unique().each { String point ->
            [0, 1].each { int col ->
               // the header cell of the total row is a label, its count cell is the total
               if(point == 'total' && col == 0) {
                  return
               }

               open(vt)
               List<String> got = ['P', 'M'].collect { t ->
                  Integer row = rowsOf[t][point]

                  if(row == null) {
                     return 'no row'
                  }

                  try {
                     ViewsheetSandbox box = sandbox(vt)
                     CrosstabVSAssembly crosstab = (CrosstabVSAssembly) box.getViewsheet().getAssembly('X' + t)
                     ConditionList conds = (ConditionList) conditions.invoke(null, crosstab, box, 'X' + t,
                        [(row): [col] as int[]], true)

                     if(conds == null || conds.getSize() == 0) {
                        return 'no condition'
                     }

                     int hint = crosstab.setDetailConditionList(conds) | VSAssembly.DETAIL_INPUT_DATA_CHANGED
                     box.processChange('X' + t, hint, new ChangedAssemblyList(false), DataMap.DETAIL | DataMap.BRUSH)
                     return detailIds((TableLens) box.getData('X' + t, true, DataMap.DETAIL | DataMap.BRUSH))
                  }
                  catch(Exception ex) {
                     return error(ex)
                  }
               }
               String cell = col == 0 ? 'header' : 'count'
               lines << judge(String.format('details %-22s %-18s %-6s', chart, point, cell),
                              'xdetails:' + chart + ' ' + point + ' ' + cell + '_' + db, got[0], got[1],
                              expected[point], problems)
            }
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['xdetails:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * More crosstabs (vsXtabMore): name -> [sheet, table, row dimension setup, column dimension setup (or null),
    * measures as [column (id or v), formula], expected cells (or null: the two sides are compared)]. Count by a
    * named group; date levels on rows and on columns, with totals; DECIMAL(12,4) values summed and averaged with a
    * grand total (the cells exact, as stored: no rounding).
    */
   static final Map<String, List> XTAB_MORE = [
      'vs named group': ['pairStrings1_', 'vsEq_', XTAB_DETAILS['vs named group'], null, [['id', 'Count']],
         // the rows per point of BRUSH_CHARTS, sorted
         "' abc' 1, 'G' 17, 'H' 2, 'O'Brien' 1, 'a%c' 1, 'a_c' 1, 'abc ' 1, 'null' 1, total 25"],
      'ts quarter by year': ['pairDates1_', 'tsEq_', level(XConstants.QUARTER_DATE_GROUP),
         level(XConstants.YEAR_DATE_GROUP), [['id', 'Count']], null],
      'ts month of year by quarter of year': ['pairDates1_', 'tsEq_', level(XConstants.MONTH_OF_YEAR_DATE_GROUP),
         level(XConstants.QUARTER_OF_YEAR_DATE_GROUP), [['id', 'Count']], null],
      'ts day of week by year': ['pairDates1_', 'tsEq_', level(XConstants.DAY_OF_WEEK_DATE_GROUP),
         level(XConstants.YEAR_DATE_GROUP), [['id', 'Count']], null],
      'ts hour of day': ['pairDates1_', 'tsEq_', level(XConstants.HOUR_OF_DAY_DATE_GROUP), null,
         [['id', 'Count']], null],
      'dt week by year': ['pairDates1_', 'dtEq_', level(XConstants.WEEK_DATE_GROUP),
         level(XConstants.YEAR_DATE_GROUP), [['id', 'Count']], null],
      'dec sum, average': ['pairNumbers1_', 'decEq_', null, null, [['v', 'Sum'], ['v', 'Average'], ['v', 'Min'],
         ['v', 'Max']], 'average(v)=1122344.3273, max(v)=12345678.9999, min(v)=-2.5, sum(v)=12345787.5998'],
      'dec by value, sum': ['pairNumbers1_', 'decEq_', { VSDimensionRef d, String id -> }, null, [['v', 'Sum']],
         null],
      // sorted by the count, descending, then the top 2 and Others: abc (2) first; the second place is a tie of
      // the values of 1
      'vs by count desc, top 2': ['pairStrings1_', 'vsEq_', { VSDimensionRef d, String id ->
         d.setOrder(XConstants.SORT_VALUE_DESC)
         d.setSortByColValue('Count(' + id + ')')
         d.setRankingOptionValue(XCondition.TOP_N + '')
         d.setRankingNValue('2')
         d.setRankingColValue('Count(' + id + ')')
         d.setGroupOthersValue('true') }, null, [['id', 'Count']], null],
   ]

   /**
    * a dimension setup at a date level
    */
   private static Closure level(int level) {
      return { VSDimensionRef d, String id -> d.setDateLevelValue(level + '') }
   }

   def 'xtabMore_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsXtabMore_' + db, 'xtabMore_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      XTAB_MORE.eachWithIndex { e, n ->
         List spec = e.value
         String name = 'vsXtabMore' + n + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         String id = null
         String v = null
         build(vt, spec[0] + db, spec[1] + db, name, null, null) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            id = cols.getAttribute(0).getAttribute()
            v = c.getAttribute()
            CrosstabVSAssembly crosstab = new CrosstabVSAssembly(vs, 'X' + t)
            crosstab.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSCrosstabInfo info = crosstab.getVSCrosstabInfo()

            if(spec[2] != null) {
               VSDimensionRef rows = crosstabDim(c)
               spec[2](rows, id)
               info.setDesignRowHeaders([rows] as DataRef[])
            }

            if(spec[3] != null) {
               VSDimensionRef columns = crosstabDim(c)
               spec[3](columns, id)
               info.setDesignColHeaders([columns] as DataRef[])
            }

            info.setDesignAggregates(spec[4].collect { List m ->
               VSAggregateRef agg = new VSAggregateRef()
               agg.setColumnValue(m[0] == 'id' ? id : v)
               agg.setFormulaValue(m[1])
               agg
            } as DataRef[])
            info.setRowTotalVisibleValue('true')
            info.setColTotalVisibleValue('true')
            vs.addAssembly(crosstab)
         }

         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         List<String> got = ['P', 'M'].collect { t ->
            try {
               TableLens lens = (TableLens) box.getData('X' + t)

               // no data when the query failed: the viewer's table lens gives the error
               if(lens == null) {
                  box.getVSTableLens('X' + t, false)
                  return 'no data'
               }

               return e.key == 'vs named group' ? xtabPoints(lens) :
                  e.key.startsWith('vs by count') ? xtabExact(lens) :
                  e.key == 'dec sum, average' ? xtabMeasures(lens, id, v) : xtabExact(lens)
            }
            catch(Exception ex) {
               return error(ex)
            }
         }

         if(crosstabPath(box, 'XM') != 'memory') {
            problems << e.key + ': M is not computed in memory (' + crosstabPath(box, 'XM') + ')'
         }

         lines << judge(String.format('crosstab %-36s %-6s', e.key, crosstabPath(box, 'XP')),
                        'xmore:' + e.key + '_' + db, got[0], got[1], spec[5], problems)
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['xmore:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * the rows of a crosstab with one row header and one measure: "&lt;point&gt; &lt;value&gt;" sorted, the last row
    * as total
    */
   private static String xtabPoints(TableLens lens) {
      List<String> items = []
      int last = lens.getRowCount() - 1

      for(int r = lens.getHeaderRowCount(); r <= last; r++) {
         items << (r == last ? 'total' : pointKey(lens.getObject(r, 0))) + ' ' + exact(lens.getObject(r, 1))
      }

      return items.sort().join(', ')
   }

   /**
    * the cells of a crosstab without row headers: "&lt;measure&gt;=&lt;value&gt;" sorted, values rounded to the 4
    * decimals of the DECIMAL(12,4) column
    */
   private static String xtabMeasures(TableLens lens, String id, String v) {
      // the measures in columns: the header row, then the values
      int r = lens.getHeaderRowCount()
      return (0..<lens.getColCount()).collect { c ->
         String m = String.valueOf(lens.getObject(r - 1, c)).replace(' ', '').replace('(' + id + ')', '(id)')
            .replace('(' + v + ')', '(v)').toLowerCase()
         Object o = lens.getObject(r, c)
         m + '=' + (o instanceof Number ?
            new BigDecimal(o.toString()).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() : o)
      }.sort().join(', ')
   }

   /**
    * the cells of a crosstab, rows joined by " / ", dates as yyyy-MM-dd HH:mm, numbers exact
    */
   private static String xtabExact(TableLens lens) {
      List<String> rows = []

      for(int r = 0; lens.moreRows(r); r++) {
         rows << (0..<lens.getColCount()).collect { c ->
            Object o = lens.getObject(r, c)
            o instanceof Date ? new SimpleDateFormat('yyyy-MM-dd HH:mm').format((Date) o) : exact(o)
         }.join('|')
      }

      return rows.join(' / ')
   }

   /**
    * a number as stored (a BigDecimal or a double without trailing zeros), other values as text
    */
   private static String exact(Object o) {
      return o instanceof Number ? new BigDecimal(o.toString()).stripTrailingZeros().toPlainString() :
         String.valueOf(o)
   }

   /**
    * The expected chartPoints() after zooming to pts: the points pts of rows ("(n) ids" per point)
    */
   private static String kept(Map<String, String> rows, List<String> pts, String mode) {
      return excluded(rows, rows.keySet().findAll { !pts.contains(it) } as List<String>, mode)
   }

   /**
    * The data of a chart of Count by one dimension: "(rows) point=count, ..." sorted by point ('points'), or
    * "(rows)" ('total')
    */
   private static String chartPoints(ViewsheetSandbox box, String name, String mode) {
      DataSet data = (DataSet) box.getData(name)
      Map<String, Integer> counts = new TreeMap<>()

      for(int r = 0; r < data.getRowCount(); r++) {
         counts[pointKey(data.getData(0, r))] = ((Number) data.getData(1, r))?.intValue() ?: 0
      }

      return pointsText(counts, mode)
   }

   /**
    * The expected chartPoints() after excluding pts: the points of rows ("(n) ids" per point) without pts
    */
   private static String excluded(Map<String, String> rows, List<String> pts, String mode) {
      Map<String, Integer> counts = new TreeMap<>()
      rows.each { k, v ->
         if(!pts.contains(k)) {
            counts[k] = (v =~ /^\((\d+)\)/)[0][1] as int
         }
      }

      return pointsText(counts, mode)
   }

   private static String pointsText(Map<String, Integer> counts, String mode) {
      String total = '(' + counts.values().sum(0) + ')'
      return mode == 'total' ? total : total + ' ' + counts.collect { k, v -> k + '=' + v }.join(', ')
   }

   /**
    * a chart point as summary.txt shows it: a date as yyyy-MM-dd HH:mm, a number without trailing zeros, a string
    * quoted, null for NULL
    */
   private static String pointKey(Object v) {
      return v == null ? 'null' : v instanceof Date ? new SimpleDateFormat('yyyy-MM-dd HH:mm').format((Date) v) :
         v instanceof Number ? number(v) : "'" + v + "'"
   }

   /**
    * ids() of a table assembly, or error() when its query fails
    */
   private static String idsOrError(ViewsheetSandbox box, String name) {
      try {
         return ids(box.getVSTableLens(name, false))
      }
      catch(Exception ex) {
         return error(ex)
      }
   }

   /**
    * the PRODUCT_IDs of a Show Details table (the column whose header ends with product_id, in any case)
    */
   private static String detailIds(TableLens lens) {
      if(lens == null) {
         return 'no details'
      }

      Integer col = (0..<lens.getColCount()).find {
         String.valueOf(lens.getObject(0, it)).toLowerCase().endsWith('product_id')
      }

      if(col == null) {
         return 'no product_id column'
      }

      List<Integer> list = []

      for(int r = 1; lens.moreRows(r); r++) {
         Object v = lens.getObject(r, col)
         list << (v == null ? -1 : ((Number) v).intValue())
      }

      return idList(list)
   }

   /**
    * Crosstabs (vsCrosstabTotal) on intEq of DB/pairNumbers1_&lt;db&gt;, products INT_IDS (INT 0, 0, -5, 7, 100, 7,
    * 1, -1, 99 for products 1-5, 8-11): name -> [ranking [n] of the INT rows by Count (with Others) or null,
    * subtotals by INT with PRODUCT_ID inside, aggregates [column (id or int), formula], grand totals, expected
    * total rows]. A crosstab whose formulas all combine (Sum, Count, Max, Min) pushes its GROUP BY and adds the
    * totals and Others in memory (CrossTabFilter); one with Average, Distinct Count or Median and totals reads the
    * rows. The expected total rows (Grand Total, Total, Others; "&lt;labels&gt; &lt;measure&gt;=&lt;value&gt;", lower
    * case, sorted) were derived from the data: Sum(PRODUCT_ID) 53 over 9 products; Top 2 by Count keeps 0 and 7,
    * Top 3 also -5 (the first of five tied values).
    */
   static final Map<String, List> CROSSTABS = [
      'other formulas, totals': [null, false, [['id', 'Sum'], ['id', 'Count'], ['id', 'Average'],
         ['id', 'Distinct Count'], ['id', 'Max'], ['id', 'Min']], true,
         ['grand total average(id)=5.889', 'grand total count(id)=9', 'grand total distinct count(id)=9',
          'grand total max(id)=11', 'grand total min(id)=1', 'grand total sum(id)=53']],
      'median, totals': [null, false, [['id', 'Median'], ['id', 'Sum']], true,
         ['grand total median(id)=5', 'grand total sum(id)=53']],
      'top 2 others, average, totals': [2, false, [['id', 'Count'], ['id', 'Sum'], ['id', 'Average']], true,
         ['grand total average(id)=5.889', 'grand total count(id)=9', 'grand total sum(id)=53',
          'others average(id)=7.6', 'others count(id)=5', 'others sum(id)=38']],
      'top 3 others tie, average': [3, false, [['id', 'Count'], ['id', 'Sum'], ['id', 'Average']], true,
         ['grand total average(id)=5.889', 'grand total count(id)=9', 'grand total sum(id)=53',
          'others average(id)=8.75', 'others count(id)=4', 'others sum(id)=35']],
      'subtotals': [null, true, [['int', 'Sum'], ['int', 'Average'], ['id', 'Count']], true,
         ['-1 total average(int)=-1', '-1 total count(id)=1', '-1 total sum(int)=-1', '-5 total average(int)=-5',
          '-5 total count(id)=1', '-5 total sum(int)=-5', '0 total average(int)=0', '0 total count(id)=2',
          '0 total sum(int)=0', '1 total average(int)=1', '1 total count(id)=1', '1 total sum(int)=1',
          '100 total average(int)=100', '100 total count(id)=1', '100 total sum(int)=100',
          '7 total average(int)=7', '7 total count(id)=2', '7 total sum(int)=14', '99 total average(int)=99',
          '99 total count(id)=1', '99 total sum(int)=99', 'grand total average(int)=23.111',
          'grand total count(id)=9', 'grand total sum(int)=208']],
      'combining formulas, totals': [null, false, [['id', 'Sum'], ['id', 'Count'], ['id', 'Max'], ['id', 'Min']],
         true, ['grand total count(id)=9', 'grand total max(id)=11', 'grand total min(id)=1',
                'grand total sum(id)=53']],
      'combining top 2 others, totals': [2, false, [['id', 'Sum'], ['id', 'Count'], ['id', 'Max'],
         ['id', 'Min']], true,
         ['grand total count(id)=9', 'grand total max(id)=11', 'grand total min(id)=1', 'grand total sum(id)=53',
          'others count(id)=5', 'others max(id)=11', 'others min(id)=3', 'others sum(id)=38']],
      'combining top 3 others tie': [3, false, [['id', 'Count'], ['id', 'Sum']], true,
         ['grand total count(id)=9', 'grand total sum(id)=53', 'others count(id)=4', 'others sum(id)=35']],
      'average, no totals': [null, false, [['id', 'Average'], ['id', 'Sum']], false, []],
   ]

   /**
    * Crosstabs by Year(TS) of tsEq (data in RANGES, NULL for products 12-25): name -> [formula of PRODUCT_ID, grand
    * totals, expected cells]. Average with totals is not pushed (it cannot be combined), the other two are.
    */
   static final Map<String, List> CROSSTAB_YEARS = [
      'year sum, totals': ['Sum', true, 'Year(TS)|Sum(id)|Grand Total / |259|259 / 1999|9|9 / 2019|7|7 / ' +
         '2020|42|42 / 2021|8|8 / Grand Total|325|325'],
      'year average, totals': ['Average', true, 'Year(TS)|Average(id)|Grand Total / |18.5|18.5 / 1999|9|9 / ' +
         '2019|7|7 / 2020|5.25|5.25 / 2021|8|8 / Grand Total|13|13'],
      'year average, no totals': ['Average', false, 'Year(TS)|Average(id) / |18.5 / 1999|9 / 2019|7 / 2020|5.25 / ' +
         '2021|8'],
   ]

   def 'crosstabTotal_#db' () {
      String name = 'vsCrosstabTotal_' + db
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^' + name, 'crosstabTotal_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []
      // the name of the PRODUCT_ID column (upper or lower case by database), in the measure names
      String id = null
      build(vt, 'pairNumbers1_' + db, 'intEq_' + db, name, INT_IDS, null) {
         Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         DataRef pid = cols.getAttribute(0)
         id = pid.getAttribute()
         CROSSTABS.eachWithIndex { e, i ->
            List spec = e.value
            CrosstabVSAssembly crosstab = new CrosstabVSAssembly(vs, 'X' + i + t)
            crosstab.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSCrosstabInfo info = crosstab.getVSCrosstabInfo()
            VSDimensionRef rows = crosstabDim(c)

            if(spec[0] != null) {
               rows.setRankingOptionValue(XCondition.TOP_N + '')
               rows.setRankingNValue(spec[0] + '')
               rows.setRankingColValue('Count(' + pid.getAttribute() + ')')
               rows.setGroupOthersValue('true')
            }

            if(spec[1]) {
               rows.setSubTotalVisibleValue('true')
            }

            info.setDesignRowHeaders((spec[1] ? [rows, crosstabDim(pid)] : [rows]) as DataRef[])
            info.setDesignAggregates(spec[2].collect { List a ->
               VSAggregateRef agg = new VSAggregateRef()
               agg.setColumnValue(a[0] == 'id' ? pid.getAttribute() : c.getAttribute())
               agg.setFormulaValue(a[1])
               agg
            } as DataRef[])
            info.setRowTotalVisibleValue(String.valueOf(spec[3]))
            info.setColTotalVisibleValue(String.valueOf(spec[3]))
            vs.addAssembly(crosstab)
         }
      }

      open(vt)
      ViewsheetSandbox box = sandbox(vt)

      CROSSTABS.eachWithIndex { e, i ->
         List<TableLens> lenses = ['P', 'M'].collect { t -> box.getVSTableLens('X' + i + t, false) }
         List<String> grids = lenses.collect { crosstabGrid(it) }
         List<String> totals = lenses.collect { crosstabTotals(it, id) }
         String path = crosstabPath(box, 'X' + i + 'P')

         if(crosstabPath(box, 'X' + i + 'M') != 'memory') {
            problems << e.key + ': M is not computed in memory (' + crosstabPath(box, 'X' + i + 'M') + ')'
         }

         lines << judge(String.format('crosstab %-32s %-6s', e.key, path), 'xtab:' + e.key + '_' + db, grids[0],
                        grids[1], null, problems)

         if(e.value[3]) {
            lines << judge(String.format('totals   %-32s %-6s', e.key, ''), 'xtotal:' + e.key + '_' + db,
                           totals[0], totals[1], e.value[4].join(', '), problems)
         }
      }

      // crosstabs by Year(TS) of tsEq: the whole cells against the expected cells (the id column named id)
      String dates = 'vsCrosstabYear_' + db
      vt.asset_id = '1^128^__NULL__^' + dates
      String tsId = null
      build(vt, 'pairDates1_' + db, 'tsEq_' + db, dates, null, null) {
         Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         tsId = cols.getAttribute(0).getAttribute()
         CROSSTAB_YEARS.eachWithIndex { e, i ->
            CrosstabVSAssembly crosstab = new CrosstabVSAssembly(vs, 'Y' + i + t)
            crosstab.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSDimensionRef year = crosstabDim(c)
            year.setDateLevelValue(XConstants.YEAR_DATE_GROUP + '')
            crosstab.getVSCrosstabInfo().setDesignRowHeaders([year] as DataRef[])
            VSAggregateRef agg = new VSAggregateRef()
            agg.setColumnValue(tsId)
            agg.setFormulaValue(e.value[0])
            crosstab.getVSCrosstabInfo().setDesignAggregates([agg] as DataRef[])
            crosstab.getVSCrosstabInfo().setRowTotalVisibleValue(String.valueOf(e.value[1]))
            crosstab.getVSCrosstabInfo().setColTotalVisibleValue(String.valueOf(e.value[1]))
            vs.addAssembly(crosstab)
         }
      }

      open(vt)
      box = sandbox(vt)

      CROSSTAB_YEARS.eachWithIndex { e, i ->
         List<String> grids = ['P', 'M'].collect { t ->
            crosstabGrid(box.getVSTableLens('Y' + i + t, false)).replace('(' + tsId + ')', '(id)')
         }

         if(crosstabPath(box, 'Y' + i + 'M') != 'memory') {
            problems << e.key + ': M is not computed in memory (' + crosstabPath(box, 'Y' + i + 'M') + ')'
         }

         lines << judge(String.format('crosstab %-32s %-6s', e.key, crosstabPath(box, 'Y' + i + 'P')),
                        'xyear:' + e.key + '_' + db, grids[0], grids[1], e.value[2], problems)
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['xtab:', 'xtotal:', 'xyear:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * a crosstab dimension on the column of c, without its entity (as the binding dialog makes it)
    */
   private static VSDimensionRef crosstabDim(DataRef c) {
      ColumnRef column = new ColumnRef(new AttributeRef(null, c.getAttribute()))
      column.setDataType(c.getDataType())
      VSDimensionRef dim = new VSDimensionRef()
      dim.setDataRef(column)
      dim.setGroupColumnValue(c.getAttribute())
      dim.setDataType(c.getDataType())
      return dim
   }

   /**
    * the cells of a crosstab, rows joined by " / ", numbers rounded to 3 decimals
    */
   private static String crosstabGrid(TableLens lens) {
      List<String> rows = []

      for(int r = 0; lens.moreRows(r); r++) {
         rows << (0..<lens.getColCount()).collect { crosstabCell(lens.getObject(r, it)) }.join('|')
      }

      return rows.join(' / ')
   }

   private static String crosstabCell(Object v) {
      return v instanceof Number ?
         new BigDecimal(v.toString()).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() :
         String.valueOf(v)
   }

   /**
    * the total rows of a crosstab (a header cell Grand Total, Total or Others): "&lt;headers&gt;
    * &lt;measure&gt;=&lt;value of the first value column&gt;", lower case, the id column named id and INT int, sorted
    */
   private static String crosstabTotals(TableLens lens, String id) {
      List<String> items = []

      for(int r = 1; lens.moreRows(r); r++) {
         List<String> cells = (0..<lens.getColCount()).collect { crosstabCell(lens.getObject(r, it)) }
         int m = cells.findIndexOf { it.contains('(') }

         if(m < 0 || !cells.take(m).any { it in ['Grand Total', 'Total', 'Others'] }) {
            continue
         }

         String measure = cells[m].replace('(' + id + ')', '(id)').toLowerCase()
         items << (cells.take(m).findAll { it != 'null' } + [measure + '=' + cells[m + 1]]).join(' ').toLowerCase()
      }

      return items.sort().join(', ')
   }

   /**
    * where a crosstab's query runs: "sql" when its table groups and is one SQL (totals and Others are added in
    * memory), "rows" when it is pushed without grouping (the crosstab aggregates the rows in memory), otherwise
    * "memory"
    */
   private static String crosstabPath(ViewsheetSandbox box, String name) {
      AssetQuerySandbox aq = box.getAssetQuerySandbox()
      // AbstractCrosstabVSAQuery.getTableAssembly(analysis, post, sources, snapshot) is private and overloaded;
      // sources is the protected record CubeVSAQuery.BaseTableSources
      Method method = AbstractCrosstabVSAQuery.getDeclaredMethod('getTableAssembly', boolean, boolean,
         Class.forName(CubeVSAQuery.getName() + '$BaseTableSources'), VSCrosstabInfo)
      method.setAccessible(true)
      TableAssembly table = (TableAssembly) method.invoke(new CrosstabVSAQuery(box, name, false), false, false,
                                                          null, null)
      boolean merged = AssetQuery.createAssetQuery((TableAssembly) table.clone(), AssetQuerySandbox.RUNTIME_MODE, aq,
                                                   false, -1L, true, false).isQueryMergeable(false)
      return !merged ? 'memory' : table.getAggregateInfo().isEmpty() ? 'rows' : 'sql'
   }

   /**
    * Selection lists on number columns (vsSelNumbers): column -> [sheet, table, the values of products 1-11 (ws_pair_gen.py;
    * NULL for 12-25)]. Every item is selected on both sides; the expected rows are the products whose value equals
    * the item as a number (2.5 and 2.5000 are one value), the NULL item gives 12-25.
    */
   static final Map<String, List> SEL_NUMBERS = [
      int: ['pairNumbers1_', 'intEq_', [0, 0, -5, 7, 100, 2147483647, -2147483647, 7, 1, -1, 99]],
      dec: ['pairNumbers1_', 'decEq_', ['2.5', '2.5000', '0.1', '-0.0001', '12345678.9999', '0', '1', '2.4999',
                                        '2.5001', '-2.5', '100']],
      rl: ['pairNumbers2_', 'rlEq_', ['0.1', '0.1', '0.15', '0.5', '1', '-0.1', '2.718', '100.25', '0', '0.3333333',
                                      '1E10']],
      big: ['pairNumbers2_', 'bigEq_', ['9007199254740992', '9007199254740992', '9007199254740993',
                                        '9007199254740994', '9007199254740995', '-9007199254740993', '0', '1',
                                        '9223372036854775807', '-1', '9007199254740991']],
   ]

   def 'selNumbers_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsSelNumbers_' + db, 'selNumbers_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      SEL_NUMBERS.each { String col, List spec ->
         String name = 'vsSelNumbers' + col.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            addListAndTree(vs, t, c)
         }

         // expected rows by value
         Map<String, List<Integer>> byValue = [:]
         spec[2].eachWithIndex { v, i -> byValue.computeIfAbsent(number(v as String)) { [] } << i + 1 }
         byValue['null'] = (12..25).toList()

         // the selection list (keys "num:"), then a one-level selection tree on the same column ("numtree:")
         ['SL', 'ST'].each { String sel ->
            String kind = sel == 'SL' ? '' : 'tree '
            open(vt)
            ViewsheetSandbox box = sandbox(vt)
            Map<String, Map<String, SelectionValue>> items = ['P', 'M'].collectEntries { t ->
               Map<String, SelectionValue> map = new LinkedHashMap<>()
               items(box, sel + t).values().each { map[numberItem(it)] = it }
               [(t): map]
            }
            lines << kind + col + ' items P: ' + items.P.keySet().join(', ')
            lines << kind + col + ' items M: ' + items.M.keySet().join(', ')

            // every value of the data is judged, also when neither side shows its item
            List<String> keys = (items.P.keySet() as List<String>) + (items.M.keySet() as List<String>) +
               (byValue.keySet() as List<String>)
            keys.unique().each { String key ->
               open(vt)
               ['P', 'M'].each { t ->
                  if(items[t][key]) {
                     select(vt, sel + t, items[t][key])
                  }
               }

               box = sandbox(vt)
               String a = items.P[key] ? idsOrError(box, 'TP') : 'no item'
               String b = items.M[key] ? idsOrError(box, 'TM') : 'no item'

               if(items.M[key] && plan(box, 'M') != 'memory') {
                  problems << kind + col + ' ' + key + ': M is not computed in memory (' + plan(box, 'M') + ')'
               }

               lines << judge(String.format('%-9s %-22s %-6s', kind + col, key, items.P[key] ? plan(box, 'P') : ''),
                              (sel == 'SL' ? 'num:' : 'numtree:') + col + ' ' + key + '_' + db, a, b,
                              byValue[key] ? idList(byValue[key]) : null, problems)
            }
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['num:', 'numtree:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * The same selections without and with an MV. Each group builds its own viewsheet (vsMV&lt;group&gt;_&lt;db&gt;),
    * runs its selections on TP without an MV (pushed, or in memory where the case above says so), creates the MVs
    * of the viewsheet (MaterializedViewResource, full data, bypass VPM), checks that TP reads its MV, and runs the
    * same selections again; the MVs are removed afterwards. The rows of the two runs are judged against each other
    * and against the expected rows of the case the group comes from, under "mv:&lt;group&gt; &lt;item&gt;_&lt;db&gt;"; the
    * unselected rows of TP (all columns) are judged under "mv:&lt;group&gt; rows_&lt;db&gt;". Groups: str (the selNull
    * list), num:&lt;col&gt; (SEL_NUMBERS lists), one per slider of RANGES (rangeDates), chart:&lt;table&gt; (the CHARTS of
    * chartDate) and nullm (the nullMeasures chart and crosstabs); for the last two the components that do not read
    * the MV are written to the summary (ranked charts do not use it). The analysis also makes an MV for M, which is
    * not used here.
    */
   def 'mv_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsMVStr_' + db, 'mv_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      // strings: the selNull data
      vt.asset_id = '1^128^__NULL__^vsMVStr_' + db
      build(vt, 'pairStrings1_' + db, 'vsEq_' + db, 'vsMVStr_' + db) { Viewsheet vs, String t, DataRef c,
                                                                         ColumnSelection cols ->
         addList(vs, 'SL' + t, t, c)
      }
      withAndWithoutMV(vt, db, 'str', lines, problems,
                       { ViewsheetSandbox box -> items(box, 'SLP').keySet() as List<String> },
                       selecting(vt) { String key -> select(vt, 'SLP', items(sandbox(vt), 'SLP')[key]) },
                       // shown keys: null is the item of NULL (and '' merged into it), 'null' the text
                       { String key -> key == 'null' ? EXPECTED[''] : key == "'null'" ? EXPECTED['null'] : null })

      // numbers: the selNumbers lists
      SEL_NUMBERS.each { String col, List spec ->
         String name = 'vsMVNum' + col.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            addList(vs, 'SL' + t, t, c)
         }

         Map<String, List<Integer>> byValue = [:]
         spec[2].eachWithIndex { v, i -> byValue.computeIfAbsent(number(v as String)) { [] } << i + 1 }
         byValue['null'] = (12..25).toList()
         def numberItems = { ViewsheetSandbox box ->
            Map<String, SelectionValue> map = new LinkedHashMap<>()
            items(box, 'SLP').values().each { map[numberItem(it)] = it }
            map
         }
         withAndWithoutMV(vt, db, 'num:' + col, lines, problems,
                          { ViewsheetSandbox box -> numberItems(box).keySet() as List<String> },
                          selecting(vt) { String key -> select(vt, 'SLP', numberItems(sandbox(vt))[key]) },
                          { String key -> byValue[key] ? idList(byValue[key]) : null })
      }

      // dates: the rangeDates sliders
      RANGES.groupBy { it[0] + UNITS[it[1]] + (it[2] ? '' : 'Excl') }.each { String key, List<List> ranges ->
         String col = ranges[0][0]
         int unit = ranges[0][1]
         boolean incl = ranges[0][2]
         String name = 'vsMVRange' + key.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, RANGE_SHEETS[col] + db, col + 'Eq_' + db, name, ranges[0][6]) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            TimeSliderVSAssembly slider = new TimeSliderVSAssembly(vs, 'RS' + t)
            slider.setTableName(t)
            SingleTimeInfo info = new SingleTimeInfo()
            info.setDataRef(c)
            info.setRangeTypeValue(unit)
            slider.setTimeInfo(info)
            slider.setUpperInclusiveValue(incl)
            vs.addAssembly(slider)
         }

         Map<String, List> byLabel = ranges.collectEntries { r ->
            [(col + ' ' + UNITS[unit] + ' ' + r[3] + (incl ? '..' : '->') + r[4]): r]
         }
         withAndWithoutMV(vt, db, 'range:' + key, lines, problems,
                          { ViewsheetSandbox box -> byLabel.keySet() as List<String> },
                          selecting(vt) { String label ->
                             List r = byLabel[label]
                             String err = slide(vt, sandbox(vt), 'RSP', r[3], r[4], unit == TimeInfo.NUMBER)

                             if(err != null) {
                                throw new IllegalStateException(err)
                             }
                          },
                          { String label -> byLabel[label][5] })
      }

      // aggregates: the chartDate charts (date levels, Top N, Others, an INT sum above 2^31)
      CHART_TABLES.keySet().each { String tkey ->
         Map<String, List> charts = buildCharts(vt, db, tkey, 'vsMVChart' + tkey.capitalize() + '_' + db)
         List<String> names = charts.keySet() as List<String>
         withAndWithoutMV(vt, db, 'chart:' + tkey, lines, problems,
                          { ViewsheetSandbox box -> names },
                          { String key -> chartRows((DataSet) sandbox(vt).getData('C' + names.indexOf(key) + 'P')) },
                          { String key -> charts[key][3] },
                          names.collectEntries { [(it): 'C' + names.indexOf(it) + 'P'] },
                          names.findAll { it =~ / (top|bottom) \d/ })
      }

      // aggregates of a measure with NULLs: the nullMeasures chart and crosstabs
      List<String> idv = buildNullMeasures(vt, db, 'vsMVNullMeasures_' + db)
      List<String> components = NULL_COMPONENTS.keySet() as List<String>
      withAndWithoutMV(vt, db, 'nullm', lines, problems,
                       { ViewsheetSandbox box -> components },
                       { String key ->
                          int i = components.indexOf(key)
                          nullItems(sandbox(vt), 'N' + i + 'P', NULL_COMPONENTS[key][0] == 'chart', idv[0], idv[1])
                       },
                       { String key -> nullExpected(NULL_COMPONENTS[key]) },
                       components.collectEntries { [(it): 'N' + components.indexOf(it) + 'P'] })

      // dates at the edges of the MV storage: the EP and ED columns added at runtime (EPOCH_TS, EPOCH_DT)
      epochGroup(vt, db, lines, problems)

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['mv:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Select each key of a group of mv_#db on its P side and read the rows of TP.
    * @param apply selects one key in the opened viewsheet (throws when it cannot)
    * @return the result closure of withAndWithoutMV
    */
   private static Closure<String> selecting(ViewsheetTest vt, Closure apply) {
      return { String key ->
         try {
            apply(key)
         }
         catch(Exception ex) {
            return 'no item (' + ex.getClass().getSimpleName() + ')'
         }

         return idsOrError(sandbox(vt), 'TP')
      }
   }

   /**
    * Groups of mv_#db whose table TP does not read the MV: an MV with long values beyond 2^53 is not used
    * (#82941), so the BIGINT list reads the database with and without MV.
    */
   static final Set<String> NOT_READING_MV = ['num:big'] as Set

   /**
    * Run one group of mv_#db on the viewsheet vt.asset_id, without and then with its MVs.
    * @param keys the keys (items, ranges, components) of the open viewsheet; the keys of both runs are used
    * @param result the result of one key, called right after the viewsheet is opened again
    * @param expected the expected result of a key, or null
    * @param components the components (key -> assembly) whose MV use is checked and written to the summary
    * @param notReading the keys of the components that do not read the MV: a ranked chart does not use it (VSMVAnalyzer)
    */
   private static void withAndWithoutMV(ViewsheetTest vt, String db, String group, List<String> lines,
                                        List<String> problems, Closure<List<String>> keys, Closure<String> result,
                                        Closure<String> expected, Map<String, String> components = [:],
                                        Collection<String> notReading = [])
   {
      Closure<Map<String, String>> run = {
         Map<String, String> out = new LinkedHashMap<>()
         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         out['rows'] = rows(box.getVSTableLens('TP', false))

         keys(box).each { String key ->
            open(vt)

            try {
               out[key] = result(key)
            }
            catch(Exception ex) {
               out[key] = error(ex)
            }
         }

         return out
      }

      Map<String, String> noMV = run()
      MaterializedViewResource mv = new MaterializedViewResource(vt.asset_id)

      try {
         mv.createMV(false)
         open(vt)
         ViewsheetSandbox box = sandbox(vt)

         boolean reads = readsMV(box, 'TP')

         if(reads != !(group in NOT_READING_MV)) {
            problems << group + '_' + db + ': TP ' + (reads ? 'reads' : 'does not read') + ' an MV (' +
               mv.getViews() + ')'
         }

         if(!reads) {
            lines << group + ' TP does not read the MV'
         }

         List<String> notMV = components.findAll { key, name -> !readsMV(box, name) }.keySet() as List<String>

         if(notMV as Set != notReading as Set) {
            problems << group + '_' + db + ': components not reading the MV ' + notMV + ', expected ' + notReading
         }

         Map<String, String> withMV = run()
         lines << group + ' keys without MV: ' + noMV.keySet().findAll { it != 'rows' }.join(', ')
         lines << group + ' keys with MV: ' + withMV.keySet().findAll { it != 'rows' }.join(', ')

         if(!components.isEmpty()) {
            lines << group + ' components not reading the MV: ' + (notMV ? notMV.join(', ') : 'none')
         }

         ((noMV.keySet() as List<String>) + (withMV.keySet() as List<String>)).unique().each { String key ->
            String a = noMV[key] ?: 'no item'
            String b = withMV[key] ?: 'no item'
            String exp = key == 'rows' ? null : expected(key)
            Closure<Boolean> failed = { String s -> s.startsWith('no item (') || s.startsWith('error ') }

            // a failure on both sides would be judged equal
            if(failed(a) && failed(b)) {
               problems << 'mv:' + group + ' ' + key + '_' + db + ': fails without and with MV: ' + a + ' / ' + b
            }

            lines << judge(String.format('%-22s %-36s', group, key), 'mv:' + group + ' ' + key + '_' + db, a, b,
                           exp, problems, 'without MV', 'with MV')
         }
      }
      finally {
         mv.removeMV()
      }
   }

   /**
    * The EP values of the epoch group of mv_#db (products 1-7, NULL for the others), in ms since 1970-01-01 00:00
    * UTC, at the edges of the MV's timestamp column (whole seconds in an unsigned int, 0 is its NULL): the epoch,
    * the epoch + 0.5 s, one second before it, a day in 1950 (noon, JVM time zone), 2^31 s, 2^32 s and 2^32 + 1 s.
    */
   static final List<Long> EPOCH_TS = [0L, 500L, -1000L,
                                       new SimpleDateFormat('yyyy-MM-dd HH:mm:ss').parse('1950-06-15 12:00:00').time,
                                       2147483648000L, 4294967296000L, 4294967297000L]

   /**
    * The ED values of the epoch group (products 1-3): days in the JVM time zone around the epoch and before it, at
    * the edge of the MV's date column (half hours since the epoch in an unsigned int).
    */
   static final List<String> EPOCH_DT = ['1970-01-01', '1969-12-31', '1950-06-15']

   /**
    * The EQ values of the epoch group (products 1-4): EPOCH_TS without a value before the epoch, which makes the MV
    * keep the column as doubles (DefaultTableBlock.addMeasure), so the unsigned int of whole seconds is used: 2^32 s,
    * 2^32 + 1 s, 2^31 s and the epoch.
    */
   static final List<Long> EPOCH_TS2 = [4294967296000L, 4294967297000L, 2147483648000L, 0L]

   /**
    * The epoch group of mv_#db: viewsheet vsMVEpoch_&lt;db&gt; on tsEq of DB/pairDates1_&lt;db&gt; with two SQL expression
    * columns added before P and B are copied, EP and EQ (TIMESTAMP, EPOCH_TS, EPOCH_TS2) and ED (DATE, EPOCH_DT),
    * written as literals of the JVM time zone in the database's syntax (ws_pair_gen.py ts_lit / dt_lit), so EP and
    * EQ hold the same instants in any time zone. The expected values are computed in the JVM time zone, but the
    * summary text (wall-clock values, the year of each value) depends on it: the baselines are of Asia/Shanghai,
    * which the pom sets (-Duser.timezone). Keys: the values of EP, ED and EQ, Count, Sum, Average of PRODUCT_ID by the year of
    * each (charts), and a range slider on the years of EP from 1950 to 1970.
    */
   private static void epochGroup(ViewsheetTest vt, String db, List<String> lines, List<String> problems) {
      String name = 'vsMVEpoch_' + db
      vt.asset_id = '1^128^__NULL__^' + name
      SimpleDateFormat tsFormat = new SimpleDateFormat('yyyy-MM-dd HH:mm:ss.SSS')
      String id = null
      build(vt, 'pairDates1_' + db, 'tsEq_' + db, name, null, { TableAssembly table ->
         ColumnSelection cols = table.getColumnSelection(false)
         String ts = ((ExpressionRef) ((ColumnRef) cols.getAttribute(1)).getDataRef()).getExpression()
         // the PRODUCT_ID column as the expressions of the pair tables write it
         String pid = (ts =~ /(?i)CASE WHEN (.+?) = 1 THEN/)[0][1]
         [['EP', XSchema.TIME_INSTANT, EPOCH_TS.collect { tsLiteral(db, tsFormat.format(new Date(it))) }],
          ['EQ', XSchema.TIME_INSTANT, EPOCH_TS2.collect { tsLiteral(db, tsFormat.format(new Date(it))) }],
          ['ED', XSchema.DATE, EPOCH_DT.collect { dtLiteral(db, it) }]].each { List col ->
            ExpressionRef ref = new ExpressionRef(null, (String) col[0])
            List<String> lits = col[2]
            ref.setExpression('CASE ' + (0..<lits.size()).collect { "WHEN ${pid} = ${it + 1} THEN ${lits[it]}" }
               .join(' ') + ' END')
            ColumnRef column = new ColumnRef(ref)
            column.setDataType((String) col[1])
            cols.addAttribute(column)
         }
         table.setColumnSelection(cols, false)
      }, null) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         id = cols.getAttribute(0).getName()
         DataRef ep = cols.getAttributes().find { it.getAttribute() == 'EP' }
         DataRef ed = cols.getAttributes().find { it.getAttribute() == 'ED' }
         DataRef eq = cols.getAttributes().find { it.getAttribute() == 'EQ' }
         addChart(vs, 'C0' + t, t, ep, id, [null, XConstants.YEAR_DATE_GROUP, null])
         addChart(vs, 'C1' + t, t, ed, id, [null, XConstants.YEAR_DATE_GROUP, null])
         addChart(vs, 'C2' + t, t, eq, id, [null, XConstants.YEAR_DATE_GROUP, null])
         TimeSliderVSAssembly slider = new TimeSliderVSAssembly(vs, 'RS' + t)
         slider.setTableName(t)
         SingleTimeInfo info = new SingleTimeInfo()
         info.setDataRef(ep)
         info.setRangeTypeValue(TimeInfo.YEAR)
         slider.setTimeInfo(info)
         slider.setUpperInclusiveValue(true)
         vs.addAssembly(slider)
      }

      // expected values, in the JVM time zone
      Map<Integer, Date> epDates = (1..EPOCH_TS.size()).collectEntries { [(it): new Date(EPOCH_TS[it - 1])] }
      Map<Integer, Date> edDates = (1..EPOCH_DT.size()).collectEntries {
         [(it): new SimpleDateFormat('yyyy-MM-dd').parse(EPOCH_DT[it - 1])]
      }
      Map<Integer, Date> eqDates = (1..EPOCH_TS2.size()).collectEntries { [(it): new Date(EPOCH_TS2[it - 1])] }
      String epValues = epDates.collect { k, d -> k + '|' + new java.sql.Timestamp(d.time) }.join(', ')
      String eqValues = eqDates.collect { k, d -> k + '|' + new java.sql.Timestamp(d.time) }.join(', ')
      // Oracle returns a DATE as a timestamp
      String edValues = edDates.collect { k, d ->
         k + '|' + (db == 'Oracle' ? new java.sql.Timestamp(d.time).toString() : new java.sql.Date(d.time).toString())
      }.join(', ')
      Closure<Integer> year = { Date d -> Calendar cal = Calendar.getInstance(); cal.setTime(d); cal.get(Calendar.YEAR) }
      List<Integer> sliderIds = epDates.findAll { k, d -> year(d) >= 1950 && year(d) <= 1970 }.keySet().sort()
      String slider = 'ep years 1950..1970'
      Map<String, String> expected = ['ep values': epValues, 'ed values': edValues, 'eq values': eqValues,
                                      'ep by year': yearRows(epDates, 25), 'ed by year': yearRows(edDates, 25),
                                      'eq by year': yearRows(eqDates, 25), (slider): idList(sliderIds)]
      Map<String, String> charts = ['ep by year': 'C0P', 'ed by year': 'C1P', 'eq by year': 'C2P']

      withAndWithoutMV(vt, db, 'epoch', lines, problems,
                       { ViewsheetSandbox box -> expected.keySet() as List<String> },
                       { String key ->
                          if(key == slider) {
                             String err = slide(vt, sandbox(vt), 'RSP', '1950', '1970', false)
                             return err ?: idsOrError(sandbox(vt), 'TP')
                          }
                          else if(charts[key]) {
                             return chartRows((DataSet) sandbox(vt).getData(charts[key]))
                          }

                          String col = key.substring(0, 2).toUpperCase()
                          return columnValues(sandbox(vt).getVSTableLens('TP', false), col,
                                              [EP: EPOCH_TS, ED: EPOCH_DT, EQ: EPOCH_TS2][col].size())
                       },
                       { String key -> expected[key] },
                       charts)
   }

   /**
    * the values of column name of the products 1..count of a table: "1|value, 2|value, ..."
    */
   private static String columnValues(TableLens lens, String name, int count) {
      int col = (0..<lens.getColCount()).find { lens.getObject(0, it) == name }
      Map<Integer, Object> values = new TreeMap<>()

      for(int r = lens.getHeaderRowCount(); lens.moreRows(r); r++) {
         int id = ((Number) lens.getObject(r, 0)).intValue()

         if(id <= count) {
            values[id] = lens.getObject(r, col)
         }
      }

      return values.collect { k, v -> k + '|' + v }.join(', ')
   }

   /**
    * the expected rows of a chart of Count, Sum, Average of PRODUCT_ID by year (as chartRows writes them) for the
    * products 1..total whose dates are given (the others are the NULL group)
    */
   private static String yearRows(Map<Integer, Date> dates, int total) {
      Map<String, List<Integer>> groups = new TreeMap<>()
      SimpleDateFormat format = new SimpleDateFormat('yyyy-MM-dd HH:mm')

      (1..total).each { int id ->
         Date d = dates[id]
         String key = 'null'

         if(d != null) {
            Calendar cal = Calendar.getInstance()
            cal.setTime(d)
            cal.set(cal.get(Calendar.YEAR), Calendar.JANUARY, 1, 0, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
            key = format.format(cal.getTime())
         }

         groups.computeIfAbsent(key) { [] } << id
      }

      return groups.collect { k, ids ->
         int sum = (int) ids.sum()
         k + '|' + ids.size() + '|' + sum + '|' +
            number(new BigDecimal(sum).divide(new BigDecimal(ids.size()), 3, RoundingMode.HALF_UP))
      }.sort().join(', ')
   }

   /**
    * a timestamp literal (yyyy-MM-dd HH:mm:ss.SSS) in the syntax of the database, as ws_pair_gen.py ts_lit
    */
   private static String tsLiteral(String db, String v) {
      return String.format([Oracle: "TIMESTAMP '%s'", MySQL: "CAST('%s' AS DATETIME(3))", Derby: "TIMESTAMP('%s')",
                            PostgreSQL: "CAST('%s' AS TIMESTAMP)", SQLServer: "CAST('%s' AS DATETIME)",
                            DB2: "TIMESTAMP('%s')", Informix: 'DATETIME(%s) YEAR TO FRACTION(3)'][db], v)
   }

   /**
    * a date literal (yyyy-MM-dd) in the syntax of the database, as ws_pair_gen.py dt_lit
    */
   private static String dtLiteral(String db, String day) {
      if(db == 'Oracle') {
         return "TO_DATE('${day} 00:00:00', 'YYYY-MM-DD HH24:MI:SS')"
      }

      if(db == 'Informix') {
         List<String> p = day.split('-') as List<String>
         return "MDY(${p[1] as int}, ${p[2] as int}, ${p[0] as int})"
      }

      return (db in ['Derby', 'DB2'] ? "DATE('%s')" : "CAST('%s' AS DATE)").replace('%s', day)
   }

   /**
    * Whether the data of an assembly comes from an MV: the MV information of its table (a table, crosstab) or of
    * the table of its data set (a chart), looked up through the filters on top of it.
    */
   private static boolean readsMV(ViewsheetSandbox box, String name) {
      Object data = box.getViewsheet().getAssembly(name) instanceof ChartVSAssembly ? box.getData(name) :
         box.getVSTableLens(name, false)
      def lens = data instanceof VSDataSet ? ((VSDataSet) data).getTable() : data
      int depth = 0

      while(lens instanceof TableLens && depth++ < 100) {
         List infos = MVQuery.getMVInfos((TableLens) lens)

         if(infos != null && !infos.isEmpty()) {
            return true
         }

         lens = lens instanceof TableFilter ? ((TableFilter) lens).getTable() : null
      }

      return false
   }

   /**
    * a number item as a number without trailing zeros (2.5000 as 2.5), null for the NULL item
    */
   private static String numberItem(SelectionValue item) {
      return item.getValue() == null ? 'null' : number(item.getValue())
   }

   /**
    * Aggregates of a measure with NULLs (vsNullMeasures): decEq of DB/pairNumbers1_&lt;db&gt; without product 5, with a
    * SQL expression dimension GRP added to the table: A = products 1-4 (DEC 2.5, 2.5000, 0.1, -0.0001, no NULL),
    * B = 6-14 (0, 1, 2.4999, 2.5001, -2.5, 100 and three NULLs), C = 15-25 (all NULL). Expected by group (SQL
    * semantics: COUNT, AVG, MIN, MAX, SUM skip NULLs; an all-NULL group has COUNT 0 and NULL for the others), measure
    * names in lower case without blanks, v the DEC column, id PRODUCT_ID; numbers rounded to 4 decimals. Median
    * of an even count is the mean of the middle two; Mode of values that all occur once is the smallest
    * (NthMostFrequentFormula); Variance and StandardDeviation are of the sample.
    */
   static final Map<String, Map<String, String>> NULL_EXPECTED = [
      a: ['count(id)': '4', 'count(v)': '4', 'distinctcount(v)': '3', 'sum(v)': '5.0999', 'average(v)': '1.275',
          'min(v)': '-0.0001', 'max(v)': '2.5', 'median(v)': '1.3', 'mode(v)': '2.5', 'variance(v)': '2.0026',
          'stddeviation(v)': '1.4151'],
      b: ['count(id)': '9', 'count(v)': '6', 'distinctcount(v)': '6', 'sum(v)': '103.5', 'average(v)': '17.25',
          'min(v)': '-2.5', 'max(v)': '100', 'median(v)': '1.75', 'mode(v)': '-2.5', 'variance(v)': '1646.875',
          'stddeviation(v)': '40.5817'],
      c: ['count(id)': '11', 'count(v)': '0', 'distinctcount(v)': '0', 'sum(v)': 'null', 'average(v)': 'null',
          'min(v)': 'null', 'max(v)': 'null', 'median(v)': 'null', 'mode(v)': 'null', 'variance(v)': 'null',
          'stddeviation(v)': 'null'],
      'grand total': ['count(id)': '24', 'count(v)': '10', 'distinctcount(v)': '9', 'sum(v)': '108.5999',
                      'average(v)': '10.86', 'min(v)': '-2.5', 'max(v)': '100', 'median(v)': '1.75',
                      'mode(v)': '2.5', 'variance(v)': '983.6518', 'stddeviation(v)': '31.3632'],
   ]

   /**
    * the components: name -> [kind, measures as [column (id or v), formula], grand totals]
    */
   static final Map<String, List> NULL_COMPONENTS = [
      'chart': ['chart', [['id', 'Count'], ['v', 'Count'], ['v', 'Distinct Count'], ['v', 'Sum'], ['v', 'Average'],
                          ['v', 'Min'], ['v', 'Max']], false],
      'crosstab, all formulas, totals': ['crosstab', [['id', 'Count'], ['v', 'Count'], ['v', 'Distinct Count'],
         ['v', 'Sum'], ['v', 'Average'], ['v', 'Min'], ['v', 'Max']], true],
      'crosstab, combining formulas, totals': ['crosstab', [['v', 'Count'], ['v', 'Sum'], ['v', 'Min'],
         ['v', 'Max']], true],
      'chart, other formulas': ['chart', [['v', 'Median'], ['v', 'Mode'], ['v', 'Variance'],
         ['v', 'StandardDeviation']], false],
      'crosstab, other formulas, totals': ['crosstab', [['v', 'Median'], ['v', 'Mode'], ['v', 'Variance'],
         ['v', 'StandardDeviation']], true],
   ]

   def 'nullMeasures_#db' () {
      String name = 'vsNullMeasures_' + db
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^' + name, 'nullMeasures_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []
      List<String> idv = buildNullMeasures(vt, db, name)
      open(vt)
      ViewsheetSandbox box = sandbox(vt)

      NULL_COMPONENTS.eachWithIndex { e, i ->
         List spec = e.value
         boolean chart = spec[0] == 'chart'
         List<String> got = ['P', 'M'].collect { t ->
            try {
               return nullItems(box, 'N' + i + t, chart, idv[0], idv[1])
            }
            catch(Exception ex) {
               return error(ex)
            }
         }
         String path = chart ? chartPath(box, 'N' + i + 'P') : crosstabPath(box, 'N' + i + 'P')
         String mPath = chart ? chartPath(box, 'N' + i + 'M') : crosstabPath(box, 'N' + i + 'M')

         if(mPath != 'memory') {
            problems << e.key + ': M is not computed in memory (' + mPath + ')'
         }

         lines << judge(String.format('%-38s %-6s', e.key, path), 'nullm:' + e.key + '_' + db, got[0], got[1],
                        nullExpected(spec), problems)
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['nullm:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Build the viewsheet name (vt.asset_id is set to it) of nullMeasures: the NULL_COMPONENTS as N&lt;i&gt;P and
    * N&lt;i&gt;M on decEq with the dimension GRP.
    * @return the names of the id and value columns
    */
   private static List<String> buildNullMeasures(ViewsheetTest vt, String db, String name) {
      vt.asset_id = '1^128^__NULL__^' + name
      String id = null
      String v = null
      build(vt, 'pairNumbers1_' + db, 'decEq_' + db, name, (1..25).toList() - 5, { TableAssembly table ->
         ColumnSelection cols = table.getColumnSelection(false)
         String dec = ((ExpressionRef) ((ColumnRef) cols.getAttribute(1)).getDataRef()).getExpression()
         // the PRODUCT_ID column as the expressions of the pair tables write it
         String pid = (dec =~ /(?i)CASE WHEN (.+?) = 1 THEN/)[0][1]
         ExpressionRef grp = new ExpressionRef(null, 'GRP')
         grp.setExpression("CASE WHEN ${pid} <= 4 THEN 'A' WHEN ${pid} <= 14 THEN 'B' ELSE 'C' END")
         ColumnRef column = new ColumnRef(grp)
         column.setDataType(XSchema.STRING)
         cols.addAttribute(column)
         table.setColumnSelection(cols, false)
      }, null) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         id = cols.getAttribute(0).getAttribute()
         v = c.getAttribute()
         DataRef grp = cols.getAttributes().find { it.getAttribute() == 'GRP' }

         NULL_COMPONENTS.eachWithIndex { e, i ->
            List spec = e.value
            List<List> measures = spec[1]

            if(spec[0] == 'chart') {
               ChartVSAssembly chart = new ChartVSAssembly(vs, 'N' + i + t)
               chart.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
               VSChartDimensionRef dim = new VSChartDimensionRef((DataRef) grp.clone())
               dim.setGroupColumnValue(grp.getName())
               chart.getVSChartInfo().addXField(dim)
               measures.each { m ->
                  VSChartAggregateRef agg = new VSChartAggregateRef()
                  agg.setColumnValue(m[0] == 'id' ? id : v)
                  agg.setFormulaValue(m[1])
                  chart.getVSChartInfo().addYField(agg)
               }
               vs.addAssembly(chart)
            }
            else {
               CrosstabVSAssembly crosstab = new CrosstabVSAssembly(vs, 'N' + i + t)
               crosstab.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
               VSCrosstabInfo info = crosstab.getVSCrosstabInfo()
               info.setDesignRowHeaders([crosstabDim(grp)] as DataRef[])
               info.setDesignAggregates(measures.collect { m ->
                  VSAggregateRef agg = new VSAggregateRef()
                  agg.setColumnValue(m[0] == 'id' ? id : v)
                  agg.setFormulaValue(m[1])
                  agg
               } as DataRef[])
               info.setRowTotalVisibleValue(String.valueOf(spec[2]))
               info.setColTotalVisibleValue(String.valueOf(spec[2]))
               vs.addAssembly(crosstab)
            }
         }
      }

      return [id, v]
   }

   /**
    * the measure items of a nullMeasures component (measureItems of its data set or table)
    */
   private static String nullItems(ViewsheetSandbox box, String name, boolean chart, String id, String v) {
      return chart ? measureItems((DataSet) box.getData(name), id, v) :
         measureItems(box.getVSTableLens(name, false), id, v)
   }

   /**
    * the expected items of a nullMeasures component: its measures by group, with the grand total row for a
    * crosstab with totals
    */
   private static String nullExpected(List spec) {
      List<String> measures = spec[1].collect { m ->
         // the header of StandardDeviation is StdDeviation
         (m[1].replace(' ', '').replace('Standard', 'Std') + '(' + m[0] + ')').toLowerCase()
      }
      return NULL_EXPECTED.findAll { g, map -> g != 'grand total' || spec[2] }
         .collectMany { g, map -> measures.collect { g + ' ' + it + '=' + map[it] } }.sort().join(', ')
   }

   /**
    * the cells of a chart's data set: "&lt;group&gt; &lt;measure&gt;=&lt;value&gt;" for every measure, in lower case without
    * blanks in the measure, the id column named id and the value column v, numbers rounded to 4 decimals, sorted
    */
   private static String measureItems(DataSet data, String id, String v) {
      List<String> items = []

      for(int r = 0; r < data.getRowCount(); r++) {
         for(int c = 1; c < data.getColCount(); c++) {
            items << measureItem(String.valueOf(data.getData(0, r)), data.getHeader(c), data.getData(c, r), id, v)
         }
      }

      return items.sort().join(', ')
   }

   /**
    * the cells of a crosstab with one row header and the measures in rows, as measureItems (the Grand Total row
    * included)
    */
   private static String measureItems(TableLens lens, String id, String v) {
      List<String> items = []

      for(int r = 1; lens.moreRows(r); r++) {
         items << measureItem(String.valueOf(lens.getObject(r, 0)), String.valueOf(lens.getObject(r, 1)),
                              lens.getObject(r, 2), id, v)
      }

      return items.sort().join(', ')
   }

   private static String measureItem(String group, String measure, Object value, String id, String v) {
      // a chart names StandardDeviation as it is, a crosstab as StdDeviation
      String m = measure.replace(' ', '').replace('(' + id + ')', '(id)').replace('(' + v + ')', '(v)').toLowerCase()
         .replace('standarddeviation', 'stddeviation')
      String cell = value instanceof Number ?
         new BigDecimal(value.toString()).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() :
         String.valueOf(value)
      return group.toLowerCase() + ' ' + m + '=' + cell
   }

   /**
    * Input components as variables (vsInputVar): column -> [sheet, table, the values of products 1-11 (ws_pair_gen.py;
    * NULL for 12-25; DT by its day: on Oracle the DATE keeps a time of day, but the column has the type date and
    * both sides compare days), components]. Each component
    * drives its own variable v&lt;Comp&gt;, which the pre condition of its two tables P_&lt;comp&gt; (pushed) and
    * M_&lt;comp&gt; (in memory) compares with the column (= ; one of for the check box). A component is
    * [name, values], the values are what a user picks or types: 'items' for every item of a list bound to the
    * column (each sent back as the browser has it, see browser()), check
    * box selections as lists of item indexes, texts, slider / spinner numbers ([min, max, increment] first).
    */
   static final Map<String, List> INPUT_COLUMNS = [
      dec: ['pairNumbers1_', 'decEq_', SEL_NUMBERS.dec[2], [
         ['combo', 'items'], ['radio', 'items'], ['check', [[0], [0, 2], []]],
         ['text', ['2.5', '2.50', '1', '-0.0001', 'abc']],
         ['slider', [-3, 3, 0.5], [2.5, -2.5, 0, 100]], ['spinner', [-3, 3, 0.1], [0.1, 2.5]]]],
      big: ['pairNumbers2_', 'bigEq_', SEL_NUMBERS.big[2], [
         ['combo', 'items'], ['radio', 'items'], ['check', [[2], [0, 2], [6], []]],
         ['text', ['9007199254740993', '9007199254740992', '1']],
         ['slider', [-2, 2, 1], [1, -1, 0]], ['spinner', [-2, 2, 1], [1]]]],
      dt: ['pairDates1_', 'dtEq_', ['2020-02-29', '2020-02-29', '2020-02-29', '2020-03-01', '2019-12-31',
                                    '2021-01-01', '1999-12-31', '2020-02-28', '2020-02-29', '2020-03-01',
                                    '2020-12-31'], [
         ['combo', 'items'], ['radio', 'items'], ['check', [[0], [0, 1], []]],
         ['text', ['2020-02-29', '2020-02-29 00:00:00', '2020-03-01']]]],
      ts: ['pairDates1_', 'tsEq_', ['2020-02-29 00:00:00', '2020-02-29 00:00:00', '2020-02-29 13:45:30',
                                    '2020-02-29 23:59:59.997', '2020-03-01 00:00:00', '2020-03-01 00:00:00.500',
                                    '2019-12-31 23:59:59', '2021-01-01 12:00:00', '1999-12-31 23:59:59',
                                    '2020-02-28 12:00:00', '2020-03-01 13:45:30'], [
         ['combo', 'items'], ['radio', 'items'], ['check', [[0], [0, 1], [7], []]],
         ['text', ['2020-02-29 00:00:00', '2020-02-29 23:59:59.997', '2020-02-29']]]],
   ]

   def 'inputVar_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsInputVar_' + db, 'inputVar_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      INPUT_COLUMNS.each { String col, List spec ->
         String name = 'vsInputVar' + col.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         List<List> comps = spec[3]
         boolean date = col in ['dt', 'ts']
         buildInputs(vt, spec[0] + db, spec[1] + db, name, comps)

         // the products of each value of the column, keyed by inputKey()
         Map<String, List<Integer>> byValue = [:]
         spec[2].eachWithIndex { v, i ->
            byValue.computeIfAbsent(inputKey(v, date)) { [] } << i + 1
         }

         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         box.resetAll(new ChangedAssemblyList())
         Object[] items = ((ListInputVSAssembly) box.getViewsheet().getAssembly('combo')).getValues() ?: new Object[0]
         lines << col + ' items: ' + items.collect { it == null ? 'null' : it.getClass().getSimpleName() + ' ' +
            inputKey(it, date) }.join(', ')

         comps.each { List comp ->
            String c = comp[0]
            List<List> picks = []   // [label, value sent, expected products or null]

            if(comp[1] == 'items') {
               items.each { item ->
                  List<Integer> want = byValue[inputKey(item, date)]
                  // the item of NULL values is '' (ComboBoxVSAssemblyInfo.validate)
                  picks << [item == '' ? "''" : inputKey(item, date), browser(item), want == null ? null : idList(want)]
               }
            }
            else if(c == 'check') {
               comp[1].each { List<Integer> idx ->
                  List<Integer> want = idx.collectMany { byValue[inputKey(items[it], date)] ?: [] }
                  picks << ['[' + idx.collect { inputKey(items[it], date) }.join(', ') + ']',
                            idx.collect { browser(items[it]) }, idx ? idList(want) : null]
               }
            }
            else if(c == 'text') {
               comp[1].each { String text ->
                  List<Integer> want = byValue[inputKey(text, date)]
                  picks << ["'" + text + "'", text, date || text ==~ /-?[0-9.]+/ ? idList(want ?: []) : null]
               }
            }
            else {
               comp[2].each { Number n ->
                  List bounds = comp[1]
                  Number v = Math.max(bounds[0] as double, Math.min(bounds[1] as double, n as double))
                  List<Integer> want = byValue[inputKey(v, false)]
                  picks << [n as String, browser(n), idList(want ?: [])]
               }
            }

            picks.each { List pick ->
               vt.viewsheetResource.applyInput(c, pick[1], vt.principal)
               box = sandbox(vt)
               String a = idsOrError(box, 'TP_' + c)
               String b = idsOrError(box, 'TM_' + c)
               String path = plan(box, 'P_' + c)
               String mPath = plan(box, 'M_' + c)
               Object var = box.getAssetQuerySandbox().getVariableTable().get('v' + c.capitalize())

               if(mPath != 'memory') {
                  problems << c + ' ' + col + ' ' + pick[0] + ': M is not computed in memory (' + mPath + ')'
               }

               lines << judge(String.format('%-7s %-3s %-30s %-34s %-6s', c, col, pick[0], varText(var), path),
                              'in:' + c + ' ' + col + ' ' + pick[0] + '_' + db, a, b, pick[2], problems)
            }
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['in:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * a value of the input case as a key: a number without trailing zeros, a date (Date or text) as
    * yyyy-MM-dd HH:mm:ss.SSS in the JVM time zone, null as 'null'
    */
   private static String inputKey(Object v, boolean date) {
      if(v == null) {
         return 'null'
      }

      if(date) {
         Date d = v instanceof Date ? (Date) v : parseDate(v as String)
         return d == null ? v as String : new SimpleDateFormat('yyyy-MM-dd HH:mm:ss.SSS').format(d)
      }

      return number(v instanceof Double || v instanceof Float ? new BigDecimal(v.toString()) : v)
   }

   private static Date parseDate(String text) {
      for(String fmt : ['yyyy-MM-dd HH:mm:ss.SSS', 'yyyy-MM-dd HH:mm:ss', 'yyyy-MM-dd']) {
         SimpleDateFormat f = new SimpleDateFormat(fmt)
         f.setLenient(false)
         ParsePosition pos = new ParsePosition(0)
         Date d = f.parse(text, pos)

         if(d != null && pos.getIndex() == text.length()) {
            return d
         }
      }

      return null
   }

   /**
    * a value as the viewer sends it back after the browser got it in the list model: written by the application's
    * ObjectMapper (WebConfig.objectMapper; ThirdPartySupportModule writes a Date, java.sql.Date or Timestamp as
    * "yyyy-MM-dd HH:mm:ss") through the serializer of the model's values (TimestampMillisSerializer, as
    * ListInputModel.getValues: a timestamp with milliseconds keeps them, #83267; an integer a double cannot hold is
    * a string, #83268), read by the browser (a number becomes a JS double) and sent back in JS notation, which
    * Jackson reads as Integer, Long or Double
    */
   private static Object browser(Object v) {
      String json = APP_JSON.writeValueAsString(new ListValues(values: [v] as Object[]))
      Object js = ((List) ((Map) JSON.readValue(json, Map)).values)[0]

      if(js instanceof Number) {
         double d = ((Number) js).doubleValue()
         String text = d == Math.rint(d) && Math.abs(d) < 1e21 ? new BigDecimal(d).toPlainString() : Double.toString(d)
         return JSON.readValue(text, Object)
      }

      return js
   }

   /** the values of a list input model, serialized as ListInputModel.getValues */
   static class ListValues {
      @JsonSerialize(contentUsing = TimestampMillisSerializer)
      Object[] values
   }

   /** the serializers of the application's mapper that matter here (WebConfig.objectMapper) */
   private static final ObjectMapper APP_JSON = new ObjectMapper().registerModule(new ThirdPartySupportModule())
   private static final ObjectMapper JSON = new ObjectMapper()

   /**
    * the value of a variable with its class: "Double 2.5", "[Long 1, Long 2]"
    */
   private static String varText(Object v) {
      if(v instanceof Object[]) {
         return '[' + ((Object[]) v).collect { varText(it) }.join(', ') + ']'
      }

      if(v == null) {
         return 'null'
      }

      String text = v instanceof Date ? new SimpleDateFormat('yyyy-MM-dd HH:mm:ss.SSS').format((Date) v) : v as String
      return v.getClass().getSimpleName() + ' ' + text
   }

   /**
    * Worksheet DB/&lt;name&gt; with B (a copy of &lt;table&gt; of DB/&lt;sheet&gt;, the source of the list
    * components) and, for each component, P_&lt;comp&gt; (a copy) and M_&lt;comp&gt; (a mirror of B with Merge SQL
    * off), both with the pre condition "column = $(v&lt;Comp&gt;)" (one of for the check box) on the second column;
    * viewsheet &lt;name&gt; with the tables TP_&lt;comp&gt;, TM_&lt;comp&gt; and the components, whose target is the
    * variable, as the input dialogs set it (table name $(var), variable flag).
    */
   private static void buildInputs(ViewsheetTest vt, String sheet, String tableName, String name, List<List> comps) {
      def repository = AssetUtil.getAssetRepository(false)
      Worksheet src = (Worksheet) repository.getSheet(
         AssetEntry.createAssetEntry('1^2^__NULL__^DB/' + sheet + ORG), vt.principal, false, AssetContent.ALL)
      assert src != null: 'no worksheet DB/' + sheet
      Worksheet ws = (Worksheet) src.clone()
      TableAssembly table = (TableAssembly) ws.getAssembly(tableName)
      assert table != null: 'no table ' + tableName + ' in DB/' + sheet
      List<TableAssembly> copies = [(TableAssembly) table.copyAssembly('B')]
      comps.each { copies << (TableAssembly) table.copyAssembly('P_' + it[0]) }
      ws.getAssemblies().each { ws.removeAssembly(it.getName()) }

      copies.each {
         it.setWorksheet(ws)
         it.setPreConditionList(new ConditionList())
         ws.addAssembly(it)
      }

      TableAssembly b = copies[0]

      comps.each { List comp ->
         String c = comp[0]
         MirrorTableAssembly m = new MirrorTableAssembly(ws, 'M_' + c, null, false, b)
         m.setSQLMergeable(false)
         ws.addAssembly(m)

         [(TableAssembly) ws.getAssembly('P_' + c), m].each { TableAssembly t ->
            DataRef ref = t.getColumnSelection(true).getAttribute(1)
            AssetCondition cond = new AssetCondition(ref.getDataType())
            cond.setOperation(c == 'check' ? XCondition.ONE_OF : XCondition.EQUAL_TO)
            UserVariable var = new UserVariable('v' + c.capitalize())
            var.setTypeNode(XSchema.createPrimitiveType(ref.getDataType()))
            var.setPrompt(false)
            cond.addValue(var)
            ConditionList conds = new ConditionList()
            conds.append(new ConditionItem(ref, cond, 0))
            t.setPreConditionList(conds)
         }
      }

      AssetEntry wsEntry = AssetEntry.createAssetEntry('1^2^__NULL__^DB/' + name + ORG)
      repository.setSheet(wsEntry, ws, vt.principal, true)
      Viewsheet vs = new Viewsheet(wsEntry)
      ColumnSelection bcols = VSUtil.getVSColumnSelection(b.getColumnSelection(true).clone())

      comps.each { List comp ->
         String c = comp[0]

         ['P_' + c, 'M_' + c].each { tname ->
            ColumnSelection columns = VSUtil.getVSColumnSelection(
               ((TableAssembly) ws.getAssembly(tname)).getColumnSelection(true).clone())
            TableVSAssembly tv = new TableVSAssembly(vs, 'T' + tname)
            SourceInfo sinfo = new SourceInfo()
            sinfo.setType(SourceInfo.ASSET)
            sinfo.setSource(tname)
            tv.setSourceInfo(sinfo)
            tv.setColumnSelection(columns)
            vs.addAssembly(tv)
         }

         InputVSAssembly input
         switch(c) {
            case 'combo': input = new ComboBoxVSAssembly(vs, c); break
            case 'radio': input = new RadioButtonVSAssembly(vs, c); break
            case 'check': input = new CheckBoxVSAssembly(vs, c); break
            case 'text': input = new TextInputVSAssembly(vs, c); break
            case 'slider': input = new SliderVSAssembly(vs, c); break
            default: input = new SpinnerVSAssembly(vs, c)
         }

         if(input instanceof ListInputVSAssembly) {
            ListBindingInfo binding = new ListBindingInfo()
            binding.setTableName('B')
            binding.setValueColumn(bcols.getAttribute(1))
            binding.setLabelColumn(bcols.getAttribute(1))
            ((ListInputVSAssembly) input).setSourceType(ListInputVSAssembly.BOUND_SOURCE)
            ((ListInputVSAssembly) input).setListBindingInfo(binding)
         }
         else if(input instanceof NumericRangeVSAssembly) {
            NumericRangeVSAssembly range = (NumericRangeVSAssembly) input
            range.setMinValue(comp[1][0] as String)
            range.setMaxValue(comp[1][1] as String)
            range.setIncrementValue(comp[1][2] as String)
         }

         input.setTableName('$(v' + c.capitalize() + ')')
         input.setVariable(true)
         vs.addAssembly(input)
      }

      repository.setSheet(AssetEntry.createAssetEntry('1^128^__NULL__^' + name + ORG), vs, vt.principal, true)
   }

   /**
    * Group a table by its column group (-1: no group) and aggregate its column agg with formula; the other
    * columns are left out of the table.
    */
   private static void aggregate(TableAssembly t, int group, int agg, AggregateFormula formula) {
      ColumnSelection cols = t.getColumnSelection(false)
      AggregateInfo ainfo = new AggregateInfo()

      if(group >= 0) {
         ainfo.addGroup(new GroupRef(cols.getAttribute(group)))
      }

      ainfo.addAggregate(new AggregateRef(cols.getAttribute(agg), formula))
      t.setAggregateInfo(ainfo)
      t.setAggregate(true)
      t.resetColumnSelection()
   }

   private static void addList(Viewsheet vs, String name, String tname, DataRef col) {
      SelectionListVSAssembly list = new SelectionListVSAssembly(vs, name)
      list.setTableName(tname)
      list.setDataRef(col)
      vs.addAssembly(list)
   }

   /**
    * Select each item of the selection lists &lt;sel&gt;P and &lt;sel&gt;M in turn (the items of both, by their
    * shown value) and judge the rows of TP and TM (rows()); expected gives the expected rows of an item, or null.
    * The ALLOWED key is "&lt;kind&gt;:&lt;item&gt;_&lt;db&gt;".
    */
   private static void eachItem(ViewsheetTest vt, String sel, String kind, String db, List<String> lines,
                                List<String> problems, Closure<String> expected)
   {
      open(vt)
      ViewsheetSandbox box = sandbox(vt)
      Map<String, SelectionValue> pItems = items(box, sel + 'P')
      Map<String, SelectionValue> mItems = items(box, sel + 'M')
      lines << kind + ' P: ' + pItems.keySet().join(', ')
      lines << kind + ' M: ' + mItems.keySet().join(', ')

      ((pItems.keySet() as List<String>) + (mItems.keySet() as List<String>)).unique().each { String key ->
         open(vt)
         ['P', 'M'].each { t ->
            Map<String, SelectionValue> its = t == 'P' ? pItems : mItems

            if(its[key]) {
               select(vt, sel + t, its[key])
            }
         }

         box = sandbox(vt)
         String a = pItems[key] ? rowsOf(box, 'TP') : 'no item'
         String b = mItems[key] ? rowsOf(box, 'TM') : 'no item'
         String path = pItems[key] ? plan(box, 'P') : ''
         String mPath = mItems[key] ? plan(box, 'M') : 'memory'

         if(mPath != 'memory') {
            problems << kind + ' ' + key + ': M is not computed in memory (' + mPath + ')'
         }

         lines << judge(String.format('%-10s %-12s %-6s', kind, key, path), kind + ':' + key + '_' + db, a, b,
                        expected(key), problems)
      }
   }

   /**
    * Select the only item of &lt;sel&gt;P and of &lt;sel&gt;M (an aggregate without groups: the pushed and in-memory
    * aggregates may differ, see the ws pairs) and check that each side then still has its one row, the selected
    * value. The ALLOWED key is "&lt;kind&gt;_&lt;db&gt;".
    */
   private static void selectOnly(ViewsheetTest vt, String sel, String kind, String db, List<String> lines,
                                  List<String> problems)
   {
      open(vt)
      ViewsheetSandbox box = sandbox(vt)
      Map<String, SelectionValue> pItems = items(box, sel + 'P')
      Map<String, SelectionValue> mItems = items(box, sel + 'M')
      assert pItems.size() == 1 && mItems.size() == 1: kind + ': one item expected: ' + pItems.keySet() + ', ' +
         mItems.keySet()
      select(vt, sel + 'P', pItems.values()[0])
      select(vt, sel + 'M', mItems.values()[0])
      box = sandbox(vt)
      List<String> got = ['TP', 'TM'].collect { rowsOf(box, it) }
      List<String> want = [pItems, mItems].collect { '(1) ' + number(it.values()[0].getValue()) }
      String path = plan(box, 'P')

      if(plan(box, 'M') != 'memory') {
         problems << kind + ': M is not computed in memory (' + plan(box, 'M') + ')'
      }

      String id = kind + '_' + db
      String reason = ALLOWED[id]
      JUDGED << id
      String line = String.format('%-12s %-6s', kind, path) + ' P ' + pItems.keySet()[0] + ' -> ' + got[0] +
         ', M ' + mItems.keySet()[0] + ' -> ' + got[1]
      boolean off = got != want

      if(off) {
         line += ' | expected the selected value | ' + (reason ?: 'NOT ALLOWED')

         if(reason == null) {
            problems << id + ': selecting the aggregate gives ' + got + ', expected ' + want
         }
      }
      else if(reason != null) {
         problems << id + ': allowed to differ (' + reason + '), but each side selects its value'
      }

      lines << line
   }

   /**
    * a number without trailing zeros (2.5000 as 2.5), in plain notation; other values as they are
    */
   private static String number(Object v) {
      if(v instanceof Number || v instanceof String && v ==~ /-?[0-9.]+(E-?[0-9]+)?/) {
         return new BigDecimal(v.toString()).stripTrailingZeros().toPlainString()
      }

      return v as String
   }

   /**
    * "error &lt;class&gt;" of the root cause of ex; for a generic Exception or RuntimeException, which says nothing by
    * its class, also its message ("error Exception: Failed to execute query for V_MP_TP"), so that another failure
    * does not match a baseline
    */
   private static String error(Throwable ex) {
      Throwable root = ex

      while(root.getCause() != null && root.getCause() != root) {
         root = root.getCause()
      }

      String text = 'error ' + root.getClass().getSimpleName()
      // exactly these two classes, not their subclasses
      boolean generic = root.getClass() == Exception || root.getClass() == RuntimeException
      return generic && root.getMessage() ?
         text + ': ' + root.getMessage().readLines()[0] : text
   }

   /**
    * rows() of a table assembly, or "error" when its query fails
    */
   private static String rowsOf(ViewsheetSandbox box, String name) {
      try {
         return rows(box.getVSTableLens(name, false))
      }
      catch(Exception ex) {
         return error(ex)
      }
   }

   /**
    * the data rows, each its cells joined by '|', sorted: "(2) 3|abc, 1|ABC"; a number is shown without trailing
    * zeros (2.5000 as 2.5)
    */
   private static String rows(TableLens lens) {
      List<String> out = []

      for(int r = lens.getHeaderRowCount(); lens.moreRows(r); r++) {
         out << (0..<lens.getColCount()).collect { c ->
            Object v = lens.getObject(r, c)
            v instanceof Number ? number(v) : v
         }.join('|')
      }

      return '(' + out.size() + ') ' + out.sort().join(', ')
   }

   /**
    * Select the ticks from the first one whose label starts with first to the last one whose label starts with
    * last (with exact, the first ticks whose labels are first and last), as dragging the slider does
    * (selectStart / selectEnd of the viewer's event).
    * @return null, or why the range cannot be selected
    */
   private static String slide(ViewsheetTest vt, ViewsheetSandbox box, String name, String first, String last,
                               boolean exact)
   {
      box.resetAll(new ChangedAssemblyList())
      TimeSliderVSAssembly slider = (TimeSliderVSAssembly) box.getViewsheet().getAssembly(name)
      SelectionValue[] ticks = slider.getSelectionList()?.getSelectionValues() ?: new SelectionValue[0]
      int start = exact ? ticks.findIndexOf { it.getLabel() == first } :
         ticks.findIndexOf { it.getLabel()?.startsWith(first) }
      int end = exact ? ticks.findIndexOf { it.getLabel() == last } :
         ticks.findLastIndexOf { it.getLabel()?.startsWith(last) }

      if(start < 0 || end <= start) {
         List<SelectionValue> some = ticks.take(3).toList() + ticks.drop(Math.max(0, ticks.length - 3)).toList()
         return 'no tick ' + (start < 0 ? first : last + ' after ' + first) + ' (' + ticks.length + ' ticks: ' +
            some.collect { it.getLabel() }.join(', ') + ')'
      }

      ApplySelectionListEvent event = new ApplySelectionListEvent()
      event.setType(ApplySelectionListEvent.Type.APPLY)
      event.setSelectStart(start)
      event.setSelectEnd(end)
      vt.viewsheetResource.applySelection(name, event, vt.principal)
      return null
   }

   /**
    * Judge one pair: a the pushed rows, b the in-memory rows, expected the rows from the data (null: none). A
    * difference between them must be in ALLOWED under id, and an ALLOWED entry must still differ.
    * @return the summary line: head, the pushed rows, and what differs with the reason
    */
   private static String judge(String head, String id, String a, String b, String expected,
                               List<String> problems, String aName = 'pushed', String bName = 'in memory')
   {
      boolean offExpected = expected != null && (a != expected || b != expected)
      String reason = ALLOWED[id]
      JUDGED << id
      String line = head + ' ' + a

      if(a != b) {
         line += ' | ' + (bName == 'in memory' ? 'memory' : bName) + ' ' + b
      }

      if(offExpected) {
         line += ' | expected ' + expected
      }

      if(a != b || offExpected) {
         line += ' | ' + (reason ?: 'NOT ALLOWED')

         if(reason == null) {
            problems << id + ': ' + aName + ' ' + a + ', ' + bName + ' ' + b +
               (expected ? ', expected ' + expected : '')
         }
      }
      else if(reason != null) {
         problems << id + ': allowed to differ (' + reason + '), but gives ' + a + ' on both sides'
      }

      return line
   }

   /**
    * Report each ALLOWED entry of db whose key starts with one of prefixes (the keys of one case) and that judge()
    * or selectOnly() never looked up: its point or item is no longer there, so the entry is outdated.
    */
   private static void unjudged(String db, List<String> prefixes, List<String> problems) {
      ALLOWED.keySet().findAll { key ->
         key.endsWith('_' + db) && prefixes.any { key.startsWith(it) } && !JUDGED.contains(key)
      }.sort().each { problems << it + ': allowed (' + ALLOWED[it] + '), but this point or item is not checked' }
   }

   /**
    * Worksheet DB/&lt;name&gt; (P, B, M) from table &lt;table&gt; of worksheet DB/&lt;sheet&gt;, and viewsheet
    * &lt;name&gt; at the root (a viewsheet cannot be saved in the worksheet folder DB) with the table TP on P and TM
    * on M; addSelections(vs, tableName, column) adds the selection assemblies of each side (names ending in P / M).
    */
   private static void build(ViewsheetTest vt, String sheet, String tableName, String name,
                             Closure addSelections)
   {
      build(vt, sheet, tableName, name, null, addSelections)
   }

   /**
    * @param ids when not null, P and B keep only these products (PRODUCT_ID one of ids, pushed on both sides)
    */
   private static void build(ViewsheetTest vt, String sheet, String tableName, String name, List<Integer> ids,
                             Closure addSelections)
   {
      build(vt, sheet, tableName, name, ids, null, addSelections)
   }

   /**
    * @param shape when not null, called with P and with M (after M is made) to change them, e.g. to aggregate
    * @param addSelections called with (vs, table name, second column, viewsheet columns of the table)
    */
   private static void build(ViewsheetTest vt, String sheet, String tableName, String name, List<Integer> ids,
                             Closure shape, Closure addSelections)
   {
      build(vt, sheet, tableName, name, ids, null, shape, addSelections)
   }

   /**
    * @param prepare when not null, called with the source table before P and B are copied from it (e.g. to add a
    * SQL expression column, which P and B then both have)
    */
   private static void build(ViewsheetTest vt, String sheet, String tableName, String name, List<Integer> ids,
                             Closure prepare, Closure shape, Closure addSelections)
   {
      def repository = AssetUtil.getAssetRepository(false)
      Worksheet src = (Worksheet) repository.getSheet(
         AssetEntry.createAssetEntry('1^2^__NULL__^DB/' + sheet + ORG), vt.principal, false, AssetContent.ALL)
      assert src != null: 'no worksheet DB/' + sheet
      Worksheet ws = (Worksheet) src.clone()
      TableAssembly table = (TableAssembly) ws.getAssembly(tableName)
      assert table != null: 'no table ' + tableName + ' in DB/' + sheet

      if(prepare != null) {
         prepare(table)
      }

      TableAssembly p = (TableAssembly) table.copyAssembly('P')
      TableAssembly b = (TableAssembly) table.copyAssembly('B')
      ws.getAssemblies().each { ws.removeAssembly(it.getName()) }

      [p, b].each {
         it.setWorksheet(ws)
         ConditionList conds = new ConditionList()

         if(ids != null) {
            DataRef pid = it.getColumnSelection(true).getAttribute(0)
            AssetCondition cond = new AssetCondition(pid.getDataType())
            cond.setOperation(XCondition.ONE_OF)
            ids.each { id -> cond.addValue(Tool.getData(pid.getDataType(), id as String)) }
            conds.append(new ConditionItem(pid, cond, 0))
         }

         it.setPreConditionList(conds)
         ws.addAssembly(it)
      }

      MirrorTableAssembly m = new MirrorTableAssembly(ws, 'M', null, false, b)
      m.setSQLMergeable(false)
      ws.addAssembly(m)

      if(shape != null) {
         [p, m].each { shape(it) }
      }

      AssetEntry wsEntry = AssetEntry.createAssetEntry('1^2^__NULL__^DB/' + name + ORG)
      repository.setSheet(wsEntry, ws, vt.principal, true)

      Viewsheet vs = new Viewsheet(wsEntry)

      ['P', 'M'].each { tname ->
         ColumnSelection columns = VSUtil.getVSColumnSelection(
            ((TableAssembly) ws.getAssembly(tname)).getColumnSelection(true).clone())
         TableVSAssembly tv = new TableVSAssembly(vs, 'T' + tname)
         SourceInfo sinfo = new SourceInfo()
         sinfo.setType(SourceInfo.ASSET)
         sinfo.setSource(tname)
         tv.setSourceInfo(sinfo)
         tv.setColumnSelection(columns)
         vs.addAssembly(tv)

         // an aggregate without groups has one column
         addSelections(vs, tname, columns.getAttributeCount() > 1 ? columns.getAttribute(1) : null, columns)
      }

      repository.setSheet(AssetEntry.createAssetEntry('1^128^__NULL__^' + name + ORG), vs, vt.principal, true)
   }

   /**
    * selection list SL&lt;t&gt; and one-level selection tree ST&lt;t&gt;
    */
   private static void addListAndTree(Viewsheet vs, String tname, DataRef col) {
      SelectionListVSAssembly list = new SelectionListVSAssembly(vs, 'SL' + tname)
      list.setTableName(tname)
      list.setDataRef(col)
      vs.addAssembly(list)

      SelectionTreeVSAssembly tree = new SelectionTreeVSAssembly(vs, 'ST' + tname)
      tree.setTableName(tname)
      tree.setDataRefs([col] as DataRef[])
      vs.addAssembly(tree)
   }

   private static ViewsheetSandbox sandbox(ViewsheetTest vt) {
      RuntimeViewsheet rvs = vt.viewsheetResource.getRuntimeViewsheet(vt.principal)
      return rvs.getViewsheetSandbox().get()
   }

   /**
    * the items of a selection list or tree (first level) by their shown key
    */
   private static Map<String, SelectionValue> items(ViewsheetSandbox box, String name) {
      box.resetAll(new ChangedAssemblyList())
      AssociatedSelectionVSAssembly sel = (AssociatedSelectionVSAssembly) box.getViewsheet().getAssembly(name)
      Map<String, SelectionValue> map = new LinkedHashMap<>()
      sel.getSelectionList()?.getSelectionValues()?.each { map[show(it)] = it }
      return map
   }

   /**
    * select one item, as a click in the viewer does
    */
   private static void select(ViewsheetTest vt, String name, SelectionValue item) {
      ApplySelectionListEvent event = new ApplySelectionListEvent()
      event.setType(ApplySelectionListEvent.Type.APPLY)
      ApplySelectionListEvent.Value v = new ApplySelectionListEvent.Value()
      v.setValue([item.getValue()] as String[])
      v.setSelected(true)
      event.setValues([v])
      vt.viewsheetResource.applySelection(name, event, vt.principal)
   }

   /**
    * the value of an item, quoted ('abc ' keeps its blank); null for the item of NULL values
    */
   private static String show(SelectionValue item) {
      return item.getValue() == null ? 'null' : "'" + item.getValue() + "'"
   }

   /**
    * the PRODUCT_IDs (first column) of the data rows, ranges shortened: "(4) 1, 2, 12-25"
    */
   private static String ids(TableLens lens) {
      List<Integer> ids = []

      for(int r = lens.getHeaderRowCount(); lens.moreRows(r); r++) {
         Object v = lens.getObject(r, 0)
         ids << (v == null ? -1 : ((Number) v).intValue())
      }

      return idList(ids)
   }

   /**
    * the products, ranges shortened: "(4) 1, 2, 12-25"
    */
   private static String idList(List<Integer> list) {
      List<Integer> ids = new ArrayList<>(list)
      ids.sort()
      List<String> out = []
      int i = 0

      while(i < ids.size()) {
         int j = i

         while(j + 1 < ids.size() && ids[j + 1] == ids[j] + 1) {
            j++
         }

         out << (j - i >= 2 ? ids[i] + '-' + ids[j] : ids[i..j].join(', '))
         i = j + 1
      }

      return '(' + ids.size() + ') ' + out.join(', ')
   }

   /**
    * where the selection of the runtime table runs: "sql" when the table goes to the database with the selection
    * in its WHERE; "split" when its source does but not all the conditions can, and they are joined by AND only
    * (PreAssetQuery.mergeWhere puts the mergeable ones in the WHERE, the others are evaluated in memory);
    * otherwise "memory"
    */
   private static String plan(ViewsheetSandbox box, String name) {
      AssetQuerySandbox aq = box.getAssetQuerySandbox()
      TableAssembly table = (TableAssembly) aq.getWorksheet().getAssembly(name)

      if(table == null) {
         return 'none'
      }

      def check = { Closure c ->
         TableAssembly t = (TableAssembly) table.clone()
         c(AssetQuery.createAssetQuery(t, AssetQuerySandbox.RUNTIME_MODE, aq, false, -1L, true, false))
      }

      boolean source = check { it.isSourceMergeable() }
      boolean where = source && check { it.isPreConditionListMergeable() }

      if(!source) {
         return 'memory'
      }

      if(where) {
         return 'sql'
      }

      ConditionList conds = check { it.getPreConditionList() }
      boolean and = (0..<conds.getSize()).every { it % 2 == 0 || conds.getJunction(it) == JunctionOperator.AND }
      return and ? 'split' : 'memory'
   }
   /**
    * Ad hoc filters (vsAdhocFilter): the filters the viewer adds from a table column, a chart measure or a crosstab
    * cell (Filter in the menu, ComposerAdhocFilterService.addTableFilter / addChartFilter; the viewsheet needs a
    * selection container), as [filter, first tick, last tick, expected]. A string column gives a selection list
    * (selected by item), a number column a range slider on the worksheet table; a chart measure or a crosstab
    * cell gives a range slider on the component itself (source type VS_ASSEMBLY): its condition is on the
    * aggregate, a mirror over the chart's grouped table (VSAQuery.mergePostCondition, pushed with it) or the
    * crosstab's CrossTabFilter (in memory). Data of nullMeasures: GRP A (products 1-4: DEC 2.5, 2.5, 0.1,
    * -0.0001), B (6-14: 0, 1, 2.4999, 2.5001, -2.5, 100 and 3 NULL), C (15-25: NULL). Expected: the rows of the
    * table, the groups left in the chart, the groups and grand total of the crosstab (the total of the groups
    * left). Ticks are values of the slider (DEC and Sum by 2, Average and counts by 1); a range is inclusive at
    * both ends.
    */
   static final List<List<String>> ADHOC_RANGES = [
      ['table DEC', '-4', '-2', '(1) 10'],
      ['table DEC', '-2', '0', '(2) 4, 6'],
      ['table DEC', '0', '2', '(3) 3, 6, 7'],
      ['table DEC', '2', '4', '(4) 1, 2, 8, 9'],
      ['table DEC', '98', '100', '(1) 11'],
      ['table GRP', 'B', null, '(9) 6-14'],
      ['table GRP', 'C', null, '(11) 15-25'],
      ['chart Sum(DEC)', '4', '6', "'A'"],
      ['chart Sum(DEC)', '102', '104', "'B'"],
      ['chart Average(DEC)', '1', '2', "'A'"],
      ['chart Average(DEC)', '17', '18', "'B'"],
      // C has no DEC: its count is 0, its sum and average are NULL
      ['chart Count(DEC)', '0', '1', "'C'"],
      ['chart Count(DEC)', '5', '6', "'B'"],
      ['chart Count(PRODUCT_ID)', '4', '5', "'A'"],
      ['chart Count(PRODUCT_ID)', '9', '10', "'B'"],
      ['chart Count(PRODUCT_ID)', '10', '11', "'C'"],
      ['crosstab Sum(DEC)', '4', '6', "'A' 5.0999, total 5.0999"],
      ['crosstab Sum(DEC)', '102', '104', "'B' 103.5, total 103.5"],
      ['crosstab Average(DEC)', '1', '2', "'A' 1.274975, total 1.274975"],
      ['crosstab Average(DEC)', '17', '18', "'B' 17.25, total 17.25"],
   ]

   /**
    * Items of the ad hoc selection list on the VS column (selNull data): label -> expected rows. The blank item
    * stands for '' (product 6) and NULL (12-25); on Oracle '' is NULL.
    */
   static final Map<String, String> ADHOC_ITEMS = [
      '': '(15) 6, 12-25',
      'null': '(1) 10',
   ]

   def 'adhocFilter_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsAdhocFilter_' + db, 'adhocFilter_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []
      String name = 'vsAdhocFilter_' + db
      vt.asset_id = '1^128^__NULL__^' + name
      String id = null
      String v = null
      build(vt, 'pairNumbers1_' + db, 'decEq_' + db, name, (1..25).toList() - 5, { TableAssembly table ->
         ColumnSelection cols = table.getColumnSelection(false)
         String dec = ((ExpressionRef) ((ColumnRef) cols.getAttribute(1)).getDataRef()).getExpression()
         // the PRODUCT_ID column as the expressions of the pair tables write it
         String pid = (dec =~ /(?i)CASE WHEN (.+?) = 1 THEN/)[0][1]
         ExpressionRef grp = new ExpressionRef(null, 'GRP')
         grp.setExpression("CASE WHEN ${pid} <= 4 THEN 'A' WHEN ${pid} <= 14 THEN 'B' ELSE 'C' END")
         ColumnRef column = new ColumnRef(grp)
         column.setDataType(XSchema.STRING)
         cols.addAttribute(column)
         table.setColumnSelection(cols, false)
      }, null) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         id = cols.getAttribute(0).getAttribute()
         v = c.getAttribute()
         DataRef grp = cols.getAttributes().find { it.getAttribute() == 'GRP' }
         ChartVSAssembly chart = new ChartVSAssembly(vs, 'C' + t)
         chart.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
         VSChartDimensionRef dim = new VSChartDimensionRef((DataRef) grp.clone())
         dim.setGroupColumnValue(grp.getName())
         chart.getVSChartInfo().addXField(dim)
         [[v, 'Sum'], [v, 'Average'], [v, 'Count'], [id, 'Count']].each { m ->
            VSChartAggregateRef agg = new VSChartAggregateRef()
            agg.setColumnValue(m[0])
            agg.setFormulaValue(m[1])
            chart.getVSChartInfo().addYField(agg)
         }
         vs.addAssembly(chart)

         // one measure per crosstab: its first value cell is the measure
         ['Sum', 'Average'].each { formula ->
            CrosstabVSAssembly crosstab = new CrosstabVSAssembly(vs, 'X' + formula + t)
            crosstab.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSCrosstabInfo info = crosstab.getVSCrosstabInfo()
            info.setDesignRowHeaders([crosstabDim(grp)] as DataRef[])
            VSAggregateRef agg = new VSAggregateRef()
            agg.setColumnValue(v)
            agg.setFormulaValue(formula)
            info.setDesignAggregates([agg] as DataRef[])
            info.setRowTotalVisibleValue('true')
            info.setColTotalVisibleValue('true')
            vs.addAssembly(crosstab)
         }

         if(t == 'P') {
            CurrentSelectionVSAssembly container = new CurrentSelectionVSAssembly(vs, 'SC')
            CurrentSelectionVSAssemblyInfo info = (CurrentSelectionVSAssemblyInfo) container.getVSAssemblyInfo()
            info.setAdhocEnabledValue(true)
            info.setShowCurrentSelectionValue(true)
            vs.addAssembly(container)
         }
      }

      // add the filters as the viewer does, then save the viewsheet with them: each range opens it again
      Map<String, String> filters = addAdhocFilters(vt, id, v)
      lines << 'filters: ' + filters.collect { k, n ->
         def a = sandbox(vt).getViewsheet().getAssembly(n)
         k + ' = ' + a.getClass().getSimpleName() + ' on ' + a.getTableName() +
            (a instanceof TimeSliderVSAssembly && a.getSourceType() == SourceInfo.VS_ASSEMBLY ? ' (VS_ASSEMBLY)' : '')
      }.sort().join(', ')

      ADHOC_RANGES.each { List<String> r ->
         String key = r[0]
         String label = r[2] == null ? r[1] : r[1] + '..' + r[2]
         String kind = key.split(' ')[0]
         List<String> got = ['P', 'M'].collect { t ->
            open(vt)
            ViewsheetSandbox box = sandbox(vt)
            String filter = filters[key + ' ' + t]

            try {
               String why = null

               if(r[2] == null) {
                  SelectionValue item = items(box, filter).values().find { it.getLabel() == r[1] }
                  why = item == null ? 'no item ' + r[1] : null

                  if(item != null) {
                     select(vt, filter, item)
                  }
               }
               else {
                  why = slide(vt, box, filter, r[1], r[2], true)
               }

               if(why != null) {
                  return 'no range (' + why + ')'
               }

               box = sandbox(vt)
               String comp = kind == 'table' ? 'T' + t : kind == 'chart' ? 'C' + t :
                  'X' + key.split(' ')[1].replaceAll(/\(.*/, '') + t
               return kind == 'table' ? ids(box.getVSTableLens(comp, false)) :
                  kind == 'chart' ? chartGroups((DataSet) box.getData(comp)) :
                  xtabPoints(box.getVSTableLens(comp, false))
            }
            catch(Exception ex) {
               return error(ex)
            }
         }

         ViewsheetSandbox box = sandbox(vt)
         String path = kind == 'table' ? plan(box, 'P') : kind == 'chart' ? chartPath(box, 'CP') :
            crosstabPath(box, 'X' + key.split(' ')[1].replaceAll(/\(.*/, '') + 'P')
         lines << judge(String.format('%-24s %-9s %-7s', key, label, path), 'adhoc:' + key + ' ' + label + '_' + db,
                        got[0], got[1], r[3], problems)
         CurrentSelectionVSAssembly container = (CurrentSelectionVSAssembly) box.getViewsheet().getAssembly('SC')
         // the current selections the container shows (the selections out of it), the ones that are set
         String[] values = container.getContainerInfo().getOutSelectionValues()
         lines << '        container: ' + (0..<values.length).findAll { values[it] != '(none)' }.collect { i ->
            container.getOutSelectionTitles()[i] + ' = ' + values[i]
         }.join(' | ')
      }

      // a string column: the filter is a selection list; its blank item ('' and NULL, #82640) and the text 'null'
      // (#82639), with what the container shows for them
      String vsName = 'vsAdhocFilterVs_' + db
      vt.asset_id = '1^128^__NULL__^' + vsName
      build(vt, 'pairStrings1_' + db, 'vsEq_' + db, vsName, null) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
         if(t == 'P') {
            CurrentSelectionVSAssembly container = new CurrentSelectionVSAssembly(vs, 'SC')
            CurrentSelectionVSAssemblyInfo info = (CurrentSelectionVSAssemblyInfo) container.getVSAssemblyInfo()
            info.setAdhocEnabledValue(true)
            info.setShowCurrentSelectionValue(true)
            vs.addAssembly(container)
         }
      }
      Map<String, String> lists = addColumnFilters(vt, 1)
      lines << 'filters: table VS = ' + ['P', 'M'].collect { t ->
         def a = sandbox(vt).getViewsheet().getAssembly(lists[t])
         a.getClass().getSimpleName() + ' on ' + a.getTableName()
      }.join(', ')
      ADHOC_ITEMS.each { String label, String expected ->
         List<String> shown = []
         List<String> got = ['P', 'M'].collect { t ->
            open(vt)
            ViewsheetSandbox box = sandbox(vt)
            SelectionValue item = items(box, lists[t]).values().find { it.getLabel() == label }

            if(item == null) {
               return 'no item'
            }

            select(vt, lists[t], item)
            box = sandbox(vt)
            CurrentSelectionVSAssembly container = (CurrentSelectionVSAssembly) box.getViewsheet().getAssembly('SC')
            String[] values = container.getContainerInfo().getOutSelectionValues()
            shown << t + ' ' + (0..<values.length).findAll { values[it] != '(none)' }.collect { "'" + values[it] + "'" }
               .join(', ')
            return idsOrError(box, 'T' + t)
         }
         lines << judge(String.format('%-24s %-9s %-7s', 'table VS', "'" + label + "'", plan(sandbox(vt), 'P')),
                        'adhoc:table VS ' + label + '_' + db, got[0], got[1], expected, problems)
         lines << '        container: ' + shown.join(' | ')
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['adhoc:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Add the ad hoc filters of adhocFilter_#db to the open viewsheet through ComposerAdhocFilterService (not a bean
    * of the test context: built with the context's services; GroupingService is only used to move a filter), and
    * save the viewsheet with them.
    * @return filter key ("table DEC P", "chart Sum(DEC) M", "crosstab Average(DEC) P", ...) -> assembly name
    */
   private static Map<String, String> addAdhocFilters(ViewsheetTest vt, String id, String v) {
      open(vt)
      RuntimeViewsheet rvs = vt.viewsheetResource.getRuntimeViewsheet(vt.principal)
      ComposerAdhocFilterService service = adhocService()
      CommandDispatcher dispatcher = MessageTestUtils.createNoOpCommandDispatcher(vt.principal)
      Viewsheet vs = rvs.getViewsheet()
      Map<String, String> filters = [:]
      def added = { String key, Closure call ->
         Set<String> before = vs.getAssemblies()*.getName() as Set
         call()
         List<String> created = vs.getAssemblies()*.getName().findAll { !before.contains(it) }
         assert created.size() == 1: key + ': created ' + created
         filters[key] = created[0]
      }

      ['P', 'M'].each { t ->
         // the table's columns: PRODUCT_ID, DEC, GRP
         [[1, 'DEC'], [2, 'GRP']].each { col ->
            added('table ' + col[1] + ' ' + t) {
               FilterTableEvent event = new FilterTableEvent()
               event.setName('T' + t)
               event.setCol(col[0])
               event.setRow(0)
               service.addTableFilter(rvs.getID(), event, vt.principal, LINK_URI, dispatcher)
            }
         }

         ['Sum(' + v + ')', 'Average(' + v + ')', 'Count(' + v + ')', 'Count(' + id + ')'].each { measure ->
            // the key names PRODUCT_ID as written (lower case on MySQL, PostgreSQL, SQL Server, Informix)
            added('chart ' + measure.replace('(' + id + ')', '(PRODUCT_ID)') + ' ' + t) {
               FilterChartEvent event = new FilterChartEvent()
               event.setName('C' + t)
               event.setColumnName(measure)
               service.addChartFilter(rvs.getID(), event, vt.principal, LINK_URI, dispatcher)
            }
         }

         ['Sum', 'Average'].each { formula ->
            added('crosstab ' + formula + '(' + v + ') ' + t) {
               FilterTableEvent event = new FilterTableEvent()
               event.setName('X' + formula + t)
               event.setCol(1)
               event.setRow(1)
               service.addTableFilter(rvs.getID(), event, vt.principal, LINK_URI, dispatcher)
            }
         }
      }

      AssetUtil.getAssetRepository(false).setSheet(AssetEntry.createAssetEntry(vt.asset_id + ORG),
                                                   (Viewsheet) vs.clone(), vt.principal, true)
      return filters
   }

   /**
    * ComposerAdhocFilterService, which is not a bean of the test context: built with the context's services
    * (GroupingService is only used to move a filter)
    */
   private static ComposerAdhocFilterService adhocService() {
      ConfigurationContext ctx = ConfigurationContext.getContext()
      return new ComposerAdhocFilterService(ctx.getSpringBean(ViewsheetService), ctx.getSpringBean(CoreLifecycleService),
                                            new VSTableService(null), null)
   }

   /**
    * Add the ad hoc filter of column col of the tables TP and TM of the open viewsheet (as the viewer's Filter on a
    * table header) and save the viewsheet with them.
    * @return "P" / "M" -> the filter's name
    */
   private static Map<String, String> addColumnFilters(ViewsheetTest vt, int col) {
      open(vt)
      RuntimeViewsheet rvs = vt.viewsheetResource.getRuntimeViewsheet(vt.principal)
      ComposerAdhocFilterService service = adhocService()
      CommandDispatcher dispatcher = MessageTestUtils.createNoOpCommandDispatcher(vt.principal)
      Viewsheet vs = rvs.getViewsheet()
      Map<String, String> filters = [:]

      ['P', 'M'].each { t ->
         Set<String> before = vs.getAssemblies()*.getName() as Set
         FilterTableEvent event = new FilterTableEvent()
         event.setName('T' + t)
         event.setCol(col)
         event.setRow(0)
         service.addTableFilter(rvs.getID(), event, vt.principal, LINK_URI, dispatcher)
         List<String> created = vs.getAssemblies()*.getName().findAll { !before.contains(it) }
         assert created.size() == 1: 'column ' + col + ' of T' + t + ': created ' + created
         filters[t] = created[0]
      }

      AssetUtil.getAssetRepository(false).setSheet(AssetEntry.createAssetEntry(vt.asset_id + ORG),
                                                   (Viewsheet) vs.clone(), vt.principal, true)
      return filters
   }

   /** the link URI the services get (as the viewer's) */
   private static final String LINK_URI = 'http://localhost:8080/sree'

   /**
    * the groups of a chart (its first column), sorted
    */
   private static String chartGroups(DataSet data) {
      return (0..<data.getRowCount()).collect { pointKey(data.getData(0, it)) }.sort().join(', ')
   }

   /**
    * Association of two selection lists on one worksheet table (vsAssoc): set -> [sheet, table]. The table gets the
    * SQL expression column GRP: A = products 1, 2; B = 3; C = 4; D = 6; E = 12-25; F = the others, so that the
    * variants of the VS data (abc 1, 2; ABC 3; 'abc ' 4; '' 6; NULL 12-25) are in groups of their own. The lists V
    * (the set's column) and G (GRP) are on P and on M. The associated values are computed in Java from a distinct
    * table of both columns (RealtimeTableMetaData, read pushed for P), the rows of the table by the database rules
    * (P) or in memory (M); the items a list marks compatible must be the values in the rows left.
    */
   static final Map<String, List<String>> ASSOC_SETS = [
      'vs': ['pairStrings1_', 'vsEq_'],
      'dec': ['pairNumbers1_', 'decEq_'],
   ]

   def 'assoc_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsAssocVs_' + db, 'assoc_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      ASSOC_SETS.each { String set, List<String> spec ->
         String name = 'vsAssoc' + set.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         String vcol = null
         build(vt, spec[0] + db, spec[1] + db, name, null, { TableAssembly table ->
            ColumnSelection cols = table.getColumnSelection(false)
            String expr = ((ExpressionRef) ((ColumnRef) cols.getAttribute(1)).getDataRef()).getExpression()
            // the PRODUCT_ID column as the expressions of the pair tables write it
            String pid = (expr =~ /(?i)CASE WHEN (.+?) = 1 THEN/)[0][1]
            ExpressionRef grp = new ExpressionRef(null, 'GRP')
            grp.setExpression("CASE WHEN ${pid} <= 2 THEN 'A' WHEN ${pid} = 3 THEN 'B' WHEN ${pid} = 4 THEN 'C' " +
                              "WHEN ${pid} = 6 THEN 'D' WHEN ${pid} >= 12 THEN 'E' ELSE 'F' END")
            ColumnRef column = new ColumnRef(grp)
            column.setDataType(XSchema.STRING)
            cols.addAttribute(column)
            table.setColumnSelection(cols, false)
         }, null) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            vcol = c.getAttribute()
            addList(vs, 'V' + t, t, c)
            addList(vs, 'G' + t, t, cols.getAttributes().find { it.getAttribute() == 'GRP' })
         }

         // select each item of V, then of G, and read the other list
         [['V', 'G', vcol, 'GRP'], ['G', 'V', 'GRP', vcol]].each { List<String> pair ->
            String from = pair[0]
            String to = pair[1]
            ['P', 'M'].each { t ->
               open(vt)
               List<String> keys = items(sandbox(vt), from + t).keySet() as List<String>
               lines << set + ' ' + from + t + ' items: ' + keys.join(', ')

               keys.each { String key ->
                  open(vt)
                  ViewsheetSandbox box = sandbox(vt)
                  select(vt, from + t, items(box, from + t)[key])
                  box = sandbox(vt)
                  String states = items(box, to + t).findAll { k, v ->
                     (v.getState() & SelectionValue.STATE_COMPATIBLE) != 0
                  }.keySet().sort().join(', ')
                  String rows = rowValues(box.getVSTableLens('T' + t, false), pair[3])
                  lines << judge(String.format('%-4s %s%-2s %-24s %-7s', set, from, t, key, plan(box, t)),
                                 'assoc:' + set + ' ' + from + t + ' ' + key + '_' + db, states, rows, null,
                                 problems, 'compatible items', 'values in the rows')
               }
            }
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['assoc:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * the distinct values of column name in the rows of a table, as show() names list items ('' and NULL are the
    * item of NULL values, a value is written as the list writes it, Tool.getDataString), sorted
    */
   private static String rowValues(TableLens lens, String name) {
      int col = (0..<lens.getColCount()).find { lens.getObject(0, it) == name }
      Set<String> values = new TreeSet<>()

      for(int r = lens.getHeaderRowCount(); lens.moreRows(r); r++) {
         Object v = lens.getObject(r, col)
         values << (v == null || v == '' ? 'null' : "'" + Tool.getDataString(v) + "'")
      }

      return values.join(', ')
   }

   /**
    * Drill down on points (vsDrill), as the viewer's Drill Down on a selection (VSChartDrillActionService /
    * CrosstabDrillActionService -> VSDrillHandler.processDrillAction): the point's condition becomes a drill filter
    * (BaseDrillHandler, points of one field joined with OR, a named group as its members on the column) that
    * VSAQuery.applySharedCondition adds with AND to the pre conditions of every component on the same worksheet
    * table; the drilled component and the others on that table go to the next level (Year -> QuarterOfYear; a
    * string dimension has none and keeps its level). Drill up removes the filter. Set -> [sheet, table, drills as
    * [component, points (UP: then drill up), expected "chart ... | crosstab ... | table ..."]]. ts: a chart and a
    * crosstab of Count(PRODUCT_ID) by Year(TS) and a table; vs: the named group chart of brush (G = abc, '';
    * H = ABC, abd) and a table.
    */
   static final Map<String, List> DRILLS = [
      'ts': ['pairDates1_', 'tsEq_', [
         ['chart', ['2020'], 'chart 1|8 | crosstab 1st|8 | table (8) 1-6, 10, 11'],
         ['chart', ['null'], 'chart null|14 | crosstab |14 | table (14) 12-25'],
         ['chart', ['2019', '2020'], 'chart 1|8, 4|1 | crosstab 1st|8 / 4th|1 | table (9) 1-7, 10, 11'],
         ['chart', ['2020', 'UP'], 'chart 1999-01-01 00:00|1, 2019-01-01 00:00|1, 2020-01-01 00:00|8, ' +
            '2021-01-01 00:00|1, null|14 | crosstab |14 / 1999|1 / 2019|1 / 2020|8 / 2021|1 | table (25) 1-25'],
         ['crosstab', ['2020'], 'chart 1|8 | crosstab 1st|8 | table (8) 1-6, 10, 11'],
         ['crosstab', ['null'], 'chart null|14 | crosstab |14 | table (14) 12-25'],
      ]],
      'vs': ['pairStrings1_', 'vsEq_', [
         ['chart', ["'G'"], 'chart G|17 | table (17) 1, 2, 6, 12-25'],
         ['chart', ["'H'"], 'chart H|2 | table (2) 3, 11'],
         ['chart', ["'G'", "'H'"], 'chart G|17, H|2 | table (19) 1-3, 6, 11-25'],
         ['chart', ["'a_c'"], 'chart a_c|1 | table (1) 8'],
      ]],
   ]

   def 'drill_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsDrillTs_' + db, 'drill_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      DRILLS.each { String set, List spec ->
         String name = 'vsDrill' + set.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name, null) { Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            String id = cols.getAttribute(0).getName()
            ChartVSAssembly chart = new ChartVSAssembly(vs, 'C' + t)
            chart.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
            VSChartDimensionRef dim = new VSChartDimensionRef((DataRef) c.clone())
            dim.setGroupColumnValue(c.getName())

            if(set == 'ts') {
               dim.setDateLevelValue(XConstants.YEAR_DATE_GROUP + '')
            }
            else {
               BRUSH_CHARTS['vs named group'][2](dim, id)
            }

            chart.getVSChartInfo().addXField(dim)
            VSChartAggregateRef agg = new VSChartAggregateRef()
            agg.setColumnValue(id)
            agg.setFormulaValue('Count')
            chart.getVSChartInfo().addYField(agg)
            vs.addAssembly(chart)

            if(set == 'ts') {
               CrosstabVSAssembly crosstab = new CrosstabVSAssembly(vs, 'X' + t)
               crosstab.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
               VSDimensionRef row = crosstabDim(c)
               row.setDateLevelValue(XConstants.YEAR_DATE_GROUP + '')
               crosstab.getVSCrosstabInfo().setDesignRowHeaders([row] as DataRef[])
               VSAggregateRef count = new VSAggregateRef()
               count.setColumnValue(id)
               count.setFormulaValue('Count')
               crosstab.getVSCrosstabInfo().setDesignAggregates([count] as DataRef[])
               vs.addAssembly(crosstab)
            }
         }

         spec[2].each { List d ->
            String label = d[0] + ' ' + (d[1] as List<String>).join(' + ')
            String path = null
            String after = null
            List<String> got = ['P', 'M'].collect { t ->
               open(vt)

               try {
                  String why = d[0] == 'chart' ? drillChart(vt, t, d[1] - 'UP', false) :
                     drillCrosstab(vt, t, d[1][0])

                  if(why == null && d[1].contains('UP')) {
                     why = drillChart(vt, t, null, true)
                  }

                  if(why != null) {
                     return why
                  }

                  ViewsheetSandbox box = sandbox(vt)

                  if(t == 'P') {
                     path = chartPath(box, 'CP')
                  }
                  else {
                     after = ((ChartVSAssembly) box.getViewsheet().getAssembly('CM')).getVSChartInfo().getXField(0)
                        ?.getFullName() + ', drill filter ' + conditionDetail(((DrillFilterVSAssembly) box.getViewsheet()
                        .getAssembly(d[0] == 'chart' ? 'CM' : 'XM')).getAllDrillFilterConditions())
                  }

                  return 'chart ' + chartRows((DataSet) box.getData('C' + t)) +
                     (set == 'ts' ? ' | crosstab ' + xtabRows(box.getVSTableLens('X' + t, false)) : '') +
                     ' | table ' + idsOrError(box, 'T' + t)
               }
               catch(Exception ex) {
                  return error(ex)
               }
            }

            lines << judge(String.format('%-3s %-26s %-7s', set, label, path), 'drill:' + set + ' ' + label + '_' + db,
                           got[0], got[1], d[2], problems)
            lines << '        M after: ' + after
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['drill:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * VSDrillHandler with the chart and crosstab drill handlers, for the open viewsheet of vt. They are not beans of
    * the test context: built with its services and RuntimeViewsheetRef (set to the viewsheet); VSBindingService
    * only builds the binding model sent to the viewer (a stub here).
    */
   private static VSDrillHandler drillHandler(ViewsheetTest vt) {
      ConfigurationContext ctx = ConfigurationContext.getContext()
      RuntimeViewsheetRef ref = ctx.getSpringBean(RuntimeViewsheetRef)
      ref.setRuntimeId(vt.viewsheetResource.getRuntimeViewsheet(vt.principal).getID())
      ViewsheetService engine = ctx.getSpringBean(ViewsheetService)
      CoreLifecycleService lifecycle = ctx.getSpringBean(CoreLifecycleService)
      return new VSDrillHandler([new VSChartDrillHandler(null, engine, ref),
                                 new CrosstabDrillHandler(engine, lifecycle, ref)] as List<DrillHandler>, engine,
                                lifecycle, Mockito.mock(VSBindingService, Mockito.withSettings().stubOnly()))
   }

   /**
    * Drill down on the points of the chart C&lt;t&gt; (their pointKey() starts with points), selected together as a
    * click with Ctrl does, or (up) drill up its first field (VSChartDrillActionService.drillAction).
    * @return null, or why it cannot drill
    */
   private static String drillChart(ViewsheetTest vt, String t, List<String> points, boolean up) {
      ViewsheetSandbox box = sandbox(vt)
      ChartVSAssembly chart = (ChartVSAssembly) box.getViewsheet().getAssembly('C' + t)
      DataSet data = (DataSet) box.getData('C' + t)
      List<String> keys = (0..<data.getRowCount()).collect { pointKey(data.getData(0, it)) }
      String measure = chart.getVSChartInfo().getYField(0).getFullName()
      List<Integer> rows = up ? [0] : points.collect { p -> keys.findIndexOf { it.startsWith(p) } }

      if(rows.contains(-1)) {
         return 'no point ' + points + ' in ' + keys
      }

      box.getVGraphPair('C' + t, true)
      ChartDrillFilterAction action = new ChartDrillFilterAction()
      action.setSelected(rows.collect { measure + '^INDEX:' + it }.join('``'))
      action.setRangeSelection(false)
      action.setFields([chart.getVSChartInfo().getXField(0).getFullName()]).setAssemblyName('C' + t).setDrillUp(up)
      drillHandler(vt).processDrillAction(vt.viewsheetResource.getRuntimeViewsheet(vt.principal).getID(), action,
                                          MessageTestUtils.createNoOpCommandDispatcher(vt.principal), LINK_URI,
                                          vt.principal)
      chart.getVSChartInfo().clearRuntime()
      box.resetAll(new ChangedAssemblyList())
      return null
   }

   /**
    * Drill down on the row header cell of the crosstab X&lt;t&gt; whose text starts with point ("null": the blank
    * header of the NULL group), as CrosstabDrillActionService does.
    * @return null, or why it cannot drill
    */
   private static String drillCrosstab(ViewsheetTest vt, String t, String point) {
      ViewsheetSandbox box = sandbox(vt)
      TableLens lens = box.getVSTableLens('X' + t, false)
      lens.moreRows(Integer.MAX_VALUE)
      Integer row = (lens.getHeaderRowCount()..<lens.getRowCount()).find { r ->
         Object o = lens.getObject(r, 0)
         point == 'null' ? o == null || o == '' : String.valueOf(o).startsWith(point)
      }

      if(row == null) {
         return 'no row ' + point
      }

      String field = ((CrosstabVSAssembly) box.getViewsheet().getAssembly('X' + t)).getVSCrosstabInfo()
         .getRuntimeRowHeaders()[0].getFullName()
      CrosstabDrillFilterAction.DrillCellInfo cell = new CrosstabDrillFilterAction.DrillCellInfo()
      cell.setRow(row).setCol(0).setField(field).setDirection(ChartConstants.DRILL_DIRECTION_Y)
      CrosstabDrillFilterAction action = new CrosstabDrillFilterAction()
      action.setCellInfos([cell]).setFields([field]).setDrillUp(false).setAssemblyName('X' + t)
      drillHandler(vt).processDrillAction(vt.viewsheetResource.getRuntimeViewsheet(vt.principal).getID(), action,
                                          MessageTestUtils.createNoOpCommandDispatcher(vt.principal), LINK_URI,
                                          vt.principal)
      box.resetAll(new ChangedAssemblyList())
      return null
   }

   /**
    * the data rows of a crosstab (without its header row), cells joined by "|", rows by " / "
    */
   private static String xtabRows(TableLens lens) {
      lens.moreRows(Integer.MAX_VALUE)
      return (lens.getHeaderRowCount()..<lens.getRowCount()).collect { r ->
         (0..<lens.getColCount()).collect { c -> Object o = lens.getObject(r, c); o == null ? '' : exact(o) }.join('|')
      }.join(' / ')
   }

   /**
    * Freehand (calc) tables (vsCalc): layout -> [set of ASSOC_SETS (data with GRP), columns, cells as [row, col,
    * binding], expected cells (rows in any order after the header row)]. A binding is "group:&lt;column&gt;" (row group g1, or g2 nested in g1 when
    * written "group:&lt;column&gt;:g1"), "colgroup:&lt;column&gt;" (horizontal, on the root), or
    * "sum:&lt;formula&gt;:&lt;column&gt;[:&lt;row group&gt;[:&lt;col group&gt;]]"; the column "id" is PRODUCT_ID, "v" the set's
    * column. Each layout runs on P and on M, on the quick path (the layout as temp crosstabs, CalcTableVSAQuery
    * .createCrosstabAssemblies, pushed with their GROUP BY on P) and on the script path (a constant formula cell in
    * the header row: the rows are read and the whole table is computed in memory); the two paths of one side must
    * give the same cells in the same order ("calc:"), and their rows must be the expected ones ("calcrows:", the data
    * rows sorted). The path is checked through createCrosstabAssemblies (calcPath).
    * The data (ASSOC_SETS): VS abc 1, 2; ABC 3; 'abc ' 4; ' abc' 5; '' 6 (NULL on Oracle); a%c 7; a_c 8;
    * O'Brien 9; 'null' 10; abd 11; NULL 12-25; GRP A = 1, 2; B = 3; C = 4; D = 6; E = 12-25; F = the others.
    */
   static final Map<String, List> CALCS = [
      // the blank group is '' and NULL (6, 12-25); the groups by the exact value
      'vs count': ['vs', 2, [[1, 0, 'group:v'], [1, 1, 'sum:Count:id:g1']],
         "| / |15 /  abc|1 / a%c|1 / a_c|1 / abc|2 / ABC|1 / abc |1 / abd|1 / null|1 / O'Brien|1"],
      'grp > vs count': ['vs', 3, [[1, 0, 'group:GRP'], [1, 1, 'group:v:g1'], [1, 2, 'sum:Count:id:g2']],
         "|| / A|abc|2 / B|ABC|1 / C|abc |1 / D||1 / E||14 / F| abc|1 / F|a%c|1 / F|a_c|1 / F|abd|1 / F|null|1 / " +
         "F|O'Brien|1"],
      'vs by grp count': ['vs', 2, [[0, 1, 'colgroup:GRP'], [1, 0, 'group:v'], [1, 1, 'sum:Count:id:g1:g3']],
         "|A|B|C|D|E|F / ||||1|14| /  abc||||||1 / a%c||||||1 / a_c||||||1 / abc|2||||| / ABC||1|||| / " +
         "abc |||1||| / abd||||||1 / null||||||1 / O'Brien||||||1"],
      // DEC by GRP: A = 2.5, 2.5; B = 0.1; C = -0.0001; D = 0; E = NULL; F = 12345678.9999, 1, 2.4999, 2.5001,
      // -2.5, 100 (products 5, 7-11)
      'grp dec': ['dec', 3, [[1, 0, 'group:GRP'], [1, 1, 'sum:Sum:v:g1'], [1, 2, 'sum:Average:v:g1']],
                  '|| / A|5|2.5 / B|0.1|0.1 / C|-0.0001|-0.0001 / D|0|0 / E|| / F|12345782.4999|2057630.41665'],
   ]

   def 'calc_#db' () {
      ViewsheetTest vt = viewsheetTest('1^128^__NULL__^vsCalcVs_' + db, 'calc_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      ASSOC_SETS.each { String set, List<String> spec ->
         Map<String, List> layouts = CALCS.findAll { it.value[0] == set }
         String name = 'vsCalc' + set.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         build(vt, spec[0] + db, spec[1] + db, name, null, { TableAssembly table -> addGroupColumn(table) }, null) {
            Viewsheet vs, String t, DataRef c, ColumnSelection cols ->
            String id = cols.getAttribute(0).getName()
            layouts.eachWithIndex { e, n ->
               [false, true].each { script ->
                  CalcTableVSAssembly calc = new CalcTableVSAssembly(vs, 'K' + n + (script ? 'S' : 'Q') + t)
                  calc.setSourceInfo(new SourceInfo(SourceInfo.ASSET, null, t))
                  TableLayout layout = calc.getTableLayout()
                  layout.setColCount(e.value[1] + 1)
                  e.value[2].each { cell ->
                     layout.setCellBinding(cell[0], cell[1], calcBinding(cell[2], id, c.getName()))
                  }

                  if(script) {
                     // a constant in the header row: forces the script path, no other cell depends on it
                     layout.setCellBinding(0, e.value[1], new TableCellBinding(CellBinding.BIND_FORMULA, '1'))
                  }

                  vs.addAssembly(calc)
               }
            }
         }

         open(vt)
         ViewsheetSandbox box = sandbox(vt)
         layouts.eachWithIndex { e, n ->
            ['P', 'M'].each { t ->
               // the table without a formula cell must run on the quick path, the other on the script path
               List<String> paths = ['Q', 'S'].collect { path -> calcPath(box, 'K' + n + path + t) }

               if(!paths[0].startsWith('quick') || paths[1] != 'script') {
                  problems << e.key + ' ' + t + ': paths ' + paths + ', expected quick and script'
               }

               List<String> got = ['Q', 'S'].collect { path ->
                  try {
                     return calcCells(box.getVSTableLens('K' + n + path + t, false))
                  }
                  catch(Exception ex) {
                     return error(ex)
                  }
               }
               lines << judge(String.format('%-16s %s %s', e.key, t, paths[0]), 'calc:' + e.key + ' ' + t + '_' + db,
                              got[0], got[1], null, problems, 'quick path', 'script path')
               lines << judge(String.format('%-16s %s rows', e.key, t), 'calcrows:' + e.key + ' ' + t + '_' + db,
                              sortedRows(got[0]), sortedRows(got[1]), sortedRows(e.value[3]), problems,
                              'quick path', 'script path')
            }
         }
      }

      File summary = vt.createExportFileByCase('summary', null, '.txt')
      summary.text = lines.join('\n') + '\n'
      println lines.join('\n')
      unjudged(db, ['calc:', 'calcrows:'], problems)
      problems.each { println 'PROBLEM ' + it }

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   /**
    * Add the SQL expression column GRP of ASSOC_SETS to a pair table: A = products 1, 2; B = 3; C = 4; D = 6;
    * E = 12-25; F = the others.
    */
   private static void addGroupColumn(TableAssembly table) {
      ColumnSelection cols = table.getColumnSelection(false)
      String expr = ((ExpressionRef) ((ColumnRef) cols.getAttribute(1)).getDataRef()).getExpression()
      // the PRODUCT_ID column as the expressions of the pair tables write it
      String pid = (expr =~ /(?i)CASE WHEN (.+?) = 1 THEN/)[0][1]
      ExpressionRef grp = new ExpressionRef(null, 'GRP')
      grp.setExpression("CASE WHEN ${pid} <= 2 THEN 'A' WHEN ${pid} = 3 THEN 'B' WHEN ${pid} = 4 THEN 'C' " +
                        "WHEN ${pid} = 6 THEN 'D' WHEN ${pid} >= 12 THEN 'E' ELSE 'F' END")
      ColumnRef column = new ColumnRef(grp)
      column.setDataType(XSchema.STRING)
      cols.addAttribute(column)
      table.setColumnSelection(cols, false)
   }

   /**
    * a cell binding of CALCS (written as the layout converter writes it, CalcTableVSAQueryPathAgreementTest)
    */
   private static TableCellBinding calcBinding(String text, String id, String v) {
      List<String> parts = text.split(':') as List<String>
      Closure<String> column = { String c -> c == 'id' ? id : c == 'v' ? v : c }

      if(parts[0] == 'group') {
         TableCellBinding b = TableCellBinding.getGroupBinding(column(parts[1]))
         b.setCellName(parts.size() > 2 ? 'g2' : 'g1')

         if(parts.size() > 2) {
            b.setRowGroup(parts[2])
         }

         return b
      }

      if(parts[0] == 'colgroup') {
         TableCellBinding b = TableCellBinding.getGroupBinding(column(parts[1]))
         b.setCellName('g3')
         b.setExpansion(TableCellBinding.EXPAND_H)
         b.setColGroup(CalcTableLens.ROOT_GROUP)
         return b
      }

      TableCellBinding b = new TableCellBinding(CellBinding.BIND_COLUMN, column(parts[2]))
      b.setBType(CellBinding.SUMMARY)
      b.setFormula(parts[1])
      b.setRowGroup(parts[3])

      if(parts.size() > 4) {
         b.setColGroup(parts[4])
      }

      return b
   }

   /**
    * The path a calc table runs on, as CalcTableVSAQuery.getTableLens decides it: "quick (&lt;crosstab paths&gt;)"
    * when the layout converts to temp crosstabs (createCrosstabAssemblies, the path of each as crosstabPath gives
    * it), otherwise "script". The temp crosstabs are removed again.
    */
   private static String calcPath(ViewsheetSandbox box, String name) {
      CalcTableVSAQuery query = new CalcTableVSAQuery(box, name, false)
      Method next = CalcTableVSAQuery.getDeclaredMethod('nextInvocationId')
      Method create = CalcTableVSAQuery.getDeclaredMethod('createCrosstabAssemblies', CalcTableVSAssembly, List,
                                                          AtomicInteger, long)
      Method remove = CalcTableVSAQuery.getDeclaredMethod('removeTempAssembly', String, long)
      [next, create, remove]*.setAccessible(true)
      long id = (long) next.invoke(null)
      CalcTableVSAssembly copy = (CalcTableVSAssembly) box.getViewsheet().getAssembly(name).clone()

      try {
         List<CrosstabVSAssembly> crosstabs = (List<CrosstabVSAssembly>) create.invoke(query, copy, [], new AtomicInteger(), id)
         return crosstabs ? 'quick (' + crosstabs.collect { crosstabPath(box, it.getName()) }.join(', ') + ')' :
            'script'
      }
      catch(InvocationTargetException ex) {
         return 'script (' + ex.getCause().getClass().getSimpleName() + ')'
      }
      finally {
         remove.invoke(query, name, id)
      }
   }

   /**
    * cells as calcCells() writes them with the rows after the header row sorted
    */
   private static String sortedRows(String cells) {
      List<String> rows = cells.split(' / ') as List<String>
      return ([rows[0]] + rows.drop(1).sort()).join(' / ')
   }

   /**
    * the cells of a calc table without its last column (empty on the quick path, the constant formula cell on the
    * script path), cells joined by "|", rows by " / " (numbers exact, null empty)
    */
   private static String calcCells(TableLens lens) {
      lens.moreRows(Integer.MAX_VALUE)
      return (0..<lens.getRowCount()).collect { r ->
         (0..<lens.getColCount() - 1).collect { c ->
            Object o = lens.getObject(r, c)
            o == null ? '' : exact(o)
         }.join('|')
      }.join(' / ')
   }
}
