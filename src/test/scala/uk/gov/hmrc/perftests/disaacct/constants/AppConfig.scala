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

package uk.gov.hmrc.perftests.disaacct.constants

import uk.gov.hmrc.performance.conf.ServicesConfiguration

object AppConfig extends ServicesConfiguration {
  val disaBaseUrl: String   = baseUrlFor("disa-account-frontend")
  val disaRoute: String     = "/manage-isas-account"
  val authWizardUrl: String = s"${baseUrlFor("auth-login-stub")}/auth-login-stub/gg-sign-in"

  lazy val clientDetailsUrl: String      = s"${baseUrlFor("disa-account")}/disa-account/client-details"
  lazy val sessionLoginUrl: String       = s"${baseUrlFor("auth-login-api")}/government-gateway/session/login"
  lazy val internalAuthTokenUrl: String  = s"${baseUrlFor("internal-auth")}/test-only/token"
  lazy val internalAuthTestToken: String = readProperty("services.internal-auth.testToken")
}
