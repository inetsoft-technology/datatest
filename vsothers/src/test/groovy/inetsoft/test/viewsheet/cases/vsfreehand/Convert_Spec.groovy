package inetsoft.test.viewsheet.cases.vsfreehand

import inetsoft.test.modules.VSCalcTest
import spock.lang.IgnoreRest
import spock.lang.Specification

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
class Convert_Spec extends Specification {
   static VSCalcTest vsCalcTest
   static String caseName

   def setupSpec() {
      VSCalcTest.initHome(this.class.getName())
   }

   /**
    * test crosstab binding query, then convert to freehand, setRowHeight=0 to hide header
    */
   def 'CroTable2'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/CroTable2', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'Crosstab1': [reason: 'the source crosstab already shows one-row groups and the conversion expands every member (#82464, Rejected by development: not a conversion defect); row count differs',
            rows: '13 -> 22'],
         'Crosstab2': [reason: 'range group label and date format differ after the conversion (product design, cols); TODO: NthLarge and We_Ave values differ, see vsfreehand-g2-convert-probe.md section 7 (G21)',
            cols: [1, 2], todoCols: [3, 4]]
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test table convert to freehand
    */
   def 'CTable1'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Tables/CTable1', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'TableView3': [reason: 'TODO T1, see vsfreehand-g2-convert-probe.md section 7: row count differs',
            rows: '15 -> 16']
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test table convert to freehand
    */
   def 'CTable2'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Tables/CTable2', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null)

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test embedded table convert to freehand
    */
   def 'ETable1'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Tables/ETable1', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'TableView1': [reason: 'TODO T1, see vsfreehand-g2-convert-probe.md section 7: row count and content differ',
            rows: '701 -> 51'],
         'TableView3': [reason: 'TODO T1, see vsfreehand-g2-convert-probe.md section 7: row count and content differ',
            rows: '701 -> 51']
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test table binding component table, then convert to freehand
    */
   def 'ComTable1'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Tables/ComTable1', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'TableView1': [reason: 'hour group label differs after the conversion (product design)',
            cols: [0]]
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test table binding component table runtime col, then convert to freehand
    */
   def 'ComTable2'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Tables/ComTable2', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null)

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab do drill down or drill down filter, then convert to freehand
    */
   def 'DrillCroTable1'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/DrillCroTable1', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'Crosstab1': [reason: 'drill is cleared by the conversion (product design)',
            rows: '18 -> 55'],
         'Crosstab2': [reason: 'drill is cleared by the conversion (product design)',
            colCount: '9 -> 17'],
         'Crosstab3': [reason: 'drill is cleared by the conversion (product design)',
            rows: '4 -> 47', colCount: '5 -> 6']
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab with DC and trend Comparition, then convert to freehand
    */
   def 'DCPTrendTable1'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/DCPTrendTable1', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'Crosstab1': [reason: 'date comparison is cleared by the conversion (product design)',
            rows: '13 -> 5', colCount: '4 -> 2'],
         'Crosstab2': [reason: 'date comparison is cleared by the conversion (product design)',
            cols: [3]]
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab with pdate and manual order on string and time, then convert to freehand
    */
   def 'PdateManulCroTable1'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/PdateManulCroTable1', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null)

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab with pict case, then convert to freehand
    */
   def 'CroTable1'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/CroTable1', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'Crosstab2': [reason: 'date/quarter group label differs after the conversion (product design)',
            cols: [1]],
         'Crosstab4': [reason: 'aggregate formula none shows the label \'Aggregate\' after the conversion (product design)',
            cols: [2]]
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab binding lm, then convert to freehand
    */
   def 'CroTable3'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/CroTable3', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'Crosstab1': [reason: 'aggregate formula none shows the label \'Aggregate\' after the conversion (product design); the row count change is the expansion of the one-row groups (#82464, Rejected by development: not a conversion defect)',
            rows: '8 -> 17']
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab binding group and agg table, then convert to freehand
    */
   def 'CroTable4'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/CroTable4', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'Crosstab3': [reason: 'Bug #82904 (still not fixed after PR #9105): the Hour(ntime_calc) group shows 1970-01-01 01 instead of 01 since #82591; remove this entry when it is fixed',
            todoCols: [0]]
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab binding corrstab and unpivot tabe, then convert to freehand
    */
   def 'CroTable5'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/CroTable5', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null)

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab as time series is 0
    */
   def 'CroTable6'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/CroTable6', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'Crosstab3': [reason: 'aggregate formula none shows the label \'Aggregate\' after the conversion (product design)',
            cols: [2]]
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test component binding freehand
    * Bug #57180
    */
   def 'CroTable7'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/CroTable7', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null)

      expect:
      vsCalcTest.compareImage(null)
   }

    /**
    * test dynamic value on crosstab
    */
   def 'CroTable8'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/CroTable8', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         // every column is a todoCol, so only the row and column count (9 -> 9, stable in six
         // runs) are checked for Crosstab1; no cell is: #82463 was Rejected (the binding is regenerated)
         'Crosstab1': [reason: '#82463, Rejected by development (after the conversion the binding is regenerated, a different binding is expected): the row count is the same, but the year order, the Top N orderno, the Others split and the Grand Total row differ',
            todoCols: [0, 1, 2, 3, 4, 5, 6]],
         'Crosstab2': [reason: 'calculator is cleared by the conversion (product design, col 4); the change of % of total by row is TODO T2 / #82462 (development decided: the percentages must stay the same, or the conversion tells the user; not implemented yet), see vsfreehand-g2-convert-probe.md section 7 (col 3)',
            cols: [4], todoCols: [3]]
      ])

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test percent format should not auto appy on col header when the header data type is number
    */
   def 'PercentFormat'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/Crosstabs/PercentFormat', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null)

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test crosstab in group and tab, then convert to freehand
    * bug#59405
    */
   def 'GroupAndTab'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/GroupAndTab', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null)

      expect:
      vsCalcTest.compareImage(null)
   }

   /**
    * test script effect
    * Bug #58711 (the NPE when converting a crosstab of a viewsheet with scripts is fixed, the case runs again)
    */
   def 'VSScriptEffect'() {
      caseName = specificationContext.currentIteration.name
      vsCalcTest = new VSCalcTest('1^128^__NULL__^ConvertToCalc/VSScriptEffect', caseName)
      vsCalcTest.exportAsPNG(null, null)
      vsCalcTest.checkConvert(null, [
         'Crosstab1': [reason: 'Bug #82972 (probe T3): 5 of 4132 rows differ, the row group daily_pnl is a double and some values differ only after the 12th digit; a row shows the value of another near-equal group',
            todoCols: [11, 20, 21]]
      ])

      expect:
      vsCalcTest.compareImage(null)
   }
}
