package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;

public class BangkokHotelPage extends BasePage {

    // "BOOK STAY" button captured:
    private final By bookStayBtn = By.cssSelector("button.booking-activator[data-component='book-button']");

    // Calendar month September 2026 label captured in JSON (label[for='input-09-2026']):
    private final By sep2026Label = By.cssSelector("label[for='input-09-2026']");
    // Month title button captured in JSON as a fallback:
    private final By sep2026TitleButton = By.cssSelector("button.calendar-scroll-month-title[data-component='calendar-scroll-month-title-active']");

    // Day button captured for 2026-09-15
    private final By day2026_09_15 = By.id("2026-09-15");

    // Continue button
    private final By continueBtn = By.cssSelector("button[data-component='confirm-button'][aria-describedby='taxes-details']");

    // See Rooms & Packages
    private final By seeRoomsBtn = By.cssSelector("button[data-component='see-rooms-button']");

    public BangkokHotelPage(WebDriver driver) {
        super(driver);
    }

    public BangkokHotelPage clickBookStay() {
        click(bookStayBtn);
        return this;
    }

    public BangkokHotelPage selectSeptember2026() {
        // Try exact label first; if not present, fallback to month title button
        try {
            click(sep2026Label);
        } catch (TimeoutException e) {
            click(sep2026TitleButton);
        }
        return this;
    }

    public BangkokHotelPage selectCheckInDate15Sep2026() {
        click(day2026_09_15);
        return this;
    }

    public BangkokHotelPage clickContinue() {
        click(continueBtn);
        return this;
    }

    public RoomsAndPackagesPage clickSeeRoomsAndPackages() {
        click(seeRoomsBtn);
        waitForPageReadyState();
        return new RoomsAndPackagesPage(driver);
    }
}
