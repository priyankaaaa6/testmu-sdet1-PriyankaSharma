package com.testmu.pages;

import com.testmu.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the Login page.
 * All selectors are centralised here — update one place if the UI changes.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(css = "[data-testid='email']")
    private WebElement emailField;

    @FindBy(css = "[data-testid='password']")
    private WebElement passwordField;

    @FindBy(css = "[data-testid='login-submit']")
    private WebElement submitButton;

    @FindBy(css = "[data-testid='login-error']")
    private WebElement errorMessage;

    @FindBy(css = "[data-testid='email-error']")
    private WebElement emailValidationError;

    @FindBy(css = "[data-testid='password-error']")
    private WebElement passwordValidationError;

    @FindBy(css = "[data-testid='forgot-password-link']")
    private WebElement forgotPasswordLink;

    @FindBy(css = "[data-testid='remember-me']")
    private WebElement rememberMeCheckbox;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(Config.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    public LoginPage open() {
        driver.get(Config.BASE_URL + "/login");
        return this;
    }

    public LoginPage enterEmail(String email) {
        wait.until(ExpectedConditions.visibilityOf(emailField));
        emailField.clear();
        emailField.sendKeys(email);
        return this;
    }

    public LoginPage enterPassword(String password) {
        passwordField.clear();
        passwordField.sendKeys(password);
        return this;
    }

    public LoginPage checkRememberMe() {
        if (!rememberMeCheckbox.isSelected()) rememberMeCheckbox.click();
        return this;
    }

    public void clickSubmit() {
        submitButton.click();
    }

    public LoginPage login(String email, String password) {
        enterEmail(email).enterPassword(password).clickSubmit();
        return this;
    }

    public void clickForgotPassword() {
        forgotPasswordLink.click();
    }

    // ── Assertions helpers ──────────────────────────────────────────────────

    public boolean isErrorVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(errorMessage)).isDisplayed();
        } catch (Exception e) { return false; }
    }

    public String getErrorText() {
        return wait.until(ExpectedConditions.visibilityOf(errorMessage)).getText();
    }

    public boolean isEmailValidationVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(emailValidationError)).isDisplayed();
        } catch (Exception e) { return false; }
    }

    public String getCurrentUrl() { return driver.getCurrentUrl(); }

    public boolean isOnDashboard() {
        try {
            wait.until(ExpectedConditions.urlContains("/dashboard"));
            return true;
        } catch (Exception e) { return false; }
    }
}
