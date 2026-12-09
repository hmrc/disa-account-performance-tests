/*
 * Copyright 2023 HM Revenue & Customs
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

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder
import uk.gov.hmrc.performance.conf.ServicesConfiguration
import uk.gov.hmrc.perftests.disaacct.constants.AppConfig.{authWizardUrl, disaBaseUrl}
import uk.gov.hmrc.perftests.disaacct.utils.Constants.{INTERNAL_SERVER_ERROR, NOT_FOUND, OK, SEE_OTHER}

object AuthRequests extends ServicesConfiguration {

  val redirectionBaseUrl: String = s"$disaBaseUrl/manage-isas-account/manage-isas"

  val getAuthLoginStubPage: HttpRequestBuilder =
    http("Get auth login stub page")
      .get(authWizardUrl)
      .check(status.is(OK))

  def submitLogin(zrefValue: String, redirectionUrl: String, email: String): HttpRequestBuilder =
    http("Sign in as an ISA Manager")
      .post(authWizardUrl)
      .formParam("redirectionUrl", s"$redirectionBaseUrl$redirectionUrl")
      .formParam("credentialStrength", "strong")
      .formParam("authorityId", "")
      .formParam("confidenceLevel", "50")
      .formParam("enrolment[0].state", "Activated")
      .formParam("affinityGroup", "Organisation")
      .formParam("enrolment[0].name", "HMRC-DISA-ORG")
      .formParam("enrolment[0].taxIdentifier[0].name", "ZREF")
      .formParam("enrolment[0].taxIdentifier[0].value", zrefValue)
      .formParam("email", email)
      .check(status.is(SEE_OTHER), status.not(NOT_FOUND), status.not(INTERNAL_SERVER_ERROR))
}
