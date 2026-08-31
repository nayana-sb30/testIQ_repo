package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class BangkokHotelPage extends BasePage {

    private final By bookStayBtn = By.cssSelector("header button.booking-activator");
    private final By checkInTabBtn = By.cssSelector("button#stayDateStart-calendar-scroll-field");
    private final By continueBtn = By.xpath("//button[@data-component='confirm-button' or @aria-describedby='taxes-details']");
    private final By exclusiveRatesSignInBtn = By.cssSelector("button.exclusive-rates-banner__cta.exclusive-rates-banner__cta--primary");

    public BangkokHotelPage(WebDriver driver) {
        super(driver);
    }

    public void clickBookStay() {
        click(bookStayBtn);
    }

    public void openCheckInTab() {
        click(checkInTabBtn);
    }

    public void selectCheckInDate(String isoDate) {
        // Example isoDate: 2026-09-15 from JSON (button id='2026-09-15')
        By dayBtn = By.xpath("//button[@id='" + isoDate + "']");
        click(dayBtn);
    }

    public void clickContinue() {
        click(continueBtn);
    }

    public boolean isExclusiveRatesSignInDisplayed() {
        return isVisible(exclusiveRatesSignInBtn);
    }
}
