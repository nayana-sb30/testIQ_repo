package com.example.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ReservationPage extends BasePage {

    // "Book This Rate" button (list of rates)
    private final By bookThisRateBtn = By.xpath("//button[@data-component='room-select-button']");

    // "Skip To Check Out" button on join-fans step
    private final By skipToCheckoutBtn = By.xpath("//button[@data-component='skip-to-checkout-button' or contains(@class,'skip-to-checkout')]");

    public ReservationPage(WebDriver driver) {
        super(driver);
    }

    public void clickFirstBookThisRate() {
        logger.info("Clicking the first 'Book This Rate' button.");
        waitForVisible(bookThisRateBtn);
        click(bookThisRateBtn);
        wait.until(ExpectedConditions.urlContains("/en/reservation#/booking"));
    }

    public void skipToCheckout() {
        logger.info("Clicking 'Skip To Check Out'.");
        waitForClickable(skipToCheckoutBtn);
        jsClick(skipToCheckoutBtn);
        wait.until(ExpectedConditions.urlContains("step=3"));
    }
}
