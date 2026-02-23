package com.testmu.tests.dashboard;

import com.testmu.config.Config;
import com.testmu.pages.DashboardPage;
import com.testmu.pages.LoginPage;
import com.testmu.utils.BaseTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Dashboard Module — Cross-layer data accuracy validation.
 * Compares widget values with direct API calls to catch display bugs.
 */
@Test(groups = {"dashboard", "regression"})
public class DataAccuracyTest extends BaseTest {

    private DashboardPage dashboard;

    @BeforeClass
    public void login() {
        new LoginPage(driver).open().login(Config.VALID_EMAIL, Config.VALID_PASSWORD);
        dashboard = new DashboardPage(driver);
    }

    @Test(description = "Pass rate widget value matches calculation from API run summary")
    public void passRateMatchesApiCalculation() {
        // Fetch raw counts from the API
        Response apiResp = RestAssured.given()
            .baseUri(Config.API_BASE_URL)
            .header("Authorization", "Bearer " + Config.API_TOKEN)
            .get("/runs/summary");

        Assert.assertEquals(apiResp.statusCode(), 200,
            "API /runs/summary should return 200. Got: " + apiResp.statusCode());

        int passed = apiResp.jsonPath().getInt("passed");
        int total  = apiResp.jsonPath().getInt("total");
        int expectedRate = Math.round((float) passed / total * 100);

        // Read widget value
        String widgetText = dashboard.getPassRateText().replace("%", "").strip();
        int displayedRate = Integer.parseInt(widgetText);

        Assert.assertTrue(Math.abs(displayedRate - expectedRate) <= 1,
            String.format("Widget shows %d%% but API calculation gives %d%% (passed=%d, total=%d)",
                displayedRate, expectedRate, passed, total));
    }
}
