package inetsoft.test.viewsheet.cases

import inetsoft.report.TableLens
import inetsoft.report.composition.ChangedAssemblyList
import inetsoft.report.composition.RuntimeViewsheet
import inetsoft.report.composition.execution.AssetQuery
import inetsoft.report.composition.execution.AssetQuerySandbox
import inetsoft.report.composition.execution.ViewsheetSandbox
import inetsoft.test.ConfigurationContextInitializer
import inetsoft.test.IntegrationTestConfiguration
import inetsoft.test.SreeHome
import inetsoft.test.SreeProperty
import inetsoft.test.core.DatatestBaseConfiguration
import inetsoft.test.core.DatatestSpringDuplicateFixConfiguration
import inetsoft.test.modules.ViewsheetTest
import inetsoft.test.worksheet.cases.WSPair_Spec
import inetsoft.uql.ColumnSelection
import inetsoft.uql.ConditionItem
import inetsoft.uql.ConditionList
import inetsoft.uql.XCondition
import inetsoft.uql.asset.AssetCondition
import inetsoft.util.Tool
import inetsoft.uql.asset.AssetContent
import inetsoft.uql.asset.AssetEntry
import inetsoft.uql.asset.MirrorTableAssembly
import inetsoft.uql.asset.SourceInfo
import inetsoft.uql.asset.TableAssembly
import inetsoft.uql.asset.Worksheet
import inetsoft.uql.asset.internal.AssetUtil
import inetsoft.uql.erm.DataRef
import inetsoft.uql.viewsheet.AssociatedSelectionVSAssembly
import inetsoft.uql.viewsheet.CalendarVSAssembly
import inetsoft.uql.viewsheet.internal.CalendarVSAssemblyInfo
import inetsoft.uql.viewsheet.SelectionListVSAssembly
import inetsoft.uql.viewsheet.SelectionTreeVSAssembly
import inetsoft.uql.viewsheet.SelectionValue
import inetsoft.uql.viewsheet.SingleTimeInfo
import inetsoft.uql.viewsheet.TimeInfo
import inetsoft.uql.viewsheet.TimeSliderVSAssembly
import inetsoft.uql.viewsheet.TableVSAssembly
import inetsoft.uql.viewsheet.Viewsheet
import inetsoft.uql.viewsheet.internal.VSUtil
import inetsoft.web.viewsheet.event.ApplySelectionListEvent
import inetsoft.web.viewsheet.event.calendar.ImmutableCalendarSelectionEvent
import org.springframework.test.context.ContextConfiguration
import spock.lang.Specification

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
      allow("#82639: the item of the text 'null' selects with \"is null\": the NULL rows (and '' in " +
            "memory) instead of product 10", all, ["'null'"])
      allow("#82640: the list shows '' and NULL as one item; pushed \"is null\" leaves out the '' row " +
            "(no item can select it), in memory it is kept", all - ['Oracle', 'Informix'], ['null'])
      // rangeDates: keys are the summary labels
      map['dt day 2020-02-28..2020-02-29_Oracle'] = '#82643: the inclusive upper bound of a date column becomes ' +
         'the java.sql.Date of the last day (<= its midnight), pushed it leaves out the Oracle DATE rows of that day ' +
         'with a time; in memory they are kept'
      // rangeNumbers: the ticks and bounds of a number slider are doubles
      String big = '#82645: number slider bounds are doubles; 2^53+1 / 2^53+3 compare as the double next to them ' +
         '(in memory except on Oracle, pushed on MySQL, PostgreSQL, SQL Server)'
      (all - 'Oracle').each { db ->
         ['big number 9007199254740990..9007199254740992', 'big number 9007199254740994->9007199254740996'].each {
            map[it + '_' + db] = big
         }
      }
      return map
   }

   def setupSpec() {
      ViewsheetTest.initHome(this.class.getName())
   }

   def 'selNull_#db' () {
      String name = 'vsSelNull_' + db
      ViewsheetTest vt = new ViewsheetTest('1^128^__NULL__^' + name, 'selNull_' + db)
      vt.ensurePrincipal()
      build(vt, 'pairStrings1_' + db, 'vsEq_' + db, name) { Viewsheet vs, String t, DataRef c ->
         addListAndTree(vs, t, c)
      }
      List<String> lines = []
      List<String> problems = []

      ['list', 'tree'].each { kind ->
         String sel = kind == 'list' ? 'SL' : 'ST'
         vt.initVS(null)
         ViewsheetSandbox box = sandbox(vt)
         Map<String, SelectionValue> pItems = items(box, sel + 'P')
         Map<String, SelectionValue> mItems = items(box, sel + 'M')
         lines << kind + ' P: ' + pItems.keySet().join(', ')
         lines << kind + ' M: ' + mItems.keySet().join(', ')
         List<String> keys = ((pItems.keySet() as List<String>) + (mItems.keySet() as List<String>)).unique()

         keys.each { String key ->
            vt.initVS(null)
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
    * matches). Ticks of a number slider are doubles: INT (pairNumbers1 intEq) every 2 from -6, DEC (DECIMAL(12,4),
    * decEq) and RL (REAL, pairNumbers2 rlEq) every 1, BIG (BIGINT, bigEq) 2^53-2, 2^53, 2^53, 2^53+2, 2^53+4,
    * 2^53+4: doubles cannot hold the odd values. Data: INT 0, 0, -5, 7, 100, _, _, 7, 1, -1, 99; DEC 2.5, 2.5000,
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
      ['big', TimeInfo.NUMBER, true, '9007199254740990', P53, '(3) 1, 2, 11', BIG_IDS],
      ['big', TimeInfo.NUMBER, false, P53, '9007199254740994', '(3) 1-3', BIG_IDS],
      ['big', TimeInfo.NUMBER, false, '9007199254740994', '9007199254740996', '(2) 4, 5', BIG_IDS],
   ]

   static final Map<String, String> RANGE_SHEETS = [ts: 'pairDates1_', dt: 'pairDates1_', int: 'pairNumbers1_',
                                                    dec: 'pairNumbers1_', big: 'pairNumbers2_', rl: 'pairNumbers2_']

   static final Map<Integer, String> UNITS = [(TimeInfo.DAY): 'day', (TimeInfo.HOUR): 'hour',
                                              (TimeInfo.MONTH): 'month', (TimeInfo.YEAR): 'year',
                                              (TimeInfo.NUMBER): 'number']

   def 'rangeDates_#db' () {
      ViewsheetTest vt = new ViewsheetTest('1^128^__NULL__^vsRangeDates_' + db, 'rangeDates_' + db)
      List<String> problems = ranges(vt, db, RANGES)

      expect:
      vt.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }

   def 'rangeNumbers_#db' () {
      ViewsheetTest vt = new ViewsheetTest('1^128^__NULL__^vsRangeNumbers_' + db, 'rangeNumbers_' + db)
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
            Viewsheet vs, String t, DataRef c ->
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
            vt.initVS(null)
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
      ViewsheetTest vt = new ViewsheetTest('1^128^__NULL__^vsCalendarTs_' + db, 'calendar_' + db)
      vt.ensurePrincipal()
      List<String> lines = []
      List<String> problems = []

      ['ts', 'dt'].each { String col ->
         String name = 'vsCalendar' + col.capitalize() + '_' + db
         vt.asset_id = '1^128^__NULL__^' + name
         // a single calendar (CS) and a double calendar in range mode (CD) on each side; an empty calendar adds
         // no condition, and each selection starts from a newly opened viewsheet
         build(vt, 'pairDates1_' + db, col + 'Eq_' + db, name) { Viewsheet vs, String t, DataRef c ->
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
            vt.initVS(null)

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
                               List<String> problems)
   {
      boolean offExpected = expected != null && (a != expected || b != expected)
      String reason = ALLOWED[id]
      String line = head + ' ' + a

      if(a != b) {
         line += ' | memory ' + b
      }

      if(offExpected) {
         line += ' | expected ' + expected
      }

      if(a != b || offExpected) {
         line += ' | ' + (reason ?: 'NOT ALLOWED')

         if(reason == null) {
            problems << id + ': pushed ' + a + ', in memory ' + b + (expected ? ', expected ' + expected : '')
         }
      }
      else if(reason != null) {
         problems << id + ': allowed to differ (' + reason + '), but gives ' + a + ' on both sides'
      }

      return line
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
      def repository = AssetUtil.getAssetRepository(false)
      Worksheet src = (Worksheet) repository.getSheet(
         AssetEntry.createAssetEntry('1^2^__NULL__^DB/' + sheet + ORG), vt.principal, false, AssetContent.ALL)
      assert src != null: 'no worksheet DB/' + sheet
      Worksheet ws = (Worksheet) src.clone()
      TableAssembly table = (TableAssembly) ws.getAssembly(tableName)
      assert table != null: 'no table ' + tableName + ' in DB/' + sheet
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
         addSelections(vs, tname, columns.getAttribute(1))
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
    * in its WHERE, otherwise "memory" (or the flags)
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
      return source && where ? 'sql' : !source ? 'memory' : 'source'
   }
}
