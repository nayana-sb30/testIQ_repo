package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    // Cookie banner (OneTrust) - using best-effort stable locators based on JSON evidence
    private final By cookieBannerRoot = By.cssSelector("div#onetrust-banner-sdk");
    private final By acceptAllCookiesBtn = By.cssSelector("button#onetrust-accept-btn-handler");

    // Top header search trigger from JSON (generic-search-button)
    private final By searchButton = By.cssSelector("button.generic-search-button");

    // Result item: Bangkok link from JSON (search overlay list card)
    private final By bangkokResultLink = By.cssSelector("a.generic-search-list-card[href='/en/bangkok/chao-phraya-river?search=bangkok']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public String getCookieBannerText() {
        // Best-effort: assert banner text includes expected phrase (the recording didn't capture the exact text node)
        return getText(cookieBannerRoot);
    }

    public boolean isCookieBannerDisplayed() {
        return isVisible(cookieBannerRoot);
    }

    public void acceptAllCookies() {
        click(acceptAllCookiesBtn);
    }

    public boolean isCookieBannerClosed() {
        // Wait for banner root to become invisible/not present after clicking accept
        return waitForInvisibility(cookieBannerRoot, 15);
    }

    public void openSearch() {
        click(searchButton);
    }

    public void selectBangkokFromSearch() {
        click(bangkokResultLink);
        waitForPageToLoad();
    }
}
