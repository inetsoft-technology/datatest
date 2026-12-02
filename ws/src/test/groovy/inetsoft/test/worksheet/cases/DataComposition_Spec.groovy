package inetsoft.test.worksheet.cases

import inetsoft.test.modules.WorksheetTest
import spock.lang.Specification
import spock.lang.Ignore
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
class DataComposition_Spec extends Specification {
   static WorksheetTest wstest
   static String caseName

   def setupSpec() {
      WorksheetTest.initHome(this.class.getName())
   }

   /**
    * Besides the data, every table's &lt;table&gt;.plan.txt records whether its query can be merged
    * into SQL. The expected values of the case tables (CM1_*, CM2_*) come from the design in
    * docs/ws/DataCompostion_matrix.xls (CheckMergeable_TestCaseList), where every case is an
    * unmergeable situation; see docs/test-gap-assessment/ws.md (G5) for the per-table check.
    * CM1_6 and CM1_32..CM1_35 do not reproduce their design case and are recorded as mergeable;
    * if the worksheets are changed to reproduce it (FreeformSQL, a real Access source), these
    * plan baselines change on purpose, which is not a regression.
    */
   def 'checkMergeable CM1' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/checkMergeable/CM1', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'checkMergeable CM2' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/checkMergeable/CM2',null, null)

      expect:
      wstest.compareData(null)
   }

   /**
    * The merge cases also write &lt;table&gt;.plan.txt. In the design (Merge_Rule,
    * Merge_TestCaseList of docs/ws/DataCompostion_matrix.xls) these are merge situations, so every
    * table is mergeable except the steps the design makes unmergeable: merge CM2 CM2_3 (where),
    * CM2_5 (group by, having) and CM2_2 (select, a visible script expression column).
    */
   def 'merge CM1' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/merge/CM1',null, null)

      expect:
      wstest.compareData(null)
   }

   def 'merge CM2' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/merge/CM2',null, null)

      expect:
      wstest.compareData(null)
   }

   def 'merge CM3' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/merge/CM3',null, null)

      expect:
      wstest.compareData(null)
   }

   // CM4_1_3 has a negated < condition against the correlated sub query sub_2. Since #82411 a
   // comparison with a sub query has ANY semantics: an empty sub query gives false, so NOT gives
   // true and the rows of customer 10 (empty sub_2) are kept (23 -> 40 rows).
   def 'merge CM4' () {
      caseName =  specificationContext.currentIteration.name
      def paras = new HashMap<String, Object>()
      paras.put('Region_id', '2')
      paras.put('State', 'MA')
      paras.put('Date', '2002-01-11')
      paras.put('DateTime', '2002-01-06 01:55:35')
      paras.put('Time', '05:23:23')
      paras.put('Discount', '0.1')
      paras.put('State2', 'CA')
      paras.put('Customer_id', '5')
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/merge/CM4',paras, null)

      expect:
      wstest.compareData(null)
   }

   // CM5_2: the same ANY semantics of #82411 keep the row 1, NJ, 2, 1, whose correlated sub
   // query is empty (56 -> 57 rows).
   def 'merge CM5' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/merge/CM5', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'merge CM7' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/merge/CM7', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'merge CM8' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^datacomposition/merge/CM8', null, null)

      expect:
      wstest.compareData(null)
   }

   def 'postprocess' () {
      caseName =  specificationContext.currentIteration.name
      wstest = new WorksheetTest(caseName)
      wstest.executeWS('1^2^__NULL__^datacomposition/postprocess/postprocess', null, null)

      expect:
      wstest.compareData(null)
   }
}
