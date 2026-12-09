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

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder
import uk.gov.hmrc.performance.conf.ServicesConfiguration
import uk.gov.hmrc.perftests.disaacct.constants.AppConfig.{disaBaseUrl, disaRoute}
import uk.gov.hmrc.perftests.disaacct.utils.Constants.{OK, SEE_OTHER}

object ChangeInformationRequests extends ServicesConfiguration {

  val getChangeInformationPage: HttpRequestBuilder =
    http("Get Change Information Page")
      .get(s"$disaBaseUrl$disaRoute/change-information")
      .check(status.is(OK))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  val postSectionSelectionFromChangeInformationSignatoryPage: HttpRequestBuilder =
    http("Post section selection From ChangeInformation Signatory Page")
      .post(s"$disaBaseUrl$disaRoute/change-information": String)
      .formParam("value[0]", "organisationInformation")
      .formParam("value[1]", "isaProductInformation")
      .formParam("value[2]", "authorisedUsers")
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(SEE_OTHER))
      .check(header("location").is(s"$disaRoute/change-of-circumstances").saveAs("ChangeOfCircumstancesSignatoryPage"))

  val postSectionSelectionFromChangeInformationNonSignatoryPage: HttpRequestBuilder =
    http("Post section selection From ChangeInformation NonSignatory Page")
      .post(s"$disaBaseUrl$disaRoute/change-information": String)
      .formParam("value[0]", "organisationInformation")
      .formParam("value[1]", "authorisedUsers")
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(SEE_OTHER))
      .check(
        header("location").is(s"$disaRoute/change-of-circumstances").saveAs("ChangeOfCircumstancesNonSignatoryPage")
      )

  val getDeclarationForChanges: HttpRequestBuilder =
    http("Get Declaration For Isa Managers Page")
      .get(s"$disaBaseUrl$disaRoute/declaration-for-changes": String)
      .check(status.is(OK))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  val postDeclarationForChanges: HttpRequestBuilder =
    http("Post Declaration For Changes")
      .post(s"$disaBaseUrl$disaRoute/declaration-for-changes": String)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(SEE_OTHER))

  val getChangesCompletedConfirmation: HttpRequestBuilder =
    http("Get Changes Completed Confirmation Page")
      .get(s"$disaBaseUrl$disaRoute/changes-completed": String)
      .check(status.is(OK))
}
