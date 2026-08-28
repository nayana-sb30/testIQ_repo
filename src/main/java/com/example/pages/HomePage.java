package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    // Cookie banner (OneTrust)
    private final By cookieBannerContainer = By.id("onetrust-banner-sdk");
    // TODO: Real locator for the cookie popup heading wasn't captured explicitly in the recording.
    // Using best-effort header locator under OneTrust banner:
    private final By cookieBannerHeading = By.xpath("//div[@id='onetrust-banner-sdk']//h3 | //div[@id='onetrust-banner-sdk']//p[contains(@class,'ot-') or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'),'cookie')]");
    private final By acceptAllCookiesBtn = By.id("onetrust-accept-btn-handler");

    // Header search (Hotels & Resorts - generic search drawer)
    // Captured in JSON: header button.generic-search-button
    private final By searchButton = By.cssSelector("header button.generic-search-button");
    // "Bangkok" result from the search drawer (captured in JSON with this href)
    private final By bangkokResult = By.cssSelector("header a.generic-search-list-card[href*='/en/bangkok/chao-phraya-river']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String url) {
        driver.get(url);
        waitForPageReadyState();
        return this;
    }

    public String getCookieBannerHeading() {
        waitVisible(cookieBannerContainer);
        return waitVisible(cookieBannerHeading).getText().trim();
    }

    public HomePage acceptAllCookies() {
        click(acceptAllCookiesBtn);
        return this;
    }

    public boolean isCookieBannerClosed() {
        return waitInvisibility(cookieBannerContainer);
    }

    public HomePage openHotelsAndResortsSearch() {
        click(searchButton);
        return this;
    }

    public BangkokHotelPage selectBangkokFromSearch() {
        click(bangkokResult);
        waitForPageReadyState();
        return new BangkokHotelPage(driver);
    }
}
