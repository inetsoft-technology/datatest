package inetsoft.test.mv.cases.topmv

import inetsoft.test.mv.MVTest
import spock.lang.IgnoreRest
import spock.lang.Issue
import spock.lang.Shared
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
class TopMV_AggregateFormulas_Spec extends Specification {
   @Shared def admin

   def setupSpec() {
      MVTest.initHome(this.class.getName())
   }

   def setup() {
      if(admin == null) {
         admin = MVTest.createPrincipal('admin', ['Everyone', 'Administrator'] as String[], new String[0])
      }
   }

   def cleanup() {
      mvtest?.removeMV()
   }

   def 'child has aggregate'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/child has aggregate'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query2|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'parent has aggregate'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/parent has aggregate'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'date group'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/date group'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'date group-none'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/date group-none'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2', 'bk3'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2', 'bk3'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'aggregate col is expression'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/aggregate col is expression'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'aggregate second col is expression'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/aggregate second col is expression'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Copy ofQuery12|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'two columns formula'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/two columns formula'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'aggregate formula'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/aggregate formula'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['distinctcount|TopMV', 'median|TopMV', 'mode|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   //The data precision has changed, with the product's data precision starting to vary from the 3rd decimal place.
   //Variance/StandardDeviation are sample values (#79477), PopulationVariance/PopulationStandardDeviation
   //keep their decimal places (#79479) on DB2.
   @Issue(['https://issues.inetsoft.com/issues/79477', 'https://issues.inetsoft.com/issues/79479'])
   def 'aggregate formula2'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/aggregate formula2'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'both have aggregate'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/both have aggregate'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query2|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'no aggregate'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/no aggregate'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-average'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-average'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-concatenate'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-concatenate'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-convariance'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-convariance'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-correlation'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-correlation'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-std deviation'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-std deviation'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1', 'bk2'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-std deviation pop'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-std deviation pop'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-variance'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-variance'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-variance pop'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-variance pop'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'merge-weighted average'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/merge-weighted average'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query1_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'unmerge-average'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-average'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query3_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'unmerge-concatenate'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-concatenate'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query4_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   // The selection on PAID makes the MV combine the sub-aggregates: wrong covariance with MV since
   // #82375 (#83054); the golden files are the values without MV.
   @Issue('https://issues.inetsoft.com/issues/83054')
   def 'unmerge-convariance'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-convariance'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query3_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   // As unmerge-convariance: correlation NULL with MV since #82375 (#83054).
   @Issue('https://issues.inetsoft.com/issues/83054')
   def 'unmerge-correlation'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-correlation'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query3_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'unmerge-std deviation'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-std deviation'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query3_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'unmerge-std deviation pop'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-std deviation pop'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query3_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'unmerge-variance'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-variance'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query3_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'unmerge-variance pop'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-variance pop'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query3_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   def 'unmerge-weighted average'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/unmerge-weighted average'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, ['(Home)', 'bk1'] as String[], false, true)
      mvtest.createMV(false)
      mvtest.executeVS(null, ['(Home)', 'bk1'] as String[], false, true)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['Query3_O|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   //NTime is a formula column declared Time. Without MV it used to keep the date of NDateTime
   //(2018-12-20 00:02:07) while MV gives the time of day (1970-01-01 00:02:07) (#81682, fixed): both
   //now give the time of day. The expected data is that result.
   @Issue(['https://issues.inetsoft.com/issues/49843', 'https://issues.inetsoft.com/issues/81682'])
   def 'datelevel_none'() {
      given:
      String asset_id = '1^128^__NULL__^topmv/datelevel_none'
      mvtest = new MVTest(asset_id)

      mvtest.executeVSWithoutMV(null, null, false, false)
      mvtest.createMV(false)
      mvtest.executeVS(null, null, false, false)

      expect:
      verifyAll {
         mvtest.getMVHitInfo().containsAll(['EM2_M_GandA|TopMV'])
         mvtest.compareData(false)
         mvtest.compareWithoutMV()
      }
   }

   MVTest mvtest
}
