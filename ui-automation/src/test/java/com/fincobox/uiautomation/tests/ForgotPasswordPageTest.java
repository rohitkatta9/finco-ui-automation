package com.fincobox.uiautomation.tests;

import com.fincobox.uiautomation.pages.ForgotPasswordPage;
import com.fincobox.uiautomation.testconfig.TestCategory;
import com.fincobox.uiautomation.testconfig.TestType;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Tests for the Forgot / Reset Password page. Uses POM: ForgotPasswordPage.
 * Respects -Dtest.types=UI or Functional or both.
 * Run with: mvn test -DtestType=UI
 */
@TestCategory({TestType.UI})
public class ForgotPasswordPageTest extends BaseTest {

    private static final List<String> FORGOT_PASSWORD_VISIBLE_KEYS = List.of(
        ForgotPasswordPage.KEY_FORM_TITLE,
        ForgotPasswordPage.KEY_EMAIL_INPUT,
        ForgotPasswordPage.KEY_SUBMIT_BUTTON
    );

    @Test(description = "Forgot password page displays key elements")
    public void forgotPasswordPage_elements_are_visible() {
        ForgotPasswordPage forgotPage = new ForgotPasswordPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        forgotPage.open();
        forgotPage.waitUntilLoaded();

        assertElementsVisible(forgotPage, FORGOT_PASSWORD_VISIBLE_KEYS, "Forgot password page");
    }

    @Test(description = "Forgot password page: verify all elements from inventory (respects test.types)")
    public void forgotPasswordPage_all_elements_from_inventory() {
        ForgotPasswordPage forgotPage = new ForgotPasswordPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        forgotPage.open();
        forgotPage.waitUntilLoaded();

        assertPageElements("forgot_password", "/forgot-password", true);
    }
}
