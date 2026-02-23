package com.testmu.tests.dashboard;

import com.testmu.config.Config;
import com.testmu.pages.DashboardPage;
import com.testmu.pages.LoginPage;
import com.testmu.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Dashboard Module — Filter and sort behaviour.
 */
@Test(groups = {"dashboard", "regression"})
public class FilterSortTest extends BaseTest {

    private DashboardPage dashboard;

    @BeforeClass
    public void login() {
        new LoginPage(driver).open().login(Config.VALID_EMAIL, Config.VALID_PASSWORD);
        dashboard = new DashboardPage(driver);
    }

    @Test(description = "Status filter 'Failed' shows only failed test runs")
    public void statusFilterShowsOnlyFailed() {
        dashboard.filterByStatus("failed");
        List<String> statuses = dashboard.getStatusCellTexts();
        Assert.assertFalse(statuses.isEmpty(), "No rows returned after filtering by 'Failed'");
        for (String status : statuses) {
            Assert.assertTrue(status.equalsIgnoreCase("Failed"),
                "Expected all rows to have status 'Failed', found: '" + status + "'");
        }
    }

    @Test(description = "Date range filter limits results to specified period")
    public void dateRangeFilterLimitsResults() {
        dashboard.applyDateRange("2024-01-01", "2024-01-31");
        List<String> dates = dashboard.getDateCellTexts();
        for (String date : dates) {
            Assert.assertTrue(date.startsWith("2024-01"),
                "Out-of-range date found after date filter: '" + date + "'");
        }
    }

    @Test(description = "Clicking date column header twice sorts descending")
    public void sortByDateDescending() {
        dashboard.clickDateHeaderTwice();
        List<String> dates = dashboard.getDateCellTexts();
        if (dates.size() > 1) {
            List<String> sorted = dates.stream().sorted((a, b) -> b.compareTo(a)).toList();
            Assert.assertEquals(dates, sorted,
                "Dates are not in descending order after double-clicking column header");
        }
    }

    @Test(description = "Clear filters restores full result set")
    public void clearFiltersRestoresAllResults() {
        dashboard.filterByStatus("failed");
        int filteredCount = dashboard.getTableRowCount();

        dashboard.clearFilters();
        int totalCount = dashboard.getTableRowCount();

        Assert.assertTrue(totalCount >= filteredCount,
            "Clear filters should restore at least as many rows as the filtered view");
    }
}
