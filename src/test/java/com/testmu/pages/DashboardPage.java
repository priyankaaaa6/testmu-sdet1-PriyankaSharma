package com.testmu.pages;

import com.testmu.config.Config;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for the Dashboard page.
 */
public class DashboardPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(css = "[data-testid='widget-test-runs']")
    private WebElement widgetTestRuns;

    @FindBy(css = "[data-testid='widget-pass-rate']")
    private WebElement widgetPassRate;

    @FindBy(css = "[data-testid='widget-failed-tests']")
    private WebElement widgetFailedTests;

    @FindBy(css = "[data-testid='widget-coverage']")
    private WebElement widgetCoverage;

    @FindBy(css = "[data-testid='widget-skeleton']")
    private List<WebElement> skeletons;

    @FindBy(css = "[data-testid='widget-pass-rate'] [data-testid='metric-value']")
    private WebElement passRateValue;

    @FindBy(css = "[data-testid='status-filter']")
    private WebElement statusFilter;

    @FindBy(css = "[data-testid='date-from']")
    private WebElement dateFrom;

    @FindBy(css = "[data-testid='date-to']")
    private WebElement dateTo;

    @FindBy(css = "[data-testid='apply-filter']")
    private WebElement applyFilterBtn;

    @FindBy(css = "[data-testid='clear-filters']")
    private WebElement clearFiltersBtn;

    @FindBy(css = "[data-testid='col-header-date']")
    private WebElement dateColumnHeader;

    @FindBy(css = "[data-testid='run-table'] tbody tr")
    private List<WebElement> tableRows;

    @FindBy(css = "[data-testid='run-status']")
    private List<WebElement> statusCells;

    @FindBy(css = "[data-testid='run-date']")
    private List<WebElement> dateCells;

    @FindBy(css = "[data-testid='hamburger-menu']")
    private WebElement hamburgerMenu;

    @FindBy(css = "[data-testid='mobile-nav']")
    private WebElement mobileNav;

    @FindBy(css = "[data-testid='widget-user-management']")
    private List<WebElement> userManagementWidgets;

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(Config.EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    public boolean areAllCoreWidgetsVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOf(widgetTestRuns));
            wait.until(ExpectedConditions.visibilityOf(widgetPassRate));
            wait.until(ExpectedConditions.visibilityOf(widgetFailedTests));
            wait.until(ExpectedConditions.visibilityOf(widgetCoverage));
            return true;
        } catch (Exception e) { return false; }
    }

    public boolean areSkeletonsGone() {
        try {
            wait.until(ExpectedConditions.numberOfElementsToBe(
                By.cssSelector("[data-testid='widget-skeleton']"), 0));
            return true;
        } catch (Exception e) { return false; }
    }

    public String getPassRateText() {
        return wait.until(ExpectedConditions.visibilityOf(passRateValue)).getText();
    }

    public void filterByStatus(String status) {
        new Select(statusFilter).selectByValue(status);
        waitForNetworkIdle();
    }

    public void applyDateRange(String from, String to) {
        dateFrom.sendKeys(from);
        dateTo.sendKeys(to);
        applyFilterBtn.click();
        waitForNetworkIdle();
    }

    public void clearFilters() {
        clearFiltersBtn.click();
        waitForNetworkIdle();
    }

    public void clickDateHeaderTwice() {
        dateColumnHeader.click();
        waitForNetworkIdle();
        dateColumnHeader.click();
        waitForNetworkIdle();
    }

    public List<String> getStatusCellTexts() {
        return statusCells.stream().map(WebElement::getText).toList();
    }

    public List<String> getDateCellTexts() {
        return dateCells.stream().map(WebElement::getText).toList();
    }

    public int getTableRowCount() { return tableRows.size(); }

    public boolean isHamburgerVisible() {
        try { return hamburgerMenu.isDisplayed(); } catch (Exception e) { return false; }
    }

    public void clickHamburger() { hamburgerMenu.click(); }

    public boolean isMobileNavVisible() {
        try { return wait.until(ExpectedConditions.visibilityOf(mobileNav)).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public boolean isUserManagementWidgetVisible() {
        return !userManagementWidgets.isEmpty() && userManagementWidgets.get(0).isDisplayed();
    }

    public boolean hasHorizontalOverflow() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        long scrollWidth  = (Long) js.executeScript("return document.documentElement.scrollWidth");
        long clientWidth  = (Long) js.executeScript("return document.documentElement.clientWidth");
        return scrollWidth > clientWidth;
    }

    private void waitForNetworkIdle() {
        try { Thread.sleep(800); } catch (InterruptedException ignored) {}
    }
}
