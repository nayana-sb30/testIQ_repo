package com.example.pages;

import org.openqa.selenium.*;

public class HomePage extends BasePage {

    // Locators from Browser-use JSON and robust fallbacks
    private final By cookieAcceptBtnByXpath = By.xpath("/html/body/div[3]/div[2]/div/div/div[2]/div/div/button[@id='onetrust-accept-btn-handler']");
    private final By cookieAcceptBtnById = By.id("onetrust-accept-btn-handler");
    private final By cookieBannerContainer = By.id("onetrust-banner-sdk");
    // Best-effort banner title locators
    private final By cookieBannerTitlePrimary = By.cssSelector("#onetrust-banner-sdk #onetrust-banner-title, #onetrust-banner-sdk #onetrust-policy-title");
    private final By cookieBannerTitleFallback = By.cssSelector("#onetrust-banner-sdk h1, #onetrust-banner-sdk h2, #onetrust-banner-sdk h3");

    private final By searchButton = By.xpath("/html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div/button[contains(@class,'generic-search-button')]");
    private final By bangkokSearchResult = By.xpath("/html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div[2]/div[1]/div[2]/div/section/div/div[2]/ul/li[2]/a[@href='/en/bangkok/chao-phraya-river?search=bangkok']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void open(String url) {
        driver.get(url);
        waitForPageToSettle();
    }

    public boolean isCookieBannerDisplayed() {
        return isDisplayed(cookieBannerContainer) || isDisplayed(cookieAcceptBtnById) || isDisplayed(cookieAcceptBtnByXpath);
    }

    public String getCookieBannerTitleText() {
        if (isPresent(cookieBannerTitlePrimary) && isDisplayed(cookieBannerTitlePrimary)) {
            return getText(cookieBannerTitlePrimary).trim();
        }
        if (isPresent(cookieBannerTitleFallback) && isDisplayed(cookieBannerTitleFallback)) {
            return getText(cookieBannerTitleFallback).trim();
        }
        // As a last resort, return the button text if available to assert banner presence contextually.
        if (isPresent(cookieAcceptBtnById) || isPresent(cookieAcceptBtnByXpath)) {
            try {
                return findFirst(cookieAcceptBtnById).getText().trim();
            } catch (Exception e) {
                try {
                    return findFirst(cookieAcceptBtnByXpath).getText().trim();
                } catch (Exception ignore) { }
            }
        }
        return "";
    }

    public void acceptAllCookies() {
        if (isPresent(cookieAcceptBtnById)) {
            click(cookieAcceptBtnById);
        } else if (isPresent(cookieAcceptBtnByXpath)) {
            click(cookieAcceptBtnByXpath);
        }
        waitForInvisibility(cookieBannerContainer);
        waitForPageToSettle();
    }

    public void openSearch() {
        click(searchButton);
        waitForPageToSettle();
    }

    public void selectBangkokFromSearch() {
        scrollIntoView(bangkokSearchResult);
        click(bangkokSearchResult);
        waitForPageToSettle();
    }
}
