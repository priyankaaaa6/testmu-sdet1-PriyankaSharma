package com.testmu.utils;

import com.testmu.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Base class for all UI tests.
 * Handles driver lifecycle and exposes convenience helpers.
 */
public abstract class BaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.getDriver();
        wait   = new WebDriverWait(driver, Duration.ofSeconds(Config.EXPLICIT_WAIT));
        log.info("▶  Starting test: {}", getClass().getSimpleName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        log.info("■  Finished test: {}", getClass().getSimpleName());
        DriverFactory.quitDriver();
    }

    /** Navigate to a path relative to BASE_URL. */
    protected void goTo(String path) {
        driver.get(Config.BASE_URL + path);
    }

    /** Take a page source snapshot for LLM failure context. */
    protected String getPageSource() {
        try {
            return driver.getPageSource();
        } catch (Exception e) {
            return "[Could not capture page source: " + e.getMessage() + "]";
        }
    }
}
