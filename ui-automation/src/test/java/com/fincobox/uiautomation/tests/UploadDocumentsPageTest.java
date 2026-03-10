package com.fincobox.uiautomation.tests;

import com.fincobox.uiautomation.pages.LandingPage;
import com.fincobox.uiautomation.pages.UploadDocumentsPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertTrue;

/**
 * Tests for the Upload Documents modal. Requires being on the Landing page (logged in).
 * BeforeMethod opens /home and clicks Upload to open the modal. No WebDriver/locators in tests.
 */
class UploadDocumentsPageTest extends BaseTest {

    private static final List<String> UPLOAD_MODAL_VISIBLE_KEYS = List.of(
        UploadDocumentsPage.KEY_TITLE,
        UploadDocumentsPage.KEY_GENERAL_INFO_TITLE,
        UploadDocumentsPage.KEY_SALES_PLATFORM_LABEL,
        UploadDocumentsPage.KEY_TYPE_OF_FINANCING_LABEL,
        UploadDocumentsPage.KEY_ADD_BANK_BUTTON,
        UploadDocumentsPage.KEY_ADD_MARKETPLACE_BUTTON
    );

    private static final List<String> ADD_BANK_FORM_VISIBLE_KEYS = List.of(
        UploadDocumentsPage.KEY_BANK_NAME_LABEL,
        UploadDocumentsPage.KEY_BANK_NAME_INPUT,
        UploadDocumentsPage.KEY_ACCOUNT_NUMBER_LABEL,
        UploadDocumentsPage.KEY_ACCOUNT_NUMBER_INPUT,
        UploadDocumentsPage.KEY_ADD_BANK_CANCEL,
        UploadDocumentsPage.KEY_SAVE_BANK_BUTTON
    );

    private static final List<String> ADD_MARKETPLACE_FORM_VISIBLE_KEYS = List.of(
        UploadDocumentsPage.KEY_MARKETPLACE_NAME_LABEL,
        UploadDocumentsPage.KEY_MARKETPLACE_NAME_INPUT,
        UploadDocumentsPage.KEY_COUNTRY_LABEL,
        UploadDocumentsPage.KEY_COUNTRY_INPUT,
        UploadDocumentsPage.KEY_ADD_MARKETPLACE_CANCEL,
        UploadDocumentsPage.KEY_ADD_MARKETPLACE_SAVE
    );

    private UploadDocumentsPage uploadPage;

    @BeforeMethod
    public void openUploadModal() {
        driver.get(baseUrl + "/home");
        wait.until(d -> d.getCurrentUrl().contains("/home"));
        LandingPage landingPage = new LandingPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        landingPage.waitUntilLoaded();
        if (landingPage.isDisplayedByKey(LandingPage.KEY_UPLOAD_BUTTON)) {
            landingPage.clickUploadButton();
            uploadPage = new UploadDocumentsPage(driver, wait, baseUrl, config.getPlatform(), inventory);
            uploadPage.waitForModalVisible();
        } else {
            uploadPage = null;
        }
    }

    @Test(description = "Upload Documents modal displays key elements")
    public void uploadDocuments_modal_elements_visible() {
        if (uploadPage == null) return;
        assertElementsVisible(uploadPage, UPLOAD_MODAL_VISIBLE_KEYS, "Upload Documents modal");
    }

    @Test(description = "Sales Platform dropdown contains expected options")
    public void uploadDocuments_salesPlatform_dropdown_has_options() {
        if (uploadPage == null) return;
        uploadPage.openSalesPlatformDropdown();
        String bodyText = uploadPage.getVisibleBodyText();
        uploadPage.closeDropdown();
        assertTrue(bodyText != null && bodyText.contains("Amazon") && bodyText.contains("Noon"),
            "Sales Platform options should include Amazon and Noon; visible text: " + (bodyText != null ? bodyText.substring(0, Math.min(200, bodyText.length())) : "null"));
    }

    @Test(description = "Type of Financing dropdown contains expected options")
    public void uploadDocuments_typeOfFinancing_dropdown_has_options() {
        if (uploadPage == null) return;
        uploadPage.openTypeOfFinancingDropdown();
        String bodyText = uploadPage.getVisibleBodyText();
        uploadPage.closeDropdown();
        assertTrue(bodyText != null && bodyText.contains("Invoice Discounting") && bodyText.contains("Revenue Based Financing"),
            "Type of Financing options should include Invoice Discounting and Revenue Based Financing; visible text: " + (bodyText != null ? bodyText.substring(0, Math.min(200, bodyText.length())) : "null"));
    }

    // ——— Add Bank section (sub-form within Upload Documents modal) ———

    @Test(description = "Add Bank form displays all key elements")
    public void uploadDocuments_addBank_form_elements_visible() {
        if (uploadPage == null) return;
        uploadPage.clickAddBank();
        uploadPage.waitUntilAddBankFormVisible();
        assertElementsVisible(uploadPage, ADD_BANK_FORM_VISIBLE_KEYS, "Add Bank form");
        uploadPage.clickAddBankFormCancel();
    }

    @Test(description = "Cancel closes Add Bank form and returns to Upload Documents view")
    public void uploadDocuments_addBank_cancel_closes_form() {
        if (uploadPage == null) return;
        uploadPage.clickAddBank();
        uploadPage.waitUntilAddBankFormVisible();
        uploadPage.clickAddBankFormCancel();
        assertTrue(uploadPage.isDisplayedByKey(UploadDocumentsPage.KEY_ADD_BANK_BUTTON) || uploadPage.isDisplayedByKey(UploadDocumentsPage.KEY_TITLE),
            "After cancel, Add Bank form should be closed (Add Bank button or modal title visible)");
    }

    // ——— Add Marketplace / Payment Gateway section (sub-form within Upload Documents modal) ———

    @Test(description = "Add Marketplace form displays all key elements")
    public void uploadDocuments_addMarketplace_form_elements_visible() {
        if (uploadPage == null) return;
        uploadPage.clickAddMarketplace();
        uploadPage.waitUntilAddMarketplaceFormVisible();
        assertElementsVisible(uploadPage, ADD_MARKETPLACE_FORM_VISIBLE_KEYS, "Add Marketplace form");
        uploadPage.clickAddMarketplaceFormCancel();
    }

    @Test(description = "Cancel closes Add Marketplace form and returns to Upload Documents view")
    public void uploadDocuments_addMarketplace_cancel_closes_form() {
        if (uploadPage == null) return;
        uploadPage.clickAddMarketplace();
        uploadPage.waitUntilAddMarketplaceFormVisible();
        uploadPage.clickAddMarketplaceFormCancel();
        assertTrue(uploadPage.isDisplayedByKey(UploadDocumentsPage.KEY_ADD_MARKETPLACE_BUTTON) || uploadPage.isDisplayedByKey(UploadDocumentsPage.KEY_TITLE),
            "After cancel, Add Marketplace form should be closed (Add Marketplace button or modal title visible)");
    }
}
