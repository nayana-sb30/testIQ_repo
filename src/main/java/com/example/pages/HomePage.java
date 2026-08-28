package com.example.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {

    // Cookie banner
    private final By cookieAcceptBtnById = By.id("onetrust-accept-btn-handler");
    private final By cookieAcceptBtnByXpath = By.xpath("/html/body/div[3]/div[2]/div/div/div[2]/div/div/button");

    // "Our Hotels & Resorts" / global search trigger
    private final By hotelsAndResortsBtnCss = By.cssSelector("header button.generic-search-button");
    private final By hotelsAndResortsBtnXpath = By.xpath("/html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div/button");

    // Bangkok link inside the search results list
    private final By bangkokLinkCss = By.cssSelector("a.generic-search-list-card[href='/en/bangkok/chao-phraya-river?search=bangkok']");
    private final By bangkokLinkXpath = By.xpath("/html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div[2]/div[1]/div[2]/div/section/div/div[2]/ul/li[2]/a");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String url) {
        driver.get(url);
        return this;
    }

    public boolean isCookieBannerDisplayed() {
        return isDisplayed(cookieAcceptBtnById) || isDisplayed(cookieAcceptBtnByXpath);
    }

    public void acceptAllCookies() {
        if (isDisplayed(cookieAcceptBtnById)) {
            click(cookieAcceptBtnById);
        } else if (isDisplayed(cookieAcceptBtnByXpath)) {
            click(cookieAcceptBtnByXpath);
        }
        // Wait banner to disappear
        wait.until(ExpectedConditions.or(
                ExpectedConditions.invisibilityOfElementLocated(cookieAcceptBtnById),
                ExpectedConditions.invisibilityOfElementLocated(cookieAcceptBtnByXpath)
        ));
    }

    public boolean isHotelsAndResortsButtonVisible() {
        return isDisplayed(hotelsAndResortsBtnCss) || isDisplayed(hotelsAndResortsBtnXpath);
    }

    public HomePage openHotelsAndResorts() {
        if (isDisplayed(hotelsAndResortsBtnCss)) {
            click(hotelsAndResortsBtnCss);
        } else {
            click(hotelsAndResortsBtnXpath);
        }
        return this;
    }

    public void selectBangkokFromResults() {
        // Ensure results visible, then click Bangkok
        if (isDisplayed(bangkokLinkCss)) {
            click(bangkokLinkCss);
        } else {
            click(bangkokLinkXpath);
        }
    }
}
