package inetsoft.test.worksheet.cases

import inetsoft.test.modules.WorksheetTest
import inetsoft.test.core.DatatestBaseConfiguration
import inetsoft.test.core.DatatestSpringDuplicateFixConfiguration
import inetsoft.test.IntegrationTestConfiguration
import inetsoft.test.ConfigurationContextInitializer
import inetsoft.test.SreeHome
import inetsoft.test.SreeProperty
import org.springframework.test.context.ContextConfiguration
import spock.lang.Specification

/**
 * The daylight saving pairs of WSPair_Spec (same comparison, same ALLOWED): timestamps around the 2021 daylight saving
 * changes of America/New_York (02:00-02:59 on 2021-03-14 do not exist, 01:00-01:59 on 2021-11-07 happen twice), read
 * with that JVM time zone.
 *
 * The time zone must be set before the JVM reads any date from a database: switched later, the pushed conditions are
 * shifted by the difference to the previous zone (something created earlier keeps the old zone; not traced), so the
 * pairs fail whenever another case ran before in the same JVM. That is why this is a spec of its own and the dbmatrix
 * module runs every spec class in a new JVM (reuseForks=false).
 */
@ContextConfiguration(classes = [DatatestBaseConfiguration, IntegrationTestConfiguration, DatatestSpringDuplicateFixConfiguration], initializers = [ConfigurationContextInitializer])
@SreeHome(
   security = true,
   properties = [
      @SreeProperty(name = 'security.enabled', value = 'true'),
      @SreeProperty(name = 'security.login.orgLocation', value = 'domain')
   ]
)
class WSPairDst_Spec extends Specification {
   static WorksheetTest wstest
   static String caseName
   static TimeZone saved

   def setupSpec() {
      saved = TimeZone.getDefault()
      TimeZone.setDefault(TimeZone.getTimeZone('America/New_York'))
      WorksheetTest.initHome(this.class.getName())
   }

   def cleanupSpec() {
      TimeZone.setDefault(saved)
   }

   def 'pairDst_#db' () {
      caseName = 'pairDst_' + db
      wstest = new WorksheetTest(caseName)
      wstest.exportMergePlan = true
      wstest.executeWS('1^2^__NULL__^DB/pairDst1_' + db, null, null)
      List<String> problems = WSPair_Spec.summarize(wstest, db, 'pairDst1_' + db)

      expect:
      wstest.compareData(null)
      problems.isEmpty()

      where:
      db << WSPair_Spec.runDbs()
   }
}
