package com.testmu.tests.dashboard;

import com.testmu.config.Config;
import com.testmu.pages.DashboardPage;
import com.testmu.pages.LoginPage;
import com.testmu.utils.BaseTest;
import com.testmu.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Dashboard Module — Role-based widget visibility.
 */
@Test(groups = {"dashboard", "regression"})
public class PermissionVisibilityTest extends BaseTest {

    @Test(description = "Admin user sees the User Management widget")
    public void adminSeesUserManagementWidget() {
        new LoginPage(driver).open().login(Config.VALID_EMAIL, Config.VALID_PASSWORD);
        DashboardPage db = new DashboardPage(driver);
        Assert.assertTrue(db.isUserManagementWidgetVisible(),
            "Admin user should see the User Management widget on the dashboard");
    }

    @Test(description = "Read-only user does NOT see the User Management widget")
    public void readonlyUserCannotSeeAdminWidget() {
        WebDriver rDriver = DriverFactory.getDriver(1440, 900);
        try {
            new LoginPage(rDriver).open().login(Config.READONLY_EMAIL, Config.READONLY_PASSWORD);
            DashboardPage db = new DashboardPage(rDriver);
            Assert.assertFalse(db.isUserManagementWidgetVisible(),
                "Read-only user should NOT see the User Management widget");
        } finally {
            rDriver.quit();
        }
    }
}
