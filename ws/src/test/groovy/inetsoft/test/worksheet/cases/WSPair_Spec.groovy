package inetsoft.test.worksheet.cases

import inetsoft.test.modules.WorksheetTest
import inetsoft.test.core.DatatestBaseConfiguration
import inetsoft.test.core.DatatestSpringDuplicateFixConfiguration
import inetsoft.test.IntegrationTestConfiguration
import inetsoft.test.ConfigurationContextInitializer
import inetsoft.test.SreeHome
import inetsoft.test.SreeProperty
import org.springframework.test.context.ContextConfiguration

import java.nio.file.Files
import java.nio.file.StandardCopyOption
import spock.lang.Specification

/**
 * Pushed / in-memory pairs (docs/test-gap-assessment/ws.md, 8c step 5). Every condition of a worksheet is used by two
 * tables on the same rows: &lt;case&gt;_&lt;db&gt; with the condition pushed to the database, and
 * &lt;case&gt;Mem_&lt;db&gt; with the condition evaluated in memory. Instead of one baseline per table, each case
 * compares every pair itself: a pair must give the same rows, unless it is in ALLOWED with the reason (a bug number or
 * a database rule). The case writes one summary.txt (the rows each pair keeps, whether the pushed table really went to
 * SQL) and compares it with its baseline. The table files are moved to the sub folder "tables" of the export folder.
 * Worksheets from .claude/workflow-shared/datatest-gap/ws_pair_gen.py.
 */
@ContextConfiguration(classes = [DatatestBaseConfiguration, IntegrationTestConfiguration, DatatestSpringDuplicateFixConfiguration], initializers = [ConfigurationContextInitializer])
@SreeHome(
   security = true,
   properties = [
      @SreeProperty(name = 'security.enabled', value = 'true'),
      @SreeProperty(name = 'security.login.orgLocation', value = 'domain')
   ]
)
class WSPair_Spec extends Specification {
   static final List<String> DBS = ['Oracle', 'MySQL', 'Derby', 'PostgreSQL', 'SQLServer', 'DB2', 'Informix']

   /**
    * the databases to run: all, or those listed in -Dpair.dbs (e.g. -Dpair.dbs=MySQL,Oracle) to rerun only some
    */
   static List<String> runDbs() {
      String only = System.getProperty('pair.dbs')
      return only ? DBS.findAll { only.split(',').contains(it) } : DBS
   }
   static WorksheetTest wstest
   static String caseName

   /**
    * pushed table name -> why its in-memory twin may give other rows
    */
   static final Map<String, String> ALLOWED = allowed()

   /**
    * every allowed difference of the pair cases; a case name stands for the case and its negation
    */
   private static Map<String, String> allowed() {
      Map<String, String> map = [:]
      def allow = { String reason, List<String> dbs, List<String> cases ->
         dbs.each { db -> cases.each { c -> [c, c + 'Not'].each { map[it + '_' + db] = reason } } }
      }
      List<String> all = DBS
      String sw = '#82270: starting with on a date pushed with the current date or time as the value; in memory a ' +
         'date-like value (2020-02) is parsed to a date first'
      allow(sw, all, ['pdSw', 'pdtSw'])
      allow(sw, all - 'Oracle', ['tmSw'])
      allow(sw, ['Derby', 'PostgreSQL', 'Informix'], ['tsSw', 'dtSw'])
      // #82475, #82476 (by day on both paths) and #82477 are fixed in 202611300028
      String mysqlMs = 'the MySQL JDBC driver of the test (Connector/J 5.1) reads TIME(3) without the milliseconds, ' +
         'so 00:00:00.500 is 00:00:00 in memory (driver rule; Connector/J 8 keeps them, see #82477)'
      String mysqlTime = 'MySQL compares the TIME(3) CASE expression with {t ...} as text: the row equal to the ' +
         'value is lost, IN gives no row (database rule)'
      allow(mysqlMs, ['MySQL'], ['tmEq'])
      allow(mysqlTime, ['MySQL'], ['tmLe', 'tmGt', 'tmBetween'])
      allow(mysqlMs + '; ' + mysqlTime, ['MySQL'], ['tmOneOf'])

      // pairNumbers
      String numSw = '#82270: starting with on a number column: the value is converted to the column type (1 -> 1.0) ' +
         'on a double column, LIKE on a number fails on Derby, PostgreSQL, Informix'
      allow(numSw, ['Oracle', 'Derby', 'PostgreSQL', 'SQLServer', 'Informix'], ['catSw'])
      allow(numSw, ['Derby', 'PostgreSQL', 'Informix'], ['intSw'])
      allow('DB2 compares a REAL with the condition value as DOUBLE: 0.1, 0.15 do not match (database rule)', ['DB2'],
            ['rlEqInexact', 'rlOneOf', 'rlGt'])

      // pairStrings
      String cs = '#78887 (documented in #79386): in memory strings are compared ignoring case ' +
         '(string.compare.casesensitive=false), pushed they follow the database collation'
      String trail = 'the database ignores trailing blanks in =, < and between (database rule)'
      String pad = '#82548: in memory a CHAR(5) value is compared with its blank padding'
      allow('#82547 [Dev feedback needed]: in memory is null also matches an empty string', all - 'Oracle', ['vsNull'])
      List<String> vsCase = ['vsEq', 'vsEqUpper', 'vsOneOf', 'vsLt', 'vsGt', 'vsBetween', 'vsSw', 'vsSwUpper',
                             'vsContains', 'vsLike', 'vsLikePct']
      allow(cs, ['Oracle'], vsCase + ['chLt', 'chGt'])
      allow(cs + '; ' + trail, ['Derby', 'DB2', 'Informix'], vsCase + ['vsEqTrail'])
      allow(cs + '; PostgreSQL en_US collation order (database rule)', ['PostgreSQL'], vsCase)
      allow('SQL Server ignores trailing blanks in =, <, between and LIKE (database rule)', ['SQLServer'],
            ['vsEq', 'vsEqUpper', 'vsEqTrail', 'vsOneOf', 'vsGt', 'vsBetween', 'vsLike'])
      allow(cs, ['Oracle', 'Derby', 'PostgreSQL', 'DB2', 'Informix'], ['chSw', 'descLike'])
      allow(pad, ['Derby', 'PostgreSQL', 'SQLServer', 'DB2', 'Informix'], ['chEq', 'chOneOf'])
      allow(pad, ['SQLServer', 'Informix'], ['chLike'])
      allow(pad, ['SQLServer'], ['chGt'])
      allow(pad + '; ' + cs, ['Derby', 'DB2', 'Informix'], ['chLt', 'chGt'])
      allow(pad + '; ' + cs, ['PostgreSQL'], ['chGt'])

      // pairDst
      allow('#82579 [Dev feedback needed]: a time in the hour skipped by DST (2021-03-14 02:00-02:59, New York) is ' +
            'moved one hour forward: the condition value when pushed, the column value in memory', all,
            ['dsEqGap', 'dsOneOf', 'dsLt', 'dsGt'])
      return map
   }

   def setupSpec() {
      WorksheetTest.initHome(this.class.getName())
   }

   def 'pairDates_#db' () {
      caseName = 'pairDates_' + db
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      // TIMESTAMP, DATE and TIME columns made by an SQL CASE on PRODUCT_ID 1-11 (NULL for the others) and the real
      // PRODUCE_DATETIME, PRODUCE_DATE; =, one of, <, <=, >, >=, between, is null, starting with, each also negated.
      // two worksheets: each must run in less than the 3 minutes a runtime worksheet lives without a heartbeat
      wstest.executeWS('1^2^__NULL__^DB/pairDates1_' + db, null, null)
      wstest.executeWS('1^2^__NULL__^DB/pairDates2_' + db, null, null)
      List<String> problems = summarize(db, 'pairDates1_' + db)

      expect:
      wstest.compareData(null)
      problems.isEmpty()

      where:
      db << runDbs()
   }

   def 'pairNumbers_#db' () {
      caseName = 'pairNumbers_' + db
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      // INTEGER, DECIMAL(12,4), BIGINT around 2^53 and REAL made by an SQL CASE on PRODUCT_ID 1-11 (NULL for the
      // others) and the real CATEGORY_ID; =, one of, <, <=, >, >=, between, is null, starting with, each also negated.
      wstest.executeWS('1^2^__NULL__^DB/pairNumbers1_' + db, null, null)
      wstest.executeWS('1^2^__NULL__^DB/pairNumbers2_' + db, null, null)
      List<String> problems = summarize(db, 'pairNumbers1_' + db)

      expect:
      wstest.compareData(null)
      problems.isEmpty()

      where:
      db << runDbs()
   }

   def 'pairStrings_#db' () {
      caseName = 'pairStrings_' + db
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      // VARCHAR (case, leading and trailing blanks, '', 'null', % and _, a quote) and CHAR(5) made by an SQL CASE on
      // PRODUCT_ID 1-11 (NULL for the others), the real DESCRIPTION and a boolean (NUMBER(1) on Oracle); =, one of,
      // <, >, between, is null, starting with, contains, like, each also negated.
      wstest.executeWS('1^2^__NULL__^DB/pairStrings1_' + db, null, null)
      wstest.executeWS('1^2^__NULL__^DB/pairStrings2_' + db, null, null)
      List<String> problems = summarize(db, 'pairStrings1_' + db)

      expect:
      wstest.compareData(null)
      problems.isEmpty()

      where:
      db << runDbs()
   }

   def 'pairDst_#db' () {
      caseName = 'pairDst_' + db
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      // timestamps around the 2021 daylight saving changes of America/New_York (02:00-02:59 on 2021-03-14 do not
      // exist, 01:00-01:59 on 2021-11-07 happen twice), read with that JVM time zone; restored afterwards because the
      // other specs of the fork share the JVM
      TimeZone saved = TimeZone.getDefault()
      List<String> problems

      try {
         TimeZone.setDefault(TimeZone.getTimeZone('America/New_York'))
         wstest.executeWS('1^2^__NULL__^DB/pairDst1_' + db, null, null)
         problems = summarize(db, 'pairDst1_' + db)
      }
      finally {
         TimeZone.setDefault(saved)
      }

      expect:
      wstest.compareData(null)
      problems.isEmpty()

      where:
      db << runDbs()
   }

   /**
    * Compare the pairs of the exported tables, write summary.txt and move the table files to "tables".
    * @return the problems: an unexpected difference, an allowed difference that is gone, a twin that is missing or
    * was not computed in memory
    */
   private static List<String> summarize(String db, String firstSheet) {
      // the export folder is per case (caseName), not per worksheet: both worksheets of a case export into it
      File summary = wstest.createExportFileByCase('1^2^__NULL__^DB/' + firstSheet, 'summary', null)
      File dir = summary.parentFile
      File tables = new File(dir, 'tables')
      tables.mkdirs()
      List<String> problems = []
      List<String> lines = []
      String suffix = '_' + db + '.txt'
      def names = dir.list().findAll { it.endsWith(suffix) && !it.endsWith('.plan.txt') }.sort()

      names.findAll { !it.endsWith('Mem' + suffix) }.each { name ->
         String table = name - '.txt'
         String case_ = table - ('_' + db)
         File pushed = new File(dir, name)
         File twin = new File(dir, case_ + 'Mem' + suffix)

         if(!twin.exists()) {
            problems << table + ': no in-memory twin'
            return
         }

         Map<String, String> pushedPlan = plan(new File(dir, table + '.plan.txt'))
         Map<String, String> twinPlan = plan(new File(dir, case_ + 'Mem_' + db + '.plan.txt'))

         if(twinPlan['source'] != 'true' || twinPlan['where'] != 'false') {
            problems << table + ': the twin is not computed in memory ' + twinPlan
         }

         List<String> a = rows(pushed)
         List<String> b = rows(twin)
         // a failed query exports the placeholder row of XNodeMetaTable: PRODUCT_ID 999.99 or 999 (no such product)
         String path = ids(a) == '(1) 999' ? 'failed' :
            pushedPlan['where'] == 'true' ? 'sql' : 'memory'
         String reason = ALLOWED[table]

         if(path == 'failed' && ids(b) == '(1) 999') {
            problems << table + ': the query failed on both sides, the pair checks nothing'
         }

         if(a == b) {
            lines << String.format('%-18s %-6s %s', case_, path, ids(a))

            if(reason != null) {
               problems << table + ': allowed to differ (' + reason + '), but the pair gives the same rows'
            }
         }
         else {
            String what = ids(a) == ids(b) ? ' (same rows, other values)' : ''
            lines << String.format('%-18s %-6s %s | memory %s%s | %s', case_, path, ids(a), ids(b), what,
                                   reason ?: 'NOT ALLOWED')

            if(reason == null) {
               problems << table + ': pushed ' + a + ' but in memory ' + b
            }
         }
      }

      names.findAll { it.endsWith('Mem' + suffix) }.each { name ->
         if(!new File(dir, (name - ('Mem' + suffix)) + suffix).exists()) {
            problems << (name - '.txt') + ': no pushed table'
         }
      }

      // ALLOWED holds the tables of every case: only those of this case's columns can be missing
      Set<String> cols = names.collect { it.replaceAll(/^([a-z]+).*$/, '$1') } as Set
      ALLOWED.keySet().findAll { it.endsWith('_' + db) && cols.contains(it.replaceAll(/^([a-z]+).*$/, '$1')) &&
                                 !names.contains(it + '.txt') }.each {
         problems << it + ': in ALLOWED but not in the worksheet'
      }

      dir.listFiles().findAll { it.isFile() && it.name != 'summary.txt' }.each {
         // replaces the file of an earlier run when the case is rerun without clean
         Files.move(it.toPath(), new File(tables, it.name).toPath(), StandardCopyOption.REPLACE_EXISTING)
      }

      summary.text = lines.join('\n') + '\n'
      return problems
   }

   private static Map<String, String> plan(File file) {
      return file.exists() ? file.readLines().findAll { it.contains(': ') }.collectEntries {
         def kv = it.split(': ', 2)
         [(kv[0]): kv[1]]
      } : [:]
   }

   /**
    * the data rows of an exported table (the export sorts them)
    */
   private static List<String> rows(File file) {
      List<String> lines = file.readLines()
      return lines.size() > 2 ? lines.subList(2, lines.size()) : []
   }

   /**
    * the PRODUCT_IDs of the rows (first column), ranges shortened: "1, 2, 12-25"
    */
   private static String ids(List<String> rows) {
      List<Integer> ids = rows.collect { (it.split(',')[0].trim() as double) as int }.sort()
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
}
