package com.testmu.tests.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * REST API — JSON schema validation tests.
 */
@Test(groups = {"api", "regression"})
public class SchemaValidationTest extends BaseApiTest {

    private static final Pattern UUID_PATTERN = Pattern.compile(
        "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"
    );

    private static final String SUITE_SCHEMA_JSON = """
        {
          "$schema": "http://json-schema.org/draft-07/schema#",
          "type": "object",
          "required": ["id", "name", "status", "created_at", "test_count"],
          "properties": {
            "id":         { "type": "string", "minLength": 1 },
            "name":       { "type": "string", "minLength": 1 },
            "status":     { "type": "string", "enum": ["active", "archived", "draft"] },
            "created_at": { "type": "string" },
            "test_count": { "type": "integer", "minimum": 0 }
          }
        }
        """;

    private static final String LIST_SCHEMA_JSON = """
        {
          "$schema": "http://json-schema.org/draft-07/schema#",
          "type": "object",
          "required": ["data", "total", "page", "per_page"],
          "properties": {
            "data":     { "type": "array" },
            "total":    { "type": "integer" },
            "page":     { "type": "integer" },
            "per_page": { "type": "integer" }
          }
        }
        """;

    private JsonSchema suiteSchema;
    private JsonSchema listSchema;
    private final ObjectMapper mapper = new ObjectMapper();
    private String createdSuiteId;

    @BeforeClass
    public void setupSchemas() throws Exception {
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
        suiteSchema = factory.getSchema(SUITE_SCHEMA_JSON);
        listSchema  = factory.getSchema(LIST_SCHEMA_JSON);

        // Create a suite to validate
        Response resp = given()
            .body(Map.of("name", "Schema Validation Suite", "status", "active"))
            .post("/test-suites");
        Assert.assertEquals(resp.statusCode(), 201);
        createdSuiteId = resp.jsonPath().getString("id");
    }

    @Test(description = "GET by id response body matches TestSuite JSON schema")
    public void singleSuiteMatchesSchema() throws Exception {
        String body = given()
            .get("/test-suites/" + createdSuiteId)
            .then().statusCode(200)
            .extract().body().asString();

        JsonNode node = mapper.readTree(body);
        Set<ValidationMessage> errors = suiteSchema.validate(node);
        Assert.assertTrue(errors.isEmpty(),
            "Schema validation failed for single suite response: " + errors);
    }

    @Test(description = "GET list response matches paginated list schema")
    public void listResponseMatchesSchema() throws Exception {
        String body = given()
            .queryParam("per_page", 5)
            .get("/test-suites")
            .then().statusCode(200)
            .extract().body().asString();

        JsonNode root = mapper.readTree(body);
        Set<ValidationMessage> listErrors = listSchema.validate(root);
        Assert.assertTrue(listErrors.isEmpty(),
            "List schema validation failed: " + listErrors);

        // Validate each item in data[] against the suite schema
        for (JsonNode item : root.path("data")) {
            Set<ValidationMessage> itemErrors = suiteSchema.validate(item);
            Assert.assertTrue(itemErrors.isEmpty(),
                "Item schema validation failed: " + itemErrors + " for item: " + item);
        }
    }

    @Test(description = "Created suite ID is a valid UUID")
    public void createdSuiteIdIsUuid() {
        Assert.assertTrue(UUID_PATTERN.matcher(createdSuiteId).matches(),
            "Expected UUID format for suite id, got: " + createdSuiteId);
    }

    @org.testng.annotations.AfterClass(alwaysRun = true)
    public void cleanup() {
        if (createdSuiteId != null) given().delete("/test-suites/" + createdSuiteId);
    }
}
