package com.example.pages;

import java.time.Duration;
import java.util.logging.Level;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {

    // Cookie banner (primary: id, fallback: full xpath from JSON)
    private final By btnAcceptCookiesById = By.id("onetrust-accept-btn-handler");
    private final By btnAcceptCookiesByXPath = By.xpath("html/body/div[3]/div[2]/div/div/div[2]/div/div/button");

    // Search button (primary: xpath from JSON, fallback: generic class)
    private final By btnSearchByXPath = By.xpath("html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div/button");
    private final By btnSearchByCss = By.cssSelector("button.generic-search-button");

    // Bangkok result in search overlay (primary: xpath from JSON, fallback: href-based css)
    private final By bangkokResultByXPath = By.xpath("html/body/div[2]/div[1]/header/div[2]/div/div[2]/div[1]/div/div[2]/div[1]/div[2]/div/section/div/div[2]/ul/li[2]/a");
    private final By bangkokResultByCss = By.cssSelector("a.generic-search-list-card[href*=\"/en/bangkok/chao-phraya-river\"]");

    // Generic search card to ensure overlay visible
    private final By anySearchCard = By.cssSelector("a.generic-search-list-card");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void open(String url) {
        log.info("Navigating to URL: " + url);
        driver.get(url);
    }

    public void acceptCookiesIfPresent() {
        log.info("Handling cookie consent banner if present...");
        if (isPresent(btnAcceptCookiesById, Duration.ofSeconds(3)) || isPresent(btnAcceptCookiesByXPath, Duration.ofSeconds(3))) {
            clickWithFallback(btnAcceptCookiesById, btnAcceptCookiesByXPath);
            log.info("Accepted all cookies.");
        } else {
            log.info("Cookie consent banner not displayed.");
        }
    }

    public void scrollToOurHotelsAndResorts() {
        log.info("Scrolling to 'Our Hotels & Resorts' section/text as per test steps...");
        scrollToText("Our Hotels & Resorts");
    }

    public void openSearchOverlay() {
        log.info("Opening search overlay via header search button...");
        clickWithFallback(btnSearchByXPath, btnSearchByCss);
        try {
            waitVisible(anySearchCard);
        } catch (Exception e) {
            log.log(Level.WARNING, "Search overlay cards not immediately visible after clicking search. Retrying click once.");
            clickWithFallback(btnSearchByXPath, btnSearchByCss);
            waitVisible(anySearchCard);
        }
        log.info("Search overlay is displayed.");
    }

    public void clickBangkokSearchResult() {
        log.info("Clicking 'Bangkok' search result card (Mandarin Oriental, Bangkok)...");
        WebElement result = findWithFallback(bangkokResultByXPath, bangkokResultByCss);
        jsScrollIntoView(result);
        clickWithFallback(bangkokResultByXPath, bangkokResultByCss);
    }
}
