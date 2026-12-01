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
import inetsoft.uql.ConditionList
import inetsoft.uql.asset.AssetContent
import inetsoft.uql.asset.AssetEntry
import inetsoft.uql.asset.MirrorTableAssembly
import inetsoft.uql.asset.SourceInfo
import inetsoft.uql.asset.TableAssembly
import inetsoft.uql.asset.Worksheet
import inetsoft.uql.asset.internal.AssetUtil
import inetsoft.uql.erm.DataRef
import inetsoft.uql.viewsheet.AssociatedSelectionVSAssembly
import inetsoft.uql.viewsheet.SelectionListVSAssembly
import inetsoft.uql.viewsheet.SelectionTreeVSAssembly
import inetsoft.uql.viewsheet.SelectionValue
import inetsoft.uql.viewsheet.TableVSAssembly
import inetsoft.uql.viewsheet.Viewsheet
import inetsoft.uql.viewsheet.internal.VSUtil
import inetsoft.web.viewsheet.event.ApplySelectionListEvent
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
    * "&lt;kind&gt;:&lt;item&gt;_&lt;db&gt;" (kind list or tree, item as shown in summary.txt) -> why the pushed and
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
      allow("BUG (to file): the item of the text 'null' selects with \"is null\": the NULL rows (and '' in " +
            "memory) instead of product 10", all, ["'null'"])
      allow("BUG (to file): the list shows '' and NULL as one item; pushed \"is null\" leaves out the '' row " +
            "(no item can select it), in memory it is kept", all - ['Oracle', 'Informix'], ['null'])
      return map
   }

   def setupSpec() {
      ViewsheetTest.initHome(this.class.getName())
   }

   def 'selNull_#db' () {
      String name = 'vsSelNull_' + db
      ViewsheetTest vt = new ViewsheetTest('1^128^__NULL__^' + name, 'selNull_' + db)
      vt.ensurePrincipal()
      build(vt, db, name)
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
            String a = pItems[key] ? select(vt, sel + 'P', pItems[key]) : 'no item'
            String b = mItems[key] ? select(vt, sel + 'M', mItems[key]) : 'no item'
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
            String reason = ALLOWED[id]
            String value = (pItems[key] ?: mItems[key]).getValue() ?: ''
            String expected = EXPECTED[value]
            boolean differs = a != b || expected != null && (a != expected || b != expected)
            String line = String.format('%-6s %-10s %-6s %s', kind, key, path, a)

            if(a != b) {
               line += ' | memory ' + b
            }

            if(expected != null && (a != expected || b != expected)) {
               line += ' | expected ' + expected
            }

            if(differs) {
               line += ' | ' + (reason ?: 'NOT ALLOWED')

               if(reason == null) {
                  problems << id + ': pushed ' + a + ', in memory ' + b + (expected ? ', expected ' + expected : '')
               }
            }
            else if(reason != null) {
               problems << id + ': allowed to differ (' + reason + '), but gives ' + a + ' on both sides'
            }

            lines << line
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
    * Worksheet DB/&lt;name&gt; (P, B, M) and viewsheet &lt;name&gt; at the root (a viewsheet cannot be saved in the
    * worksheet folder DB): selection list SLP, tree STP and table TP on P, SLM, STM, TM on M.
    */
   private static void build(ViewsheetTest vt, String db, String name) {
      def repository = AssetUtil.getAssetRepository(false)
      Worksheet src = (Worksheet) repository.getSheet(
         AssetEntry.createAssetEntry('1^2^__NULL__^DB/pairStrings1_' + db + ORG), vt.principal, false,
         AssetContent.ALL)
      assert src != null: 'no worksheet DB/pairStrings1_' + db
      Worksheet ws = (Worksheet) src.clone()
      TableAssembly table = (TableAssembly) ws.getAssembly('vsEq_' + db)
      TableAssembly p = (TableAssembly) table.copyAssembly('P')
      TableAssembly b = (TableAssembly) table.copyAssembly('B')
      ws.getAssemblies().each { ws.removeAssembly(it.getName()) }

      [p, b].each {
         it.setWorksheet(ws)
         it.setPreConditionList(new ConditionList())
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

         DataRef vsCol = columns.getAttribute(1)
         SelectionListVSAssembly list = new SelectionListVSAssembly(vs, 'SL' + tname)
         list.setTableName(tname)
         list.setDataRef(vsCol)
         vs.addAssembly(list)

         SelectionTreeVSAssembly tree = new SelectionTreeVSAssembly(vs, 'ST' + tname)
         tree.setTableName(tname)
         tree.setDataRefs([vsCol] as DataRef[])
         vs.addAssembly(tree)
      }

      repository.setSheet(AssetEntry.createAssetEntry('1^128^__NULL__^' + name + ORG), vs, vt.principal, true)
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
   private static String select(ViewsheetTest vt, String name, SelectionValue item) {
      ApplySelectionListEvent event = new ApplySelectionListEvent()
      event.setType(ApplySelectionListEvent.Type.APPLY)
      ApplySelectionListEvent.Value v = new ApplySelectionListEvent.Value()
      v.setValue([item.getValue()] as String[])
      v.setSelected(true)
      event.setValues([v])
      vt.viewsheetResource.applySelection(name, event, vt.principal)
      return ''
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
