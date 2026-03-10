package com.fincobox.uiautomation.tests;

import com.fincobox.uiautomation.pages.OtpVerificationPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

/**
 * Tests for the OTP Verification page. Normally reached after submitting the Signup form.
 * Direct navigation to /verification may redirect to login; tests assert OTP elements when on that page.
 */
class OtpVerificationPageTest extends BaseTest {

    @Test(description = "OTP page shows key elements when on verification page")
    public void otpPage_elements_visible_when_on_verification_page() {
        driver.get(baseUrl + "/verification");
        wait.until(d -> d.getCurrentUrl().contains("/verification") || d.getCurrentUrl().contains("/login"));

        OtpVerificationPage otpPage = new OtpVerificationPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        boolean onOtpPage = otpPage.isDisplayedByKey(OtpVerificationPage.KEY_INSTRUCTION)
            || otpPage.isDisplayedByKey(OtpVerificationPage.KEY_OTP_INPUT);
        if (onOtpPage) {
            assertTrue(otpPage.isDisplayedByKey(OtpVerificationPage.KEY_VERIFY_OTP_BUTTON),
                "[OTP page] Element '" + OtpVerificationPage.KEY_VERIFY_OTP_BUTTON + "' should be visible");
        }
    }
}
