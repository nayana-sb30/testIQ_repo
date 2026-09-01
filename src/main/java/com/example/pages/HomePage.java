package com.example.pages;

import java.util.Locale;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {

    // Cookie banner locators (OneTrust)
    private final By cookieBannerRoot = By.id("onetrust-banner-sdk");
    // Best-effort title locator; banner title is commonly #onetrust-policy-title in OneTrust
    private final By cookieBannerTitle = By.id("onetrust-policy-title");
    private final By cookieBannerTitleAlt = By.cssSelector("#onetrust-banner-sdk #onetrust-policy-title, #onetrust-banner-sdk h3, #onetrust-banner-sdk h2");
    private final By acceptAllCookiesBtn = By.id("onetrust-accept-btn-handler");
    // Fallback XPath from Browser-use JSON
    private final By acceptAllCookiesBtnXPath = By.xpath("/html/body/div[3]/div[2]/div/div/div[2]/div/div/button[@id='onetrust-accept-btn-handler']");

    // Header search / "Our Hotels & Resorts"
    private final By headerSearchButton = By.cssSelector("header button.generic-search-button");
    // Generic search result items under header overlay
    private final By searchResultsItems = By.cssSelector("a.generic-search-list-card");
    // Specific Bangkok link captured in JSON
    private final By bangkokResultHref = By.cssSelector("a.generic-search-list-card[href*='/en/bangkok/chao-phraya-river']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public String getCookieBannerTitleText() {
        // Wait for banner root visible before reading title text
        wait.until(ExpectedConditions.visibilityOfElementLocated(cookieBannerRoot));
        WebElement titleEl;
        try {
            titleEl = findFirstVisible(cookieBannerTitle, cookieBannerTitleAlt);
        } catch (NoSuchElementException e) {
            // If the explicit title element isn't found, read the policy text block as a fallback
            By policyText = By.id("onetrust-policy-text");
            titleEl = findFirstVisible(cookieBannerTitleAlt, policyText);
        }
        String text = titleEl.getText().trim();
        log.info("Cookie banner title text: " + text);
        return text;
    }

    public String getAcceptAllCookiesButtonText() {
        WebElement btn;
        try {
            btn = waitClickable(acceptAllCookiesBtn);
        } catch (TimeoutException e) {
            btn = waitClickable(acceptAllCookiesBtnXPath);
        }
        return btn.getText().trim();
    }

    public HomePage acceptAllCookies() {
        WebElement btn;
        try {
            btn = waitClickable(acceptAllCookiesBtn);
        } catch (TimeoutException e) {
            btn = waitClickable(acceptAllCookiesBtnXPath);
        }
        jsScrollIntoView(btn);
        btn.click();
        log.info("Clicked 'Accept All Cookies'");
        // Ensure banner disappears
        waitInvisible(cookieBannerRoot);
        return this;
    }

    public boolean isCookieBannerClosed() {
        boolean notPresent = waitInvisible(cookieBannerRoot);
        log.info("Cookie banner closed: " + notPresent);
        return notPresent;
    }

    public HomePage openSearch() {
        WebElement btn = waitClickable(headerSearchButton);
        jsScrollIntoView(btn);
        btn.click();
        log.info("Opened header search ('Our Hotels & Resorts').");
        // Wait for search results container to be interactive
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(searchResultsItems),
                ExpectedConditions.presenceOfElementLocated(bangkokResultHref)
        ));
        return this;
    }

    public void selectDestinationFromSearchResults(String destinationText) {
        // Prefer the stable href for Bangkok captured in JSON, then fallback to text contains
        try {
            WebElement bangkok = waitVisible(bangkokResultHref);
            jsScrollIntoView(bangkok);
            bangkok.click();
            log.info("Clicked destination result via href: " + destinationText);
            return;
        } catch (TimeoutException ignored) {
        }
        // Fallback by visible text
        String term = destinationText == null ? "" : destinationText.trim();
        By textBased = By.xpath("//a[contains(@class,'generic-search-list-card')][contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '" +
                term.toLowerCase(Locale.ROOT) + "')]");
        WebElement result = waitVisible(textBased);
        jsScrollIntoView(result);
        result.click();
        log.info("Clicked destination result via text: " + destinationText);
    }
}
