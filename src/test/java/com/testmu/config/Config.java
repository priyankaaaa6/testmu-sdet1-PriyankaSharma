package com.testmu.config;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Centralised configuration — reads from environment variables first,
 * falls back to .env file for local development.
 */
public final class Config {

    private static final Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

    // ── Application Under Test ─────────────────────────────────────────────
    public static final String BASE_URL       = get("BASE_URL",       "https://demo.testmu.ai");
    public static final String API_BASE_URL   = get("API_BASE_URL",   "https://api.testmu.ai/v1");

    // ── Test Credentials ───────────────────────────────────────────────────
    public static final String VALID_EMAIL    = get("VALID_EMAIL",    "testuser@testmu.ai");
    public static final String VALID_PASSWORD = get("VALID_PASSWORD", "SecurePass@123");
    public static final String ADMIN_EMAIL    = get("ADMIN_EMAIL",    "admin@testmu.ai");
    public static final String ADMIN_PASSWORD = get("ADMIN_PASSWORD", "AdminPass@123");
    public static final String READONLY_EMAIL = get("READONLY_EMAIL", "readonly@testmu.ai");
    public static final String READONLY_PASSWORD = get("READONLY_PASSWORD", "ReadOnly@123");

    // ── API ────────────────────────────────────────────────────────────────
    public static final String API_TOKEN      = get("API_TOKEN",      "");
    public static final String INVALID_TOKEN  = "Bearer invalid_token_xyz_000";

    // ── LLM (Task 3) ───────────────────────────────────────────────────────
    public static final String ANTHROPIC_API_KEY = get("ANTHROPIC_API_KEY", "");
    public static final String LLM_MODEL         = "gemini-1.5-flash";
    public static final boolean LLM_ENABLED      = !ANTHROPIC_API_KEY.isBlank();

    // ── Browser ────────────────────────────────────────────────────────────
    public static final boolean HEADLESS       = Boolean.parseBoolean(get("HEADLESS", "true"));
    public static final int     IMPLICIT_WAIT  = 10;   // seconds
    public static final int     EXPLICIT_WAIT  = 15;   // seconds
    public static final int     PAGE_LOAD_TIMEOUT = 30; // seconds

    private Config() {}

    private static String get(String key, String defaultValue) {
        // System property first (set by Maven Surefire from CI env vars)
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) return sysProp;
        // Then environment variable
        String envVal = System.getenv(key);
        if (envVal != null && !envVal.isBlank()) return envVal;
        // Then .env file
        String dotenvVal = dotenv.get(key, null);
        if (dotenvVal != null && !dotenvVal.isBlank()) return dotenvVal;
        return defaultValue;
    }
}
