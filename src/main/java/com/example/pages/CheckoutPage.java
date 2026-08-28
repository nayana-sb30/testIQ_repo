package com.example.pages;

import org.openqa.selenium.*;

public class CheckoutPage extends BasePage {

    private final By checkoutRootForm = By.xpath("//main//form");
    private final By guestInformationHeader = By.xpath("//*[contains(text(),'Guest Information')]");
    // Best-effort cart/summary area (not captured directly in recording)
    private final By summaryArea = By.xpath("//main//*[contains(@class,'summary') or contains(@class,'order') or contains(@class,'cart') or contains(@class,'booking')]");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage waitForCheckout() {
        log.info("Waiting for checkout page and form to be visible");
        waitForVisible(checkoutRootForm);
        waitForVisible(guestInformationHeader);
        waitForPageToBeStable();
        return this;
    }

    public String getAnySummaryText() {
        try {
            return waitForVisible(summaryArea).getText();
        } catch (TimeoutException e) {
            // fallback: return visible form content text
            return waitForVisible(checkoutRootForm).getText();
        }
    }

    public boolean cartShowsDeluxeAndBedAndBreakfast() {
        // Use robust page-wide presence checks for both tokens
        return pageContainsAllTextsIgnoreCase("Deluxe", "Bed and Breakfast");
    }
}
