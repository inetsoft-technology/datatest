package inetsoft.test.viewsheet.cases.vspara

import inetsoft.test.modules.ViewsheetTest
import spock.lang.Ignore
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
class Para_VS_Spec extends Specification{
   static ViewsheetTest vstest
   static String caseName

   def setupSpec() {
      ViewsheetTest.initHome(this.class.getName())
   }

   /*
    check worksheet condition parameter-string,double,integer
   */
   def 'Para_wscondition'() {
      def paras = new HashMap<String, String[]>()
      paras.put('string_inrange', ['Last year'] as String[])
      paras.put('string_employee', ['Annie','Eric'] as String[])
      paras.put('double_total', ['80000'] as String[])
      paras.put('integer_ordernum', ['12654'] as String[])
      paras.put('startWithPcname', ['S'] as String[])
      paras.put('likePstate', ['N%'] as String[])
      paras.put('containsPaddress', ['Rd.'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wscondition', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /*
    check worksheet post & rangking condition parameter-float
   */
   def 'Para_wscondition2'() {
      def paras = new HashMap<String, String[]>()
      paras.put('float', ['28.999'] as String[])
      paras.put('top', ['2'] as String[])
      paras.put('PstartYear', ['2020-01-01 00:00:00'] as String[])
      paras.put('PendYear', ['2021-01-01 00:00:00'] as String[])
      paras.put('Pbottom', ['2'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wscondition2', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /*
    The browser sends "<name>.__type__=<declared type>" only when a hyperlink parameter value is
    null (show-hyperlink.service.ts: the value is the string "null"). Same ws and parameters as
    Para_wscondition2, but the Top (top) and Bottom (Pbottom) numbers are sent as typed null, the
    way a hyperlink would. A null integer is read as null, so both ranking conditions are
    ignored and the other conditions still apply.
   */
   def 'Para_wscondition2_typedNullInteger'() {
      def paras = new HashMap<String, String[]>()
      paras.put('float', ['28.999'] as String[])
      paras.put('top', ['null'] as String[])
      paras.put('top.__type__', ['integer'] as String[])
      paras.put('PstartYear', ['2020-01-01 00:00:00'] as String[])
      paras.put('PendYear', ['2021-01-01 00:00:00'] as String[])
      paras.put('Pbottom', ['null'] as String[])
      paras.put('Pbottom.__type__', ['integer'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wscondition2', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /*
    check worksheet grouping parameter--date,boolean
   */
   def 'Para_wsgroup'() {
      def paras = new HashMap<String, String[]>()
      paras.put('lastyear', ['Last year'] as String[])
      paras.put('boolean', ['true'] as String[])
      paras.put('PstartN', ['N'] as String[])
      paras.put('PlikeA', ['A%'] as String[])
      paras.put('POneOf', ['CO','CT','MA','MD'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wsgroup', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /**
    * check group asset, which used in freehand
    */
   def 'Para_wsgroup2'() {
      def paras = new HashMap<String, String[]>()
      paras.put('P20201229', ['2020-12-29 00:00:00'] as String[])
      paras.put('P2021010306', ['2021-01-03 00:00:00', '2021-01-06 00:00:00'] as String[])
      paras.put('PCA', ['CA'] as String[])
      paras.put('PNJYV', ['NJ','NY','NV'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wsgroup2', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /*
    check worksheet variable parameter--short,long,time
   */
   def 'Para_wsvariable'() {
      def paras = new HashMap<String, String[]>()
      paras.put('long', ['45'] as String[])
      paras.put('short', ['789', '9087', '88'] as String[])
      paras.put('time', ['13:45:00', '16:56:00'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wsvariable', caseName)
      vstest.exportAsPNG(paras, null)

      expect:
      vstest.compareImage(null)
   }

   /*
    check worksheet variable-default expression parameter--byte,date
    need set prompts user is false and don't send new parameter
   */
   def 'Para_wsvariable2'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wsvariable2', caseName)
      vstest.executeVS(null, null)

      expect:
      vstest.compareData(null)
   }

   /*
    * check worksheet variable assemblies of type double, float, date and timeInstant (datetime):
    * each variable drives one condition of ws_vartype and is the only one that drops one row.
    * vdouble: combo box, Double >= 20.5 drops A. vfloat: multi-value list, Float in the list drops B.
    * vdate: multi-value list, Date in the list drops D. vdatetime: text input with a default value
    * (not sent here), DateTime <= 2020-05-01 12:00:00 drops F. The expected rows are C and E.
   */
   def 'Para_wsvartype'() {
      def paras = new HashMap<String, String[]>()
      paras.put('vdouble', ['20.5'] as String[])
      paras.put('vfloat', ['1.5', '3.5', '4.5', '5.5', '6.5'] as String[])
      paras.put('vdate', ['2020-01-01', '2020-02-01', '2020-03-01', '2020-05-01', '2020-06-01'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wsvartype', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /*
    * check worksheet databasequery parameter--datetime,integer
    * check sql query with parameter
   */
   def 'Para_basequery'() {
      def paras = new HashMap<String, String[]>()
      paras.put('orderdate', ['2017-03-29 00:00:00','2017-04-14 00:00:00','2017-11-22 00:00:00', '2018-12-10 00:00:00'] as String[])
      paras.put('customer_name', ['%c%'] as String[])
      paras.put('state', ['C'] as String[])
      paras.put('region_id',['2'] as String[])
      paras.put('reseller',['0'] as String[])
      paras.put('>Pid',['3'] as String[])
      paras.put('inPstate',['NJ', 'CA', 'AK'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_basequery', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
      vstest.compareImage(null)
   }

   /**
    * check parameter on complex query. see Bug #60502, Bug #60334
    *
    * The hand-written SQL of ws_basequerySQL does not parse (parseResult=3, its time(...) call is
    * not accepted by the SQL grammar) and MySQL1 has a VPM. Under the default
    * vpm.unparsed.sql.policy=reject, VPM refuses an unparsed query unless the SQL declares the
    * tables it reads, so the first line of that SQL is the comment
    * "-- vpm.tables: orders.orders, orders.contacts, orders.order_details, orders.customers".
    * Do not remove that line. Details: docs/test-gap-assessment/vspara.md, section 4.
    * @return
    */
   def 'Para_basequerysql'() {
      def paras = new HashMap<String, String[]>()
      paras.put('y2004', ['2004-01-01'] as String[])
      paras.put('cid', ['10'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_basequerysql', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /**
    * check defined variable parameter, then use it on SQL and JS formula of ws
    * use script to init it on vs
    * @return
    */
   def 'Para_wsFormulapara'() {
      def paras = new HashMap<String, String[]>()
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_wsFormulapara', caseName)
      vstest.executeVS(null, null)

      expect:
      vstest.compareData(null)
   }

   /*
    check query parameter-condition & having condition
   */
   def 'Para_query'() {
      def paras = new HashMap<String, String[]>()
      paras.put('inPstate', ['NJ', 'NY', 'CA', 'CK', 'FL'] as String[])
      paras.put('>Pcid', ['3'] as String[])
      paras.put('likePcom', ['%a%'] as String[])
      paras.put('inPcom', ['Whittaker & Co, Inc', 'Direct Sales'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_query', caseName)
      vstest.executeVS(paras, null)

     expect:
      vstest.compareData(null)
      vstest.compareImage(null)
   }

   /*
    check query parameter condition with special use, like $(Pcid) <= orders.customers.customer_id
   */
   def 'Para_query2'() {
      def paras = new HashMap<String, String[]>()
      paras.put('Pcid', ['25'] as String[])
      paras.put('PstartTime', ['05:00:00'] as String[])
      paras.put('PendTime', ['07:00:00'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_query2', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
      vstest.compareImage(null)
   }

   /*
    check query parameter-subquery
   */
   def 'Para_sub'() {
      def paras = new HashMap<String, String[]>()
      paras.put('discount', ['0.3'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_sub', caseName)
      vstest.executeVS(paras, null)

     expect:
      vstest.compareData(null)
   }

   /**
    * check vs binding db table which use vpm table. use script to init parameter
    * see Issue #60912, vs have same issue
    */
   def 'Para_vpm1'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_vpm1', caseName)
      vstest.executeVS(null, null)

      expect:
      vstest.compareData(null)
   }

   /**
    * check vs binding query which use vpm table.
    */
   def 'Para_vpm2'() {
      def paras = new HashMap<String, String[]>()
      paras.put('Ppid', ['10'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/para_vpm2', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /**
    * check vs binding ws table which use vpm table. see Issue #60912
    */
   def 'Para_vpm3'() {
      def paras = new HashMap<String, String[]>()
      paras.put('Ppid', ['20'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/para_vpm3', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /*
    check data view parameter--condition
   */
   def 'Para_dataview'() {
      def paras = new HashMap<String, String[]>()
      //table
      paras.put('boolean', ['true'] as String[])
      paras.put('short', ['12369'] as String[])
      paras.put('date', ['2020-10-27', '2020-10-31'] as String[])
      //freehandtable
      paras.put('float', ['23.69', '1258.49'] as String[])
      paras.put('long', ['26000000000'] as String[])
      paras.put('datetime_inrange', ['Last year'] as String[])
      //crosstab
      paras.put('company_startwith', ['D'] as String[])
      paras.put('company_contains', ['Nova Tera'] as String[])
      paras.put('orderdate', ['2018-09-30 12:00:00'] as String[])
      //chart
      paras.put('employee', ['%r%'] as String[])
      paras.put('company', ['Nova Tera'] as String[])

      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_dataview', caseName)
      vstest.executeVS(paras, null)

     expect:
      vstest.compareData(null)
      vstest.compareImage(null)
   }

   /*
    The browser sends "<name>.__type__=<declared type>" only for a hyperlink parameter whose value
    is the text "null" (show-hyperlink.service.ts). Same parameters as Para_dataview, but the
    short, float and long ones are sent as typed null, the way a hyperlink would; each of them
    gives the same data as leaving the parameter out. Data only: the images are not compared.
    The boolean is left as in Para_dataview on purpose: a typed null boolean becomes false
    (Bug #81180, Dev feedback needed), so it is not pinned here.
   */
   def 'Para_dataview_typedNull'() {
      def paras = new HashMap<String, String[]>()
      //table
      paras.put('boolean', ['true'] as String[])
      paras.put('short', ['null'] as String[])
      paras.put('short.__type__', ['short'] as String[])
      paras.put('date', ['2020-10-27', '2020-10-31'] as String[])
      //freehandtable
      paras.put('float', ['null'] as String[])
      paras.put('float.__type__', ['float'] as String[])
      paras.put('long', ['null'] as String[])
      paras.put('long.__type__', ['long'] as String[])
      paras.put('datetime_inrange', ['Last year'] as String[])
      //crosstab
      paras.put('company_startwith', ['D'] as String[])
      paras.put('company_contains', ['Nova Tera'] as String[])
      paras.put('orderdate', ['2018-09-30 12:00:00'] as String[])
      //chart
      paras.put('employee', ['%r%'] as String[])
      paras.put('company', ['Nova Tera'] as String[])

      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_dataview', caseName)
      vstest.executeVS(paras, null)

      expect:
      vstest.compareData(null)
   }

   /*
    check output parameter--condition
   */
   def 'Para_output'() {
      def paras = new HashMap<String, String[]>()
      //table
      paras.put('employee', ['Annie', 'Eric'] as String[])
      paras.put('total', ['10526'] as String[])
      paras.put('id', ['1', '2'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_output', caseName)
      vstest.exportAsPNG(paras, null)

     expect:
     vstest.compareImage(null)
   }

   /*
    check merge parameter--ws condition & element condition
   */
   def 'Para_merge'() {
      def paras = new HashMap<String, String[]>()
      //table
      paras.put('id1', ['14'] as String[])
      paras.put('id2', ['18'] as String[])
      paras.put('company', ['Whittaker & Co, Inc', 'Ubermeyer'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_merge', caseName)
      vstest.exportAsPNG(paras, null)

     expect:
      vstest.compareImage(null)
   }

   /*
    check highlight parameter
   */
   def 'Para_highlight'() {
      def paras = new HashMap<String, String[]>()
      //table
      paras.put('employee', ['Annie', 'Eric'] as String[])
      paras.put('orderdate', ['2017-01-01 00:00:00', '2020-01-01 00:00:00'] as String[])
      paras.put('total', ['106133'] as String[])
      paras.put('date_inrange', ['Last year'] as String[])
      paras.put('company', ['Computer Tech'] as String[])
      paras.put('company_value', ['700'] as String[])
      paras.put('employee_value', ['700'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_highlight', caseName)
      vstest.exportAsPNG(paras, null)

      expect:
         vstest.compareImage()
   }

   /*
    check not input value for parameter
   */
   def 'nullVSTest1'() {
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/nullVSTest1', caseName)
      vstest.executeVS(null, null)
      expect:
         vstest.compareData(null)
   }

   /*
    check NULL value for string parameter
   */
   def 'nullVSTest2'() {
      def paras = new HashMap<String, String[]>()
      paras.put('stringNull', ['NULL'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/nullVSTest2', caseName)
      vstest.executeVS(paras, null)
      expect:
         vstest.compareData(null)
   }

   /*
    text parameter.parametertnames can parse data with format correctly
   */
   def 'Para_textparameter1'() {
      def paras = new HashMap<String, String[]>()
      //table
      paras.put('state', ['CT', 'FL','MA','PA','CO','TX'] as String[])
      paras.put('start_date', ['2020-01-01 00:00:00'] as String[])
      paras.put('end_date', ['2022-01-01 00:00:00'] as String[])
      paras.put('num', ['100000'] as String[])
      paras.put('discount', ['75'] as String[])
      paras.put('total', ['500'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_textparameter1', caseName)
      vstest.exportAsPNG(paras, null)

      expect:
         vstest.compareImage()
   }

   /*
    text parameter.parametertnames from source and onInit parameter can get data correctly
   */
   def 'Para_textparameter2'() {
      def paras = new HashMap<String, String[]>()
      //table
      paras.put('state', ['PA', 'NJ'] as String[])
      paras.put('region', ['USA East'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_textparameter2', caseName)
      vstest.exportAsPNG(paras, null)

      expect:
         vstest.compareImage()
   }

   /*
    check uses selection list or input to pass array values that contains comma
   */
   def 'Para_comma'() {
      def paras = new HashMap<String, String[]>()
      paras.put('company', ['Whittaker & Co, Inc', 'Direct Sales', 'Daycare One', 'Rutgers Bank'] as String[])
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_comma', caseName)
      vstest.exportAsPNG(paras, null)

     expect:
      vstest.compareImage(null)
   }

   /*
    Bug #81110: a Text whose value has text around a multi-select variable (Sum($(Check1)),
    pre $(Check1) post) keeps the previously shown value while it is still selected, and moves
    to the first selected value only when the previous one is deselected. Check1 is a check box
    with the embedded values A and B, nothing selected at first.
    Step 2 sends the selection in list order [A, B], as a script or a bookmark sets it: the
    first selected value is then A, so the bug (falling back to the first selected value)
    shows as Sum(A). Clicks in the viewer send the click order [B, A], which hides the bug.
   */
   def 'Para_dynamicMultiSelect'() {
      given:
      caseName = specificationContext.currentIteration.name
      vstest = new ViewsheetTest('1^128^__NULL__^ParaVS/Para_dynamicMultiSelect', caseName)
      vstest.initVS(null)

      when: 'select B'
      selectCheck1(['B'])

      then:
      texts() == ['Sum(B)', 'pre B post']

      when: 'also select A, the previous value B is still selected'
      selectCheck1(['A', 'B'])

      then:
      texts() == ['Sum(B)', 'pre B post']

      when: 'deselect B, only A is left'
      selectCheck1(['A'])

      then:
      texts() == ['Sum(A)', 'pre A post']

      cleanup:
      vstest?.closeVS()
   }

   /** set the selection of Check1 as the viewer does (VSInputService.singleApplySelection) */
   private static void selectCheck1(List<String> values) {
      vstest.viewsheetResource.applyInput('Check1', values as Object[], vstest.principal)
   }

   /** the texts that Text1 and Text2 show */
   private static List<String> texts() {
      def vs = vstest.viewsheetResource.getRuntimeViewsheet(vstest.principal).getViewsheet()
      ['Text1', 'Text2'].collect { vs.getAssembly(it).getVSAssemblyInfo().getText() }
   }
}
