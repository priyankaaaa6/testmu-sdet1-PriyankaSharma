package com.testmu.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.testmu.config.Config;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Task 3 — Option A: LLM Failure Explainer (Google Gemini API - FREE)
 *
 * WHY OPTION A OVER OPTION B:
 *   Option A delivers immediate, actionable insight at the exact moment CI breaks.
 *   Option B (Flaky Classifier) needs multiple run histories which don't exist for a new suite.
 *   Option A works from the very first failure and shortens the debug loop directly.
 *
 * HOW IT WORKS:
 *   1. LLMFailureListener captures failure details on test failure
 *   2. This class calls Google Gemini API (FREE - no credit card needed)
 *   3. Gemini returns JSON: whatBroke, likelyCause, suggestedFix
 *   4. ExtentReportListener embeds the explanation in the HTML report
 *
 * GET FREE KEY: https://aistudio.google.com -> Get API Key
 * REAL API CALL: Yes - OkHttp POST to Gemini. Not mocked.
 */
public final class LLMExplainer {

    private static final Logger log = LoggerFactory.getLogger(LLMExplainer.class);

    // Gemini free API endpoint
    private static final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";

    private static final MediaType JSON_MEDIA = MediaType.get("application/json; charset=utf-8");
    private static final ObjectMapper mapper = new ObjectMapper();

    private static final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();

    private LLMExplainer() {}

    public record Explanation(
            String whatBroke,
            String likelyCause,
            String suggestedFix,
            String rawResponse,
            String modelUsed,
            String error
    ) {
        public boolean hasError() { return error != null; }

        public String toReportBlock(String testName) {
            String divider = "─".repeat(64);
            if (hasError()) {
                return String.format(
                    "\n%s\n🤖  LLM Failure Analysis  [Model: %s]\n%s\n⚠  Error: %s\n%s\n",
                    divider, modelUsed, divider, error, divider);
            }
            return String.format("""

                %s
                🤖  LLM Failure Analysis  [Model: %s]
                %s

                WHAT BROKE:
                %s

                LIKELY CAUSE:
                %s

                SUGGESTED FIX:
                %s
                %s
                """, divider, modelUsed, divider, whatBroke, likelyCause, suggestedFix, divider);
        }
    }

    public static Explanation explain(
            String testName,
            String errorMessage,
            String stackTrace,
            String pageSource,
            String apiResponse) {

        if (!Config.LLM_ENABLED) {
            return new Explanation(
                "LLM disabled — set ANTHROPIC_API_KEY to your Gemini key to enable.",
                "", "", "", "none",
                "ANTHROPIC_API_KEY not configured");
        }

        String prompt = buildPrompt(testName, errorMessage, stackTrace, pageSource, apiResponse);

        try {
            String rawJson = callGeminiApi(prompt);
            return parseResponse(rawJson);
        } catch (Exception e) {
            log.error("Gemini API call failed for test {}: {}", testName, e.getMessage());
            return new Explanation("Gemini API call failed.", "", "", "", Config.LLM_MODEL, e.getMessage());
        }
    }

    private static String buildPrompt(
            String testName, String errorMessage,
            String stackTrace, String pageSource, String apiResponse) {

        StringBuilder ctx = new StringBuilder();
        ctx.append("TEST NAME: ").append(testName).append("\n\n");
        ctx.append("ERROR MESSAGE:\n").append(errorMessage).append("\n\n");
        ctx.append("STACK TRACE:\n").append(truncate(stackTrace, 2000)).append("\n");

        if (pageSource != null && !pageSource.isBlank()) {
            ctx.append("\nPAGE HTML SNAPSHOT:\n").append(truncate(pageSource, 3000)).append("\n");
        }
        if (apiResponse != null && !apiResponse.isBlank()) {
            ctx.append("\nAPI RESPONSE BODY:\n").append(truncate(apiResponse, 2000)).append("\n");
        }

        return """
            You are a senior QA engineer reviewing an automated Selenium + TestNG test failure.
            Analyse the failure context below and respond in this EXACT JSON format — no markdown,
            no code fences, no preamble, just raw JSON:

            {
              "whatBroke": "One sentence: what the test was checking and what actually happened.",
              "likelyCause": "2-3 sentences: most probable root cause — mention selectors, locators, endpoints, or data where visible.",
              "suggestedFix": "Numbered steps to fix the test or the application. Be specific."
            }

            Failure context:
            ────────────────
            """ + ctx + """
            ────────────────

            Respond ONLY with valid JSON. No markdown. No preamble.
            """;
    }

    private static String callGeminiApi(String userPrompt) throws IOException {

        // Gemini request format:
        // { "contents": [ { "parts": [ { "text": "..." } ] } ] }
        ObjectNode body = mapper.createObjectNode();

        ArrayNode contents = body.putArray("contents");
        ObjectNode content = contents.addObject();
        ArrayNode parts = content.putArray("parts");
        ObjectNode part = parts.addObject();
        part.put("text", userPrompt);

        // Keep temperature low for deterministic JSON output
        ObjectNode generationConfig = body.putObject("generationConfig");
        generationConfig.put("temperature", 0.2);
        generationConfig.put("maxOutputTokens", 700);

        RequestBody requestBody = RequestBody.create(mapper.writeValueAsString(body), JSON_MEDIA);

        // Gemini uses API key as URL query param (not a header)
        String urlWithKey = GEMINI_API_URL + "?key=" + Config.ANTHROPIC_API_KEY;

        Request request = new Request.Builder()
                .url(urlWithKey)
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build();

        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Gemini API returned HTTP " + response.code()
                    + ": " + (response.body() != null ? response.body().string() : "no body"));
            }
            String responseBody = response.body().string();
            log.debug("Raw Gemini API response: {}", responseBody);
            return responseBody;
        }
    }

    private static Explanation parseResponse(String apiResponseJson) {
        try {
            JsonNode root = mapper.readTree(apiResponseJson);

            // Gemini response path:
            // candidates[0] -> content -> parts[0] -> text
            String text = root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text")
                    .asText()
                    .strip();

            // Strip markdown fences if Gemini wrapped the JSON anyway
            text = text.replaceAll("(?s)```json\\s*", "").replaceAll("```", "").strip();

            JsonNode parsed = mapper.readTree(text);
            return new Explanation(
                parsed.path("whatBroke").asText(""),
                parsed.path("likelyCause").asText(""),
                parsed.path("suggestedFix").asText(""),
                text,
                Config.LLM_MODEL,
                null
            );

        } catch (Exception e) {
            return new Explanation(
                "Gemini returned non-JSON response.",
                "", "", apiResponseJson,
                Config.LLM_MODEL,
                "JSON parse error: " + e.getMessage()
            );
        }
    }

    private static String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen) + "…[truncated]";
    }
}
