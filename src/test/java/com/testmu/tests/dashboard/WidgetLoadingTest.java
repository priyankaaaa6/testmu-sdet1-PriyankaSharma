package com.testmu.tests.dashboard;

import com.testmu.config.Config;
import com.testmu.pages.DashboardPage;
import com.testmu.pages.LoginPage;
import com.testmu.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Dashboard Module — Widget loading and error state tests.
 */
@Test(groups = {"dashboard", "smoke"})
public class WidgetLoadingTest extends BaseTest {

    private DashboardPage dashboard;

    @BeforeClass
    public void login() {
        new LoginPage(driver).open().login(Config.VALID_EMAIL, Config.VALID_PASSWORD);
        dashboard = new DashboardPage(driver);
    }

    @Test(description = "All four core metric widgets are visible after page load")
    public void allCoreWidgetsVisible() {
        Assert.assertTrue(dashboard.areAllCoreWidgetsVisible(),
            "One or more core widgets were not visible after login");
    }

    @Test(description = "Loading skeleton placeholders resolve within 5 seconds")
    public void skeletonPlaceholdersResolve() {
        Assert.assertTrue(dashboard.areSkeletonsGone(),
            "Widget skeleton loaders are still visible after wait period");
    }

    @Test(description = "Pass rate widget displays a non-empty numeric value")
    public void passRateWidgetHasValue() {
        String value = dashboard.getPassRateText();
        Assert.assertFalse(value.isBlank(), "Pass rate widget is blank");
        Assert.assertFalse(value.equals("--"), "Pass rate widget shows placeholder '--'");
        Assert.assertFalse(value.equals("N/A"), "Pass rate widget shows 'N/A'");
    }
}
