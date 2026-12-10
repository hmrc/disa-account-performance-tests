/*
 * Copyright 2025 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests.disaacct

import akka.actor.ActorSystem
import akka.stream.Materializer
import io.gatling.commons.validation.Success
import play.api.libs.ws.ahc.StandaloneAhcWSClient
import uk.gov.hmrc.performance.simulation.PerformanceTestRunner
import uk.gov.hmrc.perftests.disaacct.AuthRequests.{getAuthLoginStubPage, submitLogin}
import uk.gov.hmrc.perftests.disaacct.ClientDetailsRequests.{getAsaClientDetails, getBtaClientDetails}
import uk.gov.hmrc.perftests.disaacct.LiaisonOfficersRequests._
import uk.gov.hmrc.perftests.disaacct.ChangeInformationRequests._
import OrganisationDetailsChangeRequests._
import ProductInformationChangeRequests._
import uk.gov.hmrc.perftests.disaacct.ChangeOfCircumstancesRequests.getChangeOfCircumstancesPage
import uk.gov.hmrc.perftests.disaacct.SignatoryRequests._
import uk.gov.hmrc.perftests.disaacct.testSetup.ClientDetailsAuth
import uk.gov.hmrc.perftests.disaacct.utils.RandomDataGenerator.generateRandomZReference

import scala.concurrent.Await
import scala.concurrent.duration._

class DisaAcctSimulation extends PerformanceTestRunner {

  setup("ISA-Manager-Account-Signatory-Journey", "ISA Manager Account- DISA Signatory Journey").withRequests(
    getAuthLoginStubPage,
    submitLogin(generateRandomZReference(), "change-information", "signatory@example.com"),
    getChangeInformationPage,
    postSectionSelectionFromChangeInformationSignatoryPage,
    getChangeOfCircumstancesPage,
    getTradingNameChangePage,
    postTradingNamePage,
    getEnterYourOrganisationAddressPage,
    postEnterYourOrganisationAddressPage,
    getOrganisationTelephoneNumberPage,
    postOrganisationTelephoneNumberPage,
    getOrganisationEmailAddressPage,
    postOrganisationEmailAddressPage,
    getEmailVerificationCodePage,
    postEmailVerificationCodePage,
    getISAProductsPage,
    postISAProducts,
    getInnovativeFinancialProductsPage,
    postInnovativeFinancialProducts,
    getPeerToPeerLoansPage,
    postPeerToPeerLoansPlatform,
    getFcaPlatformNumberPage,
    postFcaPlatformNumber,
    getFcaArticlesPage,
    postFcaArticlesPage,
    getAddedLiaisonOfficersPage,
    getRemoveLiaisonOfficersPage,
    postRemoveLiaisonOfficersPage,
    getLiaisonOfficerNamePage,
    postLiaisonOfficerNameFromTheLiaisonOfficerNamePage,
    getLiaisonOfficerEmailPage,
    postEmailAddressFromTheLiaisonOfficerEmailPage,
    getLiaisonOfficerPhoneNumberPage,
    postPhoneNumberFromTheLiaisonOfficerPhoneNumberPage,
    getLiaisonOfficerCommunicationMethodPage,
    postCommunicationMethodFromTheLiaisonOfficerCommunicationPage,
    getCheckAddedLiaisonOfficersCheckYourAnswersPage,
    getCheckLiaisonOfficersDetailPage,
    getChangeLiaisonOfficersNamePage,
    postChangeLiaisonOfficersNamePage,
    getChangeLiaisonOfficersEmailPage,
    postChangeLiaisonOfficersEmailPage,
    getChangeLiaisonOfficersPhoneNumberPage,
    postChangeLiaisonOfficersPhoneNumberPage,
    getChangeLiaisonOfficersCommsPrefPage,
    postChangeLiaisonOfficersCommsPrefPage,
    postAddedLiaisonOfficersPage,
    getAddedSignatoryPage,
    getCheckSignatoryDetailPage,
    getChangeSignatoryNamePage,
    postChangeSignatoryNamePage,
    getChangeSignatoryJobTitlePage,
    postChangeSignatoryJobTitlePage,
    getDeclarationForChanges,
    postDeclarationForChanges,
    getChangesCompletedConfirmation
  )

  setup("ISA-Manager-Account-Non-Signatory-Journey", "ISA Manager Account- DISA NonSignatory Journey").withRequests(
    getAuthLoginStubPage,
    submitLogin(generateRandomZReference(), "change-information", "user@test.com"),
    getChangeInformationPage,
    postSectionSelectionFromChangeInformationNonSignatoryPage,
    getChangeOfCircumstancesPage,
    getTradingNameChangePage,
    postTradingNamePage,
    getEnterYourOrganisationAddressPage,
    postEnterYourOrganisationAddressPage,
    getOrganisationTelephoneNumberPage,
    postOrganisationTelephoneNumberPage,
    getOrganisationEmailAddressPage,
    postOrganisationEmailAddressPage,
    getEmailVerificationCodePage,
    postEmailVerificationCodePage,
    getAddedLiaisonOfficersPage,
    getRemoveLiaisonOfficersPage,
    postRemoveLiaisonOfficersPage,
    getLiaisonOfficerNamePage,
    postLiaisonOfficerNameFromTheLiaisonOfficerNamePage,
    getLiaisonOfficerEmailPage,
    postEmailAddressFromTheLiaisonOfficerEmailPage,
    getLiaisonOfficerPhoneNumberPage,
    postPhoneNumberFromTheLiaisonOfficerPhoneNumberPage,
    getLiaisonOfficerCommunicationMethodPage,
    postCommunicationMethodFromTheLiaisonOfficerCommunicationPage,
    getCheckAddedLiaisonOfficersCheckYourAnswersPage,
    getCheckLiaisonOfficersDetailPage,
    getChangeLiaisonOfficersNamePage,
    postChangeLiaisonOfficersNamePage,
    getChangeLiaisonOfficersEmailPage,
    postChangeLiaisonOfficersEmailPage,
    getChangeLiaisonOfficersPhoneNumberPage,
    postChangeLiaisonOfficersPhoneNumberPage,
    getChangeLiaisonOfficersCommsPrefPage,
    postChangeLiaisonOfficersCommsPrefPage,
    postAddedLiaisonOfficersPage,
    getDeclarationForChanges,
    postDeclarationForChanges,
    getChangesCompletedConfirmation
  )

  private val asaClientDetailsPart = "ISA-Manager-Account-Client-Details-ASA-Journey"
  private val btaClientDetailsPart = "ISA-Manager-Account-Client-Details-BTA-Journey"
  private val clientDetailsZRef    = "Z1234"
  private val selectedParts        = definitions(labels).flatMap(_.parts).toSet
  private val runAsaClientDetails  = selectedParts.contains(asaClientDetailsPart)
  private val runBtaClientDetails  = selectedParts.contains(btaClientDetailsPart)
  private var asaToken             = ""
  private var btaBearerToken       = ""

  before {
    implicit val system: ActorSystem = ActorSystem("client-details-test-setup")
    try {
      implicit val materializer: Materializer = Materializer(system)
      val ws                                  = StandaloneAhcWSClient()
      try {
        val auth = new ClientDetailsAuth(ws)
        if (runAsaClientDetails) {
          asaToken = auth.initialiseInternalAuthToken()
        }
        if (runBtaClientDetails) {
          btaBearerToken = auth.createOrganisationUserBearerToken(clientDetailsZRef)
        }
      } finally ws.close()
    } finally Await.ready(system.terminate(), 10.seconds)
  }

  if (runAsaClientDetails) {
    setup(asaClientDetailsPart, "ASA client details")
      .withRequests(getAsaClientDetails(clientDetailsZRef, _ => Success(asaToken)))
  }
  if (runBtaClientDetails) {
    setup(btaClientDetailsPart, "BTA client details")
      .withRequests(getBtaClientDetails(clientDetailsZRef, _ => Success(btaBearerToken)))
  }

  runSimulation()

}
