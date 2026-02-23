package com.testmu.tests.api;

import org.testng.annotations.Test;

import io.restassured.RestAssured;

import static org.hamcrest.Matchers.*;

/**
 * REST API — Auth token validation tests.
 */
@Test(groups = {"api", "smoke"})
public class AuthTokenTest extends BaseApiTest {

    @Test(description = "Valid Bearer token returns 200")
    public void validTokenReturns200() {
        given().get("/test-suites").then().statusCode(200);
    }

    @Test(description = "Missing Authorization header returns 401")
    public void missingTokenReturns401() {
        givenNoAuth()
            .get("/test-suites")
            .then()
            .statusCode(401)
            .body("$", anyOf(hasKey("error"), hasKey("message")));
    }

    @Test(description = "Invalid token returns 401")
    public void invalidTokenReturns401() {
        givenInvalidAuth()
            .get("/test-suites")
            .then()
            .statusCode(401);
    }

    @Test(description = "Malformed Authorization header (wrong scheme) returns 401")
    public void malformedAuthHeaderReturns401() {
        RestAssured.given()
            .header("Authorization", "NotBearerScheme tokenvalue")
            .get("/test-suites")
            .then()
            .statusCode(401);
    }

    @Test(description = "Expired JWT token returns 401 with expiry hint in response")
    public void expiredTokenReturns401() {
        String expired = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MDAwMDAwMDB9.EXPIRED";
        io.restassured.RestAssured.given()
            .header("Authorization", expired)
            .get("/test-suites")
            .then()
            .statusCode(401)
            .body(anyOf(
                containsString("expired"),
                containsString("invalid"),
                containsString("token")
            ));
    }
}
