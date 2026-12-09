# disa-account-performance-tests

Performance tests for `disa-account-frontend` and the `disa-account` client-details endpoints, using [performance-test-runner](https://github.com/hmrc/performance-test-runner).

## Pre-requisites

### Services

Start Mongo Docker container following instructions from the [MDTP Handbook](https://docs.tax.service.gov.uk/mdtp-handbook/documentation/developer-set-up/set-up-mongodb.html).

Start `DISA_ALL` services as follows:

```bash
sm2 --start DISA_ALL
```

For local runs, use a `disa-account` build on port `12105` that exposes
`/disa-account/client-details/agent-services/:zref`. The client-details journeys
also use the local `internal-auth` test-only routes and `auth-login-api`.

### Logging

The default log level for all HTTP requests is set to `WARN`. Configure [logback.xml](src/test/resources/logback.xml) to update this if required.

### WARNING :warning:

Do **NOT** run a full performance test against staging from your local machine. Use
[Performance Jenkins](https://performance.tools.staging.tax.service.gov.uk).

## Tests

Run all four journeys locally with one user per journey: signatory and
non-signatory account maintenance, ASA client details, and BTA client details.

```bash
./smoke-run-tests.sh
```

Run formatting checks and the full local performance test at the loads in `journeys.conf`:

```bash
./local-run-tests.sh
```

For the client-details journeys, authentication setup runs before request timing.
ASA reuses or registers its local internal-auth test token, and BTA reuses a
session created for the organisation enrolled with `Z1234`.

### Staging

The `DISA/disa-account-performance-tests` job runs all four journeys against staging.
Enable `run_smoke_test` to run one user per journey.

The deployed `disa-account` must expose both client-details routes. ASA sends
Jenkins's injected `INTERNAL_AUTH_TOKEN` as the `Authorization` header. The
`performance-jenkins` service principal needs `READ` on `disa-account` /
`client-details`. BTA creates its `Z1234` organisation session through staging
`auth-login-api`.

## Scalafmt

Format Scala and sbt files and compile the test suite before committing:

```bash
sbt precommit
```

Check all project files are formatted as expected as follows:

```bash
sbt scalafmtCheckAll scalafmtSbtCheck
```

Format `*.sbt` and `project/*.scala` files as follows:

```bash
sbt scalafmtSbt
```

Format all project files as follows:

```bash
sbt scalafmtAll
```

## License

This code is open source software licensed under the [Apache 2.0 License]("http://www.apache.org/licenses/LICENSE-2.0.html").
