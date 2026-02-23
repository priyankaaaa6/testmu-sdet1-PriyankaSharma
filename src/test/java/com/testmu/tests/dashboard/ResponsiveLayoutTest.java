package com.testmu.tests.dashboard;

import com.testmu.config.Config;
import com.testmu.pages.DashboardPage;
import com.testmu.pages.LoginPage;
import com.testmu.utils.DriverFactory;
import com.testmu.utils.BaseTest;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.*;

/**
 * Dashboard Module — Responsive layout across viewports.
 * Uses separate driver instances per test to isolate viewport sizes.
 */
@Test(groups = {"dashboard", "regression"})
public class ResponsiveLayoutTest extends BaseTest {

    @DataProvider(name = "viewports")
    public Object[][] viewports() {
        return new Object[][] {
            { "mobile",  375,  812 },
            { "tablet",  768, 1024 },
            { "desktop", 1440, 900 },
        };
    }

    @Test(dataProvider = "viewports",
          description = "Dashboard renders without horizontal overflow at each viewport")
    public void noHorizontalOverflowAtViewport(String name, int width, int height) {
        WebDriver vDriver = DriverFactory.getDriver(width, height);
        try {
            vDriver.manage().window().setSize(new Dimension(width, height));
            vDriver.get(Config.BASE_URL + "/login");

            // Log in
            vDriver.findElement(org.openqa.selenium.By.cssSelector("[data-testid='email']"))
                   .sendKeys(Config.VALID_EMAIL);
            vDriver.findElement(org.openqa.selenium.By.cssSelector("[data-testid='password']"))
                   .sendKeys(Config.VALID_PASSWORD);
            vDriver.findElement(org.openqa.selenium.By.cssSelector("[data-testid='login-submit']"))
                   .click();

            new org.openqa.selenium.support.ui.WebDriverWait(
                vDriver, java.time.Duration.ofSeconds(Config.EXPLICIT_WAIT))
                .until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("/dashboard"));

            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) vDriver;
            long scrollWidth = (Long) js.executeScript("return document.documentElement.scrollWidth");
            long clientWidth = (Long) js.executeScript("return document.documentElement.clientWidth");

            Assert.assertFalse(scrollWidth > clientWidth,
                String.format("Horizontal overflow at %s (%dx%d): scrollWidth=%d, clientWidth=%d",
                    name, width, height, scrollWidth, clientWidth));
        } finally {
            vDriver.quit();
        }
    }

    @Test(description = "Mobile hamburger menu opens side navigation")
    public void mobileHamburgerOpensNav() {
        WebDriver mDriver = DriverFactory.getDriver(375, 812);
        try {
            mDriver.manage().window().setSize(new Dimension(375, 812));
            mDriver.get(Config.BASE_URL + "/login");
            mDriver.findElement(org.openqa.selenium.By.cssSelector("[data-testid='email']"))
                   .sendKeys(Config.VALID_EMAIL);
            mDriver.findElement(org.openqa.selenium.By.cssSelector("[data-testid='password']"))
                   .sendKeys(Config.VALID_PASSWORD);
            mDriver.findElement(org.openqa.selenium.By.cssSelector("[data-testid='login-submit']"))
                   .click();

            new org.openqa.selenium.support.ui.WebDriverWait(
                mDriver, java.time.Duration.ofSeconds(Config.EXPLICIT_WAIT))
                .until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("/dashboard"));

            DashboardPage db = new DashboardPage(mDriver);
            Assert.assertTrue(db.isHamburgerVisible(), "Hamburger menu not visible on mobile");
            db.clickHamburger();
            Assert.assertTrue(db.isMobileNavVisible(), "Mobile nav did not open after hamburger click");
        } finally {
            mDriver.quit();
        }
    }
}
