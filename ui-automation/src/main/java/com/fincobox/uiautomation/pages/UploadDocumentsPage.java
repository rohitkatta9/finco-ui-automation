package com.fincobox.uiautomation.pages;

import com.fincobox.uiautomation.InventoryLoader;
import com.fincobox.uiautomation.Platform;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object for the Upload Documents modal (opened from Landing page).
 * Includes the Add Bank and Add Marketplace / Payment Gateway sections as part of the same modal, not separate pages.
 */
public class UploadDocumentsPage extends BasePage {

    public static final String KEY_TITLE = "upload.title";
    public static final String KEY_CLOSE_BUTTON = "upload.closeButton";
    public static final String KEY_GENERAL_INFO_TITLE = "upload.generalInfoTitle";
    public static final String KEY_SALES_PLATFORM_LABEL = "upload.salesPlatformLabel";
    public static final String KEY_SALES_PLATFORM_DROPDOWN = "upload.salesPlatformDropdown";
    public static final String KEY_TYPE_OF_FINANCING_LABEL = "upload.typeOfFinancingLabel";
    public static final String KEY_TYPE_OF_FINANCING_DROPDOWN = "upload.typeOfFinancingDropdown";
    public static final String KEY_ADD_BANK_BUTTON = "upload.addBankButton";
    public static final String KEY_ADD_MARKETPLACE_BUTTON = "upload.addMarketplaceButton";
    public static final String KEY_SAVE_AND_CONTINUE = "upload.saveAndContinueButton";

    // Add Bank section (within Upload Documents modal)
    public static final String KEY_BANK_NAME_LABEL = "addbank.bankNameLabel";
    public static final String KEY_BANK_NAME_INPUT = "addbank.bankNameInput";
    public static final String KEY_ACCOUNT_NUMBER_LABEL = "addbank.accountNumberLabel";
    public static final String KEY_ACCOUNT_NUMBER_INPUT = "addbank.accountNumberInput";
    public static final String KEY_ADD_BANK_CANCEL = "addbank.cancelButton";
    public static final String KEY_SAVE_BANK_BUTTON = "addbank.saveBankButton";

    // Add Marketplace / Payment Gateway section (within Upload Documents modal)
    public static final String KEY_MARKETPLACE_NAME_LABEL = "addmarketplace.marketplaceNameLabel";
    public static final String KEY_MARKETPLACE_NAME_INPUT = "addmarketplace.marketplaceNameInput";
    public static final String KEY_COUNTRY_LABEL = "addmarketplace.countryLabel";
    public static final String KEY_COUNTRY_INPUT = "addmarketplace.countryInput";
    public static final String KEY_ADD_MARKETPLACE_CANCEL = "addmarketplace.cancelButton";
    public static final String KEY_ADD_MARKETPLACE_SAVE = "addmarketplace.saveButton";

    public UploadDocumentsPage(WebDriver driver, WebDriverWait wait, String baseUrl, Platform platform,
                               List<InventoryLoader.PageInventory> inventory) {
        super(driver, wait, baseUrl, platform, inventory);
    }

    /** Click "+ Add Bank" to open Add Bank form (scrolls into view if needed). */
    public void clickAddBank() {
        scrollIntoViewAndClickByKey(KEY_ADD_BANK_BUTTON);
    }

    /** Click "+ Add Marketplace" to open Add Marketplace form (scrolls into view if needed). */
    public void clickAddMarketplace() {
        scrollIntoViewAndClickByKey(KEY_ADD_MARKETPLACE_BUTTON);
    }

    /** Wait until the Upload Documents modal is visible. */
    public void waitForModalVisible() {
        waitUntilVisibleByKey(KEY_TITLE);
    }

    /** Open Sales Platform dropdown and wait for options to be visible. */
    public void openSalesPlatformDropdown() {
        clickByKey(KEY_SALES_PLATFORM_DROPDOWN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Amazon') or contains(.,'Noon')]")));
    }

    /** Open Type of Financing dropdown and wait for options to be visible. */
    public void openTypeOfFinancingDropdown() {
        clickByKey(KEY_TYPE_OF_FINANCING_DROPDOWN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(.,'Invoice Discounting') or contains(.,'Revenue Based Financing')]")));
    }

    /** Get visible text (e.g. after opening a dropdown). */
    public String getVisibleBodyText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    /** Close dropdown or overlay (escape). */
    public void closeDropdown() {
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
    }

    /** Close the Upload Documents modal (close button or escape). */
    public void closeModal() {
        try {
            if (isDisplayedByKey(KEY_CLOSE_BUTTON)) {
                clickByKey(KEY_CLOSE_BUTTON);
            } else {
                closeDropdown();
            }
        } catch (Exception e) {
            closeDropdown();
        }
    }

    // ——— Add Bank section (sub-form within Upload Documents modal) ———

    /** Wait until the Add Bank sub-form is visible (e.g. after clicking + Add Bank). */
    public void waitUntilAddBankFormVisible() {
        waitUntilLoaded(KEY_BANK_NAME_LABEL, KEY_BANK_NAME_INPUT);
    }

    /** Click Cancel in the Add Bank sub-form to close it and return to main Upload Documents view. */
    public void clickAddBankFormCancel() {
        clickByKey(KEY_ADD_BANK_CANCEL);
    }

    // ——— Add Marketplace / Payment Gateway section (sub-form within Upload Documents modal) ———

    /** Wait until the Add Marketplace sub-form is visible (e.g. after clicking + Add Marketplace). */
    public void waitUntilAddMarketplaceFormVisible() {
        waitUntilLoaded(KEY_MARKETPLACE_NAME_LABEL, KEY_MARKETPLACE_NAME_INPUT);
    }

    /** Click Cancel in the Add Marketplace sub-form to close it and return to main Upload Documents view. */
    public void clickAddMarketplaceFormCancel() {
        clickByKey(KEY_ADD_MARKETPLACE_CANCEL);
    }
}
