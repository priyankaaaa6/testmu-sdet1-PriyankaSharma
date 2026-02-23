# prompts.md — AI Prompts Used (Verbatim)

> Every prompt used for this assignment, exactly as written. No cleanup after the fact.  
> **AI Tool:** Claude (claude.ai)

---

## PROMPT 1 — Project Scaffolding (Stack: Java + Selenium)

**Used for:** Task 1 — folder structure, stack decision, Maven setup  
**Tool:** Claude (claude.ai)

```
I'm starting a QA automation assignment for a company called TestMu AI.
Stack: Java + Selenium. I need to cover Login, Dashboard, and REST API modules.

I also need to wire an LLM (Claude API) into the test framework itself — not just 
for test generation, but as a live failure explainer that fires when a test breaks.

Give me:
1. Maven project folder structure (standard src/test/java layout)
2. A pom.xml with: Selenium 4, TestNG, REST Assured, WebDriverManager, ExtentReports, 
   OkHttp (for direct Claude API calls), Jackson, dotenv-java, networknt json-schema-validator
3. A testng.xml that registers two custom listeners: ExtentReportListener and LLMFailureListener
4. A Config.java that reads from env vars first, then .env file, with fallback defaults

Use Java 17. All browser tests should be thread-safe (ThreadLocal WebDriver).
```

**Output received:**  
Full Maven structure, pom.xml with all deps, testng.xml, and Config.java. Initial pom.xml used an outdated WebDriverManager version (4.x) — corrected to 5.7.0.

---

## PROMPT 2 — Login Test Cases

**Used for:** Task 2 — Login module test generation  
**Tool:** Claude (claude.ai)

```
Generate TestNG test classes for a Login module in a Java + Selenium framework.
The login page URL is /login. All selectors use data-testid attributes.

Cover ALL of these in separate test classes:
- ValidLoginTest: valid credentials redirect to /dashboard, remember-me sets persistent cookie
- InvalidCredentialsTest: wrong password, nonexistent email, SQL injection, empty email field —
  use @DataProvider for credential variations. Assert exact error text "Invalid email or password"
- ForgotPasswordTest: link navigates to /forgot-password, valid email shows confirmation with 
  text "check your email", unknown email shows SAME message (user enumeration prevention)
- SessionExpiryTest: clear cookies → visit /dashboard → redirected to /login, 
  redirect URL preserved in ?next= param
- BruteForceTest: 5 failed attempts lock the account, 6th attempt rejected with "locked" in error text

Rules:
- Extend a BaseTest that manages WebDriver lifecycle in @BeforeMethod / @AfterMethod
- Use a LoginPage Page Object with @FindBy annotations (PageFactory)
- Groups: @Test(groups = {"login", "smoke"}) for happy path, "regression" for others
- Keep test methods focused — one behaviour per test
- Assertions must be specific: include expected values in the assertion message
```

**Output received:**  
Five well-structured test classes. The `BruteForceTest` initially used `@BeforeClass` setup which would not re-open the browser per-attempt — fixed by moving to inline loop within a single `@Test` method.

**What didn't work first time:**  
The `DataProvider` in `InvalidCredentialsTest` had four data rows but only three were valid test cases — one row was a duplicate. Removed the duplicate. Also the `isErrorVisible()` method wasn't in the initial Page Object — I asked for a follow-up to add helper methods to `LoginPage`.

---

## PROMPT 2b — LoginPage Helper Methods

**Used for:** Completing the Page Object  
**Tool:** Claude (claude.ai)

```
Add the following helper methods to LoginPage.java (which uses PageFactory + WebDriverWait):

- isErrorVisible() — waits up to EXPLICIT_WAIT seconds for [data-testid="login-error"], 
  returns boolean (true if visible, false if timeout)
- getErrorText() — returns inner text of the error element
- isEmailValidationVisible() — same pattern for [data-testid="email-error"]  
- isOnDashboard() — uses WebDriverWait.until(urlContains("/dashboard")), returns boolean
- getCurrentUrl() — simple wrapper

Handle TimeoutException gracefully in each boolean method (catch and return false).
```

---

## PROMPT 3 — Dashboard Test Cases

**Used for:** Task 2 — Dashboard module  
**Tool:** Claude (claude.ai)

```
Generate TestNG test classes for a Dashboard module. Stack: Java + Selenium + REST Assured.

Dashboard has:
- 4 metric widgets: [data-testid="widget-test-runs"], "widget-pass-rate", 
  "widget-failed-tests", "widget-coverage"
- Loading skeletons: [data-testid="widget-skeleton"] — should disappear within 5s
- Status filter: [data-testid="status-filter"] (select element, values: "all", "passed", "failed")
- Date range: [data-testid="date-from"], [data-testid="date-to"], [data-testid="apply-filter"]
- Clear: [data-testid="clear-filters"]
- Column header sort: [data-testid="col-header-date"] — click once = asc, twice = desc
- Table: [data-testid="run-table"] tbody tr, cells: [data-testid="run-status"], "run-date"
- Mobile hamburger: [data-testid="hamburger-menu"], mobile nav: [data-testid="mobile-nav"]
- Admin-only widget: [data-testid="widget-user-management"]

Generate these test classes:
1. WidgetLoadingTest — all widgets visible, skeletons gone in 5s, pass rate not blank/--/N/A
2. DataAccuracyTest — cross-layer: call GET /runs/summary API, compute round(passed/total*100), 
   compare with widget value (allow ±1 for rounding)
3. FilterSortTest — status filter shows only "Failed" rows, date filter limits dates to range,
   double-click date header produces descending order, clear restores count
4. ResponsiveLayoutTest — @DataProvider with {mobile,375,812}, {tablet,768,1024}, {desktop,1440,900};
   for each: set window size, log in, check no horizontal scroll overflow via JS 
   (scrollWidth > clientWidth); mobile test also checks hamburger + nav
5. PermissionVisibilityTest — admin user sees user-management widget, read-only user does NOT

Thread safety: viewport tests must create their own WebDriver instance (not use the ThreadLocal one)
and quit it manually in a finally block.

Use @BeforeClass for login where possible. Groups: "dashboard" + "smoke" for loading tests,
"regression" for filter/sort/permission tests.
```

**Output received:**  
Good structure. Two issues: `ResponsiveLayoutTest` used `driver.manage().window().setSize()` before the browser was on any page (causes race condition on some systems). Fixed by navigating to login page first, then resizing. Also `DataAccuracyTest` initially used `int` division (`passed / total`) losing decimal precision — changed to `(float) passed / total`.

**What didn't work first time:**  
Integer division bug in pass rate calculation. Also `@BeforeClass` in `ResponsiveLayoutTest` conflicted with per-test driver creation — refactored to not use `@BeforeClass` in that class.

---

## PROMPT 4 — API Test Cases

**Used for:** Task 2 — REST API module  
**Tool:** Claude (claude.ai)

```
Generate TestNG test classes for REST API testing. Stack: REST Assured + networknt json-schema-validator.

API base: https://api.testmu.ai/v1
Auth: Bearer token in Authorization header
Resource: /test-suites

Create a BaseApiTest with three helper methods:
- given() — adds valid auth + Content-Type + Accept headers
- givenNoAuth() — no auth header
- givenInvalidAuth() — adds invalid token

Generate these test classes (all extend BaseApiTest):
1. AuthTokenTest — valid→200, missing→401+error body, invalid→401, malformed scheme→401,
   expired JWT string "Bearer eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MDAwMDAwMDB9.EXPIRED"→401 
   with response body containing "expired" OR "invalid" OR "token"
2. CrudTest — @BeforeClass creates a suite, @AfterClass deletes it, tests: create→201 with id,
   GET by id→200 matching id, PATCH name→200 updated value, DELETE fresh suite→204 then GET→404,
   GET list with page=1&per_page=10→200 with data[]/total/page/per_page
3. ErrorHandlingTest — 404 for nonexistent id, 400 for missing required field, 400 for wrong type,
   405 for PUT on collection, consistent error structure across 404 and 400
4. RateLimitTest — check X-RateLimit-Limit/Remaining/Reset headers on 200 response;
   rapid-fire loop capped at 120 iterations (50ms sleep), if 429 hit assert Retry-After present,
   if limit never hit use TestNG's SkipException (not a failure)  
5. SchemaValidationTest — define JSON schemas as string constants in code (not files);
   validate GET by id and all items in list against suiteSchema; validate list envelope against 
   listSchema; assert created suite id matches UUID regex

All assertions include descriptive messages. @AfterClass in CRUD and Schema tests cleans up.
```

**What didn't work first time:**  
`SchemaValidationTest` initially used `io.rest-assured`'s built-in `matchesJsonSchemaInClasspath` — I switched to networknt for more detailed validation error messages. Also `AuthTokenTest` had a direct `RestAssured.given()` call without the static import — fixed by being explicit.

---

## PROMPT 5 — Task 3: LLM Failure Explainer Architecture

**Used for:** Task 3 — designing and implementing the LLM integration  
**Tool:** Claude (claude.ai)

```
Design and implement an LLM failure explainer for a Java + Selenium + TestNG framework.

When any test fails, I want:
1. Capture: test class + method name, exception message, stack trace, 
   page source (for UI tests via BaseTest.getPageSource()),
   API response body (stored as ITestResult attribute "api_response")
2. Call Claude API via OkHttp (direct HTTP POST to https://api.anthropic.com/v1/messages)
   — NOT via any SDK. Headers: x-api-key, anthropic-version: 2023-06-01, content-type: application/json
3. Claude should return strict JSON: { "whatBroke": "...", "likelyCause": "...", "suggestedFix": "..." }
4. Store the explanation on ITestResult as attribute "llm_explanation"
5. ExtentReportListener picks it up and renders it in a <pre> block in the HTML report

Write:
A) LLMExplainer.java — static explain() method, Explanation record, OkHttp call, JSON parsing,
   strip markdown fences before parse, graceful degradation if ANTHROPIC_API_KEY is blank,
   truncate page source to 3000 chars and stack trace to 2000 chars
B) LLMFailureListener.java — implements ITestListener, onTestFailure() fires LLMExplainer,
   stashes result on ITestResult
C) ExtentReportListener.java — implements ISuiteListener + ITestListener, initialises 
   ExtentReports in onStart(ISuite), onTestFailure injects the LLM block as HTML <pre>,
   uses ConcurrentHashMap<Long, ExtentTest> keyed by thread id for parallel safety

Add a detailed comment at the top of LLMExplainer.java explaining:
- Why Option A over Option B
- How the integration works end-to-end
- That this is a real API call, not mocked

Java 17 records syntax for Explanation. Include toReportBlock() on the record.
```

**Output received:**  
Clean implementation. One issue: `LLMFailureListener` tried to cast `result.getInstance()` to `BaseTest` using a regular cast which throws `ClassCastException` for non-UI tests. Fixed to use `instanceof` pattern matching (`if (instance instanceof BaseTest baseTest)`).

**What didn't work first time:**  
The `ExtentReportListener` initially used `report.extras()` (Allure-style API) — wrong library. Corrected to `ExtentTest.log(Status.INFO, htmlString)`. Also HTML escaping was missing for the `<pre>` block — added `escapeHtml()` helper.

---

## PROMPT 6 — GitHub Actions CI

**Used for:** CI/CD setup  
**Tool:** Claude (claude.ai)

```
Write a GitHub Actions workflow for a Java + Selenium + TestNG Maven project.
File: .github/workflows/ci.yml

Requirements:
- Trigger: push to main, pull_request to main
- Java 17, actions/setup-java with maven cache
- Run: mvn test -B
- Upload reports/ as artifact "test-report", retained 7 days, upload always (even on failure)
- Environment secrets: ANTHROPIC_API_KEY, BASE_URL, API_BASE_URL, API_TOKEN, 
  VALID_EMAIL, VALID_PASSWORD, READONLY_EMAIL, READONLY_PASSWORD
  — pass as env: block so Maven Surefire can read them as system properties
- Chrome is pre-installed on ubuntu-latest — no need to install it separately
- Job name: "Run TestNG Suite"
```

---

## Summary — What Didn't Work First Time

| Module | Issue | Fix |
|--------|-------|-----|
| Login | `@BeforeClass` in BruteForceTest reset driver between attempts | Moved to single `@Test` with loop |
| Login | DataProvider had duplicate row | Removed duplicate |
| Dashboard | Integer division in pass rate: `passed/total` loses decimal | Cast to `(float)` before division |
| Dashboard | `setSize()` before page load caused race condition | Navigate to login first, then resize |
| Dashboard | `@BeforeClass` conflicted with per-test driver in ResponsiveLayoutTest | Removed `@BeforeClass`, each test manages its own driver |
| API | `matchesJsonSchemaInClasspath` from REST Assured too basic | Switched to networknt for rich error messages |
| API | Direct `RestAssured.given()` without import in AuthTokenTest | Made call explicit via fully-qualified class |
| Task 3 | `(BaseTest) result.getInstance()` throws for API tests | Changed to `instanceof` pattern match |
| Task 3 | ExtentReports used Allure-style `extras()` API | Corrected to `ExtentTest.log(Status.INFO, html)` |
| Task 3 | HTML special chars in LLM output broke report rendering | Added `escapeHtml()` helper |
| Task 3 | Claude sometimes wraps JSON in ```json fences | Added strip logic before `mapper.readTree()` |
