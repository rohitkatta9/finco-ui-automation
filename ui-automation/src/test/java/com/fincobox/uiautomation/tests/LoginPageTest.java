package com.fincobox.uiautomation.tests;

import com.fincobox.uiautomation.pages.LoginPage;
import com.fincobox.uiautomation.pages.SignupPage;
import com.fincobox.uiautomation.testconfig.TestCategory;
import com.fincobox.uiautomation.testconfig.TestType;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertTrue;

/**
 * Tests for the Login (Sign In) page. Uses POM: LoginPage and SignupPage.
 * No hard waits; no WebDriver/locators in tests; reusable assertElementsVisible.
 * Run with: mvn test -DtestType=UI or -DtestType=SANITY
 */
@TestCategory({TestType.UI, TestType.SANITY})
class LoginPageTest extends BaseTest {

    private static final List<String> LOGIN_PAGE_VISIBLE_KEYS = List.of(
        LoginPage.KEY_LOGO,
        LoginPage.KEY_HEADLINE,
        LoginPage.KEY_WELCOME_LABEL,
        LoginPage.KEY_EMAIL_INPUT,
        LoginPage.KEY_PASSWORD_INPUT,
        LoginPage.KEY_SIGN_IN_BUTTON,
        LoginPage.KEY_SIGN_UP_LINK,
        LoginPage.KEY_DONT_HAVE_ACCOUNT
    );

    @Test(description = "Login page displays all key elements")
    public void loginPage_elements_are_visible() {
        LoginPage loginPage = new LoginPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        loginPage.open();
        loginPage.waitUntilLoaded();

        assertElementsVisible(loginPage, LOGIN_PAGE_VISIBLE_KEYS, "Login page");
    }

    @Test(description = "Sign up link navigates to signup page")
    public void clickSignUpLink_navigates_to_signup_page() {
        LoginPage loginPage = new LoginPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        loginPage.open();
        loginPage.waitUntilLoaded();

        loginPage.clickSignUpLink();
        wait.until(d -> d.getCurrentUrl().contains("signup"));

        SignupPage signupPage = new SignupPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        signupPage.waitUntilLoaded();
        assertTrue(signupPage.isDisplayedByKey(SignupPage.KEY_FORM_TITLE),
            "[Signup page] Element '" + SignupPage.KEY_FORM_TITLE + "' should be visible after navigation.");
    }
}
