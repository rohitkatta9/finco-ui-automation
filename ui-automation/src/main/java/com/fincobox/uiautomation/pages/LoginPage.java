package com.fincobox.uiautomation.pages;

import com.fincobox.uiautomation.InventoryLoader;
import com.fincobox.uiautomation.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object for the Login (Sign In) page.
 * Encapsulates locators; exposes only page actions. Fluent API for readable test workflows.
 */
public class LoginPage extends BasePage {

    private static final String ROUTE = "/login";

    // Element keys (used for actions and for test assertion lists – do not expose By)
    public static final String KEY_LOGO = "login.logo";
    public static final String KEY_HEADLINE = "login.headline";
    public static final String KEY_WELCOME_LABEL = "login.welcomeLabel";
    public static final String KEY_EMAIL_INPUT = "login.email_inputbox";
    public static final String KEY_PASSWORD_INPUT = "login.password_inputbox";
    public static final String KEY_SIGN_IN_BUTTON = "login.signInButton";
    public static final String KEY_SIGN_UP_LINK = "login.signUpLinkText";
    public static final String KEY_FORGOT_PASSWORD_LINK = "login.forgotPasswordLinkText";
    public static final String KEY_DONT_HAVE_ACCOUNT = "login.dontHaveAccountLabel";

    public LoginPage(WebDriver driver, WebDriverWait wait, String baseUrl, Platform platform,
                     List<InventoryLoader.PageInventory> inventory) {
        super(driver, wait, baseUrl, platform, inventory);
    }

    // ——— Fluent page actions (return this for chaining) ———

    /** Open the Login page. */
    public LoginPage open() {
        navigateTo(ROUTE);
        return this;
    }

    /** Wait until the login page is loaded (email input or logo visible). */
    public LoginPage waitUntilLoaded() {
        waitUntilLoaded(KEY_EMAIL_INPUT, KEY_LOGO);
        return this;
    }

    /** Enter email into the email field. */
    public LoginPage enterEmail(String email) {
        typeByKey(KEY_EMAIL_INPUT, email);
        return this;
    }

    /** Enter password into the password field. */
    public LoginPage enterPassword(String password) {
        typeByKey(KEY_PASSWORD_INPUT, password);
        return this;
    }

    /** Click the Sign In button. */
    public LoginPage clickSignIn() {
        clickByKey(KEY_SIGN_IN_BUTTON);
        return this;
    }

    /** Click the Sign up link (navigates to Signup page). */
    public LoginPage clickSignUpLink() {
        clickByKey(KEY_SIGN_UP_LINK);
        return this;
    }

    /** Click the Forgot Password link. */
    public LoginPage clickForgotPasswordLink() {
        clickByKey(KEY_FORGOT_PASSWORD_LINK);
        return this;
    }

    // ——— Page-specific validation (reuses BasePage helper; no locator exposure) ———

    /** Whether the login form is visible (e.g. email field present). */
    public boolean isLoginFormVisible() {
        return isDisplayedByKey(KEY_EMAIL_INPUT);
    }
}
