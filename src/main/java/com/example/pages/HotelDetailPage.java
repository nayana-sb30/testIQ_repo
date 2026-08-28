package com.example.pages;

import org.openqa.selenium.*;

public class HotelDetailPage extends BasePage {

    private final By bookStayBtn = By.cssSelector("button.booking-activator[data-component='book-button']");
    private final By monthTitleButtons = By.cssSelector("button.calendar-scroll-month-title");
    private final By continueBtn = By.cssSelector("button[data-component='confirm-button'][aria-describedby='taxes-details']");
    private final By seeRoomsPackagesBtn = By.cssSelector("button[data-component='see-rooms-button']");

    public HotelDetailPage(WebDriver driver) {
        super(driver);
    }

    public HotelDetailPage clickBookStay() {
        log.info("Clicking 'BOOK STAY'");
        click(bookStayBtn);
        waitForPageToBeStable();
        return this;
    }

    public HotelDetailPage selectMonth(String monthYearText) {
        log.info("Selecting month in calendar: " + monthYearText);
        // Scroll to and click the month title that matches text (e.g., "September 2026")
        WebElement target = driver.findElements(monthTitleButtons).stream()
                .filter(el -> el.getText() != null && el.getText().trim().equalsIgnoreCase(monthYearText))
                .findFirst()
                .orElse(null);
        if (target == null) {
            // Try to scroll the calendar and attempt again
            jsScrollIntoView(monthTitleButtons);
            target = driver.findElements(monthTitleButtons).stream()
                    .filter(el -> el.getText() != null && el.getText().trim().equalsIgnoreCase(monthYearText))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchElementException("Month title not found: " + monthYearText));
        }
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", target);
        target.click();
        return this;
    }

    public HotelDetailPage selectCheckInDayById(String dayId) {
        log.info("Selecting check-in day by id: " + dayId);
        By dayBtn = By.id(dayId);
        jsScrollIntoView(dayBtn);
        click(dayBtn);
        return this;
    }

    public HotelDetailPage clickContinueOnStayPanel() {
        log.info("Clicking 'Continue' on stay panel");
        click(continueBtn);
        waitForPageToBeStable();
        return this;
    }

    public BookingPage clickSeeRoomsAndPackages() {
        log.info("Clicking 'See Rooms & Packages'");
        click(seeRoomsPackagesBtn);
        waitForPageToBeStable();
        return new BookingPage(driver);
    }
}
