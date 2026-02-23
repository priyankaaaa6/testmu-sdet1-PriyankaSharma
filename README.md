# testmu-sdet1-assignment

> SDET Take-Home Assignment — TestMu AI QA Platform  
> Stack: **Java 17 + Selenium 4 + TestNG + REST Assured**  
> LLM Integration: **Claude API — Option A (Failure Explainer)**

---

## 🗂 Folder Structure

```
testmu-sdet1-assignment/
├── src/test/java/com/testmu/
│   ├── config/
│   │   └── Config.java                  # Env-driven config with .env fallback
│   ├── pages/
│   │   ├── LoginPage.java               # Page Object — login
│   │   └── DashboardPage.java           # Page Object — dashboard
│   ├── utils/
│   │   ├── BaseTest.java                # WebDriver lifecycle (@Before/@After)
│   │   ├── DriverFactory.java           # ThreadLocal ChromeDriver factory
│   │   ├── LLMExplainer.java            # ★ Task 3 — Claude API failure explainer
│   │   ├── LLMFailureListener.java      # TestNG listener — fires on failure
│   │   └── ExtentReportListener.java    # HTML report with embedded LLM output
│   └── tests/
│       ├── login/
│       │   ├── ValidLoginTest.java
│       │   ├── InvalidCredentialsTest.java
│       │   ├── ForgotPasswordTest.java
│       │   ├── SessionExpiryTest.java
│       │   └── BruteForceTest.java
│       ├── dashboard/
│       │   ├── WidgetLoadingTest.java
│       │   ├── DataAccuracyTest.java
│       │   ├── FilterSortTest.java
│       │   ├── ResponsiveLayoutTest.java
│       │   └── PermissionVisibilityTest.java
│       └── api/
│           ├── BaseApiTest.java
│           ├── AuthTokenTest.java
│           ├── CrudTest.java
│           ├── ErrorHandlingTest.java
│           ├── RateLimitTest.java
│           └── SchemaValidationTest.java
├── src/test/resources/
│   └── testng.xml                       # Suite config, listeners, parallel settings
├── prompts/
│   └── prompts.md                       # Every AI prompt used, verbatim
├── reports/                             # ExtentReports HTML output + sample LLM output
├── .github/workflows/ci.yml            # GitHub Actions CI
├── .env.example
├── pom.xml
└── README.md
```

---

## 🚀 Quick Start

```bash
# 1. Copy and fill in environment config
cp .env.example .env
# Edit .env with your BASE_URL, credentials, API_TOKEN, ANTHROPIC_API_KEY

# 2. Run full suite
mvn test

# 3. Run a single group
mvn test -Dgroups=smoke
mvn test -Dgroups=login
mvn test -Dgroups=api

# 4. Run headless=false for local debugging
HEADLESS=false mvn test
```

---

## 🤖 AI Tools Used

| Tool | Purpose |
|------|---------|
| **Claude (claude.ai)** | Stack decision, folder scaffold, test generation, prompt iteration |
| **Claude API** | Live in-test failure explainer (Task 3 — Option A, real API call) |

---

## 📋 Test Coverage

| Module | Tests | Groups |
|--------|-------|--------|
| Login | 10 | login, smoke, security, regression |
| Dashboard | 10 | dashboard, smoke, regression |
| REST API | 15 | api, smoke, regression |
| **Total** | **35** | |

---

## 🔬 Task 3 — LLM Failure Explainer (Option A)

**Why Option A over Option B:** Option A delivers actionable insight at the exact moment CI breaks — no run history needed. Every failure in the HTML report includes a Claude-generated explanation. Option B (Flaky Classifier) needs multiple run histories which don't exist for a new suite.

**Flow:**
```
Test fails
    → LLMFailureListener.onTestFailure() fires
    → Collects: test name + exception + stack trace + page source (UI) or API response (API)
    → LLMExplainer.explain() POSTs to https://api.anthropic.com/v1/messages
    → Claude returns JSON: { whatBroke, likelyCause, suggestedFix }
    → Result stored on ITestResult attribute
    → ExtentReportListener embeds it in <pre> block in the HTML report
```

**Real API call — not mocked.** Gracefully disabled if `ANTHROPIC_API_KEY` is unset.

### Sample LLM Output in Report

```
────────────────────────────────────────────────────────────────
🤖  LLM Failure Analysis  [Model: claude-sonnet-4-20250514]
────────────────────────────────────────────────────────────────

WHAT BROKE:
The test expected [data-testid="login-error"] to be visible after submitting
wrong credentials, but Selenium timed out waiting 15 seconds for the element.

LIKELY CAUSE:
The error element's data-testid was changed from "login-error" to
"auth-error-banner" in a recent UI component refactor. The element IS present
in the page HTML snapshot (visible in captured source) but under the new
attribute value, so Selenium's selector returns no match.

SUGGESTED FIX:
1. Inspect the live DOM after a failed login attempt and confirm the current
   data-testid value on the error element.
2. Update LoginPage.java @FindBy: change "login-error" to "auth-error-banner".
3. Consider extracting all selectors to a Selectors constants class so future
   renames only require a single-line change.
────────────────────────────────────────────────────────────────
```

---

## ⚙️ CI/CD

GitHub Actions at `.github/workflows/ci.yml` — runs on push to `main` and on PRs.  
Test report uploaded as artifact for 7 days even when tests fail.

**Required GitHub Secrets:**
- `ANTHROPIC_API_KEY`
- `BASE_URL`, `API_BASE_URL`, `API_TOKEN`
- `VALID_EMAIL`, `VALID_PASSWORD`, `READONLY_EMAIL`, `READONLY_PASSWORD`

---

## 📝 First Commit Message

```
feat: scaffold Java+Selenium+TestNG project structure

Used Claude (claude.ai) to:
- Select stack (Java 17 + Selenium 4 + TestNG + REST Assured)
- Generate Maven folder structure and pom.xml with all dependencies
- Design LLM failure explainer architecture (Task 3, Option A)

Initial structure committed before any test code was written.
```
