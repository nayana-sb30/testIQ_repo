package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RoomsAndPackagesPage extends BasePage {

    // "Book This Rate" captured in JSON:
    private final By firstBookThisRateBtn = By.cssSelector("button[data-component='room-select-button']");

    public RoomsAndPackagesPage(WebDriver driver) {
        super(driver);
    }

    public BookingCheckoutPage clickFirstBookThisRate() {
        scrollIntoView(firstBookThisRateBtn);
        click(firstBookThisRateBtn);
        waitForPageReadyState();
        return new BookingCheckoutPage(driver);
    }
}
