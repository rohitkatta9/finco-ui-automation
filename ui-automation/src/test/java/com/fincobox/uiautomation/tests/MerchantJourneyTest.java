package com.fincobox.uiautomation.tests;

import com.fincobox.uiautomation.SignupFlow;
import com.fincobox.uiautomation.pages.LandingPage;
import com.fincobox.uiautomation.pages.LoginPage;
import com.fincobox.uiautomation.pages.OtpVerificationPage;
import com.fincobox.uiautomation.pages.SignupPage;
import com.fincobox.uiautomation.pages.UploadDocumentsPage;
import com.fincobox.uiautomation.report.ReportUtils;
import com.fincobox.uiautomation.testconfig.TestCategory;
import com.fincobox.uiautomation.testconfig.TestType;
import com.fincobox.uiautomation.utils.WaitUtils;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

/**
 * Single flow test: one browser session.
 * 1. Login page → verify UI
 * 2. Sign up page → verify UI, country dropdown
 * 3. Sign up flow → OTP page
 * 4. OTP → wait for manual entry, verify OTP, landing
 * 5. Landing → verify UI, Next button state, My Profile menu
 * 6. Upload Documents modal → verify UI, dropdowns, Add Bank / Add Marketplace forms
 *
 * No hard waits except one documented delay for manual OTP entry. All interactions via page objects.
 * Run with: mvn test -DtestType=FUNCTIONAL or -DtestType=REGRESSION or -DtestType=SMOKE
 */
public class MerchantJourneyTest extends BaseTest {

    /** Only acceptable fixed delay: user manually enters OTP from email (no element to wait for). */
    private static final int MANUAL_OTP_WAIT_SECONDS = 15;

    @Test(description = "Full merchant journey: Login UI → Signup UI → Signup flow → OTP → Landing → Upload Documents")
    @TestCategory({TestType.FUNCTIONAL, TestType.REGRESSION, TestType.SMOKE, TestType.SLOW})
    public void fullMerchantJourney() throws InterruptedException {
        LoginPage loginPage = new LoginPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        loginPage.open();
        loginPage.waitUntilLoaded();
        assertPageElements("login", "/login", false);
        ReportUtils.logStep("Login page UI verified");

        loginPage.clickSignUpLink();
        wait.until(d -> d.getCurrentUrl().contains("signup"));
        SignupPage signupPage = new SignupPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        signupPage.waitUntilLoaded();
        assertPageElements("signup", "/signup", false);
        assertTrue(signupPage.getPhoneCountryOptionCount() >= 1, "Country dropdown should have at least 1 option");
        ReportUtils.logStep("Signup page UI and country dropdown verified");

        SignupFlow.run(driver, inventory);
        WaitUtils.waitForUrlContains(driver, "verification", WAIT_SECONDS);

        assertPageElements("otp_verification", "/verification", true);
        ReportUtils.logStep("OTP verification page displayed");
        Thread.sleep(MANUAL_OTP_WAIT_SECONDS * 1000L); // Manual step: user enters OTP; no element to wait for

        OtpVerificationPage otpPage = new OtpVerificationPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        String urlBeforeVerify = driver.getCurrentUrl();
        otpPage.clickVerifyOtp();
        WaitUtils.waitForUrlNotEquals(driver, urlBeforeVerify, 20);

        LandingPage landingPage = new LandingPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        landingPage.waitUntilLoaded();
        assertPageElements("landing", "/home", true);
        landingPage.hoverNextButton();
        assertTrue(landingPage.isNextButtonDisabled(), "Next button should be disabled on first landing");
        landingPage.openMyProfileMenu();
        assertTrue(landingPage.isChangePasswordOptionVisible(), "Change password option should be visible in profile menu");
        assertTrue(landingPage.isLogoutOptionVisible(), "Log out option should be visible in profile menu");
        landingPage.closeProfileMenu();
        ReportUtils.logStep("Landing page UI, Next button, and My Profile menu verified");

        landingPage.clickUploadButton();
        UploadDocumentsPage uploadPage = new UploadDocumentsPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        uploadPage.waitForModalVisible();
        assertPageElements("upload_documents", "/home", true);
        ReportUtils.logStep("Upload Documents modal opened and key elements verified");

        uploadPage.openSalesPlatformDropdown();
        String salesText = uploadPage.getVisibleBodyText();
        uploadPage.closeDropdown();
        assertTrue(salesText != null && salesText.contains("Amazon") && salesText.contains("Noon"),
            "Sales Platform options should include Amazon, Noon");
        ReportUtils.logStep("Sales Platform dropdown options verified (Amazon, Noon)");

        uploadPage.openTypeOfFinancingDropdown();
        String financingText = uploadPage.getVisibleBodyText();
        uploadPage.closeDropdown();
        assertTrue(financingText != null && financingText.contains("Invoice Discounting") && financingText.contains("Revenue Based Financing"),
            "Type of Financing options should include Invoice Discounting, Revenue Based Financing");
        ReportUtils.logStep("Type of Financing dropdown options verified");

        if (uploadPage.isDisplayedByKey(UploadDocumentsPage.KEY_ADD_BANK_BUTTON)) {
            uploadPage.clickAddBank();
            uploadPage.waitUntilAddBankFormVisible();
            assertPageElements("upload_documents_add_bank", "/home", true);
            uploadPage.clickAddBankFormCancel();
            ReportUtils.logStep("Add Bank form opened and cancelled");
        }

        if (uploadPage.isDisplayedByKey(UploadDocumentsPage.KEY_ADD_MARKETPLACE_BUTTON)) {
            uploadPage.clickAddMarketplace();
            uploadPage.waitUntilAddMarketplaceFormVisible();
            assertPageElements("upload_documents_add_marketplace", "/home", true);
            uploadPage.clickAddMarketplaceFormCancel();
            ReportUtils.logStep("Add Marketplace form opened and cancelled");
        }

        uploadPage.closeModal();
        ReportUtils.logStep("Upload Documents modal closed; journey completed");
    }
}
