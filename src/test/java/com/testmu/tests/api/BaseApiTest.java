package com.testmu.tests.api;

import com.testmu.config.Config;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

/**
 * Base class for API tests — configures REST Assured with base URI and auth header.
 */
public abstract class BaseApiTest {

    protected static final String VALID_AUTH = "Bearer " + Config.API_TOKEN;
    protected static final String INVALID_AUTH = Config.INVALID_TOKEN;

    @BeforeClass
    public void configureRestAssured() {
        RestAssured.baseURI = Config.API_BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected RequestSpecification given() {
        return RestAssured.given()
            .header("Authorization", VALID_AUTH)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json");
    }

    protected RequestSpecification givenNoAuth() {
        return RestAssured.given()
            .header("Content-Type", "application/json");
    }

    protected RequestSpecification givenInvalidAuth() {
        return RestAssured.given()
            .header("Authorization", INVALID_AUTH)
            .header("Content-Type", "application/json");
    }
}
