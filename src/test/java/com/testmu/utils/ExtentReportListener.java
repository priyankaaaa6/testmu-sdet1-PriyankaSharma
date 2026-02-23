package com.testmu.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TestNG ISuiteListener + ITestListener.
 * Builds an ExtentReports HTML report and injects the LLM explanation
 * block directly into each failed test's report entry.
 */
public class ExtentReportListener implements ISuiteListener, ITestListener {

    private static final Logger log = LoggerFactory.getLogger(ExtentReportListener.class);
    private static ExtentReports extent;
    private static final ConcurrentHashMap<Long, ExtentTest> testMap = new ConcurrentHashMap<>();

    @Override
    public void onStart(ISuite suite) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportPath = "reports/TestMu_Report_" + timestamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("TestMu SDET Report");
        spark.config().setReportName("Regression Suite — " + timestamp);
        spark.config().setEncoding("UTF-8");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Framework", "Java 17 + Selenium 4 + TestNG");
        extent.setSystemInfo("LLM Integration", "Claude (Option A — Failure Explainer)");
        log.info("ExtentReports initialised → {}", reportPath);
    }

    @Override
    public void onFinish(ISuite suite) {
        if (extent != null) extent.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = extent.createTest(
            result.getTestClass().getName() + " :: " + result.getName()
        );
        testMap.put(Thread.currentThread().threadId(), test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        getTest().log(Status.PASS, "Test passed ✅");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = getTest();
        test.log(Status.FAIL, "Test failed ❌");

        if (result.getThrowable() != null) {
            test.log(Status.FAIL, result.getThrowable());
        }

        // ── Inject LLM explanation ─────────────────────────────────────────
        Object attr = result.getAttribute(LLMFailureListener.LLM_EXPLANATION_KEY);
        if (attr instanceof LLMExplainer.Explanation explanation) {
            String block = explanation.toReportBlock(result.getName());
            // Wrap in <pre> for readable monospace rendering in the HTML report
            test.log(Status.INFO,
                "<pre style='background:#1e1e2e;color:#cdd6f4;padding:12px;border-radius:6px;"
                + "font-size:13px;white-space:pre-wrap'>"
                + escapeHtml(block)
                + "</pre>"
            );
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        getTest().log(Status.SKIP, "Test skipped ⏭");
    }

    private ExtentTest getTest() {
        return testMap.get(Thread.currentThread().threadId());
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
