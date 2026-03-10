package com.fincobox.uiautomation.pages;

import com.fincobox.uiautomation.InteractionHelper;
import com.fincobox.uiautomation.InventoryLoader;
import com.fincobox.uiautomation.Platform;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object for the Signup page.
 * Encapsulates locators; exposes only page actions. Fluent API for readable test workflows.
 * No By or locators exposed; validations use key-based helpers.
 */
public class SignupPage extends BasePage {

    private static final String ROUTE = "/signup";

    // Private locator for dropdown options (not exposed outside page)
    private static final By COUNTRY_OPTIONS = By.cssSelector(".country-list li, [role='option']");
    private static final By COMPANY_TYPE_FIRST_OPTION = By.cssSelector("[id*='react-select'][id*='-option-'], .select__menu .select__option, [role='option']");

    // Element keys (for actions and test assertion lists – do not expose By)
    public static final String KEY_FORM_TITLE = "signup.formTitleLabel";
    public static final String KEY_COMPANY_NAME = "signup.company_name_inputbox";
    public static final String KEY_COMPANY_TYPE = "signup.company_type";
    public static final String KEY_EMAIL = "signup.email_inputbox";
    public static final String KEY_PASSWORD = "signup.password_inputbox";
    public static final String KEY_SEND_OTP_BUTTON = "signup.sendOtpButton";
    public static final String KEY_SIGN_IN_LINK = "signup.signInLinkText";
    public static final String KEY_PHONE_COUNTRY_DROPDOWN = "signup.phone_country_dropdown";
    public static final String KEY_COMPANY_NAME_ASTERISK = "signup.companyNameMandatoryAsteriskLabel";
    public static final String KEY_COMPANY_TYPE_ASTERISK = "signup.companyTypeMandatoryAsteriskLabel";
    public static final String KEY_FIRST_NAME_ASTERISK = "signup.firstNameMandatoryAsteriskLabel";
    public static final String KEY_LAST_NAME_ASTERISK = "signup.lastNameMandatoryAsteriskLabel";
    public static final String KEY_PHONE_ASTERISK = "signup.phoneMandatoryAsteriskLabel";
    public static final String KEY_EMAIL_ASTERISK = "signup.emailMandatoryAsteriskLabel";
    public static final String KEY_PASSWORD_ASTERISK = "signup.passwordMandatoryAsteriskLabel";

    private static final String KEY_FIRST_NAME = "signup.first_name_inputbox";
    private static final String KEY_LAST_NAME = "signup.last_name_inputbox";
    private static final String KEY_PHONE_NUMBER = "signup.phone_number_inputbox";
    private static final String KEY_COMPANY_WEBSITE = "signup.company_website_inputbox";
    private static final String KEY_ACCEPT_TNC = "signup.accept_tnc";
    private static final String KEY_ACCEPT_NDA = "signup.accept_nda";
    private static final String KEY_WHATSAPP_OPTIN = "signup.whatsapp_optin";

    public SignupPage(WebDriver driver, WebDriverWait wait, String baseUrl, Platform platform,
                     List<InventoryLoader.PageInventory> inventory) {
        super(driver, wait, baseUrl, platform, inventory);
    }

    // ——— Fluent page actions ———

    /** Open the Signup page. */
    public SignupPage open() {
        navigateTo(ROUTE);
        return this;
    }

    /** Wait until the signup form is loaded (form title visible). */
    public SignupPage waitUntilLoaded() {
        waitUntilLoaded(KEY_FORM_TITLE);
        return this;
    }

    /** Enter company name. */
    public SignupPage enterCompanyName(String companyName) {
        typeByKey(KEY_COMPANY_NAME, companyName);
        return this;
    }

    /** Enter company website URL. */
    public SignupPage enterCompanyWebsite(String url) {
        typeByKey(KEY_COMPANY_WEBSITE, url);
        return this;
    }

    /** Enter first name. */
    public SignupPage enterFirstName(String firstName) {
        typeByKey(KEY_FIRST_NAME, firstName);
        return this;
    }

    /** Enter last name. */
    public SignupPage enterLastName(String lastName) {
        typeByKey(KEY_LAST_NAME, lastName);
        return this;
    }

    /** Enter email. */
    public SignupPage enterEmail(String email) {
        typeByKey(KEY_EMAIL, email);
        return this;
    }

    /** Enter password. */
    public SignupPage enterPassword(String password) {
        typeByKey(KEY_PASSWORD, password);
        return this;
    }

    /** Enter phone number (after country is selected). */
    public SignupPage enterPhoneNumber(String phoneNumber) {
        typeByKey(KEY_PHONE_NUMBER, phoneNumber);
        return this;
    }

    /** Open company type dropdown and select the first option. */
    public SignupPage selectFirstCompanyType() {
        clickByKey(KEY_COMPANY_TYPE);
        WebElement firstOption = wait.until(ExpectedConditions.visibilityOfElementLocated(COMPANY_TYPE_FIRST_OPTION));
        InteractionHelper.scrollIntoViewAndClick(driver, firstOption);
        return this;
    }

    /** Open phone country dropdown, return count of options, then close dropdown. */
    public int getPhoneCountryOptionCount() {
        clickByKey(KEY_PHONE_COUNTRY_DROPDOWN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(COUNTRY_OPTIONS));
        int count = driver.findElements(COUNTRY_OPTIONS).size();
        closeDropdown();
        return count;
    }

    /** Dismiss dropdown or overlay. */
    public SignupPage closeDropdown() {
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        return this;
    }

    /** Accept terms and conditions (check checkbox). */
    public SignupPage acceptTermsAndConditions() {
        scrollIntoViewAndClickByKey(KEY_ACCEPT_TNC);
        return this;
    }

    /** Accept NDA (check checkbox). */
    public SignupPage acceptNda() {
        scrollIntoViewAndClickByKey(KEY_ACCEPT_NDA);
        return this;
    }

    /** Accept WhatsApp opt-in (check checkbox). */
    public SignupPage acceptWhatsAppOptIn() {
        scrollIntoViewAndClickByKey(KEY_WHATSAPP_OPTIN);
        return this;
    }

    /** Click Send OTP button. */
    public SignupPage clickSendOtp() {
        scrollIntoViewAndClickByKey(KEY_SEND_OTP_BUTTON);
        return this;
    }

    /** Whether the signup form is visible. */
    public boolean isSignupFormVisible() {
        return isDisplayedByKey(KEY_FORM_TITLE) && isDisplayedByKey(KEY_COMPANY_NAME);
    }
}
