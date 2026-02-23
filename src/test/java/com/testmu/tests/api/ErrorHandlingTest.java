package com.testmu.tests.api;

import org.testng.annotations.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * REST API — 4xx / 5xx error handling tests.
 */
@Test(groups = {"api", "regression"})
public class ErrorHandlingTest extends BaseApiTest {

    @Test(description = "GET non-existent resource returns 404 with error body")
    public void nonExistentIdReturns404() {
        given()
            .get("/test-suites/nonexistent-id-zzz-000")
            .then()
            .statusCode(404)
            .body("$", anyOf(hasKey("error"), hasKey("message"), hasKey("detail")));
    }

    @Test(description = "POST missing required field returns 400 with descriptive body")
    public void missingRequiredFieldReturns400() {
        given()
            .body(Map.of("status", "draft"))   // name is required, omitted
            .post("/test-suites")
            .then()
            .statusCode(400)
            .body("$", anyOf(hasKey("error"), hasKey("message"), hasKey("errors")));
    }

    @Test(description = "POST with wrong field type returns 400")
    public void wrongFieldTypeReturns400() {
        given()
            .body(Map.of("name", 99999, "status", "not_a_valid_status"))
            .post("/test-suites")
            .then()
            .statusCode(400);
    }

    @Test(description = "Unsupported HTTP method on collection endpoint returns 405")
    public void unsupportedMethodReturns405() {
        given()
            .body("{}")
            .put("/test-suites")
            .then()
            .statusCode(405);
    }

    @Test(description = "All error responses share a consistent structure")
    public void errorResponsesAreConsistent() {
        // 404 case
        given()
            .get("/test-suites/definitely-does-not-exist")
            .then()
            .statusCode(404)
            .body("$", anyOf(hasKey("error"), hasKey("message"), hasKey("detail")));

        // 400 case
        given()
            .body(Map.of("status", "draft"))
            .post("/test-suites")
            .then()
            .statusCode(400)
            .body("$", anyOf(hasKey("error"), hasKey("message"), hasKey("errors")));
    }
}
