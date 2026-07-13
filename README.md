# Enterprise QA Automation Framework

A production-ready, enterprise-grade UI test automation framework built with **Selenium 4**, **TestNG 7**, and **Java 17**. Designed for parallel execution, data-driven testing, multi-layered reporting, and zero-friction CI/CD integration.

---

## Table of Contents

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Folder Structure](#folder-structure)
4. [Technology Stack](#technology-stack)
5. [Installation](#installation)
6. [Execution](#execution)
7. [Parallel Execution](#parallel-execution)
8. [Reporting](#reporting)
9. [Screenshots](#screenshots)
10. [CI/CD](#cicd)
11. [Future Improvements](#future-improvements)
12. [Contributing](#contributing)
13. [License](#license)

---

## Overview

This framework automates end-to-end UI tests against [SauceDemo](https://www.saucedemo.com) — a purpose-built Selenium practice application. It covers login, inventory, cart, and checkout flows using a fully data-driven approach with zero hardcoded test values.

Key capabilities:

- **Page Object Model** — every page is a self-contained class; tests never touch locators directly
- **Thread-safe parallel execution** — `ThreadLocal<WebDriver>` ensures each test thread owns its own browser instance
- **Data-driven testing** — test data sourced from Excel (`.xlsx`) and JSON; rows with `Execute=No` are skipped without code changes
- **Dual reporting** — Extent Reports (HTML) and Allure Reports generated on every run
- **Automatic retry** — flaky tests are retried up to `retry.count` times before being marked failed
- **Structured logging** — Log4j2 with rolling file appenders; every step logged to console, file, and HTML report simultaneously

---

## Architecture

### Layer Diagram

```mermaid
graph TD
    A[Test Layer<br/>tests/ · dataproviders/] --> B[Page Layer<br/>pages/]
    B --> C[Base Layer<br/>base/BasePage · BaseTest]
    C --> D[Infrastructure]
    C --> E[Utilities]

    D --> D1[config/ConfigReader]
    D --> D2[base/DriverFactory]
    D --> D3[listeners/TestListener]
    D --> D4[listeners/RetryListener]
    D --> D5[reports/ExtentReportManager]

    E --> E1[utilities/WaitUtils]
    E --> E2[utilities/ScreenshotUtils]
    E --> E3[utilities/ExcelUtils]
    E --> E4[utilities/JsonUtils]
    E --> E5[utilities/DateUtils]
```

### Request Flow — Single Test Method

```mermaid
sequenceDiagram
    participant TNG  as TestNG Runner
    participant BT   as BaseTest
    participant DF   as DriverFactory
    participant PG   as Page Object
    participant TL   as TestListener
    participant EXT  as ExtentReportManager
    participant AL   as Allure

    TNG->>TL: onTestStart()
    TL->>EXT: createTest(name, description)
    TNG->>BT: @BeforeMethod setUp()
    BT->>DF: initDriver()
    DF-->>BT: ThreadLocal<WebDriver> bound
    BT->>DF: getDriver().get(appUrl)
    TNG->>BT: @Test method
    BT->>PG: page interactions
    PG-->>BT: result / assertion
    TNG->>TL: onTestSuccess() / onTestFailure()
    TL->>EXT: pass() / fail() + attachScreenshot()
    TL->>AL: updateTestCase(PASSED/FAILED)
    TNG->>BT: @AfterMethod tearDown()
    BT->>DF: quitDriver()
    DF-->>BT: ThreadLocal removed
```

### Retry Flow

```mermaid
flowchart LR
    A[Test Fails] --> B{retryCount < retry.count?}
    B -- Yes --> C[Increment retryCount\nRe-run test]
    C --> A
    B -- No --> D[Mark FAILED\nCapture screenshot\nLog stack trace]
```

### Data Provider Flow

```mermaid
flowchart TD
    A[DataProvider called] --> B{Source}
    B -- JSON --> C[JsonUtils.readValue\nusers.json → UserData]
    B -- Excel --> D[ExcelUtils.readSheet\ntestdata.xlsx → List of Maps]
    C --> E[Filter by role / active flag]
    D --> F[Filter Execute = Yes]
    E --> G[Object[][] to TestNG]
    F --> G
    G --> H[Test method receives typed params]
```

---

## Folder Structure

```
enterprise-qa-automation-framework/
│
├── .github/
│   └── workflows/
│       └── qa-automation.yml          # GitHub Actions CI pipeline
│
├── src/
│   ├── main/java/
│   │   ├── base/
│   │   │   ├── BaseTest.java          # @BeforeMethod/@AfterMethod, logStep()
│   │   │   └── DriverFactory.java     # ThreadLocal<WebDriver>, browser factory
│   │   ├── config/
│   │   │   └── ConfigReader.java      # Singleton, system-property override
│   │   ├── constants/
│   │   │   └── FrameworkConstants.java
│   │   ├── enums/
│   │   │   ├── BrowserType.java       # CHROME, FIREFOX, EDGE
│   │   │   └── LogType.java           # INFO, PASS, FAIL, SKIP, WARNING
│   │   ├── exceptions/
│   │   │   └── FrameworkException.java
│   │   ├── listeners/
│   │   │   ├── TestListener.java      # ISuiteListener + ITestListener
│   │   │   └── RetryListener.java     # IRetryAnalyzer + IAnnotationTransformer
│   │   ├── models/
│   │   │   ├── User.java              # Jackson POJO — SauceDemo user
│   │   │   ├── UserData.java          # Root wrapper, findByRole(), getActiveUsers()
│   │   │   └── CheckoutData.java      # Typed checkout row from Excel
│   │   ├── pages/
│   │   │   ├── LoginPage.java
│   │   │   ├── InventoryPage.java
│   │   │   ├── CartPage.java
│   │   │   └── CheckoutPage.java
│   │   ├── reports/
│   │   │   └── ExtentReportManager.java  # volatile ExtentReports + ThreadLocal<ExtentTest>
│   │   └── utilities/
│   │       ├── DateUtils.java
│   │       ├── ExcelUtils.java        # Apache POI — readSheet/readRow/readColumn
│   │       ├── JsonUtils.java         # Jackson — readValue/toJson
│   │       ├── RandomDataGenerator.java
│   │       ├── ScreenshotUtils.java   # capture/captureOnFailure/captureOnPass
│   │       └── WaitUtils.java         # FluentWait factory, visibility/clickability waits
│   │
│   └── test/
│       ├── java/
│       │   ├── dataproviders/
│       │   │   ├── LoginDataProvider.java   # 5 providers — JSON + Excel
│       │   │   ├── CartDataProvider.java    # Excel, Execute=Yes filter
│       │   │   └── CheckoutDataProvider.java # Excel, success/validation split
│       │   └── tests/
│       │       ├── LoginTests.java
│       │       ├── CartTests.java
│       │       └── CheckoutTests.java
│       └── resources/
│           ├── config.properties       # All runtime configuration
│           ├── log4j2.xml              # Rolling file + console appenders
│           ├── testng.xml              # Suite definition, listeners, parallel config
│           ├── users.json              # SauceDemo user credentials (6 roles)
│           └── testdata.xlsx           # 3 sheets: LoginTests, CartTests, CheckoutTests
│
├── screenshots/                        # PNG captures — timestamped, parallel-safe
├── reports/                            # Extent HTML reports
├── logs/                               # automation.log (rolling 10 MB) + errors.log
├── allure-results/                     # Raw Allure JSON results (target/allure-results)
├── allure-report/                      # Generated Allure HTML report
├── pom.xml
├── .gitignore
└── README.md
```

---

## Technology Stack

| Category | Library | Version |
|---|---|---|
| Language | Java (Temurin) | 17 |
| Build | Maven | 3.9+ |
| Test Framework | TestNG | 7.10.2 |
| Browser Automation | Selenium WebDriver | 4.27.0 |
| Driver Management | WebDriverManager | 5.9.2 |
| Reporting | Extent Reports (Spark) | 5.1.2 |
| Reporting | Allure TestNG | 2.29.0 |
| Logging | Log4j2 | 2.24.3 |
| Excel Data | Apache POI | 5.3.0 |
| JSON Data | Jackson Databind | 2.18.2 |
| Boilerplate | Lombok | 1.18.36 |
| AOP (Allure) | AspectJ Weaver | 1.9.22.1 |

---

## Installation

### Prerequisites

| Tool | Version | Download |
|---|---|---|
| Java (Temurin) | 17 | [adoptium.net](https://adoptium.net/) |
| Maven | 3.9+ | [maven.apache.org](https://maven.apache.org/download.cgi) |
| Git | any | [git-scm.com](https://git-scm.com/) |
| Chrome / Firefox / Edge | latest | browser vendor |

### Setup

```bash
# Clone
git clone https://github.com/your-org/enterprise-qa-automation-framework.git
cd enterprise-qa-automation-framework

# Install dependencies (skip test compilation)
mvn clean install -DskipTests

# Verify
mvn validate
```

### Verify Java version

```bash
java -version
# openjdk version "17.x.x" ...
```

---

## Execution

### Run all tests

```bash
mvn clean test
```

### Run smoke tests only

```bash
mvn clean test -Psmoke
```

### Run regression tests only

```bash
mvn clean test -Pregression
```

### Run with a specific browser

```bash
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge
mvn clean test -Dbrowser=chrome   # default
```

### Run headless (required for CI / no display)

```bash
mvn clean test -Dheadless=true
```

### Run against a specific environment

```bash
mvn clean test -Denvironment=staging
```

### Combined options

```bash
mvn clean test -Psmoke -Dbrowser=chrome -Dheadless=true -Denvironment=qa
```

### Configuration reference

All options in `src/test/resources/config.properties` can be overridden at runtime with `-D` flags:

| Property | Default | Override |
|---|---|---|
| `app.url` | `https://www.saucedemo.com` | `-Dapp.url=` |
| `browser` | `chrome` | `-Dbrowser=` |
| `headless` | `false` | `-Dheadless=true` |
| `incognito` | `false` | `-Dincognito=true` |
| `environment` | `qa` | `-Denvironment=` |
| `explicit.wait` | `20` | `-Dexplicit.wait=` |
| `retry.count` | `1` | `-Dretry.count=` |
| `thread.count` | `4` | `-Dthread.count=` |
| `screenshot.on.failure` | `true` | `-Dscreenshot.on.failure=` |
| `screenshot.on.pass` | `false` | `-Dscreenshot.on.pass=true` |

---

## Parallel Execution

The framework is built for parallel execution from the ground up. No shared mutable state exists between threads.

```mermaid
flowchart TD
    S[TestNG Suite\nparallel=methods\nthread-count=4] --> T1[Thread 1]
    S --> T2[Thread 2]
    S --> T3[Thread 3]
    S --> T4[Thread 4]

    T1 --> D1[ThreadLocal WebDriver 1]
    T2 --> D2[ThreadLocal WebDriver 2]
    T3 --> D3[ThreadLocal WebDriver 3]
    T4 --> D4[ThreadLocal WebDriver 4]

    D1 --> B1[Chrome Instance 1]
    D2 --> B2[Chrome Instance 2]
    D3 --> B3[Chrome Instance 3]
    D4 --> B4[Chrome Instance 4]

    T1 --> E1[ThreadLocal ExtentTest 1]
    T2 --> E2[ThreadLocal ExtentTest 2]
    T3 --> E3[ThreadLocal ExtentTest 3]
    T4 --> E4[ThreadLocal ExtentTest 4]

    E1 & E2 & E3 & E4 --> ER[Shared ExtentReports\nvolatile + thread-safe flush]
```

### How it works

- `testng.xml` sets `parallel="methods"` and `thread-count="4"` — each test method runs in its own thread
- `DriverFactory` stores the `WebDriver` in a `ThreadLocal` — `getDriver()` always returns the instance for the calling thread
- `ExtentReportManager` stores the `ExtentTest` node in a `ThreadLocal` — log calls from different threads never collide
- All `@DataProvider` methods declare `parallel=true` — data rows are distributed across threads automatically
- `RetryListener` uses a per-instance counter — each test method gets its own `RetryListener` instance, so retry counts are never shared

### Changing thread count

```bash
# Via system property (overrides config.properties)
mvn clean test -Dthread.count=8

# Or edit src/test/resources/testng.xml directly
# thread-count="8"
```

---

## Reporting

Two independent report formats are generated on every run.

```mermaid
flowchart LR
    TR[Test Run] --> TL[TestListener]
    TL --> EXT[ExtentReportManager\nonTestStart / onTestSuccess\nonTestFailure / onTestSkipped]
    TL --> AL[Allure Lifecycle\nbyte-array screenshots\nstack trace attachments]

    EXT --> ER[reports/\nTestExecutionReport_timestamp.html]
    AL --> AR[target/allure-results/\nJSON result files]
    AR -->|mvn allure:report| AH[allure-report/index.html]
```

### Extent Reports

Generated automatically at the end of every suite run.

```
reports/TestExecutionReport_<yyyyMMdd_HHmmss>.html
```

- Dark theme, system info panel (browser, environment, OS, Java version, user)
- Per-test step log with PASS / FAIL / SKIP / INFO / WARNING status
- Inline screenshot attachments on failure
- No server required — open directly in any browser

### Allure Reports

Raw results are written to `target/allure-results/` during the run. Generate the HTML report after:

```bash
# Generate static HTML
mvn allure:report

# Generate and open in browser immediately
mvn allure:serve
```

Report is saved to `allure-report/index.html`.

Allure attachments per test:
- Screenshot (PNG, byte array) on failure and optionally on pass
- Failure stack trace (plain text)
- Test status updated via `Allure.getLifecycle().updateTestCase()`

### Log files

| File | Content | Rotation |
|---|---|---|
| `logs/automation.log` | Full execution log — all levels | 10 MB rolling, 5 backups |
| `logs/errors.log` | ERROR and FATAL only | 10 MB rolling, 3 backups |

Log format: `[timestamp] [level] [thread] [class] — message`

---

## Screenshots

Screenshots are captured automatically by `ScreenshotUtils` and `TestListener`.

```mermaid
flowchart TD
    F[Test Fails] --> SC[ScreenshotUtils.captureOnFailure]
    P[Test Passes\nscreenshot.on.pass=true] --> SP[ScreenshotUtils.captureOnPass]
    M[Manual in test\nScreenshotUtils.capture] --> SM[ScreenshotUtils.capture]

    SC & SP & SM --> FN[File name:\ntestName_QUALIFIER_timestamp.png]
    FN --> DIR[screenshots/]
    FN --> EXT[Attached to Extent Report\naddScreenCaptureFromPath]
    FN --> AL[Attached to Allure\nbyte array via TakesScreenshot]
```

- File naming: `ClassName_methodName_FAILURE_20250115_143022.png` — timestamp prevents collisions during parallel runs
- Directory is created automatically if it does not exist
- `screenshot.on.failure=true` (default) — always captures on failure
- `screenshot.on.pass=false` (default) — enable with `-Dscreenshot.on.pass=true`
- Screenshots are uploaded as CI artifacts on every run (see [CI/CD](#cicd))

---

## CI/CD

The GitHub Actions workflow at `.github/workflows/qa-automation.yml` runs on every push to any branch.

```mermaid
flowchart TD
    P[git push\nany branch] --> CI[GitHub Actions Triggered]
    CI --> CO[actions/checkout@v4\nCheckout repository]
    CO --> JV[actions/setup-java@v4\nJava 17 Temurin\nMaven cache]
    JV --> MT[mvn clean test\n-Dheadless=true]
    MT --> AR[mvn allure:report\nGenerate HTML]
    AR --> UA[Upload Allure Results\ntarget/allure-results/]
    UA --> UH[Upload Allure Report\nallure-report/]
    UH --> UE[Upload Extent Report\nreports/]
    UE --> US[Upload Screenshots\nscreenshots/]
    US --> UL[Upload Logs\nlogs/]

    style MT fill:#2d6a4f,color:#fff
    style AR fill:#2d6a4f,color:#fff
```

### Artifact retention

| Artifact | Path | Retention |
|---|---|---|
| Allure Results | `target/allure-results/` | 30 days |
| Allure Report | `allure-report/` | 30 days |
| Extent Report | `reports/` | 30 days |
| Screenshots | `screenshots/` | 30 days |
| Logs | `logs/` | 30 days |

All artifact upload steps use `if: always()` — artifacts are preserved regardless of whether tests pass or fail.

### Why headless is forced in CI

GitHub-hosted runners (`ubuntu-latest`) have no display server. `--headless=new` (Chrome/Edge) and `--headless` (Firefox) are applied automatically when `-Dheadless=true` is set. WebDriverManager downloads the correct driver binary for the runner's installed browser version automatically — no manual driver management required.

---

## Future Improvements

```mermaid
gantt
    title Roadmap
    dateFormat  YYYY-MM
    section Phase 4
    API Testing Layer (RestAssured)         :2025-03, 1M
    section Phase 5
    Visual Regression (AShot)               :2025-04, 1M
    section Phase 6
    Database Validation (JDBC)              :2025-05, 1M
    section Phase 7
    Dockerised Selenium Grid                :2025-06, 1M
    section Phase 8
    Kubernetes Distributed Execution        :2025-08, 2M
    section Phase 9
    AI Self-Healing Locators                :2025-10, 2M
    section Phase 10
    Performance Baseline Integration        :2025-12, 2M
```

| Phase | Feature | Description |
|---|---|---|
| 4 | API Testing | RestAssured layer for contract and integration tests alongside UI tests |
| 5 | Visual Regression | AShot or Applitools for pixel-level comparison across releases |
| 6 | Database Validation | JDBC utility to assert backend state after UI actions |
| 7 | Docker + Selenium Grid | Containerised browser nodes for environment-independent execution |
| 8 | Kubernetes Execution | Distributed test execution across a K8s cluster for large suites |
| 9 | Self-Healing Locators | AI-assisted locator recovery when element attributes change |
| 10 | Performance Baselines | Integrate Lighthouse or Gatling to track page performance over time |

---

## Contributing

```mermaid
gitGraph
    commit id: "main"
    branch feature/your-feature
    checkout feature/your-feature
    commit id: "implement feature"
    commit id: "add tests"
    checkout main
    merge feature/your-feature id: "PR merged"
```

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Follow the existing package structure and naming conventions
4. Ensure `mvn clean test-compile` passes before opening a PR
5. Add or update data in `testdata.xlsx` / `users.json` for any new test scenarios
6. Open a Pull Request against `main` with a clear description of the change

### Code conventions

- All test classes extend `BaseTest` — never instantiate `DriverFactory` directly in tests
- Use `logStep()` in test methods for steps that should appear in reports
- Page Object methods return `void` or the next page object — never return raw `WebElement` to tests
- Data providers must declare `parallel=true` and filter `Execute=No` rows
- New utilities go in `src/main/java/utilities/` as `final` classes with a private constructor

---

## License

This project is licensed under the [MIT License](LICENSE).
