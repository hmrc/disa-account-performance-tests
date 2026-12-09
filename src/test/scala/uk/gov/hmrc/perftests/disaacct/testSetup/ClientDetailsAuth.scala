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

package uk.gov.hmrc.perftests.disaacct.testSetup

import play.api.libs.json.Json
import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue
import play.api.libs.ws.{StandaloneWSClient, StandaloneWSRequest}
import uk.gov.hmrc.perftests.disaacct.constants.AppConfig.{internalAuthTestToken, internalAuthTokenUrl, runLocal, sessionLoginUrl}
import uk.gov.hmrc.perftests.disaacct.models.{SetupAssertions, SetupFailure}
import uk.gov.hmrc.perftests.disaacct.utils.Constants.{CREATED, NOT_FOUND, OK, UNAUTHORIZED}

import java.util.UUID
import scala.concurrent.Await
import scala.concurrent.duration._

final class ClientDetailsAuth(ws: StandaloneWSClient) extends SetupAssertions {
  private val authorizationHeader = "Authorization"
  private val requestTimeout      = 30.seconds
  private val bearerPattern       = "(?i)^Bearer\\s+\\S+$".r
  private val keyField            = "key"

  def initialiseInternalAuthToken(): String =
    if (runLocal) initialiseLocalInternalAuthToken()
    else
      sys.env
        .get("INTERNAL_AUTH_TOKEN")
        .filter(_.trim.nonEmpty)
        .getOrElse(throw SetupFailure("INTERNAL_AUTH_TOKEN is required for the ASA client-details journey in staging"))

  private def initialiseLocalInternalAuthToken(): String = {
    val token        = internalAuthTestToken
    val tokenRequest = request(internalAuthTokenUrl)

    Await.result(tokenRequest.withHttpHeaders(authorizationHeader -> token).get(), requestTimeout).status match {
      case OK                       => ()
      case UNAUTHORIZED | NOT_FOUND =>
        val payload = Json.obj(
          "token"       -> token,
          "principal"   -> "disa-account-performance-tests",
          "permissions" -> Json.arr(
            Json.obj(
              "resourceType"     -> "disa-account",
              "resourceLocation" -> "client-details",
              "actions"          -> Json.arr("READ")
            )
          )
        )
        val created = Await.result(tokenRequest.post(payload), requestTimeout)
        ensureSetup(created.status == CREATED, s"Registering the ASA test token returned HTTP ${created.status}")
      case status                   => throw SetupFailure(s"Checking the ASA test token returned HTTP $status")
    }

    token
  }

  def createOrganisationUserBearerToken(zReference: String): String = {
    val payload  = Json.obj(
      "credId"             -> UUID.randomUUID().toString,
      "affinityGroup"      -> "Organisation",
      "credentialStrength" -> "strong",
      "credentialRole"     -> "admin",
      "excludeGnapToken"   -> true,
      "enrolments"         -> Json.arr(
        Json.obj(
          keyField      -> "HMRC-DISA-ORG",
          "identifiers" -> Json.arr(Json.obj(keyField -> "ZREF", "value" -> zReference)),
          "state"       -> "Activated"
        )
      )
    )
    val response = Await.result(request(sessionLoginUrl).post(payload), requestTimeout)
    ensureSetup(response.status == CREATED, s"Creating the BTA organisation session returned HTTP ${response.status}")
    response
      .header(authorizationHeader)
      .filter(bearerPattern.matches)
      .getOrElse(throw SetupFailure("BTA organisation session did not return a valid Authorization Bearer header"))
  }

  private def request(url: String): StandaloneWSRequest =
    ws.url(url).withFollowRedirects(false).withRequestTimeout(requestTimeout)
}
