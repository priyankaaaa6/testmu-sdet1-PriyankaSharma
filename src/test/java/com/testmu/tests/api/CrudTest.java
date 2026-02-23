package com.testmu.tests.api;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * REST API — Full CRUD lifecycle for /test-suites resource.
 */
@Test(groups = {"api", "regression"})
public class CrudTest extends BaseApiTest {

    private String suiteId;

    @BeforeClass
    public void createTestSuite() {
        Response resp = given()
            .body(Map.of("name", "CRUD Lifecycle Suite", "status", "draft"))
            .post("/test-suites");
        Assert.assertEquals(resp.statusCode(), 201, "Setup: failed to create test suite");
        suiteId = resp.jsonPath().getString("id");
        Assert.assertNotNull(suiteId, "Created suite should have an id");
    }

    @AfterClass(alwaysRun = true)
    public void deleteSuite() {
        if (suiteId != null) {
            given().delete("/test-suites/" + suiteId);
        }
    }

    @Test(description = "Create test suite returns 201 with id and name in body")
    public void createReturns201WithId() {
        Response resp = given()
            .body(Map.of("name", "Temp Create Suite", "status", "active"))
            .post("/test-suites");

        resp.then().statusCode(201).body("id", notNullValue()).body("name", equalTo("Temp Create Suite"));
        String tempId = resp.jsonPath().getString("id");
        given().delete("/test-suites/" + tempId); // cleanup
    }

    @Test(description = "GET by id returns 200 with matching id")
    public void getByIdReturns200() {
        given()
            .get("/test-suites/" + suiteId)
            .then()
            .statusCode(200)
            .body("id", equalTo(suiteId));
    }

    @Test(description = "PATCH updates the suite name and returns new value")
    public void patchUpdatesName() {
        given()
            .body(Map.of("name", "Updated Suite Name"))
            .patch("/test-suites/" + suiteId)
            .then()
            .statusCode(200)
            .body("name", equalTo("Updated Suite Name"));
    }

    @Test(description = "DELETE returns 204 and subsequent GET returns 404")
    public void deleteReturns204ThenGetReturns404() {
        // Create a fresh suite to delete so we don't break other tests
        Response create = given()
            .body(Map.of("name", "To Be Deleted", "status", "draft"))
            .post("/test-suites");
        String tempId = create.jsonPath().getString("id");

        given().delete("/test-suites/" + tempId).then().statusCode(204);
        given().get("/test-suites/" + tempId).then().statusCode(404);
    }

    @Test(description = "GET list with pagination returns data/total/page/per_page")
    public void listReturnsPaginatedResponse() {
        given()
            .queryParam("page", 1)
            .queryParam("per_page", 10)
            .get("/test-suites")
            .then()
            .statusCode(200)
            .body("data", instanceOf(java.util.List.class))
            .body("total", notNullValue())
            .body("page", equalTo(1))
            .body("per_page", equalTo(10));
    }
}
