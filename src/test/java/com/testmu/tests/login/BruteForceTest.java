package com.testmu.tests.login;

import com.testmu.config.Config;
import com.testmu.pages.LoginPage;
import com.testmu.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Login Module — Brute force lockout.
 */
@Test(groups = {"login", "security"})
public class BruteForceTest extends BaseTest {

    @Test(description = "Account is locked after 5 consecutive failed login attempts")
    public void accountLockedAfterFiveFailedAttempts() throws InterruptedException {
        LoginPage page = new LoginPage(driver).open();

        for (int i = 1; i <= 5; i++) {
            page.login(Config.VALID_EMAIL, "WrongPass" + i + "!");
            Assert.assertTrue(page.isErrorVisible(),
                "Attempt " + i + ": error message should be visible");
            Thread.sleep(500); // brief pause between attempts
        }

        // 6th attempt — even correct password should be rejected due to lockout
        page.login(Config.VALID_EMAIL, Config.VALID_PASSWORD);

        Assert.assertFalse(page.isOnDashboard(),
            "Locked account should NOT gain access even with correct credentials");
        Assert.assertTrue(page.isErrorVisible(), "Lockout message should be visible");
        Assert.assertTrue(
            page.getErrorText().toLowerCase().contains("locked"),
            "Error should mention account is locked. Got: '" + page.getErrorText() + "'");
    }
}
