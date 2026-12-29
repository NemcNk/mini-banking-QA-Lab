package com.minibank.qa.common;

/**
 * Provides centralized configuration for automated tests.
 * <p>
 * Configuration values are read from environment variables, allowing
 * the same test code to run in different environments, such as locally
 * on a developer's machine or in a CI pipeline.
 * <p>
 * Default values are used when the corresponding environment variables
 * are not set or contain blank values.
 */
public final class TestConfig {

    /**
     * Prevents instantiation of this utility class.
     */
    private TestConfig() {}

    /**
     * Returns the URL of the backend application under test.
     * <p>
     * The value is read from the {@code BACKEND_URL} environment variable.
     * If the variable is not set or is blank, {@code http://localhost:8080}
     * is used as the default value.
     *
     * @return the backend application URL
     */
    public static String backendUrl() {
        return env("BACKEND_URL", "http://localhost:8080");
    }

    /**
     * Returns the secret used for test control operations.
     * <p>
     * The value is read from the {@code TEST_CONTROL_SECRET} environment
     * variable. If the variable is not set or is blank,
     * {@code local-test-secret} is used as the default value.
     *
     * @return the test control secret
     */
    public static String testControlSecret() {
        return env("TEST_CONTROL_SECRET", "local-test-secret");
    }

    /**
     * Retrieves an environment variable or returns its fallback value.
     * <p>
     * The fallback is used if the environment variable is not defined
     * or contains only whitespace characters.
     *
     * @param name the name of the environment variable
     * @param fallback the default value to use
     * @return the environment variable value or the fallback value
     */
    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
