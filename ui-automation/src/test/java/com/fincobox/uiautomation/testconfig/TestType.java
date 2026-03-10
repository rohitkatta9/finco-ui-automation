package com.fincobox.uiautomation.testconfig;

/**
 * Strongly typed categories for test classification.
 * Used with {@link TestCategory} and {@link TestCategoryFilterInterceptor}.
 * Add new values here to support new categories with minimal change.
 */
public enum TestType {

    UI,
    FUNCTIONAL,
    API,
    SMOKE,
    SANITY,
    REGRESSION,
    SLOW;

    /** Parse comma-separated system property value (e.g. "UI,SMOKE") into enum set. */
    public static java.util.Set<TestType> fromSystemProperty(String propertyName) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isBlank()) {
            return java.util.Set.of();
        }
        return java.util.Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> {
                    try {
                        return TestType.valueOf(s.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
    }
}
