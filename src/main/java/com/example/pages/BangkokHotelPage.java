package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class BangkokHotelPage extends BasePage {

    // "BOOK STAY" button captured from JSON
    private final By bookStayButton = By.cssSelector("html > body > div:nth-of-type(2) > div:nth-of-type(1) > header > div:nth-of-type(3) > nav > div:nth-of-type(3) > section > button.booking-activator");
    // "Check In" tab captured from JSON
    private final By checkInTab = By.xpath("/html/body/div[2]/div[1]/header/div[3]/nav/div[3]/section/div[1]/div/div[1]/div[2]/button[1]");
    private final By checkInTabById = By.id("stayDateStart-calendar-scroll-field");
    // "Add Special Code" from JSON (not essential to assertion but part of flow)
    private final By addSpecialCodeButton = By.cssSelector("html > body > div:nth-of-type(2) > div:nth-of-type(1) > header > div:nth-of-type(3) > nav > div:nth-of-type(3) > section > div:nth-of-type(1) > div > div:nth-of-type(3) > div > div:nth-of-type(1) > div:nth-of-type(2) > button.special-code-add");

    // Best-effort hotel heading detection (not captured explicitly)
    private final By hotelHeading = By.xpath("//h1[contains(normalize-space(),'Mandarin Oriental') or contains(normalize-space(),'Bangkok')]");
    // Best-effort "CONTINUE" control
    private final By continueCta = By.xpath("//button[normalize-space()='CONTINUE' or contains(translate(., 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'CONTINUE')]"
            + " | //a[normalize-space()='CONTINUE' or contains(translate(., 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'CONTINUE')]");
    // Best-effort cart/summary element (site is not e-comm; using booking summary as a proxy)
    // Note: Real locator for cart/booking confirmation was not captured; using best-effort selectors.
    private final By cartLikeElement = By.cssSelector("a[href*='cart'], .cart, .minicart, [data-test='cart'], #cart, #mini-cart, .basket, .booking-summary, [data-component='booking-summary']");

    public BangkokHotelPage(WebDriver driver) {
        super(driver);
    }

    public void clickBookStay() {
        log.info("Clicking 'BOOK STAY' on hotel page");
        click(bookStayButton);
    }

    public void openCheckInTab() {
        log.info("Activating Check In tab on booking widget");
        if (isPresent(checkInTabById) && isVisible(checkInTabById)) {
            click(checkInTabById);
        } else {
            click(checkInTab);
        }
    }

    public boolean clickContinueIfVisible() {
        if (isPresent(continueCta) && isVisible(continueCta)) {
            log.info("Clicking CONTINUE");
            click(continueCta);
            return true;
        }
        log.info("CONTINUE button not visible; skipping");
        return false;
    }

    public String getHotelHeadingText() {
        if (isPresent(hotelHeading) && isVisible(hotelHeading)) {
            return driver.findElement(hotelHeading).getText().trim();
        }
        return "";
    }

    public String getCartLikeText() {
        if (isPresent(cartLikeElement) && isVisible(cartLikeElement)) {
            WebElement el = driver.findElement(cartLikeElement);
            return el.getText() != null ? el.getText().trim() : "";
        }
        return "";
    }

    public void clickAddSpecialCodeIfVisible() {
        if (isPresent(addSpecialCodeButton) && isVisible(addSpecialCodeButton)) {
            log.info("Clicking 'Add Special Code' (optional)");
            click(addSpecialCodeButton);
        }
    }
}
