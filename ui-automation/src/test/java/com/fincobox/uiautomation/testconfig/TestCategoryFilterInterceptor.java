package com.fincobox.uiautomation.testconfig;

import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * TestNG method interceptor that filters tests at runtime based on -DtestType.
 * When testType is not set, all tests run. When set (e.g. -DtestType=UI,SMOKE),
 * only methods (or their class) annotated with at least one matching {@link TestCategory} run.
 */
public class TestCategoryFilterInterceptor implements IMethodInterceptor {

    private static final String TEST_TYPE_PROPERTY = "testType";

    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
        Set<TestType> requested = TestType.fromSystemProperty(TEST_TYPE_PROPERTY);
        if (requested.isEmpty()) {
            return methods;
        }

        List<IMethodInstance> filtered = new ArrayList<>();
        for (IMethodInstance instance : methods) {
            if (matchesAny(instance, requested)) {
                filtered.add(instance);
            }
        }
        return filtered;
    }

    private static boolean matchesAny(IMethodInstance instance, Set<TestType> requested) {
        TestCategory onMethod = instance.getMethod().getConstructorOrMethod().getMethod().getAnnotation(TestCategory.class);
        if (onMethod != null) {
            for (TestType t : onMethod.value()) {
                if (requested.contains(t)) return true;
            }
        }
        Class<?> cls = instance.getMethod().getRealClass();
        TestCategory onClass = cls.getAnnotation(TestCategory.class);
        if (onClass != null) {
            for (TestType t : onClass.value()) {
                if (requested.contains(t)) return true;
            }
        }
        return false;
    }
}
