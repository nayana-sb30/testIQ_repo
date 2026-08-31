package com.example.pages;

import org.openqa.selenium.*;

public class HomePage extends BasePage {

    private final By acceptAllCookiesBtn = By.id("onetrust-accept-btn-handler");
    private final By onetrustBanner = By.xpath("//div[contains(@id,'onetrust') and (contains(@id,'banner') or contains(@class,'onetrust'))]");

    // Header search trigger from JSON: //header//button[contains(@class,'generic-search-button')]
    private final By headerSearchButton = By.xpath("//header//button[contains(@class,'generic-search-button')]");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void open(String url) {
        logger.info("Navigating to: " + url);
        driver.get(url);
    }

    public boolean isCookieBannerDisplayedWithText(String expectedText) {
        try {
            By bannerText = By.xpath("//div[contains(@id,'onetrust')]//*[contains(text(), \"" + expectedText + "\")]");
            waitForVisible(onetrustBanner);
            WebElement txt = waitForVisible(bannerText);
            logger.info("Cookie banner text found: " + txt.getText());
            return txt.isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            logger.warning("Cookie banner text not found: " + expectedText);
            return false;
        }
    }

    public void acceptAllCookies() {
        logger.info("Accepting all cookies.");
        click(acceptAllCookiesBtn);
        waitForInvisibility(onetrustBanner);
    }

    public boolean isCookieBannerClosed() {
        boolean invisible = waitForInvisibility(onetrustBanner);
        logger.info("Cookie banner closed: " + invisible);
        return invisible;
    }

    public void openSearchOverlay() {
        logger.info("Opening search overlay from header.");
        click(headerSearchButton);
    }
}
