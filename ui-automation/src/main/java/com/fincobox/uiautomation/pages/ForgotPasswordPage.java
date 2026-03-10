package com.fincobox.uiautomation.pages;

import com.fincobox.uiautomation.InventoryLoader;
import com.fincobox.uiautomation.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object for the Forgot Password page (/forgot-password).
 * Encapsulates locators; exposes only page actions. Fluent API for readable test workflows.
 */
public final class ForgotPasswordPage extends BasePage {

    private static final String ROUTE = "/forgot-password";

    public static final String PAGE_ID = "forgot_password";

    public static final String KEY_LOGO = "forgot.logo";
    public static final String KEY_HEADLINE = "forgot.headline";
    public static final String KEY_FORM_TITLE = "forgot.formTitleLabel";
    public static final String KEY_EMAIL_INPUT = "forgot.email_inputbox";
    public static final String KEY_SUBMIT_BUTTON = "forgot.submitButton";

    public ForgotPasswordPage(WebDriver driver, WebDriverWait wait, String baseUrl, Platform platform,
                              List<InventoryLoader.PageInventory> inventory) {
        super(driver, wait, baseUrl, platform, inventory);
    }

    // ——— Fluent page actions ———

    /** Open the Forgot Password page. */
    public ForgotPasswordPage open() {
        navigateTo(ROUTE);
        return this;
    }

    /** Wait until the page is loaded (form title or email input visible). */
    public ForgotPasswordPage waitUntilLoaded() {
        waitUntilLoaded(KEY_FORM_TITLE, KEY_EMAIL_INPUT);
        return this;
    }

    /** Enter email into the reset-request field. */
    public ForgotPasswordPage enterEmail(String email) {
        typeByKey(KEY_EMAIL_INPUT, email);
        return this;
    }

    /** Click the Submit / Send reset link button. */
    public ForgotPasswordPage clickSubmit() {
        clickByKey(KEY_SUBMIT_BUTTON);
        return this;
    }

    /** Whether the reset form is visible. */
    public boolean isResetFormVisible() {
        return isDisplayedByKey(KEY_FORM_TITLE) && isDisplayedByKey(KEY_EMAIL_INPUT);
    }
}
