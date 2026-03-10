package com.fincobox.uiautomation.tests;

import com.fincobox.uiautomation.pages.LandingPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertTrue;

/**
 * Tests for the Landing (Home/Dashboard) page.
 * Requires the user to be logged in. If /home redirects to login, tests will fail.
 */
class LandingPageTest extends BaseTest {

    private static final List<String> LANDING_VISIBLE_KEYS = List.of(
        LandingPage.KEY_UPLOAD_BUTTON
    );

    @Test(description = "Landing page shows key elements when logged in")
    public void landingPage_elements_visible_when_logged_in() {
        driver.get(baseUrl + "/home");
        wait.until(d -> d.getCurrentUrl().contains("/home"));

        LandingPage landingPage = new LandingPage(driver, wait, baseUrl, config.getPlatform(), inventory);
        landingPage.waitUntilLoaded();
        assertTrue(landingPage.isDisplayedByKey(LandingPage.KEY_GREETING) || landingPage.isDisplayedByKey(LandingPage.KEY_UPLOAD_DOCUMENTS_TITLE),
            "[Landing page] Greeting or Upload Documents title should be visible when on landing");
        assertElementsVisible(landingPage, LANDING_VISIBLE_KEYS, "Landing page");
    }
}
