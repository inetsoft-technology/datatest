package inetsoft.test.worksheet.cases

import inetsoft.test.modules.WorksheetTest
import inetsoft.test.core.TUtil
import spock.lang.Specification
import inetsoft.sree.security.SRPrincipal
import spock.lang.Ignore
import spock.lang.Retry
import spock.lang.IgnoreRest
import inetsoft.test.core.DatatestBaseConfiguration
import inetsoft.test.core.DatatestSpringDuplicateFixConfiguration
import inetsoft.test.IntegrationTestConfiguration
import inetsoft.test.ConfigurationContextInitializer
import inetsoft.test.SreeHome
import inetsoft.test.SreeProperty
import org.springframework.test.context.ContextConfiguration

@ContextConfiguration(classes = [DatatestBaseConfiguration, IntegrationTestConfiguration, DatatestSpringDuplicateFixConfiguration], initializers = [ConfigurationContextInitializer])
@SreeHome(
   security = true,
   properties = [
      @SreeProperty(name = 'security.enabled', value = 'true'),
      @SreeProperty(name = 'security.login.orgLocation', value = 'domain')
   ]
)
class WSData_Spec extends Specification {
   static WorksheetTest wstest
   static String caseName

   def setupSpec() {
      WorksheetTest.initHome(this.class.getName())
   }

   def 'Bug' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/Bug', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'innerJoin1' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/innerJoin1', null, null)

      expect:
      wstest.compareData(null)
   }

   @Retry(count = 3)
   def 'innerJoin2' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/innerJoin2', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'crossJoin' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/crossJoin', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'concatenate' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/concatenate', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'unpivot' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest( caseName)
      wstest.executeWS('1^2^__NULL__^Common/unpivot',null, null)

      expect:
      wstest.compareData(null)
   }

   //Bug #49283, Bug #49276
   def 'wsMaxRow' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/wsMaxRow', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'mirror' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/mirror', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'rotate' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/rotate', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'grouping1' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/grouping1', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'grouping2' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/grouping2', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'condition1' () {
      def paras = new HashMap<String, Object>()
      paras.put('v_string', 'T')
      paras.put('v_num', '5')
      paras.put('v_date', '2004-11-10')
      paras.put('v_datetime', ['2002-01-01','2003-10-01'] as Object[])
      caseName =  specificationContext.currentIteration.name

      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/condition1', paras, null)

      expect:
      wstest.compareData(null)
   }

   /**
    * Query1 is a rotated table of query21 (701 rows): its baseline has 200 columns because the
    * sandbox cuts a table at the organization column limit (max.col.count, default 200), not the
    * full rotated result. The first occurrence of every name comes first (#81193).
    */
    def 'condition2' () {
      def paras = new HashMap<String, Object>()
      paras.put('num1', 3)
      paras.put('num2', 5)
      paras.put('vBoolean', true)
      caseName =  specificationContext.currentIteration.name

      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/condition2', paras, null)

      expect:
      wstest.compareData(null)
   }

    def 'range&formula' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest( caseName)
      wstest.executeWS('1^2^__NULL__^Common/range&formula',null, null)

      expect:
      wstest.compareData(null)
   }

    def 'upload file' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/upload file', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'condition_session' () {
      caseName =  specificationContext.currentIteration.name
      SRPrincipal paiduser = TUtil.createPrincipal('paiduser', ['Everyone', 'Administrator'] as String[], ['DTest'] as String[])
      paiduser.setIgnoreLogin(true)
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/condition_session', null, null, paiduser, null)
      expect:
      wstest.compareData(null)
   }
   
   // derby.txt: the CHAR(10) column is read without its trailing blanks since #82548
   // (jdbc.char.trim, default true; Oracle is exempt).
   def 'specialChar' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/specialChar', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'crosstab' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest( caseName)
      wstest.executeWS('1^2^__NULL__^Common/crosstab',null, null)

      expect:
      wstest.compareData(null)
   }

   def 'databaseQuery' () {
      def paras = new HashMap<String, Object>()
      paras.put('sum_cid', '25')
      paras.put('contactid', '10')
      paras.put('y2005', '2005-01-01')
      paras.put('cid', '30')
      def params1 = ['sum_cid': ['25'] as String[], 'contactid': ['20'] as String[],
        'y2005': ['2005-01-01'] as String[], 'cid': ['30'] as String[]]
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/databaseQuery', paras, null)
      wstest.exportVSComponentData('1^128^__NULL__^vsCheck/sql database query', params1)

      expect:
      wstest.compareData(['VS'] as String[])
   }

   def 'sqliteDateTest' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^LogicalChange/sqliteDateTest',null, null)

      expect:
      wstest.compareData(null)
   }

   def 'emptyheader' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/emptyheader', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'columnalias' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest( caseName)
      wstest.executeWS('1^2^__NULL__^Common/columnalias',null, null)

      expect:
      wstest.compareData(null)
   }

   def 'SqlQuery' () {
      def paras = new HashMap<String, Object>()
      paras.put('sum_cid', '25')
      paras.put('contactid', '10')
      paras.put('y2005', '2005-01-01')
      paras.put('cid', '30')
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^Common/sql query', paras, null)

      expect:
      wstest.compareData(null)
   }

   /**
    * Text input variables in the where of a DB2 query, compared with columns of other types:
    * PRICE > $(expr) (decimal), RESELLER = $(exb) (boolean in the worksheet, VARCHAR in DB2) and
    * PRODUCE_DATETIME < $(exd) (timestamp). The values sit on the boundaries of the data: a price
    * equal to expr and a timestamp equal to exd must be left out. The baselines were derived from
    * the rows of ORDERS.CUSTOMERS and ORDERS.PRODUCTS read with plain JDBC, not from the product.
    */
   def 'queryVariableTypes' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      // reseller true: price 125.00 (id 2) and 2001-01-01 01:13:13 (ids 21, 22) are left out
      wstest.executeWS('1^2^__NULL__^suquery_execute',
                       [expr: '125', exb: 'true', exd: '2001-01-01 01:13:13'], 'resellerTrue')
      // reseller false: 2006-01-01 09:09:09 (id 19) and later (ids 9, 10) are left out
      wstest.executeWS('1^2^__NULL__^suquery_execute',
                       [expr: '30', exb: 'false', exd: '2006-01-01 09:09:09'], 'resellerFalse')

      expect:
      wstest.compareData(null)
   }

   def 'dateInRolling' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      // date in on a table without changing the system date: products 1-11 get a date OFFSET days before today
      // (script column, hidden; OFFSET -1, 0, 1, 7, 8, 14, 15, 30, 31, 60, 61), and day-based ranges are applied in
      // memory, so the kept OFFSETs do not depend on the day of the run: Today 0, Yesterday 1, Tomorrow -1,
      // Last 7 days 0, 1, 7, Last 8-14 days 8, 14, Last 30 days 0-30, Last 31-60 days 31, 60.
      // The script column and the date range each take "today" when they run: a run that crosses midnight between
      // the two can shift one row by a day (rerun it).
      wstest.executeWS('1^2^__NULL__^DB/dateInRolling', null, null)

      expect:
      wstest.compareData(null)
   }

   // The worksheet queries system.trace_log, which changes all the time, with conditions on 2025-08 values, so its
   // baselines cannot be reproduced (the test server keeps a 2025-09-23 snapshot in default.trace_log). It also never
   // reached the server before the data source host became clickhouse-server (the ClickHouse driver reads
   // clickhouse_server as no host). The ClickHouse cases of G8 / G11 are in clickhouseSamples (dbmatrix module,
   // WSMultiDB_Spec).
   @Ignore('queries the changing system.trace_log with 2025-08 values; see clickhouseSamples in dbmatrix')
   def 'clickhouse' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^DB/clickhouse', null, null)
      wstest.exportVSComponentData('1^128^__NULL__^vsCheck/clickhouse',null)

      expect:
      wstest.compareData(null)
   }

   def 'relativeDates' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      // 26 of the built-in relative date ranges against dates relative to today (00:00): the 15th of a month for the
      // month-based ranges, the same day (at most the 28th) of last / next year, days around today. Each table keeps
      // only the points whose membership does not depend on the day of the run; the date is hidden, POINT is
      // exported. pg_: computed by PostgreSQL and pushed down (its session time zone is the JVM's; the other test
      // servers return UTC), pgMem_: a script copy of it, js_: computed by a script from the JVM time.
      // The "to date" ranges end at the current moment, not at the end of today.
      // PostgreSQL computes CURRENT_DATE when the query runs, the ranges take "today" when they are evaluated and the
      // script points when the row is read: a run that crosses midnight between them can move a point by a day
      // (rerun it).
      wstest.executeWS('1^2^__NULL__^DB/relativeDates', null, null)

      expect:
      wstest.compareData(null)
   }
}
