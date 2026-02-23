package com.testmu.tests.login;

import com.testmu.config.Config;
import com.testmu.pages.LoginPage;
import com.testmu.utils.BaseTest;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Login Module — Session expiry behaviour.
 */
@Test(groups = {"login", "regression"})
public class SessionExpiryTest extends BaseTest {

    @Test(description = "Clearing session cookie on protected page redirects to login")
    public void expiredSessionRedirectsToLogin() {
        // Step 1: log in
        new LoginPage(driver).open().login(Config.VALID_EMAIL, Config.VALID_PASSWORD);
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"), "Setup: should be logged in");

        // Step 2: simulate expiry by deleting all cookies
        driver.manage().deleteAllCookies();

        // Step 3: visit a protected page
        driver.get(Config.BASE_URL + "/dashboard");

        // Step 4: should redirect to login
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(Config.EXPLICIT_WAIT));
        w.until(ExpectedConditions.urlContains("/login"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
            "Expired session should redirect to /login. Got: " + driver.getCurrentUrl());
    }

    @Test(description = "After expiry, redirect URL is preserved in query string")
    public void expiredSessionPreservesRedirectUrl() {
        driver.manage().deleteAllCookies();
        driver.get(Config.BASE_URL + "/dashboard/settings");

        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(Config.EXPLICIT_WAIT));
        w.until(ExpectedConditions.urlContains("/login"));

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(
            currentUrl.contains("next=") || currentUrl.contains("redirect="),
            "Login redirect should include ?next= or ?redirect= param. Got: " + currentUrl);
    }
}
