package com.fincobox.uiautomation.pages;

import com.fincobox.uiautomation.InventoryLoader;
import com.fincobox.uiautomation.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object for the OTP Verification page (after Send OTP on signup).
 */
public class OtpVerificationPage extends BasePage {

    public static final String KEY_HEADLINE = "otp.headlineLabel";
    public static final String KEY_INSTRUCTION = "otp.instructionLabel";
    public static final String KEY_OTP_INPUT = "otp.otp_inputbox";
    public static final String KEY_VERIFY_OTP_BUTTON = "otp.verifyOtpButton";
    public static final String KEY_RESEND_OTP = "otp.resendOtpLinkText";

    public OtpVerificationPage(WebDriver driver, WebDriverWait wait, String baseUrl, Platform platform,
                               List<InventoryLoader.PageInventory> inventory) {
        super(driver, wait, baseUrl, platform, inventory);
    }

    /** Click the Verify OTP button. */
    public void clickVerifyOtp() {
        clickByKey(KEY_VERIFY_OTP_BUTTON);
    }
}
