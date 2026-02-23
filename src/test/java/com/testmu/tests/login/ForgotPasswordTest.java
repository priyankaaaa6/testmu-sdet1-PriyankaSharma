package com.testmu.tests.login;

import com.testmu.config.Config;
import com.testmu.utils.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Login Module — Forgot password flow.
 */
@Test(groups = {"login", "regression"})
public class ForgotPasswordTest extends BaseTest {

    @Test(description = "Forgot Password link navigates to reset page")
    public void forgotPasswordLinkNavigatesToResetPage() {
        driver.get(Config.BASE_URL + "/login");
        driver.findElement(By.cssSelector("[data-testid='forgot-password-link']")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("/forgot-password"),
            "Expected URL to contain /forgot-password. Got: " + driver.getCurrentUrl());
    }

    @Test(description = "Valid email on reset page shows confirmation message")
    public void validEmailShowsConfirmation() {
        driver.get(Config.BASE_URL + "/forgot-password");
        driver.findElement(By.cssSelector("[data-testid='reset-email']")).sendKeys(Config.VALID_EMAIL);
        driver.findElement(By.cssSelector("[data-testid='reset-submit']")).click();

        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(Config.EXPLICIT_WAIT));
        var success = w.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("[data-testid='reset-success']")));
        Assert.assertTrue(success.getText().toLowerCase().contains("check your email"),
            "Success message should reference checking email. Got: " + success.getText());
    }

    @Test(description = "Unknown email shows same confirmation (prevents user enumeration)")
    public void unknownEmailShowsSameConfirmation() {
        driver.get(Config.BASE_URL + "/forgot-password");
        driver.findElement(By.cssSelector("[data-testid='reset-email']"))
              .sendKeys("doesnotexist@testmu.ai");
        driver.findElement(By.cssSelector("[data-testid='reset-submit']")).click();

        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(Config.EXPLICIT_WAIT));
        var success = w.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("[data-testid='reset-success']")));
        Assert.assertTrue(success.getText().toLowerCase().contains("check your email"),
            "Same message should appear for unknown emails to prevent enumeration");
    }
}
