package com.fincobox.uiautomation.testconfig;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Tags a test method or class with one or more categories for dynamic execution.
 * Use with {@link TestCategoryFilterInterceptor} and -DtestType=UI,SMOKE etc.
 *
 * <p>Example:
 * <pre>
 * &#64;Test
 * &#64;TestCategory({TestType.UI, TestType.SANITY})
 * public void loginPage_elements_are_visible() { ... }
 * </pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface TestCategory {

    TestType[] value();
}
