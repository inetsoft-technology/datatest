package inetsoft.test.viewsheet.cases.vscalc

import inetsoft.test.modules.ViewsheetTest
import org.testcontainers.containers.FixedHostPortGenericContainer
import org.testcontainers.containers.wait.strategy.Wait
import java.time.Duration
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
class VS_CalcField_Spec extends Specification{
   static ViewsheetTest vstest
   static String caseName
   static FixedHostPortGenericContainer mysqlContainer
   static FixedHostPortGenericContainer db2Container

   def setupSpec() {
      if (Boolean.getBoolean("use.testcontainers")) {
         mysqlContainer = new FixedHostPortGenericContainer<>("ghcr.io/bonnieshi43/inetsoft-dbs/inetsoft-dbs-mysql:8.0.12")
            .withFixedExposedPort(3306, 3306)
            .waitingFor(Wait.forLogMessage(".*ready for connections.*", 2)
               .withStartupTimeout(Duration.ofMinutes(3)))

         db2Container = new FixedHostPortGenericContainer<>("ghcr.io/bonnieshi43/inetsoft-dbs/inetsoft-dbs-db2:10.5")
            .withFixedExposedPort(50000, 50000)
            .waitingFor(Wait.forLogMessage(".*DB2START processing was successful.*", 1)
               .withStartupTimeout(Duration.ofMinutes(5)))

         mysqlContainer.start()
         db2Container.start()
      }

      ViewsheetTest.initHome(this.class.getName())
   }

   def cleanupSpec() {
      mysqlContainer?.stop()
      db2Container?.stop()
   }

   /*
    check calc field used in filter assembly
   */
   def 'filter'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/filter', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check calc field used in parent-child tree
   */
   def 'parent-child tree'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/parent-child tree', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check parameter used in calc field
   */
   def 'parameter in calc field'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/parameter in calc field', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1', 'bk2'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check calc field used in chart binding
   */
   def 'chart'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/chart', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[])

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check calc field in multiple assembly
   */
   def 'calc field1'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/calc field1', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check calc field in funnel chart(x,y,visual pane)
   */
   def 'funnel chart'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/funnel chart', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check calc field in gannt chart(start,end,vactual锛寁isual pane)
   */
   def 'gantt chart'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/gantt chart', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check calc field in T pane chart(T pane,visual pane)
   */
   def 'treemap chart'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/treemap chart', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check calc field in tree/network chart(source pane,target pane, visual pane)
   */
   def 'tree chart'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/tree chart', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[])
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }


   /*
    check calc field in donut chart
   */
   def 'donut chart'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/donut chart', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check aggregate is max/min/none/count for date type
   */
   def 'aggregate_date'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/aggregate_date', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check aggregate is max/min/none for time type
   */
   def 'aggregate_time'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/aggregate_time', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[])
      vstest.exportAsPNG(['bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check aggregate is NthLargest/NthSmallest/NthMostFrequent/PthPercentile
   */
   def 'aggregate_nthpth'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/aggregate_nthpth', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[])
      vstest.exportAsPNG(['bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check aggregate with calcfiled
   */
   def 'aggregate_with'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/aggregate_with', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check aggregate_discrete is true for calcfield
   */
   def 'aggregate_discrete'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/aggregate_discrete', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[], true)
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check aggregate calc fields with trend and comparison (the vs had no case before).
    The png baseline was generated locally; replace it if the CI platform renders other pixels.
   */
   def 'aggregate_trendcomparison'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/aggregate_trendcomparison', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[])
      vstest.exportAsPNG(['(Home)', 'bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check calc fields in conditions, highlight, TopN and Gauge (G8 of vscalc.md):
    Crosstab1 condition on a detail calc field, Crosstab2 highlight and Top 4 on an aggregate
    calc field, FreehandTable1 condition plus Top 4 on an aggregate calc field, Crosstab3 ad hoc
    filter (RangeSlider1) on an aggregate calc field, Gauge1 bound to a double aggregate calc
    field. The highlight and the Gauge are only in the png.
    The png baseline was generated locally; replace it if the CI platform renders other pixels.
   */
   def 'calc_condition'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/calc_condition', caseName)
      vstest.executeVS(null, ['(Home)'] as String[], true)
      vstest.exportAsPNG(['(Home)'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check Boolean calc fields at the viewsheet level (Test Case #80957, Bug #81669 case from the
    tester): flag = Quantity Purchased > 5 declared Boolean gives true/false, flag2 is the text
    State; SelectionList1 on flag with true selected filters TableView1.
    The png baseline was generated locally; replace it if the CI platform renders other pixels.
   */
   def 'calc_boolean'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/calc_boolean', caseName)
      vstest.executeVS(null, ['(Home)'] as String[], true)
      vstest.exportAsPNG(['(Home)'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check a Boolean expression column holding text (Bug #81669): worksheet ws-calc, flag =
    field['Customer.State'] declared Boolean keeps the state text instead of false, flag2 =
    State starts with N gives true/false; SelectionList1 on flag2 with false selected filters
    TableView1.
    The png baseline was generated locally; replace it if the CI platform renders other pixels.
   */
   def 'calc_boolean_ws'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/calc_boolean_ws', caseName)
      vstest.executeVS(null, ['(Home)'] as String[], true)
      vstest.exportAsPNG(['(Home)'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check the declared type of aggregate calc fields (Bug #81668): R_Int, R_Dbl, R_Str are the
    same Sum(Number In Stock) / Sum(Reorder Level) declared Integer, Double, String. Chart1
    (AssetQuery path) has R_Int and R_Dbl, Crosstab1 (crosstab path) all three: R_Int is cut to
    1 (not rounded: 7 states are >= 1.5), R_Dbl keeps the fraction, R_Str is text. R_Str is not
    on the chart (#82312). Out-of-range values (#82308) are covered by VSCalcFieldQueryTest.
    The png baseline was generated locally; replace it if the CI platform renders other pixels.
   */
   def 'calc_agg_declared_type'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/calc_agg_declared_type', caseName)
      vstest.executeVS(null, ['(Home)'] as String[])
      vstest.exportAsPNG(['(Home)'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check data group on calcfield
   */
   def 'calc_data group'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/calc_data group', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[])
      vstest.exportAsPNG(['bk1'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check drill filter on calcfield
   */
   def 'calc_drillfilter'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/calc_drillfilter', caseName)
      vstest.executeVS(null, ['(Home)', 'bk1'] as String[])

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

   /*
    check aggregate distinct count
   */
   def 'aggregate_distinct count'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/aggregate_distinct count', caseName)
      vstest.executeVS(null, ['(Home)'] as String[])

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

    /*
    check mix calc on DB2 source
   */
   def 'testDB2'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/testDB2', caseName)
      vstest.executeVS(null, ['(Home)'] as String[], true)
      vstest.exportAsPNG(['(Home)'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

    /*
    check mix calc on Model
   */
   def 'testModel'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/testModel', caseName)
      vstest.executeVS(null, ['(Home)'] as String[])
      vstest.exportAsPNG(['(Home)'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

    /*
    check mix calc on query
   */
   def 'testQuery'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/testQuery', caseName)
      vstest.executeVS(null, ['(Home)'] as String[])
      vstest.exportAsPNG(['(Home)'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }

    /*
    check mix calc on worksheet
   */
   def 'testWorksheet'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^vs-calcfield/testWorksheet', caseName)
      vstest.executeVS(null, ['(Home)','zoom'] as String[])
      vstest.exportAsPNG(['(Home)', 'zoom'] as String[], null, true, false)

      expect:
      verifyAll {
         vstest.compareData(null)
         vstest.compareImage(null)
      }
   }
}
