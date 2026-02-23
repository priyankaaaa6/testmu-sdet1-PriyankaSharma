package com.testmu.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG ITestListener — fires on every test failure.
 * Gathers context, calls LLMExplainer, stores result for the report.
 *
 * Registered in testng.xml under <listeners>.
 */
public class LLMFailureListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(LLMFailureListener.class);

    /** Key used to stash the LLM explanation on the ITestResult attribute map. */
    public static final String LLM_EXPLANATION_KEY = "llm_explanation";

    @Override
    public void onTestFailure(ITestResult result) {
        log.info("Test FAILED: {} — invoking LLM Failure Explainer…", result.getName());

        Throwable throwable = result.getThrowable();
        String errorMessage = throwable != null ? throwable.getMessage() : "Unknown error";
        String stackTrace   = throwable != null ? formatStack(throwable) : "";

        // Try to grab page source if the test class extends BaseTest
        String pageSource  = "";
        String apiResponse = "";
        Object instance    = result.getInstance();

        if (instance instanceof BaseTest baseTest) {
            pageSource = baseTest.getPageSource();
        }
        // API tests store their last response body as an attribute
        Object storedResponse = result.getAttribute("api_response");
        if (storedResponse instanceof String s) {
            apiResponse = s;
        }

        // ── Call Claude API ────────────────────────────────────────────────
        LLMExplainer.Explanation explanation = LLMExplainer.explain(
            result.getTestClass().getName() + "#" + result.getName(),
            errorMessage,
            stackTrace,
            pageSource,
            apiResponse
        );

        // Stash on result so ExtentReportListener can pick it up
        result.setAttribute(LLM_EXPLANATION_KEY, explanation);

        // Also log to console so it's visible in raw CI output
        log.info(explanation.toReportBlock(result.getName()));
    }

    private static String formatStack(Throwable t) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement el : t.getStackTrace()) {
            sb.append("\tat ").append(el).append("\n");
            if (sb.length() > 3000) { sb.append("\t…[truncated]"); break; }
        }
        return sb.toString();
    }
}
