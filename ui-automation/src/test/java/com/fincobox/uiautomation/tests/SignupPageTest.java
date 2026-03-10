package com.fincobox.uiautomation.tests;

import com.fincobox.uiautomation.pages.SignupPage;
import com.fincobox.uiautomation.testconfig.TestCategory;
import com.fincobox.uiautomation.testconfig.TestType;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertTrue;

/**
 * Tests for the Signup page. Uses POM: SignupPage only; no WebDriver/locators in tests.
 * Run with: mvn test -DtestType=UI or -DtestType=FUNCTIONAL
 */
@TestCategory({TestType.UI, TestType.FUNCTIONAL})
class SignupPageTest extends BaseTest {

    private static final List<String> SIGNUP_PAGE_VISIBLE_KEYS = List.of(
        SignupPage.KEY_FORM_TITLE,
        SignupPage.KEY_COMPANY_NAME,
        SignupPage.KEY_COMPANY_TYPE,
        SignupPage.KEY_EMAIL,
        SignupPage.KEY_PASSWORD,
        SignupPage.KEY_SEND_OTP_BUTTON
    );

    private static final List<String> SIGNUP_MANDATORY_ASTERISK_KEYS = List.of(
        SignupPage.KEY_COMPANY_NAME_ASTERISK,
        SignupPage.KEY_COMPANY_TYPE_ASTERISK,
        SignupPage.KEY_FIRST_NAME_ASTERISK,
        SignupPage.KEY_LAST_NAME_ASTERISK,
        SignupPage.KEY_PHONE_ASTERISK,
        SignupPage.KEY_EMAIL_ASTERISK,
        SignupPage.KEY_PASSWORD_ASTERISK
    );

    @Test(description = "Signup page displays all key form elements")
    public void signupPage_elements_are_visible() {
        SignupPage signupPage = new SignupPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        signupPage.open();
        signupPage.waitUntilLoaded();

        assertElementsVisible(signupPage, SIGNUP_PAGE_VISIBLE_KEYS, "Signup page");
    }

    @Test(description = "Mandatory fields show asterisk indicators")
    public void signupPage_mandatory_asterisks_are_visible() {
        SignupPage signupPage = new SignupPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        signupPage.open();
        signupPage.waitUntilLoaded();

        assertElementsVisible(signupPage, SIGNUP_MANDATORY_ASTERISK_KEYS, "Signup page (mandatory asterisks)");
    }

    @Test(description = "Phone country dropdown has at least one option")
    public void signupPage_phone_country_dropdown_has_options() {
        SignupPage signupPage = new SignupPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        signupPage.open();
        signupPage.waitUntilLoaded();

        int optionCount = signupPage.getPhoneCountryOptionCount();
        assertTrue(optionCount >= 1, "Country dropdown should have at least 1 option, got: " + optionCount);
    }
}
