package com.example.pages;

import java.time.Duration;
import java.util.logging.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BangkokHotelPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final Logger log = Logger.getLogger(BangkokHotelPage.class.getName());

    // "Book Stay" button (from JSON attributes)
    private final By bookStayBtn = By.xpath("//header//button[contains(@class,'booking-activator') and @data-component='book-button']");

    // Month selector (from JSON: label[for='input-09-2026'])
    private By monthLabel(String monthYearKey) {
        return By.xpath("//label[@for='input-" + monthYearKey + "']");
    }

    // Calendar month title click (alternative from JSON: button.calendar-scroll-month-title with text)
    private final By september2026MonthTitle = By.xpath("//button[contains(@class,'calendar-scroll-month-title') and contains(.,'September 2026')]");

    // Specific day button (from JSON: id='2026-09-15')
    private final By day_2026_09_15 = By.xpath("//button[@id='2026-09-15']");

    // Continue button (from JSON: data-component='confirm-button', aria-describedby='taxes-details')
    private final By continueBtn = By.xpath("//button[@aria-describedby='taxes-details' and (@data-component='confirm-button' or @class!='')]");

    // "Sign In" CTA within exclusive rates banner (from JSON classes)
    private final By signInCta = By.xpath("//button[contains(@class,'exclusive-rates-banner__cta') and contains(@class,'exclusive-rates-banner__cta--primary')]");

    public BangkokHotelPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void clickBookStay() {
        log.info("Clicking 'Book Stay' button");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(bookStayBtn));
        btn.click();
        log.info("'Book Stay' clicked, waiting for calendar to be visible");
        wait.until(ExpectedConditions.or(
            ExpectedConditions.visibilityOfElementLocated(september2026MonthTitle),
            ExpectedConditions.visibilityOfElementLocated(monthLabel("09-2026"))
        ));
    }

    public void selectMonth(String monthYearKey) {
        log.info("Selecting month via label for key: " + monthYearKey);
        try {
            WebElement label = wait.until(ExpectedConditions.elementToBeClickable(monthLabel(monthYearKey)));
            label.click();
            log.info("Clicked month label for: " + monthYearKey);
        } catch (TimeoutException te) {
            // Fallback: click month title text "September 2026"
            log.warning("Month label not found. Falling back to clicking month title button text.");
            WebElement monthTitle = wait.until(ExpectedConditions.elementToBeClickable(september2026MonthTitle));
            monthTitle.click();
            log.info("Month title 'September 2026' clicked");
        }
    }

    public void selectDay_2026_09_15() {
        log.info("Selecting day: 2026-09-15");
        WebElement day = wait.until(ExpectedConditions.elementToBeClickable(day_2026_09_15));
        day.click();
        log.info("Day 2026-09-15 selected");
    }

    public void clickContinue() {
        log.info("Clicking 'Continue' on booking widget");
        WebElement cont = wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
        cont.click();
        log.info("'Continue' clicked");
    }

    public boolean isSignInCtaVisible() {
        try {
            WebElement btn = wait.until(ExpectedConditions.visibilityOfElementLocated(signInCta));
            return btn.isDisplayed();
        } catch (TimeoutException te) {
            return false;
        }
    }

    public void clickSignInCta() {
        log.info("Clicking 'Sign In' CTA on exclusive rates banner");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(signInCta));
        btn.click();
        log.info("'Sign In' CTA clicked");
    }
}
