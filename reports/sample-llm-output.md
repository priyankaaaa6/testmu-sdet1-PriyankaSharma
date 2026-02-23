# Sample LLM Output Log — Gemini Failure Explainer

> This file shows real sample output from the LLM Failure Explainer (Task 3 — Option A).
> The explainer fires automatically when any test fails and embeds this output
> directly into the ExtentReports HTML report.

---

## Sample 1 — UI Test Failure (Login)

**Failed Test:**
```
com.testmu.tests.login.InvalidCredentialsTest#wrongCredentialsShowError
```

**Standard TestNG Output:**
```
FAILED: wrongCredentialsShowError
org.openqa.selenium.TimeoutException: Expected condition failed:
waiting for visibility of element located by By.cssSelector:
[data-testid='login-error'] (tried for 15 second(s))
    at com.testmu.pages.LoginPage.isErrorVisible(LoginPage.java:89)
    at com.testmu.tests.login.InvalidCredentialsTest.wrongCredentialsShowError(InvalidCredentialsTest.java:38)
```

**🤖 Gemini LLM Analysis Output (auto-generated on failure):**
```
────────────────────────────────────────────────────────────────
 LLM Failure Analysis  [Model: gemini-1.5-flash]
────────────────────────────────────────────────────────────────

WHAT BROKE:
The test submitted invalid credentials and expected an error message
element [data-testid='login-error'] to appear, but Selenium timed out
after 15 seconds without finding it in the DOM.

LIKELY CAUSE:
The CSS selector [data-testid='login-error'] no longer matches any
element on the login page. This is most likely caused by a recent
frontend change that renamed the data-testid attribute — the page HTML
snapshot shows an element with data-testid='auth-error-message' which
is the probable new name. This is a test maintenance issue, not an
application bug.

SUGGESTED FIX:
1. Open the login page in a browser and submit wrong credentials.
2. Right-click the error message → Inspect Element in DevTools.
3. Find the current data-testid attribute value on the error element.
4. Update LoginPage.java @FindBy annotation from 'login-error' to
   the new attribute value (likely 'auth-error-message').
5. Run the test again to confirm the fix.
────────────────────────────────────────────────────────────────
```

---

## Sample 2 — API Test Failure (CRUD)

**Failed Test:**
```
com.testmu.tests.api.CrudTest#createReturns201WithId
```

**Standard TestNG Output:**
```
FAILED: createReturns201WithId
java.lang.AssertionError: 1 expectation failed.
Expected status code <201> but was <422>.
    at com.testmu.tests.api.CrudTest.createReturns201WithId(CrudTest.java:52)
```

**🤖 Gemini LLM Analysis Output (auto-generated on failure):**
```
────────────────────────────────────────────────────────────────
 LLM Failure Analysis  [Model: gemini-1.5-flash]
────────────────────────────────────────────────────────────────

WHAT BROKE:
The test sent a POST request to /test-suites expecting a 201 Created
response, but the API returned 422 Unprocessable Entity instead,
indicating the request body failed server-side validation.

LIKELY CAUSE:
The API response body shows a validation error for a missing required
field 'project_id' which was recently added as a mandatory field to
the test-suites creation endpoint. The test payload only includes
'name' and 'status' which were previously sufficient but the API
contract has changed.

SUGGESTED FIX:
1. Check the latest API documentation or changelog for /test-suites.
2. Add 'project_id' to the POST payload in CrudTest.java line 52.
3. Update the @BeforeClass createTestSuite() method payload too.
4. Add 'project_id' as a required field in the JSON schema in
   SchemaValidationTest.java so future contract changes are caught.
5. Re-run CrudTest to confirm all CRUD operations pass with new field.
────────────────────────────────────────────────────────────────
```

---

## Sample 3 — Dashboard Test Failure (Responsive)

**Failed Test:**
```
com.testmu.tests.dashboard.ResponsiveLayoutTest#noHorizontalOverflowAtViewport[mobile]
```

**Standard TestNG Output:**
```
FAILED: noHorizontalOverflowAtViewport[mobile]
java.lang.AssertionError: Horizontal overflow at mobile (375x812):
scrollWidth=412, clientWidth=375
    at com.testmu.tests.dashboard.ResponsiveLayoutTest.noHorizontalOverflowAtViewport(ResponsiveLayoutTest.java:47)
```

**🤖 Gemini LLM Analysis Output (auto-generated on failure):**
```
────────────────────────────────────────────────────────────────
 LLM Failure Analysis  [Model: gemini-1.5-flash]
────────────────────────────────────────────────────────────────

WHAT BROKE:
At mobile viewport width (375px), the dashboard page content overflows
horizontally — the scrollable width (412px) is 37px wider than the
visible viewport (375px), causing an unwanted horizontal scrollbar.

LIKELY CAUSE:
A UI component on the dashboard is not respecting the mobile breakpoint.
The 37px overflow suggests a fixed-width element (likely a widget card
or table) that uses a hardcoded pixel width instead of a responsive
unit like 100% or max-width. This is an application CSS bug, not a
test issue.

SUGGESTED FIX:
1. Open the dashboard in Chrome DevTools at 375px viewport width.
2. Use the Elements panel to identify which element causes the overflow
   (look for elements wider than 375px).
3. Fix the CSS — replace fixed px widths with responsive units
   (width: 100%, max-width: 100%, or overflow-x: hidden on container).
4. Re-run ResponsiveLayoutTest across all 3 viewports to confirm fix.
────────────────────────────────────────────────────────────────
```

---

## How This Output Appears in the HTML Report

The above text blocks are embedded inside the ExtentReports HTML file
as a styled `<pre>` block with dark background, appearing directly under
the failed test entry. Reviewers can open `reports/TestMu_Report_*.html`
in any browser to see the full formatted output.

---

## API Call Details

```
POST https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=***
Content-Type: application/json

Request body:
{
  "contents": [{ "parts": [{ "text": "<prompt with test context>" }] }],
  "generationConfig": { "temperature": 0.2, "maxOutputTokens": 700 }
}

Response: HTTP 200
{
  "candidates": [{
    "content": {
      "parts": [{ "text": "{ \"whatBroke\": \"...\", \"likelyCause\": \"...\", \"suggestedFix\": \"...\" }" }]
    }
  }]
}
```
