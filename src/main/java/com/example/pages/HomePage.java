package com.example.pages;

import org.openqa.selenium.*;

public class HomePage extends BasePage {

    private final By cookieAcceptBtn = By.id("onetrust-accept-btn-handler");
    // Best-effort banner root for OneTrust
    private final By cookieBannerRoot = By.cssSelector("div#onetrust-banner-sdk, div#onetrust-consent-sdk, div[id*='onetrust'][class*='banner']");
    private final By cookieBannerTextGeneric = By.xpath("//*[contains(@id,'onetrust') or contains(@class,'onetrust')]//*[self::h1 or self::h2 or self::p or self::div]");

    private final By searchOpenBtn = By.cssSelector("button.generic-search-button");
    private final By bangkokSearchResult = By.cssSelector("a.generic-search-list-card[href='/en/bangkok/chao-phraya-river?search=bangkok']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String url) {
        log.info("Navigating to: " + url);
        driver.get(url);
        waitForPageToBeStable();
        return this;
    }

    public String getCookieBannerTextIfVisible() {
        try {
            waitForVisible(cookieBannerRoot);
            // Find the first banner text node and return its text content
            return waitForVisible(cookieBannerTextGeneric).getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public HomePage acceptAllCookies() {
        log.info("Accepting cookies");
        click(cookieAcceptBtn);
        return this;
    }

    public boolean isCookieBannerClosed() {
        // Banner considered closed when accept button or banner root is invisible/absent
        boolean closedByBtn = waitForInvisibility(cookieAcceptBtn);
        boolean closedByRoot = waitForInvisibility(cookieBannerRoot);
        return closedByBtn || closedByRoot;
    }

    public HomePage openSearch() {
        log.info("Opening search");
        click(searchOpenBtn);
        return this;
    }

    public HotelDetailPage clickBangkokFromSearch() {
        log.info("Selecting 'Bangkok' result from search list");
        jsScrollIntoView(bangkokSearchResult);
        click(bangkokSearchResult);
        waitForPageToBeStable();
        return new HotelDetailPage(driver);
    }
}
