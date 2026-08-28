package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {

    // Cookie banner and controls (OneTrust)
    private final By cookieBannerContainer = By.cssSelector("div#onetrust-banner-sdk, div#onetrust-consent-sdk, body > div:nth-of-type(3)");
    private final By cookieBannerTitle = By.cssSelector("#onetrust-banner-sdk h2, #onetrust-banner-sdk h3, #onetrust-consent-sdk h2, #onetrust-consent-sdk h3");
    private final By acceptAllCookiesById = By.id("onetrust-accept-btn-handler");
    // Captured absolute XPATH from Browser-use JSON for reliability fallback
    private final By acceptAllCookiesByXPath = By.xpath("/html/body/div[3]/div[2]/div/div/div[2]/div/div/button");

    // Top header search/Hotels & Resorts trigger
    // Using captured CSS/XPath from JSON
    private final By hotelsAndResortsButtonCss = By.cssSelector("html > body > div:nth-of-type(2) > div:nth-of-type(1) > header > div:nth-of-type(2) > div > div:nth-of-type(2) > div:nth-of-type(1) > div > div > button.generic-search-button");
    private final By hotelsAndResortsButton = By.cssSelector("button.generic-search-button");

    // Search result - Bangkok link captured from JSON
    private final By bangkokResultLink = By.cssSelector("html body div:nth-of-type(2) div:nth-of-type(1) header div:nth-of-type(2) div div:nth-of-type(2) div:nth-of-type(1) div div:nth-of-type(2) div:nth-of-type(1) div:nth-of-type(2) div section div div:nth-of-type(2) ul li:nth-of-type(2) a.generic-search-list-card[href='/en/bangkok/chao-phraya-river?search=bangkok']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public boolean isCookieBannerDisplayed() {
        return isVisible(cookieBannerContainer);
    }

    public String getCookieBannerText() {
        if (isPresent(cookieBannerTitle) && isVisible(cookieBannerTitle)) {
            return driver.findElement(cookieBannerTitle).getText().trim();
        }
        // Fallback to entire banner text if title element isn't captured
        if (isPresent(cookieBannerContainer) && isVisible(cookieBannerContainer)) {
            return driver.findElement(cookieBannerContainer).getText().trim();
        }
        return "";
    }

    public void acceptAllCookies() {
        log.info("Attempting to accept all cookies via OneTrust banner");
        if (isPresent(acceptAllCookiesById) && isVisible(acceptAllCookiesById)) {
            click(acceptAllCookiesById);
        } else if (isPresent(acceptAllCookiesByXPath) && isVisible(acceptAllCookiesByXPath)) {
            click(acceptAllCookiesByXPath);
        }
        // Wait for banner to disappear if it was visible
        if (isPresent(cookieBannerContainer)) {
            try {
                waitForInvisibility(cookieBannerContainer);
            } catch (Exception ignored) {}
        }
    }

    public void openHotelsAndResortsSearch() {
        log.info("Opening 'Our Hotels & Resorts' search panel");
        if (isPresent(hotelsAndResortsButton) && isVisible(hotelsAndResortsButton)) {
            click(hotelsAndResortsButton);
        } else {
            click(hotelsAndResortsButtonCss);
        }
    }

    public void selectBangkokFromSearchDropdown() {
        log.info("Selecting Bangkok from search dropdown results");
        scrollIntoView(bangkokResultLink);
        click(bangkokResultLink);
    }
}
