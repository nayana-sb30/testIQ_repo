package com.example.pages;

import org.openqa.selenium.*;

public class BookingPage extends BasePage {

    private final By bookingContainer = By.cssSelector("main section");
    // Specific "Book This Rate" from recorded flow
    private final By bookThisRateBtn = By.xpath("//button[@aria-describedby='rate-title-RO2K-10BED1' and @data-component='room-select-button']");
    private final By skipToCheckoutBtn = By.cssSelector("button.skip-to-checkout[data-component='skip-to-checkout-button']");

    public BookingPage(WebDriver driver) {
        super(driver);
    }

    public BookingPage waitForBookingPage() {
        log.info("Waiting for booking page content to load");
        waitForVisible(bookingContainer);
        waitForPageToBeStable();
        return this;
    }

    public BookingPage clickBookThisRate() {
        log.info("Clicking 'Book This Rate' for selected room/rate");
        jsScrollIntoView(bookThisRateBtn);
        click(bookThisRateBtn);
        waitForPageToBeStable();
        return this;
    }

    public CheckoutPage clickSkipToCheckout() {
        log.info("Clicking 'Skip To Check Out'");
        jsScrollIntoView(skipToCheckoutBtn);
        click(skipToCheckoutBtn);
        waitForPageToBeStable();
        return new CheckoutPage(driver);
    }
}
