# UniConnect Automation Framework

UI test automation suite for the UniConnect web application, built with Java, Selenium, Cucumber and TestNG and driven by Maven.

## Overview

The framework executes the UI scenarios selected from the UniConnect test case workbook (v6) against a running instance of the application. Each scenario is written in Gherkin and tagged with its test case ID, so the executable tests map one to one onto the documented cases.

Design and structure:

- Page Object Model: every screen has a page class holding its locators and actions, so a UI change is fixed in one place.
- Cucumber feature files describe the scenarios in business language; step definitions hold the implementation.
- TestNG runs the suite through a single Cucumber runner.
- Tags (`@UC-M-025`, `@smoke`) select subsets for a quick check or a single case.

Current result: 23 scenarios, all passing on Chrome, Microsoft Edge and Firefox (headless). The suite targets the QA build of the application; the address is set in `config.properties` and can be changed with `-DbaseUrl`.

## Tech stack

| Component | Version | Role |
|---|---|---|
| Java | 11 | Language and runtime |
| Selenium WebDriver | 4.27.0 | Browser automation; Selenium Manager resolves the matching driver automatically |
| Cucumber | 7.20.1 | BDD feature files, step definitions, HTML and JSON reports |
| TestNG | 7.9.0 | Test runner |
| Maven | 3.9+ | Build, dependency management, test execution |
| Page Object Model | - | Structural pattern for page classes |

## Project structure

```
uniconnect-automation/
├── pom.xml                              Dependencies, Surefire configuration, default properties
├── mvnw / mvnw.cmd                      Maven wrapper, so no Maven installation is needed
├── Jenkinsfile                          Pipeline for a Unix-like Jenkins agent
├── Jenkinsfile.windows                  Pipeline for a Windows Jenkins agent
├── docs/
│   └── JENKINS.md                       Jenkins setup and job configuration
├── scripts/
│   └── run-tests.sh                     Starts the application, runs the suite, stops the application
└── src/test/
    ├── java/uniconnect/
    │   ├── config/Config.java            Reads settings; -D options override config.properties
    │   ├── pages/                        Page objects (BasePage, LoginPage, CatalogPage, WorkspacePage)
    │   ├── steps/                        Step definitions and Hooks (browser setup, teardown, failure screenshots)
    │   ├── runners/TestRunner.java       Cucumber entry point and report paths
    │   └── utils/DriverFactory.java      Creates the requested browser
    └── resources/
        ├── config.properties            Target address and the QA fixture accounts (see Configuration)
        └── features/                     Gherkin scenarios: public_navigation, authentication, catalogue
```

## Test coverage

23 scenarios across three feature files.

| Feature | Case IDs | Scenarios |
|---|---|---|
| Public navigation | UC-M-001, 002, 003, 004, 005, 006 | Home page, catalogue, sign-in navigation, sign-up navigation, unknown URL, guest course join |
| Authentication and sessions | UC-M-014 | Login for each role (student, instructor, admin) |
| | UC-M-019 | Wrong password; unknown email |
| | UC-M-021 | Malformed email and short password keep the login button disabled |
| | UC-M-023 | Session survives a page reload |
| | UC-M-024 | Logout protection (back navigation) |
| | UC-M-025 | Guest cannot open a protected route |
| | UC-M-026 | Student cannot open admin and instructor pages |
| | UC-M-027 | Pending instructor is blocked |
| Catalogue search | UC-M-028 | Search by course code; search by course name |
| | UC-M-032 | No matching courses message |
| | UC-M-034 | Clear filters restores the catalogue |

UC-M-024 is covered here rather than in the manual workbook, because it needs a real browser session.

## Prerequisites

- Java 11 or newer (`java -version`)
- Chrome, Microsoft Edge or Firefox installed (any one is enough for a single run)

Maven is not required: the wrapper in this repository downloads it on first use.

## Quick start

Run the suite from this folder:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

The target address and the accounts are already set in `src/test/resources/config.properties`, so nothing else has to be installed or started. The first run downloads Maven and the dependencies, which takes a few minutes; later runs start immediately.

## Running options

| Option | Default | Purpose |
|---|---|---|
| `-Dbrowser=chrome\|edge\|firefox` | `chrome` | Browser used for the run |
| `-Dheadless=false` | `true` | Show the browser window |
| `-DbaseUrl=<address>` | the address in `config.properties` | Application under test |
| `-Dcucumber.filter.tags="@smoke"` | all scenarios | Run a tagged subset; `"@UC-M-025"` runs a single case |
| `-DbrowserBinary=/path/to/browser` | not set | Browser installed in a non-default location |
| `-Dcucumber.features=src/test/resources/features/catalogue.feature` | all features | Run one feature file |
| `-Dwebdriver.gecko.driver` / `-Dwebdriver.edge.driver` | not set | Driver path when the machine has no internet access for Selenium Manager |

Examples:

```bash
./mvnw test -Dheadless=false
./mvnw test -Dbrowser=firefox
./mvnw test -Dcucumber.filter.tags="@smoke"
./mvnw test -Dbrowser=edge -DbrowserBinary="C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"
```

A full run takes roughly two to eight minutes depending on the browser and the machine, because every scenario opens its own browser session.

## Reports

- `target/reports/cucumber-report.html` - scenario level HTML report, with a screenshot attached to any failed scenario.
- `target/reports/cucumber.json` - machine readable results.
- `target/surefire-reports/` - TestNG/Surefire XML and text output, used by the JUnit view in Jenkins.

The HTML report does not record which browser produced it. Copy it after each run if you need one report per browser:

```bash
./mvnw test -Dbrowser=firefox && cp target/reports/cucumber-report.html target/reports/cucumber-report-firefox.html
```

## Adding a new test

1. Add a scenario to a feature file under `src/test/resources/features`, tagged with its case ID.
2. If the scenario uses a new sentence, add the matching method in `src/test/java/uniconnect/steps`.
3. If it touches a new screen, add a page class under `src/test/java/uniconnect/pages` and keep its locators there.

## Continuous integration

Two pipeline definitions are included:

- `Jenkinsfile` for a Unix-like agent (Linux, WSL, Docker).
- `Jenkinsfile.windows` for a Jenkins agent running on Windows.

Both accept the browser, base URL, tag filter and an optional application directory as build parameters, publish the Cucumber report as a build artifact and the Surefire results as a JUnit report. Setup steps are in `docs/JENKINS.md`.

The pipeline definitions are provided and reviewed but have not yet been executed against a live Jenkins instance.

## Configuration

Settings are resolved in this order, first match wins:

1. A `-D` system property, for example `-DbaseUrl=https://unicomnect-test.vercel.app`.
2. The file `src/test/resources/config.properties`.
3. An environment variable named `QA_` followed by the key in upper case with dots replaced by underscores, for example `QA_PASSWORD`.
4. The built-in default.

`config.properties` is committed with the address of the deployed QA build and the seven fixture accounts of its isolated testing database. They are test accounts with fictional data, not production credentials. Any value can be overridden per run with a `-D` option or a `QA_` environment variable, which is how the suite is pointed at another instance.

| Key | Environment variable | Purpose |
|---|---|---|
| `password` | `QA_PASSWORD` | Password of the QA fixture accounts |
| `student.email` | `QA_STUDENT_EMAIL` | Student account |
| `instructor.email` | `QA_INSTRUCTOR_EMAIL` | Instructor account |
| `admin.email` | `QA_ADMIN_EMAIL` | Admin account |
| `pending.email` | `QA_PENDING_EMAIL` | Pending instructor account |
| `timeout.seconds` | `QA_TIMEOUT_SECONDS` | Wait timeout, default 10 |
| `baseUrl` | `QA_BASEURL` | Application address |
| `browser` | `QA_BROWSER` | Browser, default chrome |
| `headless` | `QA_HEADLESS` | Headless mode, default true |

## Notes and known limitations

- The default target is the deployed QA build at `https://unicomnect-test.vercel.app`. Point it elsewhere with `-DbaseUrl`.
- Coverage is UI only. API cases are maintained in the Postman collection, and performance checks in the JMeter plan, outside this repository.
- Each scenario starts and closes its own browser session, which keeps scenarios independent and makes the full run longer.
- The framework has been executed on Chrome, Edge and Firefox in headless mode.
