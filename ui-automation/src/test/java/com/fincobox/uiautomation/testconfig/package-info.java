/**
 * Test classification and dynamic execution.
 * <ul>
 *   <li>{@link com.fincobox.uiautomation.testconfig.TestType} – strongly typed categories (UI, SMOKE, REGRESSION, etc.).</li>
 *   <li>{@link com.fincobox.uiautomation.testconfig.TestCategory} – annotation to tag tests with one or more types.</li>
 *   <li>{@link com.fincobox.uiautomation.testconfig.TestCategoryFilterInterceptor} – TestNG interceptor; filters by -DtestType.</li>
 * </ul>
 * <p>CI examples: {@code mvn test -DtestType=UI}, {@code mvn test -DtestType=SMOKE,REGRESSION}
 */
package com.fincobox.uiautomation.testconfig;
