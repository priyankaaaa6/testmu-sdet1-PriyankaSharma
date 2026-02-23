package com.testmu.tests.login;

import com.testmu.config.Config;
import com.testmu.pages.LoginPage;
import com.testmu.utils.BaseTest;
import org.openqa.selenium.Cookie;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Login Module — Happy path and Remember Me tests.
 */
@Test(groups = {"login", "smoke"})
public class ValidLoginTest extends BaseTest {

    @Test(description = "Valid credentials redirect user to dashboard")
    public void validCredentialsRedirectToDashboard() {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login(Config.VALID_EMAIL, Config.VALID_PASSWORD);

        Assert.assertTrue(loginPage.isOnDashboard(),
            "Expected redirect to /dashboard after valid login. Current URL: " + driver.getCurrentUrl());
    }

    @Test(description = "Remember Me creates a persistent session cookie")
    public void rememberMeCreatesPersistentCookie() {
        new LoginPage(driver).open()
            .enterEmail(Config.VALID_EMAIL)
            .enterPassword(Config.VALID_PASSWORD)
            .checkRememberMe()
            .clickSubmit();

        Cookie session = driver.manage().getCookieNamed("session");
        Assert.assertNotNull(session, "Session cookie not found after login with Remember Me");
        Assert.assertTrue(session.getExpiry() != null,
            "Session cookie should have an expiry date when Remember Me is checked");
    }
}
