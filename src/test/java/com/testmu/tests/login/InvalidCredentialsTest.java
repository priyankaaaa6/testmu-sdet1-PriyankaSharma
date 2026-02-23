package com.testmu.tests.login;

import com.testmu.config.Config;
import com.testmu.pages.LoginPage;
import com.testmu.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Login Module — Invalid credential scenarios.
 */
@Test(groups = {"login", "regression"})
public class InvalidCredentialsTest extends BaseTest {

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][] {
            { Config.VALID_EMAIL,   "WrongPassword!999",  "Invalid email or password" },
            { "ghost@notreal.com",  Config.VALID_PASSWORD, "Invalid email or password" },
            { "notanemail",         Config.VALID_PASSWORD, null /* validation, not server error */ },
        };
    }

    @Test(dataProvider = "invalidCredentials",
          description = "Wrong credentials show error without redirecting")
    public void wrongCredentialsShowError(String email, String password, String expectedMsg) {
        LoginPage page = new LoginPage(driver).open();
        page.login(email, password);

        Assert.assertFalse(page.isOnDashboard(),
            "Should NOT redirect to dashboard with invalid credentials");

        if (expectedMsg != null) {
            Assert.assertTrue(page.isErrorVisible(), "Error message should be visible");
            Assert.assertTrue(page.getErrorText().contains(expectedMsg),
                "Expected error: '" + expectedMsg + "', got: '" + page.getErrorText() + "'");
        } else {
            Assert.assertTrue(page.isEmailValidationVisible(),
                "Email format validation should be visible for malformed email");
        }
    }

    @Test(description = "Empty email field shows required validation")
    public void emptyEmailShowsValidation() {
        LoginPage page = new LoginPage(driver).open();
        page.enterPassword(Config.VALID_PASSWORD).clickSubmit();

        Assert.assertTrue(page.isEmailValidationVisible(),
            "Email required validation message should appear");
    }

    @Test(description = "SQL injection in email field is rejected safely")
    public void sqlInjectionInEmailIsRejected() {
        LoginPage page = new LoginPage(driver).open();
        page.login("' OR '1'='1", "anything");

        Assert.assertFalse(page.isOnDashboard(),
            "SQL injection should not grant access to dashboard");
    }
}
