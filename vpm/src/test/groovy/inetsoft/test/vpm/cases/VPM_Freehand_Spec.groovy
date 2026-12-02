package inetsoft.test.vpm.cases

import inetsoft.sree.security.SRPrincipal
import inetsoft.test.modules.VPMTest
import spock.lang.Shared
import spock.lang.Specification
import inetsoft.analytic.composition.ViewsheetService
import inetsoft.test.core.DatatestBaseConfiguration
import inetsoft.test.core.DatatestSpringDuplicateFixConfiguration
import inetsoft.test.IntegrationTestConfiguration
import inetsoft.test.ConfigurationContextInitializer
import inetsoft.test.SreeHome
import inetsoft.test.SreeProperty
import inetsoft.web.portal.data.DatabaseDatasourcesController
import inetsoft.web.viewsheet.controller.OpenViewsheetController
import inetsoft.web.viewsheet.model.RuntimeViewsheetRef
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.ContextConfiguration

/**
 * A Freehand table over a source protected by a VPM. A Freehand table runs on one of two paths: a
 * temp crosstab (quick path), or the detail table when something forces the script path. The
 * hidden columns and the row conditions of a VPM must hold on both, so each user sees the same
 * rows from both paths.
 *
 * VPM/VPM_VS_Assemblies has a Freehand table on the worksheet lm (group CITY, Sum of CUSTOMER_ID);
 * the VPM hides CITY and CUSTOMER_ID for everyone but admin. VPM/VPM_Freehand_Script1 is the same vs
 * with the sort of the group cell CITY set to original order, which sends the table through the
 * script path.
 */
@ContextConfiguration(classes = [DatatestBaseConfiguration, IntegrationTestConfiguration, DatatestSpringDuplicateFixConfiguration], initializers = [ConfigurationContextInitializer])
@SreeHome(
   security = true,
   properties = [
      @SreeProperty(name = 'security.enabled', value = 'true'),
      @SreeProperty(name = 'security.login.orgLocation', value = 'domain')
   ]
)
class VPM_Freehand_Spec extends Specification {

   @Autowired ViewsheetService viewsheetService
   @Autowired OpenViewsheetController openViewsheetController
   @Autowired RuntimeViewsheetRef runtimeViewsheetRef
   @Autowired DatabaseDatasourcesController databaseDatasourcesController

   @Shared SRPrincipal admin
   @Shared SRPrincipal guest
   @Shared SRPrincipal user0
   @Shared SRPrincipal NJ
   @Shared SRPrincipal NY

   def setup() {
      VPMTest.initHome(viewsheetService, openViewsheetController, runtimeViewsheetRef,
         databaseDatasourcesController)

      admin = VPMTest.createPrincipal('admin', ['Everyone', 'Administrator', 'Special'] as String[], [] as String[])
      guest = VPMTest.createPrincipal('guest', ['Everyone'] as String[], [] as String[])
      user0 = VPMTest.createPrincipal('user0', ['Everyone'] as String[], [] as String[])
      NJ = VPMTest.createPrincipal('NJ', ['Everyone', 'Special'] as String[], ['NN'] as String[])
      NY = VPMTest.createPrincipal('NY', ['Everyone'] as String[], ['NN'] as String[])
   }

   /**
    * The same Freehand table on the quick path and on the script path, for five users.
    *
    * admin: the two paths are compared, 15 groups (16 rows with the header) on both. For every other user the VPM hides the group
    * column CITY and the summary column CUSTOMER_ID, so no temp crosstab can be built and the original vs
    * falls back to the script path as well (the debug log of CalcTableVSAQuery says "Use detail table"):
    * for them both runs are script runs, and the spec checks that the table shows only its header row, i.e.
    * that the hidden columns do not leak.
    */
   def 'quick path and script path under a VPM'() {
      given:
      File root = new File(new File(this.getClass().getResource('/expectData').getPath()).getParent(),
                           'exportData' + File.separator + 'VPM')
      def names = ['admin', 'guest', 'user0', 'NJ', 'NY']
      // VPMTest.executeVS only prints an export that fails; a file of an earlier run would be read instead
      ['VPM_VS_Assemblies', 'VPM_Freehand_Script1'].each { dir ->
         names.each { new File(root, dir + File.separator + it + '_FreehandTable1.txt').delete() }
      }
      def users = [admin, guest, user0, NJ, NY]
      // VPMTest keeps the asset id in a static field, so a second VPMTest replaces the first one's:
      // run one vs for every user before the next is created
      def quick = new VPMTest('1^128^__NULL__^VPM/VPM_VS_Assemblies')
      users.each { quick.executeVS(it, null) }
      def script = new VPMTest('1^128^__NULL__^VPM/VPM_Freehand_Script1')
      users.each { script.executeVS(it, null) }

      when:
      def problems = []
      def quickRows = [:]
      def scriptRows = [:]

      names.each { user ->
         quickRows[user] = rows(new File(root, 'VPM_VS_Assemblies' + File.separator + user + '_FreehandTable1.txt'))
         scriptRows[user] = rows(new File(root, 'VPM_Freehand_Script1' + File.separator + user + '_FreehandTable1.txt'))

         if(quickRows[user] != scriptRows[user]) {
            problems << (user + ': quick ' + quickRows[user].size() + ' rows, script ' + scriptRows[user].size() +
               ' rows; only quick: ' + (quickRows[user] - scriptRows[user]).take(5) + '; only script: ' +
               (scriptRows[user] - quickRows[user]).take(5))
         }
      }

      then:
      problems.isEmpty()
      quickRows['admin'].size() == 16 && scriptRows['admin'].size() == 16
      // only the header row (the columns of RESELLER); no city and no customer id.
      // 'NULL, false, true' is that header row as the export writes it: if the export format of the header
      // changes, update it here.
      ['guest', 'user0', 'NJ', 'NY'].each {
         assert quickRows[it] == ['NULL, false, true'] :
            it + ': quick path exported ' + quickRows[it] + ', expected only the header row [NULL, false, true]'
         assert scriptRows[it] == ['NULL, false, true'] :
            it + ': script path exported ' + scriptRows[it] + ', expected only the header row [NULL, false, true]'
      }
   }

   /** The lines of an exported table without the size line, sorted (the two paths order the groups differently). */
   private static List<String> rows(File file) {
      assert file.exists(), 'not exported: ' + file
      return file.readLines().drop(1).findAll { !it.trim().isEmpty() }.sort()
   }
}
