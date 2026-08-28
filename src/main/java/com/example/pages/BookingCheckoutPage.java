package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class BookingCheckoutPage extends BasePage {

    // "Skip To Check Out" captured in JSON:
    private final By skipToCheckoutBtn = By.cssSelector("button.skip-to-checkout[data-component='skip-to-checkout-button'], button[data-component='skip-to-checkout-button']");

    // Checkout submit button captured in JSON (text often "Check Out"):
    private final By checkoutSubmitBtn = By.cssSelector("button[name='checkout-form-submit']");

    // A flexible locator looking for the hotel name to ensure product context is present:
    private final By propertyName = By.xpath("//*[contains(text(),'Mandarin Oriental, Bangkok')]");

    // Sections that indicate booking process page content:
    private final By guestInformationSection = By.xpath("//*[contains(normalize-space(),'Guest Information') or contains(normalize-space(),'1. Guest Information')]");
    // Payment area hint (captured element had aria-label "Credit card / Debit card")
    private final By paymentSection = By.xpath("//*[@aria-label='Credit card / Debit card' or contains(.,'Credit card') or contains(.,'Payment')]");

    public BookingCheckoutPage(WebDriver driver) {
        super(driver);
    }

    public BookingCheckoutPage clickSkipToCheckout() {
        // Join-fans step -> skip to checkout button appears
        scrollIntoView(skipToCheckoutBtn);
        click(skipToCheckoutBtn);
        // URL transforms to '#/booking/check-out?...&step=3'
        waitForUrlContains("/#/booking/check-out");
        waitForUrlContains("step=3");
        return this;
    }

    public boolean isAtCheckoutStep3() {
        String url = driver.getCurrentUrl();
        return url.contains("/#/booking/check-out") && url.contains("step=3");
    }

    public boolean isCheckoutButtonPresent() {
        try {
            return waitVisible(checkoutSubmitBtn).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getCheckoutCtaText() {
        WebElement btn = waitVisible(checkoutSubmitBtn);
        return btn.getText() != null ? btn.getText().trim() : "";
    }

    public boolean isProductContextDisplayed() {
        try {
            return waitVisible(propertyName).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isGuestInformationVisible() {
        try {
            return waitVisible(guestInformationSection).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isPaymentSectionVisible() {
        try {
            return waitVisible(paymentSection).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
