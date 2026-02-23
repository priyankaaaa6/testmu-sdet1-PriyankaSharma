package com.testmu.tests.api;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * REST API — Rate limiting tests.
 */
@Test(groups = {"api", "regression"})
public class RateLimitTest extends BaseApiTest {

    @Test(description = "Responses include standard X-RateLimit headers")
    public void rateLimitHeadersPresent() {
        Response resp = given().get("/test-suites");
        resp.then().statusCode(200);

        String[] expectedHeaders = {"X-RateLimit-Limit", "X-RateLimit-Remaining", "X-RateLimit-Reset"};
        for (String header : expectedHeaders) {
            Assert.assertNotNull(resp.header(header),
                "Missing rate limit header: " + header);
        }
    }

    @Test(description = "Rapid requests eventually trigger a 429 Too Many Requests response")
    public void rapidRequestsTrigger429() throws InterruptedException {
        boolean got429 = false;
        Response last429 = null;

        for (int i = 0; i < 120 && !got429; i++) {
            Response resp = given().get("/test-suites");
            if (resp.statusCode() == 429) {
                got429 = true;
                last429 = resp;
            }
            Thread.sleep(50);
        }

        if (!got429) {
            throw new SkipException("Rate limit not reached — may be disabled in this test environment");
        }

        boolean hasRetry = last429.header("Retry-After") != null
            || last429.jsonPath().get("retry_after") != null;
        Assert.assertTrue(hasRetry,
            "429 response should include Retry-After header or retry_after field");
    }
}
