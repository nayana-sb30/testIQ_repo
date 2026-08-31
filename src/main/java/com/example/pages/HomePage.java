package com.example.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {

    // Cookie banner container (best-effort)
    private final By oneTrustBanner = By.id("onetrust-banner-sdk");

    // Cookie banner headline - best-effort locators because the recording did not capture the exact headline element
    private final By oneTrustBannerHeadlineH2 = By.xpath("//div[@id='onetrust-banner-sdk']//h2");
    private final By oneTrustBannerHeadlineH3 = By.xpath("//div[@id='onetrust-banner-sdk']//h3");
    private final By oneTrustBannerHeadlineP = By.xpath("//div[@id='onetrust-banner-sdk']//p");

    // Accept all cookies - primary: xpath from the Browser-use JSON; fallback: id
    private final By acceptAllCookiesBtnXpath = By.xpath("/html/body/div[3]/div[2]/div/div/div[2]/div/div/button");
    private final By acceptAllCookiesBtnId = By.id("onetrust-accept-btn-handler");

    // Search button - primary: xpath from the Browser-use JSON; fallback: CSS
    private final By searchButtonXpath = By.xpath("/html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div/button");
    private final By searchButtonCss = By.cssSelector("header button.generic-search-button");

    // Search suggestion: Bangkok - primary: xpath from the Browser-use JSON; fallback: CSS by href
    private final By bangkokSuggestionXpath = By.xpath("/html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div[2]/div[1]/div[2]/div/section/div/div[2]/ul/li[2]/a");
    private final By bangkokSuggestionCss = By.cssSelector("a.generic-search-list-card[href*='/en/bangkok/chao-phraya-river']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void waitForHomePage() {
        waitForPageToLoadCompletely();
    }

    public boolean isCookieBannerDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(oneTrustBanner));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getCookieBannerHeadline() {
        // Attempt headline extraction in order of most likely tags
        if (isDisplayed(oneTrustBannerHeadlineH2)) {
            return getText(oneTrustBannerHeadlineH2);
        }
        if (isDisplayed(oneTrustBannerHeadlineH3)) {
            return getText(oneTrustBannerHeadlineH3);
        }
        if (isDisplayed(oneTrustBannerHeadlineP)) {
            return getText(oneTrustBannerHeadlineP);
        }
        // If no specific headline element is found, return entire banner text as best-effort
        return getText(oneTrustBanner);
    }

    public String getAcceptAllCookiesButtonText() {
        try {
            return getText(acceptAllCookiesBtnXpath);
        } catch (TimeoutException | NoSuchElementException e) {
            return getText(acceptAllCookiesBtnId);
        }
    }

    public void acceptAllCookies() {
        try {
            click(acceptAllCookiesBtnXpath);
        } catch (Exception e) {
            click(acceptAllCookiesBtnId);
        }
        waitForInvisibility(oneTrustBanner);
    }

    public void openSearch() {
        try {
            click(searchButtonXpath);
        } catch (Exception e) {
            click(searchButtonCss);
        }
    }

    public void selectBangkokFromSearchSuggestions() {
        try {
            click(bangkokSuggestionXpath);
        } catch (Exception e) {
            click(bangkokSuggestionCss);
        }
        waitForPageToLoadCompletely();
    }
}
