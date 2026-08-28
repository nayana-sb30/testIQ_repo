package com.example.pages;

import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ReservationPage extends BasePage {

    private final By anyBookThisRate = By.cssSelector("button[data-component='room-select-button']");
    private final By specificBookThisRateXpath = By.xpath("/html/body/div[2]/div[1]/main/div/div/section/div[2]/section/div/div[2]/ul/li[1]/div/div[2]/div[2]/div/div[2]/div[1]/div/div[2]/div[2]/button");
    private final By roomListContainer = By.cssSelector("main section div section div div ul");
    // Best-effort summary/cart locator set (no exact locator captured in recording)
    private final By bookingSummaryText = By.cssSelector("div.booking-summary, #booking-summary, section[id*='summary'], div[class*='summary']");

    public ReservationPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return driver.getCurrentUrl().contains("/reservation#/booking");
    }

    public boolean isRoomListVisible() {
        return isDisplayed(roomListContainer);
    }

    public boolean clickFirstAvailableBookThisRate() {
        // Try specific path first (from JSON)
        try {
            WebElement specific = wait.until(ExpectedConditions.elementToBeClickable(specificBookThisRateXpath));
            if (specific.isEnabled()) {
                specific.click();
                waitForPageToSettle();
                return true;
            }
        } catch (Exception ignored) {}

        // Fallback: find any enabled "Book This Rate" button
        List<WebElement> buttons = driver.findElements(anyBookThisRate);
        for (WebElement btn : buttons) {
            try {
                if (btn.isDisplayed() && btn.isEnabled() && !"true".equalsIgnoreCase(btn.getAttribute("disabled"))) {
                    btn.click();
                    waitForPageToSettle();
                    return true;
                }
            } catch (StaleElementReferenceException ignored) { }
        }
        return false;
    }

    public String getBookingSummaryText() {
        try {
            if (isDisplayed(bookingSummaryText)) {
                return getText(bookingSummaryText).trim();
            }
        } catch (Exception ignored) {}
        return "";
    }
}
