package com.example.pages;

import org.openqa.selenium.*;

public class HotelDetailsPage extends BasePage {

    // Book Stay button from JSON:
    // //header//section//button[contains(@class,'booking-activator') or @data-component='book-button']
    private final By bookStayBtn = By.xpath("//header//section//button[contains(@class,'booking-activator') or @data-component='book-button']");

    // Continue button:
    private final By continueBtn = By.xpath("//button[@data-component='confirm-button']");

    // See Rooms & Packages button:
    private final By seeRoomsBtn = By.xpath("//button[@data-component='see-rooms-button']");

    public HotelDetailsPage(WebDriver driver) {
        super(driver);
    }

    public void clickBookStay() {
        logger.info("Clicking 'Book Stay' button.");
        click(bookStayBtn);
    }

    public void selectCheckInDateById(String dateId) {
        // Example from JSON: button with id="2026-09-15"
        By dateBtn = By.id(dateId);
        logger.info("Selecting check-in date: " + dateId);
        scrollIntoView(dateBtn);
        click(dateBtn);
    }

    public void clickContinue() {
        logger.info("Clicking 'Continue' to confirm dates.");
        click(continueBtn);
    }

    public void clickSeeRoomsAndPackages() {
        logger.info("Clicking 'See Rooms & Packages'.");
        click(seeRoomsBtn);
    }
}
