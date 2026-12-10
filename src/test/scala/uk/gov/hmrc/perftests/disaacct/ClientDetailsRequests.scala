/*
 * Copyright 2026 HM Revenue & Customs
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
import io.gatling.core.session.Expression
import io.gatling.http.HeaderNames.Authorization
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder
import uk.gov.hmrc.perftests.disaacct.constants.AppConfig.clientDetailsUrl
import uk.gov.hmrc.perftests.disaacct.utils.Constants.OK

object ClientDetailsRequests {
  def getAsaClientDetails(zReference: String, token: Expression[String]): HttpRequestBuilder =
    http("Get ASA client details")
      .get(s"$clientDetailsUrl/agent-services/$zReference")
      .header(Authorization, token)
      .check(
        status.is(OK),
        jsonPath("$.businessName").ofType[String].exists,
        jsonPath("$.fcaNumber").ofType[String].exists
      )

  def getBtaClientDetails(zReference: String, bearerToken: Expression[String]): HttpRequestBuilder =
    http("Get BTA client details")
      .get(s"$clientDetailsUrl/business-tax-account/$zReference")
      .header(Authorization, bearerToken)
      .check(status.is(OK), jsonPath("$.organisationDetails.zRefNumber").ofType[String].is(zReference))
}
